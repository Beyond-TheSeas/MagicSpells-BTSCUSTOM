/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;
import java.util.ArrayList;
import java.util.List;

public class ShowCommandHelp
extends InvalidCommandArgument {
    List<String> searchArgs = null;
    boolean search = false;

    public ShowCommandHelp() {
    }

    public ShowCommandHelp(boolean search) {
        this.search = search;
    }

    public ShowCommandHelp(List<String> args2) {
        this(true);
        this.searchArgs = new ArrayList<String>(args2);
    }
}

