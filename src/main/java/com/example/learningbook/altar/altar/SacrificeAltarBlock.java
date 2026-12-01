package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarParticles;
import com.example.learningbook.altar.AltarSounds;
import com.example.learningbook.altar.soul.SoulCarrier;
import com.example.learningbook.altar.soul.SoulEssenceItem;
import com.example.learningbook.altar.soul.SoulTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemScatterer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The altar. Interaction:
 * <ul>
 *   <li>right-click holding a {@link SoulCarrier} (soul essence): deposits the souls (grants energy),</li>
 *   <li>right-click with an empty hand: shows tier / energy / souls in the action bar and re-scans the site,</li>
 *   <li>sneak + right-click with an empty hand: takes back one soul of the most abundant type.</li>
 * </ul>
 * Items that are not carriers fall through (so blocks can still be placed against the altar).
 */
public class SacrificeAltarBlock extends Block implements BlockEntityProvider {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(0, 0, 0, 16, 4, 16),
            Block.createCuboidShape(0, 4, 0, 3, 12, 3), Block.createCuboidShape(13, 4, 0, 16, 12, 3),
            Block.createCuboidShape(0, 4, 13, 3, 12, 16), Block.createCuboidShape(13, 4, 13, 16, 12, 16),
            Block.createCuboidShape(3, 4, 3, 13, 9, 13), Block.createCuboidShape(2, 9, 2, 14, 11, 14));

    public SacrificeAltarBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SacrificeAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || type != AltarBlocks.ALTAR_BE) return null;
        return (w, p, s, be) -> SacrificeAltarBlockEntity.serverTick(w, p, s, (SacrificeAltarBlockEntity) be);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        boolean carrier = held.getItem() instanceof SoulCarrier;
        if (!carrier && !held.isEmpty()) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(world.getBlockEntity(pos) instanceof SacrificeAltarBlockEntity altar) || !(world instanceof ServerWorld sw)) return ActionResult.PASS;

        if (carrier) {
            deposit(sw, pos, altar, player, held, (SoulCarrier) held.getItem());
        } else if (player.isSneaking()) {
            withdraw(sw, pos, altar, player);
        } else {
            altar.requestScan();
            player.sendMessage(statusLine(altar), true);
        }
        return ActionResult.CONSUME;
    }

    private static Text statusLine(SacrificeAltarBlockEntity altar) {
        return Text.translatable("altar.learningbook.hud.place", Text.translatable(altar.getTier().translationKey()), altar.getEnvScore())
                .append(Text.literal("  |  "))
                .append(Text.translatable("altar.learningbook.hud.energy", altar.getEnergy(), altar.getEnergyCapacity()));
    }

    private static void deposit(ServerWorld world, BlockPos pos, SacrificeAltarBlockEntity altar, PlayerEntity player, ItemStack held, SoulCarrier carrier) {
        int total = 0;
        MutableText names = Text.empty();
        for (Map.Entry<Identifier, Integer> e : new ArrayList<>(carrier.getSouls(held).entrySet())) {
            int accepted = altar.depositSouls(e.getKey(), e.getValue());
            if (accepted <= 0) continue;
            carrier.removeSouls(held, e.getKey(), accepted);
            total += accepted;
            if (!names.getSiblings().isEmpty()) names.append(Text.literal(", "));
            names.append(Text.translatable(SoulTypes.getOrUnknown(e.getKey()).translationKey()));
        }
        if (total == 0) {
            player.sendMessage(Text.translatable("message.learningbook.altar.full"), true);
            return;
        }
        player.sendMessage(Text.translatable("message.learningbook.altar.deposit", names, total), true);
        world.playSound(null, pos, AltarSounds.ALTAR_DEPOSIT, SoundCategory.BLOCKS, 0.9f, 0.9f + world.random.nextFloat() * 0.2f);
        world.spawnParticles(AltarParticles.SOUL_WISP, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 16, 0.25, 0.3, 0.25, 0.03);
        world.spawnParticles(AltarParticles.BLOOD_MOTE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.02);
    }

    private static void withdraw(ServerWorld world, BlockPos pos, SacrificeAltarBlockEntity altar, PlayerEntity player) {
        Identifier best = null;
        int bestCount = 0;
        for (Map.Entry<Identifier, Integer> e : altar.getSouls().view().entrySet()) {
            if (e.getValue() > bestCount) { best = e.getKey(); bestCount = e.getValue(); }
        }
        if (best == null || altar.withdrawSouls(best, 1) == 0) {
            player.sendMessage(Text.translatable("message.learningbook.altar.empty"), true);
            return;
        }
        player.getInventory().offerOrDrop(SoulEssenceItem.create(best, 1));
        player.sendMessage(Text.translatable("message.learningbook.altar.withdraw", Text.translatable(SoulTypes.getOrUnknown(best).translationKey())), true);
        world.playSound(null, pos, AltarSounds.ALTAR_WITHDRAW, SoundCategory.BLOCKS, 0.8f, 1.0f);
    }

    /** Souls are not lost when the altar is broken: they spill out as essence stacks (energy is lost). */
    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock()) && !world.isClient && world.getBlockEntity(pos) instanceof SacrificeAltarBlockEntity altar) {
            List<ItemStack> drops = new ArrayList<>();
            for (Map.Entry<Identifier, Integer> e : altar.getSouls().view().entrySet()) {
                int left = e.getValue();
                while (left > 0) {
                    int n = Math.min(64, left);
                    drops.add(SoulEssenceItem.create(e.getKey(), n));
                    left -= n;
                }
            }
            for (ItemStack s : drops) ItemScatterer.spawn(world, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, s);
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!(world.getBlockEntity(pos) instanceof SacrificeAltarBlockEntity altar)) return;
        float f = altar.getEnergyCapacity() == 0 ? 0 : (float) altar.getEnergy() / altar.getEnergyCapacity();
        if (random.nextFloat() < 0.25f + 0.75f * f) {
            double a = random.nextDouble() * Math.PI * 2, r = 0.25 + random.nextDouble() * 0.2;
            world.addParticle(random.nextBoolean() ? AltarParticles.SOUL_WISP : AltarParticles.BLOOD_MOTE,
                    pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 0.95, pos.getZ() + 0.5 + Math.sin(a) * r, 0.0, 0.02 + 0.03 * f, 0.0);
        }
        if (random.nextInt(140) == 0) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, AltarSounds.ALTAR_AMBIENT, SoundCategory.BLOCKS, 0.35f, 0.9f + random.nextFloat() * 0.2f, false);
        }
    }
}
