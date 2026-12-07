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

package com.techsenger.shellfx.storage.base;

import com.techsenger.annotations.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotLinkException;
import java.util.List;
import java.util.Set;

/**
 * Represents a storage backend that provides access to a hierarchical file system.
 *
 * <p>A {@code FileStorage} abstracts over different storage technologies (local file system, FTP, Google Drive, etc.)
 * and exposes a uniform API for listing, reading, writing, and navigating file entries.
 *
 * <p><b>Naming.</b> "File" in most of this interface's own names ({@code FileStorage}, {@link #getFiles(URI)},
 * {@link #getFile(URI)}, {@link StorageFile}) is used generically, for an entry of either structural kind - a
 * directory is a "file" in that sense too. "Directory" always means specifically the
 * {@link FileEntryType#DIRECTORY} kind, as opposed to {@link FileEntryType#FILE} (a regular, non-directory
 * entry) - so the same word "file" is narrower at the {@link FileEntryType} level than it is at most of this
 * interface's own methods. {@link #createFile}, like {@link #writeFile(URI, byte[])}/{@link #readFile(URI)},
 * is one of the exceptions: it uses "file" in the narrower, {@link FileEntryType#FILE}-only sense. One
 * consequence of the generic sense: {@link #getDirectories(URI)} exists as a narrower, explicitly-filtered
 * alternative to {@link #getFiles(URI)} for callers (e.g. a directory tree) that only need subdirectories, so
 * a storage need not fetch every regular file's metadata just to answer them.
 *
 * <p>Every storage has a single root URI returned by {@link #getUri()}. All URIs passed to
 * or returned by this interface must be within that root.
 *
 * <p><b>EAFP.</b> A storage follows the EAFP principle (Easier to Ask for Forgiveness than Permission): it performs
 * the requested operation right away and, only if the operation fails, investigates the reason and reports it with
 * the most specific exception, such as {@link NoSuchFileException} or {@link AccessDeniedException}, even when the
 * underlying backend reports it as a plain {@link IOException}. It does not check beforehand that the entry
 * exists or that the permissions suffice (LBYL, "look before you leap"). The reasons are:
 * <ul>
 * <li>A successful operation, the overwhelmingly common case, costs exactly one request to the backend. Every
 * pre-check is an extra request, which adds up in bulk operations over thousands of entries and is expensive for a
 * remote storage, where each request is a network round trip.</li>
 * <li>A pre-check can be outdated by the time the operation runs, because another process may delete or lock the
 * entry in between. The state found after a failure is the state the operation really failed on.</li>
 * <li>The caller sees one failure path: whatever went wrong is thrown as an exception, whether or not the backend
 * would have detected it by itself.</li>
 * </ul>
 * The only exception is a check that cannot be made afterwards, because the operation would not fail but do
 * something unwanted, for instance silently replacing an existing entry.
 *
 * <p><b>Listeners.</b> Every method that reaches the storage takes an {@link OperationType} and, once the operation
 * has succeeded, reports it to the {@link StorageListener}s of the storage: {@link FileOperations#LIST} for the
 * listing methods and for looking up an entry (for the requested URI), {@link FileOperations#CREATE},
 * {@link FileOperations#UPDATE} (for the new URI), {@link FileOperations#READ}, {@link FileOperations#WRITE} and
 * {@link FileOperations#DELETE}. A failed operation is not reported.
 *
 * <p><b>Appearance.</b> A storage is loaded dynamically, so only it knows what its icon is, given by
 * {@link #getIconProvider()}. How the icon is painted and whether a root is shown as the storage is up to the view,
 * which does it with a storage decorator. The files of every storage share one model and are styled centrally, by
 * file resolvers, which know nothing of the storage.
 *
 * @author Pavel Castornii
 */
public interface FileStorage {

    /**
     * Returns the type of this storage (e.g. local, FTP, cloud).
     *
     * @return the storage type, never {@code null}
     */
    FileStorageType getType();

    /**
     * Returns the category this storage belongs to.
     *
     * @return the category, never {@code null}
     */
    StorageCategory getCategory();

    /**
     * Returns the root URI of this storage. All entries managed by this storage have URIs that
     * are descendants of this URI.
     *
     * @return the root URI, never {@code null}
     */
    URI getUri();

    /**
     * Returns a human-readable name of this storage suitable for display in the UI.
     *
     * <p>Examples: {@code "Disk C:"} on Windows, {@code "/"} on Linux, {@code "Google Drive"}.
     *
     * @return the name, never {@code null}
     */
    String getName();

    /**
     * Returns the provider of the icon of this storage, which a view that shows the storage itself, e.g. in a location
     * bar or as a root in a directory tree, takes the icon from.
     *
     * @return the provider, never {@code null}
     */
    StorageIconProvider getIconProvider();

    /**
     * Returns the converter between the URIs of this storage and the text of their locations.
     *
     * @return the converter, never {@code null}
     */
    LocationConverter getLocationConverter();

    /**
     * Returns the root directory entry of this storage.
     *
     * <p>The root may be either a real directory (e.g. on a network drive) or a virtual placeholder (e.g. a local
     * file system root that does not physically exist as a standalone directory entry). The storage creates it
     * with {@link StorageFile#isRoot()} set.
     *
     * @return the root entry, never {@code null}
     */
    StorageFile getRoot();

    /**
     * Returns the direct subdirectories of the directory identified by {@code uri}, excluding regular files.
     *
     * @param uri the URI of the directory to list
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return a list of direct subdirectories, never {@code null}, may be empty
     * @throws NoSuchFileException   if no directory exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission for the directory
     * @throws IOException           if an I/O error occurs
     */
    List<StorageFile> getDirectories(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Returns the direct children of the directory identified by {@code uri}.
     *
     * @param uri the URI of the directory to list
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return a list of direct children, never {@code null}, may be empty
     * @throws NoSuchFileException   if no directory exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission for the directory
     * @throws IOException           if an I/O error occurs
     */
    List<StorageFile> getFiles(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Returns all descendants of the directory identified by {@code uri}, traversing
     * subdirectories recursively.
     *
     * <p>The order is guaranteed: a directory always appears in the list before its contents.
     * The directory at {@code uri} itself is not included in the result.
     *
     * @param uri the URI of the root directory for the recursive traversal
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return an ordered list of all descendants, never {@code null}, may be empty
     * @throws NoSuchFileException   if no directory exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission for the directory
     * @throws IOException           if an I/O error occurs
     */
    List<StorageFile> getFilesRecursively(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Returns the file entry at the given URI.
     *
     * @param uri the URI of the entry to retrieve
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the file entry, never {@code null}
     * @throws NoSuchFileException   if no entry exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws InvalidFileException  if the entry exists on the storage but cannot be represented
     *                               as a valid {@link StorageFile} in the current environment
     *                               (e.g. a {@code Thumbs.db:encryptable} path on Linux)
     * @throws IOException           if an I/O error occurs
     */
    StorageFile getFile(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, InvalidFileException, IOException;

    /**
     * Returns the parent directory of the given file entry with full metadata loaded from storage.
     * <p>
     * If the given file represents the storage root directory, {@code null} is returned.
     * </p>
     *
     * @param file the file whose parent directory to retrieve
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the parent directory, or {@code null} if {@code file} is the storage root directory
     * @throws NoSuchFileException if the parent directory does not exist
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException if an I/O error occurs
     */
    @Nullable StorageFile getParent(StorageFile file, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Returns the parent directory of the file identified by the given URI with full metadata loaded from storage.
     * <p>
     * If the given URI represents the storage root directory, {@code null} is returned.
     * </p>
     *
     * @param uri the URI of the file whose parent directory to retrieve
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the parent directory, or {@code null} if the given URI represents the storage root directory
     * @throws NoSuchFileException if the parent directory does not exist
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException if an I/O error occurs
     */
    @Nullable StorageFile getParent(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Returns the whole chain of entries leading to the entry at {@code uri}, from the storage root down to the
     * entry itself, which is the last element.
     *
     * <p>All elements except the last are always directories. The last one is the entry at {@code uri} itself, so it
     * is a directory if {@code uri} points to a directory, and a file if it points to a file. If {@code uri} is the
     * storage URI, the chain is the root directory alone.
     *
     * <p>The operation may be very expensive, so the storage decides whether the elements are real entries or
     * {@link StorageFile#isVirtual() virtual} ones without data. A virtual element is guaranteed to have only its
     * name, URI and entry type.
     *
     * @param uri the URI of the entry the chain ends with
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the chain starting with the root directory and ending with the entry at {@code uri}, never
     *     {@code null} or empty
     * @throws NoSuchFileException   if no entry exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission for one of the directories
     * @throws IOException           if an I/O error occurs
     */
    List<StorageFile> getHierarchy(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Creates a new directory at the given URI. Only one directory level is created; the parent
     * directory must already exist.
     *
     * @param uri the URI of the directory to create
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException        if the parent directory does not exist
     * @throws FileAlreadyExistsException if an entry already exists at {@code uri}
     * @throws AccessDeniedException      if the caller lacks write permission for the parent
     * @throws IOException                if an I/O error occurs
     */
    void createDirectory(URI uri, OperationType operationType)
            throws NoSuchFileException, FileAlreadyExistsException, AccessDeniedException, IOException;

    /**
     * Creates a new, empty regular file with real backing on this storage - the only way to do so, since
     * {@link #writeFile(URI, byte[])}/{@link #writeFile(URI, String, Charset)} always require content. Like
     * {@link #writeFile(URI, byte[])} and unlike {@link #createDirectory(URI)}/{@link #createVirtual}, this
     * method only ever creates a {@link FileEntryType#FILE} entry - never a directory or a symbolic link, whose
     * creation needs more than a name and a URI (a symbolic link needs a target, which this method has no
     * parameter for).
     *
     * @param uri  the URI of the file to create
     * @param name the name of the file to create
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the created file, never {@code null}
     * @throws NoSuchFileException        if the parent directory does not exist
     * @throws FileAlreadyExistsException if an entry already exists at {@code uri}
     * @throws AccessDeniedException      if the caller lacks write permission for the parent
     * @throws IOException                if an I/O error occurs
     */
    StorageFile createFile(URI uri, String name, OperationType operationType)
            throws NoSuchFileException, FileAlreadyExistsException, AccessDeniedException, IOException;

    /**
     * Returns the kinds of links this storage can create with {@link #createLink}. A kind in the set may still fail
     * to be created when the system refuses it, for instance for the lack of a privilege.
     *
     * @return the kinds of links, empty if the storage creates no links
     */
    Set<LinkType> getSupportedLinks();

    /**
     * Creates a link that leads to the target. A soft link may lead to a target that does not exist; a hard link
     * needs an existing regular file of this storage.
     *
     * @param uri the URI of the link to create
     * @param linkType the kind of the link, one of the supported links
     * @param name the name of the link to create
     * @param target the URI of the entry the link leads to
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the created link, never {@code null}
     * @throws NoSuchFileException if the parent directory does not exist
     * @throws FileAlreadyExistsException if an entry already exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks write permission for the parent
     * @throws IOException if an I/O error occurs
     * @throws UnsupportedOperationException if the storage doesn't support the kind of the link
     * @throws IllegalArgumentException if the storage can't link to the target
     */
    StorageFile createLink(URI uri, LinkType linkType, String name, URI target, OperationType operationType)
            throws NoSuchFileException, FileAlreadyExistsException, AccessDeniedException, IOException;

    /**
     * Makes a soft link lead to another target, keeping its name and its place. Reported as
     * {@link FileOperations#UPDATE}.
     *
     * @param uri the URI of the soft link
     * @param target the URI of the entry the link leads to after the change
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException if no entry exists at {@code uri}
     * @throws NotLinkException if the entry at {@code uri} is not a soft link
     * @throws AccessDeniedException if the caller lacks write permission
     * @throws IOException if an I/O error occurs
     * @throws UnsupportedOperationException if the storage creates no soft links
     * @throws IllegalArgumentException if the storage can't link to the target
     */
    void updateLinkTarget(URI uri, URI target, OperationType operationType)
            throws NoSuchFileException, NotLinkException, AccessDeniedException, IOException;

    /**
     * Creates a virtual entry that has no real backing on this storage.
     *
     * <p>Virtual entries are used as lightweight placeholders — for example, a parent directory
     * inferred from a child URI, or a temporary entry pending a create operation.
     *
     * @param uri       the URI of the virtual entry
     * @param entryType the structural type of the virtual entry
     * @param name      the name of the virtual entry
     * @return the virtual entry, never {@code null}
     */
    StorageFile createVirtual(@Nullable URI uri, FileEntryType entryType, String name);

    /**
     * Renames the entry at {@code uri} to {@code newName}: a file, a directory or a link, which keeps its target.
     * The entry stays in its parent directory, and is reported as {@link FileOperations#UPDATE} for its new URI.
     *
     * @param uri     the URI of the entry to rename
     * @param newName the new name (not a full path, just the file name)
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException        if no entry exists at {@code uri}
     * @throws FileAlreadyExistsException if an entry with {@code newName} already exists in the
     *                                    same directory
     * @throws AccessDeniedException      if the caller lacks write permission
     * @throws IOException                if an I/O error occurs
     */
    void renameFile(URI uri, String newName, OperationType operationType)
            throws NoSuchFileException, FileAlreadyExistsException, AccessDeniedException, IOException;

    /**
     * Returns {@code true} if the given URI refers to a location within this storage.
     *
     * @param uri the URI to check
     * @return {@code true} if this storage owns the given URI, {@code false} otherwise
     */
    boolean refersToStorage(URI uri);

    /**
     * Writes text content to a file at {@code uri} using the given character set. If the file
     * already exists it is overwritten; if it does not exist it is created.
     *
     * @param uri     the URI of the file to write
     * @param content the text content to write
     * @param charset the character set to use for encoding
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws AccessDeniedException if the caller lacks write permission
     * @throws IOException           if an I/O error occurs
     */
    void writeFile(URI uri, String content, Charset charset, OperationType operationType)
            throws AccessDeniedException, IOException;

    /**
     * Reads the entire content of a text file at {@code uri} using the given character set.
     *
     * @param uri     the URI of the file to read
     * @param charset the character set to use for decoding
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the file content as a string, never {@code null}
     * @throws NoSuchFileException   if no file exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException           if an I/O error occurs
     */
    String readFile(URI uri, Charset charset, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Writes raw bytes to a file at {@code uri}. If the file already exists it is overwritten;
     * if it does not exist it is created.
     *
     * @param uri     the URI of the file to write
     * @param content the bytes to write
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws AccessDeniedException if the caller lacks write permission
     * @throws IOException           if an I/O error occurs
     */
    void writeFile(URI uri, byte[] content, OperationType operationType) throws AccessDeniedException, IOException;

    /**
     * Reads the entire content of a binary file at {@code uri}.
     *
     * @param uri the URI of the file to read
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the file content as a byte array, never {@code null}
     * @throws NoSuchFileException   if no file exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException           if an I/O error occurs
     */
    byte[] readFile(URI uri, OperationType operationType)
            throws NoSuchFileException, AccessDeniedException, IOException;

    /**
     * Reads the first {@code size} bytes of a file at {@code uri}, or all available bytes if the file is
     * smaller, reporting {@link FileOperations#READ}.
     *
     * @param uri the URI of the file to read
     * @param size maximum number of bytes to read
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return the file header bytes, never {@code null}
     * @throws NoSuchFileException if no file exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException if an I/O error occurs
     * @throws IllegalArgumentException if {@code size} is negative
     */
    byte[] readFileHeader(URI uri, int size, OperationType operationType) throws NoSuchFileException,
            AccessDeniedException, IOException;

    /**
     * Opens a stream for reading the raw content of the file at {@code uri}, reporting
     * {@link FileOperations#READ}; the caller is responsible for closing it. Intended for chunked,
     * progress-reporting reads of files too large to load via {@link #readFile(URI, OperationType)}.
     *
     * @param uri the URI of the file to read
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return an open input stream, never {@code null}
     * @throws NoSuchFileException if no file exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks read permission
     * @throws IOException if an I/O error occurs
     */
    InputStream openInputStream(URI uri, OperationType operationType) throws NoSuchFileException,
            AccessDeniedException, IOException;

    /**
     * Opens a stream for writing raw content to the file at {@code uri}, creating it if absent or truncating it
     * if present, reporting {@link FileOperations#WRITE}; the caller is responsible for closing it. Intended for
     * chunked, progress-reporting writes of files too large to write via
     * {@link #writeFile(URI, byte[], OperationType)}.
     *
     * @param uri the URI of the file to write
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @return an open output stream, never {@code null}
     * @throws AccessDeniedException if the caller lacks write permission
     * @throws IOException if an I/O error occurs
     */
    OutputStream openOutputStream(URI uri, OperationType operationType) throws AccessDeniedException,
            IOException;

    /**
     * Deletes the single file or empty directory at {@code uri}, reporting {@link FileOperations#DELETE};
     * does not recurse into non-empty directories.
     *
     * @param uri the URI of the entry to delete
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException if no entry exists at {@code uri}
     * @throws AccessDeniedException if the caller lacks write permission
     * @throws IOException if an I/O error occurs
     */
    void delete(URI uri, OperationType operationType) throws NoSuchFileException, AccessDeniedException,
            IOException;

    /**
     * Moves the file or directory at {@code sourceUri} to {@code targetUri} within this storage, in place and
     * without copying its content, reporting {@link FileOperations#DELETE} for the source and
     * {@link FileOperations#CREATE} for the target, both classified by {@code operationType}. The entry
     * may get a different name and parent directory; an existing target is never replaced. It is meant for a change
     * of the parent directory: a change of the name alone is a {@link #renameFile(URI, String, OperationType)}.
     *
     * <p>Fails with an {@link IOException} when the entry can't be moved in place (e.g. the target is on another
     * file system), leaving the source untouched - the caller then falls back to copying and deleting.
     *
     * @param sourceUri the URI of the entry to move.
     * @param targetUri the URI the entry should get; its parent directory must exist.
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException if the source or the parent directory of the target doesn't exist.
     * @throws FileAlreadyExistsException if an entry already exists at {@code targetUri}.
     * @throws AccessDeniedException if the caller lacks the permission to move the entry.
     * @throws IOException if the entry can't be moved in place or an I/O error occurs.
     */
    void move(URI sourceUri, URI targetUri, OperationType operationType) throws NoSuchFileException,
            FileAlreadyExistsException, AccessDeniedException, IOException;

    /**
     * Notifies this storage's listeners that {@code operation} was performed on the file at {@code uri} through
     * a channel outside this storage's own API (e.g. the OS's default application opening the file directly).
     *
     * @param uri the URI of the file it was performed on
     * @param operation the operation that was performed
     * @param operationType whether this was a directly user-initiated action or a step of bulk/internal
     *     machinery
     */
    void notifyOperation(URI uri, FileOperation operation, OperationType operationType);

    /**
     * Registers {@code listener}; it is notified of every {@link FileOperation} this storage performs from then on.
     * A storage may have several listeners at once.
     *
     * @param listener the listener to register
     */
    void addListener(StorageListener listener);

    /**
     * Unregisters {@code listener}; a no-op if it isn't currently registered.
     *
     * @param listener the listener to unregister
     */
    void removeListener(StorageListener listener);
}
