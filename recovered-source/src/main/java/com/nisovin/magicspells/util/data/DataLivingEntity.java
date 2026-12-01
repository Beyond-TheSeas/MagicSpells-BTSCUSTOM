/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.util.data;

import com.nisovin.magicspells.util.data.DataEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.bukkit.entity.LivingEntity;

public class DataLivingEntity {
    private static final Map<String, Function<LivingEntity, String>> dataElements = new HashMap<String, Function<LivingEntity, String>>();

    public static Function<? super LivingEntity, String> getDataFunction(String elementId) {
        Function<LivingEntity, String> ret = dataElements.get(elementId);
        if (ret != null) {
            return ret;
        }
        ret = DataEntity.getDataFunction(elementId);
        return ret;
    }

    static {
        dataElements.put("eyeheight", livingEntity -> livingEntity.getEyeHeight() + "");
        dataElements.put("maxair", livingEntity -> livingEntity.getMaximumAir() + "");
        dataElements.put("air", livingEntity -> livingEntity.getRemainingAir() + "");
        dataElements.put("maxnodamageticks", livingEntity -> livingEntity.getMaximumNoDamageTicks() + "");
        dataElements.put("eyelocation", livingEntity -> livingEntity.getEyeLocation().toString());
        dataElements.put("eyelocation.x", livingEntity -> livingEntity.getEyeLocation().getX() + "");
        dataElements.put("eyelocation.y", livingEntity -> livingEntity.getEyeLocation().getY() + "");
        dataElements.put("eyelocation.z", livingEntity -> livingEntity.getEyeLocation().getZ() + "");
        dataElements.put("eyelocation.pitch", livingEntity -> livingEntity.getEyeLocation().getPitch() + "");
        dataElements.put("eyelocation.yaw", livingEntity -> livingEntity.getEyeLocation().getYaw() + "");
        dataElements.put("nodamageticks", livingEntity -> livingEntity.getNoDamageTicks() + "");
        dataElements.put("health", livingEntity -> livingEntity.getHealth() + "");
    }
}

