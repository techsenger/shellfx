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

package com.techsenger.shellfx.core;

import com.techsenger.shellfx.material.slot.MenuBarSlot;
import javafx.stage.Stage;

/**
 * Creates the components of this module with their default view models and views, already initialized, so that the
 * caller doesn't need to know how every view is built. A composer may use it in its {@code create*} methods.
 *
 * @author Pavel Castornii
 */
public final class CoreComponentFactory {

    /**
     * Creates the shell in a new stage, with the main menu built from what is registered for the given menu bar slot.
     *
     * @param context the context of the shell
     * @param menuBarSlot the slot of the main menu
     * @param params the params of the shell
     * @return the initialized view
     */
    public static DefaultShellView<?> createShell(ShellContext context, MenuBarSlot<? extends ShellView<?>> menuBarSlot,
            DefaultShellParams params) {
        var viewModel = new DefaultShellViewModel<>(params);
        var view = new DefaultShellView<>(viewModel, context, menuBarSlot);
        view.initialize();
        return view;
    }

    /**
     * Creates the shell in the given stage, with the main menu built from what is registered for the given menu bar
     * slot.
     *
     * @param context the context of the shell
     * @param stage the stage of the shell
     * @param menuBarSlot the slot of the main menu
     * @param params the params of the shell
     * @return the initialized view
     */
    public static DefaultShellView<?> createShell(ShellContext context, Stage stage,
            MenuBarSlot<? extends ShellView<?>> menuBarSlot, DefaultShellParams params) {
        var viewModel = new DefaultShellViewModel<>(params);
        var view = new DefaultShellView<>(viewModel, context, stage, menuBarSlot);
        view.initialize();
        return view;
    }

    private CoreComponentFactory() {
        // empty
    }
}
