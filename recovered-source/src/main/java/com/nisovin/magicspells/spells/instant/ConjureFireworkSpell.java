/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.FireworkEffect
 *  org.bukkit.FireworkEffect$Builder
 *  org.bukkit.FireworkEffect$Type
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.FireworkMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.Util;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class ConjureFireworkSpell
extends InstantSpell
implements TargetedLocationSpell {
    private static final Pattern COLORS_PATTERN = Pattern.compile("^[A-Fa-f0-9]{6}(,[A-Fa-f0-9]{6})*$");
    private final int count = this.getConfigInt("count", 1);
    private final int flight = this.getConfigInt("flight", 2);
    private final int pickupDelay = this.getConfigInt("pickup-delay", 0);
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean addToInventory = this.getConfigBoolean("add-to-inventory", true);
    private final String fireworkName = this.getConfigString("firework-name", "");
    private final ItemStack firework = new ItemStack(Material.FIREWORK, this.count);

    public ConjureFireworkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> fireworkEffects;
        FireworkMeta meta = (FireworkMeta)this.firework.getItemMeta();
        meta.setPower(this.flight);
        if (!this.fireworkName.isEmpty()) {
            meta.setDisplayName(Util.colorize(this.fireworkName));
        }
        if ((fireworkEffects = this.getConfigStringList("firework-effects", null)) != null && !fireworkEffects.isEmpty()) {
            for (String e : fireworkEffects) {
                String[] data;
                FireworkEffect.Type type = FireworkEffect.Type.BALL;
                boolean trail = false;
                boolean twinkle = false;
                int[] colors = null;
                int[] fadeColors = null;
                for (String s : data = e.split(" ")) {
                    if (s.equalsIgnoreCase("ball") || s.equalsIgnoreCase("smallball")) {
                        type = FireworkEffect.Type.BALL;
                        continue;
                    }
                    if (s.equalsIgnoreCase("largeball")) {
                        type = FireworkEffect.Type.BALL_LARGE;
                        continue;
                    }
                    if (s.equalsIgnoreCase("star")) {
                        type = FireworkEffect.Type.STAR;
                        continue;
                    }
                    if (s.equalsIgnoreCase("burst")) {
                        type = FireworkEffect.Type.BURST;
                        continue;
                    }
                    if (s.equalsIgnoreCase("creeper")) {
                        type = FireworkEffect.Type.CREEPER;
                        continue;
                    }
                    if (s.equalsIgnoreCase("trail")) {
                        trail = true;
                        continue;
                    }
                    if (s.equalsIgnoreCase("twinkle") || s.equalsIgnoreCase("flicker")) {
                        twinkle = true;
                        continue;
                    }
                    if (!RegexUtil.matches(COLORS_PATTERN, s)) continue;
                    String[] stringArray = s.split(",");
                    int[] icolors = new int[stringArray.length];
                    for (int i = 0; i < stringArray.length; ++i) {
                        icolors[i] = Integer.parseInt(stringArray[i], 16);
                    }
                    if (colors == null) {
                        colors = icolors;
                        continue;
                    }
                    if (fadeColors != null) continue;
                    fadeColors = icolors;
                }
                FireworkEffect.Builder builder = FireworkEffect.builder();
                builder.with(type);
                builder.trail(trail);
                builder.flicker(twinkle);
                if (colors != null) {
                    for (int color : colors) {
                        builder.withColor(Color.fromRGB(color));
                    }
                }
                if (fadeColors != null) {
                    for (int fadeColor : fadeColors) {
                        builder.withColor(Color.fromRGB(fadeColor));
                    }
                }
                meta.addEffect(builder.build());
            }
        }
        this.firework.setItemMeta((ItemMeta)meta);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            boolean added = false;
            ItemStack item = this.firework.clone();
            if (this.addToInventory) {
                added = Util.addToInventory((Inventory)player.getInventory(), item, true, false);
            }
            if (!added) {
                Item dropped = player.getWorld().dropItem(player.getLocation(), item);
                dropped.setItemStack(item);
                dropped.setPickupDelay(this.pickupDelay);
                dropped.setGravity(this.gravity);
                this.playSpellEffects(EffectPosition.SPECIAL, (Entity)dropped);
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        return this.castAtLocation(target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        ItemStack item = this.firework.clone();
        Item dropped = target.getWorld().dropItem(target, item);
        dropped.setItemStack(item);
        dropped.setPickupDelay(this.pickupDelay);
        dropped.setGravity(this.gravity);
        this.playSpellEffects(EffectPosition.SPECIAL, (Entity)dropped);
        return true;
    }
}
