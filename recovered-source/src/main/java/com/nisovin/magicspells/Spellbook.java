/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.permissions.Permissible
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellSelectionChangedEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.MagicXpHandler;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class Spellbook {
    private final MagicSpells plugin;
    private Player player;
    private String playerName;
    private final String uniqueId;
    private final TreeSet<Spell> allSpells = new TreeSet<Spell>(){
        private static final long serialVersionUID = 1L;

        @Override
        public boolean remove(Object o) {
            boolean ret = super.remove(o);
            if (o instanceof Spell) {
                Spell s = (Spell)o;
                s.unloadPlayerEffectTracker(Spellbook.this.player);
            }
            return ret;
        }

        @Override
        public boolean add(Spell s) {
            boolean ret = super.add(s);
            s.initializePlayerEffectTracker(Spellbook.this.player);
            return ret;
        }

        @Override
        public void clear() {
            for (Spell s : this) {
                s.unloadPlayerEffectTracker(Spellbook.this.player);
            }
            super.clear();
        }
    };
    private final Map<CastItem, List<Spell>> itemSpells = new HashMap<CastItem, List<Spell>>();
    private final Map<CastItem, Integer> activeSpells = new HashMap<CastItem, Integer>();
    private final Map<Spell, Set<CastItem>> customBindings = new HashMap<Spell, Set<CastItem>>();
    private final Map<Plugin, Set<Spell>> temporarySpells = new HashMap<Plugin, Set<Spell>>();
    private final Set<String> cantLearn = new HashSet<String>();

    public Spellbook(Player player, MagicSpells plugin) {
        this.plugin = plugin;
        this.player = player;
        this.playerName = player.getName();
        this.uniqueId = Util.getUniqueId(player);
        MagicSpells.debug(1, "Loading player spell list: " + this.playerName);
        this.load();
    }

    public void destroy() {
        this.allSpells.clear();
        this.itemSpells.clear();
        this.activeSpells.clear();
        this.customBindings.clear();
        this.temporarySpells.clear();
        this.cantLearn.clear();
        this.player = null;
        this.playerName = null;
    }

    public void load() {
        this.load(this.player.getWorld());
    }

    public void load(World playerWorld) {
        this.loadFromFile(playerWorld);
        if (this.plugin.ignoreGrantPerms && this.plugin.ignoreGrantPermsFakeValue || this.player.isOp() && this.plugin.opsHaveAllSpells) {
            MagicSpells.debug(2, "  Op, granting all spells...");
            for (Spell spell : MagicSpells.getSpellsOrdered()) {
                if (spell.isHelperSpell() || this.allSpells.contains(spell)) continue;
                this.addSpell(spell);
            }
        }
        if (!this.plugin.ignoreGrantPerms) {
            this.addGrantedSpells();
        }
        for (CastItem i : this.itemSpells.keySet()) {
            List<Spell> spells = this.itemSpells.get(i);
            if (spells.size() == 1 && !this.plugin.allowCycleToNoSpell) {
                this.activeSpells.put(i, 0);
                continue;
            }
            Collections.sort(spells);
        }
    }

    private void loadFromFile(World playerWorld) {
        try {
            File file;
            MagicSpells.debug(2, "  Loading spells from player file...");
            if (this.plugin.separatePlayerSpellsPerWorld) {
                File file2;
                File folder = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.player.getWorld().getName());
                if (!folder.exists()) {
                    folder.mkdir();
                }
                if (!(file = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + playerWorld.getName() + File.separator + this.uniqueId + ".txt")).exists() && (file2 = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + playerWorld.getName() + File.separator + this.playerName.toLowerCase() + ".txt")).exists()) {
                    file2.renameTo(file);
                }
            } else {
                File file2;
                file = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.uniqueId + ".txt");
                if (!file.exists() && (file2 = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.playerName.toLowerCase() + ".txt")).exists()) {
                    file2.renameTo(file);
                }
            }
            if (!file.exists()) {
                return;
            }
            Scanner scanner = new Scanner(file, "UTF-8");
            while (scanner.hasNext()) {
                String[] s;
                String line = scanner.nextLine();
                if (line.isEmpty()) continue;
                if (!line.contains(":")) {
                    Spell spell = MagicSpells.getSpellByInternalName(line);
                    if (spell == null) continue;
                    this.addSpell(spell);
                    continue;
                }
                String[] data = line.split(":", 2);
                Spell spell = MagicSpells.getSpellByInternalName(data[0]);
                if (spell == null) continue;
                ArrayList<CastItem> items = new ArrayList<CastItem>();
                for (String value : s = data[1].split("(?=(?:(?:[^\"]*\"){2})*[^\"]*$)(?![^{]*})(?![^\\[]*\\])\\|+")) {
                    try {
                        CastItem castItem = new CastItem(value);
                        items.add(castItem);
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                this.addSpell(spell, items.toArray(new CastItem[0]));
            }
            scanner.close();
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
        }
    }

    public void addGrantedSpells() {
        MagicSpells.debug(2, "  Adding granted spells...");
        boolean added = false;
        for (Spell spell : MagicSpells.getSpellsOrdered()) {
            MagicSpells.debug(3, "    Checking spell " + spell.getInternalName() + "...");
            if (spell.isHelperSpell() || this.hasSpell(spell, false) || !spell.isAlwaysGranted() && !Perm.GRANT.has((Permissible)this.player, spell)) continue;
            this.addSpell(spell);
            added = true;
        }
        if (added) {
            this.save();
        }
    }

    public boolean canLearn(Spell spell) {
        MagicXpHandler handler;
        if (spell.isHelperSpell()) {
            MagicSpells.debug("Cannot learn " + spell.getName() + " because it is a helper spell");
            return false;
        }
        if (this.cantLearn.contains(spell.getInternalName().toLowerCase())) {
            MagicSpells.debug("Cannot learn " + spell.getName() + " because another spell precludes it.");
            return false;
        }
        if (spell.prerequisites != null) {
            for (String spellName : spell.prerequisites) {
                Spell sp = MagicSpells.getSpellByInternalName(spellName);
                if (sp != null && this.hasSpell(sp)) continue;
                MagicSpells.debug("Cannot learn " + spell.getName() + " because the prerequisite of " + spellName + " has not been satisfied");
                return false;
            }
        }
        if (spell.xpRequired != null && (handler = MagicSpells.getMagicXpHandler()) != null) {
            for (String school : spell.xpRequired.keySet()) {
                if (handler.getXp(this.player, school) >= spell.xpRequired.get(school)) continue;
                MagicSpells.debug("Cannot learn " + spell.getName() + " because the target does not have enough magic xp");
                return false;
            }
        }
        MagicSpells.debug("Checking learn permissions for " + this.player.getName());
        return Perm.LEARN.has((Permissible)this.player, spell);
    }

    public boolean canCast(Spell spell) {
        if (spell.isHelperSpell()) {
            return true;
        }
        return this.plugin.ignoreCastPerms || Perm.CAST.has((Permissible)this.player, spell);
    }

    public boolean canTeach(Spell spell) {
        if (spell.isHelperSpell()) {
            return true;
        }
        return !Perm.TEACH.has((Permissible)this.player, spell);
    }

    public boolean hasAdvancedPerm(String spell) {
        return this.player.hasPermission(Perm.ADVANCED.getNode() + spell);
    }

    public Spell getSpellByName(String spellName) {
        Spell spell = MagicSpells.getSpellByInGameName(spellName);
        if (spell != null && this.hasSpell(spell)) {
            return spell;
        }
        return null;
    }

    public Set<Spell> getSpells() {
        return this.allSpells;
    }

    public Map<CastItem, List<Spell>> getItemSpells() {
        return this.itemSpells;
    }

    protected CastItem getCastItemForCycling(ItemStack item) {
        CastItem castItem = item != null ? new CastItem(item) : new CastItem(new ItemStack(Material.AIR));
        List<Spell> spells = this.itemSpells.get(castItem);
        if (spells != null && (spells.size() > 1 || spells.size() == 1 && this.plugin.allowCycleToNoSpell)) {
            return castItem;
        }
        return null;
    }

    public Spell nextSpell(ItemStack item) {
        CastItem castItem = this.getCastItemForCycling(item);
        if (castItem != null) {
            return this.nextSpell(castItem);
        }
        return null;
    }

    protected Spell nextSpell(CastItem castItem) {
        Integer i = this.activeSpells.get(castItem);
        if (i == null) {
            return null;
        }
        List<Spell> spells = this.itemSpells.get(castItem);
        if (!(spells.size() > 1 || i.equals(-1) || this.plugin.allowCycleToNoSpell || this.plugin.alwaysShowMessageOnCycle)) {
            return null;
        }
        int count = 0;
        while (count++ < spells.size()) {
            Integer n = i;
            Integer n2 = i = Integer.valueOf(i + 1);
            if (i >= spells.size()) {
                if (this.plugin.allowCycleToNoSpell) {
                    this.activeSpells.put(castItem, -1);
                    EventUtil.call(new SpellSelectionChangedEvent(null, this.player, castItem, this));
                    MagicSpells.sendMessage(this.plugin.strSpellChangeEmpty, (LivingEntity)this.player, MagicSpells.NULL_ARGS);
                    return null;
                }
                i = 0;
            }
            if (this.plugin.onlyCycleToCastableSpells && !this.canCast(spells.get(i))) continue;
            this.activeSpells.put(castItem, i);
            EventUtil.call(new SpellSelectionChangedEvent(spells.get(i), this.player, castItem, this));
            return spells.get(i);
        }
        return null;
    }

    public Spell prevSpell(ItemStack item) {
        CastItem castItem = this.getCastItemForCycling(item);
        if (castItem != null) {
            return this.prevSpell(castItem);
        }
        return null;
    }

    protected Spell prevSpell(CastItem castItem) {
        Integer i = this.activeSpells.get(castItem);
        if (i == null) {
            return null;
        }
        List<Spell> spells = this.itemSpells.get(castItem);
        if (spells.size() > 1 || i.equals(-1) || this.plugin.allowCycleToNoSpell) {
            int count = 0;
            while (count++ < spells.size()) {
                Integer n = i;
                Integer n2 = i = Integer.valueOf(i - 1);
                if (i < 0) {
                    if (this.plugin.allowCycleToNoSpell && i == -1) {
                        this.activeSpells.put(castItem, -1);
                        EventUtil.call(new SpellSelectionChangedEvent(null, this.player, castItem, this));
                        MagicSpells.sendMessage(this.plugin.strSpellChangeEmpty, (LivingEntity)this.player, MagicSpells.NULL_ARGS);
                        return null;
                    }
                    i = spells.size() - 1;
                }
                if (this.plugin.onlyCycleToCastableSpells && !this.canCast(spells.get(i))) continue;
                this.activeSpells.put(castItem, i);
                EventUtil.call(new SpellSelectionChangedEvent(spells.get(i), this.player, castItem, this));
                return spells.get(i);
            }
            return null;
        }
        return null;
    }

    public Spell getActiveSpell(ItemStack item) {
        CastItem castItem = new CastItem(item);
        return this.getActiveSpell(castItem);
    }

    public Spell getActiveSpell(CastItem castItem) {
        Integer i = this.activeSpells.get(castItem);
        if (i != null && i != -1) {
            return this.itemSpells.get(castItem).get(i);
        }
        return null;
    }

    public boolean hasSpell(Spell spell) {
        return this.hasSpell(spell, true);
    }

    public boolean hasSpell(Spell spell, boolean checkGranted) {
        if (this.plugin.ignoreGrantPerms && this.plugin.ignoreGrantPermsFakeValue) {
            return true;
        }
        boolean has = this.allSpells.contains(spell);
        if (has) {
            return true;
        }
        if (checkGranted && !this.plugin.ignoreGrantPerms && Perm.GRANT.has((Permissible)this.player, spell)) {
            MagicSpells.debug(2, "Adding granted spell for " + this.player.getName() + ": " + spell.getName());
            this.addSpell(spell);
            this.save();
            return true;
        }
        return MagicSpells.plugin.enableTempGrantPerms && Perm.TEMPGRANT.has((Permissible)this.player, spell);
    }

    public void addSpell(Spell spell) {
        this.addSpell(spell, null);
    }

    public void addSpell(Spell spell, CastItem[] castItems) {
        if (spell == null) {
            return;
        }
        MagicSpells.debug(3, "    Added spell: " + spell.getInternalName());
        this.allSpells.add(spell);
        if (spell.canCastWithItem()) {
            CastItem[] items = spell.getCastItems();
            if (castItems != null && castItems.length > 0) {
                items = castItems;
                HashSet set = new HashSet();
                CastItem[] castItemArray = items;
                int n = castItemArray.length;
                for (int i = 0; i < n; ++i) {
                    CastItem item = castItemArray[i];
                    if (item == null) continue;
                    set.add(item);
                }
                this.customBindings.put(spell, set);
            } else if (this.plugin.ignoreDefaultBindings) {
                return;
            }
            for (CastItem item : items) {
                MagicSpells.debug(3, "        Cast item: " + item + (castItems != null ? " (custom)" : " (default)"));
                if (item == null) continue;
                List<Spell> temp = this.itemSpells.get(item);
                if (temp != null) {
                    temp.add(spell);
                    continue;
                }
                temp = new ArrayList<Spell>();
                temp.add(spell);
                this.itemSpells.put(item, temp);
                this.activeSpells.put(item, this.plugin.allowCycleToNoSpell ? -1 : 0);
            }
        }
        if (spell.replaces != null) {
            for (String spellName : spell.replaces) {
                Spell sp = MagicSpells.getSpellByInternalName(spellName);
                if (sp == null) continue;
                MagicSpells.debug(3, "        Removing replaced spell: " + sp.getInternalName());
                this.removeSpell(sp);
            }
        }
        if (spell.precludes != null) {
            for (String s : spell.precludes) {
                this.cantLearn.add(s.toLowerCase());
            }
        }
    }

    public void removeSpell(Spell spell) {
        if (spell instanceof BuffSpell) {
            ((BuffSpell)spell).turnOff((LivingEntity)this.player);
        }
        CastItem[] items = spell.getCastItems();
        if (this.customBindings.containsKey(spell)) {
            items = this.customBindings.remove(spell).toArray(new CastItem[0]);
        }
        for (CastItem item : items) {
            List<Spell> temp;
            if (item == null || (temp = this.itemSpells.get(item)) == null) continue;
            temp.remove(spell);
            if (temp.isEmpty()) {
                this.itemSpells.remove(item);
                this.activeSpells.remove(item);
                continue;
            }
            this.activeSpells.put(item, -1);
        }
        this.allSpells.remove(spell);
    }

    private boolean isTemporary(Spell spell) {
        for (Set<Spell> temps : this.temporarySpells.values()) {
            if (!temps.contains(spell)) continue;
            return true;
        }
        return false;
    }

    public void addCastItem(Spell spell, CastItem castItem) {
        Set bindings = this.customBindings.computeIfAbsent(spell, s -> new HashSet());
        bindings.add(castItem);
        List<Spell> bindList = this.itemSpells.get(castItem);
        if (bindList == null) {
            bindList = new ArrayList<Spell>();
            this.itemSpells.put(castItem, bindList);
            this.activeSpells.put(castItem, this.plugin.allowCycleToNoSpell ? -1 : 0);
        }
        bindList.add(spell);
    }

    public boolean removeCastItem(Spell spell, CastItem castItem) {
        List<Spell> bindList;
        boolean removed = false;
        Set<CastItem> bindings = this.customBindings.get(spell);
        if (bindings != null) {
            removed = bindings.remove(castItem);
            if (bindings.isEmpty()) {
                bindings.add(new CastItem());
            }
        }
        if ((bindList = this.itemSpells.get(castItem)) != null) {
            boolean bl = removed = bindList.remove(spell) || removed;
            if (bindList.isEmpty()) {
                this.itemSpells.remove(castItem);
                this.activeSpells.remove(castItem);
            } else {
                this.activeSpells.put(castItem, -1);
            }
        }
        return removed;
    }

    public void removeAllSpells() {
        for (Spell spell : this.allSpells) {
            if (!(spell instanceof BuffSpell)) continue;
            ((BuffSpell)spell).turnOff((LivingEntity)this.player);
        }
        this.allSpells.clear();
        this.itemSpells.clear();
        this.activeSpells.clear();
        this.customBindings.clear();
    }

    public void reload() {
        MagicSpells.debug(1, "Reloading player spell list: " + this.playerName);
        this.removeAllSpells();
        this.load();
    }

    public void save() {
        try {
            OutputStreamWriter writer = this.getOutputStreamWriter();
            for (Spell spell : this.allSpells) {
                if (this.isTemporary(spell)) continue;
                writer.append(spell.getInternalName());
                if (this.customBindings.containsKey(spell)) {
                    Set<CastItem> items = this.customBindings.get(spell);
                    StringBuilder s = new StringBuilder();
                    for (CastItem item : items) {
                        s.append(s.length() == 0 ? "" : "|").append(item);
                    }
                    CastItem castItem = (CastItem)items.toArray()[0];
                    if (items.size() == 1 && castItem.getType() == null) {
                        writer.write("\n");
                        continue;
                    }
                    writer.append(":").append(s.toString());
                }
                writer.write("\n");
            }
            writer.flush();
            writer.close();
            MagicSpells.debug(2, "Saved spellbook file: " + this.playerName.toLowerCase());
        }
        catch (Exception e) {
            this.plugin.getServer().getLogger().severe("Error saving player spellbook: " + this.playerName);
            e.printStackTrace();
        }
    }

    @NotNull
    private OutputStreamWriter getOutputStreamWriter() throws FileNotFoundException {
        File file;
        if (this.plugin.separatePlayerSpellsPerWorld) {
            File oldFile;
            File folder = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.player.getWorld().getName());
            if (!folder.exists()) {
                folder.mkdirs();
            }
            if ((oldFile = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.player.getWorld().getName() + File.separator + this.playerName + ".txt")).exists()) {
                oldFile.delete();
            }
            file = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.player.getWorld().getName() + File.separator + this.uniqueId + ".txt");
        } else {
            File oldFile = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.playerName + ".txt");
            if (oldFile.exists()) {
                oldFile.delete();
            }
            file = new File(this.plugin.getDataFolder(), "spellbooks" + File.separator + this.uniqueId + ".txt");
        }
        return new OutputStreamWriter((OutputStream)new FileOutputStream(file, false), StandardCharsets.UTF_8);
    }

    public String toString() {
        return "Spellbook:[playerName=" + this.playerName + ",uniqueId=" + this.uniqueId + ",allSpells=" + this.allSpells + ",itemSpells=" + this.itemSpells + ",activeSpells=" + this.activeSpells + ",customBindings=" + this.customBindings + ",temporarySpells=" + this.temporarySpells + ",cantLearn=" + this.cantLearn + ']';
    }
}

