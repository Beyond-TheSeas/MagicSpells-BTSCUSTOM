/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Hyperplane<S extends Space> {
    public Hyperplane<S> copySelf();

    public double getOffset(Point<S> var1);

    public Point<S> project(Point<S> var1);

    public double getTolerance();

    public boolean sameOrientationAs(Hyperplane<S> var1);

    public SubHyperplane<S> wholeHyperplane();

    public Region<S> wholeSpace();
}

