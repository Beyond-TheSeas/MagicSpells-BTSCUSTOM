/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Transform<S extends Space, T extends Space> {
    public Point<S> apply(Point<S> var1);

    public Hyperplane<S> apply(Hyperplane<S> var1);

    public SubHyperplane<T> apply(SubHyperplane<T> var1, Hyperplane<S> var2, Hyperplane<S> var3);
}

