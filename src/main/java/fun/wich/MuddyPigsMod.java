package fun.wich;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

public class MuddyPigsMod implements ModInitializer {
	public static final String MOD_ID = "wich";
	//Resource Keys
	public static Identifier GetId(final String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
	public static <T> ResourceKey<T> GetKey(final ResourceKey<? extends Registry<T>> registryName, final String path) {
		return ResourceKey.create(registryName, GetId(path));
	}
	//Fluids
	public static ResourceKey<Fluid> STILL_MUD_FLUID_ID = GetKey(Registries.FLUID, "still_mud");
	public static FlowingFluid STILL_MUD_FLUID;
	public static ResourceKey<Fluid> FLOWING_MUD_FLUID_ID = GetKey(Registries.FLUID, "flowing_mud");
	public static FlowingFluid FLOWING_MUD_FLUID;
	//Blocks
	public static ResourceKey<Block> MUD_FLUID_BLOCK_ID = GetKey(Registries.BLOCK, "mud_fluid_block");
	public static Block MUD_FLUID_BLOCK;
	public static ResourceKey<Block> MUD_CAULDRON_ID = GetKey(Registries.BLOCK, "mud_cauldron");
	public static Block MUD_CAULDRON;
	//Items
	public static ResourceKey<Item> MUD_BUCKET_ID = GetKey(Registries.ITEM, "mud_bucket");
	public static Item MUD_BUCKET;
	//Sounds
	public static ResourceKey<SoundEvent> ENTITY_PIG_MUDDY_BLOOM_ID = GetKey(Registries.SOUND_EVENT, "entity.pig.muddy.bloom");
	public static SoundEvent ENTITY_PIG_MUDDY_BLOOM;
	public static ResourceKey<SoundEvent> ENTITY_PIG_MUDDY_SHEAR_ID = GetKey(Registries.SOUND_EVENT, "entity.pig.muddy.shear");
	public static SoundEvent ENTITY_PIG_MUDDY_SHEAR;
	public static ResourceKey<SoundEvent> ENTITY_PIG_MUDDY_WALLOW_ID = GetKey(Registries.SOUND_EVENT, "entity.pig.muddy.wallow");
	public static SoundEvent ENTITY_PIG_MUDDY_WALLOW;
	//Tags
	public static final TagKey<Fluid> TAG_MUD = TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(MOD_ID, "mud"));
	//Particles
	public static ResourceKey<ParticleType<?>> MUD_BUBBLE_ID = GetKey(Registries.PARTICLE_TYPE, "mud_bubble");
	public static SimpleParticleType MUD_BUBBLE;
	public static ResourceKey<ParticleType<?>> MUD_SPLASH_ID = GetKey(Registries.PARTICLE_TYPE, "mud_splash");
	public static SimpleParticleType MUD_SPLASH;
	public static ResourceKey<ParticleType<?>> DRIPPING_MUD_ID = GetKey(Registries.PARTICLE_TYPE, "dripping_mud");
	public static SimpleParticleType DRIPPING_MUD;
	public static ResourceKey<ParticleType<?>> FALLING_MUD_ID = GetKey(Registries.PARTICLE_TYPE, "falling_mud");
	public static SimpleParticleType FALLING_MUD;
	public static ResourceKey<ParticleType<?>> DRIPPING_DRIPSTONE_MUD_ID = GetKey(Registries.PARTICLE_TYPE, "dripping_dripstone_mud");
	public static SimpleParticleType DRIPPING_DRIPSTONE_MUD;
	public static ResourceKey<ParticleType<?>> FALLING_DRIPSTONE_MUD_ID = GetKey(Registries.PARTICLE_TYPE, "falling_dripstone_mud");
	public static SimpleParticleType FALLING_DRIPSTONE_MUD;
	//Registration
	public static <T extends Fluid> T RegisterFluid(final ResourceKey<Fluid> key, final T fluid) {
		return Registry.register(BuiltInRegistries.FLUID, key, fluid);
	}
	public static Block RegisterBlock(final ResourceKey<Block> key, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}
	public static Item RegisterItem(final ResourceKey<Item> key, final Function<Item.Properties, Item> itemFactory, final Item.Properties settings) {
		return Registry.register(BuiltInRegistries.ITEM, key, itemFactory.apply(settings.setId(key)));
	}
	private static SoundEvent RegisterSound(final ResourceKey<SoundEvent> key) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, key, SoundEvent.createVariableRangeEvent(key.identifier()));
	}
	public static SimpleParticleType RegisterParticle(final ResourceKey<ParticleType<?>> key, final boolean alwaysSpawn) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, key, FabricParticleTypes.simple(alwaysSpawn));
	}
	public static void RegisterAll() {
		//Fluids
		{
			STILL_MUD_FLUID = RegisterFluid(STILL_MUD_FLUID_ID, new MudFluid.Still());
			FLOWING_MUD_FLUID = RegisterFluid(FLOWING_MUD_FLUID_ID, new MudFluid.Flowing());
		}
		//Blocks
		{
			MUD_FLUID_BLOCK = RegisterBlock(MUD_FLUID_BLOCK_ID,
					settings -> new LiquidBlock(STILL_MUD_FLUID, settings),
					BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).replaceable().noCollision()
							.strength(100.0F).pushReaction(PushReaction.POPPED).noLootTable()
							.liquid().sound(SoundType.EMPTY)
			);
			MUD_CAULDRON = RegisterBlock(MUD_CAULDRON_ID, MudCauldronBlock::new, Block.Properties.ofFullCopy(Blocks.CAULDRON));
			Item.BY_BLOCK.put(MUD_CAULDRON, Items.CAULDRON);
		}
		//Items
		{
			MUD_BUCKET = RegisterItem(MUD_BUCKET_ID,
					settings -> new BucketItem(STILL_MUD_FLUID, settings),
					new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));
			CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(itemGroup -> itemGroup.accept(MUD_BUCKET));
			DispenserBlock.registerBehavior(MUD_BUCKET, new DefaultDispenseItemBehavior() {
				private final DefaultDispenseItemBehavior fallback = new DefaultDispenseItemBehavior();
				@Override
				public @NonNull ItemStack execute(@NonNull BlockSource pointer, @NonNull ItemStack stack) {
					DispensibleContainerItem fluidModificationItem = (DispensibleContainerItem)stack.getItem();
					BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
					Level world = pointer.level();
					if (fluidModificationItem.emptyContents(null, world, blockPos, null)) {
						fluidModificationItem.checkExtraContent(null, world, stack, blockPos);
						return this.consumeWithRemainder(pointer, stack, new ItemStack(Items.BUCKET));
					}
					return this.fallback.dispense(pointer, stack);
				}
			});
		}
		//Sounds
		{
			ENTITY_PIG_MUDDY_BLOOM = RegisterSound(ENTITY_PIG_MUDDY_BLOOM_ID);
			ENTITY_PIG_MUDDY_SHEAR = RegisterSound(ENTITY_PIG_MUDDY_SHEAR_ID);
			ENTITY_PIG_MUDDY_WALLOW = RegisterSound(ENTITY_PIG_MUDDY_WALLOW_ID);
		}
		//Particles
		{
			MUD_BUBBLE = RegisterParticle(MUD_BUBBLE_ID, false);
			MUD_SPLASH = RegisterParticle(MUD_SPLASH_ID, false);
			DRIPPING_MUD = RegisterParticle(DRIPPING_MUD_ID, false);
			FALLING_MUD = RegisterParticle(FALLING_MUD_ID, false);
			DRIPPING_DRIPSTONE_MUD = RegisterParticle(DRIPPING_DRIPSTONE_MUD_ID, false);
			FALLING_DRIPSTONE_MUD = RegisterParticle(FALLING_DRIPSTONE_MUD_ID, false);
		}
	}

	@Override
	public void onInitialize() {
		RegisterAll();
		//Modify Cauldron Behavior
		MudCauldronBlock.MUD_CAULDRON_BEHAVIOR.put(Items.BUCKET,
				(state, level, pos, player, hand, itemInHand)
						-> CauldronInteractions.fillBucket(state, level, pos, player, hand, itemInHand,
						new ItemStack(MUD_BUCKET), _ -> true, SoundEvents.BUCKET_FILL)
		);
		CauldronInteractions.addDefaultInteractions(MudCauldronBlock.MUD_CAULDRON_BEHAVIOR);
		for (CauldronInteraction.Dispatcher dispatcher : CauldronInteractions.ID_MAPPER.values()) {
			dispatcher.put(MUD_BUCKET, MudCauldronBlock::tryFillWithMud);
		}
	}
}