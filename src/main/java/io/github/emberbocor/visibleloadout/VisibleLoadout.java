package io.github.emberbocor.visibleloadout;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(VisibleLoadout.MODID)
public class VisibleLoadout {
    public static final String MODID = "visibleloadout";
    public static final Logger LOGGER = LogUtils.getLogger();

    public VisibleLoadout(IEventBus modEventBus, ModContainer modContainer) {
    }
}
