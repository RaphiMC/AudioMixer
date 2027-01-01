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
package net.raphimc.audiomixer.automation.finite;

import net.raphimc.audiomixer.automation.Automation;
import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.util.collection.ConsumerListenerList;
import net.raphimc.audiomixer.util.math.MathUtil;

public abstract class FiniteAutomation extends Automation {

    private final ConsumerListenerList<Automation> finishListeners = new ConsumerListenerList<>();
    private final float durationMillis;

    public FiniteAutomation(final FloatParameter parameter, final float durationMillis) {
        super(parameter);
        if (!Float.isFinite(durationMillis) || durationMillis <= 0) {
            throw new IllegalArgumentException("Duration millis must be finite and > 0: " + durationMillis);
        }
        this.durationMillis = durationMillis;
    }

    @Override
    public void advance(final float deltaTime) {
        super.advance(deltaTime);
        if (this.isFinished()) {
            this.finishListeners.accept(this);
        }
    }

    public boolean isFinished() {
        return this.getTime() >= this.durationMillis;
    }

    public ConsumerListenerList<Automation> finishListeners() {
        return this.finishListeners;
    }

    public float getProgress() {
        return MathUtil.clamp(this.getTime() / this.durationMillis, 0F, 1F);
    }

    public void setProgress(final float progress) {
        this.setTime(progress * this.durationMillis);
    }

    public float getDurationMillis() {
        return this.durationMillis;
    }

}
