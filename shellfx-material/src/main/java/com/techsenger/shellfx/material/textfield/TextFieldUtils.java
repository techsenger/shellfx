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

package com.techsenger.shellfx.material.textfield;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

/**
 * Utility methods for text fields.
 *
 * @author Pavel Castornii
 */
public final class TextFieldUtils {

    /**
     * Moves the text field that edits the text of a cell so that its text is at the same place as the text of the
     * cell when it is not edited, so the text does not move when the editing starts or ends. Call it after every
     * layout of the cell; the cell is expected to show its graphic to the left of the text, aligned to the left.
     *
     * @param cell the cell (or any other labeled) that holds the text field in its graphic.
     * @param displayGraphic the graphic the cell shows to the left of the text when it is not edited, or
     *     {@code null} if there is none.
     * @param textField the text field that edits the text.
     */
    public static void alignWithCellText(Labeled cell, Node displayGraphic, TextField textField) {
        // the parent of the field is laid out after the cell, so its positions are actual only after this call
        Parent parent = textField.getParent();
        if (parent == null) {
            return;
        }
        if (parent != cell) {
            parent.layout();
        }
        // the same as the label skin does: from the snapped left inset, the graphic and the gap without snapping,
        // and only the result is snapped
        double textX = cell.snappedLeftInset();
        if (displayGraphic != null) {
            double graphicWidth = displayGraphic.isResizable() ? displayGraphic.prefWidth(-1)
                    : displayGraphic.getLayoutBounds().getWidth();
            textX += graphicWidth + cell.getGraphicTextGap();
        }
        textX = cell.snapPositionX(textX);
        // the position of the field in the cell without its own translation
        double fieldX = textField.getLayoutX() + textField.getLayoutBounds().getMinX();
        Node node = parent;
        while (node != null && node != cell) {
            fieldX = node.localToParent(fieldX, 0).getX();
            node = node.getParent();
        }
        if (node == null) {
            return;
        }
        textField.setTranslateX(textX - fieldX - computeTextOffset(textField));
    }

    /**
     * Returns how far the text is shown to the right of the left edge of the field. The skin shifts the text to leave
     * room for the caret; when the text is scrolled to the left, the offset is 0.
     */
    private static double computeTextOffset(TextField textField) {
        for (var node : textField.lookupAll(".text")) {
            if (node instanceof Text text && text.getText() != null && text.getText().equals(textField.getText())) {
                double x = text.getLayoutX() + text.getLayoutBounds().getMinX();
                Node parent = text.getParent();
                while (parent != null && parent != textField) {
                    x = parent.localToParent(x, 0).getX();
                    parent = parent.getParent();
                }
                return parent == null ? 0 : Math.max(0, x);
            }
        }
        return 0;
    }

    private TextFieldUtils() {
        // empty
    }
}
