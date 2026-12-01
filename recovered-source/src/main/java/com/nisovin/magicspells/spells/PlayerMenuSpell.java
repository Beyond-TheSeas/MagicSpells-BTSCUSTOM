/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.SkullMeta
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class PlayerMenuSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private Map<UUID, Float> spellPower;
    private final int delay = this.getConfigInt("delay", 0);
    private final String title = this.getConfigString("title", "PlayerMenuSpell '" + this.internalName + "'");
    private final double radius = this.getConfigDouble("radius", 0.0);
    private final boolean stayOpen = this.getConfigBoolean("stay-open", false);
    private final boolean addOpener = this.getConfigBoolean("add-opener", false);
    private final String skullName = this.getConfigString("skull-name", "&6%t");
    private final String skullNameOffline = this.getConfigString("skull-name-offline", "&4%t");
    private final String skullNameRadius = this.getConfigString("skull-name-radius", "&4%t &3out of radius.");
    private final List<String> skullLore = this.getConfigStringList("skull-lore", null);
    private final String spellRangeName;
    private final String spellOfflineName = this.getConfigString("spell-offline", "");
    private final boolean castSpellsOnTarget;
    private final String spellOnLeftName;
    private final String spellOnRightName;
    private final String spellOnMiddleName;
    private final String spellOnSneakLeftName;
    private final String spellOnSneakRightName;
    private final List<String> playerModifiersStrings;
    private final String variableTarget;
    private Subspell spellOffline;
    private Subspell spellRange;
    private Subspell spellOnLeft;
    private Subspell spellOnRight;
    private Subspell spellOnMiddle;
    private Subspell spellOnSneakLeft;
    private Subspell spellOnSneakRight;
    private ModifierSet playerModifiers;

    public PlayerMenuSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.spellRangeName = this.getConfigString("spell-range", "");
        this.castSpellsOnTarget = this.getConfigBoolean("cast-spells-on-target", true);
        this.spellOnLeftName = this.getConfigString("spell-on-left", "");
        this.spellOnRightName = this.getConfigString("spell-on-right", "");
        this.spellOnMiddleName = this.getConfigString("spell-on-middle", "");
        this.spellOnSneakLeftName = this.getConfigString("spell-on-sneak-left", "");
        this.spellOnSneakRightName = this.getConfigString("spell-on-sneak-right", "");
        this.playerModifiersStrings = this.getConfigStringList("player-modifiers", null);
        this.variableTarget = this.getConfigString("variable-target", null);
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        if (this.playerModifiersStrings != null && !this.playerModifiersStrings.isEmpty()) {
            this.playerModifiers = new ModifierSet(this.playerModifiersStrings);
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOffline = this.initSubspell(this.spellOfflineName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-offline defined!");
        this.spellRange = this.initSubspell(this.spellRangeName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-range defined!");
        this.spellOnLeft = this.initSubspell(this.spellOnLeftName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-on-left defined!");
        this.spellOnRight = this.initSubspell(this.spellOnRightName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-on-right defined!");
        this.spellOnMiddle = this.initSubspell(this.spellOnMiddleName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-on-middle defined!");
        this.spellOnSneakLeft = this.initSubspell(this.spellOnSneakLeftName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-on-sneak-left defined!");
        this.spellOnSneakRight = this.initSubspell(this.spellOnSneakRightName, "PlayerMenuSpell '" + this.internalName + "' has an invalid spell-on-sneak-right defined!");
        this.spellPower = new HashMap<UUID, Float>();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            Player target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.openDelay(target, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        this.openDelay((Player)target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        this.openDelay((Player)target, power);
        return true;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (args2.length < 1) {
            return false;
        }
        Player player = Bukkit.getPlayer((String)args2[0]);
        if (player == null) {
            return false;
        }
        this.openDelay(player, 1.0f);
        return true;
    }

    private void openDelay(Player opener, float power) {
        this.spellPower.put(opener.getUniqueId(), Float.valueOf(power));
        if (this.delay > 0) {
            MagicSpells.scheduleDelayedTask(() -> this.open(opener), this.delay);
        } else {
            this.open(opener);
        }
    }

    private String translate(Player player, Player target, String string) {
        if (target != null) {
            string = string.replaceAll("%t", target.getName());
        }
        string = string.replaceAll("%a", player.getName());
        return Util.doVarReplacementAndColorize(player, string);
    }

    private void processClickSpell(Subspell subspell, Player caster, Player target, float power) {
        if (subspell == null) {
            return;
        }
        if (this.castSpellsOnTarget && subspell.isTargetedEntitySpell()) {
            subspell.castAtEntity((LivingEntity)caster, (LivingEntity)target, power);
            return;
        }
        if (this.castSpellsOnTarget && subspell.isTargetedLocationSpell()) {
            subspell.castAtLocation((LivingEntity)caster, target.getLocation(), power);
            return;
        }
        subspell.cast((LivingEntity)caster, power);
    }

    private void open(Player opener) {
        ArrayList<Player> players = new ArrayList<Player>(Bukkit.getOnlinePlayers());
        if (!this.addOpener) {
            players.remove(opener);
        }
        if (this.playerModifiers != null) {
            players.removeIf(player -> !this.playerModifiers.check((LivingEntity)player));
        }
        if (this.radius > 0.0) {
            players.removeIf(player -> opener.getLocation().distance(player.getLocation()) > this.radius);
        }
        int size = (int)Math.ceil((double)(players.size() + 1) / 9.0) * 9;
        Inventory inv = Bukkit.createInventory((InventoryHolder)opener, (int)size, (String)this.internalName);
        for (int i = 0; i < players.size(); ++i) {
            ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, 3);
            ItemMeta itemMeta = head.getItemMeta();
            SkullMeta skullMeta = (SkullMeta)itemMeta;
            if (skullMeta == null) continue;
            skullMeta.setOwningPlayer((OfflinePlayer)players.get(i));
            itemMeta.setDisplayName(this.translate(opener, (Player)players.get(i), this.skullName));
            if (this.skullLore != null) {
                ArrayList<String> lore = new ArrayList<String>();
                for (String loreLine : this.skullLore) {
                    lore.add(this.translate(opener, (Player)players.get(i), loreLine));
                }
                itemMeta.setLore(lore);
            }
            head.setItemMeta((ItemMeta)skullMeta);
            inv.setItem(i, head);
        }
        opener.openInventory(inv);
        Util.setInventoryTitle(opener, this.title, size);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.spellPower.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent event) {
        float power;
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals(this.internalName)) {
            return;
        }
        event.setCancelled(true);
        ItemStack item = event.getCurrentItem();
        if (item == null) {
            return;
        }
        ItemMeta itemMeta = item.getItemMeta();
        SkullMeta skullMeta = (SkullMeta)itemMeta;
        if (skullMeta == null) {
            return;
        }
        OfflinePlayer target = skullMeta.getOwningPlayer();
        float f = power = this.spellPower.containsKey(player.getUniqueId()) ? this.spellPower.get(player.getUniqueId()).floatValue() : 1.0f;
        if (target == null || !target.isOnline()) {
            itemMeta.setDisplayName(this.translate(player, null, this.skullNameOffline));
            if (this.spellOffline != null) {
                this.spellOffline.cast((LivingEntity)player, power);
            }
            if (this.stayOpen) {
                item.setItemMeta(itemMeta);
            } else {
                player.closeInventory();
                this.spellPower.remove(player.getUniqueId());
            }
            return;
        }
        itemMeta.setDisplayName(this.translate(player, (Player)target, this.skullName));
        item.setItemMeta(itemMeta);
        Player targetPlayer = (Player)target;
        if (this.radius > 0.0 && targetPlayer.getLocation().distance(player.getLocation()) > this.radius) {
            itemMeta.setDisplayName(this.translate(player, targetPlayer, this.skullNameRadius));
            if (this.spellRange != null) {
                this.spellRange.cast((LivingEntity)player, power);
            }
            if (this.stayOpen) {
                item.setItemMeta(itemMeta);
            } else {
                player.closeInventory();
                this.spellPower.remove(player.getUniqueId());
            }
            return;
        }
        switch (event.getClick()) {
            case LEFT: {
                this.processClickSpell(this.spellOnLeft, player, targetPlayer, power);
                break;
            }
            case RIGHT: {
                this.processClickSpell(this.spellOnRight, player, targetPlayer, power);
                break;
            }
            case MIDDLE: {
                this.processClickSpell(this.spellOnMiddle, player, targetPlayer, power);
                break;
            }
            case SHIFT_LEFT: {
                this.processClickSpell(this.spellOnSneakLeft, player, targetPlayer, power);
                break;
            }
            case SHIFT_RIGHT: {
                this.processClickSpell(this.spellOnSneakRight, player, targetPlayer, power);
            }
        }
        if (this.variableTarget != null && !this.variableTarget.isEmpty() && MagicSpells.getVariableManager().getVariable(this.variableTarget) != null) {
            MagicSpells.getVariableManager().set(this.variableTarget, player, target.getName());
        }
        if (this.stayOpen) {
            this.open(player);
        } else {
            player.closeInventory();
            this.spellPower.remove(player.getUniqueId());
        }
    }
}

