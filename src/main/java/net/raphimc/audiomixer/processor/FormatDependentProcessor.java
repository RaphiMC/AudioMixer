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
package net.raphimc.audiomixer.processor;

import net.raphimc.audiomixer.util.AudioFormat;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;

public abstract class FormatDependentProcessor<IP extends FormatDependentProcessor.InternalProcessor> extends Processor {

    private IP internalProcessor;

    @Override
    protected void processInternal(final AudioBuffer buffer) {
        if (this.internalProcessor == null || !this.internalProcessor.supports(buffer.format())) {
            this.internalProcessor = this.createInternalProcessor(buffer.format());
        }
        this.internalProcessor.process(buffer);
    }

    protected abstract IP createInternalProcessor(final AudioFormat format);

    protected IP getInternalProcessor() {
        return this.internalProcessor;
    }

    protected abstract static class InternalProcessor extends Processor {

        protected final AudioFormat format;

        protected InternalProcessor(final AudioFormat format) {
            this.format = format;
        }

        protected boolean supports(final AudioFormat other) {
            return this.format.equals(other);
        }

    }

}
