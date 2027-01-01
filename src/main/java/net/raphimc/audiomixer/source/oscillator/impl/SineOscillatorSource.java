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
package net.raphimc.audiomixer.source.oscillator.impl;

import net.raphimc.audiomixer.source.oscillator.OscillatorSource;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.math.MathUtil;

public class SineOscillatorSource extends OscillatorSource {

    private double phase;

    public SineOscillatorSource(final float frequency) {
        super(frequency);
    }

    @Override
    protected void renderInternal(final AudioBuffer buffer) {
        final double phaseIncrement = MathUtil.TWO_PI * (this.frequency().get() / buffer.format().sampleRate());
        final int channelCount = buffer.format().channelCount();
        final float[] samples = buffer.samples();
        for (int sampleIndex = 0; sampleIndex < samples.length; sampleIndex += channelCount) {
            final float sample = (float) MathUtil.sin(this.phase);
            for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                samples[sampleIndex + channelIndex] = sample;
            }
            this.phase += phaseIncrement;
            this.phase %= MathUtil.TWO_PI;
        }
    }

}
