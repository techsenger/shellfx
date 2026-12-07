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

package com.techsenger.shellfx.storage.ui.chooser;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.base.async.FileProvider;
import com.techsenger.shellfx.storage.base.async.FileRefiner;
import com.techsenger.shellfx.storage.base.async.TwoPhaseSortPolicy;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.place.CustomPlaceGroup;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The parameters shared by the chooser dialogs.
 *
 * @author Pavel Castornii
 */
public class ChooserDialogParams extends DialogParams {

    private final FileStorageRegistry storageRegistry;

    private final ConfigManager configManager;

    private @Nullable FileProvider fileProvider;

    private @Nullable FileRefiner fileRefiner;

    private TwoPhaseSortPolicy twoPhaseSortPolicy = TwoPhaseSortPolicy.AFTER_FIRST_PHASE;

    private @Nullable URI directory;

    private List<CustomPlaceGroup> customGroups = new ArrayList<>();

    /**
     * Creates the parameters.
     *
     * @param config the config of the dialog
     * @param windowType the type of the window
     * @param settings the settings
     * @param storageRegistry the registry of the storages the user can choose from and that the places list
     * @param configManager the manager that gives the configs of the dialogs the dialog opens
     */
    public ChooserDialogParams(ChooserDialogConfig config, WindowType windowType,
            ShellSettings settings, FileStorageRegistry storageRegistry, ConfigManager configManager) {
        super(config, windowType, settings);
        this.storageRegistry = storageRegistry;
        this.configManager = configManager;
    }

    public FileStorageRegistry getStorageRegistry() {
        return storageRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public @Nullable FileProvider getFileProvider() {
        return fileProvider;
    }

    /**
     * Sets the provider that loads the files of the directories the dialog shows. It can't be changed once the dialog
     * is opened.
     *
     * @param fileProvider the provider, or {@code null} for the default one over the storages
     */
    public void setFileProvider(@Nullable FileProvider fileProvider) {
        this.fileProvider = fileProvider;
    }

    public @Nullable FileRefiner getFileRefiner() {
        return fileRefiner;
    }

    /**
     * Sets the refiner that does the second phase for the files that need it. It can't be changed once the dialog is
     * opened.
     *
     * @param fileRefiner the refiner, or {@code null} for the default one over the storages
     */
    public void setFileRefiner(@Nullable FileRefiner fileRefiner) {
        this.fileRefiner = fileRefiner;
    }

    public TwoPhaseSortPolicy getTwoPhaseSortPolicy() {
        return twoPhaseSortPolicy;
    }

    /**
     * Sets when the files are sorted automatically if a second phase refines them, which only some files have. It
     * can't be changed once the dialog is opened.
     *
     * @param twoPhaseSortPolicy the policy, {@code AFTER_FIRST_PHASE} by default
     */
    public void setTwoPhaseSortPolicy(TwoPhaseSortPolicy twoPhaseSortPolicy) {
        this.twoPhaseSortPolicy = twoPhaseSortPolicy;
    }

    public @Nullable URI getDirectory() {
        return directory;
    }

    /**
     * Sets the directory the dialog opens in. If it is not set or can't be opened, the home directory is opened.
     *
     * @param directory the URI of the directory, or {@code null} for the home directory
     */
    public void setDirectory(@Nullable URI directory) {
        this.directory = directory;
    }

    public List<CustomPlaceGroup> getCustomGroups() {
        return customGroups;
    }

    /**
     * Sets the groups of places of the application the dialog shows after the storages, in the order of the list. The
     * groups stay the application's own, and the changes of their places are shown while the dialog is open.
     *
     * @param customGroups the groups of the application
     */
    public void setCustomGroups(List<CustomPlaceGroup> customGroups) {
        this.customGroups = customGroups;
    }

    @Override
    public ChooserDialogConfig getConfig() {
        return (ChooserDialogConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(getConfig());
        Objects.requireNonNull(storageRegistry);
        Objects.requireNonNull(configManager);
        Objects.requireNonNull(twoPhaseSortPolicy);
        Objects.requireNonNull(customGroups);
    }
}
