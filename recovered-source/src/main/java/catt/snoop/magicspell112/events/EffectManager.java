/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.base.CaseFormat
 *  com.sk89q.worldedit.blocks.BlockData
 *  org.bukkit.Color
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.MemoryConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 *  org.bukkit.util.Vector
 */
package catt.snoop.magicspell112.events;

import catt.snoop.magicspell112.events.ParticleDisplay;
import com.google.common.base.CaseFormat;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.effectlib.util.ConfigUtils;
import com.nisovin.magicspells.shaded.effectlib.util.CustomSound;
import com.nisovin.magicspells.shaded.effectlib.util.Disposable;
import com.nisovin.magicspells.shaded.effectlib.util.DynamicLocation;
import com.nisovin.magicspells.shaded.effectlib.util.ImageLoadCallback;
import com.nisovin.magicspells.shaded.effectlib.util.ImageLoadTask;
import com.nisovin.magicspells.shaded.effectlib.util.ParticleOptions;
import com.sk89q.worldedit.blocks.BlockData;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public class EffectManager
extends com.nisovin.magicspells.shaded.effectlib.EffectManager
implements Disposable {
    private static final List<EffectManager> effectManagers = new ArrayList<EffectManager>();
    private static final Map<String, Class<? extends org.bukkit.Effect>> effectClasses = new HashMap<String, Class<? extends org.bukkit.Effect>>();
    private Plugin owningPlugin;
    private Logger logger;
    private Map<org.bukkit.Effect, BukkitTask> effects;
    private ParticleDisplay display;
    private boolean disposed;
    private boolean disposeOnTermination;
    private boolean debug = false;
    private boolean stackTraces = true;
    private int visibleRange = 32;
    private File imageCacheFolder;
    private Map<String, BufferedImage[]> imageCache;
    private final Set<UUID> ignoredPlayers = new HashSet<UUID>();

    public EffectManager(Plugin owningPlugin, Logger logger) {
        super(owningPlugin, logger);
    }

    @Override
    public void display(Particle particle, Location center, float offsetX, float offsetY, float offsetZ, float speed, int amount, float size, Color color, Material material, byte materialData, double range, List<Player> targetPlayers) {
        ParticleOptions options = new ParticleOptions(offsetX, offsetY, offsetZ, speed, amount, size, color, material, materialData);
        this.getDisplay().display(particle, options, center, range, targetPlayers);
    }

    @Override
    public void display(Particle particle, ParticleOptions options, Location center, double range, List<Player> targetPlayers) {
        this.getDisplay().display(particle, options, center, range, targetPlayers);
    }

    private ParticleDisplay getDisplay() {
        if (this.display == null) {
            this.display = ParticleDisplay.newInstance();
        }
        this.display.setManager(this);
        return this.display;
    }

    @Override
    public Effect getEffect(String effectClass, ConfigurationSection parameters, DynamicLocation origin, DynamicLocation target, ConfigurationSection parameterMap, Player targetPlayer, String logContext) {
        Effect effect = this.getEffectByClassName(effectClass);
        if (effect == null) {
            return null;
        }
        if (parameters.contains("particle_offset")) {
            parameters.set("particle_offset_x", parameters.get("particle_offset"));
            parameters.set("particle_offset_y", parameters.get("particle_offset"));
            parameters.set("particle_offset_z", parameters.get("particle_offset"));
            parameters.set("particle_offset", null);
        }
        if (parameters.contains("particleOffset")) {
            parameters.set("particleOffsetX", parameters.get("particleOffset"));
            parameters.set("particleOffsetY", parameters.get("particleOffset"));
            parameters.set("particleOffsetZ", parameters.get("particleOffset"));
            parameters.set("particleOffset", null);
        }
        Set keys2 = parameters.getKeys(false);
        for (String key : keys2) {
            if (key.equals("class")) continue;
            this.setField(effect, key, parameters, parameterMap, logContext);
        }
        effect.start();
        if (origin != null) {
            effect.setDynamicOrigin(origin);
        }
        effect.setDynamicTarget(target);
        if (targetPlayer != null) {
            effect.setTargetPlayer(targetPlayer);
        }
        return effect;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void removeEffect(org.bukkit.Effect effect) {
        EffectManager effectManager = this;
        synchronized (effectManager) {
            if (this.effects == null) {
                return;
            }
            BukkitTask existingTask = this.effects.get(effect);
            if (existingTask != null) {
                existingTask.cancel();
            }
            this.effects.remove(effect);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void dispose() {
        EffectManager effectManager = this;
        synchronized (effectManager) {
            if (this.disposed) {
                return;
            }
            this.disposed = true;
            this.cancel(false);
            this.effects = null;
            this.owningPlugin = null;
            this.logger = null;
            this.display = null;
            this.imageCache = null;
            this.owningPlugin = null;
            this.imageCacheFolder = null;
            effectManagers.remove(this);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void disposeOnTermination() {
        EffectManager effectManager = this;
        synchronized (effectManager) {
            this.disposeOnTermination = true;
            if (this.effects != null && this.effects.isEmpty()) {
                this.dispose();
            }
        }
    }

    @Override
    public boolean isDisposed() {
        return this.disposed;
    }

    @Override
    public boolean isDisposedOnTermination() {
        return this.disposeOnTermination;
    }

    @Override
    public void enableDebug(boolean enable) {
        this.debug = enable;
    }

    @Override
    public void enableStackTraces(boolean enable) {
        this.stackTraces = enable;
    }

    @Override
    public boolean isDebugEnabled() {
        return this.debug;
    }

    @Override
    public void onError(Throwable ex) {
        this.getLogger().log(Level.SEVERE, "Unexpected EffectLib Error: " + ex.getMessage(), ex);
    }

    @Override
    public void onError(String message, Throwable ex) {
        if (!this.debug) {
            return;
        }
        if (this.stackTraces) {
            this.getLogger().log(Level.WARNING, message, ex);
        } else {
            this.getLogger().log(Level.WARNING, message);
        }
    }

    @Override
    public Logger getLogger() {
        return this.logger;
    }

    @Override
    public int getParticleRange() {
        return this.visibleRange;
    }

    @Override
    public void setParticleRange(int range) {
        this.visibleRange = range;
    }

    @Override
    public Plugin getOwningPlugin() {
        return this.owningPlugin;
    }

    @Override
    public void onError(String message) {
        if (this.debug) {
            this.getLogger().log(Level.WARNING, message);
        }
    }

    @Override
    protected boolean setField(Object effect, String key, ConfigurationSection section, ConfigurationSection parameterMap, String logContext) {
        try {
            Field field;
            logContext = logContext == null ? "(?)" : logContext;
            String stringValue = section.getString(key);
            String fieldKey = key;
            if (key.contains("-")) {
                key = key.replace("-", "_");
            }
            if (key.contains("_")) {
                key = CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, key);
            }
            ConfigurationSection fieldSection = section;
            if (parameterMap != null && stringValue.startsWith("$") && parameterMap.contains(stringValue)) {
                fieldKey = stringValue;
                fieldSection = parameterMap;
            }
            if ((field = effect.getClass().getField(key)).getType().equals(Integer.TYPE) || field.getType().equals(Integer.class)) {
                int intValue = Integer.MAX_VALUE;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    intValue = fieldSection.getInt(fieldKey);
                }
                field.set(effect, intValue);
            } else if (field.getType().equals(Float.TYPE) || field.getType().equals(Float.class)) {
                float floatValue = Float.MAX_VALUE;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    floatValue = (float)fieldSection.getDouble(fieldKey);
                }
                field.set(effect, Float.valueOf(floatValue));
            } else if (field.getType().equals(Double.TYPE) || field.getType().equals(Double.class)) {
                double doubleValue = Double.MAX_VALUE;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    doubleValue = fieldSection.getDouble(fieldKey);
                }
                field.set(effect, doubleValue);
            } else if (field.getType().equals(Boolean.TYPE) || field.getType().equals(Boolean.class)) {
                field.set(effect, fieldSection.getBoolean(fieldKey));
            } else if (field.getType().equals(Long.TYPE) || field.getType().equals(Long.class)) {
                long longValue = Long.MAX_VALUE;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    longValue = fieldSection.getLong(fieldKey);
                }
                field.set(effect, longValue);
            } else if (field.getType().equals(Short.TYPE) || field.getType().equals(Short.class)) {
                short shortValue = Short.MAX_VALUE;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    shortValue = (short)fieldSection.getInt(fieldKey);
                }
                field.set(effect, shortValue);
            } else if (field.getType().equals(Byte.TYPE) || field.getType().equals(Byte.class)) {
                byte byteValue = 127;
                if (!ConfigUtils.isMaxValue(stringValue)) {
                    byteValue = (byte)fieldSection.getInt(fieldKey);
                }
                field.set(effect, byteValue);
            } else if (field.getType().equals(String.class)) {
                String value = fieldSection.getString(fieldKey);
                field.set(effect, value);
            } else if (field.getType().equals(Color.class)) {
                int rgb;
                String value = fieldSection.getString(fieldKey);
                if (value.equalsIgnoreCase("random")) {
                    byte red = (byte)(Math.random() * 255.0);
                    byte green = (byte)(Math.random() * 255.0);
                    byte blue = (byte)(Math.random() * 255.0);
                    rgb = red << 16 | green << 8 | blue;
                } else {
                    if (value.startsWith("#")) {
                        value = value.substring(1);
                    }
                    rgb = Integer.parseInt(value, 16);
                }
                field.set(effect, Color.fromRGB((int)rgb));
            } else if (Map.class.isAssignableFrom(field.getType()) && section.isConfigurationSection(key)) {
                Map map = (Map)field.get(effect);
                ConfigurationSection subSection = section.getConfigurationSection(key);
                Set keys2 = subSection.getKeys(false);
                for (String mapKey : keys2) {
                    map.put(mapKey, subSection.get(mapKey));
                }
            } else if (Map.class.isAssignableFrom(field.getType()) && Map.class.isAssignableFrom(section.get(key).getClass())) {
                field.set(effect, section.get(key));
            } else if (ConfigurationSection.class.isAssignableFrom(field.getType())) {
                ConfigurationSection configSection = ConfigUtils.getConfigurationSection(section, key);
                if (parameterMap != null) {
                    ConfigurationSection baseConfiguration = configSection;
                    configSection = new MemoryConfiguration();
                    Set keys3 = baseConfiguration.getKeys(false);
                    for (String baseKey : keys3) {
                        Object baseValue = baseConfiguration.get(baseKey);
                        if (baseValue instanceof String && ((String)baseValue).startsWith("$")) {
                            String parameterValue = parameterMap.getString((String)baseValue);
                            baseValue = parameterValue == null ? baseValue : parameterValue;
                        }
                        configSection.set(baseKey, baseValue);
                    }
                }
                field.set(effect, configSection);
            } else if (field.getType().equals(Vector.class)) {
                String value = fieldSection.getString(fieldKey);
                String[] pieces = value.split(",");
                double x = pieces.length > 0 ? Double.parseDouble(pieces[0]) : 0.0;
                double y = pieces.length > 1 ? Double.parseDouble(pieces[1]) : 0.0;
                double z = pieces.length > 2 ? Double.parseDouble(pieces[2]) : 0.0;
                field.set(effect, new Vector(x, y, z));
            } else if (field.getType().equals(Particle.class)) {
                String value = fieldSection.getString(fieldKey);
                field.set(effect, value);
            } else if (field.getType().equals(BlockData.class)) {
                String value = fieldSection.getString(fieldKey);
                field.set(effect, value.toLowerCase());
            } else if (field.getType().isEnum()) {
                Class<?> enumType = field.getType();
                String value = fieldSection.getString(fieldKey);
                field.set(effect, Enum.valueOf(enumType, value.toUpperCase()));
            } else if (field.getType().equals(Font.class)) {
                String value = fieldSection.getString(fieldKey);
                field.set(effect, Font.decode(value));
            } else if (field.getType().equals(CustomSound.class)) {
                String value = fieldSection.getString(fieldKey);
                field.set(effect, new CustomSound(value));
            } else {
                this.onError("Unable to assign EffectLib property " + key + " of class " + effect.getClass().getSimpleName() + " in " + logContext);
                return false;
            }
            return true;
        }
        catch (Exception ex) {
            this.onError("Error assigning EffectLib property: '" + key + "' of class: '" + effect.getClass().getSimpleName() + "' in: '" + logContext + "': " + ex.getMessage(), ex);
            return false;
        }
    }

    public static void disposeAll() {
        Iterator<EffectManager> i = effectManagers.iterator();
        while (i.hasNext()) {
            EffectManager em = i.next();
            i.remove();
            em.dispose();
        }
    }

    @Override
    public void setImageCacheFolder(File folder) {
        this.imageCacheFolder = folder;
    }

    @Override
    public File getImageCacheFolder() {
        return this.imageCacheFolder;
    }

    @Override
    public void loadImage(final String fileName, final ImageLoadCallback callback) {
        BufferedImage[] images = this.imageCache.get(fileName);
        if (images != null) {
            callback.loaded(images);
            return;
        }
        this.owningPlugin.getServer().getScheduler().runTaskAsynchronously(this.owningPlugin, (Runnable)new ImageLoadTask(this, fileName, new ImageLoadCallback(){

            @Override
            public void loaded(final BufferedImage[] images) {
                EffectManager.this.owningPlugin.getServer().getScheduler().runTask(EffectManager.this.owningPlugin, new Runnable(){

                    @Override
                    public void run() {
                        EffectManager.this.imageCache.put(fileName, images);
                        callback.loaded(images);
                    }
                });
            }
        }));
    }

    public boolean isPlayerIgnored(Player player) {
        return this.ignoredPlayers.contains(player.getUniqueId());
    }

    public void ignorePlayer(Player player, boolean ignore) {
        if (ignore) {
            this.ignoredPlayers.add(player.getUniqueId());
        } else {
            this.ignoredPlayers.remove(player.getUniqueId());
        }
    }
}

