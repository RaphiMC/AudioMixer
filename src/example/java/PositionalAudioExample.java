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
import net.raphimc.audiomixer.processor.spatial.PositionalAudioProcessor;
import net.raphimc.audiomixer.source.oscillator.OscillatorSource;
import net.raphimc.audiomixer.source.oscillator.impl.SineOscillatorSource;
import net.raphimc.audiomixer.util.JavaAudioFormatUtil;
import net.raphimc.audiomixer.util.PcmSampleEncoding;
import net.raphimc.audiomixer.util.math.Vector3f;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

public final class PositionalAudioExample {

    private PositionalAudioExample() {
    }

    public static void main(final String[] args) throws Throwable {
        final AudioFormat format = JavaAudioFormatUtil.getJavaAudioFormat(48000, 2, PcmSampleEncoding.S16_LE);
        final SourceDataLineAudioMixer audioMixer = new SourceDataLineAudioMixer(AudioSystem.getSourceDataLine(format));

        final OscillatorSource oscillator = new SineOscillatorSource(440);
        final PositionalAudioProcessor positionalAudioProcessor = new PositionalAudioProcessor(250);
        oscillator.processors().add(positionalAudioProcessor);
        audioMixer.add(oscillator);

        final JFrame frame = new JFrame("AudioMixer Test");
        frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));
        frame.pack();
        frame.setSize(480, 360);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        positionalAudioProcessor.listenerPosition().set(new Vector3f(frame.getWidth() / 2F, 0F, frame.getHeight() / 2F));
        positionalAudioProcessor.sourcePosition().set(positionalAudioProcessor.listenerPosition().get());

        final JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(final Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.RED);
                g.fillOval((int) positionalAudioProcessor.sourcePosition().get().x() - 5, (int) positionalAudioProcessor.sourcePosition().get().z() - 5, 10, 10);
                g.setColor(Color.BLUE);
                g.fillOval((int) positionalAudioProcessor.listenerPosition().get().x() - 5, (int) positionalAudioProcessor.listenerPosition().get().z() - 5, 10, 10);
            }
        };

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(final MouseEvent e) {
                positionalAudioProcessor.sourcePosition().set(new Vector3f(e.getX(), 0F, e.getY()));
                e.getComponent().repaint();
            }
        });

        frame.add(panel);
        frame.setVisible(true);
    }

}
