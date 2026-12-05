package fun.wich.client;

import fun.wich.MuddyPigsMod;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class MuddyPigDripParticle extends SingleQuadParticle {
	private final Fluid type;
	private MuddyPigDripParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final TextureAtlasSprite sprite) {
		super(level, x, y, z, sprite);
		this.setSize(0.01F, 0.01F);
		this.gravity = 0.06F;
		this.type = type;
	}
	@Override
	public SingleQuadParticle.@NonNull Layer getLayer() { return SingleQuadParticle.Layer.OPAQUE; }
	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		this.preMoveUpdate();
		if (this.removed) return;
		this.yd = this.yd - this.gravity;
		this.move(this.xd, this.yd, this.zd);
		this.postMoveUpdate();
		if (this.removed) return;
		this.xd *= 0.98F;
		this.yd *= 0.98F;
		this.zd *= 0.98F;
		if (this.type == Fluids.EMPTY) return;
		BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
		FluidState fluidState = this.level.getFluidState(pos);
		if (fluidState.is(this.type) && this.y < pos.getY() + fluidState.getHeight(this.level, pos)) this.remove();
	}
	protected void preMoveUpdate() { if (this.lifetime-- <= 0) this.remove(); }
	protected void postMoveUpdate() { }

	@Environment(EnvType.CLIENT)
	private static class DripHangParticle extends MuddyPigDripParticle {
		private final ParticleOptions fallingParticle;

		private DripHangParticle(
				final ClientLevel level,
				final double x,
				final double y,
				final double z,
				final Fluid type,
				final ParticleOptions fallingParticle,
				final TextureAtlasSprite sprite
		) {
			super(level, x, y, z, type, sprite);
			this.fallingParticle = fallingParticle;
			this.gravity *= 0.02F;
			this.lifetime = 40;
		}

		@Override
		protected void preMoveUpdate() {
			if (this.lifetime-- <= 0) {
				this.remove();
				this.level.addParticle(this.fallingParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
			}
		}

		@Override
		protected void postMoveUpdate() {
			this.xd *= 0.02;
			this.yd *= 0.02;
			this.zd *= 0.02;
		}
	}

	@Environment(EnvType.CLIENT)
	private static class DripstoneFallAndLandParticle extends MuddyPigDripParticle.FallAndLandParticle {
		private DripstoneFallAndLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions landParticle, final TextureAtlasSprite sprite) {
			super(level, x, y, z, type, landParticle, sprite);
		}
		@Override
		protected void postMoveUpdate() {
			if (this.onGround) {
				this.remove();
				this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0, 0, 0);
				this.level.playLocalSound(this.x, this.y, this.z,
						SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.BLOCKS,
						Mth.randomBetween(this.random, 0.3F, 1F), 1F, false);
			}
		}
	}

	@Environment(EnvType.CLIENT)
	public static class DripstoneMudFallProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprite;
		public DripstoneMudFallProvider(final SpriteSet sprite) { this.sprite = sprite; }
		public Particle createParticle(final @NonNull SimpleParticleType options, final @NonNull ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final @NonNull RandomSource random) {
			MuddyPigDripParticle particle = new MuddyPigDripParticle.DripstoneFallAndLandParticle(level, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.MUD_SPLASH, this.sprite.get(random));
			particle.setColor(0.25F, 0.125F, 0F);
			return particle;
		}
	}

	@Environment(EnvType.CLIENT)
	public static class DripstoneMudHangProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprite;
		public DripstoneMudHangProvider(final SpriteSet sprite) { this.sprite = sprite; }
		public Particle createParticle(final @NonNull SimpleParticleType options, final @NonNull ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final @NonNull RandomSource random) {
			MuddyPigDripParticle particle = new MuddyPigDripParticle.DripHangParticle(level, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FALLING_DRIPSTONE_MUD, this.sprite.get(random));
			particle.setColor(0.25F, 0.125F, 0F);
			return particle;
		}
	}

	@Environment(EnvType.CLIENT)
	private static class FallAndLandParticle extends MuddyPigDripParticle.FallingParticle {
		protected final ParticleOptions landParticle;
		private FallAndLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions landParticle, final TextureAtlasSprite sprite) {
			super(level, x, y, z, type, sprite);
			this.lifetime = (int)(64.0 / (this.random.nextFloat() * 0.8 + 0.2));
			this.landParticle = landParticle;
		}
		@Override
		protected void postMoveUpdate() {
			if (this.onGround) {
				this.remove();
				this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
			}
		}
	}

	@Environment(EnvType.CLIENT)
	private static class FallingParticle extends MuddyPigDripParticle {
		private FallingParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final TextureAtlasSprite sprite) {
			super(level, x, y, z, type, sprite);
		}
		@Override
		protected void postMoveUpdate() { if (this.onGround) this.remove(); }
	}

	@Environment(EnvType.CLIENT)
	public static class MudFallProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprite;
		public MudFallProvider(final SpriteSet sprite) { this.sprite = sprite; }
		public Particle createParticle(final @NonNull SimpleParticleType options, final @NonNull ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final @NonNull RandomSource random) {
			MuddyPigDripParticle particle = new MuddyPigDripParticle.FallAndLandParticle(level, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.MUD_SPLASH, this.sprite.get(random));
			particle.setColor(0.25F, 0.125F, 0F);
			return particle;
		}
	}

	@Environment(EnvType.CLIENT)
	public static class MudHangProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprite;
		public MudHangProvider(final SpriteSet sprite) { this.sprite = sprite; }
		public Particle createParticle(final @NonNull SimpleParticleType options, final @NonNull ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final @NonNull RandomSource random) {
			MuddyPigDripParticle particle = new MuddyPigDripParticle.DripHangParticle(level, x, y, z, MuddyPigsMod.STILL_MUD_FLUID, MuddyPigsMod.FALLING_MUD, this.sprite.get(random));
			particle.setColor(0.25F, 0.125F, 0F);
			return particle;
		}
	}
}
