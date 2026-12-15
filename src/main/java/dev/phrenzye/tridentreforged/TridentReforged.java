package dev.phrenzye.tridentreforged;

import net.fabricmc.api.ModInitializer;
import dev.phrenzye.tridentreforged.config.TridentReforgedConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TridentReforged implements ModInitializer {
    public static final String MOD_ID = "trident_reforged";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        TridentReforgedConfig.load();
        LOGGER.info("Trident Reforged initialized.");
    }
}
