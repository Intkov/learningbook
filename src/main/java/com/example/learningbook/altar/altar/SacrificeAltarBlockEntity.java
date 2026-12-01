package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarConfig;
import com.example.learningbook.altar.AltarParticles;
import com.example.learningbook.altar.AltarSounds;
import com.example.learningbook.altar.env.EnvCategory;
import com.example.learningbook.altar.env.EnvironmentReport;
import com.example.learningbook.altar.env.EnvironmentScanner;
import com.example.learningbook.altar.env.EnvironmentTier;
import com.example.learningbook.altar.influence.WorldInfluence;
import com.example.learningbook.altar.soul.SoulStorage;
import com.example.learningbook.altar.soul.SoulTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * State of one altar: souls per type, energy, environment quality and world-influence progress.
 * Everything is persisted in NBT and synchronised to clients (for the renderer and the HUD) with the standard
 * block-entity update packet, at most every 10 ticks and only when something changed.
 */
public class SacrificeAltarBlockEntity extends BlockEntity {
    private final SoulStorage souls = new SoulStorage();
    private int energy;
    private int tierOrdinal;
    private int envScore;
    private int[] catScores = new int[EnvCategory.values().length];
    private int converted;

    private long lastScan = Long.MIN_VALUE;
    private long lastSync;
    private boolean syncDirty;

    public SacrificeAltarBlockEntity(BlockPos pos, BlockState state) {
        super(AltarBlocks.ALTAR_BE, pos, state);
    }

    // ------------------------------------------------------------ accessors
    public SoulStorage getSouls() { return souls; }
    public int getEnergy() { return energy; }
    public EnvironmentTier getTier() { return EnvironmentTier.of(tierOrdinal); }
    public int getEnvScore() { return envScore; }
    public int[] getCategoryScores() { return catScores; }
    public int getConverted() { return converted; }

    public int getEnergyCapacity() {
        return AltarConfig.get().baseEnergyCapacity * getTier().energyCapacityMul;
    }

    public int getSoulCapacity() {
        return AltarConfig.get().baseSoulCapacity + getTier().soulCapacityBonus;
    }

    public boolean isInfluenceSaturated() {
        return converted >= AltarConfig.get().maxConvertedPerAltar;
    }

    // ------------------------------------------------------------ souls & energy (server side)
    /** @return number of souls actually stored. Also grants deposit energy scaled by the tier. */
    public int depositSouls(Identifier type, int amount) {
        int accepted = souls.add(type, amount, getSoulCapacity());
        if (accepted > 0) {
            addEnergy(Math.round(accepted * SoulTypes.getOrUnknown(type).depositEnergy() * getTier().depositEnergyMul));
            changed();
        }
        return accepted;
    }

    public int withdrawSouls(Identifier type, int amount) {
        int removed = souls.remove(type, amount);
        if (removed > 0) changed();
        return removed;
    }

    /** @param simulate true = only check, do not remove. */
    public boolean consumeSouls(Map<Identifier, Integer> cost, boolean simulate) {
        for (Map.Entry<Identifier, Integer> e : cost.entrySet()) {
            if (souls.get(e.getKey()) < e.getValue()) return false;
        }
        if (!simulate) {
            for (Map.Entry<Identifier, Integer> e : cost.entrySet()) souls.remove(e.getKey(), e.getValue());
            changed();
        }
        return true;
    }

    public void addEnergy(int amount) {
        if (amount <= 0) return;
        int before = energy;
        energy = Math.min(getEnergyCapacity(), energy + amount);
        if (energy != before) changed();
    }

    public boolean hasEnergy(int amount) { return energy >= amount; }

    public boolean consumeEnergy(int amount) {
        if (energy < amount) return false;
        energy -= amount;
        changed();
        return true;
    }

    public void addConverted(int n) {
        converted += n;
        changed();
    }

    private void changed() {
        markDirty();
        syncDirty = true;
    }

    /** Forces a re-scan on the next tick (called after interaction). */
    public void requestScan() { lastScan = Long.MIN_VALUE; }

    // ------------------------------------------------------------ ticking
    public static void serverTick(World world, BlockPos pos, BlockState state, SacrificeAltarBlockEntity be) {
        if (!(world instanceof ServerWorld sw)) return;
        long t = sw.getTime();
        AltarConfig cfg = AltarConfig.get();

        if (be.lastScan == Long.MIN_VALUE || t - be.lastScan >= cfg.scanIntervalTicks) {
            be.lastScan = t;
            be.applyReport(sw, pos, EnvironmentScanner.scan(sw, pos));
        }
        EnvironmentTier tier = be.getTier();

        if (t % 20 == 0 && tier.regenPerSecond > 0 && be.energy < be.getEnergyCapacity()) {
            be.addEnergy(tier.regenPerSecond);
        }

        if (cfg.enableWorldInfluence && !be.isInfluenceSaturated() && t % tier.influenceInterval == 0
                && be.energy >= be.getEnergyCapacity() / 10) {
            int changes = WorldInfluence.step(sw, pos, be, tier);
            if (changes > 0) {
                sw.playSound(null, pos, AltarSounds.ALTAR_INFLUENCE, SoundCategory.BLOCKS, 0.5f, 0.8f + sw.random.nextFloat() * 0.4f);
            }
        }

        if (be.syncDirty && t - be.lastSync >= 10) {
            be.syncDirty = false;
            be.lastSync = t;
            sw.updateListeners(pos, state, state, Block.NOTIFY_LISTENERS);
        }
    }

    private void applyReport(ServerWorld sw, BlockPos pos, EnvironmentReport r) {
        boolean tierChanged = r.tier().ordinal() != tierOrdinal;
        boolean up = r.tier().ordinal() > tierOrdinal;
        boolean scoreChanged = r.score() != envScore;
        tierOrdinal = r.tier().ordinal();
        envScore = r.score();
        catScores = r.categoryScores().clone();
        if (energy > getEnergyCapacity()) energy = getEnergyCapacity();
        if (tierChanged || scoreChanged) changed();
        if (up) {
            sw.playSound(null, pos, AltarSounds.ALTAR_TIER_UP, SoundCategory.BLOCKS, 0.9f, 1.0f);
            sw.spawnParticles(AltarParticles.SOUL_WISP, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.5, 0.4, 0.5, 0.05);
            Text msg = Text.translatable("message.learningbook.altar.tier_up", Text.translatable(r.tier().translationKey()));
            for (ServerPlayerEntity p : sw.getPlayers(pl -> pl.squaredDistanceTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 100)) {
                p.sendMessage(msg, true);
            }
        }
    }

    // ------------------------------------------------------------ persistence & sync
    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        souls.write(nbt);
        nbt.putInt("Energy", energy);
        nbt.putInt("Tier", tierOrdinal);
        nbt.putInt("Score", envScore);
        nbt.putIntArray("Cats", catScores);
        nbt.putInt("Converted", converted);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        souls.read(nbt);
        energy = nbt.getInt("Energy");
        tierOrdinal = nbt.getInt("Tier");
        envScore = nbt.getInt("Score");
        int[] c = nbt.getIntArray("Cats");
        catScores = new int[EnvCategory.values().length];
        System.arraycopy(c, 0, catScores, 0, Math.min(c.length, catScores.length));
        converted = nbt.getInt("Converted");
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
