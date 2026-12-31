package net.xiaoyu233.superfirework.util;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;
import net.xiaoyu233.superfirework.Superfirework;
import net.xiaoyu233.superfirework.particle.ExplosionTypes;

public class FireworkUtil {
    public static CompoundTag getRandomFireworkTag(RandomSource rand){
        CompoundTag fireworkNBT = new CompoundTag();
        fireworkNBT.putInt("LifeTime",30 + rand.nextInt(20));
        CompoundTag fireworksItem = new CompoundTag();
        fireworksItem.putString("id", Superfirework.MOD_ID + ":super_firework");
        fireworksItem.putInt("Count",1);
        CompoundTag tag = new CompoundTag();
        CompoundTag fireworks = new CompoundTag();
        ListTag explosions = new ListTag();
        CompoundTag singleExplosions = new CompoundTag();
        CompoundTag particleConfig = new CompoundTag();
        singleExplosions.putInt("speed", 1 + rand.nextInt(4));
        CompoundTag shape = new CompoundTag();
        shape.putString("type", Util.getRandom(ExplosionTypes.NORMAL_EXPLOSION_TYPES, rand).getName());
        shape.put("config", new CompoundTag());
        singleExplosions.put("shape", shape);
        IntArrayTag colors = new IntArrayTag(new int[]{getRandomColor(rand)});
        particleConfig.put("colors",colors);
        particleConfig.putBoolean("explode",rand.nextBoolean());
        boolean trail = rand.nextBoolean();
        particleConfig.putBoolean("trail", trail);
        int size = 1 + rand.nextInt(15);
        if (trail) size /= 2;
        singleExplosions.putInt("size", size);
        if (rand.nextBoolean()){
            IntArrayTag fadeColors = new IntArrayTag(new int[]{getRandomColor(rand)});
            particleConfig.put("fade_colors",fadeColors);
        }
        singleExplosions.put("particle",particleConfig);
        explosions.add(singleExplosions);
        fireworks.put("explosions",explosions);
        tag.put(Superfirework.MOD_ID + ":super_firework",fireworks);
        fireworksItem.put("components",tag);
        fireworkNBT.put("FireworksItem",fireworksItem);
        return fireworkNBT;
    }

    public static int getRandomColor(RandomSource rand){
        int r = rand.nextInt(255);
        int g = rand.nextInt(255);
        int b = rand.nextInt(255);
        return (r << 16) + (g << 8) + b;
    }

    public static IntList getRandomSingleColor(RandomSource random){
        return IntList.of(getRandomColor(random));
    }
}
