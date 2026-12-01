/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class BoundaryProjection<S extends Space> {
    private final Point<S> original;
    private final Point<S> projected;
    private final double offset;

    public BoundaryProjection(Point<S> original, Point<S> projected, double offset) {
        this.original = original;
        this.projected = projected;
        this.offset = offset;
    }

    public Point<S> getOriginal() {
        return this.original;
    }

    public Point<S> getProjected() {
        return this.projected;
    }

    public double getOffset() {
        return this.offset;
    }
}

