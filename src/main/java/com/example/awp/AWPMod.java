package com.example.awp;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AWPMod implements ModInitializer {
    public static final String MOD_ID = "awp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Atmosphere World Panel loaded!");
    }
}
