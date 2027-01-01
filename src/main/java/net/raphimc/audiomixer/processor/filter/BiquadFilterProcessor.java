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
package net.raphimc.audiomixer.processor.filter;

import net.raphimc.audiomixer.processor.FormatDependentProcessor;
import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.math.MathUtil;

// Direct Form 2 Transposed Biquad filter
public abstract class BiquadFilterProcessor<IP extends BiquadFilterProcessor.InternalProcessor> extends FormatDependentProcessor<IP> {

    protected abstract static class InternalProcessor extends FormatDependentProcessor.InternalProcessor {

        private float b0 = 1F;
        private float b1;
        private float b2;
        private float a1;
        private float a2;
        private final float[] s1;
        private final float[] s2;

        protected InternalProcessor(final AudioFormat format) {
            super(format);
            this.s1 = new float[format.channelCount()];
            this.s2 = new float[format.channelCount()];
        }

        @Override
        protected void processInternal(final AudioBuffer buffer) {
            final float b0 = this.b0;
            final float b1 = this.b1;
            final float b2 = this.b2;
            final float a1 = this.a1;
            final float a2 = this.a2;
            final int channelCount = buffer.format().channelCount();
            final float[] samples = buffer.samples();
            for (int sampleIndex = 0; sampleIndex < samples.length; sampleIndex += channelCount) {
                for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                    final float x0 = samples[sampleIndex + channelIndex];
                    final float y0 = MathUtil.multiplyAndAdd(b0, x0, this.s1[channelIndex]);
                    this.s1[channelIndex] = MathUtil.multiplyAndAdd(-a1, y0, MathUtil.multiplyAndAdd(b1, x0, this.s2[channelIndex]));
                    this.s2[channelIndex] = MathUtil.multiplyAndAdd(-a2, y0, b2 * x0);
                    samples[sampleIndex + channelIndex] = y0;
                }
            }
        }

        protected void setCoefficients(final double b0, final double b1, final double b2, final double a0, final double a1, final double a2) {
            this.setCoefficients(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0);
        }

        protected void setCoefficients(final double b0, final double b1, final double b2, final double a1, final double a2) {
            if (!Double.isFinite(b0) || !Double.isFinite(b1) || !Double.isFinite(b2) || !Double.isFinite(a1) || !Double.isFinite(a2)) {
                throw new IllegalArgumentException("Coefficients must be finite");
            }
            if ((1D + a1 + a2) <= 0D || (1D - a1 + a2) <= 0D || (1D - a2) <= 0D) {
                throw new IllegalArgumentException("Unstable coefficients (poles outside the unit circle)");
            }
            this.b0 = (float) b0;
            this.b1 = (float) b1;
            this.b2 = (float) b2;
            this.a1 = (float) a1;
            this.a2 = (float) a2;
        }

    }

}
