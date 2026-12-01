package com.example.learningbook;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;


public class PortalPedestalBlock
extends Block
implements BlockEntityProvider {
    private static final VoxelShape SHAPE = VoxelShapes.union((VoxelShape)Block.createCuboidShape((double)2.0, (double)0.0, (double)2.0, (double)14.0, (double)3.0, (double)14.0), (VoxelShape[])new VoxelShape[]{Block.createCuboidShape((double)5.0, (double)3.0, (double)5.0, (double)11.0, (double)11.0, (double)11.0), Block.createCuboidShape((double)3.0, (double)11.0, (double)3.0, (double)13.0, (double)14.0, (double)13.0)});

    public PortalPedestalBlock(AbstractBlock.Settings properties) {
        super(properties);
    }

    public VoxelShape getOutlineShape(BlockState state, BlockView level, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PortalPedestalBlockEntity(pos, state);
    }

    private static int shardNumber(ItemStack stack) {
        for (int i = 0; i < LearningBookMod.ASTRAL_SHARDS.length; ++i) {
            if (!stack.isOf(LearningBookMod.ASTRAL_SHARDS[i])) continue;
            return i + 1;
        }
        return 0;
    }

    public ActionResult onUse(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ServerPlayerEntity serverPlayer;
        PortalPedestalBlockEntity pedestal;
        boolean takeBack;
        int shard;
        ItemStack held;
        block13: {
            block12: {
                held = player.getStackInHand(hand);
                shard = PortalPedestalBlock.shardNumber(held);
                boolean bl = takeBack = held.isEmpty() && player.isSneaking();
                if (shard == 0 && !takeBack) {
                    return ActionResult.PASS;
                }
                if (level.isClient) {
                    return ActionResult.SUCCESS;
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (!(be instanceof PortalPedestalBlockEntity)) break block12;
                pedestal = (PortalPedestalBlockEntity)be;
                if (!(player instanceof ServerPlayerEntity)) break block12;
                serverPlayer = (ServerPlayerEntity)player;
                if (!pedestal.isOpened()) break block13;
            }
            return ActionResult.PASS;
        }
        ServerWorld server = (ServerWorld)level;
        if (takeBack) {
            if (pedestal.getPlaced() > 0) {
                int last = pedestal.getPlaced();
                pedestal.setPlaced(last - 1);
                ItemStack back = new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_SHARDS[last - 1]);
                if (!player.getInventory().insertStack(back)) {
                    player.dropItem(back, false);
                }
                level.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.BLOCKS, 1.0f, 0.8f);
            }
            return ActionResult.CONSUME;
        }
        int expected = pedestal.getPlaced() + 1;
        if (shard != expected) {
            serverPlayer.sendMessage((Text)Text.translatable((String)"message.learningbook.wrong_order", (Object[])new Object[]{expected}), true);
            level.playSound(null, pos, (SoundEvent)SoundEvents.ENTITY_VILLAGER_NO.value(), SoundCategory.BLOCKS, 1.0f, 0.6f);
            return ActionResult.CONSUME;
        }
        if (!Research.studied(serverPlayer, shard + 1)) {
            serverPlayer.sendMessage((Text)Text.translatable((String)"message.learningbook.not_studied"), true);
            level.playSound(null, pos, (SoundEvent)SoundEvents.ENTITY_VILLAGER_NO.value(), SoundCategory.BLOCKS, 1.0f, 0.6f);
            return ActionResult.CONSUME;
        }
        if (!player.getAbilities().creativeMode) {
            held.decrement(1);
        }
        pedestal.setPlaced(expected);
        level.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.2f, 0.7f + 0.1f * (float)expected);
        server.spawnParticles((ParticleEffect)ParticleTypes.END_ROD, (double)pos.getX() + 0.5, (double)pos.getY() + 1.2, (double)pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.5);
        if (expected == 6) {
            PortalPedestalBlock.openPortal(server, pos, pedestal, serverPlayer);
        }
        return ActionResult.CONSUME;
    }

    private static void openPortal(ServerWorld level, BlockPos pos, PortalPedestalBlockEntity pedestal, ServerPlayerEntity player) {
        double dx = player.getX() - ((double)pos.getX() + 0.5);
        double dz = player.getZ() - ((double)pos.getZ() + 0.5);
        Direction toPlayer = Math.abs(dx) > Math.abs(dz) ? (dx > 0.0 ? Direction.EAST : Direction.WEST) : (dz > 0.0 ? Direction.SOUTH : Direction.NORTH);
        Direction behind = toPlayer.getOpposite();
        BlockPos tip = pos.offset(behind, 3);
        Direction.Axis planeAxis = toPlayer.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        AstralPortals.build((World)level, tip, planeAxis);
        pedestal.setOpened(true);
        level.playSound(null, pos, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 1.0f, 1.2f);
        player.sendMessage((Text)Text.translatable((String)"message.learningbook.portal_opened"), true);
    }

    public void onStateReplaced(BlockState state, World level, BlockPos pos, BlockState newState, boolean moved) {
        PortalPedestalBlockEntity pedestal;
        BlockEntity be;
        if (!state.isOf(newState.getBlock()) && !level.isClient && (be = level.getBlockEntity(pos)) instanceof PortalPedestalBlockEntity && !(pedestal = (PortalPedestalBlockEntity)be).isOpened()) {
            for (int i = 0; i < pedestal.getPlaced(); ++i) {
                ItemScatterer.spawn((World)level, (double)((double)pos.getX() + 0.5), (double)((double)pos.getY() + 1.0), (double)((double)pos.getZ() + 0.5), (ItemStack)new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_SHARDS[i]));
            }
        }
        super.onStateReplaced(state, level, pos, newState, moved);
    }
}

