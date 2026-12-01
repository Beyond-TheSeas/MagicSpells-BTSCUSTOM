/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.attribute.AttributeModifier
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util.managers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.AttributeUtil;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import party.folf.magicspells1_12.attributes.FAttribute;
import party.folf.magicspells1_12.attributes.FAttributeModifier;
import party.folf.magicspells1_12.attributes.ItemAttributes;

public class AttributeManager {
    public AttributeModifier.Operation getAttributeOperation(String str) {
        return AttributeUtil.AttributeOperation.getOperation(str);
    }

    public FAttribute getAttribute(String str) {
        return AttributeUtil.AttributeType.getAttribute(str);
    }

    public ItemStack addMetaAttribute(ItemStack item, FAttribute attribute, FAttributeModifier modifier) {
        if (item == null) {
            throw new NullPointerException("itemStack");
        }
        if (attribute == null) {
            throw new NullPointerException("attribute");
        }
        if (modifier == null) {
            throw new NullPointerException("modifier");
        }
        try {
            ItemAttributes itemAttributes = new ItemAttributes();
            itemAttributes.getFromStack(item);
            itemAttributes.addModifier(attribute, modifier);
            item = itemAttributes.apply(item);
        }
        catch (IllegalArgumentException exception) {
            MagicSpells.log("That attribute has already been applied!");
            DebugHandler.debugIllegalArgumentException(exception);
        }
        return item;
    }

    public ItemStack addItemAttribute(ItemStack item, FAttribute attribute, FAttributeModifier modifier) {
        if (item == null) {
            throw new NullPointerException("itemStack");
        }
        return this.addMetaAttribute(item, attribute, modifier);
    }

    public void addItemAttributes(ItemStack itemStack, Set<AttributeInfo> attributes) {
        throw new RuntimeException("Not implemented.");
    }

    public void addEntityAttribute(LivingEntity livingEntity, Attribute attribute, AttributeModifier modifier) {
        if (livingEntity == null) {
            throw new NullPointerException("livingEntity");
        }
        if (attribute == null) {
            throw new NullPointerException("attribute");
        }
        if (modifier == null) {
            throw new NullPointerException("modifier");
        }
        if (livingEntity.getAttribute(attribute) == null) {
            throw new NullPointerException("inapplicable attribute");
        }
        try {
            livingEntity.getAttribute(attribute).addModifier(modifier);
        }
        catch (IllegalArgumentException exception) {
            MagicSpells.log("That attribute has already been applied!");
            DebugHandler.debugIllegalArgumentException(exception);
        }
    }

    public void addEntityAttribute(LivingEntity livingEntity, AttributeInfo attributeInfo) {
        this.addEntityAttribute(livingEntity, attributeInfo.getAttribute(), attributeInfo.getAttributeModifier());
    }

    public void addEntityAttributes(LivingEntity livingEntity, Set<AttributeInfo> attributes) {
        attributes.forEach(attributeInfo -> this.addEntityAttribute(livingEntity, (AttributeInfo)attributeInfo));
    }

    public boolean hasEntityAttribute(LivingEntity entity, Attribute attribute, AttributeModifier modifier) {
        return entity.getAttribute(attribute).getModifiers().contains(modifier);
    }

    public boolean hasEntityAttribute(LivingEntity entity, AttributeInfo attributeInfo) {
        return entity.getAttribute(attributeInfo.getAttribute()).getModifiers().contains(attributeInfo.getAttributeModifier());
    }

    public AttributeInfo getAttributeInfo(String str) {
        double number;
        String[] args2 = str.split(" ");
        if (args2.length < 3) {
            return null;
        }
        String attributeName = args2[0];
        try {
            number = Double.parseDouble(args2[1]);
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return null;
        }
        String attributeOperation = args2[2];
        FAttribute attribute = this.getAttribute(attributeName);
        if (attribute == null) {
            MagicSpells.error("AttributeManager has an invalid attribute defined: " + attributeName);
            return null;
        }
        AttributeModifier.Operation operation = this.getAttributeOperation(attributeOperation);
        if (operation == null) {
            MagicSpells.error("AttributeManager has an invalid attribute operation defined: " + attributeOperation);
            return null;
        }
        return new AttributeInfo(Attribute.valueOf((String)attribute.toString()), new AttributeModifier("MagicSpells " + attributeName, number, operation));
    }

    public Set<AttributeInfo> getAttributes(List<String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return null;
        }
        HashSet<AttributeInfo> attributeMap = new HashSet<AttributeInfo>();
        for (String str : attributes) {
            AttributeInfo attributeInfo = this.getAttributeInfo(str);
            if (attributeInfo == null) continue;
            attributeMap.add(attributeInfo);
        }
        return attributeMap;
    }

    public void removeEntityAttributeModifier(LivingEntity livingEntity, Attribute attribute, AttributeModifier modifier) {
        if (livingEntity == null) {
            throw new NullPointerException("livingEntity");
        }
        if (attribute == null) {
            throw new NullPointerException("attribute");
        }
        if (modifier == null) {
            throw new NullPointerException("modifier");
        }
        livingEntity.getAttribute(attribute).removeModifier(modifier);
    }

    public void clearEntityAttributeModifiers(LivingEntity livingEntity, Attribute attribute) {
        if (livingEntity == null) {
            throw new NullPointerException("livingEntity");
        }
        if (attribute == null) {
            throw new NullPointerException("attribute");
        }
        Collection modifiers = livingEntity.getAttribute(attribute).getModifiers();
        modifiers.forEach(modifier -> livingEntity.getAttribute(attribute).removeModifier(modifier));
    }

    public void clearEntityAttributeModifiers(LivingEntity livingEntity, Set<AttributeInfo> attributeInfos) {
        attributeInfos.forEach(attributeInfo -> this.removeEntityAttributeModifier(livingEntity, attributeInfo.getAttribute(), attributeInfo.getAttributeModifier()));
    }

    public static class AttributeInfo {
        private Attribute attribute;
        private AttributeModifier attributeModifier;

        public AttributeInfo(Attribute attribute, AttributeModifier attributeModifier) {
            this.attribute = attribute;
            this.attributeModifier = attributeModifier;
        }

        public Attribute getAttribute() {
            return this.attribute;
        }

        public void setAttribute(Attribute attribute) {
            this.attribute = attribute;
        }

        public AttributeModifier getAttributeModifier() {
            return this.attributeModifier;
        }

        public void setAttributeModifier(AttributeModifier attributeModifier) {
            this.attributeModifier = attributeModifier;
        }
    }
}

