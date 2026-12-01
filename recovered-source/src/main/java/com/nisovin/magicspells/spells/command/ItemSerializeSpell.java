/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.itemreader.alternative.AlternativeReaderManager;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemSerializeSpell
extends CommandSpell {
    private File dataFolder;
    private final String serializerKey = this.getConfigString("serializer-key", "external::spigot");
    private final int indentation = this.getConfigInt("indentation", 4);

    public ItemSerializeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    protected void initialize() {
        this.dataFolder = new File(MagicSpells.getInstance().getDataFolder(), "items");
        if (!this.dataFolder.exists()) {
            this.dataFolder.mkdirs();
        }
    }

    @Override
    protected void turnOff() {
        super.turnOff();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (player == null) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            ItemStack heldItem = player.getInventory().getItemInMainHand();
            if (InventoryUtil.isNothing(heldItem)) {
                player.sendMessage("You must be holding an item in your hand");
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.processItem(heldItem);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    private File makeFile() {
        File file = new File(this.dataFolder, System.currentTimeMillis() + ".yml");
        if (file.exists()) {
            return file;
        }
        try {
            file.createNewFile();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    private void processItem(ItemStack itemStack) {
        ConfigurationSection section = AlternativeReaderManager.serialize(this.serializerKey, itemStack);
        File file = this.makeFile();
        YamlConfiguration outputYaml = new YamlConfiguration();
        outputYaml.set("magic-items." + System.currentTimeMillis(), (Object)section);
        outputYaml.options().indent(this.indentation);
        try {
            outputYaml.save(file);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }
}

