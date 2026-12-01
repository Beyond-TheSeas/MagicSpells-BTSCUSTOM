/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.conversations.Conversable
 *  org.bukkit.conversations.Conversation
 *  org.bukkit.conversations.ConversationFactory
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.ConfigReaderUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.prompt.ConversationContextUtil;
import org.bukkit.conversations.Conversable;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ConversationSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final ConversationFactory conversationFactory = ConfigReaderUtil.readConversationFactory(this.getConfigSection("conversation"));

    public ConversationSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null || targetInfo.getTarget() == null) {
                return this.noTarget(livingEntity);
            }
            this.conversate((LivingEntity)targetInfo.getTarget());
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.conversate(target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private void conversate(LivingEntity target) {
        if (target == null || !(target instanceof Player)) {
            return;
        }
        Conversation c = this.conversationFactory.buildConversation((Conversable)((Player)target));
        ConversationContextUtil.setconversable(c.getContext(), (Conversable)((Player)target));
        c.begin();
    }
}

