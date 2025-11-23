package dev.kuylar.lvbwmgto;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Lvbwmgto implements ModInitializer {

	public static final String MOD_ID = "lvbwmgto";
	public static Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	@Override
	public void onInitialize() {
		LOGGER.info("Letting villagers breed with mobGriefing turned off!!!");
	}
}
