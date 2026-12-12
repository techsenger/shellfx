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

package com.techsenger.shellfx.material;

import java.util.Objects;
import javafx.geometry.Bounds;
import javafx.geometry.Side;

/**
 * The place of a window beside a rectangle, such as a control it belongs to. The container puts the window on the
 * preferred side of the rectangle and, if there is no room there, on the opposite side; it keeps the window inside
 * itself while it is resized.
 *
 * @param bounds the rectangle, in the coordinates of the container
 * @param side the preferred side of the rectangle
 * @param gap the distance between the window and the rectangle
 * @author Pavel Castornii
 */
public record BoundsAnchors(Bounds bounds, Side side, double gap) implements Anchors {

    /**
     * Anchors a window beside a rectangle, under it if there is room for it.
     *
     * @param bounds the rectangle, in the coordinates of the container
     * @param gap the distance between the window and the rectangle, whichever side of it the window is on
     * @return the anchors
     */
    public static BoundsAnchors below(Bounds bounds, double gap) {
        return new BoundsAnchors(bounds, Side.BOTTOM, gap);
    }

    /**
     * Anchors a window beside a rectangle, over it if there is room for it.
     *
     * @param bounds the rectangle, in the coordinates of the container
     * @param gap the distance between the window and the rectangle, whichever side of it the window is on
     * @return the anchors
     */
    public static BoundsAnchors above(Bounds bounds, double gap) {
        return new BoundsAnchors(bounds, Side.TOP, gap);
    }

    /**
     * Anchors a window beside a rectangle, to the right of it if there is room for it.
     *
     * @param bounds the rectangle, in the coordinates of the container
     * @param gap the distance between the window and the rectangle, whichever side of it the window is on
     * @return the anchors
     */
    public static BoundsAnchors rightOf(Bounds bounds, double gap) {
        return new BoundsAnchors(bounds, Side.RIGHT, gap);
    }

    /**
     * Anchors a window beside a rectangle, to the left of it if there is room for it.
     *
     * @param bounds the rectangle, in the coordinates of the container
     * @param gap the distance between the window and the rectangle, whichever side of it the window is on
     * @return the anchors
     */
    public static BoundsAnchors leftOf(Bounds bounds, double gap) {
        return new BoundsAnchors(bounds, Side.LEFT, gap);
    }

    /**
     * Anchors a window beside a rectangle, on the given side of it if there is room for it.
     *
     * @param bounds the rectangle, in the coordinates of the container
     * @param side the side of the rectangle that the window prefers; the opposite one is used if there is no room
     * @param gap the distance between the window and the rectangle, whichever side of it the window is on
     * @return the anchors
     */
    public static BoundsAnchors of(Bounds bounds, Side side, double gap) {
        return new BoundsAnchors(bounds, side, gap);
    }

    public BoundsAnchors {
        Objects.requireNonNull(bounds);
        Objects.requireNonNull(side);
        if (gap < 0) {
            throw new IllegalArgumentException("The gap cannot be negative: " + gap);
        }
    }
}
