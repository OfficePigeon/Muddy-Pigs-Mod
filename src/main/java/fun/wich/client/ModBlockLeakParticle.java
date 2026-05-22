package fun.wich.client;

import fun.wich.MuddyPigsMod;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.NonNull;

@Environment(value=EnvType.CLIENT)
public class ModBlockLeakParticle extends SingleQuadParticle {
	private final Fluid fluid;
	protected ModBlockLeakParticle(ClientLevel world, double x, double y, double z, Fluid fluid, TextureAtlasSprite sprite) {
		super(world, x, y, z, sprite);
		this.setSize(0.01f, 0.01f);
		this.gravity = 0.06f;
		this.fluid = fluid;
	}
	@Override
	public SingleQuadParticle.@NonNull Layer getLayer() { return SingleQuadParticle.Layer.OPAQUE; }
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		this.updateAge();
		if (this.removed) return;
		this.yd -= this.gravity;
		this.move(this.xd, this.yd, this.zd);
		this.updateVelocity();
		if (this.removed) return;
		this.xd *= 0.98;
		this.yd *= 0.98;
		this.zd *= 0.98;
		if (this.fluid == Fluids.EMPTY) return;
		BlockPos blockPos = BlockPos.containing(this.x, this.y, this.z);
		FluidState fluidState = this.level.getFluidState(blockPos);
		if (fluidState.getType() == this.fluid && this.y < blockPos.getY() + fluidState.getHeight(this.level, blockPos)) this.remove();
	}
	protected void updateAge() { if (this.lifetime-- <= 0) this.remove(); }
	protected void updateVelocity() { }
	@Environment(EnvType.CLIENT)
	protected static class Dripping extends ModBlockLeakParticle {
		private final ParticleOptions nextParticle;
		public Dripping(ClientLevel world, double x, double y, double z, Fluid fluid, ParticleOptions nextParticle, TextureAtlasSprite sprite) {
			super(world, x, y, z, fluid, sprite);
			this.nextParticle = nextParticle;
			this.gravity *= 0.02F;
			this.lifetime = 40;
		}
		protected void updateAge() {
			if (this.lifetime-- <= 0) {
				this.remove();
				this.level.addParticle(this.nextParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
			}
		}
		protected void updateVelocity() {
			this.xd *= 0.02;
			this.yd *= 0.02;
			this.zd *= 0.02;
		}
	}
	@Environment(EnvType.CLIENT)
	protected static class ContinuousFalling extends Falling {
		protected final ParticleOptions nextParticle;
		public ContinuousFalling(ClientLevel world, double x, double y, double z, Fluid fluid, ParticleOptions nextParticle, TextureAtlasSprite sprite) {
			super(world, x, y, z, fluid, sprite);
			this.nextParticle = nextParticle;
		}
		protected void updateVelocity() {
			if (this.onGround) {
				this.remove();
				this.level.addParticle(this.nextParticle, this.x, this.y, this.z, 0, 0, 0);
			}
		}
	}
	@Environment(EnvType.CLIENT)
	protected static class Falling extends ModBlockLeakParticle {
		public Falling(ClientLevel clientWorld, double d, double e, double f, Fluid fluid, TextureAtlasSprite sprite) {
			this(clientWorld, d, e, f, fluid, (int)((double)64.0F / (Math.random() * 0.8 + 0.2)), sprite);
		}
		public Falling(ClientLevel world, double x, double y, double z, Fluid fluid, int lifetime, TextureAtlasSprite sprite) {
			super(world, x, y, z, fluid, sprite);
			this.lifetime = lifetime;
		}
		protected void updateVelocity() { if (this.onGround) this.remove(); }
	}
	@Environment(EnvType.CLIENT)
	public record DrippingDripstoneMudFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {
		public Particle createParticle(@NonNull SimpleParticleType simpleParticleType, @NonNull ClientLevel clientWorld, double x, double y, double z, double velocityX, double velocityY, double velocityZ, @NonNull RandomSource random) {
			ModBlockLeakParticle blockLeakParticle = new Dripping(clientWorld, x, y, z, Fluids.WATER, ParticleTypes.FALLING_DRIPSTONE_WATER, this.spriteProvider.get(random));
			blockLeakParticle.setColor(0.25F, 0.125F, 0);
			return blockLeakParticle;
		}
	}
	@Environment(EnvType.CLIENT)
	public record FallingDripstoneMudFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {
		public Particle createParticle(@NonNull SimpleParticleType parameters, @NonNull ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, @NonNull RandomSource random) {
			ModBlockLeakParticle blockLeakParticle = new Dripping(world, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FALLING_DRIPSTONE_MUD, this.spriteProvider.get(random));
			blockLeakParticle.setColor(0.25F, 0.125F, 0);
			return blockLeakParticle;
		}
	}
	@Environment(EnvType.CLIENT)
	public record FallingMudFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {
		public Particle createParticle(@NonNull SimpleParticleType parameters, @NonNull ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, @NonNull RandomSource random) {
				ModBlockLeakParticle blockLeakParticle = new ContinuousFalling(world, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.MUD_SPLASH, this.spriteProvider.get(random));
				blockLeakParticle.setColor(0.25F, 0.125F, 0F);
				return blockLeakParticle;
			}
	}
	@Environment(EnvType.CLIENT)
	public record DrippingMudFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {
		public Particle createParticle(@NonNull SimpleParticleType parameters, @NonNull ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, @NonNull RandomSource random) {
				ModBlockLeakParticle blockLeakParticle = new Dripping(world, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FALLING_MUD, this.spriteProvider.get(random));
				blockLeakParticle.setColor(0.25F, 0.125F, 0F);
				return blockLeakParticle;
			}
	}
}