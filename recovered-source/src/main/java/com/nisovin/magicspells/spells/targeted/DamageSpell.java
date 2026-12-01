package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

/**
 * Compatibility name for configurations written for newer MagicSpells versions.
 *
 * <p>The 1.12.2 damage implementation is provided by {@link PainSpell}.</p>
 */
public class DamageSpell extends PainSpell implements TargetedEntityFromLocationSpell {

    public DamageSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        return castAtEntity(caster, target, power);
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return castAtEntity(target, power);
    }
}
