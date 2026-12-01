/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Interval;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.IntervalsSet;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Vector1D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed.Line;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed.Segment;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed.Vector3D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import java.util.ArrayList;
import java.util.List;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class SubLine {
    private static final double DEFAULT_TOLERANCE = 1.0E-10;
    private final Line line;
    private final IntervalsSet remainingRegion;

    public SubLine(Line line, IntervalsSet remainingRegion) {
        this.line = line;
        this.remainingRegion = remainingRegion;
    }

    public SubLine(Vector3D start, Vector3D end, double tolerance) throws MathIllegalArgumentException {
        this(new Line(start, end, tolerance), SubLine.buildIntervalSet(start, end, tolerance));
    }

    public SubLine(Vector3D start, Vector3D end) throws MathIllegalArgumentException {
        this(start, end, 1.0E-10);
    }

    public SubLine(Segment segment) throws MathIllegalArgumentException {
        this(segment.getLine(), SubLine.buildIntervalSet(segment.getStart(), segment.getEnd(), segment.getLine().getTolerance()));
    }

    public List<Segment> getSegments() {
        List<Interval> list = this.remainingRegion.asList();
        ArrayList<Segment> segments = new ArrayList<Segment>(list.size());
        for (Interval interval : list) {
            Point start = this.line.toSpace((Point)new Vector1D(interval.getInf()));
            Point end = this.line.toSpace((Point)new Vector1D(interval.getSup()));
            segments.add(new Segment((Vector3D)start, (Vector3D)end, this.line));
        }
        return segments;
    }

    public Vector3D intersection(SubLine subLine, boolean includeEndPoints) {
        Vector3D v1D = this.line.intersection(subLine.line);
        if (v1D == null) {
            return null;
        }
        Region.Location loc1 = this.remainingRegion.checkPoint(this.line.toSubSpace((Point)v1D));
        Region.Location loc2 = subLine.remainingRegion.checkPoint(subLine.line.toSubSpace((Point)v1D));
        if (includeEndPoints) {
            return loc1 != Region.Location.OUTSIDE && loc2 != Region.Location.OUTSIDE ? v1D : null;
        }
        return loc1 == Region.Location.INSIDE && loc2 == Region.Location.INSIDE ? v1D : null;
    }

    private static IntervalsSet buildIntervalSet(Vector3D start, Vector3D end, double tolerance) throws MathIllegalArgumentException {
        Line line = new Line(start, end, tolerance);
        return new IntervalsSet(((Vector1D)line.toSubSpace((Point)start)).getX(), ((Vector1D)line.toSubSpace((Point)end)).getX(), tolerance);
    }
}

