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
import net.raphimc.audiomixer.processor.dynamics.GainProcessor;
import net.raphimc.audiomixer.processor.spatial.PanProcessor;
import net.raphimc.audiomixer.source.audio.AudioSource;
import net.raphimc.audiomixer.source.audio.impl.BufferedAudioSource;
import net.raphimc.audiomixer.util.JavaAudioFormatUtil;
import net.raphimc.audiomixer.util.PcmSampleEncoding;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.WindowConstants;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public final class RealtimeMixerExample {

    private RealtimeMixerExample() {
    }

    public static void main(final String[] args) throws Throwable {
        final AudioFormat format = JavaAudioFormatUtil.getJavaAudioFormat(48000, 2, PcmSampleEncoding.S16_LE);
        final SourceDataLineAudioMixer audioMixer = new SourceDataLineAudioMixer(AudioSystem.getSourceDataLine(format));
        final AudioBuffer audioBuffer = AudioIo.read(RealtimeMixerExample.class.getResourceAsStream("/piano.wav"), audioMixer.getFormat().withChannelCount(1));

        final JFrame frame = new JFrame("AudioMixer Test");
        frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));
        frame.pack();
        frame.setSize(480, 360);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(final KeyEvent e) {
                if (e.getKeyCode() >= KeyEvent.VK_1 && e.getKeyCode() <= KeyEvent.VK_9) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.pitch().set((float) Math.pow(2, ((e.getKeyCode() - KeyEvent.VK_1) - 4) / 4F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_Q) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.processors().add(new PanProcessor(-1F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_P) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.processors().add(new PanProcessor(1F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_W) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.processors().add(new GainProcessor(0.25F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_E) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.processors().add(new GainProcessor(0.5F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_R) {
                    final AudioSource source = new BufferedAudioSource(audioBuffer);
                    source.processors().add(new GainProcessor(1F));
                    audioMixer.add(source);
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    audioMixer.clear();
                }
            }
        });

        frame.add(new JLabel("Press 1-9 to play differently pitched piano notes"));
        frame.add(new JLabel("Press q or p to play differently panned piano notes"));
        frame.add(new JLabel("Press w, e, r to play differently loud piano notes"));
        frame.add(new JLabel("Press space to stop all audio sources"));

        frame.setVisible(true);
    }

}
