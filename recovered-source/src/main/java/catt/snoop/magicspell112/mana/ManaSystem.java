/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.mana.ManaBar;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import catt.snoop.magicspell112.mana.ManaHandler;
import catt.snoop.magicspell112.mana.ManaRank;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ManaSystem
extends ManaHandler {
    private final String defaultBarPrefix;
    private final char defaultSymbol;
    private final int defaultBarSize;
    private final ChatColor defaultBarColorFull;
    private final ChatColor defaultBarColorEmpty;
    private final int defaultMaxMana;
    private final int defaultStartingMana;
    private final int defaultRegenAmount;
    private final boolean defaultRegenWithPercent;
    private final int defaultRegenInterval;
    private final boolean showManaOnUse;
    private final boolean showManaOnRegen;
    private final boolean showManaOnHungerBar;
    private final boolean showManaOnActionBar;
    private final boolean showManaOnExperienceBar;
    private List<String> modifierList;
    private ModifierSet modifiers;
    private final ManaRank defaultRank;
    private final List<ManaRank> ranks;
    private final Map<UUID, ManaBar> manaBars;
    private final Set<Regenerator> regenerators;

    public ManaSystem(MagicConfig config) {
        String path = "mana.";
        this.defaultBarPrefix = config.getString(path + "default-prefix", "Mana:");
        this.defaultSymbol = config.getString(path + "default-symbol", "=").charAt(0);
        this.defaultBarSize = config.getInt(path + "default-size", 35);
        this.defaultBarColorFull = ChatColor.getByChar((String)config.getString(path + "default-color-full", ChatColor.GREEN.getChar() + ""));
        this.defaultBarColorEmpty = ChatColor.getByChar((String)config.getString(path + "default-color-empty", ChatColor.BLACK.getChar() + ""));
        this.defaultMaxMana = config.getInt(path + "default-max-mana", 100);
        this.defaultStartingMana = config.getInt(path + "default-starting-mana", this.defaultMaxMana);
        this.defaultRegenAmount = config.getInt(path + "default-regen-amount", 5);
        this.defaultRegenWithPercent = config.getBoolean(path + "default-regen-with-percent", false);
        this.defaultRegenInterval = config.getInt(path + "default-regen-interval", 20);
        this.showManaOnUse = config.getBoolean(path + "show-mana-on-use", false);
        this.showManaOnRegen = config.getBoolean(path + "show-mana-on-regen", false);
        this.showManaOnHungerBar = config.getBoolean(path + "show-mana-on-hunger-bar", false);
        this.showManaOnActionBar = config.getBoolean(path + "show-mana-on-action-bar", false);
        this.showManaOnExperienceBar = config.getBoolean(path + "show-mana-on-experience-bar", true);
        this.modifierList = config.getStringList(path + "modifiers", null);
        this.defaultRank = new ManaRank("default", this.defaultBarPrefix, this.defaultSymbol, this.defaultBarSize, this.defaultMaxMana, this.defaultStartingMana, this.defaultRegenAmount, this.defaultRegenWithPercent, this.defaultRegenInterval, this.defaultBarColorFull, this.defaultBarColorEmpty);
        this.regenerators = new HashSet<Regenerator>();
        this.ranks = new ArrayList<ManaRank>();
        this.manaBars = new HashMap<UUID, ManaBar>();
        Set<String> rankKeys = config.getKeys("mana.ranks");
        if (rankKeys != null) {
            for (String key : rankKeys) {
                String keyPath = "mana.ranks." + key + ".";
                ManaRank r = new ManaRank();
                r.setName(key);
                r.setPrefix(config.getString(keyPath + "prefix", this.defaultBarPrefix));
                r.setSymbol(config.getString(keyPath + "symbol", this.defaultSymbol + "").charAt(0));
                r.setBarSize(config.getInt(keyPath + "size", this.defaultBarSize));
                r.setMaxMana(config.getInt(keyPath + "max-mana", this.defaultMaxMana));
                r.setStartingMana(config.getInt(keyPath + "starting-mana", this.defaultStartingMana));
                r.setRegenAmount(config.getInt(keyPath + "regen-amount", this.defaultRegenAmount));
                r.setRegenWithPercent(config.getBoolean(keyPath + "regen-with-percent", this.defaultRegenWithPercent));
                r.setRegenInterval(config.getInt(keyPath + "regen-interval", this.defaultRegenAmount));
                r.setColorFull(ChatColor.getByChar((String)config.getString(keyPath + "color-full", this.defaultBarColorFull.getChar() + "")));
                r.setColorEmpty(ChatColor.getByChar((String)config.getString(keyPath + "color-empty", this.defaultBarColorEmpty.getChar() + "")));
                this.regenerators.add(new Regenerator(r, r.getRegenInterval()));
                this.ranks.add(r);
            }
        }
        this.regenerators.add(new Regenerator(this.defaultRank, this.defaultRegenInterval));
    }

    @Override
    public void initialize() {
        if (this.modifierList != null && !this.modifierList.isEmpty()) {
            MagicSpells.debug(2, "Adding mana modifiers");
            this.modifiers = new ModifierSet(this.modifierList);
            this.modifierList = null;
        }
    }

    private ManaBar getManaBar(Player player) {
        ManaBar bar = this.manaBars.get(player.getUniqueId());
        if (bar == null) {
            ManaRank rank = this.getRank(player);
            bar = new ManaBar(player, rank);
            MagicSpells.debug(1, "Creating mana bar for player " + player.getName() + " with rank " + rank.getName());
            this.manaBars.put(player.getUniqueId(), bar);
        }
        return bar;
    }

    @Override
    public void createManaBar(Player player) {
        ManaRank rank;
        boolean update = this.manaBars.containsKey(player.getUniqueId());
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return;
        }
        if (update && (rank = this.getRank(player)) != bar.getManaRank()) {
            MagicSpells.debug(1, "Updating mana bar for player " + player.getName() + " with rank " + rank.getName());
            bar.setRank(rank);
        }
        MagicSpells.scheduleDelayedTask(() -> this.showMana(player), 11);
    }

    @Override
    public boolean updateManaRankIfNecessary(Player player) {
        if (this.manaBars.containsKey(player.getUniqueId())) {
            ManaBar bar = this.getManaBar(player);
            ManaRank rank = this.getRank(player);
            if (bar.getManaRank() != rank) {
                bar.setRank(rank);
                return true;
            }
        } else {
            this.getManaBar(player);
        }
        return false;
    }

    private ManaRank getRank(Player player) {
        MagicSpells.debug(3, "Fetching mana rank for player " + player.getName() + "...");
        for (ManaRank rank : this.ranks) {
            MagicSpells.debug(3, "    checking rank " + rank.getName());
            if (!player.hasPermission("magicspells.rank." + rank.getName())) continue;
            MagicSpells.debug(3, "    rank found");
            return rank;
        }
        MagicSpells.debug(3, "    no rank found");
        return this.defaultRank;
    }

    @Override
    public int getMaxMana(Player player) {
        ManaBar bar = this.getManaBar(player);
        if (bar != null) {
            return bar.getMaxMana();
        }
        return 0;
    }

    @Override
    public void setMaxMana(Player player, int amount) {
        ManaBar bar = this.getManaBar(player);
        if (bar != null) {
            bar.setMaxMana(amount);
        }
    }

    @Override
    public int getRegenAmount(Player player) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return 0;
        }
        return bar.getRegenAmount();
    }

    @Override
    public void setRegenAmount(Player player, int amount) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return;
        }
        bar.setRegenAmount(amount);
    }

    @Override
    public int getMana(Player player) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return 0;
        }
        return bar.getMana();
    }

    @Override
    public boolean hasMana(Player player, int amount) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return false;
        }
        return bar.has(amount);
    }

    @Override
    public boolean addMana(Player player, int amount, ManaChangeReason reason) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return false;
        }
        boolean r = bar.changeMana(amount, reason);
        if (r) {
            this.showMana(player, this.showManaOnUse);
        }
        return r;
    }

    @Override
    public boolean removeMana(Player player, int amount, ManaChangeReason reason) {
        return this.addMana(player, -amount, reason);
    }

    @Override
    public boolean setMana(Player player, int amount, ManaChangeReason reason) {
        ManaBar bar = this.getManaBar(player);
        if (bar == null) {
            return false;
        }
        boolean r = bar.setMana(amount, reason);
        if (r) {
            this.showMana(player, this.showManaOnUse);
        }
        return r;
    }

    @Override
    public void showMana(Player player, boolean showInChat) {
        ManaBar bar = this.getManaBar(player);
        if (showInChat) {
            this.showManaInChat(player, bar);
        }
        if (this.showManaOnHungerBar) {
            this.showManaOnHungerBar(player, bar);
        }
        if (this.showManaOnActionBar) {
            this.showManaOnActionBar(player, bar);
        }
        if (this.showManaOnExperienceBar) {
            this.showManaOnExperienceBar(player, bar);
        }
    }

    @Override
    public ModifierSet getModifiers() {
        return this.modifiers;
    }

    private String getManaMessage(ManaBar bar) {
        int i;
        int segments = (int)((double)bar.getMana() / (double)bar.getMaxMana() * (double)bar.getManaRank().getBarSize());
        StringBuilder text = new StringBuilder(MagicSpells.getTextColor() + bar.getPrefix() + MagicSpells.getTextColor() + " {" + bar.getColorFull());
        for (i = 0; i < segments; ++i) {
            text.append(bar.getManaRank().getSymbol());
        }
        text.append(bar.getColorEmpty());
        while (i < bar.getManaRank().getBarSize()) {
            text.append(bar.getManaRank().getSymbol());
            ++i;
        }
        text.append(MagicSpells.getTextColor()).append("} [").append(bar.getMana()).append('/').append(bar.getMaxMana()).append(']');
        return text.toString();
    }

    private void showManaInChat(Player player, ManaBar bar) {
        player.sendMessage(this.getManaMessage(bar));
    }

    private void showManaOnHungerBar(Player player, ManaBar bar) {
        player.setFoodLevel(Math.round((float)bar.getMana() / (float)bar.getMaxMana() * 20.0f));
        player.setSaturation(20.0f);
    }

    private void showManaOnActionBar(Player player, ManaBar bar) {
        MagicSpells.getVolatileCodeHandler().sendActionBarMessage(player, this.getManaMessage(bar));
    }

    private void showManaOnExperienceBar(Player player, ManaBar bar) {
        MagicSpells.getExpBarManager().update(player, bar.getMana(), (float)bar.getMana() / (float)bar.getMaxMana());
    }

    public boolean usingHungerBar() {
        return this.showManaOnHungerBar;
    }

    public boolean usingActionBar() {
        return this.showManaOnActionBar;
    }

    public boolean usingExperienceBar() {
        return this.showManaOnExperienceBar;
    }

    @Override
    public void turnOff() {
        this.ranks.clear();
        this.manaBars.clear();
        for (Regenerator regenerator : this.regenerators) {
            MagicSpells.cancelTask(regenerator.taskId);
        }
        this.regenerators.clear();
    }

    private class Regenerator
    implements Runnable {
        private final ManaRank rank;
        private final int taskId;

        Regenerator(ManaRank rank, int regenInterval) {
            this.rank = rank;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, regenInterval, regenInterval);
        }

        @Override
        public void run() {
            for (ManaBar bar : ManaSystem.this.manaBars.values()) {
                Player p;
                boolean r;
                if (!bar.getManaRank().equals(this.rank) || !(r = bar.regenerate()) || (p = bar.getPlayer()) == null) continue;
                ManaSystem.this.showMana(p, ManaSystem.this.showManaOnRegen);
            }
        }
    }
}

