package fun.wich.mixin.client;

import fun.wich.MuddyPigsMod;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class MuddyPigs_FogRendererMixin {
	@ModifyVariable(method = "setupFog", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.BY, by = 1), name = "fog")
	private FogData MuddyPigs_ModifyFogData(FogData fog, Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level) {
		if (level.getFluidState(camera.blockPosition()).is(MuddyPigsMod.TAG_MUD) && camera.getFluidInCamera() == FogType.WATER) {
			fog.renderDistanceStart = 0.25F;
			fog.renderDistanceEnd = 1.0F;
		}
		return fog;
	}
	@Unique	private static final Vector4f FOG_COLOR = new Vector4f(71 / 255f, 40 / 255f, 4 / 255f, 1f);
	@Inject(method = "computeFogColor", at = @At("HEAD"), cancellable = true)
	private void MuddyPigs_ModifyFogColor(Camera camera, float partialTicks, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo ci) {
		if (level.getFluidState(camera.blockPosition()).is(MuddyPigsMod.TAG_MUD) && camera.getFluidInCamera() == FogType.WATER) {
			dest.set(FOG_COLOR.x, FOG_COLOR.y, FOG_COLOR.z, FOG_COLOR.w);
			ci.cancel();
		}
	}
}
