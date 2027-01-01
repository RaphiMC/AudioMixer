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
package net.raphimc.audiomixer.processor.filter.iir;

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.filter.BiquadFilterProcessor;
import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.math.MathUtil;

public class HighPassFilterProcessor extends BiquadFilterProcessor<HighPassFilterProcessor.InternalProcessor> {

    private final FloatParameter frequency = FloatParameter.of(0F).withConstraint(FloatParameter.Constraint.GREATER_THAN_ZERO).withChangeListener(this::applyParameters);
    private final FloatParameter q = FloatParameter.of(MathUtil.BUTTERWORTH_Q).withConstraint(FloatParameter.Constraint.GREATER_THAN_ZERO).withChangeListener(this::applyParameters);

    public HighPassFilterProcessor(final float frequency) {
        this.frequency.set(frequency);
    }

    public HighPassFilterProcessor(final float frequency, final float q) {
        this.frequency.set(frequency);
        this.q.set(q);
    }

    public FloatParameter frequency() {
        return this.frequency;
    }

    public FloatParameter q() {
        return this.q;
    }

    @Override
    protected InternalProcessor createInternalProcessor(final AudioFormat format) {
        final InternalProcessor internalProcessor = new InternalProcessor(format);
        internalProcessor.applyParameters(this.frequency.get(), this.q.get());
        return internalProcessor;
    }

    private void applyParameters() {
        final InternalProcessor internalProcessor = this.getInternalProcessor();
        if (internalProcessor != null) {
            internalProcessor.applyParameters(this.frequency.get(), this.q.get());
        }
    }

    protected static final class InternalProcessor extends BiquadFilterProcessor.InternalProcessor {

        private InternalProcessor(final AudioFormat format) {
            super(format);
        }

        private void applyParameters(final float frequency, final float q) {
            final double omega = MathUtil.TWO_PI * (frequency / this.format.sampleRate());
            final double sin = MathUtil.sin(omega);
            final double cos = MathUtil.cos(omega);
            final double alpha = sin / (2D * q);

            final double b0 = (1D + cos) * 0.5D;
            final double b1 = -(1D + cos);
            final double b2 = (1D + cos) * 0.5D;
            final double a0 = 1D + alpha;
            final double a1 = -2D * cos;
            final double a2 = 1D - alpha;
            this.setCoefficients(b0, b1, b2, a0, a1, a2);
        }

    }

}
