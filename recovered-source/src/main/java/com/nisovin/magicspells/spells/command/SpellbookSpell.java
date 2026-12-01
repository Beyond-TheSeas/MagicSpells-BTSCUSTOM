/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.permissions.Permissible
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.permissions.Permissible;

public class SpellbookSpell
extends CommandSpell {
    private static final Pattern PATTERN_CAST_ARG_USAGE = Pattern.compile("^[0-9]+$");
    private ArrayList<String> bookSpells = new ArrayList();
    private ArrayList<Integer> bookUses = new ArrayList();
    private ArrayList<MagicLocation> bookLocations = new ArrayList();
    private Material spellbookBlock;
    private final String spellbookBlockName = this.getConfigString("spellbook-block", "bookshelf");
    private final int defaultUses;
    private final boolean destroyBookcase;
    private final String strUsage;
    private final String strNoSpell;
    private final String strLearned;
    private final String strNoTarget;
    private final String strCantTeach;
    private final String strCantLearn;
    private final String strLearnError;
    private final String strCantDestroy;
    private final String strHasSpellbook;
    private final String strAlreadyKnown;

    public SpellbookSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.spellbookBlock = Util.getMaterial(this.spellbookBlockName);
        if (this.spellbookBlock == null || !this.spellbookBlock.isBlock()) {
            MagicSpells.error("SpellbookSpell '" + this.internalName + "' has an invalid spellbook-block defined!");
            this.spellbookBlock = null;
        }
        this.defaultUses = this.getConfigInt("default-uses", -1);
        this.destroyBookcase = this.getConfigBoolean("destroy-when-used-up", false);
        this.strUsage = this.getConfigString("str-usage", "Usage: /cast spellbook <spell> [uses]");
        this.strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
        this.strLearned = this.getConfigString("str-learned", "You have learned the %s spell!");
        this.strNoTarget = this.getConfigString("str-no-target", "You must target a bookcase to create a spellbook.");
        this.strCantTeach = this.getConfigString("str-cant-teach", "You can't create a spellbook with that spell.");
        this.strCantLearn = this.getConfigString("str-cant-learn", "You cannot learn the spell in this spellbook.");
        this.strLearnError = this.getConfigString("str-learn-error", "");
        this.strCantDestroy = this.getConfigString("str-cant-destroy", "You cannot destroy a bookcase with a spellbook.");
        this.strHasSpellbook = this.getConfigString("str-has-spellbook", "That bookcase already has a spellbook.");
        this.strAlreadyKnown = this.getConfigString("str-already-known", "You already know the %s spell.");
        this.loadSpellbooks();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length < 1 || args2.length > 2 || args2.length == 2 && !RegexUtil.matches(PATTERN_CAST_ARG_USAGE, args2[1])) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            if (player.isOp() && args2[0].equalsIgnoreCase("reload")) {
                this.bookLocations = new ArrayList();
                this.bookSpells = new ArrayList();
                this.bookUses = new ArrayList();
                this.loadSpellbooks();
                player.sendMessage("Spellbook file reloaded.");
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            Spell spell = MagicSpells.getSpellByInGameName(args2[0]);
            if (spellbook == null || spell == null || !spellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (MagicSpells.getSpellbook(player).canTeach(spell)) {
                this.sendMessage(this.strCantTeach, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Block target = this.getTargetedBlock((LivingEntity)player, 10.0f);
            if (target == null || !this.spellbookBlock.equals((Object)target.getType())) {
                this.sendMessage(this.strNoTarget, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.bookLocations.contains(new MagicLocation(target.getLocation()))) {
                this.sendMessage(this.strHasSpellbook, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.bookLocations.add(new MagicLocation(target.getLocation()));
            this.bookSpells.add(spell.getInternalName());
            if (args2.length == 1) {
                this.bookUses.add(this.defaultUses);
            } else {
                this.bookUses.add(Integer.parseInt(args2[1]));
            }
            this.saveSpellbooks();
            this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%s", spell.getName());
            this.playSpellEffects((Entity)player, target.getLocation());
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (sender.isOp() && args2 != null && args2.length > 0 && args2[0].equalsIgnoreCase("reload")) {
            this.bookLocations = new ArrayList();
            this.bookSpells = new ArrayList();
            this.bookUses = new ArrayList();
            this.loadSpellbooks();
            sender.sendMessage("Spellbook file reloaded.");
            return true;
        }
        return false;
    }

    private void removeSpellbook(int index) {
        this.bookLocations.remove(index);
        this.bookSpells.remove(index);
        this.bookUses.remove(index);
        this.saveSpellbooks();
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (this.spellbookBlock == null) {
            return;
        }
        if (!event.hasBlock() || !this.spellbookBlock.equals((Object)event.getClickedBlock().getType()) || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getHand().equals((Object)EquipmentSlot.OFF_HAND)) {
            return;
        }
        MagicLocation loc = new MagicLocation(event.getClickedBlock().getLocation());
        if (!this.bookLocations.contains(loc)) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        int i = this.bookLocations.indexOf(loc);
        Spellbook spellbook = MagicSpells.getSpellbook(player);
        Spell spell = MagicSpells.getSpellByInternalName(this.bookSpells.get(i));
        if (spellbook == null || spell == null) {
            this.sendMessage(this.strLearnError, (LivingEntity)player, MagicSpells.NULL_ARGS);
            return;
        }
        if (!spellbook.canLearn(spell)) {
            this.sendMessage(this.strCantLearn, (LivingEntity)player, MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        if (spellbook.hasSpell(spell)) {
            this.sendMessage(this.strAlreadyKnown, (LivingEntity)player, MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        SpellLearnEvent learnEvent = new SpellLearnEvent(spell, player, SpellLearnEvent.LearnSource.SPELLBOOK, event.getClickedBlock());
        EventUtil.call(learnEvent);
        if (learnEvent.isCancelled()) {
            this.sendMessage(this.strCantLearn, (LivingEntity)player, MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        spellbook.addSpell(spell);
        spellbook.save();
        this.sendMessage(this.strLearned, (LivingEntity)player, MagicSpells.NULL_ARGS, "%s", spell.getName());
        this.playSpellEffects(EffectPosition.DELAYED, (Entity)player);
        int uses = this.bookUses.get(i);
        if (uses <= 0) {
            return;
        }
        if (--uses == 0) {
            if (this.destroyBookcase) {
                this.bookLocations.get(i).getLocation().getBlock().setType(Material.AIR);
            }
            this.removeSpellbook(i);
        } else {
            this.bookUses.set(i, uses);
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (this.spellbookBlock == null || !this.spellbookBlock.equals((Object)event.getBlock().getType())) {
            return;
        }
        MagicLocation loc = new MagicLocation(event.getBlock().getLocation());
        if (!this.bookLocations.contains(loc)) {
            return;
        }
        Player pl = event.getPlayer();
        if (pl.isOp() || Perm.ADVANCEDSPELLBOOK.has((Permissible)pl)) {
            int i = this.bookLocations.indexOf(loc);
            this.removeSpellbook(i);
            return;
        }
        event.setCancelled(true);
        this.sendMessage(this.strCantDestroy, (LivingEntity)pl, MagicSpells.NULL_ARGS);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        if (sender instanceof Player && !partial.contains(" ")) {
            return this.tabCompleteSpellName(sender, partial);
        }
        return null;
    }

    private void loadSpellbooks() {
        try {
            Scanner scanner = new Scanner(new File(MagicSpells.plugin.getDataFolder(), "books.txt"));
            while (scanner.hasNext()) {
                String line = scanner.nextLine();
                if (line.isEmpty()) continue;
                try {
                    String[] data = line.split(":");
                    MagicLocation loc = new MagicLocation(data[0], Integer.parseInt(data[1]), Integer.parseInt(data[2]), Integer.parseInt(data[3]));
                    int uses = Integer.parseInt(data[5]);
                    this.bookLocations.add(loc);
                    this.bookSpells.add(data[4]);
                    this.bookUses.add(uses);
                }
                catch (Exception e) {
                    MagicSpells.plugin.getServer().getLogger().severe("MagicSpells: Failed to load spellbook: " + line);
                }
            }
        }
        catch (FileNotFoundException fileNotFoundException) {
            // empty catch block
        }
    }

    private void saveSpellbooks() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(new File(MagicSpells.plugin.getDataFolder(), "books.txt"), false));
            for (int i = 0; i < this.bookLocations.size(); ++i) {
                MagicLocation loc = this.bookLocations.get(i);
                writer.write(loc.getWorld() + ':' + (int)loc.getX() + ':' + (int)loc.getY() + ':' + (int)loc.getZ() + ':');
                writer.write(this.bookSpells.get(i) + ':' + this.bookUses.get(i));
                writer.newLine();
            }
            writer.close();
        }
        catch (Exception e) {
            MagicSpells.plugin.getServer().getLogger().severe("MagicSpells: Error saving spellbooks");
        }
    }
}

