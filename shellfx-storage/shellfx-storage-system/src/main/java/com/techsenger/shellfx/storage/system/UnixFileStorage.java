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

package com.techsenger.shellfx.storage.system;

import com.techsenger.drivekit.core.DriveDetector;
import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.StorageIconProvider;
import com.techsenger.toolkit.core.function.Factory;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.List;
import javax.swing.filechooser.FileSystemView;

/**
 *
 * @author Pavel Castornii
 */
public class UnixFileStorage extends AbstractSystemFileStorage {

    /**
     * Discovers and returns all system storages available on the current Unix machine.
     *
     * <p>Each place found by {@link DriveDetector#detect()} is wrapped in a {@link UnixFileStorage} instance: on Linux
     * every mounted file system, on the other systems the root of the file system. The display name is the label of
     * the volume, if it has one, otherwise it is obtained from
     * {@link FileSystemView#getSystemDisplayName(java.io.File)}.
     *
     * @param fileFactory the factory used to create file entries, must not be {@code null}
     * @return a mutable list of system storages, never {@code null}, may be empty
     */
    public static List<FileStorage> createSystemStorages(Factory<? extends DefaultStorageFile> fileFactory) {
        List<FileStorage> result = new ArrayList<>();
        FileSystemView fsv = FileSystemView.getFileSystemView();
        for (var drive : DriveDetector.detect()) {
            if (!DriveUtils.isShown(drive)) {
                continue;
            }
            var type = DriveUtils.toStorageType(drive.getType());
            var name = drive.getLabel().isEmpty()
                    ? fsv.getSystemDisplayName(drive.getRoot().toFile()) : drive.getLabel();
            FileStorage storage = new UnixFileStorage(
                    type,
                    name,
                    drive.getRoot().toUri(),
                    drive.getId(),
                    fileFactory,
                    new DefaultStorageIconProvider(type));
            result.add(storage);
        }
        return result;
    }

    private final boolean posixSupported;

    public UnixFileStorage(FileStorageType type, String name, URI rootUri, String id,
            Factory<? extends DefaultStorageFile> fileFactory, StorageIconProvider iconProvider) {
        super(type, name, rootUri, id, fileFactory, iconProvider);
        this.posixSupported = Paths.get(rootUri).getFileSystem().supportedFileAttributeViews().contains("posix");
    }

    @Override
    protected void populateFile(DefaultStorageFile file, Path entryPath, BasicFileAttributes attrs) {
        super.populateFile(file, entryPath, attrs);
        var executable = false;
        if (attrs.isRegularFile() && attrs instanceof PosixFileAttributes posixAttributes) {
            var permissions = posixAttributes.permissions();
            executable = permissions.contains(PosixFilePermission.OWNER_EXECUTE)
                    || permissions.contains(PosixFilePermission.GROUP_EXECUTE)
                    || permissions.contains(PosixFilePermission.OTHERS_EXECUTE);
        }
        file.setExecutable(executable);
    }

    @Override
    BasicFileAttributes readAttributes(Path entryPath) throws IOException {
        // asking for the basic attributes would return a wrapper without the permissions; a file system that has
        // no POSIX attributes (e.g. an in-memory one) can only give the basic ones
        if (posixSupported) {
            return Files.readAttributes(entryPath, PosixFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        return super.readAttributes(entryPath);
    }
}
