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
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.particle.BubbleParticle;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import static fun.wich.MuddyPigsMod.GetId;

@Environment(EnvType.CLIENT)
public class MuddyPigClient implements ClientModInitializer {
	//Muddy Pigs
	public static Identifier MUDDY_PIG_MUD_ID = GetId("muddy_pig_mud");
	public static ModelLayerLocation MUDDY_PIG_MUD;
	public static Identifier MUDDY_PIG_MUD_BABY_ID = GetId("muddy_pig_mud_baby");
	public static ModelLayerLocation MUDDY_PIG_MUD_BABY;
	public static Identifier MUDDY_PIG_MUD_COLD_ID = GetId("muddy_pig_mud_cold");
	public static ModelLayerLocation MUDDY_PIG_MUD_COLD;
	//Flower
	public static Identifier MUDDY_PIG_FLOWER_ID = GetId("muddy_pig_flower");
	public static ModelLayerLocation MUDDY_PIG_FLOWER;
	public static ModelLayerLocation RegisterModelLayer(Identifier key, ModelLayerRegistry.TexturedLayerDefinitionProvider provider) {
		ModelLayerLocation modelLayer = new ModelLayerLocation(key, "main");
		ModelLayerRegistry.registerModelLayer(modelLayer, provider);
		return modelLayer;
	}
	public static void RegisterAll() {
		//Model Layers
		{
			//Muddy Pigs
			MUDDY_PIG_MUD = RegisterModelLayer(MUDDY_PIG_MUD_ID, () -> PigModel.createBodyLayer(new CubeDeformation(0.1F)));
			MUDDY_PIG_MUD_BABY = RegisterModelLayer(MUDDY_PIG_MUD_BABY_ID, () -> BabyPigModel.createBodyLayer(new CubeDeformation(0.1F)));
			MUDDY_PIG_MUD_COLD = RegisterModelLayer(MUDDY_PIG_MUD_COLD_ID, () -> ColdPigModel.createBodyLayer(new CubeDeformation(0.1F)));
			//Flower
			MUDDY_PIG_FLOWER = RegisterModelLayer(MUDDY_PIG_FLOWER_ID, MuddyPigFlowerModel::getTexturedModelData);
		}
		//Fluids
		{
			FluidRenderingRegistry.register(MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FLOWING_MUD_FLUID,
					new FluidModel.Unbaked(
							new Material(MuddyPigsMod.GetId("block/mud_still")),
							new Material(MuddyPigsMod.GetId("block/mud_flow")),
							new Material(Identifier.withDefaultNamespace("block/water_overlay")),
							BlockTintSources.constant(0xFF472804)));
		}
		//Particles
		{
			ParticleProviderRegistry PARTICLES = ParticleProviderRegistry.getInstance();
			PARTICLES.register(MuddyPigsMod.MUD_BUBBLE, BubbleParticle.Provider::new);
			PARTICLES.register(MuddyPigsMod.MUD_SPLASH, SplashParticle.Provider::new);
			PARTICLES.register(MuddyPigsMod.DRIPPING_MUD, MuddyPigDripParticle.MudHangProvider::new);
			PARTICLES.register(MuddyPigsMod.FALLING_MUD, MuddyPigDripParticle.MudFallProvider::new);
			PARTICLES.register(MuddyPigsMod.DRIPPING_DRIPSTONE_MUD, MuddyPigDripParticle.DripstoneMudHangProvider::new);
			PARTICLES.register(MuddyPigsMod.FALLING_DRIPSTONE_MUD, MuddyPigDripParticle.DripstoneMudFallProvider::new);
		}
		//Fluid
	}
	@Override
	public void onInitializeClient() {
		RegisterAll();
	}
}
