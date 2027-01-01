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
package net.raphimc.audiomixer.util;

import net.raphimc.audiomixer.util.math.MathUtil;

public record AudioFormat(float sampleRate, int channelCount) {

    public AudioFormat {
        if (!Float.isFinite(sampleRate) || sampleRate <= 0) {
            throw new IllegalArgumentException("Sample rate must be finite and > 0: " + sampleRate);
        }
        if (channelCount <= 0) {
            throw new IllegalArgumentException("Channel count must be > 0: " + channelCount);
        }
    }

    public AudioFormat withSampleRate(final float sampleRate) {
        return new AudioFormat(sampleRate, this.channelCount);
    }

    public AudioFormat withChannelCount(final int channelCount) {
        return new AudioFormat(this.sampleRate, channelCount);
    }

    public int millisToFrameCount(final float millis) {
        return MathUtil.ceil(this.sampleRate / 1000F * millis);
    }

    public float frameCountToMillis(final int frameCount) {
        return (frameCount / this.sampleRate) * 1000F;
    }

    public int millisToSampleCount(final float millis) {
        return this.frameCountToSampleCount(this.millisToFrameCount(millis));
    }

    public float sampleCountToMillis(final int sampleCount) {
        return this.frameCountToMillis(this.sampleCountToFrameCount(sampleCount));
    }

    public int frameCountToSampleCount(final int frameCount) {
        return Math.multiplyExact(frameCount, this.channelCount);
    }

    public int sampleCountToFrameCount(final int sampleCount) {
        if (sampleCount % this.channelCount != 0) {
            throw new IllegalArgumentException("Sample count must be a multiple of the channel count: " + sampleCount + " % " + this.channelCount + " != 0");
        }
        return sampleCount / this.channelCount;
    }

}
