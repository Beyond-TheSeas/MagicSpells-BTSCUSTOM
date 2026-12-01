package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.EntityData;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

/** Entity effect with a client-only implementation of the modern Display entities. */
public class EntityEffect extends SpellEffect {
    public static final String ENTITY_TAG = "MS_ENTITY";
    private EntityData entityData;
    private boolean silent, gravity, enableAI;
    private BtsDisplaySpec display;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        ConfigurationSection section = config.getConfigurationSection("entity");
        if (section == null) return;
        display = BtsDisplaySpec.from(section, config.getInt("duration", 0), config.getDouble("radius", 64));
        if (display != null) return;
        entityData = new EntityData(section, null);
        silent = section.getBoolean("silent", false); gravity = section.getBoolean("gravity", false); enableAI = section.getBoolean("ai", true);
    }

    @Override
    protected Entity playEntityEffectLocation(Location location) {
        if (display != null) return BtsVisualSender.createDisplay(location, display, true);
        Entity entity = entityData.spawn(location);
        entity.addScoreboardTag(ENTITY_TAG); entity.setGravity(gravity); entity.setSilent(silent);
        if (entity instanceof LivingEntity) ((LivingEntity) entity).setAI(enableAI);
        return entity;
    }

    @Override
    protected Runnable playEffectLocation(Location location) {
        if (display != null) BtsVisualSender.createDisplay(location, display, false);
        return null;
    }
}
