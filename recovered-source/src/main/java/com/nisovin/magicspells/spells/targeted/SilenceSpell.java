/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.ValidTargetList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.Plugin;

public class SilenceSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<UUID, Unsilencer> silenced;
    private final SpellFilter filter;
    private final String strSilenced = this.getConfigString("str-silenced", "You are silenced!");
    private final int duration = this.getConfigInt("duration", 200);
    private final boolean preventCast = this.getConfigBoolean("prevent-cast", true);
    private final boolean preventChat = this.getConfigBoolean("prevent-chat", false);
    private final boolean preventCommands = this.getConfigBoolean("prevent-commands", false);
    private final String preventCastSpellName = this.getConfigString("spell-on-denied-cast", "");
    private final String preventChatSpellName = this.getConfigString("spell-on-denied-chat", "");
    private final String preventCommandSpellName = this.getConfigString("spell-on-denied-command", "");
    private Subspell preventCastSpell;
    private Subspell preventChatSpell;
    private Subspell preventCommandSpell;

    public SilenceSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> allowedSpellNames = this.getConfigStringList("allowed-spells", null);
        List<String> disallowedSpellNames = this.getConfigStringList("disallowed-spells", null);
        List<String> tagList = this.getConfigStringList("allowed-spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("disallowed-spell-tags", null);
        this.filter = new SpellFilter(allowedSpellNames, disallowedSpellNames, tagList, deniedTagList);
        this.silenced = this.preventChat ? new ConcurrentHashMap<UUID, Unsilencer>() : new HashMap<UUID, Unsilencer>();
        this.validTargetList = new ValidTargetList(true, false);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.preventCast) {
            this.preventCastSpell = this.initSubspell(this.preventCastSpellName, "SilenceSpell '" + this.internalName + "' has an invalid spell-on-denied-cast defined.");
            this.registerEvents(new CastListener());
        }
        if (this.preventChat) {
            this.preventChatSpell = this.initSubspell(this.preventChatSpellName, "SilenceSpell '" + this.internalName + "' has an invalid spell-on-denied-chat defined.");
            this.registerEvents(new ChatListener());
        }
        if (this.preventCommands) {
            this.preventCommandSpell = this.initSubspell(this.preventCommandSpellName, "SilenceSpell '" + this.internalName + "' has an invalid spell-on-denied-command defined.");
            this.registerEvents(new CommandListener());
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.silence(target.getTarget(), target.getPower());
            this.playSpellEffects((Entity)livingEntity, (Entity)target.getTarget());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.silence(target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.silence(target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void silence(LivingEntity target, float power) {
        Unsilencer u = this.silenced.get(target.getUniqueId());
        if (u != null) {
            u.cancel();
        }
        this.silenced.put(target.getUniqueId(), new Unsilencer(target, Math.round((float)this.duration * power)));
    }

    public boolean isSilenced(LivingEntity target) {
        return this.silenced.containsKey(target.getUniqueId());
    }

    public void removeSilence(LivingEntity target) {
        if (!this.isSilenced(target)) {
            return;
        }
        Unsilencer unsilencer = this.silenced.get(target.getUniqueId());
        unsilencer.cancel();
        this.silenced.remove(target.getUniqueId());
    }

    private class Unsilencer
    implements Runnable {
        private final UUID id;
        private final int taskId;
        private boolean canceled = false;

        private Unsilencer(LivingEntity livingEntity, int delay) {
            this.id = livingEntity.getUniqueId();
            this.taskId = MagicSpells.scheduleDelayedTask(this, delay);
        }

        @Override
        public void run() {
            if (!this.canceled) {
                SilenceSpell.this.silenced.remove(this.id);
            }
        }

        private void cancel() {
            this.canceled = true;
            if (this.taskId > 0) {
                MagicSpells.cancelTask(this.taskId);
            }
        }
    }

    public class CommandListener
    implements Listener {
        @EventHandler(ignoreCancelled=true)
        public void onCommand(PlayerCommandPreprocessEvent event) {
            if (!SilenceSpell.this.silenced.containsKey(event.getPlayer().getUniqueId())) {
                return;
            }
            event.setCancelled(true);
            if (SilenceSpell.this.preventCommandSpell != null) {
                SilenceSpell.this.preventCommandSpell.cast((LivingEntity)event.getPlayer(), 1.0f);
            }
            SilenceSpell.this.sendMessage(SilenceSpell.this.strSilenced, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS);
        }
    }

    public class ChatListener
    implements Listener {
        @EventHandler(ignoreCancelled=true)
        public void onChat(AsyncPlayerChatEvent event) {
            if (!SilenceSpell.this.silenced.containsKey(event.getPlayer().getUniqueId())) {
                return;
            }
            event.setCancelled(true);
            if (SilenceSpell.this.preventChatSpell != null) {
                SilenceSpell.this.preventChatSpell.cast((LivingEntity)event.getPlayer(), 1.0f);
            }
            SilenceSpell.this.sendMessage(SilenceSpell.this.strSilenced, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS);
        }
    }

    public class CastListener
    implements Listener {
        @EventHandler(ignoreCancelled=true)
        public void onSpellCast(SpellCastEvent event) {
            if (event.getCaster() == null) {
                return;
            }
            if (!SilenceSpell.this.silenced.containsKey(event.getCaster().getUniqueId())) {
                return;
            }
            if (SilenceSpell.this.filter.check(event.getSpell())) {
                return;
            }
            event.setCancelled(true);
            Bukkit.getScheduler().scheduleSyncDelayedTask((Plugin)MagicSpells.plugin, () -> {
                if (SilenceSpell.this.preventCastSpell != null) {
                    SilenceSpell.this.preventCastSpell.cast(event.getCaster(), 1.0f);
                }
                SilenceSpell.this.sendMessage(SilenceSpell.this.strSilenced, event.getCaster(), event.getSpellArgs());
            });
        }
    }
}

