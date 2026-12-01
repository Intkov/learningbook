package com.example.learningbook;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;


public class PortalLinks
extends PersistentState {
    private final Map<UUID, Link> links = new HashMap<UUID, Link>();

    public static PortalLinks get(MinecraftServer server) {
        return (PortalLinks)server.getOverworld().getPersistentStateManager().getOrCreate(PortalLinks::load, PortalLinks::new, "learningbook_portal_links");
    }

    public Link get(UUID id) {
        return this.links.get(id);
    }

    public void set(UUID id, Link link) {
        this.links.put(id, link);
        this.markDirty();
    }

    public static PortalLinks load(NbtCompound tag) {
        PortalLinks data = new PortalLinks();
        NbtList list = tag.getList("Links", 10);
        for (int i = 0; i < list.size(); ++i) {
            NbtCompound t = list.getCompound(i);
            data.links.put(t.getUuid("Id"), new Link(t.getString("Dim"), t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z"), t.getFloat("Yaw")));
        }
        return data;
    }

    public NbtCompound writeNbt(NbtCompound tag) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, Link> e : this.links.entrySet()) {
            NbtCompound t = new NbtCompound();
            t.putUuid("Id", e.getKey());
            t.putString("Dim", e.getValue().dimension());
            t.putDouble("X", e.getValue().x());
            t.putDouble("Y", e.getValue().y());
            t.putDouble("Z", e.getValue().z());
            t.putFloat("Yaw", e.getValue().yaw());
            list.add(t);
        }
        tag.put("Links", (NbtElement)list);
        return tag;
    }

    public record Link(String dimension, double x, double y, double z, float yaw) {
    }
}

