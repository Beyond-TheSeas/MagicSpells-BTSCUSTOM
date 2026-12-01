/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.variables.Variable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MenuSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private final Map<UUID, Float> castPower = new HashMap<UUID, Float>();
    private final Map<UUID, Location> castLocTarget = new HashMap<UUID, Location>();
    private final Map<UUID, LivingEntity> castEntityTarget = new HashMap<UUID, LivingEntity>();
    private final Map<String, MenuOption> options = new LinkedHashMap<String, MenuOption>();
    private int size;
    private final String title;
    private final int delay;
    private final ItemStack filler;
    private final boolean stayOpenNonOption;
    private final boolean bypassNormalCast;
    private final boolean requireEntityTarget;
    private final boolean requireLocationTarget;
    private final boolean targetOpensMenuInstead;

    public MenuSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.title = this.getConfigString("title", "Window Title " + spellName);
        this.delay = this.getConfigInt("delay", 0);
        this.filler = this.createItem("filler");
        this.stayOpenNonOption = this.getConfigBoolean("stay-open-non-option", false);
        this.bypassNormalCast = this.getConfigBoolean("bypass-normal-cast", true);
        this.requireEntityTarget = this.getConfigBoolean("require-entity-target", false);
        this.requireLocationTarget = this.getConfigBoolean("require-location-target", false);
        this.targetOpensMenuInstead = this.getConfigBoolean("target-opens-menu-instead", false);
        Set<String> optionKeys = this.getConfigKeys();
        if (optionKeys == null) {
            MagicSpells.error("MenuSpell '" + spellName + "' has no menu options!");
            return;
        }
        int maxSlot = this.getConfigInt("min-rows", 1) * 9 - 1;
        for (String optionName : optionKeys) {
            String path = "options." + optionName + ".";
            List<Integer> slots = this.getConfigIntList(path + "slots", new ArrayList<Integer>());
            if (slots.isEmpty()) {
                slots.add(this.getConfigInt(path + "slot", -1));
            }
            ArrayList<Integer> validSlots = new ArrayList<Integer>();
            for (int slot : slots) {
                if (slot < 0 || slot > 53) {
                    MagicSpells.error("MenuSpell '" + this.internalName + "' a slot defined which is out of bounds for '" + optionName + "': " + slot);
                    continue;
                }
                validSlots.add(slot);
                if (slot <= maxSlot) continue;
                maxSlot = slot;
            }
            if (validSlots.isEmpty()) {
                MagicSpells.error("MenuSpell '" + this.internalName + "' has no slots defined for: " + optionName);
                continue;
            }
            ItemStack item = this.createItem(path + "item");
            List<String> itemList = this.getConfigStringList(path + "items", null);
            ArrayList<ItemStack> items = new ArrayList<ItemStack>();
            if (item == null) {
                if (itemList == null) {
                    MagicSpells.error("MenuSpell '" + this.internalName + "' has no items defined for: " + optionName);
                    continue;
                }
                for (String itemName : itemList) {
                    MagicItem magicItem = MagicItems.getMagicItemFromString(itemName);
                    if (magicItem == null) {
                        MagicSpells.error("MenuSpell '" + this.internalName + "' has an invalid item listed in '" + optionName + "': " + itemName);
                        continue;
                    }
                    ItemStack itemStack = magicItem.getItemStack();
                    if (itemStack == null) {
                        MagicSpells.error("MenuSpell '" + this.internalName + "' has an invalid item listed in '" + optionName + "': " + itemName);
                        continue;
                    }
                    items.add(itemStack);
                }
                if (items.isEmpty()) {
                    MagicSpells.error("MenuSpell '" + this.internalName + "' has no items defined for: " + optionName);
                    continue;
                }
            }
            MenuOption option = new MenuOption();
            option.menuOptionName = optionName;
            option.slots = validSlots;
            option.item = item;
            option.items = items;
            option.quantity = this.getConfigString(path + "quantity", "");
            option.spellName = this.getConfigString(path + "spell", "");
            option.spellRightName = this.getConfigString(path + "spell-right", "");
            option.spellMiddleName = this.getConfigString(path + "spell-middle", "");
            option.spellSneakRightName = this.getConfigString(path + "spell-sneak-left", "");
            option.spellSneakLeftName = this.getConfigString(path + "spell-sneak-right", "");
            option.power = this.getConfigFloat(path + "power", 1.0f);
            option.modifierList = this.getConfigStringList(path + "modifiers", null);
            option.stayOpen = this.getConfigBoolean(path + "stay-open", false);
            this.options.put(optionName, option);
        }
        this.size = (int)Math.ceil((double)(maxSlot + 1) / 9.0) * 9;
        if (this.options.isEmpty()) {
            MagicSpells.error("MenuSpell '" + spellName + "' has no menu options!");
        }
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        for (MenuOption option : this.options.values()) {
            if (option.modifierList == null) continue;
            option.menuOptionModifiers = new ModifierSet(option.modifierList);
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        for (MenuOption option : this.options.values()) {
            option.spell = this.initSubspell(option.spellName, "MenuSpell '" + this.internalName + "' has an invalid 'spell' defined for: " + option.menuOptionName);
            option.spellRight = this.initSubspell(option.spellRightName, "MenuSpell '" + this.internalName + "' has an invalid 'spell' defined for: " + option.menuOptionName);
            option.spellMiddle = this.initSubspell(option.spellMiddleName, "MenuSpell '" + this.internalName + "' has an invalid 'spell' defined for: " + option.menuOptionName);
            option.spellSneakLeft = this.initSubspell(option.spellSneakLeftName, "MenuSpell '" + this.internalName + "' has an invalid 'spell' defined for: " + option.menuOptionName);
            option.spellSneakRight = this.initSubspell(option.spellSneakRightName, "MenuSpell '" + this.internalName + "' has an invalid 'spell' defined for: " + option.menuOptionName);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            LivingEntity entityTarget = null;
            Location locTarget = null;
            Player opener = player;
            if (this.requireEntityTarget) {
                TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity((LivingEntity)player, power);
                if (targetInfo != null) {
                    entityTarget = targetInfo.getTarget();
                }
                if (entityTarget == null) {
                    return this.noTarget((LivingEntity)player);
                }
                if (this.targetOpensMenuInstead) {
                    if (!(entityTarget instanceof Player)) {
                        return this.noTarget((LivingEntity)player);
                    }
                    opener = (Player)entityTarget;
                    entityTarget = null;
                }
            } else if (this.requireLocationTarget) {
                Block block = this.getTargetedBlock((LivingEntity)player, power);
                if (block == null || BlockUtils.isAir(block.getType())) {
                    return this.noTarget((LivingEntity)player);
                }
                locTarget = block.getLocation();
            }
            this.open(player, opener, entityTarget, locTarget, power, args2);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (this.requireEntityTarget && !this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        if (!(caster instanceof Player)) {
            return false;
        }
        Player opener = (Player)caster;
        if (this.targetOpensMenuInstead) {
            if (!(target instanceof Player)) {
                return false;
            }
            opener = (Player)target;
            target = null;
        }
        this.open((Player)caster, opener, target, null, power, MagicSpells.NULL_ARGS);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.targetOpensMenuInstead) {
            return false;
        }
        if (this.requireEntityTarget && !this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        if (!(target instanceof Player)) {
            return false;
        }
        this.open(null, (Player)target, null, null, power, MagicSpells.NULL_ARGS);
        return true;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        this.open((Player)caster, (Player)caster, null, target, power, MagicSpells.NULL_ARGS);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        String[] spellArgs;
        if (args2.length < 1) {
            return false;
        }
        Player player = PlayerNameUtils.getPlayer(args2[0]);
        String[] stringArray = spellArgs = args2.length > 1 ? Arrays.copyOfRange(args2, 1, args2.length) : null;
        if (player != null) {
            this.open(null, player, null, null, 1.0f, spellArgs);
            return true;
        }
        return false;
    }

    private ItemStack createItem(String path) {
        ItemStack item = null;
        if (this.isConfigSection(path)) {
            MagicItem magicItem = MagicItems.getMagicItemFromSection(this.getConfigSection(path));
            if (magicItem != null) {
                item = magicItem.getItemStack();
            }
        } else {
            MagicItem magicItem = MagicItems.getMagicItemFromString(this.getConfigString(path, ""));
            if (magicItem != null) {
                item = magicItem.getItemStack();
            }
        }
        return item;
    }

    private void open(Player caster, Player opener, LivingEntity entityTarget, Location locTarget, float power, String[] args2) {
        if (this.delay < 0) {
            this.openMenu(caster, opener, entityTarget, locTarget, power, args2);
            return;
        }
        Player p = opener;
        Location l = locTarget;
        LivingEntity e = entityTarget;
        MagicSpells.scheduleDelayedTask(() -> this.openMenu(caster, p, e, l, power, args2), this.delay);
    }

    private void openMenu(Player caster, Player opener, LivingEntity entityTarget, Location locTarget, float power, String[] args2) {
        this.castPower.put(opener.getUniqueId(), Float.valueOf(power));
        if (this.requireEntityTarget && entityTarget != null) {
            this.castEntityTarget.put(opener.getUniqueId(), entityTarget);
        }
        if (this.requireLocationTarget && locTarget != null) {
            this.castLocTarget.put(opener.getUniqueId(), locTarget);
        }
        Inventory inv = Bukkit.createInventory((InventoryHolder)opener, (int)this.size, (String)this.internalName);
        this.applyOptionsToInventory(opener, inv, args2);
        opener.openInventory(inv);
        Util.setInventoryTitle(opener, this.title, this.size);
        if (entityTarget != null && caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)entityTarget);
            return;
        }
        this.playSpellEffects(EffectPosition.SPECIAL, (Entity)opener);
        if (caster != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }
        if (locTarget != null) {
            this.playSpellEffects(EffectPosition.TARGET, locTarget);
        }
    }

    private void applyOptionsToInventory(Player opener, Inventory inv, String[] args2) {
        for (MenuOption option : this.options.values()) {
            if (option.menuOptionModifiers != null) {
                MagicSpellsGenericPlayerEvent event = new MagicSpellsGenericPlayerEvent(opener);
                option.menuOptionModifiers.apply(event);
                if (event.isCancelled()) continue;
            }
            ItemStack item = (option.item != null ? option.item : (ItemStack)option.items.get(Util.getRandomInt(option.items.size()))).clone();
            item = MagicSpells.getVolatileCodeHandler().setNBTString(item, "menuOption", option.menuOptionName);
            item = this.translateItem(opener, args2, item);
            Variable variable = MagicSpells.getVariableManager().getVariable(option.quantity);
            int quantity = 1;
            if (variable != null) {
                quantity = (int)Math.round(variable.getValue(opener));
            } else {
                try {
                    quantity = Integer.parseInt(option.quantity);
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
            }
            item.setAmount(quantity);
            Iterator iterator2 = option.slots.iterator();
            while (iterator2.hasNext()) {
                int slot = (Integer)iterator2.next();
                if (inv.getItem(slot) != null) continue;
                inv.setItem(slot, item);
            }
        }
        if (this.filler == null) {
            return;
        }
        ItemStack item = this.translateItem(opener, args2, this.filler);
        for (int i = 0; i < inv.getSize(); ++i) {
            if (inv.getItem(i) != null) continue;
            inv.setItem(i, item);
        }
    }

    private ItemStack translateItem(Player opener, String[] args2, ItemStack item) {
        ItemStack newItem = item.clone();
        ItemMeta meta = newItem.getItemMeta();
        if (meta == null) {
            return newItem;
        }
        meta.setDisplayName(Util.colorize(MagicSpells.doArgumentAndVariableSubstitution(meta.getDisplayName(), opener, args2)));
        List lore = meta.getLore();
        if (lore != null) {
            for (int i = 0; i < lore.size(); ++i) {
                lore.set(i, Util.colorize(MagicSpells.doArgumentAndVariableSubstitution((String)lore.get(i), opener, args2)));
            }
            meta.setLore(lore);
        }
        newItem.setItemMeta(meta);
        return newItem;
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent event) {
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals(this.internalName)) {
            return;
        }
        event.setCancelled(true);
        String closeState = this.castSpells(player, event.getCurrentItem(), event.getClick());
        UUID id = player.getUniqueId();
        this.castPower.remove(id);
        this.castLocTarget.remove(id);
        this.castEntityTarget.remove(id);
        if (closeState.equals("ignore")) {
            return;
        }
        if (closeState.equals("close")) {
            MagicSpells.scheduleDelayedTask(() -> ((Player)player).closeInventory(), 0);
            return;
        }
        Inventory newInv = Bukkit.createInventory((InventoryHolder)player, (int)event.getView().getTopInventory().getSize(), (String)this.internalName);
        this.applyOptionsToInventory(player, newInv, MagicSpells.NULL_ARGS);
        player.openInventory(newInv);
        Util.setInventoryTitle(player, this.title, this.size);
    }

    private String castSpells(Player player, ItemStack item, ClickType click) {
        if (item == null) {
            return this.stayOpenNonOption ? "ignore" : "close";
        }
        String key = MagicSpells.getVolatileCodeHandler().getNBTString(item, "menuOption");
        if (key == null || key.isEmpty() || !this.options.containsKey(key)) {
            return this.stayOpenNonOption ? "ignore" : "close";
        }
        MenuOption option = this.options.get(key);
        switch (click) {
            case LEFT: {
                return this.processClickSpell(player, option.spell, option);
            }
            case RIGHT: {
                return this.processClickSpell(player, option.spellRight, option);
            }
            case MIDDLE: {
                return this.processClickSpell(player, option.spellMiddle, option);
            }
            case SHIFT_LEFT: {
                return this.processClickSpell(player, option.spellSneakLeft, option);
            }
            case SHIFT_RIGHT: {
                return this.processClickSpell(player, option.spellSneakRight, option);
            }
        }
        return option.stayOpen ? "ignore" : "close";
    }

    private String processClickSpell(Player player, Subspell spell, MenuOption option) {
        if (spell == null) {
            return option.stayOpen ? "ignore" : "close";
        }
        UUID id = player.getUniqueId();
        float power = option.power;
        if (this.castPower.containsKey(id)) {
            power *= this.castPower.get(id).floatValue();
        }
        if (spell.isTargetedEntitySpell() && this.castEntityTarget.containsKey(id)) {
            spell.castAtEntity((LivingEntity)player, this.castEntityTarget.get(id), power);
        } else if (spell.isTargetedLocationSpell() && this.castLocTarget.containsKey(id)) {
            spell.castAtLocation((LivingEntity)player, this.castLocTarget.get(id), power);
        } else if (this.bypassNormalCast) {
            spell.cast((LivingEntity)player, power);
        } else {
            spell.getSpell().cast((LivingEntity)player, power, MagicSpells.NULL_ARGS);
        }
        return option.stayOpen ? "reopen" : "close";
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        this.castPower.remove(id);
        this.castLocTarget.remove(id);
        this.castEntityTarget.remove(id);
    }

    private static class MenuOption {
        private String menuOptionName;
        private List<Integer> slots;
        private ItemStack item;
        private List<ItemStack> items;
        private String quantity;
        private String spellName;
        private String spellRightName;
        private String spellMiddleName;
        private String spellSneakLeftName;
        private String spellSneakRightName;
        private Subspell spell;
        private Subspell spellRight;
        private Subspell spellMiddle;
        private Subspell spellSneakLeft;
        private Subspell spellSneakRight;
        private float power;
        private List<String> modifierList;
        private ModifierSet menuOptionModifiers;
        private boolean stayOpen;

        private MenuOption() {
        }
    }
}

