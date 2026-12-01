/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Keyed
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.event.Listener
 *  org.bukkit.inventory.FurnaceRecipe
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.Recipe
 *  org.bukkit.inventory.ShapedRecipe
 *  org.bukkit.inventory.ShapelessRecipe
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.handlers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.Listener;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.Plugin;

public class RecipeHandler
implements Listener {
    private static final Map<String, Recipe> recipes = new HashMap<String, Recipe>();

    public static void create(ConfigurationSection config) {
        NamespacedKey namespaceKey;
        String namespaceKeyString;
        String group;
        String type = config.getString("type", "shaped");
        if (type == null) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'type' defined.");
            return;
        }
        type = type.toLowerCase();
        String itemString = config.getString("result");
        if (itemString == null || itemString.isEmpty()) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'result' item defined.");
            return;
        }
        MagicItem magicItem = MagicItems.getMagicItemFromString(itemString);
        if (magicItem == null) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'result' item defined.");
            return;
        }
        ItemStack result = magicItem.getItemStack();
        int quantity = config.getInt("quantity", 1);
        if (quantity > 1) {
            result.setAmount(quantity);
        }
        if ((group = config.getString("group")) == null) {
            group = "";
        }
        if ((namespaceKeyString = config.getString("namespace-key")) == null || namespaceKeyString.isEmpty()) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'namespace-key' defined.");
            return;
        }
        try {
            namespaceKey = new NamespacedKey((Plugin)MagicSpells.plugin, namespaceKeyString.toLowerCase());
        }
        catch (IllegalArgumentException e) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'namespace-key' defined: " + namespaceKeyString);
            MagicSpells.handleException(e);
            return;
        }
        Recipe recipe = null;
        switch (type) {
            case "shaped": {
                recipe = RecipeHandler.createShapedRecipe(config, namespaceKey, result, group);
                break;
            }
            case "shapeless": {
                recipe = RecipeHandler.createShapelessRecipe(config, namespaceKey, result, group);
                break;
            }
            case "smoking": 
            case "campfire": 
            case "blasting": 
            case "furnace": {
                recipe = RecipeHandler.createCookingRecipe(config, type, namespaceKey, result, group);
                break;
            }
            case "stonecutting": {
                recipe = RecipeHandler.createStoneCuttingRecipe(config, namespaceKey, result, group);
                break;
            }
            case "smithing": {
                recipe = RecipeHandler.createSmithingRecipe(config, namespaceKey, result);
                break;
            }
            default: {
                MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'type' defined.");
            }
        }
        if (recipe == null) {
            return;
        }
        Bukkit.addRecipe((Recipe)recipe);
        recipes.put(config.getName(), recipe);
    }

    public static Map<String, Recipe> getRecipes() {
        return recipes;
    }

    private static Recipe createShapedRecipe(ConfigurationSection config, NamespacedKey namespaceKey, ItemStack result, String group) {
        ShapedRecipe recipe = new ShapedRecipe(namespaceKey, result);
        List shape = config.getStringList("shape");
        if (shape.isEmpty()) {
            MagicSpells.error("Recipe '" + config.getName() + "' has an invalid 'shape' defined.");
            return null;
        }
        try {
            recipe.shape(shape.toArray(new String[0]));
        }
        catch (IllegalArgumentException e) {
            MagicSpells.handleException(e);
            return null;
        }
        ConfigurationSection shapedIngredients = config.getConfigurationSection("ingredients");
        if (shapedIngredients == null) {
            MagicSpells.error("Recipe '" + config.getName() + "' has no 'ingredients' defined.");
            return null;
        }
        for (String ingredientKey : shapedIngredients.getKeys(false)) {
            if (ingredientKey.length() != 1) {
                MagicSpells.error("Recipe '" + config.getName() + "' has an invalid ingredient key defined: " + ingredientKey);
                return null;
            }
            Material ingredient = RecipeHandler.getMaterial(shapedIngredients.getString(ingredientKey), "Recipe '" + config.getName() + "' has an invalid 'ingredient' defined under key '" + ingredientKey + "'.");
            if (ingredient == null) {
                return null;
            }
            recipe.setIngredient(ingredientKey.charAt(0), ingredient);
        }
        return recipe;
    }

    private static Recipe createShapelessRecipe(ConfigurationSection config, NamespacedKey namespaceKey, ItemStack result, String group) {
        ShapelessRecipe recipe = new ShapelessRecipe(namespaceKey, result);
        List shapelessIngredients = config.getStringList("ingredients");
        if (shapelessIngredients.isEmpty()) {
            MagicSpells.error("Recipe '" + config.getName() + "' has no 'ingredients' defined.");
            return null;
        }
        for (String ingredientString : shapelessIngredients) {
            Material ingredient = RecipeHandler.getMaterial(ingredientString, "Recipe '" + config.getName() + "' has an invalid ingredient defined: " + ingredientString);
            if (ingredient == null) {
                return null;
            }
            recipe.addIngredient(ingredient);
        }
        return recipe;
    }

    private static Recipe createCookingRecipe(ConfigurationSection config, String type, NamespacedKey namespaceKey, ItemStack result, String group) {
        Material ingredient = RecipeHandler.getMaterial(config.getString("ingredient"), "Recipe '" + config.getName() + "' has an invalid 'ingredient' defined.");
        if (ingredient == null) {
            return null;
        }
        float experience = (float)config.getDouble("experience", 0.0);
        int cookingTime = config.getInt("cooking-time", 0);
        if (type.equals("furnace")) {
            FurnaceRecipe recipe = new FurnaceRecipe(result, ingredient);
            recipe.setExperience(experience);
            return recipe;
        }
        Recipe recipe = MagicSpells.getVolatileCodeHandler().createCookingRecipe(type, namespaceKey, group, result, ingredient, experience, cookingTime);
        if (recipe == null) {
            MagicSpells.error("Recipe type '" + type + "' on recipe '" + config.getName() + "' is unsupported on this version of spigot.");
        }
        return recipe;
    }

    private static Recipe createStoneCuttingRecipe(ConfigurationSection config, NamespacedKey namespaceKey, ItemStack result, String group) {
        Material ingredient = RecipeHandler.getMaterial(config.getString("ingredient"), "Recipe '" + config.getName() + "' has an invalid 'ingredient' defined.");
        if (ingredient == null) {
            return null;
        }
        Recipe recipe = MagicSpells.getVolatileCodeHandler().createStonecutterRecipe(namespaceKey, group, result, ingredient);
        if (recipe == null) {
            MagicSpells.error("Recipe type 'stonecutting' on recipe '" + config.getName() + "' is unsupported on this version of spigot.");
        }
        return recipe;
    }

    private static Recipe createSmithingRecipe(ConfigurationSection config, NamespacedKey namespaceKey, ItemStack result) {
        Material base = RecipeHandler.getMaterial(config.getString("base"), "Recipe '" + config.getName() + "' has an invalid 'base' defined.");
        if (base == null) {
            return null;
        }
        Material addition = RecipeHandler.getMaterial(config.getString("base"), "Recipe '" + config.getName() + "' has an invalid 'addition' defined.");
        if (addition == null) {
            return null;
        }
        Recipe recipe = MagicSpells.getVolatileCodeHandler().createSmithingRecipe(namespaceKey, result, base, addition);
        if (recipe == null) {
            MagicSpells.error("Recipe type 'stonecutting' on recipe '" + config.getName() + "' is unsupported on this version of spigot.");
        }
        return recipe;
    }

    public static void clearRecipes() {
        Iterator iterator2 = Bukkit.recipeIterator();
        while (iterator2.hasNext()) {
            Recipe recipe = (Recipe)iterator2.next();
            if (!(recipe instanceof Keyed) || !((Keyed)recipe).getKey().getNamespace().equals("magicspells")) continue;
            iterator2.remove();
        }
    }

    private static Material getMaterial(String materialName, String errorMsg) {
        if (materialName == null || materialName.isEmpty()) {
            MagicSpells.error(errorMsg);
            return null;
        }
        Material material = null;
        try {
            material = Material.getMaterial((String)materialName.toUpperCase());
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        if (material == null) {
            MagicSpells.error(errorMsg);
            return null;
        }
        return material;
    }
}

