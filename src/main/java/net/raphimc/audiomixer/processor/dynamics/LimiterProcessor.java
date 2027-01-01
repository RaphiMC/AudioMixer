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
package net.raphimc.audiomixer.processor.dynamics;

import net.raphimc.audiomixer.parameter.FloatParameter;
import net.raphimc.audiomixer.processor.Processor;
import net.raphimc.audiomixer.util.buffer.AudioBuffer;
import net.raphimc.audiomixer.util.math.MathUtil;

import java.util.ArrayDeque;

public class LimiterProcessor extends Processor {

    private final FloatParameter attackMillis = FloatParameter.of(1F).withConstraint(FloatParameter.Constraint.GREATER_THAN_ZERO);
    private final FloatParameter holdMillis = FloatParameter.of(20F).withConstraint(FloatParameter.Constraint.POSITIVE);
    private final FloatParameter releaseMillis = FloatParameter.of(100F).withConstraint(FloatParameter.Constraint.GREATER_THAN_ZERO);
    private final FloatParameter lookaheadMillis = FloatParameter.of(5F).withConstraint(FloatParameter.Constraint.GREATER_THAN_ZERO);

    private float currentGain = 1F;
    private int remainingHoldFrames;

    public LimiterProcessor() {
    }

    public LimiterProcessor(final float attackMillis, final float releaseMillis, final float lookaheadMillis) {
        this(attackMillis, 20F, releaseMillis, lookaheadMillis);
    }

    public LimiterProcessor(final float attackMillis, final float holdMillis, final float releaseMillis, final float lookaheadMillis) {
        this.attackMillis.set(attackMillis);
        this.holdMillis.set(holdMillis);
        this.releaseMillis.set(releaseMillis);
        this.lookaheadMillis.set(lookaheadMillis);
    }

    @Override
    protected void processInternal(final AudioBuffer buffer) {
        final float millisPerFrame = buffer.format().frameCountToMillis(1);
        final float attackCoefficient = computeCoefficient(millisPerFrame, this.attackMillis.get());
        final int holdFrameCount = buffer.format().millisToFrameCount(this.holdMillis.get());
        final float releaseCoefficient = computeCoefficient(millisPerFrame, this.releaseMillis.get());
        final int lookaheadFrameCount = buffer.format().millisToFrameCount(this.lookaheadMillis.get());
        final int channelCount = buffer.format().channelCount();
        final float[] samples = buffer.samples();
        this.remainingHoldFrames = Math.min(this.remainingHoldFrames, holdFrameCount);

        final float[] framePeaks = new float[buffer.frameCount()];
        for (int frameIndex = 0; frameIndex < framePeaks.length; frameIndex++) {
            for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                framePeaks[frameIndex] = Math.max(Math.abs(samples[frameIndex * channelCount + channelIndex]), framePeaks[frameIndex]);
            }
        }
        final LookaheadPeakWindow window = new LookaheadPeakWindow(framePeaks, lookaheadFrameCount);
        for (int frameIndex = 0; frameIndex < framePeaks.length; frameIndex++) {
            final float peakAhead = window.getMax(frameIndex);
            final float targetGain = peakAhead > 1F ? 1F / peakAhead : 1F;
            if (targetGain <= this.currentGain) {
                this.currentGain = MathUtil.multiplyAndAdd(targetGain - this.currentGain, attackCoefficient, this.currentGain);
                this.remainingHoldFrames = holdFrameCount;
            } else if (this.remainingHoldFrames > 0) {
                this.remainingHoldFrames--;
            } else {
                this.currentGain = MathUtil.multiplyAndAdd(targetGain - this.currentGain, releaseCoefficient, this.currentGain);
            }
            for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                samples[frameIndex * channelCount + channelIndex] *= this.currentGain;
            }
        }
    }

    public FloatParameter attackMillis() {
        return this.attackMillis;
    }

    public FloatParameter holdMillis() {
        return this.holdMillis;
    }

    public FloatParameter releaseMillis() {
        return this.releaseMillis;
    }

    public FloatParameter lookaheadMillis() {
        return this.lookaheadMillis;
    }

    public float getCurrentGain() {
        return this.currentGain;
    }

    public float getCurrentGainDb() {
        return MathUtil.gainToDb(this.currentGain);
    }

    private static float computeCoefficient(final float millisPerFrame, final float timeConstantMillis) {
        return 1F - (float) Math.exp(-millisPerFrame / timeConstantMillis);
    }

    private static final class LookaheadPeakWindow {

        private final float[] framePeaks;
        private final int lookaheadFrameCount;
        private final ArrayDeque<Integer> maxIndices = new ArrayDeque<>();
        private int expandedUntil = -1;

        private LookaheadPeakWindow(final float[] framePeaks, final int lookaheadFrameCount) {
            this.framePeaks = framePeaks;
            this.lookaheadFrameCount = lookaheadFrameCount;
        }

        private float getMax(final int frameIndex) {
            final int windowEnd = Math.min(frameIndex + this.lookaheadFrameCount, this.framePeaks.length - 1);
            while (this.expandedUntil < windowEnd) { // Expand window to the right
                this.expandedUntil++;
                while (!this.maxIndices.isEmpty() && this.framePeaks[this.maxIndices.peekLast()] <= this.framePeaks[this.expandedUntil]) { // Maintain decreasing order (max at front)
                    this.maxIndices.removeLast();
                }
                this.maxIndices.addLast(this.expandedUntil);
            }
            while (!this.maxIndices.isEmpty() && this.maxIndices.peekFirst() < frameIndex) { // Remove elements outside the left side of the window
                this.maxIndices.removeFirst();
            }
            return this.maxIndices.isEmpty() ? 0F : this.framePeaks[this.maxIndices.peekFirst()];
        }

    }

}
