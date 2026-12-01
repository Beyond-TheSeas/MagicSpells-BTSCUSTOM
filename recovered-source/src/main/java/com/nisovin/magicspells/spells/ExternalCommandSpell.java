/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.BlockCommandSender
 *  org.bukkit.command.CommandSender
 *  org.bukkit.conversations.Conversable
 *  org.bukkit.conversations.Conversation
 *  org.bukkit.conversations.ConversationContext
 *  org.bukkit.conversations.ConversationFactory
 *  org.bukkit.conversations.Prompt
 *  org.bukkit.conversations.StringPrompt
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.MessageBlocker;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.ValidTargetList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.conversations.Conversable;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.Plugin;

public class ExternalCommandSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private static MessageBlocker messageBlocker;
    private final List<String> commandToBlock = this.getConfigStringList("command-to-block", null);
    private final List<String> commandToExecute = this.getConfigStringList("command-to-execute", null);
    private final List<String> commandToExecuteLater = this.getConfigStringList("command-to-execute-later", null);
    private final List<String> temporaryPermissions = this.getConfigStringList("temporary-permissions", null);
    private final int commandDelay = this.getConfigInt("command-delay", 0);
    private final boolean temporaryOp = this.getConfigBoolean("temporary-op", false);
    private final boolean blockChatOutput = this.getConfigBoolean("block-chat-output", false);
    private final boolean requirePlayerTarget = this.getConfigBoolean("require-player-target", false);
    private final boolean doVariableReplacement = this.getConfigBoolean("do-variable-replacement", false);
    private final boolean executeAsTargetInstead = this.getConfigBoolean("execute-as-target-instead", false);
    private final boolean executeOnConsoleInstead = this.getConfigBoolean("execute-on-console-instead", false);
    private final boolean useTargetVariablesInstead = this.getConfigBoolean("use-target-variables-instead", false);
    private final String strNoTarget = this.getConfigString("str-no-target", "No target found.");
    private final String strBlockedOutput = this.getConfigString("str-blocked-output", "");
    private final String strCantUseCommand = this.getConfigString("str-cant-use-command", "&4You don't have permission to do that.");
    private Prompt convoPrompt;
    private ConversationFactory convoFac;

    public ExternalCommandSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.requirePlayerTarget) {
            this.validTargetList = new ValidTargetList(true, false);
        }
        if (this.blockChatOutput) {
            if (Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
                if (messageBlocker == null) {
                    messageBlocker = new MessageBlocker();
                }
            } else {
                this.convoPrompt = new StringPrompt(){

                    public String getPromptText(ConversationContext context) {
                        return ExternalCommandSpell.this.strBlockedOutput;
                    }

                    public Prompt acceptInput(ConversationContext context, String input) {
                        return Prompt.END_OF_CONVERSATION;
                    }
                };
                this.convoFac = new ConversationFactory((Plugin)MagicSpells.plugin).withModality(true).withFirstPrompt(this.convoPrompt).withTimeout(1);
            }
        }
    }

    @Override
    public void turnOff() {
        if (messageBlocker == null) {
            return;
        }
        messageBlocker.turnOff();
        messageBlocker = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Player target = null;
            if (this.requirePlayerTarget) {
                TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
                if (targetInfo == null) {
                    this.sendMessage(this.strNoTarget, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                target = targetInfo.getTarget();
            }
            this.process((CommandSender)livingEntity, target, args2);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private void process(CommandSender sender, Player target, String[] args2) {
        Object actualSender = this.executeAsTargetInstead ? target : (this.executeOnConsoleInstead ? Bukkit.getConsoleSender() : sender);
        if (actualSender == null) {
            return;
        }
        boolean opped = false;
        if (actualSender instanceof Player) {
            if (this.temporaryPermissions != null) {
                for (String perm : this.temporaryPermissions) {
                    if (actualSender.hasPermission(perm)) continue;
                    actualSender.addAttachment((Plugin)MagicSpells.plugin, perm.trim(), true, 5);
                }
            }
            if (this.temporaryOp && !actualSender.isOp()) {
                opped = true;
                actualSender.setOp(true);
            }
        }
        try {
            if (this.commandToExecute != null && !this.commandToExecute.isEmpty()) {
                Conversation convo = null;
                if (sender instanceof Player) {
                    if (this.blockChatOutput && messageBlocker != null) {
                        messageBlocker.addPlayer((Player)sender);
                    } else if (this.convoFac != null) {
                        convo = this.convoFac.buildConversation((Conversable)((Player)sender));
                        convo.begin();
                    }
                }
                int delay = 0;
                Player varOwner = !this.useTargetVariablesInstead ? (sender instanceof Player ? (Player)sender : null) : target;
                for (String comm : this.commandToExecute) {
                    if (comm == null || comm.isEmpty()) continue;
                    if (this.doVariableReplacement) {
                        comm = MagicSpells.doArgumentAndVariableSubstitution(comm, varOwner, args2);
                    }
                    if (args2 != null && args2.length > 0) {
                        for (int i = 0; i < args2.length; ++i) {
                            comm = comm.replace("%" + (i + 1), args2[i]);
                        }
                    }
                    if (sender != null) {
                        comm = comm.replace("%a", sender.getName());
                    }
                    if (target != null) {
                        comm = comm.replace("%t", target.getName());
                    }
                    if (comm.startsWith("DELAY ")) {
                        String[] split = comm.split(" ");
                        delay += Integer.parseInt(split[1]);
                        continue;
                    }
                    if (delay > 0) {
                        Player s = actualSender;
                        String c = comm;
                        MagicSpells.scheduleDelayedTask(() -> ExternalCommandSpell.lambda$process$0((CommandSender)s, c), delay);
                        continue;
                    }
                    Bukkit.dispatchCommand((CommandSender)actualSender, (String)comm);
                }
                if (this.blockChatOutput && messageBlocker != null && sender instanceof Player) {
                    messageBlocker.removePlayer((Player)sender);
                } else if (convo != null) {
                    convo.abandon();
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        if (opped) {
            actualSender.setOp(false);
        }
        if (sender instanceof Player) {
            if (target != null) {
                this.playSpellEffects((Entity)((Player)sender), (Entity)target);
            } else {
                this.playSpellEffects(EffectPosition.CASTER, (Entity)((Player)sender));
            }
        } else if (sender instanceof BlockCommandSender) {
            this.playSpellEffects(EffectPosition.CASTER, ((BlockCommandSender)sender).getBlock().getLocation());
        }
        if (this.commandToExecuteLater != null && !this.commandToExecuteLater.isEmpty() && !this.commandToExecuteLater.get(0).isEmpty()) {
            MagicSpells.scheduleDelayedTask(new DelayedCommand(sender, target), this.commandDelay);
        }
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (this.requirePlayerTarget && target instanceof Player) {
            this.process((CommandSender)caster, (Player)target, MagicSpells.NULL_ARGS);
            return true;
        }
        return false;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (this.requirePlayerTarget && target instanceof Player) {
            this.process(null, (Player)target, MagicSpells.NULL_ARGS);
            return true;
        }
        return false;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (!this.requirePlayerTarget) {
            this.process(sender, null, args2);
            return true;
        }
        return false;
    }

    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if (event.getPlayer().isOp()) {
            return;
        }
        if (this.commandToBlock == null) {
            return;
        }
        if (this.commandToBlock.isEmpty()) {
            return;
        }
        String msg = event.getMessage();
        for (String comm : this.commandToBlock) {
            if ((comm = comm.trim()).isEmpty() || !msg.startsWith("/" + this.commandToBlock)) continue;
            event.setCancelled(true);
            this.sendMessage(this.strCantUseCommand, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS);
            return;
        }
    }

    public boolean requiresPlayerTarget() {
        return this.requirePlayerTarget;
    }

    private static /* synthetic */ void lambda$process$0(CommandSender s, String c) {
        Bukkit.dispatchCommand((CommandSender)s, (String)c);
    }

    private class DelayedCommand
    implements Runnable {
        private final CommandSender sender;
        private final Player target;

        DelayedCommand(CommandSender sender, Player target) {
            this.sender = sender;
            this.target = target;
        }

        @Override
        public void run() {
            Object actualSender = ExternalCommandSpell.this.executeAsTargetInstead ? this.target : (ExternalCommandSpell.this.executeOnConsoleInstead ? Bukkit.getConsoleSender() : this.sender);
            if (actualSender == null) {
                return;
            }
            boolean opped = false;
            if (actualSender instanceof Player) {
                if (ExternalCommandSpell.this.temporaryPermissions != null) {
                    for (String perm : ExternalCommandSpell.this.temporaryPermissions) {
                        if (actualSender.hasPermission(perm)) continue;
                        actualSender.addAttachment((Plugin)MagicSpells.plugin, perm, true, 5);
                    }
                }
                if (ExternalCommandSpell.this.temporaryOp && !actualSender.isOp()) {
                    opped = true;
                    actualSender.setOp(true);
                }
            }
            try {
                Conversation convo = null;
                if (this.sender instanceof Player) {
                    if (ExternalCommandSpell.this.blockChatOutput && messageBlocker != null) {
                        messageBlocker.addPlayer((Player)this.sender);
                    } else if (ExternalCommandSpell.this.convoFac != null) {
                        convo = ExternalCommandSpell.this.convoFac.buildConversation((Conversable)((Player)this.sender));
                        convo.begin();
                    }
                }
                for (String comm : ExternalCommandSpell.this.commandToExecuteLater) {
                    if (comm == null || comm.isEmpty()) continue;
                    if (this.sender != null) {
                        comm = comm.replace("%a", this.sender.getName());
                    }
                    if (this.target != null) {
                        comm = comm.replace("%t", this.target.getName());
                    }
                    Bukkit.dispatchCommand((CommandSender)actualSender, (String)comm);
                }
                if (ExternalCommandSpell.this.blockChatOutput && messageBlocker != null && this.sender instanceof Player) {
                    messageBlocker.removePlayer((Player)this.sender);
                } else if (convo != null) {
                    convo.abandon();
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            if (opped) {
                actualSender.setOp(false);
            }
            if (this.sender == null) {
                return;
            }
            if (this.sender instanceof Player) {
                ExternalCommandSpell.this.playSpellEffects(EffectPosition.DISABLED, (Entity)((Player)this.sender));
            } else if (this.sender instanceof BlockCommandSender) {
                ExternalCommandSpell.this.playSpellEffects(EffectPosition.DISABLED, ((BlockCommandSender)this.sender).getBlock().getLocation());
            }
        }
    }
}

