/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.ChromosomePair;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Population;

public interface SelectionPolicy {
    public ChromosomePair select(Population var1) throws MathIllegalArgumentException;
}

