package io.github.emberbocor.visibleloadout.platform;

import java.util.ServiceLoader;

public final class Services {
    public static final PlatformHelper PLATFORM = ServiceLoader.load(PlatformHelper.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Visible Loadout platform helper found"));

    private Services() {
    }
}
