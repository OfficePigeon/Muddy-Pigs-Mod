package fun.wich.mixin.client;

import com.google.common.collect.Maps;
import fun.wich.MuddyPig;
import fun.wich.client.MuddyPigClient;
import fun.wich.client.MuddyPigFlowerFeatureRenderer;
import fun.wich.client.MuddyPigMudFeatureRenderer;
import net.minecraft.client.model.AdultAndBabyModelPair;
import net.minecraft.client.model.animal.pig.BabyPigModel;
import net.minecraft.client.model.animal.pig.ColdPigModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.pig.PigVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(PigRenderer.class)
public abstract class MuddyPigs_PigRendererMixin extends MobRenderer<Pig, PigRenderState, PigModel> {
	public MuddyPigs_PigRendererMixin(EntityRendererProvider.Context context, PigModel entityModel, float f) { super(context, entityModel, f); }
	@Inject(method="<init>", at=@At("TAIL"))
	private void MuddyPig_InjectModelFeatures(final EntityRendererProvider.Context context, CallbackInfo ci) {
		this.addLayer(new MuddyPigMudFeatureRenderer(this, MuddyPig_CreateModelPairs(context)));
		this.addLayer(new MuddyPigFlowerFeatureRenderer(this, context.getModelSet()));
	}
	@Inject(method="extractRenderState(Lnet/minecraft/world/entity/animal/pig/Pig;Lnet/minecraft/client/renderer/entity/state/PigRenderState;F)V", at=@At("TAIL"))
	private void MuddyPig_UpdateRenderState(final Pig entity, final PigRenderState state, final float partialTicks, CallbackInfo ci) {
		MuddyPig muddyPig = (MuddyPig)entity;
		MuddyPig renderState = (MuddyPig)state;
		renderState.MuddyPig_SetMud(muddyPig.MuddyPig_GetMud());
		renderState.MuddyPig_SetFlower(muddyPig.MuddyPig_GetFlower());
	}
	@Unique
	private static Map<PigVariant.ModelType, AdultAndBabyModelPair<PigModel>> MuddyPig_CreateModelPairs(EntityRendererProvider.Context context) {
		return Maps.newEnumMap(Map.of(
				PigVariant.ModelType.NORMAL,
				new AdultAndBabyModelPair<>(new PigModel(context.bakeLayer(MuddyPigClient.MUDDY_PIG_MUD)), new BabyPigModel(context.bakeLayer(MuddyPigClient.MUDDY_PIG_MUD_BABY))),
				PigVariant.ModelType.COLD,
				new AdultAndBabyModelPair<>(new ColdPigModel(context.bakeLayer(MuddyPigClient.MUDDY_PIG_MUD_COLD)), new BabyPigModel(context.bakeLayer(MuddyPigClient.MUDDY_PIG_MUD_BABY)))
		));
	}
}
