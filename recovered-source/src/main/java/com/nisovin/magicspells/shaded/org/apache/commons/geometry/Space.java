/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathUnsupportedOperationException;
import java.io.Serializable;

public interface Space
extends Serializable {
    public int getDimension();

    public Space getSubSpace() throws MathUnsupportedOperationException;
}

