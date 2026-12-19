package io.github.heidi.strangerthings;
import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.ModEntities;
import io.github.heidi.strangerthings.worldgen.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.*;

public class StrangerThingsTheUpsideDown implements ModInitializer {
	public static final String MOD_ID = "stranger-things-the-upside-down";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	@Override public void onInitialize() {
		ModBlocks.register();
		ModEntities.register();
		RiftCrackFeature.register();
		CrimsonTreeFeature.register();
		CreelHouseFeature.register();
		HawkinsLabFeature.register();
		MetroCityFeature.register();
		BossRotationManager.register();
	}
	public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }
}
