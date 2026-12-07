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
import java.net.URI;
import java.util.Objects;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Default implementation of {@link StorageFile}.
 *
 * <p>Instances are created by {@link FileStorage} implementations via their factory methods. This class is designed to
 * be subclassed when additional application-level metadata needs to be attached to a file entry (e.g. a semantic
 * content entryType for UI purposes).
 *
 * @author Pavel Castornii
 */
public class DefaultStorageFile implements StorageFile {

    /**
     * Casts the file to a writable one, so that its values can be set.
     *
     * @param file the file to write to
     * @return the same file
     * @throws IllegalArgumentException if the file is not a {@code DefaultStorageFile}
     */
    public static DefaultStorageFile cast(StorageFile file) {
        if (!(file instanceof DefaultStorageFile defaultFile)) {
            throw new IllegalArgumentException("Only DefaultStorageFile can be written to: " + file);
        }
        return defaultFile;
    }

    private FileStorage storage;

    private FileEntryType entryType;

    private URI uri;

    private final ReadOnlyObjectWrapper<@Nullable Long> size = new ReadOnlyObjectWrapper<>();

    private String name;

    private final ReadOnlyObjectWrapper<@Nullable Long> modifiedTime = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyObjectWrapper<FileState> state = new ReadOnlyObjectWrapper<>(FileState.READY);

    private @Nullable Class<? extends IOException> failure;

    private @Nullable Long createdTime;

    private boolean hidden;

    private boolean virtual;

    private boolean root;

    private @Nullable EntryLink link;

    private boolean parentEntry;

    private boolean executable;

    private final ReadOnlyObjectWrapper<@Nullable FileType> type = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyStringWrapper mimeType = new ReadOnlyStringWrapper();

    private final BooleanProperty marked = new SimpleBooleanProperty(this, "marked");

    /**
     * Constructs an empty {@code DefaultStorageFile}. Fields should be populated by the
     * {@link FileStorage} factory method immediately after construction.
     */
    public DefaultStorageFile() {

    }

    @Override
    public FileStorage getStorage() {
        return storage;
    }

    @Override
    public FileEntryType getEntryType() {
        return entryType;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public URI getUri() {
        return uri;
    }

    @Override
    public @Nullable Long getSize() {
        return size.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable Long> sizeProperty() {
        return size.getReadOnlyProperty();
    }

    @Override
    public @Nullable Long getModifiedTime() {
        return modifiedTime.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable Long> modifiedTimeProperty() {
        return modifiedTime.getReadOnlyProperty();
    }

    @Override
    public FileState getState() {
        return state.get();
    }

    @Override
    public ReadOnlyObjectProperty<FileState> stateProperty() {
        return state.getReadOnlyProperty();
    }

    @Override
    public @Nullable Class<? extends IOException> getFailure() {
        return failure;
    }

    public @Nullable Long getCreatedTime() {
        return createdTime;
    }

    @Override
    public boolean isHidden() {
        return hidden;
    }

    @Override
    public boolean isVirtual() {
        return virtual;
    }

    @Override
    public boolean isRoot() {
        return root;
    }

    @Override
    public @Nullable EntryLink getLink() {
        return link;
    }

    @Override
    public boolean isParentEntry() {
        return parentEntry;
    }

    @Override
    public boolean isExecutable() {
        return executable;
    }

    @Override
    public @Nullable FileType getType() {
        return type.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable FileType> typeProperty() {
        return type.getReadOnlyProperty();
    }

    @Override
    public @Nullable String getMimeType() {
        return mimeType.get();
    }

    @Override
    public ReadOnlyStringProperty mimeTypeProperty() {
        return mimeType.getReadOnlyProperty();
    }

    @Override
    public boolean isMarked() {
        return marked.get();
    }

    @Override
    public void setMarked(boolean marked) {
        this.marked.set(marked);
    }

    @Override
    public BooleanProperty markedProperty() {
        return marked;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 29 * hash + Objects.hashCode(this.storage);
        hash = 29 * hash + Objects.hashCode(this.entryType);
        hash = 29 * hash + Objects.hashCode(this.uri);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final DefaultStorageFile other = (DefaultStorageFile) obj;
        if (!Objects.equals(this.storage, other.storage)) {
            return false;
        }
        if (this.entryType != other.entryType) {
            return false;
        }
        return Objects.equals(this.uri, other.uri);
    }

    @Override
    public String toString() {
        return "DefaultStorageFile[" + "storage=" + storage + ", entryType=" + entryType + ", uri=" + uri
                + ", size=" + getSize() + ", name=" + name + ", modifiedTime=" + getModifiedTime()
                + ", state=" + getState() + ", createdTime=" + createdTime + ", hidden=" + hidden
                + ", virtual=" + virtual + ']';
    }

    /**
     * Sets the name of this entry.
     *
     * @param name the entry name, must not be {@code null}
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the storage that owns this entry.
     *
     * @param storage the storage, must not be {@code null}
     */
    public void setStorage(FileStorage storage) {
        this.storage = storage;
    }

    /**
     * Sets the structural entry entryType.
     *
     * @param type the entry entryType, must not be {@code null}
     */
    public void setEntryType(FileEntryType type) {
        this.entryType = type;
    }

    /**
     * Sets the URI of this entry.
     *
     * @param uri the URI, must not be {@code null}
     */
    public void setUri(URI uri) {
        this.uri = uri;
    }

    /**
     * Sets the size of this entry in bytes.
     *
     * @param size size in bytes, or {@code null} if not applicable
     */
    public void setSize(@Nullable Long size) {
        this.size.set(size);
    }

    /**
     * Sets the last-modified timestamp in milliseconds since the Unix epoch.
     *
     * @param modifiedTime milliseconds since the Unix epoch, or {@code null} if unavailable
     */
    public void setModifiedTime(@Nullable Long modifiedTime) {
        this.modifiedTime.set(modifiedTime);
    }

    /**
     * Makes the data of this entry pending or ready and forgets an earlier failure.
     *
     * @param state the new state
     * @throws IllegalArgumentException if the state is {@link FileState#FAILED}, which is set with its failure
     */
    public void setState(FileState state) {
        if (state == FileState.FAILED) {
            throw new IllegalArgumentException("A failed state is set together with its failure");
        }
        this.failure = null;
        this.state.set(state);
    }

    /**
     * Marks this entry as one that couldn't be completed.
     *
     * @param failure the class of the exception the entry couldn't be completed with
     */
    public void setFailed(Class<? extends IOException> failure) {
        // the failure is known before the listeners of the state are told
        this.failure = failure;
        this.state.set(FileState.FAILED);
    }

    /**
     * Sets the creation timestamp of this entry in milliseconds since the Unix epoch (January 1, 1970, 00:00:00 UTC).
     *
     * @param createdTime creation time in milliseconds since the Unix epoch,
     *        or {@code null} if the value is unavailable
     */
    public void setCreatedTime(@Nullable Long createdTime) {
        this.createdTime = createdTime;
    }

    /**
     * Sets whether this entry is hidden.
     *
     * @param hidden {@code true} if this entry is hidden
     */
    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    /**
     * Sets whether this entry is virtual.
     *
     * @param virtual {@code true} if this entry has no real backing on the storage
     */
    public void setVirtual(boolean virtual) {
        this.virtual = virtual;
    }

    /**
     * Sets whether this entry is the root directory of its storage.
     *
     * @param root {@code true} if this entry is the root directory
     */
    public void setRoot(boolean root) {
        this.root = root;
    }

    /**
     * Sets what this entry points to.
     *
     * @param link the target of a link entry, or {@code null} if this is not a link or the path it points
     *     to is unknown
     */
    public void setLink(@Nullable EntryLink link) {
        this.link = link;
    }

    /**
     * Sets whether this entry represents the parent directory entry of a listing.
     *
     * @param parentEntry {@code true} if this entry is the parent directory entry
     */
    public void setParentEntry(boolean parentEntry) {
        this.parentEntry = parentEntry;
    }

    /**
     * Sets whether this entry is a regular file that can be run.
     *
     * @param executable {@code true} if this entry is executable
     */
    public void setExecutable(boolean executable) {
        this.executable = executable;
    }

    /**
     * Sets the type of the content of this entry.
     *
     * @param type the type, or {@code null} if this is not a regular file or the type is not resolved yet
     */
    public void setType(@Nullable FileType type) {
        this.type.set(type);
    }

    /**
     * Sets the MIME type of the content of this entry.
     *
     * @param mimeType the MIME type, or {@code null} if this is not a regular file or it is not resolved yet
     */
    public void setMimeType(@Nullable String mimeType) {
        this.mimeType.set(mimeType);
    }
}
