/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.twod.util;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.Neuron;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.twod.NeuronSquareMesh2D;
import java.util.HashMap;
import java.util.Map;

public class LocationFinder {
    private final Map<Long, Location> locations = new HashMap<Long, Location>();

    public LocationFinder(NeuronSquareMesh2D map) {
        int nR = map.getNumberOfRows();
        int nC = map.getNumberOfColumns();
        for (int r = 0; r < nR; ++r) {
            for (int c = 0; c < nC; ++c) {
                Long id = map.getNeuron(r, c).getIdentifier();
                if (this.locations.get(id) != null) {
                    throw new MathIllegalStateException();
                }
                this.locations.put(id, new Location(r, c));
            }
        }
    }

    public Location getLocation(Neuron n) {
        return this.locations.get(n.getIdentifier());
    }

    public static class Location {
        private final int row;
        private final int column;

        public Location(int row, int column) {
            this.row = row;
            this.column = column;
        }

        public int getRow() {
            return this.row;
        }

        public int getColumn() {
            return this.column;
        }
    }
}

