/*
 * This file is part of AudioMixer - https://github.com/RaphiMC/AudioMixer
 * Copyright (C) 2024-2027 RK_01/RaphiMC and contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.raphimc.audiomixer.source;

import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.collection.ConsumerListenerList;

public abstract class FiniteSource extends Source {

    private final ConsumerListenerList<Source> finishListeners = new ConsumerListenerList<>();

    @Override
    public void render(final AudioBuffer buffer) {
        super.render(buffer);
        if (this.isFinished()) {
            this.finishListeners.accept(this);
        }
    }

    public abstract boolean isFinished();

    public ConsumerListenerList<Source> finishListeners() {
        return this.finishListeners;
    }

}
