package fun.wich.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fun.wich.MuddyPig;
import fun.wich.MuddyPigMud;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.AdultAndBabyModelPair;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.animal.pig.PigVariant;
import org.jspecify.annotations.NonNull;

import java.util.Map;

@Environment(EnvType.CLIENT)
public class MuddyPigMudFeatureRenderer extends RenderLayer<PigRenderState, PigModel> {
	protected final Map<PigVariant.ModelType, AdultAndBabyModelPair<PigModel>> modelPairs;
	public MuddyPigMudFeatureRenderer(RenderLayerParent<PigRenderState, PigModel> context, Map<PigVariant.ModelType, AdultAndBabyModelPair<PigModel>> modelPairs) {
		super(context);
		this.modelPairs = modelPairs;
	}
	@Override
	public void submit(@NonNull PoseStack matrices, @NonNull SubmitNodeCollector queue, int light, PigRenderState state, float limbAngle, float limbDistance) {
		if (state.isInvisible) return;
		if (!(state instanceof MuddyPig muddyPig)) return;
		MuddyPigMud mud = muddyPig.MuddyPig_GetMud();
		if (mud == MuddyPigMud.CLEAN) return;
		PigModel model = this.modelPairs.get(state.variant != null ? state.variant.modelAndTexture().model() : PigVariant.ModelType.NORMAL).getModel(state.isBaby);
		queue.order(1).submitModel(model, state, matrices, RenderTypes.entityCutout(mud.getTexture(state.isBaby)), light, LivingEntityRenderer.getOverlayCoords(state, 0), -1, null, state.outlineColor, null);
	}
}
