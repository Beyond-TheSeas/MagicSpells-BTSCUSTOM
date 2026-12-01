/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.permissions.Permissible
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.Permissible;

public class ImbueSpell
extends CommandSpell {
    private static final Pattern CAST_ARG_USES_PATTERN = Pattern.compile("[0-9]+");
    private final Set<Material> allowedItemTypes = new HashSet<Material>();
    private final List<Material> allowedItemMaterials = new ArrayList<Material>();
    private final int maxUses;
    private final int defaultUses;
    private final String key;
    private final String strUsage;
    private final String strItemName;
    private final String strItemLore;
    private final String strCantImbueItem;
    private final String strCantImbueSpell;
    private final boolean consumeItem;
    private final boolean leftClickCast;
    private final boolean rightClickCast;
    private final boolean allowSpecifyUses;
    private final boolean requireTeachPerm;
    private final boolean nameAndLoreHasUses;
    private final boolean chargeReagentsForSpellPerUse;

    public ImbueSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> allowed = this.getConfigStringList("allowed-items", null);
        if (allowed != null) {
            for (String s : allowed) {
                Material m = Util.getMaterial(s);
                if (m == null) continue;
                this.allowedItemTypes.add(m);
                this.allowedItemMaterials.add(m);
            }
        }
        this.maxUses = this.getConfigInt("max-uses", 10);
        this.defaultUses = this.getConfigInt("default-uses", 5);
        this.key = "Imb" + this.internalName;
        this.strUsage = this.getConfigString("str-usage", "Usage: /cast imbue <spell> [uses]");
        this.strItemName = this.getConfigString("str-item-name", "");
        this.strItemLore = this.getConfigString("str-item-lore", "Imbued: %s");
        this.strCantImbueItem = this.getConfigString("str-cant-imbue-item", "You can't imbue that item.");
        this.strCantImbueSpell = this.getConfigString("str-cant-imbue-spell", "You can't imbue that spell.");
        this.consumeItem = this.getConfigBoolean("consume-item", false);
        this.leftClickCast = this.getConfigBoolean("left-click-cast", true);
        this.rightClickCast = this.getConfigBoolean("right-click-cast", false);
        this.allowSpecifyUses = this.getConfigBoolean("allow-specify-uses", true);
        this.requireTeachPerm = this.getConfigBoolean("require-teach-perm", true);
        this.chargeReagentsForSpellPerUse = this.getConfigBoolean("charge-reagents-for-spell-per-use", true);
        this.nameAndLoreHasUses = this.strItemName.contains("%u") || this.strItemLore.contains("%u");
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
            if (!this.allowedItemTypes.contains(inHand.getType())) {
                this.sendMessage(this.strCantImbueItem, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            boolean allowed = false;
            for (Material m : this.allowedItemMaterials) {
                if (m != inHand.getType()) continue;
                allowed = true;
                break;
            }
            if (!allowed) {
                this.sendMessage(this.strCantImbueItem, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.getImbueData(inHand) != null) {
                this.sendMessage(this.strCantImbueItem, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellByInGameName(args2[0]);
            if (spell == null) {
                this.sendMessage(this.strCantImbueSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!MagicSpells.getSpellbook(player).hasSpell(spell)) {
                this.sendMessage(this.strCantImbueSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.requireTeachPerm && MagicSpells.getSpellbook(player).canTeach(spell)) {
                this.sendMessage(this.strCantImbueSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            int uses = this.defaultUses;
            if (args2.length > 1 && RegexUtil.matches(CAST_ARG_USES_PATTERN, args2[1]) && (this.allowSpecifyUses || Perm.ADVANCED_IMBUE.has((Permissible)player))) {
                uses = Integer.parseInt(args2[1]);
                if (uses > this.maxUses) {
                    uses = this.maxUses;
                } else if (uses <= 0) {
                    uses = 1;
                }
            }
            if (this.chargeReagentsForSpellPerUse && !Perm.NOREAGENTS.has((Permissible)player)) {
                SpellReagents reagents = spell.getReagents().multiply(uses);
                if (!this.hasReagents((LivingEntity)player, reagents)) {
                    this.sendMessage(this.strMissingReagents, (LivingEntity)player, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                this.removeReagents((LivingEntity)player, reagents);
            }
            this.setItemNameAndLore(inHand, spell, uses);
            this.setImbueData(inHand, spell.getInternalName() + ',' + uses);
            player.getEquipment().setItemInMainHand(inHand);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.useItemInHand() == Event.Result.DENY) {
            return;
        }
        if (!event.hasItem()) {
            return;
        }
        Action action = event.getAction();
        if (!this.actionAllowedForCast(action)) {
            return;
        }
        ItemStack item = event.getItem();
        if (!this.allowedItemTypes.contains(item.getType())) {
            return;
        }
        boolean allowed = false;
        for (Material m : this.allowedItemMaterials) {
            if (m != item.getType()) continue;
            allowed = true;
            break;
        }
        if (!allowed) {
            return;
        }
        String imbueData = this.getImbueData(item);
        if (imbueData == null || imbueData.isEmpty()) {
            return;
        }
        String[] data = imbueData.split(",");
        Spell spell = MagicSpells.getSpellByInternalName(data[0]);
        int uses = Integer.parseInt(data[1]);
        if (spell == null || uses <= 0) {
            Util.removeLoreData(item);
            return;
        }
        spell.castSpell((LivingEntity)event.getPlayer(), Spell.SpellCastState.NORMAL, 1.0f, MagicSpells.NULL_ARGS);
        if (--uses <= 0) {
            if (this.consumeItem) {
                event.getPlayer().getEquipment().setItemInMainHand(null);
            } else {
                Util.removeLoreData(item);
                if (this.nameAndLoreHasUses) {
                    this.setItemNameAndLore(item, spell, 0);
                }
            }
        } else {
            if (this.nameAndLoreHasUses) {
                this.setItemNameAndLore(item, spell, uses);
            }
            this.setImbueData(item, spell.getInternalName() + ',' + uses);
        }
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

    private void setItemNameAndLore(ItemStack item, Spell spell, int uses) {
        ItemMeta meta = item.getItemMeta();
        if (!this.strItemName.isEmpty()) {
            meta.setDisplayName(this.strItemName.replace("%s", spell.getName()).replace("%u", uses + ""));
        }
        if (!this.strItemLore.isEmpty()) {
            meta.setLore(Collections.singletonList(this.strItemLore.replace("%s", spell.getName()).replace("%u", uses + "")));
        }
        item.setItemMeta(meta);
    }

    private void setImbueData(ItemStack item, String data) {
        Util.setLoreData(item, this.key + ':' + data);
    }

    private String getImbueData(ItemStack item) {
        String s = Util.getLoreData(item);
        if (s != null && s.startsWith(this.key + ':')) {
            return s.replace(this.key + ':', "");
        }
        return null;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }
}

