package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PointedDripstoneBlock.class)
public abstract class MuddyPigs_PointedDripstoneBlockMixin {
	@Shadow @Final private static double STALACTITE_DRIP_START_PIXEL;
	@Inject(method="spawnDripParticle(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)V", at=@At("HEAD"), cancellable=true)
	private static void MuddyPigs_CreateParticle(Level level, BlockPos stalactiteTipPos, BlockState stalactiteTipState, Fluid fluidAbove, BlockPos posAbove, CallbackInfo ci){
		if (fluidAbove != null && fluidAbove.is(MuddyPigsMod.TAG_MUD)) {
			Vec3 vec3d = stalactiteTipState.getOffset(stalactiteTipPos);
			level.addParticle(MuddyPigsMod.DRIPPING_DRIPSTONE_MUD, stalactiteTipPos.getX() + 0.5 + vec3d.x, stalactiteTipPos.getY() + STALACTITE_DRIP_START_PIXEL - 0.0625, stalactiteTipPos.getZ() + 0.5 + vec3d.z, 0.0, 0.0, 0.0);
			ci.cancel();
		}
	}
}
