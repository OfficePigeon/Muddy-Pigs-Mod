package fun.wich.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class MuddyPigFlowerModel extends EntityModel<PigRenderState> {
	private final ModelPart head;
	public MuddyPigFlowerModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
	}
	public static LayerDefinition getTexturedModelData() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();
		modelPartData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 11).addBox(-1.0F, -5.0F, -7.0F, 4.0F, 1.0F, 4.0F)
				.texOffs(0, 0).addBox(-3.0F, -16.0F, -5.0F, 9.0F, 11.0F, 0.0F)
				.texOffs(0, 16).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 12.0F, -6.0F));
		return LayerDefinition.create(modelData, 32, 32);
	}
	@Override
	public void setupAnim(@NonNull PigRenderState state) {
		super.setupAnim(state);
		this.head.xRot = state.xRot * (float) (Math.PI / 180.0);
		this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
	}
}
