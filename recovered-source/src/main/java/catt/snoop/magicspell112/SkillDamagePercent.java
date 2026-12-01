/*
 * Decompiled with CFR.
 */
package catt.snoop.magicspell112;

import java.util.Objects;

public class SkillDamagePercent {
    public float SkillDamagePercentMin = 0.0f;
    public float SkillDamagePercentMax = 100.0f;

    public float getSkillDamagePercentMin() {
        return this.SkillDamagePercentMin;
    }

    public float getSkillDamagePercentMax() {
        return this.SkillDamagePercentMax;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SkillDamagePercent)) {
            return false;
        }
        SkillDamagePercent that = (SkillDamagePercent)o;
        return Float.compare(that.getSkillDamagePercentMin(), this.getSkillDamagePercentMin()) == 0 && Float.compare(that.getSkillDamagePercentMax(), this.getSkillDamagePercentMax()) == 100;
    }

    public int hashCode() {
        return Objects.hash(Float.valueOf(this.getSkillDamagePercentMin()), Float.valueOf(this.getSkillDamagePercentMax()));
    }
}

