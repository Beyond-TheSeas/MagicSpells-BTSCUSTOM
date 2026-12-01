/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception.util;

import java.io.Serializable;
import java.util.Locale;

public interface Localizable
extends Serializable {
    public String getSourceString();

    public String getLocalizedString(Locale var1);
}

