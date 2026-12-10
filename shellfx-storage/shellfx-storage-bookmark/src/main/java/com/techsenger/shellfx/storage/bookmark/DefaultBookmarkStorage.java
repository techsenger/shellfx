/*
 * Copyright 2024-2026 Pavel Castornii.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.techsenger.shellfx.storage.bookmark;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.DefaultEntryLink;
import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.base.FileOperation;
import com.techsenger.shellfx.storage.base.FileOperations;
import com.techsenger.shellfx.storage.base.FileState;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.FormatException;
import com.techsenger.shellfx.storage.base.LinkType;
import com.techsenger.shellfx.storage.base.LocationConverter;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageCategory;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageIconProvider;
import com.techsenger.shellfx.storage.base.StorageListener;
import com.techsenger.shellfx.storage.base.StorageListenerSupport;
import com.techsenger.shellfx.storage.bookmark.style.BookmarkStorageIcons;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotLinkException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The storage that keeps the bookmarks of the user in memory. Its root holds the groups as
 * directories, and a group holds the bookmarks as links to directories, which lead to the real storages; a link is
 * resolved in the second loading phase, as the storage it leads to may be slow or not available. The storage holds no
 * files of its own, so the operations on the content of files are not supported.
 *
 * <p>The storage may be used from any thread. The listeners are told about a change after it has been made, on the
 * thread that made it.
 *
 * @author Pavel Castornii
 */
public final class DefaultBookmarkStorage implements BookmarkStorage {

    /**
     * Shows a location as the scheme followed by the path without its leading slash, e.g. {@code bookmarks://Main},
     * so that it can't be confused with a path of a file system.
     */
    private static final class BookmarkLocationConverter implements LocationConverter {

        private static final String PREFIX = ROOT_URI.getScheme() + "://";

        @Override
        public String toLocation(URI uri) {
            var segments = parse(uri);
            if (segments == null) {
                throw new IllegalArgumentException(uri.toString());
            }
            return PREFIX + String.join("/", segments);
        }

        @Override
        public URI fromLocation(String text) throws FormatException {
            var trimmed = text.trim();
            if (!trimmed.startsWith(PREFIX)) {
                throw new FormatException("A bookmark location starts with '" + PREFIX + "'");
            }
            var path = trimmed.substring(PREFIX.length()).replaceAll("^/+|/+$", "");
            return path.isEmpty() ? ROOT_URI : toUri("/" + path);
        }
    }

    private static final Set<LinkType> supportedLinks = Set.of(LinkType.SOFT);

    private static final URI ROOT_URI = URI.create("bookmarks:///");

    private static final String NAME = "Bookmarks";

    private static final String DEFAULT_GROUP = "Main";

    private static final String UNSUPPORTED_MESSAGE = "The bookmark storage holds no files, only bookmarks";

    private static URI groupUri(String group) {
        return toUri("/" + group);
    }

    private static URI linkUri(String group, String name) {
        return toUri("/" + group + "/" + name);
    }

    /**
     * Builds the URI of a path in this storage; the path is quoted where it must be.
     */
    private static URI toUri(String path) {
        try {
            return URI.create(ROOT_URI.getScheme() + "://" + new URI(null, null, path, null).getRawPath());
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException(path, ex);
        }
    }

    /**
     * Returns the names in the path of the URI, or {@code null} if the URI is not of this storage; the root has none.
     */
    private static @Nullable List<String> parse(URI uri) {
        if (!ROOT_URI.getScheme().equals(uri.getScheme())) {
            return null;
        }
        var path = uri.getPath();
        var segments = new ArrayList<String>();
        if (path != null) {
            for (var segment : path.split("/")) {
                if (!segment.isEmpty()) {
                    segments.add(segment);
                }
            }
        }
        return segments;
    }

    private static List<String> requireParsed(URI uri) throws NoSuchFileException {
        var segments = parse(uri);
        if (segments == null) {
            throw new NoSuchFileException(uri.toString());
        }
        return segments;
    }

    /**
     * Returns the name without the surrounding spaces; it is a segment of a URI path, so it can't be blank or contain
     * the separator.
     */
    private static String requireValidName(String name) {
        var trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.indexOf('/') >= 0) {
            throw new IllegalArgumentException("A name can't be blank or contain a slash: '" + name + "'");
        }
        return trimmed;
    }

    private static void requireSoft(LinkType linkType) {
        if (linkType != LinkType.SOFT) {
            throw new UnsupportedOperationException("A bookmark can only be a soft link");
        }
    }

    private static int indexOfBookmark(List<Bookmark> bookmarks, String name) {
        for (var i = 0; i < bookmarks.size(); i++) {
            if (bookmarks.get(i).name().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Brings a target to one form, so that URIs that differ only in a trailing slash of the path or in dot segments
     * are equal; the query and the fragment are kept as they are.
     */
    private static URI normalizeTarget(URI uri) {
        var normalized = uri.normalize();
        var path = normalized.getRawPath();
        if (normalized.isOpaque() || path == null || path.length() <= 1 || !path.endsWith("/")) {
            return normalized;
        }
        // the raw parts are joined again, so that nothing is decoded or encoded twice
        var text = new StringBuilder();
        if (normalized.getScheme() != null) {
            text.append(normalized.getScheme()).append(':');
        }
        // file:///home has an empty authority, which is kept as it is written
        if (normalized.getRawSchemeSpecificPart().startsWith("//")) {
            text.append("//");
            var authority = normalized.getRawAuthority();
            if (authority != null) {
                text.append(authority);
            }
        }
        text.append(path, 0, path.length() - 1);
        if (normalized.getRawQuery() != null) {
            text.append('?').append(normalized.getRawQuery());
        }
        if (normalized.getRawFragment() != null) {
            text.append('#').append(normalized.getRawFragment());
        }
        return URI.create(text.toString());
    }

    /**
     * Returns the normalized target of a bookmark, or {@code null} if its URI is not valid and leads nowhere.
     */
    private static @Nullable URI targetOf(Bookmark bookmark) {
        try {
            return normalizeTarget(new URI(bookmark.uri()));
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    /**
     * Tells whether a bookmark of the group leads to the target, skipping the bookmark at the position.
     *
     * @param skipped the position of the bookmark that is not compared, or {@code -1} to compare all
     */
    private static boolean hasTarget(BookmarkGroup group, URI target, int skipped) {
        var normalized = normalizeTarget(target);
        var bookmarks = group.getBookmarks();
        for (var i = 0; i < bookmarks.size(); i++) {
            if (i != skipped && normalized.equals(targetOf(bookmarks.get(i)))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a time for a file: {@code null} if it is unknown.
     */
    private static @Nullable Long timeOf(long modified) {
        return modified == 0 ? null : modified;
    }

    private static FileAlreadyExistsException targetTaken(BookmarkGroup group, URI target) {
        return new FileAlreadyExistsException(groupUri(group.getName()).toString(), target.toString(),
                "the group already has a bookmark of this directory");
    }

    private static <T> void reposition(List<T> list, int from, int to) {
        if (to < 0 || to >= list.size()) {
            throw new IllegalArgumentException("The position is out of range: " + to);
        }
        list.add(to, list.remove(from));
    }

    private final StorageFile root;

    private final StorageListenerSupport listenerSupport = new StorageListenerSupport();

    private final StorageIconProvider iconProvider = new StorageIconProvider() {
        @Override
        public FontIcon<?> getBaseIcon() {
            return BookmarkStorageIcons.STORAGE;
        }
    };

    private final LocationConverter locationConverter = new BookmarkLocationConverter();

    /**
     * The groups in their order; a group and its bookmarks are changed in place. Guarded by itself.
     */
    private final List<BookmarkGroup> groups = new ArrayList<>();

    /**
     * The URIs of the bookmarks by the normalized URI of their target. Updated by every change of the bookmarks and
     * built anew on restore; guarded by {@link #groups}.
     */
    private final Map<URI, List<URI>> linksByTarget = new HashMap<>();

    /**
     * Creates a storage with one empty group, so a bookmark can be added at once; {@link #restore} replaces it with the
     * groups of the persisted file.
     */
    public DefaultBookmarkStorage() {
        var rootFile = buildDirectory(NAME, ROOT_URI);
        rootFile.setRoot(true);
        this.root = rootFile;
        this.groups.add(new BookmarkGroup(DEFAULT_GROUP, System.currentTimeMillis()));
    }

    @Override
    public FileStorageType getType() {
        return FileStorageType.VIRTUAL;
    }

    @Override
    public StorageCategory getCategory() {
        return StorageCategory.BOOKMARK;
    }

    @Override
    public URI getUri() {
        return ROOT_URI;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public StorageIconProvider getIconProvider() {
        return iconProvider;
    }

    @Override
    public LocationConverter getLocationConverter() {
        return locationConverter;
    }

    @Override
    public StorageFile getRoot() {
        return root;
    }

    @Override
    public List<StorageFile> getDirectories(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        var result = new ArrayList<StorageFile>();
        synchronized (groups) {
            if (segments.isEmpty()) {
                addGroups(result);
            } else if (segments.size() == 1) {
                requireGroupIndex(uri, segments.get(0));
            } else {
                throw new NoSuchFileException(uri.toString());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.LIST, operationType);
        return result;
    }

    @Override
    public List<StorageFile> getFiles(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        var result = new ArrayList<StorageFile>();
        synchronized (groups) {
            if (segments.isEmpty()) {
                addGroups(result);
            } else if (segments.size() == 1) {
                addLinks(result, groups.get(requireGroupIndex(uri, segments.get(0))));
            } else {
                throw new NoSuchFileException(uri.toString());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.LIST, operationType);
        return result;
    }

    @Override
    public List<StorageFile> getFilesRecursively(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        var result = new ArrayList<StorageFile>();
        synchronized (groups) {
            if (segments.isEmpty()) {
                for (var i = 0; i < groups.size(); i++) {
                    result.add(buildGroupFile(groups.get(i)));
                    addLinks(result, groups.get(i));
                }
            } else if (segments.size() == 1) {
                addLinks(result, groups.get(requireGroupIndex(uri, segments.get(0))));
            } else {
                throw new NoSuchFileException(uri.toString());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.LIST, operationType);
        return result;
    }

    @Override
    public StorageFile getFile(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        StorageFile result;
        synchronized (groups) {
            if (segments.isEmpty()) {
                result = root;
            } else if (segments.size() == 1) {
                var index = requireGroupIndex(uri, segments.get(0));
                result = buildGroupFile(groups.get(index));
            } else if (segments.size() == 2) {
                var group = groups.get(requireGroupIndex(uri, segments.get(0)));
                result = requireLinkFile(uri, group, requireBookmarkIndex(uri, group, segments.get(1)));
            } else {
                throw new NoSuchFileException(uri.toString());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.LIST, operationType);
        return result;
    }

    @Override
    public @Nullable StorageFile getParent(StorageFile file, OperationType operationType)
            throws NoSuchFileException {
        return getParent(file.getUri(), operationType);
    }

    @Override
    public @Nullable StorageFile getParent(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        listenerSupport.notifyListeners(uri, FileOperations.LIST, operationType);
        if (segments.isEmpty()) {
            return null;
        }
        if (segments.size() == 1) {
            return root;
        }
        synchronized (groups) {
            var index = requireGroupIndex(uri, segments.get(0));
            return buildGroupFile(groups.get(index));
        }
    }

    @Override
    public List<StorageFile> getHierarchy(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        var result = new ArrayList<StorageFile>();
        result.add(root);
        if (segments.isEmpty()) {
            return result;
        }
        synchronized (groups) {
            var index = requireGroupIndex(uri, segments.get(0));
            var group = groups.get(index);
            result.add(buildGroupFile(group));
            if (segments.size() == 2) {
                result.add(requireLinkFile(uri, group, requireBookmarkIndex(uri, group, segments.get(1))));
            } else if (segments.size() > 2) {
                throw new NoSuchFileException(uri.toString());
            }
        }
        return result;
    }

    @Override
    public void createDirectory(URI uri, OperationType operationType) throws NoSuchFileException,
            FileAlreadyExistsException {
        var segments = requireParsed(uri);
        if (segments.size() != 1) {
            throw new UnsupportedOperationException("A group can only be created in the root");
        }
        var name = requireValidName(segments.get(0));
        synchronized (groups) {
            if (indexOfGroup(name) >= 0) {
                throw new FileAlreadyExistsException(uri.toString());
            }
            groups.add(new BookmarkGroup(name, System.currentTimeMillis()));
        }
        listenerSupport.notifyListeners(groupUri(name), FileOperations.CREATE, operationType);
    }

    @Override
    public Set<LinkType> getSupportedLinks() {
        return supportedLinks;
    }

    @Override
    public StorageFile createLink(URI uri, LinkType linkType, String name, URI target, OperationType operationType)
            throws NoSuchFileException, FileAlreadyExistsException {
        requireSoft(linkType);
        var segments = requireParsed(uri);
        if (segments.size() != 2) {
            throw new IllegalArgumentException("A bookmark can only be created in a group: " + uri);
        }
        var bookmarkName = requireValidName(segments.get(1));
        StorageFile result;
        synchronized (groups) {
            var group = groups.get(requireGroupIndex(uri, segments.get(0)));
            var bookmarks = group.getBookmarks();
            if (indexOfBookmark(bookmarks, bookmarkName) >= 0) {
                throw new FileAlreadyExistsException(linkUri(group.getName(), bookmarkName).toString());
            }
            if (hasTarget(group, target, -1)) {
                throw targetTaken(group, target);
            }
            var now = System.currentTimeMillis();
            var bookmark = new Bookmark(bookmarkName, target.toString(), now);
            bookmarks.add(bookmark);
            group.setModified(now);
            result = requireLinkFile(uri, group, bookmarks.size() - 1);
            index(group.getName(), bookmark);
        }
        listenerSupport.notifyListeners(result.getUri(), FileOperations.CREATE, operationType);
        return result;
    }

    @Override
    public void updateLinkTarget(URI uri, URI target, OperationType operationType) throws NoSuchFileException,
            NotLinkException, FileAlreadyExistsException {
        var segments = requireParsed(uri);
        if (segments.size() == 1) {
            throw new NotLinkException(uri.toString());
        }
        if (segments.size() != 2) {
            throw new NoSuchFileException(uri.toString());
        }
        synchronized (groups) {
            var group = groups.get(requireGroupIndex(uri, segments.get(0)));
            var position = requireBookmarkIndex(uri, group, segments.get(1));
            if (hasTarget(group, target, position)) {
                throw targetTaken(group, target);
            }
            var bookmark = new Bookmark(segments.get(1), target.toString(), System.currentTimeMillis());
            unindex(group.getName(), group.getBookmarks().set(position, bookmark));
            index(group.getName(), bookmark);
        }
        listenerSupport.notifyListeners(uri, FileOperations.UPDATE, operationType);
    }

    @Override
    public void reorder(URI uri, int index, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        synchronized (groups) {
            var groupIndex = requireGroupIndex(uri, segments.isEmpty() ? "" : segments.get(0));
            if (segments.size() == 1) {
                reposition(groups, groupIndex, index);
            } else if (segments.size() == 2) {
                var group = groups.get(groupIndex);
                reposition(group.getBookmarks(), requireBookmarkIndex(uri, group, segments.get(1)), index);
            } else {
                throw new NoSuchFileException(uri.toString());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.UPDATE, operationType);
    }

    @Override
    public StorageFile createFile(URI uri, String name, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public StorageFile createVirtual(@Nullable URI uri, FileEntryType entryType, String name) {
        var file = new DefaultStorageFile();
        file.setStorage(this);
        file.setEntryType(entryType);
        file.setName(name);
        file.setUri(uri != null ? uri : ROOT_URI);
        file.setVirtual(true);
        return file;
    }

    @Override
    public void renameFile(URI uri, String newName, OperationType operationType) throws NoSuchFileException,
            FileAlreadyExistsException {
        var segments = requireParsed(uri);
        if (segments.isEmpty() || segments.size() > 2) {
            throw new UnsupportedOperationException("Only a group or a bookmark can be renamed");
        }
        var name = requireValidName(newName);
        URI newUri;
        synchronized (groups) {
            var group = groups.get(requireGroupIndex(uri, segments.get(0)));
            if (segments.size() == 1) {
                newUri = groupUri(name);
                if (!name.equals(group.getName()) && indexOfGroup(name) >= 0) {
                    throw new FileAlreadyExistsException(groupUri(name).toString());
                }
                var oldName = group.getName();
                group.getBookmarks().forEach(b -> unindex(oldName, b));
                group.setName(name);
                group.getBookmarks().forEach(b -> index(name, b));
            } else {
                newUri = linkUri(group.getName(), name);
                var bookmarks = group.getBookmarks();
                var position = requireBookmarkIndex(uri, group, segments.get(1));
                if (!name.equals(segments.get(1)) && indexOfBookmark(bookmarks, name) >= 0) {
                    throw new FileAlreadyExistsException(linkUri(group.getName(), name).toString());
                }
                var old = bookmarks.get(position);
                if (!name.equals(old.name())) {
                    var renamed = new Bookmark(name, old.uri(), old.modified());
                    bookmarks.set(position, renamed);
                    unindex(group.getName(), old);
                    index(group.getName(), renamed);
                    group.setModified(System.currentTimeMillis());
                }
            }
        }
        listenerSupport.notifyListeners(newUri, FileOperations.UPDATE, operationType);
    }

    @Override
    public void move(URI sourceUri, URI targetUri, OperationType operationType) throws NoSuchFileException,
            FileAlreadyExistsException {
        // a bookmark goes to the end of a group, the same one or another, where it may get a new name; groups can't be
        // moved
        var source = requireParsed(sourceUri);
        var target = requireParsed(targetUri);
        if (source.size() != 2 || target.size() != 2) {
            throw new UnsupportedOperationException("Only a bookmark can be moved, to a group");
        }
        var name = requireValidName(target.get(1));
        synchronized (groups) {
            var from = groups.get(requireGroupIndex(sourceUri, source.get(0)));
            var to = groups.get(requireGroupIndex(targetUri, target.get(0)));
            var position = requireBookmarkIndex(sourceUri, from, source.get(1));
            var existing = indexOfBookmark(to.getBookmarks(), name);
            // in the same group the bookmark doesn't clash with itself
            if (existing >= 0 && !(from == to && existing == position)) {
                throw new FileAlreadyExistsException(targetUri.toString());
            }
            var movedTarget = targetOf(from.getBookmarks().get(position));
            if (from != to && movedTarget != null && hasTarget(to, movedTarget, -1)) {
                throw targetTaken(to, movedTarget);
            }
            var bookmark = from.getBookmarks().remove(position);
            var moved = new Bookmark(name, bookmark.uri(), bookmark.modified());
            to.getBookmarks().add(moved);
            var now = System.currentTimeMillis();
            from.setModified(now);
            to.setModified(now);
            unindex(from.getName(), bookmark);
            index(to.getName(), moved);
        }
        listenerSupport.notifyListeners(sourceUri, FileOperations.DELETE, operationType);
        listenerSupport.notifyListeners(linkUri(target.get(0), name), FileOperations.CREATE, operationType);
    }

    @Override
    public boolean refersToStorage(URI uri) {
        return ROOT_URI.getScheme().equals(uri.getScheme());
    }

    @Override
    public void writeFile(URI uri, String content, Charset charset, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public String readFile(URI uri, Charset charset, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public void writeFile(URI uri, byte[] content, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public byte[] readFile(URI uri, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public byte[] readFileHeader(URI uri, int size, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public InputStream openInputStream(URI uri, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public OutputStream openOutputStream(URI uri, OperationType operationType) {
        throw new UnsupportedOperationException(UNSUPPORTED_MESSAGE);
    }

    @Override
    public void delete(URI uri, OperationType operationType) throws NoSuchFileException {
        var segments = requireParsed(uri);
        if (segments.isEmpty() || segments.size() > 2) {
            throw new UnsupportedOperationException("Only a group or a bookmark can be deleted");
        }
        synchronized (groups) {
            var index = requireGroupIndex(uri, segments.get(0));
            if (segments.size() == 1) {
                var group = groups.remove(index);
                group.getBookmarks().forEach(b -> unindex(group.getName(), b));
            } else {
                var group = groups.get(index);
                var position = requireBookmarkIndex(uri, group, segments.get(1));
                unindex(group.getName(), group.getBookmarks().remove(position));
                group.setModified(System.currentTimeMillis());
            }
        }
        listenerSupport.notifyListeners(uri, FileOperations.DELETE, operationType);
    }

    @Override
    public void notifyOperation(URI uri, FileOperation operation, OperationType operationType) {
        listenerSupport.notifyListeners(uri, operation, operationType);
    }

    @Override
    public void addListener(StorageListener listener) {
        listenerSupport.addListener(listener);
    }

    @Override
    public void removeListener(StorageListener listener) {
        listenerSupport.removeListener(listener);
    }

    @Override
    public void restore(Path file) throws Exception {
        var read = new BookmarksReader().read(file);
        var restored = new ArrayList<BookmarkGroup>();
        for (var data : read) {
            String name;
            try {
                name = requireValidName(data.getName());
            } catch (IllegalArgumentException ex) {
                continue;
            }
            if (restored.stream().anyMatch(g -> g.getName().equals(name))) {
                continue;
            }
            var bookmarks = new ArrayList<Bookmark>();
            for (var bookmark : data.getBookmarks()) {
                try {
                    var bookmarkName = requireValidName(bookmark.name());
                    var target = targetOf(bookmark);
                    // a group keeps one bookmark of a name and one of a directory, the first of them
                    if (bookmarks.stream().noneMatch(b -> b.name().equals(bookmarkName)
                            || (target != null && target.equals(targetOf(b))))) {
                        bookmarks.add(new Bookmark(bookmarkName, bookmark.uri(), bookmark.modified()));
                    }
                } catch (IllegalArgumentException ex) {
                    continue;
                }
            }
            restored.add(new BookmarkGroup(name, bookmarks, data.getModified()));
        }
        synchronized (groups) {
            groups.clear();
            groups.addAll(restored);
            reindex();
        }
        listenerSupport.notifyListeners(ROOT_URI, FileOperations.UPDATE, OperationType.SECONDARY);
    }

    @Override
    public List<StorageFile> getLinks(URI target) {
        var result = new ArrayList<StorageFile>();
        synchronized (groups) {
            var uris = linksByTarget.get(normalizeTarget(target));
            if (uris == null) {
                return result;
            }
            // the map keeps the order of the changes, the result follows the order of the groups, each of which holds
            // one bookmark of a target
            var filesByGroupIndex = new TreeMap<Integer, StorageFile>();
            for (var uri : uris) {
                var segments = parse(uri);
                if (segments == null || segments.size() != 2) {
                    continue;
                }
                var groupIndex = indexOfGroup(segments.get(0));
                if (groupIndex < 0) {
                    continue;
                }
                var group = groups.get(groupIndex);
                var index = indexOfBookmark(group.getBookmarks(), segments.get(1));
                var file = index < 0 ? null : buildLinkFile(group, index);
                if (file != null) {
                    filesByGroupIndex.put(groupIndex, file);
                }
            }
            result.addAll(filesByGroupIndex.values());
        }
        return result;
    }

    @Override
    public void save(Path file) throws Exception {
        // the groups are changed in place, so they are written under the lock
        synchronized (groups) {
            new BookmarksWriter().write(groups, file);
        }
    }

    /**
     * Builds the map of the bookmarks by target anew from all the groups; called under the lock.
     */
    private void reindex() {
        linksByTarget.clear();
        for (var group : groups) {
            for (var bookmark : group.getBookmarks()) {
                index(group.getName(), bookmark);
            }
        }
    }

    /**
     * Adds a bookmark of the group to the map of the bookmarks by target; called under the lock.
     */
    private void index(String groupName, Bookmark bookmark) {
        var target = targetOf(bookmark);
        if (target != null) {
            linksByTarget.computeIfAbsent(target, k -> new ArrayList<>()).add(linkUri(groupName, bookmark.name()));
        }
    }

    /**
     * Removes a bookmark of the group from the map of the bookmarks by target; called under the lock.
     */
    private void unindex(String groupName, Bookmark bookmark) {
        var target = targetOf(bookmark);
        if (target == null) {
            return;
        }
        var uris = linksByTarget.get(target);
        if (uris != null) {
            uris.remove(linkUri(groupName, bookmark.name()));
            if (uris.isEmpty()) {
                linksByTarget.remove(target);
            }
        }
    }

    private int indexOfGroup(String name) {
        for (var i = 0; i < groups.size(); i++) {
            if (groups.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    private int requireGroupIndex(URI uri, String name) throws NoSuchFileException {
        var index = indexOfGroup(name);
        if (index < 0) {
            throw new NoSuchFileException(uri.toString());
        }
        return index;
    }

    private int requireBookmarkIndex(URI uri, BookmarkGroup group, String name) throws NoSuchFileException {
        var index = indexOfBookmark(group.getBookmarks(), name);
        if (index < 0) {
            throw new NoSuchFileException(uri.toString());
        }
        return index;
    }

    private StorageFile requireLinkFile(URI uri, BookmarkGroup group, int index) throws NoSuchFileException {
        var file = buildLinkFile(group, index);
        if (file == null) {
            throw new NoSuchFileException(uri.toString());
        }
        return file;
    }

    private void addGroups(List<StorageFile> result) {
        for (var i = 0; i < groups.size(); i++) {
            result.add(buildGroupFile(groups.get(i)));
        }
    }

    private void addLinks(List<StorageFile> result, BookmarkGroup group) {
        for (var i = 0; i < group.getBookmarks().size(); i++) {
            var file = buildLinkFile(group, i);
            if (file != null) {
                result.add(file);
            }
        }
    }

    private DefaultStorageFile buildDirectory(String name, URI uri) {
        var file = new DefaultStorageFile();
        file.setStorage(this);
        file.setEntryType(FileEntryType.DIRECTORY);
        file.setName(name);
        file.setUri(uri);
        file.setVirtual(true);
        return file;
    }

    private StorageFile buildGroupFile(BookmarkGroup group) {
        var file = buildDirectory(group.getName(), groupUri(group.getName()));
        file.setModifiedTime(timeOf(group.getModified()));
        return file;
    }

    /**
     * Builds the link of the bookmark at the index: it states the directory the bookmark leads to, and the second
     * phase finds it. Returns {@code null} if the URI of the bookmark is not valid.
     */
    private @Nullable StorageFile buildLinkFile(BookmarkGroup group, int index) {
        var bookmark = group.getBookmarks().get(index);
        URI target;
        try {
            target = new URI(bookmark.uri());
        } catch (URISyntaxException ex) {
            return null;
        }
        // the bookmark leads to a directory, which the second phase finds in its own storage; until then a virtual
        // directory stands for it, as this storage knows no other storage, and the bookmark is pending
        var placeholder = new DefaultStorageFile();
        placeholder.setStorage(this);
        placeholder.setEntryType(FileEntryType.DIRECTORY);
        placeholder.setName(bookmark.name());
        placeholder.setUri(target);
        placeholder.setVirtual(true);
        var link = new DefaultEntryLink();
        link.setTargetUri(target);
        link.setResolvedUri(target);
        link.setTarget(placeholder);
        var file = new DefaultStorageFile();
        file.setStorage(this);
        file.setEntryType(FileEntryType.LINK);
        file.setName(bookmark.name());
        file.setUri(linkUri(group.getName(), bookmark.name()));
        file.setVirtual(true);
        file.setLink(link);
        file.setModifiedTime(timeOf(bookmark.modified()));
        file.setState(FileState.PENDING);
        return file;
    }
}
