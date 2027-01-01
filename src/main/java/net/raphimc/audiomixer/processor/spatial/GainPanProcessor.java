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
package net.raphimc.audiomixer.processor.spatial;

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.Processor;
import net.raphimc.audiomixer.processor.dynamics.StereoGainProcessor;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.math.MathUtil;

public class GainPanProcessor extends Processor {

    private final StereoGainProcessor internalProcessor = new StereoGainProcessor();
    private final FloatParameter gain = FloatParameter.of(1F).withConstraint(FloatParameter.Constraint.POSITIVE).withChangeListener(this::applyParameters);
    private final FloatParameter gainDb = this.gain.withMapping(MathUtil::gainToDb, MathUtil::dbToGain);
    private final FloatParameter pan = FloatParameter.of(0F).withConstraint(FloatParameter.Constraint.SIGNED_NORMALIZED).withChangeListener(this::applyParameters);

    public GainPanProcessor() {
        this.applyParameters();
    }

    public GainPanProcessor(final float gain, final float pan) {
        this.applyParameters();
        this.gain.set(gain);
        this.pan.set(pan);
    }

    @Override
    protected void processInternal(final AudioBuffer buffer) {
        this.internalProcessor.process(buffer);
    }

    public FloatParameter gain() {
        return this.gain;
    }

    public FloatParameter gainDb() {
        return this.gainDb;
    }

    public FloatParameter pan() {
        return this.pan;
    }

    private void applyParameters() {
        final float gain = this.gain.get();
        final double normalizedPan = (this.pan.get() + 1D) / 2D;
        this.internalProcessor.leftGain().set((float) MathUtil.cos(normalizedPan * MathUtil.HALF_PI) * gain);
        this.internalProcessor.rightGain().set((float) MathUtil.sin(normalizedPan * MathUtil.HALF_PI) * gain);
    }

}
