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

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.drivekit.core.DriveMonitor;
import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.spi.SystemStorageService;
import com.techsenger.toolkit.core.os.OsUtils;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.filechooser.FileSystemView;

/**
 * Discovers the local disk volumes of the current machine as {@link FileStorage} instances. A volume found
 * again with nothing changed is given as the very instance given before, which is recognized by the identifier the
 * operating system keeps for the volume.
 *
 * @author Pavel Castornii
 */
public final class SystemStorageProvider implements SystemStorageService {

    private Map<String, FileStorage> storagesById = Map.of();

    @Override
    public synchronized @Unmodifiable List<FileStorage> getStorages() {
        var windows = OsUtils.isWindows();
        var fsv = FileSystemView.getFileSystemView();
        var result = new ArrayList<FileStorage>();
        var newStoragesById = new HashMap<String, FileStorage>();
        for (var drive : DriveMonitor.getDrives()) {
            if (!DriveUtils.isShown(drive)) {
                continue;
            }
            var rootUri = drive.getRoot().toUri();
            var id = drive.getId();
            var name = drive.getLabel().isEmpty()
                    ? fsv.getSystemDisplayName(drive.getRoot().toFile()) : drive.getLabel();
            var storage = createStorage(windows, DriveUtils.toStorageType(drive.getType()), name, rootUri, id);
            result.add(storage);
            newStoragesById.put(id, storage);
        }
        storagesById = newStoragesById;
        return List.copyOf(result);
    }

    private FileStorage createStorage(boolean windows, FileStorageType type, String displayName,
            URI rootUri, String id) {
        var iconProvider = new DefaultStorageIconProvider(type);
        FileStorage newStorage = windows
                ? new WindowsFileStorage(type, displayName, rootUri, id, DefaultStorageFile::new,
                        iconProvider)
                : new UnixFileStorage(type, displayName, rootUri, id, DefaultStorageFile::new,
                        iconProvider);
        // the same instance is given while nothing of the storage has changed, as it keeps its listeners
        var existing = storagesById.get(id);
        return existing != null && existing.equals(newStorage) ? existing : newStorage;
    }
}
