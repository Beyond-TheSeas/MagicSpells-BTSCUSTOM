/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class CardanEulerSingularityException
extends MathIllegalStateException {
    private static final long serialVersionUID = -1360952845582206770L;

    public CardanEulerSingularityException(boolean isCardan) {
        super(isCardan ? LocalizedFormats.CARDAN_ANGLES_SINGULARITY : LocalizedFormats.EULER_ANGLES_SINGULARITY, new Object[0]);
    }
}

