/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.handlers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.util.IntMap;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class MagicXpHandler
implements Listener {
    private final MagicSpells plugin;
    private final Map<String, String> schools = new HashMap<String, String>();
    private final Map<String, IntMap<String>> xp = new HashMap<String, IntMap<String>>();
    private final Map<String, String> currentWorld = new HashMap<String, String>();
    private final Map<String, List<Spell>> spellSchoolRequirements = new HashMap<String, List<Spell>>();
    private final Set<String> dirty = new HashSet<String>();
    private final boolean autoLearn;
    private final String strXpHeader;
    private final String strNoXp;

    public MagicXpHandler(MagicSpells plugin, MagicConfig config) {
        this.plugin = plugin;
        Set<String> keys2 = config.getKeys("general.magic-schools");
        if (keys2 != null) {
            for (String school : keys2) {
                String name = config.getString("general.magic-schools." + school, null);
                if (name == null) continue;
                this.schools.put(school.toLowerCase(), name);
            }
        }
        this.autoLearn = config.getBoolean("general.magic-xp-auto-learn", false);
        this.strXpHeader = config.getString("general.str-xp-header", null);
        this.strNoXp = config.getString("general.str-no-xp", null);
        for (Spell spell : MagicSpells.spells()) {
            Map<String, Integer> xpRequired = spell.getXpRequired();
            if (xpRequired == null) continue;
            for (String school : xpRequired.keySet()) {
                List list = this.spellSchoolRequirements.computeIfAbsent(school.toLowerCase(), s -> new ArrayList());
                list.add(spell);
            }
        }
        Util.forEachPlayerOnline(this::load);
        MagicSpells.scheduleRepeatingTask(this::saveAll, 1200, 1200);
        MagicSpells.registerEvents(this);
    }

    public void showXpInfo(Player player) {
        MagicSpells.sendMessage(this.strXpHeader, (LivingEntity)player, MagicSpells.NULL_ARGS);
        IntMap<String> playerXp = this.xp.get(player.getName());
        if (playerXp == null || playerXp.isEmpty()) {
            MagicSpells.sendMessage(this.strNoXp, (LivingEntity)player, MagicSpells.NULL_ARGS);
            return;
        }
        for (String school : playerXp.keySet()) {
            String schoolName = this.schools.get(school);
            if (schoolName == null) continue;
            String amt = NumberFormat.getInstance().format(playerXp.get(school));
            MagicSpells.sendMessage(schoolName + ": " + amt, (LivingEntity)player, MagicSpells.NULL_ARGS);
        }
    }

    public int getXp(Player player, String school) {
        IntMap<String> playerXp = this.xp.get(player.getName());
        if (playerXp != null) {
            return playerXp.get(school.toLowerCase());
        }
        return 0;
    }

    @EventHandler
    public void onCast(SpellCastedEvent event) {
        if (event.getPostCastAction() == Spell.PostCastAction.ALREADY_HANDLED) {
            return;
        }
        if (event.getSpellCastState() != Spell.SpellCastState.NORMAL) {
            return;
        }
        Map<String, Integer> xpGranted = event.getSpell().getXpGranted();
        if (xpGranted == null) {
            return;
        }
        IntMap playerXp = this.xp.computeIfAbsent(event.getCaster().getName(), s -> new IntMap());
        for (String school : xpGranted.keySet()) {
            playerXp.increment(school.toLowerCase(), xpGranted.get(school));
        }
        this.dirty.add(event.getCaster().getName());
        if (!this.autoLearn) {
            return;
        }
        LivingEntity caster = event.getCaster();
        if (!(caster instanceof Player)) {
            return;
        }
        Player player = (Player)caster;
        Spell castedSpell = event.getSpell();
        MagicSpells.scheduleDelayedTask(() -> {
            HashSet<Spell> toCheck = new HashSet<Spell>();
            for (String school : xpGranted.keySet()) {
                List<Spell> list = this.spellSchoolRequirements.get(school.toLowerCase());
                if (list == null) continue;
                toCheck.addAll(list);
            }
            if (toCheck.isEmpty()) {
                return;
            }
            boolean learned = false;
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            for (Spell spell : toCheck) {
                if (spellbook.hasSpell(spell, false) || !spellbook.canLearn(spell)) continue;
                SpellLearnEvent evt = new SpellLearnEvent(spell, player, SpellLearnEvent.LearnSource.MAGIC_XP, castedSpell);
                EventUtil.call(evt);
                if (evt.isCancelled()) continue;
                spellbook.addSpell(spell);
                MagicSpells.sendMessage(spell.getStrXpLearned(), (LivingEntity)player, MagicSpells.NULL_ARGS);
                learned = true;
            }
            if (learned) {
                spellbook.save();
            }
        }, 1);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.currentWorld.put(event.getPlayer().getName(), event.getPlayer().getWorld().getName());
        this.dirty.remove(event.getPlayer().getName());
        this.load(event.getPlayer());
    }

    @EventHandler
    public void onChangeWorld(PlayerChangedWorldEvent event) {
        if (!MagicSpells.arePlayerSpellsSeparatedPerWorld()) {
            return;
        }
        Player player = event.getPlayer();
        String playerName = player.getName();
        if (this.dirty.contains(playerName)) {
            this.save(player);
        }
        this.currentWorld.put(playerName, player.getWorld().getName());
        this.load(player);
        this.dirty.remove(playerName);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String playerName = player.getName();
        if (this.dirty.contains(playerName)) {
            this.save(player);
        }
        this.xp.remove(playerName);
        this.dirty.remove(playerName);
        this.currentWorld.remove(playerName);
    }

    public void load(Player player) {
        File file2;
        String uuid;
        File file;
        File folder = new File(this.plugin.getDataFolder(), "xp");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        if (MagicSpells.arePlayerSpellsSeparatedPerWorld()) {
            String world = this.currentWorld.get(player.getName());
            if (world == null) {
                world = player.getWorld().getName();
            }
            if (!(folder = new File(folder, world)).exists()) {
                folder.mkdirs();
            }
        }
        if (!(file = new File(folder, (uuid = Util.getUniqueId(player)) + ".txt")).exists() && (file2 = new File(folder, player.getName().toLowerCase())).exists()) {
            file2.renameTo(file);
        }
        if (!file.exists()) {
            return;
        }
        YamlConfiguration conf = new YamlConfiguration();
        try {
            conf.load(file);
            IntMap<String> playerXp = new IntMap<String>();
            for (String school : conf.getKeys(false)) {
                playerXp.put(school.toLowerCase(), conf.getInt(school, 0));
            }
            this.xp.put(player.getName(), playerXp);
        }
        catch (Exception e) {
            MagicSpells.error("Error while loading player XP for player " + player.getName());
            MagicSpells.handleException(e);
        }
    }

    public void saveAll() {
        for (String playerName : this.dirty) {
            Player player = PlayerNameUtils.getPlayerExact(playerName);
            if (player == null) continue;
            this.save(player);
        }
        this.dirty.clear();
    }

    public void save(Player player) {
        File file;
        File folder;
        String world = this.currentWorld.get(player.getName());
        if (world == null) {
            world = player.getWorld().getName();
        }
        if (!(folder = new File(this.plugin.getDataFolder(), "xp")).exists()) {
            folder.mkdirs();
        }
        if (MagicSpells.arePlayerSpellsSeparatedPerWorld()) {
            if (world == null) {
                return;
            }
            if (!(folder = new File(folder, world)).exists()) {
                folder.mkdirs();
            }
        }
        if ((file = new File(folder, Util.getUniqueId(player) + ".txt")).exists()) {
            file.delete();
        }
        YamlConfiguration conf = new YamlConfiguration();
        IntMap<String> playerXp = this.xp.get(player.getName());
        if (playerXp != null) {
            for (String school : playerXp.keySet()) {
                conf.set(school.toLowerCase(), (Object)playerXp.get(school));
            }
        }
        try {
            conf.save(file);
        }
        catch (Exception e) {
            MagicSpells.error("Error while saving player XP for player " + player);
            MagicSpells.handleException(e);
        }
    }
}

