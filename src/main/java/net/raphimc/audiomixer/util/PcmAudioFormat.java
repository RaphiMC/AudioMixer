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

public record PcmAudioFormat(AudioFormat format, PcmSampleEncoding encoding) {

    public int millisToByteCount(final float millis) {
        return this.frameCountToByteCount(this.format.millisToFrameCount(millis));
    }

    public float byteCountToMillis(final int byteCount) {
        return this.format.frameCountToMillis(this.byteCountToFrameCount(byteCount));
    }

    public int frameCountToByteCount(final int frameCount) {
        return Math.multiplyExact(frameCount, this.bytesPerFrame());
    }

    public int byteCountToFrameCount(final int byteCount) {
        if (byteCount % this.bytesPerFrame() != 0) {
            throw new IllegalArgumentException("Byte count must be a multiple of the frame size: " + byteCount + " % " + this.bytesPerFrame() + " != 0");
        }
        return byteCount / this.bytesPerFrame();
    }

    public int sampleCountToByteCount(final int sampleCount) {
        return this.frameCountToByteCount(this.format.sampleCountToFrameCount(sampleCount));
    }

    public int byteCountToSampleCount(final int byteCount) {
        return this.format.frameCountToSampleCount(this.byteCountToFrameCount(byteCount));
    }

    public int bytesPerFrame() {
        return this.encoding.bytesPerSample() * this.format.channelCount();
    }

    public int bytesPerSecond() {
        return Math.round(this.format.sampleRate()) * this.bytesPerFrame();
    }

}
