/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception.util;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import java.util.Locale;

public class DummyLocalizable
implements Localizable {
    private static final long serialVersionUID = 8843275624471387299L;
    private final String source;

    public DummyLocalizable(String source) {
        this.source = source;
    }

    public String getSourceString() {
        return this.source;
    }

    public String getLocalizedString(Locale locale) {
        return this.source;
    }

    public String toString() {
        return this.source;
    }
}

