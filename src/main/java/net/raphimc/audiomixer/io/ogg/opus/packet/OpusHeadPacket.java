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
package net.raphimc.audiomixer.io.ogg.opus.packet;

import net.raphimc.audiomixer.util.io.BinaryInputStream;
import net.raphimc.audiomixer.util.io.BinaryOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteOrder;
import java.util.Arrays;

public class OpusHeadPacket {

    private static final byte[] MAGIC = new byte[]{'O', 'p', 'u', 's', 'H', 'e', 'a', 'd'};

    private final byte majorVersion;
    private final byte minorVersion;
    private final int outputChannelCount;
    private final int preSkip;
    private final long inputSampleRate;
    private final short outputGain;

    public OpusHeadPacket(final byte[] data) throws IOException {
        this(new BinaryInputStream(new ByteArrayInputStream(data), ByteOrder.LITTLE_ENDIAN));
    }

    public OpusHeadPacket(final BinaryInputStream inputStream) throws IOException {
        final byte[] magic = inputStream.readBytes(MAGIC.length);
        if (!Arrays.equals(magic, MAGIC)) {
            throw new IOException("Invalid OpusHead packet: Incorrect magic bytes");
        }
        final int version = inputStream.readUnsignedByte();
        this.minorVersion = (byte) (version & 0xF);
        this.majorVersion = (byte) (version >> 4);
        if (this.majorVersion > 0) {
            throw new IOException("Unsupported version: " + this.majorVersion + "." + this.minorVersion);
        }
        this.outputChannelCount = inputStream.readUnsignedByte();
        this.preSkip = inputStream.readUnsignedShort();
        this.inputSampleRate = inputStream.readUnsignedInt();
        this.outputGain = inputStream.readShort();
        final int channelMappingFamily = inputStream.readUnsignedByte();
        if (channelMappingFamily == 0) {
            if (this.outputChannelCount < 1 || this.outputChannelCount > 2) {
                throw new IOException("Invalid output channel count: " + this.outputChannelCount);
            }
        } else {
            throw new IOException("Unsupported channel mapping family: " + channelMappingFamily);
        }
    }

    public OpusHeadPacket(final int outputChannelCount, final int preSkip, final long inputSampleRate) {
        this((byte) 0, (byte) 1, outputChannelCount, preSkip, inputSampleRate, (short) 0);
    }

    public OpusHeadPacket(final byte majorVersion, final byte minorVersion, final int outputChannelCount, final int preSkip, final long inputSampleRate, final short outputGain) {
        if (majorVersion > 0) {
            throw new IllegalArgumentException("Unsupported version: " + majorVersion + "." + minorVersion);
        }
        if (outputChannelCount < 1 || outputChannelCount > 2) {
            throw new IllegalArgumentException("Unsupported output channel count: " + outputChannelCount);
        }
        this.majorVersion = majorVersion;
        this.minorVersion = minorVersion;
        this.outputChannelCount = outputChannelCount;
        this.preSkip = preSkip;
        this.inputSampleRate = inputSampleRate;
        this.outputGain = outputGain;
    }

    public byte[] write() throws IOException {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final BinaryOutputStream outputStream = new BinaryOutputStream(baos, ByteOrder.LITTLE_ENDIAN);
        this.write(outputStream);
        return baos.toByteArray();
    }

    public void write(final BinaryOutputStream outputStream) throws IOException {
        outputStream.write(MAGIC);
        outputStream.writeUnsignedByte((this.majorVersion << 4) | (this.minorVersion & 0xF));
        outputStream.writeUnsignedByte(this.outputChannelCount);
        outputStream.writeUnsignedShort(this.preSkip);
        outputStream.writeUnsignedInt(this.inputSampleRate);
        outputStream.writeShort(this.outputGain);
        outputStream.writeUnsignedByte(0); // channel mapping family
    }

    public byte majorVersion() {
        return this.majorVersion;
    }

    public byte minorVersion() {
        return this.minorVersion;
    }

    public int outputChannelCount() {
        return this.outputChannelCount;
    }

    public int preSkip() {
        return this.preSkip;
    }

    public long inputSampleRate() {
        return this.inputSampleRate;
    }

    public short outputGain() {
        return this.outputGain;
    }

}
