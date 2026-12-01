package com.example.learningbook.altar.altar;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public record AltarContext(ServerWorld world, BlockPos pos, SacrificeAltarBlockEntity altar, @Nullable ServerPlayerEntity player) {}
