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

/**
 * The distances of a window from the edges of its container, which it keeps while the container is resized. An edge
 * without a distance is left free.
 *
 * @author Pavel Castornii
 */
public final class EdgeAnchors implements Anchors {

    public static EdgeAnchors center() {
        return new EdgeAnchors(null, null, null, null);
    }

    public static EdgeAnchors fill() {
        return new EdgeAnchors(0.0, 0.0, 0.0, 0.0);
    }

    public static EdgeAnchors top(double top) {
        return new EdgeAnchors(top, null, null, null);
    }

    public static EdgeAnchors bottom(double bottom) {
        return new EdgeAnchors(null, null, bottom, null);
    }

    public static EdgeAnchors topRight(double top, double right) {
        return new EdgeAnchors(top, right, null, null);
    }

    public static EdgeAnchors topLeft(double top, double left) {
        return new EdgeAnchors(top, null, null, left);
    }

    public static EdgeAnchors bottomRight(double bottom, double right) {
        return new EdgeAnchors(null, right, bottom, null);
    }

    public static EdgeAnchors bottomLeft(double bottom, double left) {
        return new EdgeAnchors(null, null, bottom, left);
    }

    public static EdgeAnchors of(Double top, Double right, Double bottom, Double left) {
        return new EdgeAnchors(top, right, bottom, left);
    }

    private final Double top;

    private final Double right;

    private final Double bottom;

    private final Double left;

    private EdgeAnchors(Double top, Double right, Double bottom, Double left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    public Double getTop() {
        return top;
    }

    public Double getRight() {
        return right;
    }

    public Double getBottom() {
        return bottom;
    }

    public Double getLeft() {
        return left;
    }
}
