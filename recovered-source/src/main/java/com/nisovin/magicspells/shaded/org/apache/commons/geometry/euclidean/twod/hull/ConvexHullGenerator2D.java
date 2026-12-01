/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.hull;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.ConvergenceException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.Euclidean2D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.Vector2D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.hull.ConvexHull2D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.hull.ConvexHullGenerator;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface ConvexHullGenerator2D
extends ConvexHullGenerator<Euclidean2D, Vector2D> {
    public ConvexHull2D generate(Collection<Vector2D> var1) throws NullArgumentException, ConvergenceException;
}

