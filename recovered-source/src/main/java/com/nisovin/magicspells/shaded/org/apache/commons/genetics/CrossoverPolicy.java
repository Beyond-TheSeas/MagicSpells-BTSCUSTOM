/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Chromosome;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.ChromosomePair;

public interface CrossoverPolicy {
    public ChromosomePair crossover(Chromosome var1, Chromosome var2) throws MathIllegalArgumentException;
}

