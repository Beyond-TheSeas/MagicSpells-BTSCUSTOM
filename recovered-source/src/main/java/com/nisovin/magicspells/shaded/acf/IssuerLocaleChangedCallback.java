/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import java.util.Locale;

public interface IssuerLocaleChangedCallback<I extends CommandIssuer> {
    public void onIssuerLocaleChange(I var1, Locale var2, Locale var3);
}

