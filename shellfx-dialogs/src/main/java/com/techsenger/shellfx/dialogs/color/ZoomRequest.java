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

package com.techsenger.shellfx.dialogs.color;

/**
 * The request of the view model to the view to use a zoom.
 *
 * <p>The point of the scene with the given coordinates stays under the cursor while the snapshot is zoomed; both
 * coordinates are {@code NaN} if there is no such point.
 *
 * @param zoom the zoom to use
 * @param x the x of the point in the scene
 * @param y the y of the point in the scene
 * @author Pavel Castornii
 */
record ZoomRequest(double zoom, double x, double y) {

    ZoomRequest(double zoom) {
        this(zoom, Double.NaN, Double.NaN);
    }

    boolean hasPoint() {
        return !Double.isNaN(x) && !Double.isNaN(y);
    }
}
