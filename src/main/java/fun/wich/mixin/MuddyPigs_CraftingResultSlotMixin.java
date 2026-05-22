package fun.wich.mixin;

import fun.wich.MuddyPigsMod;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResultSlot.class)
public abstract class MuddyPigs_CraftingResultSlotMixin {
	@Inject(method="getRemainingItems", at=@At("RETURN"), cancellable=true)
	private void RemoveRecipeRemainder_MuddyPigs_MudBucket(CraftingInput input, Level level, CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
		if (level instanceof ServerLevel serverWorld) {
			RecipeManager manager = serverWorld.recipeAccess();
			manager.getRecipeFor(RecipeType.CRAFTING, input, serverWorld).ifPresent(entry -> {
				if (entry.id().identifier().equals(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "mud_bucket"))) {
					NonNullList<ItemStack> list = cir.getReturnValue();
					for (int i = 0; i < list.size(); i++) {
						if (list.get(i).is(Items.BUCKET)) list.set(i, ItemStack.EMPTY);
					}
					cir.setReturnValue(list);
				}
			});
		}
	}
}
