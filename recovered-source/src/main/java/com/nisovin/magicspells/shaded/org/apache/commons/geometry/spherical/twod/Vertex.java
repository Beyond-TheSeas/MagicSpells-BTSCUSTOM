/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod.Circle;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod.Edge;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod.S2Point;
import java.util.ArrayList;
import java.util.List;

public class Vertex {
    private final S2Point location;
    private Edge incoming;
    private Edge outgoing;
    private final List<Circle> circles;

    Vertex(S2Point location) {
        this.location = location;
        this.incoming = null;
        this.outgoing = null;
        this.circles = new ArrayList<Circle>();
    }

    public S2Point getLocation() {
        return this.location;
    }

    void bindWith(Circle circle) {
        this.circles.add(circle);
    }

    Circle sharedCircleWith(Vertex vertex) {
        for (Circle circle1 : this.circles) {
            for (Circle circle2 : vertex.circles) {
                if (circle1 != circle2) continue;
                return circle1;
            }
        }
        return null;
    }

    void setIncoming(Edge incoming) {
        this.incoming = incoming;
        this.bindWith(incoming.getCircle());
    }

    public Edge getIncoming() {
        return this.incoming;
    }

    void setOutgoing(Edge outgoing) {
        this.outgoing = outgoing;
        this.bindWith(outgoing.getCircle());
    }

    public Edge getOutgoing() {
        return this.outgoing;
    }
}

