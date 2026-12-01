package com.example.learningbook;

import com.example.learningbook.progress.Branch;
import com.example.learningbook.progress.Progress;
import com.example.learningbook.progress.StudyDef;
import com.example.learningbook.progress.StudyRegistry;
import com.example.learningbook.progress.Unlock;
import com.example.learningbook.progress.VChapter;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Команды для проверки и администрирования (только операторы, уровень 2):
 *   /learningbook unlock <crystal_sword|crystal_bow|crystal_staff|crystal_arrow|all>
 *   /learningbook chapter5 <ready|reset>   — ready: считать условия V главы выполненными (анимация проиграется при открытии книги)
 *   /learningbook complete <branch>        — пройти все изучения ветки (combat/rituals/mechanisms/sacrifice)
 */
public final class DebugCommands {
    private DebugCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("learningbook").requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.literal("unlock").then(CommandManager.argument("what", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    String what = StringArgumentType.getString(ctx, "what");
                    if (what.equals("all")) {
                        for (Unlock u : Unlock.values()) {
                            Progress.grant(p, u);
                        }
                    } else {
                        Unlock u = Unlock.byId(what);
                        if (u == null) {
                            ctx.getSource().sendError(Text.literal("Unknown unlock: " + what));
                            return 0;
                        }
                        Progress.grant(p, u);
                    }
                    ctx.getSource().sendFeedback(() -> Text.literal("Unlocked: " + what), false);
                    return 1;
                })))
                .then(CommandManager.literal("chapter5").then(CommandManager.argument("action", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    String action = StringArgumentType.getString(ctx, "action");
                    if (action.equals("ready")) {
                        Progress.addFlag(p, VChapter.DEBUG_READY_FLAG);
                        Research.sync(p);
                    } else if (action.equals("reset")) {
                        VChapter.reset(p);
                    } else {
                        ctx.getSource().sendError(Text.literal("Use: ready | reset"));
                        return 0;
                    }
                    ctx.getSource().sendFeedback(() -> Text.literal("chapter5 " + action), false);
                    return 1;
                })))
                .then(CommandManager.literal("complete").then(CommandManager.argument("branch", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    Branch b = Branch.byId(StringArgumentType.getString(ctx, "branch"));
                    if (b == null) {
                        ctx.getSource().sendError(Text.literal("Unknown branch"));
                        return 0;
                    }
                    for (StudyDef d : StudyRegistry.of(b)) {
                        Progress.setLevel(p, d.id, d.maxLevel());
                    }
                    Research.sync(p);
                    ctx.getSource().sendFeedback(() -> Text.literal("Completed branch " + b.id), false);
                    return 1;
                }))));
        });
    }
}
