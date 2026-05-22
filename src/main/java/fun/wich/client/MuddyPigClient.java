package fun.wich.client;

import fun.wich.MuddyPigsMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.animal.pig.BabyPigModel;
import net.minecraft.client.model.animal.pig.ColdPigModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.BubbleParticle;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class MuddyPigClient implements ClientModInitializer {
	//Mud
	public static final ModelLayerLocation MUDDY_PIG_MUD = MakeModelLayer("muddy_pig_mud");
	public static final ModelLayerLocation MUDDY_PIG_MUD_BABY = MakeModelLayer("muddy_pig_mud_baby");
	public static final ModelLayerLocation MUDDY_PIG_MUD_COLD = MakeModelLayer("muddy_pig_mud_cold");
	//Flower
	public static final ModelLayerLocation MUDDY_PIG_FLOWER = MakeModelLayer("muddy_pig_flower");
	private static ModelLayerLocation MakeModelLayer(String id) {
		return new ModelLayerLocation(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, id), "main");
	}
	@Override
	public void onInitializeClient() {
		//Muddy Pigs
		ModelLayerRegistry.registerModelLayer(MUDDY_PIG_MUD, () -> PigModel.createBodyLayer(new CubeDeformation(0.1F)));
		ModelLayerRegistry.registerModelLayer(MUDDY_PIG_MUD_BABY, () -> BabyPigModel.createBodyLayer(new CubeDeformation(0.1F)));
		ModelLayerRegistry.registerModelLayer(MUDDY_PIG_MUD_COLD, () -> ColdPigModel.createBodyLayer(new CubeDeformation(0.1F)));
		//Flower
		ModelLayerRegistry.registerModelLayer(MUDDY_PIG_FLOWER, MuddyPigFlowerModel::getTexturedModelData);
		//Mud
		ParticleProviderRegistry PARTICLES = ParticleProviderRegistry.getInstance();
		PARTICLES.register(MuddyPigsMod.MUD_BUBBLE, BubbleParticle.Provider::new);
		PARTICLES.register(MuddyPigsMod.MUD_SPLASH, SplashParticle.Provider::new);
		PARTICLES.register(MuddyPigsMod.DRIPPING_MUD, ModBlockLeakParticle.DrippingMudFactory::new);
		PARTICLES.register(MuddyPigsMod.FALLING_MUD, ModBlockLeakParticle.FallingMudFactory::new);
		PARTICLES.register(MuddyPigsMod.DRIPPING_DRIPSTONE_MUD, ModBlockLeakParticle.DrippingDripstoneMudFactory::new);
		PARTICLES.register(MuddyPigsMod.FALLING_DRIPSTONE_MUD, ModBlockLeakParticle.FallingDripstoneMudFactory::new);
		//Fluid
		FluidRenderingRegistry.register(MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FLOWING_MUD_FLUID,
				new FluidModel.Unbaked(
						new Material(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "block/mud_still")),
						new Material(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "block/mud_flow")),
						new Material(Identifier.withDefaultNamespace("block/water_overlay")),
						BlockTintSources.constant(0xFF472804)));
	}
}
