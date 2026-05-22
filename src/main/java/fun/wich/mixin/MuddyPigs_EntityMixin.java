package fun.wich.mixin;

import fun.wich.EntityTouchingMud;
import fun.wich.MuddyPig;
import fun.wich.MuddyPigsMod;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MuddyPigs_EntityMixin implements EntityTouchingMud {
	@Shadow @Final private EntityFluidInteraction fluidInteraction;
	@Shadow public abstract boolean isPushedByFluid();
	@Unique private boolean isTouchingMud;
	public boolean EntityInMud_IsTouchingMud() { return this.isTouchingMud; }
	@Inject(method="updateFluidInteraction", at=@At("RETURN"), cancellable=true)
	private void MuddyPigs_UpdateWaterState(CallbackInfoReturnable<Boolean> cir) {
		isTouchingMud = this.fluidInteraction.isInFluid(MuddyPigsMod.TAG_MUD);
		if (isTouchingMud && isPushedByFluid()) {
			this.fluidInteraction.applyCurrentTo(MuddyPigsMod.TAG_MUD, (Entity)(Object)this, this instanceof MuddyPig ? 0.003 : 0.014);
		}
		cir.setReturnValue(cir.getReturnValue() || isTouchingMud);
	}
	@Redirect(method="getBlockSpeedFactor", at=@At(value= "INVOKE", target= "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	protected boolean AllowMudToBeTreatedAsWaterInGetVelocityMultiplier(BlockState instance, Object block) {
		if (block == Blocks.WATER && instance.is(MuddyPigsMod.MUD_FLUID_BLOCK)) return true;
		return instance.is((Block)block);
	}
}
