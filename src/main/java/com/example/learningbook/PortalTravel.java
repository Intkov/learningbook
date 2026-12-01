package com.example.learningbook;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;


public final class PortalTravel {
    public static final RegistryKey<World> ASTRAL = RegistryKey.of((RegistryKey)RegistryKeys.WORLD, (Identifier)LearningBookMod.id("astral"));
    public static final BlockPos ARRIVAL = new BlockPos(0, 80, 0);
    public static final BlockPos RETURN_TIP = new BlockPos(0, 80, -3);
    private static final Map<UUID, Long> COOLDOWN = new HashMap<UUID, Long>();

    private PortalTravel() {
    }

    public static void travel(ServerPlayerEntity player, BlockPos portalPos, BlockState state) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long now = server.getOverworld().getTime();
        Long last = COOLDOWN.get(player.getUuid());
        if (last != null && now - last < 60L) {
            return;
        }
        COOLDOWN.put(player.getUuid(), now);
        ServerWorld from = player.getServerWorld();
        if (from.getRegistryKey() == ASTRAL) {
            PortalTravel.goBack(player, server);
        } else {
            PortalTravel.goToAstral(player, server, from, portalPos, state);
        }
    }

    private static void goToAstral(ServerPlayerEntity player, MinecraftServer server, ServerWorld from, BlockPos portalPos, BlockState state) {
        float yaw;
        int side;
        ServerWorld astral = server.getWorld(ASTRAL);
        if (astral == null) {
            player.sendMessage((Text)Text.translatable((String)"message.learningbook.no_astral"), true);
            return;
        }
        Direction.Axis axis = (Direction.Axis)state.get(AstralPortalBlock.AXIS);
        double x = player.getX();
        double z = player.getZ();
        if (axis == Direction.Axis.X) {
            side = z >= (double)portalPos.getZ() + 0.5 ? 1 : -1;
            z = (double)portalPos.getZ() + 0.5 + (double)side * 2.0;
            yaw = side > 0 ? 0.0f : 180.0f;
        } else {
            side = x >= (double)portalPos.getX() + 0.5 ? 1 : -1;
            x = (double)portalPos.getX() + 0.5 + (double)side * 2.0;
            yaw = side > 0 ? 270.0f : 90.0f;
        }
        double y = Math.floor(player.getY());
        BlockPos feet = BlockPos.ofFloored((double)x, (double)y, (double)z);
        for (int i = 0; i < 4 && !from.getBlockState(feet).getCollisionShape((BlockView)from, feet).isEmpty(); ++i) {
            feet = feet.up();
            y += 1.0;
        }
        PortalLinks.get(server).set(player.getUuid(), new PortalLinks.Link(from.getRegistryKey().getValue().toString(), x, y, z, yaw));
        AstralRealm.ensureArrival(astral);
        player.teleport(astral, (double)ARRIVAL.getX() + 0.5, (double)ARRIVAL.getY(), (double)ARRIVAL.getZ() + 0.5, 180.0f, 0.0f);
        astral.playSound(null, ARRIVAL, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.4f, 1.4f);
    }

    private static void goBack(ServerPlayerEntity player, MinecraftServer server) {
        double z;
        double y;
        double x;
        ServerWorld dest = server.getOverworld();
        float yaw = player.getYaw();
        PortalLinks.Link link = PortalLinks.get(server).get(player.getUuid());
        ServerWorld linked = null;
        if (link != null) {
            linked = server.getWorld(RegistryKey.of((RegistryKey)RegistryKeys.WORLD, (Identifier)new Identifier(link.dimension())));
        }
        if (link != null && linked != null) {
            dest = linked;
            x = link.x();
            y = link.y();
            z = link.z();
            yaw = link.yaw();
        } else {
            BlockPos spawn = dest.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, dest.getSpawnPos());
            x = (double)spawn.getX() + 0.5;
            y = spawn.getY();
            z = (double)spawn.getZ() + 0.5;
        }
        player.teleport(dest, x, y, z, yaw, 0.0f);
        dest.playSound(null, BlockPos.ofFloored((double)x, (double)y, (double)z), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.4f, 1.4f);
    }
}

