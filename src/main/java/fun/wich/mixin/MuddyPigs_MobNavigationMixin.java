package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GroundPathNavigation.class)
public class MuddyPigs_MobNavigationMixin {
	@Redirect(method="getSurfaceY", at=@At(value="INVOKE", target="Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	private boolean TreatMudAsWaterForSwimming(BlockState instance, Object block) {
		if (block == Blocks.WATER && instance.is(MuddyPigsMod.MUD_FLUID_BLOCK)) return true;
		return instance.is((Block)block);
	}
}
