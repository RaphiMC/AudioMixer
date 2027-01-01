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

import net.raphimc.audiomixer.SourceDataLineAudioMixer;
import net.raphimc.audiomixer.io.AudioIo;
import net.raphimc.audiomixer.source.audio.impl.PullAudioSource;
import net.raphimc.audiomixer.util.JavaAudioFormatUtil;
import net.raphimc.audiomixer.util.PcmSampleEncoding;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import java.net.URL;

public final class StreamedPlaybackExample {

    private StreamedPlaybackExample() {
    }

    public static void main(final String[] args) throws Throwable {
        final AudioFormat format = JavaAudioFormatUtil.getJavaAudioFormat(48000, 2, PcmSampleEncoding.S16_LE);
        final SourceDataLineAudioMixer audioMixer = new SourceDataLineAudioMixer(AudioSystem.getSourceDataLine(format));
        audioMixer.add(new PullAudioSource(AudioIo.open(new URL("https://ncs.io/track/download/f76817e2-fa17-4317-af1a-8bf4d5cc68a9").openStream())));

        Thread.sleep(Integer.MAX_VALUE);
    }

}
