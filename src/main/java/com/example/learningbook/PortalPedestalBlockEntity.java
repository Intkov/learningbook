package com.example.learningbook;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;


public class PortalPedestalBlockEntity
extends BlockEntity {
    public static final int MAX = 6;
    private int placed = 0;
    private boolean opened = false;

    public PortalPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(LearningBookMod.PORTAL_PEDESTAL_BE, pos, state);
    }

    public int getPlaced() {
        return this.placed;
    }

    public boolean isOpened() {
        return this.opened;
    }

    public void setPlaced(int placed) {
        this.placed = Math.max(0, Math.min(6, placed));
        this.sync();
    }

    public void setOpened(boolean opened) {
        this.opened = opened;
        this.sync();
    }

    private void sync() {
        this.markDirty();
        if (this.world != null) {
            this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), 3);
        }
    }

    protected void writeNbt(NbtCompound tag) {
        super.writeNbt(tag);
        tag.putInt("Placed", this.placed);
        tag.putBoolean("Opened", this.opened);
    }

    public void readNbt(NbtCompound tag) {
        super.readNbt(tag);
        this.placed = tag.getInt("Placed");
        this.opened = tag.getBoolean("Opened");
    }

    public NbtCompound toInitialChunkDataNbt() {
        return this.createNbt();
    }

    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create((BlockEntity)this);
    }
}

