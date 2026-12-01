/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.random;

public interface RandomGenerator {
    public void setSeed(int var1);

    public void setSeed(int[] var1);

    public void setSeed(long var1);

    public void nextBytes(byte[] var1);

    public int nextInt();

    public int nextInt(int var1);

    public long nextLong();

    public boolean nextBoolean();

    public float nextFloat();

    public double nextDouble();

    public double nextGaussian();
}

