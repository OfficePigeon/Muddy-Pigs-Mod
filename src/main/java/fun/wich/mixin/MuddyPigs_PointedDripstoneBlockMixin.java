package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PointedDripstoneBlock.class)
public abstract class MuddyPigs_PointedDripstoneBlockMixin {
	@Shadow
	private static Optional<PointedDripstoneBlock.FluidInfo> getFluidAboveStalactite(Level level, BlockPos stalactitePos, BlockState stalactiteState) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Inject(method="getDripParticle", at = @At("HEAD"), cancellable = true)
	private static void MuddyPigs_GetMudDripParticle(Level level, Fluid fluidAbove, BlockPos posAbove, CallbackInfoReturnable<ParticleOptions> cir) {
		if (MuddyPigsMod.STILL_MUD_FLUID.isSame(fluidAbove)) cir.setReturnValue(MuddyPigsMod.DRIPPING_DRIPSTONE_MUD);
	}
	@Inject(method="canFillCauldron", at = @At("HEAD"), cancellable = true)
	private static void MuddyPigs_MudCanFillCauldron(final Fluid fluidAbove, CallbackInfoReturnable<Boolean> cir) {
		if (fluidAbove == MuddyPigsMod.STILL_MUD_FLUID) cir.setReturnValue(true);
	}
	@Redirect(method="maybeTransferFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/PointedDripstoneBlock;getFluidAboveStalactite(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"))
	private static Optional<PointedDripstoneBlock.FluidInfo> MuddyPigs_TransferMud(Level level, BlockPos stalactitePos, BlockState stalactiteState) {
		Optional<PointedDripstoneBlock.FluidInfo> optional = getFluidAboveStalactite(level, stalactitePos, stalactiteState);
		if (optional.isPresent()) {
			PointedDripstoneBlock.FluidInfo info = optional.get();
			if (MuddyPigsMod.STILL_MUD_FLUID.isSame(info.fluid())) {
				// Instead of fighting with lambas in maybeTransferFluid, pretend mud is water for this check
				return Optional.of(new PointedDripstoneBlock.FluidInfo(info.pos(), Fluids.WATER, info.sourceState()));
			}
		}
		return optional;
	}
}
