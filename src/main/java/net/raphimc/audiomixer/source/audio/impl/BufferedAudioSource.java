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
package net.raphimc.audiomixer.source.audio.impl;

import net.raphimc.audiomixer.resampler.Resampler;
import net.raphimc.audiomixer.source.audio.AudioSource;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

public class BufferedAudioSource extends AudioSource {

    public BufferedAudioSource(final AudioBuffer buffer) {
        super(buffer);
    }

    public BufferedAudioSource(final AudioBuffer buffer, final Resampler resampler) {
        super(buffer, resampler);
    }

    public int getFrameCount() {
        return this.buffer.frameCount();
    }

    public double getPosition() {
        return this.position;
    }

    public void setPosition(final double position) {
        if (position < 0 || position > this.getFrameCount()) {
            throw new IllegalArgumentException("Position must be in [0, frame count]: " + position);
        }
        this.position = position;
    }

    public float getProgress() {
        return (float) (this.getPosition() / this.getFrameCount());
    }

    public void setProgress(final float progress) {
        this.setPosition((long) ((double) progress * this.getFrameCount()));
    }

}
