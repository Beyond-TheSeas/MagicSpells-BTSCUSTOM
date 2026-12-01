/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util.managers;

import catt.snoop.magicspell112.conditions.GriefPreventionIsOwnerCondition;
import catt.snoop.magicspell112.conditions.InBlockCondition;
import catt.snoop.magicspell112.conditions.InCuboidCondition;
import catt.snoop.magicspell112.conditions.InNoMagicZoneCondition;
import catt.snoop.magicspell112.conditions.InRegionCondition;
import catt.snoop.magicspell112.conditions.InWorldCondition;
import catt.snoop.magicspell112.conditions.IsNPCCondition;
import catt.snoop.magicspell112.conditions.WorldGuardBooleanFlagCondition;
import catt.snoop.magicspell112.conditions.WorldGuardRegionMembershipCondition;
import catt.snoop.magicspell112.conditions.WorldGuardStateFlagCondition;
import catt.snoop.magicspell112.mana.ManaCondition;
import catt.snoop.magicspell112.mana.MaxManaCondition;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.conditions.AbsorptionCondition;
import com.nisovin.magicspells.castmodifiers.conditions.AdvancementCondition;
import com.nisovin.magicspells.castmodifiers.conditions.AgeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.AliveCondition;
import com.nisovin.magicspells.castmodifiers.conditions.AngleCondition;
import com.nisovin.magicspells.castmodifiers.conditions.BiomeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.BlockingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.BuffActiveCondition;
import com.nisovin.magicspells.castmodifiers.conditions.CanPickupItemsCondition;
import com.nisovin.magicspells.castmodifiers.conditions.ChanceCondition;
import com.nisovin.magicspells.castmodifiers.conditions.ChestContainsCondition;
import com.nisovin.magicspells.castmodifiers.conditions.CustomNameCondition;
import com.nisovin.magicspells.castmodifiers.conditions.CustomNameVisibleCondition;
import com.nisovin.magicspells.castmodifiers.conditions.DayCondition;
import com.nisovin.magicspells.castmodifiers.conditions.DisplayNameCondition;
import com.nisovin.magicspells.castmodifiers.conditions.DistanceCondition;
import com.nisovin.magicspells.castmodifiers.conditions.DurabilityCondition;
import com.nisovin.magicspells.castmodifiers.conditions.ElevationCondition;
import com.nisovin.magicspells.castmodifiers.conditions.EntityTypeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.FacingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.FallingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.FlyingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.FoodCondition;
import com.nisovin.magicspells.castmodifiers.conditions.GameModeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.GlidingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasItemAmountCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasItemCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasItemPreciseCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasMarkCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasScoreboardTagCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasSpellCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HasTargetCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HealthCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HoldingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HoldingPreciseCondition;
import com.nisovin.magicspells.castmodifiers.conditions.HoveringWithCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LastDamageTypeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LastLifeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LeapingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LevelCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LightLevelCondition;
import com.nisovin.magicspells.castmodifiers.conditions.LookingAtBlockCondition;
import com.nisovin.magicspells.castmodifiers.conditions.MagicXpAboveCondition;
import com.nisovin.magicspells.castmodifiers.conditions.MagicXpBelowCondition;
import com.nisovin.magicspells.castmodifiers.conditions.MoneyCondition;
import com.nisovin.magicspells.castmodifiers.conditions.MoonPhaseCondition;
import com.nisovin.magicspells.castmodifiers.conditions.MultiCondition;
import com.nisovin.magicspells.castmodifiers.conditions.NameCondition;
import com.nisovin.magicspells.castmodifiers.conditions.NamePatternCondition;
import com.nisovin.magicspells.castmodifiers.conditions.NightCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OffhandCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnBlockCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnCooldownCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnFireCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnGroundCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnLeashCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnSameTeamCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OnTeamCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OpenSlotsCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OutsideCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OverBlockCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OwnedBuffActiveCondition;
import com.nisovin.magicspells.castmodifiers.conditions.OxygenCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PermissionCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PitchCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PlayerCountCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PlayerOnlineCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PluginEnabledCondition;
import com.nisovin.magicspells.castmodifiers.conditions.PowerCondition;
import com.nisovin.magicspells.castmodifiers.conditions.RainingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.ReceivingRedstoneCondition;
import com.nisovin.magicspells.castmodifiers.conditions.RicherThanCondition;
import com.nisovin.magicspells.castmodifiers.conditions.RidingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.RoofCondition;
import com.nisovin.magicspells.castmodifiers.conditions.RotationCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SaturationCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SignTextCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SlotSelectedCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SneakingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SpellBeneficialCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SpellCastStateCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SpellTagCondition;
import com.nisovin.magicspells.castmodifiers.conditions.SprintingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.StormCondition;
import com.nisovin.magicspells.castmodifiers.conditions.TargetMaxHealthCondition;
import com.nisovin.magicspells.castmodifiers.conditions.TargetingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.TestForBlockCondition;
import com.nisovin.magicspells.castmodifiers.conditions.ThunderingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.TimeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.UnderBlockCondition;
import com.nisovin.magicspells.castmodifiers.conditions.UpTimeCondition;
import com.nisovin.magicspells.castmodifiers.conditions.VariableCondition;
import com.nisovin.magicspells.castmodifiers.conditions.VariableMatchesCondition;
import com.nisovin.magicspells.castmodifiers.conditions.VariableStringEqualsCondition;
import com.nisovin.magicspells.castmodifiers.conditions.WearingCondition;
import com.nisovin.magicspells.castmodifiers.conditions.WearingInSlotCondition;
import com.nisovin.magicspells.castmodifiers.conditions.WearingPreciseCondition;
import com.nisovin.magicspells.castmodifiers.conditions.YawCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.HashMap;
import java.util.Map;

public class ConditionManager {
    private static final Map<String, Class<? extends Condition>> conditions = new HashMap<String, Class<? extends Condition>>();

    public ConditionManager() {
        this.initialize();
    }

    public Map<String, Class<? extends Condition>> getConditions() {
        return conditions;
    }

    public void addCondition(String name, Class<? extends Condition> condition) {
        conditions.put(name.toLowerCase(), condition);
    }

    public void addCondition(Class<? extends Condition> condition, String name) {
        conditions.put(name.toLowerCase(), condition);
    }

    public void addCondition(Class<? extends Condition> condition, String ... names) {
        for (String name : names) {
            conditions.put(name.toLowerCase(), condition);
        }
    }

    public Condition getConditionByName(String name) {
        Class<? extends Condition> clazz = conditions.get(name.toLowerCase());
        if (clazz == null) {
            return null;
        }
        try {
            return clazz.newInstance();
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return null;
        }
    }

    private void initialize() {
        this.addCondition("advancement", AdvancementCondition.class);
        this.addCondition("displayname", DisplayNameCondition.class);
        this.addCondition("hoveringwith", HoveringWithCondition.class);
        this.addCondition("day", DayCondition.class);
        this.addCondition("night", NightCondition.class);
        this.addCondition("time", TimeCondition.class);
        this.addCondition("storm", StormCondition.class);
        this.addCondition("moonphase", MoonPhaseCondition.class);
        this.addCondition("lightlevel", LightLevelCondition.class);
        this.addCondition("onblock", OnBlockCondition.class);
        this.addCondition("inblock", InBlockCondition.class);
        this.addCondition("onground", OnGroundCondition.class);
        this.addCondition("underblock", UnderBlockCondition.class);
        this.addCondition("overblock", OverBlockCondition.class);
        this.addCondition("inregion", InRegionCondition.class);
        this.addCondition("incuboid", InCuboidCondition.class);
        this.addCondition("innomagiczone", InNoMagicZoneCondition.class);
        this.addCondition("outside", OutsideCondition.class);
        this.addCondition("roof", RoofCondition.class);
        this.addCondition("elevation", ElevationCondition.class);
        this.addCondition("biome", BiomeCondition.class);
        this.addCondition("sneaking", SneakingCondition.class);
        this.addCondition("sprinting", SprintingCondition.class);
        this.addCondition("flying", FlyingCondition.class);
        this.addCondition("falling", FallingCondition.class);
        this.addCondition("blocking", BlockingCondition.class);
        this.addCondition("riding", RidingCondition.class);
        this.addCondition("wearing", WearingCondition.class);
        this.addCondition("wearinginslot", WearingInSlotCondition.class);
        this.addCondition("holding", HoldingCondition.class);
        this.addCondition("offhand", OffhandCondition.class);
        this.addCondition("durability", DurabilityCondition.class);
        this.addCondition("hasitem", HasItemCondition.class);
        this.addCondition("hasitemamount", HasItemAmountCondition.class);
        this.addCondition("openslots", OpenSlotsCondition.class);
        this.addCondition("onteam", OnTeamCondition.class);
        this.addCondition("onsameteam", OnSameTeamCondition.class);
        this.addCondition("health", HealthCondition.class);
        this.addCondition("absorption", AbsorptionCondition.class);
        this.addCondition("mana", ManaCondition.class);
        this.addCondition("maxmana", MaxManaCondition.class);
        this.addCondition("food", FoodCondition.class);
        this.addCondition("gamemode", GameModeCondition.class);
        this.addCondition("level", LevelCondition.class);
        this.addCondition("magicxpabove", MagicXpAboveCondition.class);
        this.addCondition("magicxpbelow", MagicXpBelowCondition.class);
        this.addCondition("pitch", PitchCondition.class);
        this.addCondition("rotation", RotationCondition.class);
        this.addCondition("facing", FacingCondition.class);
        this.addCondition("onfire", OnFireCondition.class);
        this.addCondition("buffactive", BuffActiveCondition.class);
        this.addCondition("ownedbuffactive", OwnedBuffActiveCondition.class);
        this.addCondition("lastdamagetype", LastDamageTypeCondition.class);
        this.addCondition("world", InWorldCondition.class);
        this.addCondition("isnpc", IsNPCCondition.class);
        this.addCondition("permission", PermissionCondition.class);
        this.addCondition("playeronline", PlayerOnlineCondition.class);
        this.addCondition("chance", ChanceCondition.class);
        this.addCondition("chestcontains", ChestContainsCondition.class);
        this.addCondition("entitytype", EntityTypeCondition.class);
        this.addCondition("distance", DistanceCondition.class);
        this.addCondition("name", NameCondition.class);
        this.addCondition("namepattern", NamePatternCondition.class);
        this.addCondition("uptime", UpTimeCondition.class);
        this.addCondition("variable", VariableCondition.class);
        this.addCondition("variablematches", VariableMatchesCondition.class);
        this.addCondition("variablestringequals", VariableStringEqualsCondition.class);
        this.addCondition("alive", AliveCondition.class);
        this.addCondition("lastlife", LastLifeCondition.class);
        this.addCondition("testforblock", TestForBlockCondition.class);
        this.addCondition("richerthan", RicherThanCondition.class);
        this.addCondition("lookingatblock", LookingAtBlockCondition.class);
        this.addCondition("oncooldown", OnCooldownCondition.class);
        this.addCondition("hasmark", HasMarkCondition.class);
        this.addCondition("hastarget", HasTargetCondition.class);
        this.addCondition("playercount", PlayerCountCondition.class);
        this.addCondition("targetmaxhealth", TargetMaxHealthCondition.class);
        this.addCondition("worldguardmembership", WorldGuardRegionMembershipCondition.class);
        this.addCondition("worldguardbooleanflag", WorldGuardBooleanFlagCondition.class);
        this.addCondition("worldguardstateflag", WorldGuardStateFlagCondition.class);
        this.addCondition("oxygen", OxygenCondition.class);
        this.addCondition("yaw", YawCondition.class);
        this.addCondition("saturation", SaturationCondition.class);
        this.addCondition("signtext", SignTextCondition.class);
        this.addCondition("money", MoneyCondition.class);
        this.addCondition("collection", MultiCondition.class);
        this.addCondition("age", AgeCondition.class);
        this.addCondition("targeting", TargetingCondition.class);
        this.addCondition("power", PowerCondition.class);
        this.addCondition("spelltag", SpellTagCondition.class);
        this.addCondition("beneficial", SpellBeneficialCondition.class);
        this.addCondition("customname", CustomNameCondition.class);
        this.addCondition("customnamevisible", CustomNameVisibleCondition.class);
        this.addCondition("canpickupitems", CanPickupItemsCondition.class);
        this.addCondition("gliding", GlidingCondition.class);
        this.addCondition("spellcaststate", SpellCastStateCondition.class);
        this.addCondition("pluginenabled", PluginEnabledCondition.class);
        this.addCondition("leaping", LeapingCondition.class);
        this.addCondition("hasitemprecise", HasItemPreciseCondition.class);
        this.addCondition("wearingprecise", WearingPreciseCondition.class);
        this.addCondition("holdingprecise", HoldingPreciseCondition.class);
        this.addCondition("receivingredstone", ReceivingRedstoneCondition.class);
        this.addCondition("angle", AngleCondition.class);
        this.addCondition("thundering", ThunderingCondition.class);
        this.addCondition("raining", RainingCondition.class);
        this.addCondition("onleash", OnLeashCondition.class);
        this.addCondition("griefpreventionisowner", GriefPreventionIsOwnerCondition.class);
        this.addCondition("slotselected", SlotSelectedCondition.class);
        this.addCondition("hasscoreboardtag", HasScoreboardTagCondition.class);
        this.addCondition("hasspell", HasSpellCondition.class);
    }
}

