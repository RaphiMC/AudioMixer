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
package net.raphimc.audiomixer.resampler.impl;

import net.raphimc.audiomixer.util.math.MathUtil;

public final class BlackmanSincResampler extends SincResampler {

    public BlackmanSincResampler() {
        this(DEFAULT_TAP_COUNT);
    }

    public BlackmanSincResampler(final int tapCount) {
        this(tapCount, DEFAULT_PHASE_COUNT);
    }

    public BlackmanSincResampler(final int tapCount, final int phaseCount) {
        this(tapCount, phaseCount, 1D - Math.min(Math.cbrt(tapCount), 5.5D) / tapCount);
    }

    public BlackmanSincResampler(final int tapCount, final int phaseCount, final double cutoffRatio) {
        super(tapCount, phaseCount, cutoffRatio);
    }

    @Override
    protected double evaluateWindow(final double normalizedDistance) {
        return MathUtil.multiplyAndAdd(0.08D, MathUtil.cos(MathUtil.TWO_PI * normalizedDistance), MathUtil.multiplyAndAdd(0.5D, MathUtil.cos(Math.PI * normalizedDistance), 0.42D));
    }

}
