/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  me.libraryaddict.disguise.DisguiseAPI
 *  me.libraryaddict.disguise.disguisetypes.Disguise
 *  me.libraryaddict.disguise.disguisetypes.DisguiseType
 *  me.libraryaddict.disguise.disguisetypes.FlagWatcher
 *  me.libraryaddict.disguise.disguisetypes.MiscDisguise
 *  me.libraryaddict.disguise.disguisetypes.MobDisguise
 *  me.libraryaddict.disguise.disguisetypes.PlayerDisguise
 *  me.libraryaddict.disguise.disguisetypes.watchers.AbstractHorseWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.CreeperWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.DroppedItemWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.EndermanWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.FallingBlockWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.HorseWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.LlamaWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.MuleWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.ParrotWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.PigWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.PufferFishWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.SheepWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.SlimeWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.VillagerWatcher
 *  me.libraryaddict.disguise.disguisetypes.watchers.WolfWatcher
 *  org.bukkit.Bukkit
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.buff.ext;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.EntityData;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import me.libraryaddict.disguise.disguisetypes.FlagWatcher;
import me.libraryaddict.disguise.disguisetypes.MiscDisguise;
import me.libraryaddict.disguise.disguisetypes.MobDisguise;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import me.libraryaddict.disguise.disguisetypes.watchers.AbstractHorseWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.CreeperWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.DroppedItemWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.EndermanWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.FallingBlockWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.HorseWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.LlamaWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.MuleWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.ParrotWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.PigWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.PufferFishWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.SheepWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.SlimeWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.VillagerWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.WolfWatcher;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class DisguiseSpell
extends BuffSpell {
    private final Set<UUID> entities = new HashSet<UUID>();
    private EntityData entityData;
    private Disguise disguise;
    private final String playerName = this.getConfigString("player-name", "");
    private final String skinName = this.getConfigString("skin-name", this.playerName);
    private final short data = (short)this.getConfigInt("data", 0);
    private final boolean burning = this.getConfigBoolean("burning", false);
    private final boolean glowing = this.getConfigBoolean("glowing", false);

    public DisguiseSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        ConfigurationSection disguiseSection = this.getConfigSection("disguise");
        if (disguiseSection != null) {
            this.entityData = new EntityData(disguiseSection, null);
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.entityData == null || this.entityData.getEntityType() == null) {
            MagicSpells.error("DisguiseSpell '" + this.internalName + "' has an invalid disguise defined!");
            return;
        }
        if (this.entityData.isPlayer()) {
            this.disguise = new PlayerDisguise(this.playerName, this.skinName);
        } else if (this.entityData.isMob()) {
            this.disguise = new MobDisguise(DisguiseType.getType((EntityType)this.entityData.getEntityType()), !this.entityData.isBaby());
        } else if (this.entityData.isMisc()) {
            this.disguise = new MiscDisguise(DisguiseType.getType((EntityType)this.entityData.getEntityType()), this.entityData.getMaterial(), (int)this.data);
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.entities.add(entity.getUniqueId());
        if (this.disguise == null) {
            return false;
        }
        FlagWatcher watcher = this.disguise.getWatcher();
        watcher.setBurning(this.burning);
        watcher.setGlowing(this.glowing);
        if (watcher instanceof AbstractHorseWatcher) {
            ((AbstractHorseWatcher)watcher).setSaddled(this.entityData.isSaddled());
            if (watcher instanceof MuleWatcher) {
                ((MuleWatcher)watcher).setCarryingChest(this.entityData.isChested());
            }
            if (watcher instanceof HorseWatcher) {
                ((HorseWatcher)watcher).setColor(this.entityData.getHorseColor());
                ((HorseWatcher)watcher).setStyle(this.entityData.getHorseStyle());
            }
            if (watcher instanceof LlamaWatcher) {
                ((LlamaWatcher)watcher).setColor(this.entityData.getLlamaColor());
            }
        } else if (watcher instanceof CreeperWatcher) {
            ((CreeperWatcher)watcher).setPowered(this.entityData.isPowered());
        } else if (watcher instanceof VillagerWatcher) {
            if (this.entityData.getProfession() != null) {
                ((VillagerWatcher)watcher).setProfession(this.entityData.getProfession());
            }
        } else if (watcher instanceof SheepWatcher) {
            if (this.entityData.getDyeColor() != null) {
                ((SheepWatcher)watcher).setColor(this.entityData.getDyeColor());
            }
            ((SheepWatcher)watcher).setSheared(this.entityData.isSheared());
        } else if (watcher instanceof WolfWatcher) {
            if (this.entityData.getDyeColor() != null) {
                ((WolfWatcher)watcher).setCollarColor(this.entityData.getDyeColor());
            }
            ((WolfWatcher)watcher).setTamed(this.entityData.isTamed());
        } else if (watcher instanceof PigWatcher) {
            ((PigWatcher)watcher).setSaddled(this.entityData.isSaddled());
        } else if (watcher instanceof FallingBlockWatcher) {
            ((FallingBlockWatcher)watcher).setBlock(new ItemStack(this.entityData.getMaterial()));
        } else if (watcher instanceof DroppedItemWatcher) {
            ((DroppedItemWatcher)watcher).setItemStack(new ItemStack(this.entityData.getMaterial()));
        } else if (watcher instanceof PufferFishWatcher) {
            ((PufferFishWatcher)watcher).setPuffState(this.entityData.getSize());
        } else if (watcher instanceof ParrotWatcher) {
            ((ParrotWatcher)watcher).setVariant(this.entityData.getParrotVariant());
        } else if (watcher instanceof SlimeWatcher) {
            ((SlimeWatcher)watcher).setSize(this.entityData.getSize());
        } else if (watcher instanceof EndermanWatcher) {
            ((EndermanWatcher)watcher).setItemInMainHand(this.entityData.getMaterial());
        }
        DisguiseAPI.disguiseEntity((Entity)entity, (Disguise)this.disguise);
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.entities.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.entities.remove(entity.getUniqueId());
        DisguiseAPI.undisguiseToAll((Entity)entity);
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.entities) {
            Entity entity = Bukkit.getEntity((UUID)id);
            if (entity == null) continue;
            DisguiseAPI.undisguiseToAll((Entity)entity);
        }
        this.entities.clear();
    }
}

