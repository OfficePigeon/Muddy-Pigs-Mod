package fun.wich;

import com.mojang.serialization.MapCodec;
import fun.wich.mixin.CauldronInteractionDispatcherAccessor;
import fun.wich.mixin.CauldronInteractionsInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.Map;

public class MudCauldronBlock extends AbstractCauldronBlock {
	public static final MapCodec<MudCauldronBlock> CODEC = simpleCodec(MudCauldronBlock::new);
	private static final VoxelShape MUD_SHAPE = Block.column(12.0, 4.0, 15.0);
	private static final VoxelShape INSIDE_COLLISION_SHAPE = Shapes.or(AbstractCauldronBlock.SHAPE, MUD_SHAPE);
	private static final CauldronInteraction.Dispatcher MUD_CAULDRON_BEHAVIOR = CauldronInteractionsInvoker.InvokeNewDispatcher("mud");
	static {
		Map<Item, CauldronInteraction> map = ((CauldronInteractionDispatcherAccessor)MUD_CAULDRON_BEHAVIOR).GetItems();
		map.put(Items.BUCKET,
				(state, world, pos, player, hand, stack)
						-> CauldronInteractionsInvoker.InvokeFillBucket(state, world, pos, player, hand, stack, new ItemStack(MuddyPigsMod.MUD_BUCKET),
						_ -> true, SoundEvents.BUCKET_FILL)
		);
		CauldronInteractionsInvoker.InvokeAddDefaultInteractions(MUD_CAULDRON_BEHAVIOR);
	}
	public static InteractionResult tryFillWithMud(BlockState ignoredState, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		return CauldronInteractionsInvoker.InvokeEmptyBucket(world, pos, player, hand, stack, MuddyPigsMod.MUD_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY);
	}
	@Override
	public @NonNull MapCodec<MudCauldronBlock> codec() { return CODEC; }
	public MudCauldronBlock(Properties settings) { super(settings, MUD_CAULDRON_BEHAVIOR); }
	@Override
	protected double getContentHeight(@NonNull BlockState state) { return 0.9375; }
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
