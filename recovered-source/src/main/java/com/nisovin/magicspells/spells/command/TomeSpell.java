/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BookMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class TomeSpell
extends CommandSpell {
    private static final Pattern INT_PATTERN = Pattern.compile("^[0-9]+$");
    private final boolean consumeBook = this.getConfigBoolean("consume-book", false);
    private final boolean allowOverwrite = this.getConfigBoolean("allow-overwrite", false);
    private final boolean requireTeachPerm = this.getConfigBoolean("require-teach-perm", true);
    private final boolean cancelReadOnLearn = this.getConfigBoolean("cancel-read-on-learn", true);
    private final int maxUses = this.getConfigInt("max-uses", 5);
    private final int defaultUses = this.getConfigInt("default-uses", -1);
    private final String strUsage = this.getConfigString("str-usage", "Usage: While holding a written book, /cast " + this.name + " <spell> [uses]");
    private final String strNoBook = this.getConfigString("str-no-book", "You must be holding a written book.");
    private final String strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell with that name.");
    private final String strLearned = this.getConfigString("str-learned", "You have learned the %s spell.");
    private final String strCantLearn = this.getConfigString("str-cant-learn", "You cannot learn the spell in this tome.");
    private final String strCantTeach = this.getConfigString("str-cant-teach", "You cannot create a tome with that spell.");
    private final String strAlreadyKnown = this.getConfigString("str-already-known", "You already know the %s spell.");
    private final String strAlreadyHasSpell = this.getConfigString("str-already-has-spell", "That book already contains a spell.");

    public TomeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            Spell spell = MagicSpells.getSpellByInGameName(args2[0]);
            if (spell == null || spellbook == null || !spellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.requireTeachPerm && MagicSpells.getSpellbook(player).canTeach(spell)) {
                this.sendMessage(this.strCantTeach, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            ItemStack item = player.getEquipment().getItemInMainHand();
            if (item.getType() != Material.WRITTEN_BOOK) {
                this.sendMessage(this.strNoBook, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!this.allowOverwrite && this.getSpellDataFromTome(item) != null) {
                this.sendMessage(this.strAlreadyHasSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            int uses = this.defaultUses;
            if (args2.length > 1 && RegexUtil.matches(INT_PATTERN, args2[1])) {
                uses = Integer.parseInt(args2[1]);
            }
            item = this.createTome(spell, uses, item);
            player.getEquipment().setItemInMainHand(item);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }

    private String getSpellDataFromTome(ItemStack item) {
        String loreData = Util.getLoreData(item);
        if (loreData != null && loreData.startsWith(this.internalName + ':')) {
            return loreData.replace(this.internalName + ':', "");
        }
        return null;
    }

    public ItemStack createTome(Spell spell, int uses, ItemStack item) {
        if (this.maxUses > 0 && uses > this.maxUses) {
            uses = this.maxUses;
        } else if (uses < 0) {
            uses = this.defaultUses;
        }
        if (item == null) {
            item = new ItemStack(Material.WRITTEN_BOOK, 1);
            BookMeta bookMeta = (BookMeta)item.getItemMeta();
            bookMeta.setTitle(this.getName() + ": " + spell.getName());
            item.setItemMeta((ItemMeta)bookMeta);
        }
        Util.setLoreData(item, this.internalName + ':' + spell.getInternalName() + (uses > 0 ? "," + uses : ""));
        return item;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!event.hasItem()) {
            return;
        }
        ItemStack item = event.getItem();
        if (item.getType() != Material.WRITTEN_BOOK) {
            return;
        }
        String spellData = this.getSpellDataFromTome(item);
        if (spellData == null || spellData.isEmpty()) {
            return;
        }
        String[] data = spellData.split(",");
        Spell spell = MagicSpells.getSpellByInternalName(data[0]);
        int uses = -1;
        if (data.length > 1) {
            uses = Integer.parseInt(data[1]);
        }
        Spellbook spellbook = MagicSpells.getSpellbook(event.getPlayer());
        if (spell == null) {
            return;
        }
        if (spellbook == null) {
            return;
        }
        if (spellbook.hasSpell(spell)) {
            this.sendMessage(this.strAlreadyKnown, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        if (!spellbook.canLearn(spell)) {
            this.sendMessage(this.strCantLearn, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        SpellLearnEvent learnEvent = new SpellLearnEvent(spell, event.getPlayer(), SpellLearnEvent.LearnSource.TOME, event.getPlayer().getEquipment().getItemInMainHand());
        EventUtil.call(learnEvent);
        if (learnEvent.isCancelled()) {
            this.sendMessage(this.strCantLearn, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS, "%s", spell.getName());
            return;
        }
        spellbook.addSpell(spell);
        spellbook.save();
        this.sendMessage(this.strLearned, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS, "%s", spell.getName());
        if (this.cancelReadOnLearn) {
            event.setCancelled(true);
        }
        if (uses > 0) {
            if (--uses > 0) {
                Util.setLoreData(item, this.internalName + ':' + data[0] + ',' + uses);
            } else {
                Util.removeLoreData(item);
            }
        }
        if (uses <= 0 && this.consumeBook) {
            event.getPlayer().getEquipment().setItemInMainHand(null);
        }
        this.playSpellEffects(EffectPosition.DELAYED, (Entity)event.getPlayer());
    }
}

