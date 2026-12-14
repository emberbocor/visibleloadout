package io.github.emberbocor.visibleloadout;

import com.electronwill.nightconfig.core.file.FileConfig;
import com.mojang.logging.LogUtils;
import io.github.emberbocor.visibleloadout.platform.Services;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class VisibleLoadout {
    public static final String MODID = "visibleloadout";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static boolean enableFloatingTotem = true;

    private VisibleLoadout() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static void loadConfig() {
        var path = Services.PLATFORM.config().resolve("visibleloadout-server.toml");
        try (FileConfig file = FileConfig.of(path)) {
            file.load();
            if (!file.contains("enableFloatingTotem")) {
                file.set("enableFloatingTotem", true);
                file.save();
            }
            enableFloatingTotem = file.get("enableFloatingTotem");
        }
    }
}
