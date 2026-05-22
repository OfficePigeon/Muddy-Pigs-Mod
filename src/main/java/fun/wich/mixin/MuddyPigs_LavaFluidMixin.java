package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LavaFluid.class)
public abstract class MuddyPigs_LavaFluidMixin extends FlowingFluid {
	@Shadow protected abstract void fizz(LevelAccessor level, BlockPos pos);
	@Inject(method="spreadTo", at=@At("HEAD"), cancellable=true)
	private void LavaFluidMixin_flow(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState target, CallbackInfo ci) {
		if (direction == Direction.DOWN) {
			FluidState fluidState2 = level.getFluidState(pos);
			if (this.is(FluidTags.LAVA) && fluidState2.is(MuddyPigsMod.TAG_MUD)) {
				if (state.getBlock() instanceof LiquidBlock) level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
				this.fizz(level, pos);
				ci.cancel();
			}
		}
	}
}
