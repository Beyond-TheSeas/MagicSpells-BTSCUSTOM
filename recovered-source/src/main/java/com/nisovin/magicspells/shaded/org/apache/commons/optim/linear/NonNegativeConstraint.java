/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;

public class NonNegativeConstraint
implements OptimizationData {
    private final boolean isRestricted;

    public NonNegativeConstraint(boolean restricted) {
        this.isRestricted = restricted;
    }

    public boolean isRestrictedToNonNegative() {
        return this.isRestricted;
    }
}

