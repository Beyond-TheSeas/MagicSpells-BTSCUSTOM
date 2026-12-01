/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.entity.Animals
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Monster
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.GameMode;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;

public class ValidTargetList {
    private Set<EntityType> types = new HashSet<EntityType>();
    private final Set<EntityType> denyTypes = new HashSet<EntityType>();
    private boolean targetSelf = false;
    private boolean targetAnimals = false;
    private boolean targetPlayers = false;
    private boolean targetMonsters = false;
    private boolean targetInvisibles = false;
    private boolean targetNonPlayers = false;
    private boolean targetNonLivingEntities = false;
    private boolean targetMounts = false;
    private boolean targetPassengers = false;
    private boolean targetCasterMount = false;
    private boolean targetCasterPassenger = false;
    private boolean targetEntityTarget = false;

    public ValidTargetList(Spell spell, String allowList, String denyList) {
        String[] ss;
        List<String> al = null;
        List<String> dl = null;
        if (allowList != null) {
            ss = allowList.replace(" ", "").split(",");
            al = Arrays.asList(ss);
        }
        if (denyList != null) {
            ss = denyList.replace(" ", "").split(",");
            dl = Arrays.asList(ss);
        }
        this.init(spell, al, dl);
    }

    public ValidTargetList(Spell spell, List<String> allowList, List<String> denyList) {
        this.init(spell, allowList, denyList);
    }

    public ValidTargetList(boolean targetPlayers, boolean targetNonPlayers) {
        this.targetPlayers = targetPlayers;
        this.targetNonPlayers = targetNonPlayers;
    }

    public void enforce(TargetingElement element, boolean value) {
        switch (element) {
            case TARGET_SELF: {
                this.targetSelf = value;
                break;
            }
            case TARGET_ANIMALS: {
                this.targetAnimals = value;
                break;
            }
            case TARGET_INVISIBLES: {
                this.targetInvisibles = value;
                break;
            }
            case TARGET_MONSTERS: {
                this.targetMonsters = value;
                break;
            }
            case TARGET_NONLIVING_ENTITIES: {
                this.targetNonLivingEntities = value;
                break;
            }
            case TARGET_NONPLAYERS: {
                this.targetNonPlayers = value;
                break;
            }
            case TARGET_PLAYERS: {
                this.targetPlayers = value;
                break;
            }
            case TARGET_MOUNTS: {
                this.targetMounts = value;
                break;
            }
            case TARGET_PASSENGERS: {
                this.targetPassengers = value;
                break;
            }
            case TARGET_CASTER_MOUNT: {
                this.targetCasterMount = value;
                break;
            }
            case TARGET_CASTER_PASSENGER: {
                this.targetCasterPassenger = value;
                break;
            }
            case TARGET_ENTITY_TARGET: {
                this.targetEntityTarget = value;
            }
        }
    }

    public void enforce(TargetingElement[] elements, boolean value) {
        for (TargetingElement e : elements) {
            this.enforce(e, value);
        }
    }

    private void init(Spell spell, List<String> allowList, List<String> denyList) {
        EntityType type;
        if (allowList != null) {
            block74: for (String s : allowList) {
                s = s.trim();
                switch (s.toLowerCase()) {
                    case "self": 
                    case "caster": {
                        this.targetSelf = true;
                        continue block74;
                    }
                    case "player": 
                    case "players": {
                        this.targetPlayers = true;
                        continue block74;
                    }
                    case "invisible": 
                    case "invisibles": {
                        this.targetInvisibles = true;
                        continue block74;
                    }
                    case "nonplayer": 
                    case "nonplayers": {
                        this.targetNonPlayers = true;
                        continue block74;
                    }
                    case "monster": 
                    case "monsters": {
                        this.targetMonsters = true;
                        continue block74;
                    }
                    case "animal": 
                    case "animals": {
                        this.targetAnimals = true;
                        continue block74;
                    }
                    case "mount": 
                    case "mounts": {
                        this.targetMounts = true;
                        continue block74;
                    }
                    case "passengers": 
                    case "riders": {
                        this.targetPassengers = true;
                        continue block74;
                    }
                    case "castermount": 
                    case "selfmount": {
                        this.targetCasterMount = true;
                        continue block74;
                    }
                    case "casterpassenger": 
                    case "selfpassenger": {
                        this.targetCasterPassenger = true;
                        continue block74;
                    }
                    case "entitytarget": 
                    case "mobtarget": {
                        this.targetEntityTarget = true;
                        continue block74;
                    }
                }
                type = Util.getEntityType(s);
                if (type != null) {
                    this.types.add(type);
                    continue;
                }
                MagicSpells.error("Spell '" + spell.getInternalName() + "' has an invalid target type defined: " + s);
            }
        } else {
            this.targetSelf = true;
            this.targetAnimals = true;
            this.targetPlayers = true;
            this.targetMonsters = true;
            this.targetInvisibles = true;
            this.targetNonPlayers = true;
            this.targetMounts = true;
            this.targetPassengers = true;
            this.targetCasterMount = true;
            this.targetCasterPassenger = true;
            this.targetEntityTarget = true;
            this.types = null;
        }
        if (denyList != null) {
            block75: for (String s : denyList) {
                s = s.trim();
                switch (s.toLowerCase()) {
                    case "self": 
                    case "caster": {
                        this.targetSelf = false;
                        continue block75;
                    }
                    case "player": 
                    case "players": {
                        this.targetPlayers = false;
                        continue block75;
                    }
                    case "invisible": 
                    case "invisibles": {
                        this.targetInvisibles = false;
                        continue block75;
                    }
                    case "nonplayer": 
                    case "nonplayers": {
                        this.targetNonPlayers = false;
                        continue block75;
                    }
                    case "monster": 
                    case "monsters": {
                        this.targetMonsters = false;
                        continue block75;
                    }
                    case "animal": 
                    case "animals": {
                        this.targetAnimals = false;
                        continue block75;
                    }
                    case "mount": 
                    case "mounts": {
                        this.targetMounts = false;
                        continue block75;
                    }
                    case "passengers": 
                    case "riders": {
                        this.targetPassengers = false;
                        continue block75;
                    }
                    case "castermount": 
                    case "selfmount": {
                        this.targetCasterMount = false;
                        continue block75;
                    }
                    case "casterpassenger": 
                    case "selfpassenger": {
                        this.targetCasterPassenger = false;
                        continue block75;
                    }
                    case "entitytarget": 
                    case "mobtarget": {
                        this.targetEntityTarget = false;
                        continue block75;
                    }
                }
                type = Util.getEntityType(s);
                if (type != null) {
                    this.denyTypes.add(type);
                    continue;
                }
                MagicSpells.error("Spell '" + spell.getInternalName() + "' has an invalid target type defined: " + s);
            }
        }
    }

    public boolean canTarget(LivingEntity caster, Entity target) {
        return this.canTarget(caster, target, this.targetPlayers);
    }

    public boolean canTarget(LivingEntity caster, Entity target, boolean targetPlayers) {
        if (!(target instanceof LivingEntity) && !this.targetNonLivingEntities) {
            return false;
        }
        boolean targetIsPlayer = target instanceof Player;
        if (this.denyTypes.contains(target.getType())) {
            return false;
        }
        if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.CREATIVE) {
            return false;
        }
        if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.SPECTATOR) {
            return false;
        }
        if (this.targetSelf && target.equals(caster)) {
            return true;
        }
        if (!this.targetSelf && target.equals(caster)) {
            return false;
        }
        if (!this.targetInvisibles && targetIsPlayer && caster instanceof Player && !((Player)caster).canSee((Player)target)) {
            return false;
        }
        if (targetPlayers && targetIsPlayer) {
            return true;
        }
        if (this.targetNonPlayers && !targetIsPlayer) {
            return true;
        }
        if (this.targetMonsters && target instanceof Monster) {
            return true;
        }
        if (this.targetAnimals && target instanceof Animals) {
            return true;
        }
        if (this.targetPassengers && target instanceof LivingEntity && target.isInsideVehicle()) {
            return true;
        }
        if (this.targetMounts && target instanceof LivingEntity && !target.getPassengers().isEmpty() && !target.isInsideVehicle()) {
            return true;
        }
        if (this.targetCasterPassenger && target instanceof LivingEntity && target.isInsideVehicle() && target.getVehicle().equals(caster)) {
            return true;
        }
        if (this.targetCasterMount && target instanceof LivingEntity && caster.isInsideVehicle() && caster.getVehicle().equals(target)) {
            return true;
        }
        if (this.targetEntityTarget && caster instanceof Creature && ((Creature)caster).getTarget() != null && ((Creature)caster).getTarget().equals(target)) {
            return true;
        }
        return this.types != null && this.types.contains(target.getType());
    }

    public boolean canTarget(Entity target) {
        if (!(target instanceof LivingEntity) && !this.targetNonLivingEntities) {
            return false;
        }
        boolean targetIsPlayer = target instanceof Player;
        if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.CREATIVE) {
            return false;
        }
        if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.SPECTATOR) {
            return false;
        }
        if (this.targetPlayers && targetIsPlayer) {
            return true;
        }
        if (this.targetNonPlayers && !targetIsPlayer) {
            return true;
        }
        if (this.targetMonsters && target instanceof Monster) {
            return true;
        }
        if (this.targetAnimals && target instanceof Animals) {
            return true;
        }
        if (this.targetPassengers && target instanceof LivingEntity && !target.getVehicle().isEmpty()) {
            return true;
        }
        if (this.targetMounts && target instanceof LivingEntity && !target.getPassengers().isEmpty() && target.getVehicle().isEmpty()) {
            return true;
        }
        if (this.denyTypes.contains(target.getType())) {
            return false;
        }
        return this.types != null && this.types.contains(target.getType());
    }

    public boolean canTarget(Entity target, boolean ignoreGameMode) {
        if (!(target instanceof LivingEntity) && !this.targetNonLivingEntities) {
            return false;
        }
        boolean targetIsPlayer = target instanceof Player;
        if (!ignoreGameMode) {
            if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.CREATIVE) {
                return false;
            }
            if (targetIsPlayer && ((Player)target).getGameMode() == GameMode.SPECTATOR) {
                return false;
            }
        }
        if (this.targetPlayers && targetIsPlayer) {
            return true;
        }
        if (this.targetNonPlayers && !targetIsPlayer) {
            return true;
        }
        if (this.targetMonsters && target instanceof Monster) {
            return true;
        }
        if (this.targetAnimals && target instanceof Animals) {
            return true;
        }
        if (this.targetPassengers && target instanceof LivingEntity && !target.getVehicle().isEmpty()) {
            return true;
        }
        if (this.targetMounts && target instanceof LivingEntity && !target.getPassengers().isEmpty() && target.getVehicle().isEmpty()) {
            return true;
        }
        if (this.denyTypes.contains(target.getType())) {
            return false;
        }
        return this.types != null && this.types.contains(target.getType());
    }

    public List<LivingEntity> filterTargetListCastingAsLivingEntities(LivingEntity caster, List<Entity> targets) {
        return this.filterTargetListCastingAsLivingEntities(caster, targets, this.targetPlayers);
    }

    public List<LivingEntity> filterTargetListCastingAsLivingEntities(LivingEntity caster, List<Entity> targets, boolean targetPlayers) {
        ArrayList<LivingEntity> realTargets = new ArrayList<LivingEntity>();
        for (Entity e : targets) {
            if (!this.canTarget(caster, e, targetPlayers)) continue;
            realTargets.add((LivingEntity)e);
        }
        return realTargets;
    }

    public boolean canTargetPlayers() {
        return this.targetPlayers;
    }

    public boolean canTargetAnimals() {
        return this.targetAnimals;
    }

    public boolean canTargetMonsters() {
        return this.targetMonsters;
    }

    public boolean canTargetNonPlayers() {
        return this.targetNonPlayers;
    }

    public boolean canTargetInvisibles() {
        return this.targetInvisibles;
    }

    public boolean canTargetSelf() {
        return this.targetSelf;
    }

    public boolean canTargetMounts() {
        return this.targetMounts;
    }

    public boolean canTargetPassengers() {
        return this.targetPassengers;
    }

    public boolean canTargetCasterMount() {
        return this.targetCasterMount;
    }

    public boolean canTargetCasterPassenger() {
        return this.targetCasterPassenger;
    }

    public boolean canTargetEntityTarget() {
        return this.targetEntityTarget;
    }

    public boolean canTargetLivingEntities() {
        return this.targetNonPlayers || this.targetMonsters || this.targetAnimals;
    }

    public boolean canTargetNonLivingEntities() {
        return this.targetNonLivingEntities;
    }

    public String toString() {
        return "ValidTargetList:[targetSelf=" + this.targetSelf + ",targetPlayers=" + this.targetPlayers + ",targetInvisibles=" + this.targetInvisibles + ",targetNonPlayers=" + this.targetNonPlayers + ",targetMonsters=" + this.targetMonsters + ",targetAnimals=" + this.targetAnimals + ",targetMounts=" + this.targetMounts + ",targetPassengers=" + this.targetPassengers + ",targetCasterMount=" + this.targetCasterMount + ",targetCasterPassenger=" + this.targetCasterPassenger + ",targetEntityTarget=" + this.targetEntityTarget + ",types=" + this.types + ",denyTypes=" + this.denyTypes + ",targetNonLivingEntities=" + this.targetNonLivingEntities + ']';
    }

    public static enum TargetingElement {
        TARGET_SELF,
        TARGET_PLAYERS,
        TARGET_INVISIBLES,
        TARGET_NONPLAYERS,
        TARGET_MONSTERS,
        TARGET_ANIMALS,
        TARGET_NONLIVING_ENTITIES,
        TARGET_MOUNTS,
        TARGET_PASSENGERS,
        TARGET_CASTER_MOUNT,
        TARGET_CASTER_PASSENGER,
        TARGET_ENTITY_TARGET;

    }
}

