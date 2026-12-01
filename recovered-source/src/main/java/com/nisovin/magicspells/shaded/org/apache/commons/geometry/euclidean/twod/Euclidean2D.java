/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Euclidean1D;
import java.io.Serializable;

public class Euclidean2D
implements Serializable,
Space {
    private static final long serialVersionUID = 4793432849757649566L;

    private Euclidean2D() {
    }

    public static Euclidean2D getInstance() {
        return LazyHolder.INSTANCE;
    }

    public int getDimension() {
        return 2;
    }

    public Euclidean1D getSubSpace() {
        return Euclidean1D.getInstance();
    }

    private Object readResolve() {
        return LazyHolder.INSTANCE;
    }

    private static class LazyHolder {
        private static final Euclidean2D INSTANCE = new Euclidean2D();

        private LazyHolder() {
        }
    }
}

