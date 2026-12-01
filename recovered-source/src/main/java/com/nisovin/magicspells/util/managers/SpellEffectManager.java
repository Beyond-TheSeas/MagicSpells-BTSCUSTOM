/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util.managers;

import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ActionBarTextEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ArmorStandEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.BossBarEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.BroadcastEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.CloudEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.DragonDeathEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibEntityEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibLineEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EnderSignalEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EntityEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ExplosionEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.FireworksEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ItemCooldownEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ItemSprayEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.LightningEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.MobSpawnerEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.NovaEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ParticleCloudEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ParticlesEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ParticlesPersonalEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.PotionEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.SmokeSwirlEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.SmokeTrailEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.SoundEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.SoundPersonalEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.SplashPotionEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.TitleEffect;
import java.util.HashMap;
import java.util.Map;

public class SpellEffectManager {
    private static final Map<String, Class<? extends SpellEffect>> spellEffects = new HashMap<String, Class<? extends SpellEffect>>();

    public SpellEffectManager() {
        this.initialize();
    }

    public Map<String, Class<? extends SpellEffect>> getSpellEffects() {
        return spellEffects;
    }

    public void addSpellEffect(String name, Class<? extends SpellEffect> spellEffect) {
        spellEffects.put(name.toLowerCase(), spellEffect);
    }

    public void addSpellEffect(Class<? extends SpellEffect> spellEffect, String name) {
        spellEffects.put(name.toLowerCase(), spellEffect);
    }

    public void removeSpellEffect(String name) {
        spellEffects.remove(name.toLowerCase());
    }

    public SpellEffect getSpellEffectByName(String name) {
        Class<? extends SpellEffect> clazz = spellEffects.get(name.toLowerCase());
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
        this.addSpellEffect("armorstand", ArmorStandEffect.class);
        this.addSpellEffect("actionbartext", ActionBarTextEffect.class);
        this.addSpellEffect("bossbar", BossBarEffect.class);
        this.addSpellEffect("broadcast", BroadcastEffect.class);
        this.addSpellEffect("cloud", CloudEffect.class);
        this.addSpellEffect("dragondeath", DragonDeathEffect.class);
        this.addSpellEffect("ender", EnderSignalEffect.class);
        this.addSpellEffect("entity", EntityEffect.class);
        this.addSpellEffect("explosion", ExplosionEffect.class);
        this.addSpellEffect("fireworks", FireworksEffect.class);
        this.addSpellEffect("itemcooldown", ItemCooldownEffect.class);
        this.addSpellEffect("itemspray", ItemSprayEffect.class);
        this.addSpellEffect("lightning", LightningEffect.class);
        this.addSpellEffect("nova", NovaEffect.class);
        this.addSpellEffect("particles", ParticlesEffect.class);
        this.addSpellEffect("particlespersonal", ParticlesPersonalEffect.class);
        this.addSpellEffect("particlecloud", ParticleCloudEffect.class);
        this.addSpellEffect("potion", PotionEffect.class);
        this.addSpellEffect("smokeswirl", SmokeSwirlEffect.class);
        this.addSpellEffect("smoketrail", SmokeTrailEffect.class);
        this.addSpellEffect("sound", SoundEffect.class);
        this.addSpellEffect("soundpersonal", SoundPersonalEffect.class);
        this.addSpellEffect("spawn", MobSpawnerEffect.class);
        this.addSpellEffect("splash", SplashPotionEffect.class);
        this.addSpellEffect("title", TitleEffect.class);
        this.addSpellEffect("effectlib", EffectLibEffect.class);
        this.addSpellEffect("effectlibline", EffectLibLineEffect.class);
        this.addSpellEffect("effectlibentity", EffectLibEntityEffect.class);
    }
}
