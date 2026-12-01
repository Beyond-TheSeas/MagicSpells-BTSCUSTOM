/*
 * Decompiled with CFR.
 */
package catt.snoop.magicspell112;

import java.util.Objects;

public class SkillDamagesModifierType {
    public SkillDamagesModifierType skillDamagesModifierType;

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SkillDamagesModifierType)) {
            return false;
        }
        SkillDamagesModifierType that = (SkillDamagesModifierType)o;
        return this.skillDamagesModifierType.equals(that.skillDamagesModifierType);
    }

    public int hashCode() {
        return Objects.hash(this.skillDamagesModifierType);
    }
}

