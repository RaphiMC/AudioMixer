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
package net.raphimc.audiomixer;

import net.raphimc.audiomixer.util.JavaAudioFormatUtil;
import net.raphimc.audiomixer.util.SourceDataLineWriter;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

public class SourceDataLineAudioMixer extends LimitingAudioMixer implements AutoCloseable {

    private static final int DEFAULT_BUFFER_MILLIS = 50;
    private static final int DEFAULT_MIX_SLICE_MILLIS = 10;

    private final SourceDataLineWriter sourceDataLineWriter;

    public SourceDataLineAudioMixer(final SourceDataLine sourceDataLine) throws LineUnavailableException {
        this(sourceDataLine, DEFAULT_BUFFER_MILLIS);
    }

    public SourceDataLineAudioMixer(final SourceDataLine sourceDataLine, final int bufferMillis) throws LineUnavailableException {
        this(sourceDataLine, bufferMillis, DEFAULT_MIX_SLICE_MILLIS);
    }

    public SourceDataLineAudioMixer(final SourceDataLine sourceDataLine, final int bufferMillis, final int mixSliceMillis) throws LineUnavailableException {
        super(JavaAudioFormatUtil.getAudioFormat(sourceDataLine.getFormat()));
        this.sourceDataLineWriter = new SourceDataLineWriter(sourceDataLine, bufferMillis, () -> this.renderMillis(mixSliceMillis));
        this.sourceDataLineWriter.start();
    }

    @Override
    public void close() {
        this.sourceDataLineWriter.close();
    }

    public SourceDataLineWriter getSourceDataLineWriter() {
        return this.sourceDataLineWriter;
    }

}
