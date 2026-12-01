/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.BukkitCommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandManager;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;
import java.lang.reflect.Method;

public class BukkitRegisteredCommand
extends RegisteredCommand<BukkitCommandExecutionContext> {
    private final MCTiming timing;

    BukkitRegisteredCommand(BaseCommand scope, String command, Method method, String prefSubCommand) {
        super(scope, command, method, prefSubCommand);
        BukkitCommandManager manager = (BukkitCommandManager)scope.manager;
        this.timing = manager.getTimings().of("Command: " + this.command, manager.commandTiming);
    }

    @Override
    public void preCommand() {
        this.timing.startTiming();
        super.preCommand();
    }

    @Override
    public void postCommand() {
        super.postCommand();
        this.timing.stopTiming();
    }
}

