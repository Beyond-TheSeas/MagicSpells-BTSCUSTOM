/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathUnsupportedOperationException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import java.io.Serializable;

public class Euclidean1D
implements Serializable,
Space {
    private static final long serialVersionUID = -1178039568877797126L;

    private Euclidean1D() {
    }

    public static Euclidean1D getInstance() {
        return LazyHolder.INSTANCE;
    }

    public int getDimension() {
        return 1;
    }

    public Space getSubSpace() throws NoSubSpaceException {
        throw new NoSubSpaceException();
    }

    private Object readResolve() {
        return LazyHolder.INSTANCE;
    }

    public static class NoSubSpaceException
    extends MathUnsupportedOperationException {
        private static final long serialVersionUID = 20140225L;

        public NoSubSpaceException() {
            super(LocalizedFormats.NOT_SUPPORTED_IN_DIMENSION_N, 1);
        }
    }

    private static class LazyHolder {
        private static final Euclidean1D INSTANCE = new Euclidean1D();

        private LazyHolder() {
        }
    }
}

