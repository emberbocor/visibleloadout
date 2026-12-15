package io.github.emberbocor.visibleloadout.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.github.emberbocor.visibleloadout.VisibleLoadout;
import io.github.emberbocor.visibleloadout.platform.Services;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

public final class ClientConfig {
    public enum Elytra { HIDE, FOLDED, ALWAYS }
    public enum Cape { OUTSIDE, HIDE_CAPE, HIDE_BACK }

    public record Floating(double maxLagFlying, double maxLagSprinting, double maxLagSwimming, double maxLagOther,
                           double followDelay, boolean firstPersonVisible, double amplitudeMultiplier, double speedMultiplier) {}

    private static final Gson JSON = new GsonBuilder().serializeNulls().setPrettyPrinting().create();
    private static final Path FILE = Services.PLATFORM.config().resolve("visibleloadout-client.json");
    public static final ClientConfig INSTANCE = read();

    public boolean panelOpen;
    public final Elytra elytra;
    public final Cape cape;
    public final boolean hideBack;
    public final boolean hideWhileSleeping;
    public final boolean hideWaistWhileRiding;
    public final Floating floating;

    // Keep unknown keys, including nested keys and explicit nulls, across panel saves.
    private final JsonObject document;
    private String original;
    private boolean writable;

    private ClientConfig(JsonObject root) {
        document = root;
        panelOpen = flag(root, "panelOpen", false);
        elytra = choice(root, "elytra", Elytra.FOLDED);
        cape = choice(root, "cape", Cape.OUTSIDE);
        hideBack = flag(root, "hideBack", false);
        hideWhileSleeping = flag(root, "hideWhileSleeping", false);
        hideWaistWhileRiding = flag(root, "hideWaistWhileRiding", false);

        JsonObject values;
        if (root.get("floating") instanceof JsonObject object) {
            values = object;
        } else {
            values = new JsonObject();
            root.add("floating", values);
        }
        floating = new Floating(
                number(values, "maxLagFlying", 7.0, 16.0),
                number(values, "maxLagSprinting", 5.0, 16.0),
                number(values, "maxLagSwimming", 5.0, 16.0),
                number(values, "maxLagOther", 5.0, 16.0),
                number(values, "followDelay", 0.30, 2.0),
                flag(values, "firstPersonVisible", true),
                multiplier(values, "amplitudeMultiplier"),
                multiplier(values, "speedMultiplier"));
    }

    private static boolean flag(JsonObject object, String key, boolean fallback) {
        JsonElement value = object.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
            return value.getAsBoolean();
        }
        object.addProperty(key, fallback);
        return fallback;
    }

    private static <T extends Enum<T>> T choice(JsonObject object, String key, T fallback) {
        JsonElement value = object.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            for (T option : fallback.getDeclaringClass().getEnumConstants()) {
                if (option.name().equals(value.getAsString())) return option;
            }
        }
        object.addProperty(key, fallback.name());
        return fallback;
    }

    private static double numericValue(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                ? value.getAsDouble() : Double.NaN;
    }

    private static double number(JsonObject object, String key, double fallback, double maximum) {
        double value = numericValue(object, key);
        if (Double.isFinite(value) && value >= 0 && value <= maximum) return value;
        double corrected = Double.isFinite(value) ? Math.max(0.0, Math.min(value, maximum)) : fallback;
        object.addProperty(key, corrected);
        return corrected;
    }

    private static double multiplier(JsonObject object, String key) {
        double value = numericValue(object, key);
        if (Double.isFinite(value) && value >= 0) return value;
        object.addProperty(key, 1.0);
        return 1.0;
    }

    private static ClientConfig read() {
        try {
            String original = Files.notExists(FILE, LinkOption.NOFOLLOW_LINKS) ? null : Files.readString(FILE);
            JsonObject root = new JsonObject();
            if (original != null) {
                // Read directly through the adapter to avoid Gson's lenient fromJson mode.
                try (var reader = new JsonReader(new StringReader(original))) {
                    JsonElement parsed = JSON.getAdapter(JsonElement.class).read(reader);
                    if (!(parsed instanceof JsonObject object) || reader.peek() != JsonToken.END_DOCUMENT) {
                        throw new IOException("Expected one JSON object");
                    }
                    root = object;
                }
            }
            JsonObject before = root.deepCopy();
            ClientConfig config = new ClientConfig(root);
            config.original = original;
            config.writable = true;
            if (!root.equals(before)) config.save();
            return config;
        } catch (IOException | RuntimeException ex) {
            VisibleLoadout.LOGGER.warn("Cannot read {}. Using defaults without saving until restart.", FILE, ex);
            return new ClientConfig(new JsonObject());
        }
    }

    public void save() {
        if (!writable) return;
        document.addProperty("panelOpen", panelOpen);
        try {
            String updated = JSON.toJson(document);
            if (updated.equals(original)) return;
            if (original == null) {
                Files.writeString(FILE, updated, StandardOpenOption.CREATE_NEW);
            } else {
                if (!original.equals(Files.readString(FILE))) {
                    writable = false;
                    VisibleLoadout.LOGGER.warn("{} changed outside the game. Preserving it until restart.", FILE);
                    return;
                }
                Path temp = Files.createTempFile(FILE.getParent(), "visibleloadout-", ".tmp");
                try {
                    Files.writeString(temp, updated);
                    Files.move(temp, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(temp);
                }
            }
            original = updated;
        } catch (IOException | RuntimeException ex) {
            writable = false;
            VisibleLoadout.LOGGER.warn("Cannot save {}. Further saves disabled until restart.", FILE, ex);
        }
    }
}
