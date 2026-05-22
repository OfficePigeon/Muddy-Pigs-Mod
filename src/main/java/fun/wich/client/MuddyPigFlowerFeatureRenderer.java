package fun.wich.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fun.wich.MuddyPig;
import fun.wich.MuddyPigFlower;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class MuddyPigFlowerFeatureRenderer extends RenderLayer<PigRenderState, PigModel> {
	private final MuddyPigFlowerModel model;
	public MuddyPigFlowerFeatureRenderer(RenderLayerParent<PigRenderState, PigModel> context, EntityModelSet loader) {
		super(context);
		this.model = new MuddyPigFlowerModel(loader.bakeLayer(MuddyPigClient.MUDDY_PIG_FLOWER));
	}
	@Override
	public void submit(@NonNull PoseStack matrices, @NonNull SubmitNodeCollector queue, int light, @NonNull PigRenderState state, float limbAngle, float limbDistance) {
		if (!(state instanceof MuddyPig muddyPig)) return;
		MuddyPigFlower flower = muddyPig.MuddyPig_GetFlower();
		if (flower == null || state.isBaby) return;
		Identifier TEXTURE = flower.getTexture();
		boolean bl = state.appearsGlowing() && state.isInvisible;
		if (!state.isInvisible || bl) {
			RenderType renderLayer = bl ? RenderTypes.outline(TEXTURE) : RenderTypes.entityCutout(TEXTURE);
			queue.order(1).submitModel(this.model, state, matrices, renderLayer, light, LivingEntityRenderer.getOverlayCoords(state, 0), -1, null, state.outlineColor, null);
		}
	}
}
