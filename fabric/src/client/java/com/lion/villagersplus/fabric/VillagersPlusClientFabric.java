package com.lion.villagersplus.fabric;

import com.lion.villagersplus.client.screen.AlchemistTableScreen;
import com.lion.villagersplus.init.VPBlockEntityRenderers;
import com.lion.villagersplus.init.VPParticles;
import com.lion.villagersplus.init.VPScreens;
import com.lion.villagersplus.particles.BubbleParticle;
import com.lion.villagersplus.particles.ExperienceParticle;
import com.lion.villagersplus.platform.RegistryHelperClient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

/**
 * Client-side entry point. Block render layers are now expressed in the JSON
 * block models ({@code "render_type": "cutout_mipped"}) since
 * {@code fabric-blockrenderlayer-v1} no longer exists in MC 26.1.2.
 */
public class VillagersPlusClientFabric implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		VPBlockEntityRenderers.postInit();

		RegistryHelperClient.registerScreen(VPScreens.ALCHEMIST_TABLE_MENU, AlchemistTableScreen::new);

		ParticleProviderRegistry.getInstance().register(VPParticles.EXPERIENCE_PARTICLE, ExperienceParticle.ExperienceParticleFactory::new);
		ParticleProviderRegistry.getInstance().register(VPParticles.BUBBLE_PARTICLE, BubbleParticle.Factory::new);
	}
}
