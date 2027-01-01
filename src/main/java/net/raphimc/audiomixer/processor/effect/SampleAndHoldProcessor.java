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
package net.raphimc.audiomixer.processor.effect;

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.FormatDependentProcessor;
import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

public class SampleAndHoldProcessor extends FormatDependentProcessor<SampleAndHoldProcessor.InternalProcessor> {

    private final FloatParameter holdMillis = FloatParameter.of(0.125F).withConstraint(FloatParameter.Constraint.POSITIVE);

    public SampleAndHoldProcessor() {
    }

    public SampleAndHoldProcessor(final float holdMillis) {
        this.holdMillis.set(holdMillis);
    }

    public FloatParameter holdMillis() {
        return this.holdMillis;
    }

    @Override
    protected InternalProcessor createInternalProcessor(final AudioFormat format) {
        return new InternalProcessor(format);
    }

    protected final class InternalProcessor extends FormatDependentProcessor.InternalProcessor {

        private final float[] heldSamples;
        private int holdFramesRemaining;

        private InternalProcessor(final AudioFormat format) {
            super(format);
            this.heldSamples = new float[format.channelCount()];
        }

        @Override
        protected void processInternal(final AudioBuffer buffer) {
            final int holdFrameCount = buffer.format().millisToFrameCount(SampleAndHoldProcessor.this.holdMillis.get());
            final int channelCount = buffer.format().channelCount();
            final float[] samples = buffer.samples();
            for (int sampleIndex = 0; sampleIndex < samples.length; sampleIndex += channelCount) {
                if (this.holdFramesRemaining == 0) {
                    this.holdFramesRemaining = holdFrameCount - 1;
                    for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                        this.heldSamples[channelIndex] = samples[sampleIndex + channelIndex];
                    }
                } else {
                    this.holdFramesRemaining--;
                    for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                        samples[sampleIndex + channelIndex] = this.heldSamples[channelIndex];
                    }
                }
            }
        }

        @Override
        protected boolean supports(final AudioFormat other) {
            return this.format.channelCount() == other.channelCount();
        }

    }

}
