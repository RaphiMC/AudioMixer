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
package net.raphimc.audiomixer.util.buffer;

import net.raphimc.audiomixer.util.AudioFormat;

import java.util.Arrays;

public class AudioBufferBuilder {

    private static final int DEFAULT_INITIAL_CAPACITY = 128 * 1024;

    private final AudioFormat format;
    private float[] array;
    private int length;

    public AudioBufferBuilder(final AudioFormat format) {
        this(format, DEFAULT_INITIAL_CAPACITY);
    }

    public AudioBufferBuilder(final AudioFormat format, final int initialCapacity) {
        this.format = format;
        this.array = new float[initialCapacity];
    }

    public void append(final float value) {
        this.ensureHasEnoughSpace(1);
        this.array[this.length++] = value;
    }

    public void append(final float[] samples) {
        this.append(samples, 0, samples.length);
    }

    public void append(final float[] samples, final int offset, final int length) {
        this.ensureHasEnoughSpace(length);
        System.arraycopy(samples, offset, this.array, this.length, length);
        this.length += length;
    }

    public void append(final AudioBuffer buffer) {
        if (!buffer.format().equals(this.format)) {
            throw new IllegalArgumentException("Format mismatch: " + buffer.format() + " != " + this.format);
        }
        this.append(buffer.samples());
    }

    public AudioBuffer build() {
        return new AudioBuffer(this.format, Arrays.copyOf(this.array, this.length));
    }

    public int length() {
        return this.length;
    }

    private void ensureHasEnoughSpace(final int length) {
        if (this.length + length > this.array.length) {
            this.array = Arrays.copyOf(this.array, this.length + Math.max(length, this.length));
        }
    }

}
