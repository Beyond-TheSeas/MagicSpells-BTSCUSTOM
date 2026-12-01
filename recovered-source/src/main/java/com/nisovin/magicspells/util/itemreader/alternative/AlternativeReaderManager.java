/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util.itemreader.alternative;

import com.nisovin.magicspells.util.itemreader.alternative.ItemConfigTransformer;
import com.nisovin.magicspells.util.itemreader.alternative.SpigotReader;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class AlternativeReaderManager {
    private static final Map<String, ItemConfigTransformer> readers = new HashMap<String, ItemConfigTransformer>();
    private static final String KEY_PROCESSOR = "type";

    private static void register(ItemConfigTransformer transformer) {
        String key = transformer.getReaderKey();
        readers.put(key, transformer);
    }

    public static ItemConfigTransformer getReader(String type) {
        if (type == null) {
            return null;
        }
        return readers.get(type.toLowerCase());
    }

    public static ItemStack deserialize(ConfigurationSection configurationSection) {
        if (configurationSection == null) {
            return null;
        }
        ItemConfigTransformer transformer = AlternativeReaderManager.getReader(configurationSection.getString(KEY_PROCESSOR));
        if (transformer == null) {
            return null;
        }
        return transformer.deserialize(configurationSection);
    }

    public static ConfigurationSection serialize(String processor, ItemStack itemStack) {
        ItemConfigTransformer serializer = AlternativeReaderManager.getReader(processor);
        if (serializer == null) {
            return null;
        }
        ConfigurationSection ret = serializer.serialize(itemStack);
        if (ret == null) {
            return null;
        }
        ret.set(KEY_PROCESSOR, (Object)serializer.getReaderKey());
        return ret;
    }

    static {
        AlternativeReaderManager.register(new SpigotReader());
    }
}

