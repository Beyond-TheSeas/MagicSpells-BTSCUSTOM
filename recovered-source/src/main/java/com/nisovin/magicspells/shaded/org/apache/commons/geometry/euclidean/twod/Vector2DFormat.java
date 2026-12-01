/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathParseException;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Vector;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.VectorFormat;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.Euclidean2D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.twod.Vector2D;
import com.nisovin.magicspells.shaded.org.apache.commons.util.CompositeFormat;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Locale;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class Vector2DFormat
extends VectorFormat<Euclidean2D> {
    public Vector2DFormat() {
        super("{", "}", "; ", CompositeFormat.getDefaultNumberFormat());
    }

    public Vector2DFormat(NumberFormat format) {
        super("{", "}", "; ", format);
    }

    public Vector2DFormat(String prefix, String suffix, String separator) {
        super(prefix, suffix, separator, CompositeFormat.getDefaultNumberFormat());
    }

    public Vector2DFormat(String prefix, String suffix, String separator, NumberFormat format) {
        super(prefix, suffix, separator, format);
    }

    public static Vector2DFormat getInstance() {
        return Vector2DFormat.getInstance(Locale.getDefault());
    }

    public static Vector2DFormat getInstance(Locale locale) {
        return new Vector2DFormat(CompositeFormat.getDefaultNumberFormat(locale));
    }

    @Override
    public StringBuffer format(Vector<Euclidean2D> vector, StringBuffer toAppendTo, FieldPosition pos) {
        Vector2D p2 = (Vector2D)vector;
        return this.format(toAppendTo, pos, p2.getX(), p2.getY());
    }

    public Vector2D parse(String source) throws MathParseException {
        ParsePosition parsePosition = new ParsePosition(0);
        Vector2D result = this.parse(source, parsePosition);
        if (parsePosition.getIndex() == 0) {
            throw new MathParseException(source, parsePosition.getErrorIndex(), Vector2D.class);
        }
        return result;
    }

    public Vector2D parse(String source, ParsePosition pos) {
        double[] coordinates = this.parseCoordinates(2, source, pos);
        if (coordinates == null) {
            return null;
        }
        return new Vector2D(coordinates[0], coordinates[1]);
    }
}

