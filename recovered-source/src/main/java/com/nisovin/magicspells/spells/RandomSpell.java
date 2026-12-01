/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class RandomSpell
extends InstantSpell {
    private static final Random random = new Random();
    private List<String> rawOptions = this.getConfigStringList("spells", null);
    private RandomOptionSet options;
    private final boolean pseudoRandom = this.getConfigBoolean("pseudo-random", true);
    private final boolean checkIndividualCooldowns = this.getConfigBoolean("check-individual-cooldowns", true);
    private final boolean checkIndividualModifiers = this.getConfigBoolean("check-individual-modifiers", true);

    public RandomSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.options = new RandomOptionSet();
        for (String s : this.rawOptions) {
            String[] split = s.split(" ");
            Subspell spell = new Subspell(split[0]);
            int weight = 0;
            try {
                weight = Integer.parseInt(split[1]);
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            if (spell.process() && weight > 0) {
                this.options.add(new SpellOption(spell, weight));
                continue;
            }
            MagicSpells.error("Invalid spell option on RandomSpell '" + this.internalName + "': " + s);
        }
        this.rawOptions.clear();
        this.rawOptions = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            RandomOptionSet set = this.options;
            if (this.checkIndividualCooldowns || this.checkIndividualModifiers) {
                set = new RandomOptionSet();
                for (SpellOption o : this.options.randomOptionSetOptions) {
                    ModifierSet modifiers;
                    if (this.checkIndividualCooldowns && o.spell.getSpell().onCooldown(livingEntity) || this.checkIndividualModifiers && (modifiers = o.spell.getSpell().getModifiers()) != null && livingEntity instanceof Player && !modifiers.check(livingEntity)) continue;
                    set.add(o);
                }
            }
            if (!set.randomOptionSetOptions.isEmpty()) {
                Subspell spell = set.choose();
                if (spell != null) {
                    return spell.cast(livingEntity, power);
                }
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private class RandomOptionSet {
        private final List<SpellOption> randomOptionSetOptions = new ArrayList<SpellOption>();
        private int total = 0;

        private RandomOptionSet() {
        }

        private void add(SpellOption option) {
            this.randomOptionSetOptions.add(option);
            this.total += option.adjustedWeight;
        }

        private Subspell choose() {
            int r = random.nextInt(this.total);
            int x = 0;
            Subspell spell = null;
            for (SpellOption o : this.randomOptionSetOptions) {
                if (r < o.adjustedWeight + x && spell == null) {
                    spell = o.spell;
                    if (!RandomSpell.this.pseudoRandom) break;
                    o.adjustedWeight = 0;
                    continue;
                }
                x += o.adjustedWeight;
                if (!RandomSpell.this.pseudoRandom) continue;
                SpellOption spellOption = o;
                spellOption.adjustedWeight = spellOption.adjustedWeight + o.weight;
            }
            return spell;
        }
    }

    private static class SpellOption {
        private final Subspell spell;
        private final int weight;
        private int adjustedWeight;

        private SpellOption(Subspell spell, int weight) {
            this.spell = spell;
            this.weight = weight;
            this.adjustedWeight = weight;
        }
    }
}

