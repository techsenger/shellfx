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

package com.techsenger.shellfx.storage.ui;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.table.NamedTableColumn;
import com.techsenger.shellfx.material.table.TextFieldTableCell;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.FileDecorator;
import com.techsenger.toolkit.core.file.FileUtils;
import java.time.Year;
import java.util.Comparator;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;

/**
 * Builds the columns that show files, whose cells resolve the icon and the style of the files they are about to show.
 *
 * @author Pavel Castornii
 */
public class FileColumnBuilder {

    private final Font font;

    private final FileDecorator decorator;

    private final BundleRegistry bundleRegistry;

    public FileColumnBuilder(Font font, FileDecorator decorator, BundleRegistry bundleRegistry) {
        this.font = font;
        this.decorator = decorator;
        this.bundleRegistry = bundleRegistry;
    }

    /**
     * Builds name column.
     *
     * @return
     */
    public NamedTableColumn<StorageFile, StorageFile> buildNameColumn() {
        var nameColumn = new NamedTableColumn<StorageFile, StorageFile>(FileColumns.NAME,
                I18nUtils.getText(bundleRegistry, StorageUiBundle.NAME_COLUMN));
        nameColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper(data.getValue()));
        var converter = new FileStringConverter();
        nameColumn.setCellFactory(col -> new TextFieldTableCell<StorageFile, StorageFile>(converter) {

            private final FontIconView iconView = new FontIconView();

            private final Tooltip tooltip = new Tooltip();

            private final FileCellUpdater updater = new FileCellUpdater(file ->
                    DecorationCellUtils.updateDecoration(this, iconView, decorator.getDecoration(file)));

            {
                // the full name is shown only when the width of the column cuts it
                tooltipProperty().bind(textTruncatedProperty().map(truncated -> truncated ? tooltip : null));
            }

            @Override
            public void updateItem(StorageFile file, boolean empty) {
                super.updateItem(file, empty);
                if (file == null || empty) {
                    updater.unobserve();
                    DecorationCellUtils.updateStyles(this, iconView, null);
                    setGraphic(null);
                    setText(null);
                } else {
                    decorator.decorate(file);
                    updater.observe(file, decorator::decorationValue);
                    setGraphic(iconView);
                    setText(file.getName());
                    tooltip.setText(file.getName());
                }
            }

            @Override
            protected HBox buildEditGraphic() {
                var box = new HBox(iconView, getTextField());
                // the same gap as between the icon and the text, so the text does not move when the editing starts
                box.setSpacing(getGraphicTextGap());
                return box;
            }

            @Override
            protected void updateDisplay() {
                var file = getItem();
                if (file != null) {
                    setGraphic(iconView);
                    setText(file.getName());
                }
            }
        });
        nameColumn.setComparator(Comparator.comparing(StorageFile::getName, String.CASE_INSENSITIVE_ORDER));
        return nameColumn;
    }

    /**
     * Builds size column.
     *
     * @return
     */
    public NamedTableColumn<StorageFile, StorageFile> buildSizeColumn() {
        var sizeColumn = new NamedTableColumn<StorageFile, StorageFile>(FileColumns.SIZE,
                I18nUtils.getText(bundleRegistry, StorageUiBundle.SIZE_COLUMN));
        sizeColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper(data.getValue()));
        sizeColumn.setCellFactory(callBack -> new TableCell<StorageFile, StorageFile>() {

                private final FileCellUpdater updater = new FileCellUpdater(file -> {
                    DecorationCellUtils.updateDecoration(this, null, decorator.getDecoration(file));
                    setText(file.getSize() != null ? FileUtils.formatSize(file.getSize()) : null);
                });

                @Override
                protected void updateItem(StorageFile file, boolean empty) {
                    super.updateItem(file, empty);
                    if (file == null || empty) {
                        updater.unobserve();
                        DecorationCellUtils.updateStyles(this, null, null);
                        setText(null);
                    } else {
                        decorator.decorate(file);
                        updater.observe(file, decorator::decorationValue, StorageFile::sizeProperty);
                    }
                }
            }
        );
        sizeColumn.setComparator(Comparator.comparingLong(file -> file.getSize() != null ? file.getSize() : 0));
        sizeColumn.setMaxWidth(this.font.getSize() * 6);
        sizeColumn.setMinWidth(this.font.getSize() * 6);
        sizeColumn.setResizable(false);
        return sizeColumn;
    }

    /**
     * Builds last modified column.
     *
     * @return
     */
    public NamedTableColumn<StorageFile, StorageFile> buildLastModifiedColumn() {
        var lastModifiedColumn = new NamedTableColumn<StorageFile, StorageFile>(FileColumns.LAST_MODIFIED,
                I18nUtils.getText(bundleRegistry, StorageUiBundle.MODIFIED_COLUMN));
        lastModifiedColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper(data.getValue()));

        final var currentYear = Year.now();
        lastModifiedColumn.setCellFactory(col -> new TableCell<StorageFile, StorageFile>() {

            private final FileCellUpdater updater = new FileCellUpdater(file -> {
                DecorationCellUtils.updateDecoration(this, null, decorator.getDecoration(file));
                setText(file.getModifiedTime() != null
                        ? DateTimeUtils.format(file.getModifiedTime(), currentYear) : null);
            });

            @Override
            protected void updateItem(StorageFile file, boolean empty) {
                super.updateItem(file, empty);
                if (file == null || empty) {
                    updater.unobserve();
                    DecorationCellUtils.updateStyles(this, null, null);
                    setText(null);
                } else {
                    decorator.decorate(file);
                    updater.observe(file, decorator::decorationValue, StorageFile::modifiedTimeProperty);
                }
            }
        });
        lastModifiedColumn.setComparator(Comparator.comparing(StorageFile::getModifiedTime,
                Comparator.nullsLast(Comparator.naturalOrder())));
        lastModifiedColumn.setMaxWidth(this.font.getSize() * 8);
        lastModifiedColumn.setMinWidth(this.font.getSize() * 8);
        lastModifiedColumn.setResizable(false);
        return lastModifiedColumn;
    }

    protected Font getFont() {
        return font;
    }

    protected FileDecorator getDecorator() {
        return decorator;
    }
}
