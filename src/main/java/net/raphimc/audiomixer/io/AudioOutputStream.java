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
package net.raphimc.audiomixer.io;

import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;

public abstract class AudioOutputStream implements Flushable, Closeable {

    private final AudioFormat format;

    public AudioOutputStream(final AudioFormat format) {
        this.format = format;
    }

    public abstract void write(final float sample) throws IOException;

    public void write(final float[] samples) throws IOException {
        this.write(samples, 0, samples.length);
    }

    public void write(final float[] samples, final int offset, final int length) throws IOException {
        for (int i = 0; i < length; i++) {
            this.write(samples[offset + i]);
        }
    }

    public void write(final AudioBuffer buffer) throws IOException {
        if (!buffer.format().equals(this.format)) {
            throw new IllegalArgumentException("Format mismatch: " + buffer.format() + " != " + this.format);
        }
        this.write(buffer.samples());
    }

    public AudioFormat getFormat() {
        return this.format;
    }

}
