package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Server half of BTS|Visual2. Static displays remain client-only; mobile displays use marker anchors. */
public final class BtsVisualSender {
    private static final String CHANNEL = "BTS|Visual2";
    private static final int MAGIC = 0x42545632, VERSION = 2;
    private static final Map<UUID, Entry> ENTRIES = new HashMap<UUID, Entry>();
    private static final Map<UUID, CloudEntry> CLOUDS = new HashMap<UUID, CloudEntry>();
    private static boolean channelRegistered, tickerStarted;

    private BtsVisualSender() { }

    static Entity createDisplay(Location location, BtsDisplaySpec spec, boolean mobile) {
        if (location == null || location.getWorld() == null || spec == null) return null;
        ensureRunning();
        ArmorStand anchor = null;
        if (mobile) {
            anchor = location.getWorld().spawn(location, ArmorStand.class);
            anchor.setVisible(false); anchor.setMarker(true); anchor.setGravity(false); anchor.setSmall(true); anchor.setBasePlate(false); anchor.setArms(false); anchor.setSilent(true); anchor.setInvulnerable(true);
            anchor.addScoreboardTag("MS_ENTITY");
        }
        Entry entry = new Entry(UUID.randomUUID(), spec, location.clone(), anchor);
        ENTRIES.put(entry.id, entry); refresh(entry, true);
        if (spec.duration > 0) Bukkit.getScheduler().runTaskLater(MagicSpells.plugin, new Runnable() { public void run() { remove(entry.id); } }, spec.duration);
        for (BtsDisplaySpec.Delayed delayed : spec.delayed) scheduleUpdate(entry.id, delayed, 0);
        return anchor;
    }

    public static void sendDust(Location location, int count, float xSpread, float ySpread, float zSpread, Color color, Color endColor, float size, float speed, double radius, boolean transition) {
        if (location == null || location.getWorld() == null || color == null || count < 0 || size <= 0 || radius <= 0) return;
        ensureRunning();
        List<Player> viewers = new ArrayList<Player>();
        for (Player player : location.getWorld().getPlayers()) if (near(player, location, radius)) viewers.add(player);
        sendDust(location, count, xSpread, ySpread, zSpread, color, endColor, size, speed, viewers, transition);
    }

    public static void sendDust(Location location, int count, float xSpread, float ySpread, float zSpread, Color color, Color endColor, float size, float speed, List<Player> targetPlayers, boolean transition) {
        if (location == null || location.getWorld() == null || color == null || targetPlayers == null || count < 0 || size <= 0) return;
        ensureRunning();
        int limitedCount = Math.min(512, count);
        byte[] payload = particlePayload(location, limitedCount, xSpread, ySpread, zSpread, speed, color.asRGB(), endColor == null ? color.asRGB() : endColor.asRGB(), size, 20, transition);
        for (Player player : targetPlayers) {
            if (player == null || !player.isOnline()) continue;
            if (player.getListeningPluginChannels().contains(CHANNEL)) player.sendPluginMessage(MagicSpells.plugin, CHANNEL, payload);
            else fallbackDust(player, location, limitedCount, xSpread, ySpread, zSpread, speed, color);
        }
    }

    public static void registerDustCloud(AreaEffectCloud cloud, Color color, Color endColor, float size, boolean transition) {
        if (cloud == null || color == null || size <= 0) return;
        ensureRunning();
        CloudEntry entry = new CloudEntry(cloud, color.asRGB(), endColor == null ? color.asRGB() : endColor.asRGB(), size, transition);
        CLOUDS.put(cloud.getUniqueId(), entry);
        refresh(entry);
    }

    private static void scheduleUpdate(final UUID id, final BtsDisplaySpec.Delayed delayed, final int iteration) {
        Bukkit.getScheduler().runTaskLater(MagicSpells.plugin, new Runnable() { public void run() {
            Entry entry = ENTRIES.get(id); if (entry == null) return; entry.spec = merge(entry.spec, delayed.update); sendUpdate(entry);
            if (iteration + 1 < delayed.iterations) scheduleUpdate(id, delayed, iteration + 1);
        }}, delayed.delay + (long) delayed.interval * iteration);
    }

    private static BtsDisplaySpec merge(BtsDisplaySpec base, BtsDisplaySpec update) {
        update.duration = base.duration; return update;
    }

    private static void ensureRunning() {
        if (!channelRegistered) { Bukkit.getMessenger().registerOutgoingPluginChannel(MagicSpells.plugin, CHANNEL); channelRegistered = true; }
        if (!tickerStarted) { tickerStarted = true; Bukkit.getScheduler().runTaskTimer(MagicSpells.plugin, new Runnable() { public void run() { tick(); } }, 1L, 1L); }
    }

    private static void tick() {
        for (Iterator<Entry> iterator = ENTRIES.values().iterator(); iterator.hasNext();) {
            Entry entry = iterator.next();
            if (entry.anchor != null && !entry.anchor.isValid()) { sendRemove(entry); iterator.remove(); continue; }
            if (entry.anchor != null) { Location now = entry.anchor.getLocation(); if (!same(entry.location, now)) { entry.location = now; sendMove(entry); } }
            if (++entry.refreshTicks >= 10) { entry.refreshTicks = 0; refresh(entry, false); }
        }
        for (Iterator<CloudEntry> iterator = CLOUDS.values().iterator(); iterator.hasNext();) {
            CloudEntry entry = iterator.next();
            if (!entry.cloud.isValid()) { sendCloudRemove(entry); iterator.remove(); continue; }
            if (++entry.refreshTicks >= 10) { entry.refreshTicks = 0; refresh(entry); }
        }
    }

    static void remove(UUID id) { Entry entry = ENTRIES.remove(id); if (entry == null) return; sendRemove(entry); if (entry.anchor != null && entry.anchor.isValid()) entry.anchor.remove(); }

    private static void refresh(Entry entry, boolean resend) {
        Location location = entry.location; if (location == null || location.getWorld() == null) return;
        for (Player player : location.getWorld().getPlayers()) {
            boolean visible = near(player, location, entry.spec.viewRange);
            if (visible && (resend || entry.viewers.add(player.getUniqueId()))) player.sendPluginMessage(MagicSpells.plugin, CHANNEL, createPayload(entry));
            else if (!visible && entry.viewers.remove(player.getUniqueId())) player.sendPluginMessage(MagicSpells.plugin, CHANNEL, removePayload(entry.id));
        }
        for (Iterator<UUID> iterator=entry.viewers.iterator();iterator.hasNext();) if (Bukkit.getPlayer(iterator.next()) == null) iterator.remove();
    }

    private static void sendMove(Entry entry) { byte[] payload=movePayload(entry); for(UUID viewer:entry.viewers){Player player=Bukkit.getPlayer(viewer);if(player!=null)player.sendPluginMessage(MagicSpells.plugin,CHANNEL,payload);} }
    private static void sendUpdate(Entry entry) { byte[] payload=updatePayload(entry); for(UUID viewer:entry.viewers){Player player=Bukkit.getPlayer(viewer);if(player!=null)player.sendPluginMessage(MagicSpells.plugin,CHANNEL,payload);} }
    private static void sendRemove(Entry entry) { byte[] payload=removePayload(entry.id);for(UUID viewer:entry.viewers){Player player=Bukkit.getPlayer(viewer);if(player!=null)player.sendPluginMessage(MagicSpells.plugin,CHANNEL,payload);} }
    private static void refresh(CloudEntry entry) {
        Location location = entry.cloud.getLocation();
        for (Player player : location.getWorld().getPlayers()) {
            boolean visible = near(player, location, 64.0) && player.getListeningPluginChannels().contains(CHANNEL);
            if (visible && entry.viewers.add(player.getUniqueId())) player.sendPluginMessage(MagicSpells.plugin, CHANNEL, cloudPayload(entry));
            else if (!visible && entry.viewers.remove(player.getUniqueId()) && player.getListeningPluginChannels().contains(CHANNEL)) player.sendPluginMessage(MagicSpells.plugin, CHANNEL, cloudRemovePayload(entry.cloud.getUniqueId()));
        }
        for (Iterator<UUID> iterator=entry.viewers.iterator();iterator.hasNext();) {
            Player player=Bukkit.getPlayer(iterator.next());
            if (player==null) iterator.remove();
            else if (!near(player,location,64.0)) { if(player.getListeningPluginChannels().contains(CHANNEL))player.sendPluginMessage(MagicSpells.plugin,CHANNEL,cloudRemovePayload(entry.cloud.getUniqueId()));iterator.remove(); }
        }
    }
    private static void sendCloudRemove(CloudEntry entry) { byte[] payload=cloudRemovePayload(entry.cloud.getUniqueId());for(UUID viewer:entry.viewers){Player player=Bukkit.getPlayer(viewer);if(player!=null)player.sendPluginMessage(MagicSpells.plugin,CHANNEL,payload);} }
    private static void fallbackDust(Player player, Location location, int count, float x, float y, float z, float speed, Color color) {
        int iterations = Math.max(1, count);
        for (int i = 0; i < iterations; i++) {
            Location point = location.clone();
            if (count > 0) point.add((Math.random() * 2.0 - 1.0) * x, (Math.random() * 2.0 - 1.0) * y, (Math.random() * 2.0 - 1.0) * z);
            player.spawnParticle(org.bukkit.Particle.REDSTONE, point, 0, Math.max(0.001, color.getRed() / 255.0), color.getGreen() / 255.0, color.getBlue() / 255.0, speed);
        }
    }
    private static boolean near(Player player, Location location, double range) { return player.getWorld().equals(location.getWorld()) && player.getLocation().distanceSquared(location) <= range * range; }
    private static boolean same(Location one, Location two) { return one.getWorld().equals(two.getWorld()) && one.distanceSquared(two) < 0.000001 && one.getYaw()==two.getYaw() && one.getPitch()==two.getPitch(); }

    private static byte[] createPayload(Entry entry) { return payload(new Writer() { public void write(DataOutputStream out) throws IOException { out.writeByte(1); uuid(out,entry.id); out.writeByte(entry.spec.type); out.writeInt(entry.anchor==null?-1:entry.anchor.getEntityId()); location(out,entry.location); out.writeInt(entry.spec.duration); fields(out,entry.spec); }}); }
    private static byte[] updatePayload(Entry entry) { return payload(new Writer() { public void write(DataOutputStream out) throws IOException { out.writeByte(2);uuid(out,entry.id);out.writeInt(15);fields(out,entry.spec); }}); }
    private static byte[] movePayload(Entry entry) { return payload(new Writer() { public void write(DataOutputStream out) throws IOException { out.writeByte(3);uuid(out,entry.id);location(out,entry.location);out.writeByte(entry.spec.teleportDuration); }}); }
    private static byte[] removePayload(final UUID id) { return payload(new Writer() { public void write(DataOutputStream out) throws IOException { out.writeByte(4);uuid(out,id); }}); }
    private static byte[] particlePayload(final Location location,final int count,final float x,final float y,final float z,final float speed,final int start,final int end,final float size,final int duration,final boolean transition) { return payload(new Writer(){public void write(DataOutputStream out)throws IOException{out.writeByte(6);out.writeShort(count);out.writeDouble(location.getX());out.writeDouble(location.getY());out.writeDouble(location.getZ());out.writeFloat(x);out.writeFloat(y);out.writeFloat(z);out.writeFloat(speed);out.writeInt(start);out.writeInt(end);out.writeFloat(size);out.writeShort(duration);out.writeBoolean(transition);}}); }
    private static byte[] cloudPayload(final CloudEntry entry) { return payload(new Writer(){public void write(DataOutputStream out)throws IOException{out.writeByte(7);uuid(out,entry.cloud.getUniqueId());out.writeInt(entry.startColor);out.writeInt(entry.endColor);out.writeFloat(entry.size);out.writeBoolean(entry.transition);}}); }
    private static byte[] cloudRemovePayload(final UUID id) { return payload(new Writer(){public void write(DataOutputStream out)throws IOException{out.writeByte(8);uuid(out,id);}}); }
    private static byte[] payload(Writer writer) { try { ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);out.writeInt(MAGIC);out.writeByte(VERSION);out.writeShort(1);writer.write(out);out.close();return bytes.toByteArray(); } catch(IOException e){throw new IllegalStateException("Could not encode visual packet",e);} }
    private static void fields(DataOutputStream out,BtsDisplaySpec s)throws IOException { out.writeFloat((float)s.translation.x);out.writeFloat((float)s.translation.y);out.writeFloat((float)s.translation.z);quat(out,s.left);out.writeFloat((float)s.scale.x);out.writeFloat((float)s.scale.y);out.writeFloat((float)s.scale.z);quat(out,s.right);out.writeShort(s.interpolationDelay);out.writeShort(s.interpolationDuration);out.writeByte(s.teleportDuration);out.writeByte(s.billboard);out.writeFloat(s.viewRange);out.writeFloat(s.width);out.writeFloat(s.height);out.writeFloat(s.shadowRadius);out.writeFloat(s.shadowStrength);out.writeByte(s.blockLight);out.writeByte(s.skyLight);out.writeInt(s.glowColor);out.writeBoolean(s.glowing);out.writeUTF(s.data==null?"":s.data);out.writeByte(s.itemTransform);out.writeInt(s.customModelData);out.writeShort(s.textLineWidth);out.writeInt(s.textBackground);out.writeShort(s.textOpacity);out.writeByte(s.textFlags);out.writeByte(s.textAlignment); }
    private static void quat(DataOutputStream out,BtsDisplaySpec.Quat q)throws IOException{out.writeFloat(q.x);out.writeFloat(q.y);out.writeFloat(q.z);out.writeFloat(q.w);} private static void uuid(DataOutputStream out,UUID id)throws IOException{out.writeLong(id.getMostSignificantBits());out.writeLong(id.getLeastSignificantBits());} private static void location(DataOutputStream out,Location l)throws IOException{out.writeDouble(l.getX());out.writeDouble(l.getY());out.writeDouble(l.getZ());out.writeFloat(l.getYaw());out.writeFloat(l.getPitch());}
    private interface Writer { void write(DataOutputStream out) throws IOException; }
    private static final class Entry { final UUID id; BtsDisplaySpec spec; Location location; final ArmorStand anchor; final Set<UUID> viewers=new HashSet<UUID>(); int refreshTicks; Entry(UUID id,BtsDisplaySpec spec,Location location,ArmorStand anchor){this.id=id;this.spec=spec;this.location=location;this.anchor=anchor;} }
    private static final class CloudEntry { final AreaEffectCloud cloud; final int startColor,endColor;final float size;final boolean transition;final Set<UUID> viewers=new HashSet<UUID>();int refreshTicks;CloudEntry(AreaEffectCloud cloud,int startColor,int endColor,float size,boolean transition){this.cloud=cloud;this.startColor=startColor;this.endColor=endColor;this.size=size;this.transition=transition;} }
}
