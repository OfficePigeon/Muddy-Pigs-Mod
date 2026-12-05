package fun.wich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public abstract class MudFluid extends FlowingFluid {
	@Override
	public boolean isSame(@NonNull Fluid fluid) { return fluid == getSource() || fluid == getFlowing(); }
	@Override
	public @NonNull Fluid getFlowing() { return MuddyPigsMod.FLOWING_MUD_FLUID; }
	@Override
	public @NonNull Fluid getSource() { return MuddyPigsMod.STILL_MUD_FLUID; }
	@Override
	public @NonNull Item getBucket() { return MuddyPigsMod.MUD_BUCKET; }
	@Override
	protected boolean canConvertToSource(@NonNull ServerLevel world) { return false; }
	@Override
	protected void beforeDestroyingBlock(@NonNull LevelAccessor world, @NonNull BlockPos pos, BlockState state) {
		BlockEntity blockEntity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
		Block.dropResources(state, world, pos, blockEntity);
	}
	@Override
	protected void entityInside(@NonNull Level world, @NonNull BlockPos pos, @NonNull Entity entity, InsideBlockEffectApplier handler) {
		handler.apply(InsideBlockEffectType.EXTINGUISH);
		handler.runAfter(InsideBlockEffectType.EXTINGUISH, MuddyPig::Mudden);
	}
	@Override
	protected int getSlopeFindDistance(@NonNull LevelReader worldIn) { return 4; }
	@Override
	protected int getDropOff(@NonNull LevelReader worldIn) { return 3; }
	@Override
	public boolean canBeReplacedWith(@NonNull FluidState state, @NonNull BlockGetter world, @NonNull BlockPos pos, Fluid fluid, @NonNull Direction direction) {
		return fluid.is(FluidTags.WATER) || direction == Direction.DOWN && !fluid.is(MuddyPigsMod.TAG_MUD);
	}
	@Override
	public int getTickDelay(@NonNull LevelReader world) { return 5; }
	@Override
	protected float getExplosionResistance() { return 100; }
	@Override
	protected @NonNull BlockState createLegacyBlock(@NonNull FluidState state) {
		return MuddyPigsMod.MUD_FLUID_BLOCK.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
	}
	@Override
	public @NonNull Optional<SoundEvent> getPickupSound() { return Optional.of(SoundEvents.BUCKET_FILL); }
	@Nullable
	public ParticleOptions getDripParticle() { return MuddyPigsMod.DRIPPING_MUD; }
	public static class Flowing extends MudFluid {
		@Override
		protected void createFluidStateDefinition(StateDefinition.@NonNull Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}
		public int getAmount(FluidState state) { return state.getValue(LEVEL); }
		public boolean isSource(@NonNull FluidState state) { return false; }
	}
	public static class Still extends MudFluid {
		public int getAmount(@NonNull FluidState state) { return 8; }
		public boolean isSource(@NonNull FluidState state) { return true; }
	}
}
