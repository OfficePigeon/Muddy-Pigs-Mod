package fun.wich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

public class MudCauldronBlock extends AbstractCauldronBlock {
	private static final VoxelShape MUD_SHAPE = Block.column(12.0, 4.0, 15.0);
	private static final VoxelShape INSIDE_COLLISION_SHAPE = Shapes.or(AbstractCauldronBlock.SHAPE, MUD_SHAPE);
	public static final CauldronInteraction.Dispatcher MUD_CAULDRON_BEHAVIOR = CauldronInteractions.newDispatcher("mud");
	public static InteractionResult tryFillWithMud(BlockState ignoredState, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		return CauldronInteractions.emptyBucket(world, pos, player, hand, stack, MuddyPigsMod.MUD_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY);
	}
	public MudCauldronBlock(Properties settings) { super(settings, MUD_CAULDRON_BEHAVIOR); }
	@Override
	protected double getContentHeight(final @NonNull BlockState state) { return 0.9375; }
	@Override
	public boolean isFull(@NonNull BlockState state) { return true; }
	@Override
	protected @NonNull VoxelShape getEntityInsideCollisionShape(@NonNull BlockState state, @NonNull BlockGetter world, @NonNull BlockPos pos, @NonNull Entity entity) { return INSIDE_COLLISION_SHAPE; }
	@Override
	protected void entityInside(@NonNull BlockState state, @NonNull Level world, @NonNull BlockPos pos, @NonNull Entity entity, InsideBlockEffectApplier handler, boolean bl) {
		handler.apply(InsideBlockEffectType.EXTINGUISH);
		handler.runAfter(InsideBlockEffectType.EXTINGUISH, MuddyPig::Mudden);
	}
}
