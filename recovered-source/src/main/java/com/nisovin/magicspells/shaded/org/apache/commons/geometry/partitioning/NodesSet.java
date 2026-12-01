/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Space;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.BSPTree;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class NodesSet<S extends Space>
implements Iterable<BSPTree<S>> {
    private List<BSPTree<S>> list = new ArrayList<BSPTree<S>>();

    public void add(BSPTree<S> node) {
        for (BSPTree<S> existing : this.list) {
            if (node != existing) continue;
            return;
        }
        this.list.add(node);
    }

    public void addAll(Iterable<BSPTree<S>> iterator2) {
        for (BSPTree<S> node : iterator2) {
            this.add(node);
        }
    }

    @Override
    public Iterator<BSPTree<S>> iterator() {
        return this.list.iterator();
    }
}

