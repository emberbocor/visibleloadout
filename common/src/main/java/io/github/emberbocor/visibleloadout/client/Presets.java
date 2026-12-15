package io.github.emberbocor.visibleloadout.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.VisibleLoadout;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class Presets {
    public record Transform(Vec3 position, Vec3 rotation, float scale, boolean mirror, ItemDisplayContext context,
                            float speed, float amplitude, float distance) {
        Transform overlay(JsonObject json) {
            if (json == null) return this;
            return new Transform(vector(json, "position", position), vector(json, "rotation", rotation),
                    number(json, "scale", scale), json.has("mirror") ? json.get("mirror").getAsBoolean() : mirror,
                    json.has("context") ? ItemDisplayContext.valueOf(json.get("context").getAsString().toUpperCase(Locale.ROOT)) : context,
                    number(json, "speed", speed), number(json, "amplitude", amplitude), number(json, "distance", distance));
        }

        private static Vec3 vector(JsonObject json, String key, Vec3 fallback) {
            if (!json.has(key)) return fallback;
            var array = json.getAsJsonArray(key);
            return new Vec3(array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble());
        }

        private static float number(JsonObject json, String key, float fallback) {
            return json.has(key) ? json.get(key).getAsFloat() : fallback;
        }
    }

    private record Key(String item, Gear gear, String category) {}

    private static final Map<Key, Transform> CACHE = new HashMap<>();
    private static JsonObject definitions;

    private Presets() {}

    public static void reload(ResourceManager manager) {
        definitions = new JsonObject();
        CACHE.clear();
        for (var resource : manager.getResourceStack(VisibleLoadout.id("loadout.json"))) {
            try (var reader = resource.openAsReader()) {
                merge(definitions, JsonParser.parseReader(reader).getAsJsonObject());
            } catch (RuntimeException | IOException ex) {
                VisibleLoadout.LOGGER.warn("Invalid loadout.json in {}", resource.sourcePackId(), ex);
            }
        }
    }

    private static void merge(JsonObject target, JsonObject source) {
        source.entrySet().forEach(entry -> {
            String name = entry.getKey();
            var value = entry.getValue();
            if (value.isJsonObject() && target.has(name) && target.get(name).isJsonObject()) {
                merge(target.getAsJsonObject(name), value.getAsJsonObject());
            } else target.add(name, value);
        });
    }

    public static Transform resolve(Gear gear, ItemStack stack) {
        if (definitions == null) reload(Minecraft.getInstance().getResourceManager());
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return CACHE.computeIfAbsent(new Key(id, gear, category(gear, stack)), Presets::create);
    }

    private static Transform create(Key key) {
        Gear gear = key.gear;
        Transform result = new Transform(Vec3.ZERO, Vec3.ZERO, 1, gear == Gear.BACK_RIGHT || gear == Gear.WAIST_RIGHT,
                ItemDisplayContext.NONE, 0.08F, 0.075F, 0.18F);
        try {
            var presets = definitions.getAsJsonObject("presets");
            if (presets != null) {
                result = result.overlay(presets.getAsJsonObject(gear.group));
                if (key.category.equals("waist_axe")) result = result.overlay(presets.getAsJsonObject("waist_blade"));
                result = result.overlay(presets.getAsJsonObject(key.category));
                if (gear == Gear.BACK_RIGHT && key.category.equals("shield")) {
                    // Lean the plate the other way without turning its banner inward.
                    Vec3 r = result.rotation;
                    result = new Transform(result.position, new Vec3(r.x, r.y, -r.z), result.scale,
                            result.mirror, result.context, result.speed, result.amplitude, result.distance);
                }
            }
            var items = definitions.getAsJsonObject("items");
            if (items != null && items.has(key.item)) {
                var item = items.getAsJsonObject(key.item);
                result = result.overlay(item).overlay(item.getAsJsonObject(gear.key));
            }
        } catch (RuntimeException ex) {
            VisibleLoadout.LOGGER.warn("Invalid visual override for {}", key, ex);
        }
        return result;
    }

    private static String category(Gear gear, ItemStack stack) {
        if (gear == Gear.FLOATING) return stack.is(Items.TRIDENT) ? "floating_trident" : "floating";
        if (gear.ordinal() < 2) {
            if (Gear.isShield(stack)) return "shield";
            if (stack.is(Items.TRIDENT)) return "back_trident";
            if (stack.is(ItemTags.SPEARS)) return "back_spear";
            if (stack.is(Items.BOW) || stack.is(Items.CROSSBOW)) return "ranged";
            if (stack.is(ItemTags.SWORDS)) return "back_sword";
            if (stack.is(ItemTags.AXES)) return "back_axe";
            if (stack.is(ItemTags.HOES)) return "back_hoe";
            if (stack.is(Items.FISHING_ROD)) return "fishing_rod";
            return "back";
        }
        if (stack.is(Items.LANTERN) || stack.is(Items.SOUL_LANTERN)) return "lantern";
        if (stack.is(ItemTags.SWORDS)) return "waist_blade";
        if (stack.is(ItemTags.AXES)) return "waist_axe";
        if (stack.is(Items.SHEARS)) return "shears";
        if (stack.is(Items.SPYGLASS)) return "spyglass";
        if (stack.is(Items.GOAT_HORN)) return "goat_horn";
        if (stack.is(Items.LEAD)) return "lead";
        return "waist";
    }
}
