/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerAnimationEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerItemHeldEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public class KeybindSpell
extends CommandSpell {
    private final Map<String, Keybinds> playerKeybinds = new HashMap<String, Keybinds>();
    private ItemStack wandItem;
    private ItemStack defaultSpellIcon;

    public KeybindSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        MagicItem magicIconItem;
        MagicItem magicWandItem = MagicItems.getMagicItemFromString(this.getConfigString("wand-item", "blaze_rod"));
        if (magicWandItem != null) {
            this.wandItem = magicWandItem.getItemStack();
        }
        if ((magicIconItem = MagicItems.getMagicItemFromString(this.getConfigString("default-spell-icon", "redstone"))) != null) {
            this.defaultSpellIcon = magicIconItem.getItemStack();
        }
    }

    @Override
    protected void initialize() {
        super.initialize();
        Util.forEachPlayerOnline(this::loadKeybinds);
    }

    private void loadKeybinds(Player player) {
        File file = new File(MagicSpells.plugin.getDataFolder(), "spellbooks" + File.separator + "keybinds-" + player.getName().toLowerCase() + ".txt");
        if (!file.exists()) {
            return;
        }
        try {
            Keybinds keybinds = new Keybinds(player);
            YamlConfiguration conf = new YamlConfiguration();
            conf.load(file);
            for (String key : conf.getKeys(false)) {
                int slot = Integer.parseInt(key);
                String spellName = conf.getString(key);
                Spell spell = MagicSpells.getSpellByInternalName(spellName);
                if (spell == null) continue;
                keybinds.setKeybind(slot, spell);
            }
            this.playerKeybinds.put(player.getName(), keybinds);
        }
        catch (Exception e) {
            MagicSpells.plugin.getLogger().severe("Failed to load player keybinds for " + player.getName());
            e.printStackTrace();
        }
    }

    private void saveKeybinds(Keybinds keybinds) {
        File file = new File(MagicSpells.plugin.getDataFolder(), "spellbooks" + File.separator + "keybinds-" + keybinds.player.getName().toLowerCase() + ".txt");
        YamlConfiguration conf = new YamlConfiguration();
        Spell[] binds = keybinds.keybinds;
        for (int i = 0; i < binds.length; ++i) {
            if (binds[i] == null) continue;
            conf.set(i + "", (Object)binds[i].getInternalName());
        }
        try {
            conf.save(file);
        }
        catch (IOException e) {
            MagicSpells.plugin.getLogger().severe("Failed to save keybinds for " + keybinds.player.getName());
            e.printStackTrace();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2.length != 1) {
                player.sendMessage("Invalid args.");
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Keybinds keybinds = this.playerKeybinds.computeIfAbsent(player.getName(), name -> new Keybinds(player));
            int slot = player.getInventory().getHeldItemSlot();
            ItemStack item = player.getEquipment().getItemInMainHand();
            if (args2[0].equalsIgnoreCase("clear")) {
                keybinds.clearKeybind(slot);
                this.saveKeybinds(keybinds);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            if (args2[0].equalsIgnoreCase("clearall")) {
                keybinds.clearKeybinds();
                this.saveKeybinds(keybinds);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            if (item != null && !BlockUtils.isAir(item.getType())) {
                player.sendMessage("Not empty.");
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellbook(player).getSpellByName(args2[0]);
            if (spell == null) {
                player.sendMessage("No spell.");
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            keybinds.setKeybind(slot, spell);
            keybinds.select(slot);
            this.saveKeybinds(keybinds);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @EventHandler
    public void onItemHeldChange(PlayerItemHeldEvent event) {
        Keybinds keybinds = this.playerKeybinds.get(event.getPlayer().getName());
        if (keybinds == null) {
            return;
        }
        keybinds.deselect(event.getPreviousSlot());
        keybinds.select(event.getNewSlot());
    }

    @EventHandler
    public void onAnimate(PlayerAnimationEvent event) {
        Keybinds keybinds = this.playerKeybinds.get(event.getPlayer().getName());
        if (keybinds == null) {
            return;
        }
        boolean casted = keybinds.castKeybind(event.getPlayer().getInventory().getHeldItemSlot());
        if (casted) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Keybinds keybinds = this.playerKeybinds.get(event.getPlayer().getName());
        if (keybinds == null) {
            return;
        }
        if (keybinds.hasKeybind(event.getPlayer().getInventory().getHeldItemSlot())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.loadKeybinds(event.getPlayer());
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }

    private class Keybinds {
        private final Player player;
        private final Spell[] keybinds;

        private Keybinds(Player player) {
            this.player = player;
            this.keybinds = new Spell[10];
        }

        private void deselect(int slot) {
            Spell spell = this.keybinds[slot];
            if (spell == null) {
                return;
            }
            ItemStack spellIcon = spell.getSpellIcon();
            if (spellIcon == null && KeybindSpell.this.defaultSpellIcon != null) {
                spellIcon = KeybindSpell.this.defaultSpellIcon;
            }
            MagicSpells.getVolatileCodeHandler().sendFakeSlotUpdate(this.player, slot, spellIcon);
        }

        private void select(int slot) {
            Spell spell = this.keybinds[slot];
            if (spell == null) {
                return;
            }
            if (KeybindSpell.this.wandItem == null) {
                return;
            }
            MagicSpells.getVolatileCodeHandler().sendFakeSlotUpdate(this.player, slot, KeybindSpell.this.wandItem);
        }

        private boolean hasKeybind(int slot) {
            return this.keybinds[slot] != null;
        }

        private boolean castKeybind(int slot) {
            Spell spell = this.keybinds[slot];
            if (spell == null) {
                return false;
            }
            spell.cast((LivingEntity)this.player);
            return true;
        }

        private void setKeybind(int slot, Spell spell) {
            this.keybinds[slot] = spell;
        }

        private void clearKeybind(int slot) {
            this.keybinds[slot] = null;
            MagicSpells.getVolatileCodeHandler().sendFakeSlotUpdate(this.player, slot, null);
        }

        private void clearKeybinds() {
            for (int i = 0; i < this.keybinds.length; ++i) {
                if (this.keybinds[i] == null) continue;
                this.keybinds[i] = null;
                MagicSpells.getVolatileCodeHandler().sendFakeSlotUpdate(this.player, i, null);
            }
        }
    }
}

