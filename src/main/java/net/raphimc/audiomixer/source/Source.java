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
package net.raphimc.audiomixer.source;

import net.raphimc.audiomixer.automation.Automations;
import net.raphimc.audiomixer.processor.Processors;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

public abstract class Source {

    private final Automations automations = new Automations();
    private final Processors processors = new Processors();

    public void render(final AudioBuffer buffer) {
        this.automations.process(buffer);
        this.renderInternal(buffer);
        this.processors.process(buffer);
    }

    protected abstract void renderInternal(final AudioBuffer buffer);

    public Automations automations() {
        return this.automations;
    }

    public Processors processors() {
        return this.processors;
    }

}
