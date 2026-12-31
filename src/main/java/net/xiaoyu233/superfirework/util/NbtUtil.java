package net.xiaoyu233.superfirework.util;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;

import java.util.Optional;

public class NbtUtil {
    public static Optional<Double> getDouble(CompoundTag compound, String name){
        if (compound.contains(name, Tag.TAG_DOUBLE)){
            return Optional.of(compound.getDouble(name));
        }
        return Optional.empty();
    }

    public static Optional<Integer> getInt(CompoundTag compound, String name){
        if (compound.contains(name, Tag.TAG_INT)){
            return Optional.of(compound.getInt(name));
        }
        return Optional.empty();
    }

    public static Optional<IntList> getColor(CompoundTag compound, String name){
        if (compound.contains(name, Tag.TAG_INT_ARRAY)){
            return Optional.of(IntList.of(compound.getIntArray(name)));
        }
        return Optional.empty();
    }

    public static IntList ensureColor(IntList color, RandomSource random){
        if (color.isEmpty()){
            return FireworkUtil.getRandomSingleColor(random);
        }
        return color;
    }
}
