/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonSyntaxException
 *  com.google.gson.TypeAdapter
 *  com.google.gson.stream.JsonReader
 *  com.google.gson.stream.JsonToken
 *  org.bukkit.Color
 *  org.bukkit.Material
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.potion.PotionType
 */
package com.nisovin.magicspells.util.magicitems;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.EnchantmentHandler;
import com.nisovin.magicspells.handlers.PotionEffectHandler;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionType;

public class MagicItemDataParser {
    private static final Gson gson = new Gson();
    private static final TypeAdapter<JsonElement> jsonElementTypeAdapter = gson.getAdapter(JsonElement.class);
    public static final String DATA_REGEX = "(?=(?:(?:[^\"]*\"){2})*[^\"]*$)(?![^{]*})(?![^\\[]*\\])\\|+";

    public static MagicItemData parseMagicItemData(String str) {
        Material type;
        String[] args2 = str.split("\\{", 2);
        if (args2.length < 2) {
            Material type2;
            String s = str.trim();
            byte data = 0;
            if (s.contains(":")) {
                String[] split_ = s.split(":");
                s = split_[0];
                data = Byte.parseByte(split_[1]);
            }
            if ((type2 = Util.getMaterial(s)) == null) {
                return null;
            }
            MagicItemData magicItemData = new MagicItemData();
            magicItemData.setType(type2);
            magicItemData.setData(data);
            return magicItemData;
        }
        args2[1] = "{" + args2[1];
        String name = null;
        int amount = 1;
        int durability = -1;
        int customModelData = 0;
        boolean unbreakable = false;
        Color color = null;
        PotionType potionType = PotionType.UNCRAFTABLE;
        String title = null;
        String author = null;
        HashMap<Enchantment, Integer> enchantments = new HashMap<Enchantment, Integer>();
        ArrayList<String> lore = null;
        String s = args2[0].trim();
        byte itemData = 0;
        if (s.contains(":")) {
            String[] split_ = s.split(":");
            s = split_[0];
            itemData = Byte.parseByte(split_[1]);
        }
        if ((type = Util.getMaterial(s)) == null) {
            return null;
        }
        JsonReader jsonReader = new JsonReader((Reader)new StringReader(args2[1]));
        jsonReader.setLenient(true);
        try {
            while (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                JsonElement jsonElement = (JsonElement)jsonElementTypeAdapter.read(jsonReader);
                if (!jsonElement.isJsonObject()) continue;
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                Set jsonEntries = jsonObject.entrySet();
                for (Map.Entry entry : jsonEntries) {
                    String key = (String)entry.getKey();
                    JsonElement value = (JsonElement)entry.getValue();
                    if (key.equalsIgnoreCase("name")) {
                        name = value.getAsString();
                    }
                    if (key.equalsIgnoreCase("amount")) {
                        amount = value.getAsInt();
                    }
                    if (key.equalsIgnoreCase("durability")) {
                        durability = value.getAsInt();
                    }
                    if (key.equalsIgnoreCase("custommodeldata")) {
                        customModelData = value.getAsInt();
                    }
                    if (key.equalsIgnoreCase("unbreakable")) {
                        unbreakable = value.getAsBoolean();
                    }
                    if (key.equalsIgnoreCase("color")) {
                        try {
                            color = Color.fromRGB((int)Integer.parseInt(value.getAsString().replace("#", ""), 16));
                        }
                        catch (NumberFormatException e) {
                            DebugHandler.debugNumberFormat(e);
                        }
                    }
                    if (key.equalsIgnoreCase("potion")) {
                        potionType = PotionEffectHandler.getPotionType(value.getAsString());
                    }
                    if (key.equalsIgnoreCase("title")) {
                        title = value.getAsString();
                    }
                    if (key.equalsIgnoreCase("author")) {
                        author = value.getAsString();
                    }
                    if (key.equalsIgnoreCase("enchants") || key.equalsIgnoreCase("enchantments")) {
                        Map objectMap;
                        if (!value.isJsonObject()) continue;
                        try {
                            objectMap = (Map)gson.fromJson(value.getAsJsonObject().toString(), HashMap.class);
                        }
                        catch (JsonSyntaxException exception) {
                            MagicSpells.error("Invalid enchantment syntax!");
                            continue;
                        }
                        if (objectMap == null) continue;
                        for (Object o : objectMap.keySet()) {
                            Enchantment enchantment = EnchantmentHandler.getEnchantment(o.toString());
                            int v = (int)Double.parseDouble(objectMap.get(o).toString().trim());
                            enchantments.put(enchantment, v);
                        }
                    }
                    if (!key.equalsIgnoreCase("lore") || !value.isJsonArray()) continue;
                    lore = new ArrayList<String>();
                    JsonArray jsonArray = value.getAsJsonArray();
                    for (JsonElement elementInside : jsonArray) {
                        lore.add(elementInside.getAsString());
                    }
                }
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        MagicItemData data = new MagicItemData();
        data.setType(type);
        data.setData(itemData);
        data.setName(name);
        data.setAmount(amount);
        data.setDurability(durability);
        data.setCustomModelData(customModelData);
        data.setUnbreakable(unbreakable);
        data.setColor(color);
        data.setPotionType(potionType);
        data.setTitle(title);
        data.setAuthor(author);
        data.setEnchantments(enchantments);
        data.setLore(lore);
        return data;
    }
}

