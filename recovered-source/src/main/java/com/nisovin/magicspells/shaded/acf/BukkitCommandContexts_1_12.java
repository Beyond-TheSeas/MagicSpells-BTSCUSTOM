/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.NamespacedKey
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.BukkitCommandContexts;
import org.bukkit.NamespacedKey;

class BukkitCommandContexts_1_12 {
    BukkitCommandContexts_1_12() {
    }

    static void register(BukkitCommandContexts contexts) {
        contexts.registerContext(NamespacedKey.class, c -> {
            String arg = c.popFirstArg();
            String[] split = ACFPatterns.COLON.split(arg, 2);
            if (split.length == 1) {
                String namespace = c.getFlagValue("namespace", (String)null);
                if (namespace == null) {
                    return NamespacedKey.minecraft((String)split[0]);
                }
                return new NamespacedKey(namespace, split[0]);
            }
            return new NamespacedKey(split[0], split[1]);
        });
    }
}

