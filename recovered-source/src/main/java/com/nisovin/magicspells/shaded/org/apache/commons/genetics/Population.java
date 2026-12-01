/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Chromosome;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Population
extends Iterable<Chromosome> {
    public int getPopulationSize();

    public int getPopulationLimit();

    public Population nextGeneration();

    public void addChromosome(Chromosome var1) throws NumberIsTooLargeException;

    public Chromosome getFittestChromosome();
}

