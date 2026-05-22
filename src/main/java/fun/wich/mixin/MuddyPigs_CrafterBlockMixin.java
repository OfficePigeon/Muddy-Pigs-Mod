package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(CrafterBlock.class)
public abstract class MuddyPigs_CrafterBlockMixin {
	@Shadow
	public static Optional<RecipeHolder<CraftingRecipe>> getPotentialResults(ServerLevel level, CraftingInput input) { return Optional.empty(); }
	@Shadow @Final public static BooleanProperty CRAFTING;
	@Shadow
	protected abstract void dispenseItem(ServerLevel level, BlockPos pos, CrafterBlockEntity blockEntity, ItemStack results, BlockState blockState, RecipeHolder<?> recipe);
	@Inject(method="dispenseFrom", at=@At("HEAD"), cancellable=true)
	private void RemoveRecipeRemainder_MuddyPigs_MudBucket(BlockState state, ServerLevel level, BlockPos pos, CallbackInfo ci) {
		if (!(level.getBlockEntity(pos) instanceof CrafterBlockEntity crafterBlockEntity)) return;
		CraftingInput input = crafterBlockEntity.asCraftInput();
		Optional<RecipeHolder<CraftingRecipe>> optional = getPotentialResults(level, input);
		optional.ifPresent(recipeEntry -> {
			ItemStack itemStack = recipeEntry.value().assemble(input);
			if (!itemStack.is(MuddyPigsMod.MUD_BUCKET)) return;
			crafterBlockEntity.setCraftingTicksRemaining(6);
			level.setBlock(pos, state.setValue(CRAFTING, true), Block.UPDATE_CLIENTS);
			itemStack.onCraftedBySystem(level);
			this.dispenseItem(level, pos, crafterBlockEntity, itemStack, state, recipeEntry);
			for (ItemStack itemStack2 : recipeEntry.value().getRemainingItems(input)) {
				if (!itemStack2.isEmpty() && !itemStack2.is(Items.BUCKET)) {
					this.dispenseItem(level, pos, crafterBlockEntity, itemStack2, state, recipeEntry);
				}
			}
			crafterBlockEntity.getItems().forEach(stack -> { if (!stack.isEmpty()) stack.shrink(1); });
			crafterBlockEntity.setChanged();
			ci.cancel();
		});
	}
}
