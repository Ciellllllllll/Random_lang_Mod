package com.randomlangmod.forge.item;

import com.randomlangmod.forge.config.ForgeRandomLangConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeRandomItemImages {
    private static final List<Item> ITEM_POOL = new ArrayList<>();
    private static final Map<Item, ItemStack> STACK_CACHE = new ConcurrentHashMap<>();

    private ForgeRandomItemImages() {
    }

    public static void rebuildPool() {
        ITEM_POOL.clear();
        STACK_CACHE.clear();

        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = item.getDefaultInstance();
            if (!stack.isEmpty()) {
                ITEM_POOL.add(item);
            }
        }
    }

    public static void clearCache() {
        STACK_CACHE.clear();
    }

    public static ItemStack replacementFor(ItemStack original) {
        if (!ForgeRandomLangConfig.get().randomizeItemImages || original.isEmpty() || ITEM_POOL.isEmpty()) {
            return original;
        }

        return STACK_CACHE.computeIfAbsent(original.getItem(), item -> {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            Random random = new Random(id.toString().hashCode() * 31L + 0xBB67AE8584CAA73BL);
            Item replacement = ITEM_POOL.get(random.nextInt(ITEM_POOL.size()));
            return replacement.getDefaultInstance();
        });
    }
}
