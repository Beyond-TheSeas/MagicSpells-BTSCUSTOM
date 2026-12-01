/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerItemHeldEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.permissions.Permissible
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.ItemUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.Plugin;
import party.folf.magicspells1_12.FDamageable;

public class ScrollSpell
extends CommandSpell {
    private static final Pattern CAST_ARGUMENT_USE_COUNT_PATTERN = Pattern.compile("^-?[0-9]+$");
    private static final Pattern SCROLL_DATA_USES_PATTERN = Pattern.compile("^[0-9]+$");
    private final List<String> predefinedScrolls = this.getConfigStringList("predefined-scrolls", null);
    private Map<Integer, Spell> predefinedScrollSpells;
    private Map<Integer, Integer> predefinedScrollUses;
    private final Material itemType = Util.getMaterial(this.getConfigString("item-id", "paper"));
    private final String strUsage = this.getConfigString("str-usage", "You must hold a single blank paper \nand type /cast scroll <spell> <uses>.");
    private final String strOnUse = this.getConfigString("str-on-use", "Spell Scroll: %s used. %u uses remaining.");
    private final String strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
    private final String strUseFail = this.getConfigString("str-use-fail", "Unable to use this scroll right now.");
    private final String strCantTeach = this.getConfigString("str-cant-teach", "You cannot create a scroll with that spell.");
    private final String strScrollName = this.getConfigString("str-scroll-name", "Magic Scroll: %s");
    private final String strScrollSubtext = this.getConfigString("str-scroll-subtext", "Uses remaining: %u");
    private final String strConsoleUsage = this.getConfigString("str-console-usage", "Invalid arguments defined!\nValid arguments: <playerName> <spell> <scrollUses>");
    private final int maxUses = this.getConfigInt("max-uses", 10);
    private final int defaultUses = this.getConfigInt("default-uses", 5);
    private final boolean castForFree = this.getConfigBoolean("cast-for-free", true);
    private final boolean leftClickCast = this.getConfigBoolean("left-click-cast", false);
    private final boolean rightClickCast = this.getConfigBoolean("right-click-cast", true);
    private final boolean ignoreCastPerm = this.getConfigBoolean("ignore-cast-perm", false);
    private final boolean requireTeachPerm = this.getConfigBoolean("require-teach-perm", true);
    private final boolean textContainsUses;
    private final boolean bypassNormalChecks = this.getConfigBoolean("bypass-normal-checks", false);
    private final boolean removeScrollWhenDepleted = this.getConfigBoolean("remove-scroll-when-depleted", true);
    private final boolean requireScrollCastPermOnUse = this.getConfigBoolean("require-scroll-cast-perm-on-use", true);
    private final boolean chargeReagentsForSpellPerCharge = this.getConfigBoolean("charge-reagents-for-spell-per-charge", false);

    public ScrollSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.textContainsUses = this.strScrollName.contains("%u") || this.strScrollSubtext.contains("%u");
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.predefinedScrolls == null || this.predefinedScrolls.isEmpty()) {
            return;
        }
        this.predefinedScrollSpells = new HashMap<Integer, Spell>();
        this.predefinedScrollUses = new HashMap<Integer, Integer>();
        for (String s : this.predefinedScrolls) {
            String[] data = s.split(" ");
            try {
                int id = Integer.parseInt(data[0]);
                Spell spell = MagicSpells.getSpellByInternalName(data[1]);
                int uses = this.defaultUses;
                if (data.length > 2) {
                    uses = Integer.parseInt(data[2]);
                }
                if (id > 0 && spell != null) {
                    this.predefinedScrollSpells.put(id, spell);
                    this.predefinedScrollUses.put(id, uses);
                    continue;
                }
                MagicSpells.error("ScrollSpell '" + this.internalName + "' has invalid predefined scroll: " + s);
            }
            catch (Exception e) {
                MagicSpells.error("ScrollSpell '" + this.internalName + "' has invalid predefined scroll: " + s);
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            ItemStack inHand = player.getEquipment().getItemInMainHand();
            if (inHand.getAmount() != 1 || this.itemType != inHand.getType()) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellByInGameName(args2[0]);
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            if (spell == null || spellbook == null || !spellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.requireTeachPerm && spellbook.canTeach(spell)) {
                this.sendMessage(this.strCantTeach, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            int uses = this.defaultUses;
            if (args2.length > 1 && RegexUtil.matches(CAST_ARGUMENT_USE_COUNT_PATTERN, args2[1])) {
                uses = Integer.parseInt(args2[1]);
            }
            if (uses > this.maxUses || this.maxUses > 0 && uses <= 0) {
                uses = this.maxUses;
            }
            if (this.chargeReagentsForSpellPerCharge && uses > 0) {
                SpellReagents reagents = spell.getReagents().multiply(uses);
                if (!this.hasReagents((LivingEntity)player, reagents)) {
                    this.sendMessage(this.strMissingReagents, (LivingEntity)player, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                this.removeReagents((LivingEntity)player, reagents);
            }
            inHand = this.createScroll(spell, uses, inHand);
            player.getEquipment().setItemInMainHand(inHand);
            this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%s", spell.getName());
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (args2 == null || args2.length < 1) {
            sender.sendMessage(this.strConsoleUsage);
            return false;
        }
        List players = MagicSpells.plugin.getServer().matchPlayer(args2[0]);
        if (players.size() < 1) {
            sender.sendMessage("Invalid player defined!");
            return false;
        }
        Spell spell = MagicSpells.getSpellByInGameName(args2[1]);
        if (spell == null) {
            sender.sendMessage(this.strNoSpell);
            return false;
        }
        int uses = this.defaultUses;
        if (args2.length > 2 && RegexUtil.matches(CAST_ARGUMENT_USE_COUNT_PATTERN, args2[2])) {
            uses = Integer.parseInt(args2[2]);
        }
        if (uses > this.maxUses || this.maxUses > 0 && uses <= 0) {
            uses = this.maxUses;
        }
        int slot = -1;
        for (int i = 0; i <= 35; ++i) {
            if (((Player)players.get(0)).getInventory().getItem(i) != null) continue;
            slot = i;
            break;
        }
        if (slot != -1) {
            ((Player)players.get(0)).getInventory().setItem(slot, this.createScroll(spell, uses, new ItemStack(this.itemType, 1)));
        }
        return true;
    }

    public ItemStack createScroll(Spell spell, int uses, ItemStack item) {
        if (item == null) {
            item = new ItemStack(this.itemType);
        }
        if (FDamageable.isDamageable(item)) {
            FDamageable.of(item).setDamage(0);
        }
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(Util.colorize(this.strScrollName.replace("%s", spell.getName()).replace("%u", uses >= 0 ? uses + "" : "many")));
        if (this.strScrollSubtext != null && !this.strScrollSubtext.isEmpty()) {
            ArrayList<String> lore = new ArrayList<String>();
            lore.add(Util.colorize(this.strScrollSubtext.replace("%s", spell.getName()).replace("%u", uses >= 0 ? uses + "" : "many")));
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        Util.setLoreData(item, this.internalName + ':' + spell.getInternalName() + (uses > 0 ? "," + uses : ""));
        item = ItemUtil.addFakeEnchantment(item);
        return item;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        String[] args2 = Util.splitParams(partial);
        if (args2.length == 1) {
            return this.tabCompleteSpellName(sender, args2[0]);
        }
        return null;
    }

    private String getSpellDataFromScroll(ItemStack item) {
        String loreData = Util.getLoreData(item);
        if (loreData != null && loreData.startsWith(this.internalName + ':')) {
            return loreData.replace(this.internalName + ':', "");
        }
        return null;
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Spell.PostCastAction action;
        Spell.SpellCastState state;
        String scrollDataString;
        Spell spell;
        if (!this.actionAllowedForCast(event.getAction())) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack inHand = player.getEquipment().getItemInMainHand();
        if (this.itemType != inHand.getType() || inHand.getAmount() > 1) {
            return;
        }
        if (ItemUtil.getDurability(inHand) > 0 && this.predefinedScrollSpells != null && (spell = this.predefinedScrollSpells.get(ItemUtil.getDurability(inHand))) != null) {
            int uses = this.predefinedScrollUses.get(ItemUtil.getDurability(inHand));
            inHand = this.createScroll(spell, uses, inHand);
            player.getEquipment().setItemInMainHand(inHand);
        }
        if ((scrollDataString = this.getSpellDataFromScroll(inHand)) == null || scrollDataString.isEmpty()) {
            return;
        }
        String[] scrollData = scrollDataString.split(",");
        Spell spell2 = MagicSpells.getSpellByInternalName(scrollData[0]);
        if (spell2 == null) {
            return;
        }
        int uses = 0;
        if (scrollData.length > 1 && RegexUtil.matches(SCROLL_DATA_USES_PATTERN, scrollData[1])) {
            uses = Integer.parseInt(scrollData[1]);
        }
        if (this.requireScrollCastPermOnUse && !MagicSpells.getSpellbook(player).canCast(this)) {
            this.sendMessage(this.strUseFail, (LivingEntity)player, MagicSpells.NULL_ARGS);
            return;
        }
        if (this.ignoreCastPerm && !Perm.CAST.has((Permissible)player, spell2)) {
            player.addAttachment((Plugin)MagicSpells.plugin, Perm.CAST.getNode(spell2), true, 1);
        }
        if (this.castForFree && !Perm.NOREAGENTS.has((Permissible)player)) {
            player.addAttachment((Plugin)MagicSpells.plugin, Perm.NOREAGENTS.getNode(), true, 1);
        }
        if (this.bypassNormalChecks) {
            state = Spell.SpellCastState.NORMAL;
            action = spell2.castSpell((LivingEntity)player, Spell.SpellCastState.NORMAL, 1.0f, null);
        } else {
            Spell.SpellCastResult result = spell2.cast((LivingEntity)player);
            state = result.state;
            action = result.action;
        }
        if (state != Spell.SpellCastState.NORMAL || action == Spell.PostCastAction.ALREADY_HANDLED) {
            return;
        }
        if (uses > 0) {
            if (--uses > 0) {
                inHand = this.createScroll(spell2, uses, inHand);
                if (this.textContainsUses) {
                    player.getEquipment().setItemInMainHand(inHand);
                }
            } else if (this.removeScrollWhenDepleted) {
                player.getEquipment().setItemInMainHand(null);
                event.setCancelled(true);
            } else {
                player.getEquipment().setItemInMainHand(new ItemStack(this.itemType));
            }
        }
        this.sendMessage(this.strOnUse, (LivingEntity)player, MagicSpells.NULL_ARGS, "%s", spell2.getName(), "%u", uses >= 0 ? uses + "" : "many");
    }

    @EventHandler
    public void onItemSwitch(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack inHand = player.getInventory().getItem(event.getNewSlot());
        if (inHand == null || inHand.getType() != this.itemType) {
            return;
        }
        if (this.isDurable(inHand) && this.predefinedScrollSpells != null) {
            Spell spell = this.predefinedScrollSpells.get(ItemUtil.getDurability(inHand));
            if (spell == null) {
                return;
            }
            int uses = this.predefinedScrollUses.get(ItemUtil.getDurability(inHand));
            inHand = this.createScroll(spell, uses, inHand);
            player.getInventory().setItem(event.getNewSlot(), inHand);
        }
    }

    private boolean isDurable(ItemStack item) {
        if (!FDamageable.isDamageable(item)) {
            return false;
        }
        return FDamageable.of(item).getDamage() > 0;
    }

    private boolean actionAllowedForCast(Action action) {
        switch (action) {
            case RIGHT_CLICK_AIR: 
            case RIGHT_CLICK_BLOCK: {
                return this.rightClickCast;
            }
            case LEFT_CLICK_AIR: 
            case LEFT_CLICK_BLOCK: {
                return this.leftClickCast;
            }
        }
        return false;
    }
}

