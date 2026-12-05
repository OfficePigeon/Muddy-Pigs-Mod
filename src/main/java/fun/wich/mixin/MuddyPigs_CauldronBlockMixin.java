package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CauldronBlock.class)
public class MuddyPigs_CauldronBlockMixin {
	@Inject(method="receiveStalactiteDrip", at=@At("HEAD"), cancellable=true)
	private void MuddyPigs_FillFromDripstone(BlockState state, Level level, BlockPos pos, Fluid fluid, CallbackInfo ci) {
		if (fluid != MuddyPigsMod.STILL_MUD_FLUID) return;
		BlockState newState = MuddyPigsMod.MUD_CAULDRON.defaultBlockState();
		level.setBlockAndUpdate(pos, newState);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
		level.levelEvent(LevelEvent.SOUND_DRIP_WATER_INTO_CAULDRON, pos, 0);
		ci.cancel();
	}
}
