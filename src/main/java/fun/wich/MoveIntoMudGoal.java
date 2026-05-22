package fun.wich;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class MoveIntoMudGoal extends Goal {
	private final Mob mob;
	public MoveIntoMudGoal(Mob mob) { this.mob = mob; }
	@Override
	public boolean canUse() {
		return this.mob.onGround() && MuddyPig.IsDried(mob)
				&& !this.mob.level().getFluidState(this.mob.blockPosition()).is(MuddyPigsMod.TAG_MUD);
	}
	@Override
	public boolean canContinueToUse() { return MuddyPig.IsDried(mob); }
	@Override
	public void start() {
		BlockPos blockPos = null;
		for (BlockPos blockPos2 : BlockPos.betweenClosed(
				Mth.floor(this.mob.getX() - 2.0),
				Mth.floor(this.mob.getY() - 2.0),
				Mth.floor(this.mob.getZ() - 2.0),
				Mth.floor(this.mob.getX() + 2.0),
				this.mob.getBlockY(),
				Mth.floor(this.mob.getZ() + 2.0)
		)) {
			if (this.mob.level().getFluidState(blockPos2).is(MuddyPigsMod.TAG_MUD)) {
				blockPos = blockPos2;
				break;
			}
		}
		if (blockPos != null) this.mob.getMoveControl().setWantedPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
	}
}