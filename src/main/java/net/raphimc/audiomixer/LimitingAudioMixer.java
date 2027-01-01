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

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.dynamics.GainProcessor;
import net.raphimc.audiomixer.processor.dynamics.LimiterProcessor;
import net.raphimc.audiomixer.processor.effect.HardClipProcessor;
import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

public class LimitingAudioMixer extends AudioMixer {

    private final LimiterProcessor limiterProcessor = new LimiterProcessor();
    private final GainProcessor gainProcessor = new GainProcessor();
    private final HardClipProcessor hardClipProcessor = new HardClipProcessor();

    public LimitingAudioMixer(final AudioFormat format) {
        super(format);
    }

    @Override
    public void render(final AudioBuffer buffer) {
        super.render(buffer);
        this.limiterProcessor.process(buffer);
        this.gainProcessor.process(buffer);
        this.hardClipProcessor.process(buffer);
    }

    public FloatParameter gain() {
        return this.gainProcessor.gain();
    }

    public FloatParameter gainDb() {
        return this.gainProcessor.gainDb();
    }

    public LimiterProcessor getLimiterProcessor() {
        return this.limiterProcessor;
    }

    public GainProcessor getGainProcessor() {
        return this.gainProcessor;
    }

}
