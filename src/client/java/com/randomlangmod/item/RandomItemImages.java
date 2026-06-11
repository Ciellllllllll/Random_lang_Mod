package com.randomlangmod.item;

import com.randomlangmod.config.RandomLangConfig;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public final class RandomItemImages {
    private static final List<Item> ITEM_POOL = new ArrayList<>();
    private static final Map<Item, ItemStack> STACK_CACHE = new ConcurrentHashMap<>();

    private RandomItemImages() {
    }

    public static void rebuildPool() {
        ITEM_POOL.clear();
        STACK_CACHE.clear();

        for (Item item : Registries.ITEM) {
            ItemStack stack = item.getDefaultStack();
            if (!stack.isEmpty()) {
                ITEM_POOL.add(item);
            }
        }
    }

    public static void clearCache() {
        STACK_CACHE.clear();
    }

    public static ItemStack replacementFor(ItemStack original) {
        if (!RandomLangConfig.get().randomizeItemImages || original.isEmpty() || ITEM_POOL.isEmpty()) {
            return original;
        }

        return STACK_CACHE.computeIfAbsent(original.getItem(), item -> {
            Identifier id = Registries.ITEM.getId(item);
            Random random = new Random(id.toString().hashCode() * 31L + 0xBB67AE8584CAA73BL);
            Item replacement = ITEM_POOL.get(random.nextInt(ITEM_POOL.size()));
            return replacement.getDefaultStack();
        });
    }
}
