/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package com.nisovin.magicspells.volatilecode;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.collections.CollectionsKt;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.text.Regex;
import com.nisovin.magicspells.shaded.kotlin.text.StringsKt;
import com.nisovin.magicspells.volatilecode.VolatileCodeDisabled;
import com.nisovin.magicspells.volatilecode.VolatileCodeHandle;
import com.nisovin.magicspells.volatilecode.VolatileCodePaper;
import io.papermc.lib.PaperLib;
import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0003\u001a\u00020\u0004\u00a8\u0006\u0005"}, d2={"Lcom/nisovin/magicspells/volatilecode/ManagerVolatile;", "", "()V", "constructVolatileCodeHandler", "Lcom/nisovin/magicspells/volatilecode/VolatileCodeHandle;", "MagicSpells"})
public final class ManagerVolatile {
    public static final ManagerVolatile INSTANCE;

    @NotNull
    public final VolatileCodeHandle constructVolatileCodeHandler() {
        try {
            List list;
            Package package_ = Bukkit.getServer().getClass().getPackage();
            Intrinsics.checkNotNullExpressionValue(package_, "Bukkit.getServer().javaClass.getPackage()");
            String string = package_.getName();
            Intrinsics.checkNotNullExpressionValue(string, "Bukkit.getServer().javaClass.getPackage().name");
            CharSequence charSequence = string;
            Object object = "\\.";
            int n = 0;
            object = new Regex((String)object);
            n = 0;
            boolean bl = false;
            List<String> $this$dropLastWhile$iv = ((Regex)object).split(charSequence, n);
            boolean $i$f$dropLastWhile = false;
            if (!$this$dropLastWhile$iv.isEmpty()) {
                ListIterator<String> iterator$iv = $this$dropLastWhile$iv.listIterator($this$dropLastWhile$iv.size());
                while (iterator$iv.hasPrevious()) {
                    String it = iterator$iv.previous();
                    boolean bl2 = false;
                    CharSequence charSequence2 = it;
                    boolean bl3 = false;
                    if (charSequence2.length() == 0) continue;
                    list = CollectionsKt.take((Iterable)$this$dropLastWhile$iv, iterator$iv.nextIndex() + 1);
                    break;
                }
            } else {
                list = CollectionsKt.emptyList();
            }
            Collection $this$toTypedArray$iv = list;
            boolean $i$f$toTypedArray = false;
            Collection thisCollection$iv = $this$toTypedArray$iv;
            String[] stringArray = thisCollection$iv.toArray(new String[0]);
            if (stringArray == null) {
                throw new NullPointerException("null cannot be cast to non-null type kotlin.Array<T>");
            }
            String nmsPackage = stringArray[3];
            Class<?> volatileCode = Class.forName("com.nisovin.magicspells.volatilecode." + nmsPackage + ".VolatileCode" + StringsKt.replace$default(nmsPackage, "v", "", false, 4, null));
            MagicSpells.log("Found volatile code handler for " + nmsPackage + '.');
            Object obj = volatileCode.newInstance();
            if (obj == null) {
                throw new NullPointerException("null cannot be cast to non-null type com.nisovin.magicspells.volatilecode.VolatileCodeHandle");
            }
            VolatileCodeHandle volatileCodeHandle = (VolatileCodeHandle)obj;
            if (PaperLib.isPaper()) {
                MagicSpells.log("Detected Paper, hooking in for extra compatibility.");
                volatileCodeHandle = new VolatileCodePaper(volatileCodeHandle);
            }
            return volatileCodeHandle;
        }
        catch (Exception exception) {
            return new VolatileCodeDisabled();
        }
    }

    private ManagerVolatile() {
    }

    static {
        ManagerVolatile managerVolatile;
        INSTANCE = managerVolatile = new ManagerVolatile();
    }
}

