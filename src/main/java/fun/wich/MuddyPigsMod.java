package fun.wich;

import fun.wich.mixin.CauldronInteractionDispatcherAccessor;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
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
	public static final SimpleParticleType MUD_BUBBLE = FabricParticleTypes.simple(false);
	public static final SimpleParticleType MUD_SPLASH = FabricParticleTypes.simple(false);
	public static final SimpleParticleType DRIPPING_MUD = FabricParticleTypes.simple(false);
	public static final SimpleParticleType FALLING_MUD = FabricParticleTypes.simple(false);
	public static final SimpleParticleType DRIPPING_DRIPSTONE_MUD = FabricParticleTypes.simple(false);
	public static final SimpleParticleType FALLING_DRIPSTONE_MUD = FabricParticleTypes.simple(false);
	public static final FlowingFluid STILL_MUD_FLUID = register("still_mud",new MudFluid.Still());
	public static final FlowingFluid FLOWING_MUD_FLUID = register("flowing_mud", new MudFluid.Flowing());
	public static <T extends Fluid> T register(String name, T fluid) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
		Registry.register(BuiltInRegistries.FLUID, id, fluid);
		return fluid;
	}
	public static final Block MUD_FLUID_BLOCK = register(
			"mud_fluid_block",
			settings -> new LiquidBlock(STILL_MUD_FLUID, settings),
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_BROWN)
					.replaceable()
					.noCollision()
					.strength(100.0F)
					.pushReaction(PushReaction.DESTROY)
					.noLootTable()
					.liquid()
					.sound(SoundType.EMPTY)
	);
	public static final Block MUD_CAULDRON = register("mud_cauldron", MudCauldronBlock::new, Block.Properties.ofFullCopy(Blocks.CAULDRON));
	public static Block register(String name, Function<Block.Properties, Block> blockFactory, Block.Properties settings) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name));
		Block block = blockFactory.apply(settings.setId(key));
		Registry.register(BuiltInRegistries.BLOCK, key, block);
		return block;
	}
	public static final Item MUD_BUCKET = register("mud_bucket", settings -> new BucketItem(STILL_MUD_FLUID, settings), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));
	public static Item register(String name, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
		Item item = itemFactory.apply(settings.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}
	public static final SoundEvent ENTITY_PIG_MUDDY_BLOOM = register("entity.pig.muddy.bloom");
	public static final SoundEvent ENTITY_PIG_MUDDY_SHEAR = register("entity.pig.muddy.shear");
	public static final SoundEvent ENTITY_PIG_MUDDY_WALLOW = register("entity.pig.muddy.wallow");
	private static SoundEvent register(String path) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}
	public static final TagKey<Fluid> TAG_MUD = TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(MOD_ID, "mud"));
	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "mud_bubble"), MUD_BUBBLE);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "mud_splash"), MUD_SPLASH);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "dripping_mud"), DRIPPING_MUD);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "falling_mud"), FALLING_MUD);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "dripping_dripstone_mud"), DRIPPING_DRIPSTONE_MUD);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "falling_dripstone_mud"), FALLING_DRIPSTONE_MUD);
		Item.BY_BLOCK.put(MUD_CAULDRON, Items.CAULDRON);
		((CauldronInteractionDispatcherAccessor)CauldronInteractions.EMPTY).GetItems().put(MuddyPigsMod.MUD_BUCKET, MudCauldronBlock::tryFillWithMud);
		((CauldronInteractionDispatcherAccessor)CauldronInteractions.WATER).GetItems().put(MuddyPigsMod.MUD_BUCKET, MudCauldronBlock::tryFillWithMud);
		((CauldronInteractionDispatcherAccessor)CauldronInteractions.LAVA).GetItems().put(MuddyPigsMod.MUD_BUCKET, MudCauldronBlock::tryFillWithMud);
		((CauldronInteractionDispatcherAccessor)CauldronInteractions.POWDER_SNOW).GetItems().put(MuddyPigsMod.MUD_BUCKET, MudCauldronBlock::tryFillWithMud);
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
}