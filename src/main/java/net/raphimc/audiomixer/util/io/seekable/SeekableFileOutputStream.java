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
package net.raphimc.audiomixer.util.io.seekable;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class SeekableFileOutputStream extends SeekableOutputStream {

    private final RandomAccessFile file;

    public SeekableFileOutputStream(final File file) throws IOException {
        this(new RandomAccessFile(file, "rw"));
    }

    public SeekableFileOutputStream(final File file, final boolean append) throws IOException {
        this(new RandomAccessFile(file, "rw"), append);
    }

    public SeekableFileOutputStream(final RandomAccessFile file) throws IOException {
        this(file, false);
    }

    public SeekableFileOutputStream(final RandomAccessFile file, final boolean append) throws IOException {
        this.file = file;
        if (append) {
            this.file.seek(this.file.length());
        } else {
            this.file.setLength(0);
        }
    }

    @Override
    public void write(final int b) throws IOException {
        this.file.write(b);
    }

    @Override
    public void write(final byte[] b) throws IOException {
        this.file.write(b);
    }

    @Override
    public void write(final byte[] b, final int off, final int len) throws IOException {
        this.file.write(b, off, len);
    }

    @Override
    public void close() throws IOException {
        this.file.close();
    }

    @Override
    public void seek(final long position) throws IOException {
        this.file.seek(position);
    }

    @Override
    public long position() throws IOException {
        return this.file.getFilePointer();
    }

}
