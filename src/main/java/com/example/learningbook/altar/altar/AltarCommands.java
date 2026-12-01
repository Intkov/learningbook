package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.env.EnvCategory;
import com.example.learningbook.altar.env.EnvironmentReport;
import com.example.learningbook.altar.env.EnvironmentScanner;
import com.example.learningbook.altar.soul.SoulEssenceItem;
import com.example.learningbook.altar.soul.SoulType;
import com.example.learningbook.altar.soul.SoulTypes;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * Operator test commands (permission level 2):
 * /altar souls &lt;type&gt; &lt;amount&gt; - gives soul essence; /altar energy &lt;amount&gt; - adds energy to the nearest altar (10 blocks);
 * /altar scan - prints the environment report of the nearest altar.
 */
public final class AltarCommands {
    private AltarCommands() {}

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
                CommandManager.literal("altar").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.literal("souls").then(CommandManager.argument("type", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    for (SoulType t : SoulTypes.all()) b.suggest(t.id().getPath());
                                    return b.buildFuture();
                                })
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 4096)).executes(c -> {
                                    String raw = StringArgumentType.getString(c, "type");
                                    Identifier id = raw.contains(":") ? Identifier.tryParse(raw) : new Identifier("learningbook", raw);
                                    SoulType t = id == null ? null : SoulTypes.get(id);
                                    if (t == null) {
                                        c.getSource().sendError(Text.translatable("command.learningbook.altar.bad_soul", raw));
                                        return 0;
                                    }
                                    int n = IntegerArgumentType.getInteger(c, "amount");
                                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                                    for (int left = n; left > 0; left -= 64) p.getInventory().offerOrDrop(SoulEssenceItem.create(t, Math.min(64, left)));
                                    c.getSource().sendFeedback(() -> Text.translatable("command.learningbook.altar.given", Text.translatable(t.translationKey()), n), true);
                                    return n;
                                }))))
                        .then(CommandManager.literal("energy").then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 1000000)).executes(c -> {
                            SacrificeAltarBlockEntity a = nearest(c.getSource());
                            if (a == null) return 0;
                            a.addEnergy(IntegerArgumentType.getInteger(c, "amount"));
                            c.getSource().sendFeedback(() -> Text.translatable("command.learningbook.altar.energy", a.getEnergy() + "/" + a.getEnergyCapacity()), true);
                            return a.getEnergy();
                        })))
                        .then(CommandManager.literal("scan").executes(c -> {
                            SacrificeAltarBlockEntity a = nearest(c.getSource());
                            if (a == null) return 0;
                            EnvironmentReport r = EnvironmentScanner.scan(a.getWorld(), a.getPos());
                            int[] s = r.categoryScores();
                            c.getSource().sendFeedback(() -> Text.translatable("command.learningbook.altar.scan",
                                    Text.translatable(r.tier().translationKey()), r.score() + "/" + EnvironmentReport.MAX_SCORE,
                                    s[EnvCategory.ROCK.ordinal()], s[EnvCategory.CRYSTAL.ordinal()], s[EnvCategory.FLORA.ordinal()],
                                    s[EnvCategory.EARTH.ordinal()], s[EnvCategory.RITUAL.ordinal()]), false);
                            return r.score();
                        }))));
    }

    private static SacrificeAltarBlockEntity nearest(ServerCommandSource src) {
        List<SacrificeAltarBlockEntity> list = AltarApi.near(src.getWorld(), net.minecraft.util.math.BlockPos.ofFloored(src.getPosition()), 10);
        if (list.isEmpty()) {
            src.sendError(Text.translatable("command.learningbook.altar.no_altar"));
            return null;
        }
        return list.get(0);
    }
}
