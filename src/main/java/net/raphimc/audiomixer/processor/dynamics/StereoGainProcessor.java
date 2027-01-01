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
package net.raphimc.audiomixer.processor.dynamics;

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.Processor;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.math.MathUtil;

public class StereoGainProcessor extends Processor {

    private final FloatParameter leftGain = FloatParameter.of(1F).withConstraint(FloatParameter.Constraint.POSITIVE);
    private final FloatParameter leftGainDb = this.leftGain.withMapping(MathUtil::gainToDb, MathUtil::dbToGain);
    private final FloatParameter rightGain = FloatParameter.of(1F).withConstraint(FloatParameter.Constraint.POSITIVE);
    private final FloatParameter rightGainDb = this.rightGain.withMapping(MathUtil::gainToDb, MathUtil::dbToGain);

    public StereoGainProcessor() {
    }

    public StereoGainProcessor(final float leftGain, final float rightGain) {
        this.leftGain.set(leftGain);
        this.rightGain.set(rightGain);
    }

    @Override
    protected void processInternal(final AudioBuffer buffer) {
        if (buffer.format().channelCount() != 2) {
            throw new IllegalArgumentException("Channel count must be 2");
        }
        final float leftGain = this.leftGain.get();
        final float rightGain = this.rightGain.get();
        final float[] samples = buffer.samples();
        for (int sampleIndex = 0; sampleIndex < samples.length; sampleIndex += 2) {
            samples[sampleIndex] *= leftGain;
            samples[sampleIndex + 1] *= rightGain;
        }
    }

    public FloatParameter leftGain() {
        return this.leftGain;
    }

    public FloatParameter leftGainDb() {
        return this.leftGainDb;
    }

    public FloatParameter rightGain() {
        return this.rightGain;
    }

    public FloatParameter rightGainDb() {
        return this.rightGainDb;
    }

}
