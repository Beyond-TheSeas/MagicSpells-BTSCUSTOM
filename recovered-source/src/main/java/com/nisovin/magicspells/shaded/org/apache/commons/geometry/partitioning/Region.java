/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.BSPTree;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.BoundaryProjection;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Side;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Region<S extends Space> {
    public Region<S> buildNew(BSPTree<S> var1);

    public Region<S> copySelf();

    public boolean isEmpty();

    public boolean isEmpty(BSPTree<S> var1);

    public boolean isFull();

    public boolean isFull(BSPTree<S> var1);

    public boolean contains(Region<S> var1);

    public Location checkPoint(Point<S> var1);

    public BoundaryProjection<S> projectToBoundary(Point<S> var1);

    public BSPTree<S> getTree(boolean var1);

    public double getBoundarySize();

    public double getSize();

    public Point<S> getBarycenter();

    @Deprecated
    public Side side(Hyperplane<S> var1);

    public SubHyperplane<S> intersection(SubHyperplane<S> var1);

    /*
     * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
     */
    public static enum Location {
        INSIDE,
        OUTSIDE,
        BOUNDARY;

    }
}

