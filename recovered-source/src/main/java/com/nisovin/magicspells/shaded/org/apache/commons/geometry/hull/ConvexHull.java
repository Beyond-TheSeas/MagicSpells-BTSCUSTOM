/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.hull;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.InsufficientDataException;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import java.io.Serializable;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface ConvexHull<S extends Space, P extends Point<S>>
extends Serializable {
    public P[] getVertices();

    public Region<S> createRegion() throws InsufficientDataException;
}

