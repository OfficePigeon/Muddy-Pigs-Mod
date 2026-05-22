package fun.wich.mixin;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(CauldronInteraction.Dispatcher.class)
public interface CauldronInteractionDispatcherAccessor {
	@Accessor("tags")
	Map<TagKey<Item>, CauldronInteraction> GetTags();
	@Accessor("items")
	Map<Item, CauldronInteraction> GetItems();
}
