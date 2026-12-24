package org.mirror.relicgoety;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

final class EntityState<T> {
    private final Map<Entity, T> values = Collections.synchronizedMap(new WeakHashMap<>());
    private final String key;
    private final Codec<T> codec;
    private final Supplier<T> initial;

    EntityState(Supplier<T> initial) {
        this(null, null, initial);
    }

    EntityState(String name, Codec<T> codec, Supplier<T> initial) {
        this.key = "relicgoety:" + name;
        this.codec = codec;
        this.initial = initial;
    }

    T peek(Entity entity) {
        var value = values.get(entity);
        if (value == null && codec != null && entity.getPersistentData().contains(key)) {
            value = codec.parse(NbtOps.INSTANCE, entity.getPersistentData().get(key)).result().orElse(null);
            if (value != null) values.put(entity, value);
        }
        return value;
    }

    boolean has(Entity entity) {
        return peek(entity) != null;
    }

    T get(Entity entity) {
        var current = peek(entity);
        return current != null ? current : values.computeIfAbsent(entity, ignored -> initial.get());
    }

    void set(Entity entity, T value) {
        if (codec != null) {
            var tag = codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow(false, message -> {});
            entity.getPersistentData().put(key, tag);
        }
        values.put(entity, value);
    }

    T remove(Entity entity) {
        if (codec != null) entity.getPersistentData().remove(key);
        return values.remove(entity);
    }

    static void copyOnDeath(PlayerEvent.Clone event) {
        var old = event.getOriginal().getPersistentData();
        var copy = event.getEntity().getPersistentData();
        for (String key : old.getAllKeys()) {
            if (key.startsWith("relicgoety:")) copy.put(key, old.get(key).copy());
        }
    }
}
