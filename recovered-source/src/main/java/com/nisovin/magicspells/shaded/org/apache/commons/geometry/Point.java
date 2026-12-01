/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import java.io.Serializable;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Point<S extends Space>
extends Serializable {
    public Space getSpace();

    public boolean isNaN();

    public double distance(Point<S> var1);
}

