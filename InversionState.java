package de.babilon;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

/** Merkt sich, in welchen Doerfern der Inversion-Shop schon gebaut wurde. */
public class InversionState extends PersistentState {
    private final Set<Long> villages = new HashSet<>();

    public static final PersistentState.Type<InversionState> TYPE =
            new PersistentState.Type<>(InversionState::new, InversionState::read, null);

    public static InversionState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(TYPE, "babilon_inversion_shops");
    }

    public static InversionState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        InversionState state = new InversionState();
        for (long l : nbt.getLongArray("villages")) {
            state.villages.add(l);
        }
        return state;
    }

    public boolean has(long key) {
        return villages.contains(key);
    }

    public void add(long key) {
        villages.add(key);
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.putLongArray("villages", villages.stream().mapToLong(Long::longValue).toArray());
        return nbt;
    }
}
