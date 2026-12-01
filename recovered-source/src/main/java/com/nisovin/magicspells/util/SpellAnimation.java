/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import java.util.HashSet;
import java.util.Set;

public abstract class SpellAnimation
implements Runnable {
    private static final Set<SpellAnimation> animations = new HashSet<SpellAnimation>();
    private int taskId;
    private final int delay;
    private final int interval;
    private int tick;

    public SpellAnimation(int interval) {
        this(0, interval, false);
    }

    public SpellAnimation(int interval, boolean autoStart) {
        this(0, interval, autoStart);
    }

    public SpellAnimation(int delay, int interval) {
        this(delay, interval, false);
    }

    public SpellAnimation(int delay, int interval, boolean autoStart) {
        this.delay = delay;
        this.interval = interval;
        this.tick = -1;
        animations.add(this);
        if (autoStart) {
            this.play();
        }
    }

    public void play() {
        this.taskId = MagicSpells.scheduleRepeatingTask(this, this.delay, this.interval);
    }

    public void stop(boolean removeEntry) {
        MagicSpells.cancelTask(this.taskId);
        if (removeEntry) {
            animations.remove(this);
        }
    }

    protected abstract void onTick(int var1);

    @Override
    public final void run() {
        this.onTick(++this.tick);
    }

    public static Set<SpellAnimation> getAnimations() {
        return animations;
    }
}

