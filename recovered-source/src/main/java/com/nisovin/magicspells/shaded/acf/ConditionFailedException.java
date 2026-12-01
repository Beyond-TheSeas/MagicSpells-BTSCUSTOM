/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;
import com.nisovin.magicspells.shaded.locales.MessageKey;
import com.nisovin.magicspells.shaded.locales.MessageKeyProvider;

public class ConditionFailedException
extends InvalidCommandArgument {
    public ConditionFailedException() {
        super(false);
    }

    public ConditionFailedException(MessageKeyProvider key, String ... replacements) {
        super(key, false, replacements);
    }

    public ConditionFailedException(MessageKey key, String ... replacements) {
        super(key, false, replacements);
    }

    public ConditionFailedException(String message) {
        super(message, false);
    }
}

