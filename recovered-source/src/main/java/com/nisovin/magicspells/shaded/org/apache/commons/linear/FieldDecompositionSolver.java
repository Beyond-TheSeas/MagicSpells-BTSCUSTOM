/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.FieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.FieldMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.FieldVector;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldDecompositionSolver<T extends FieldElement<T>> {
    public FieldVector<T> solve(FieldVector<T> var1);

    public FieldMatrix<T> solve(FieldMatrix<T> var1);

    public boolean isNonSingular();

    public FieldMatrix<T> getInverse();
}

