package io.github.emberbocor.visibleloadout;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum Gear {
    BACK_LEFT("back_left", "back"),
    BACK_RIGHT("back_right", "back"),
    WAIST_LEFT("waist_left", "waist"),
    WAIST_RIGHT("waist_right", "waist"),
    FLOATING("floating", "floating");

    private static final TagKey<Item> SHIELDS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/shield"));
    public final String key;
    public final String group;
    public final TagKey<Item> tag;

    Gear(String key, String group) {
        this.key = key;
        this.group = group;
        tag = TagKey.create(Registries.ITEM, VisibleLoadout.id(group + "_items"));
    }

    public boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && stack.is(tag);
    }

    public static boolean isShield(ItemStack stack) {
        return stack.is(Items.SHIELD) || stack.is(SHIELDS);
    }

    public boolean shieldConflict(Loadout data, ItemStack stack) {
        return ordinal() < 2 && isShield(stack) && isShield(data.get(1 - ordinal()));
    }
}
