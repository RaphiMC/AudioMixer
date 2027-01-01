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
package net.raphimc.audiomixer.io.wav.pcm;

import net.raphimc.audiomixer.io.pcm.PcmAudioOutputStream;
import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.PcmAudioFormat;
import net.raphimc.audiomixer.util.PcmSampleEncoding;
import net.raphimc.audiomixer.util.io.riff.RiffChunk;
import net.raphimc.audiomixer.util.io.riff.RiffOutputStream;

import java.io.IOException;
import java.io.OutputStream;

public class WavPcmAudioOutputStream extends PcmAudioOutputStream {

    private static final int FMT_CHUNK_LENGTH = Short.BYTES + Short.BYTES + Integer.BYTES + Integer.BYTES + Short.BYTES + Short.BYTES;
    private static final int FORMAT_PCM = 0x0001;
    private static final int FORMAT_IEEE_FLOAT = 0x0003;

    private final RiffChunk dataChunk;

    public WavPcmAudioOutputStream(final OutputStream outputStream, final PcmAudioFormat format, final long sampleCount) throws IOException {
        this(new CodeBeforeSuper(outputStream, format, sampleCount));
    }

    public WavPcmAudioOutputStream(final OutputStream outputStream, final AudioFormat format, final PcmSampleEncoding encoding, final long sampleCount) throws IOException {
        this(outputStream, new PcmAudioFormat(format, encoding), sampleCount);
    }

    private WavPcmAudioOutputStream(final CodeBeforeSuper codeBeforeSuper) {
        super(codeBeforeSuper.riffOutputStream, codeBeforeSuper.format);
        this.dataChunk = codeBeforeSuper.dataChunk;
    }

    @Override
    public void close() throws IOException {
        try {
            this.dataChunk.close();
        } finally {
            super.close();
        }
    }

    private static final class CodeBeforeSuper {

        private final RiffOutputStream riffOutputStream;
        private final PcmAudioFormat format;
        private final RiffChunk dataChunk;

        private CodeBeforeSuper(final OutputStream outputStream, final PcmAudioFormat format, final long sampleCount) throws IOException {
            final long dataChunkLength = Math.multiplyExact(sampleCount, format.encoding().bytesPerSample());
            this.riffOutputStream = new RiffOutputStream(outputStream, "WAVE", Math.addExact(Math.addExact(RiffChunk.BYTES + FMT_CHUNK_LENGTH + RiffChunk.BYTES, dataChunkLength), dataChunkLength % 2));
            this.format = format;
            try (RiffChunk fmtChunk = this.riffOutputStream.writeChunk("fmt ", FMT_CHUNK_LENGTH)) {
                this.riffOutputStream.writeUnsignedShort(switch (this.format.encoding()) {
                    case U8, S16_LE, S24_LE, S32_LE -> FORMAT_PCM;
                    case F32_LE, F64_LE -> FORMAT_IEEE_FLOAT;
                    default -> throw new IllegalArgumentException("Unsupported encoding: " + this.format.encoding());
                });
                this.riffOutputStream.writeUnsignedShort(this.format.format().channelCount());
                this.riffOutputStream.writeUnsignedInt(Math.round(this.format.format().sampleRate()));
                this.riffOutputStream.writeUnsignedInt(this.format.bytesPerSecond());
                this.riffOutputStream.writeUnsignedShort(this.format.bytesPerFrame());
                this.riffOutputStream.writeUnsignedShort(this.format.encoding().bytesPerSample() * Byte.SIZE);
            }
            this.dataChunk = this.riffOutputStream.writeChunk("data", dataChunkLength);
        }

    }

}
