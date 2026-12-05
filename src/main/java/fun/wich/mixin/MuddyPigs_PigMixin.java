package fun.wich.mixin;

import fun.wich.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pig.class)
public abstract class MuddyPigs_PigMixin extends Animal implements MuddyPig, Shearable {
	@Unique	@SuppressWarnings("WrongEntityDataParameterClass")
	private static final EntityDataAccessor<Integer> MUD = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.INT);
	@Unique	@SuppressWarnings("WrongEntityDataParameterClass")
	private static final EntityDataAccessor<Integer> FLOWER = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.INT);
	protected MuddyPigs_PigMixin(EntityType<? extends Animal> entityType, Level world) { super(entityType, world); }
	@Unique	private static final int FLOWER_DELAY = 2000;
	@Unique	private static final int FLOWER_ODDS = 10000;
	@Override
	public MuddyPigMud MuddyPig_GetMud() { return MuddyPigMud.get(entityData.get(MUD)); }
	@Override
	public void MuddyPig_SetMud(MuddyPigMud mud) { entityData.set(MUD, mud.ordinal()); }
	@Override
	public MuddyPigFlower MuddyPig_GetFlower() { return MuddyPigFlower.get(entityData.get(FLOWER)); }
	@Override
	public void MuddyPig_SetFlower(MuddyPigFlower flower) { this.entityData.set(FLOWER, flower == null ? -1 : flower.ordinal()); }
	@Inject(method="defineSynchedData", at=@At("TAIL"))
	protected void MuddyPig_InitSynchedEntityData(SynchedEntityData.Builder entityData, CallbackInfo ci) {
		entityData.define(MUD, 0);
		entityData.define(FLOWER, -1);
	}
	@Inject(method="addAdditionalSaveData", at=@At("TAIL"))
	protected void MuddyPig_WriteCustomData(ValueOutput output, CallbackInfo ci) {
		super.addAdditionalSaveData(output);
		output.putInt("MuddyPigMud", entityData.get(MUD));
		output.putInt("MuddyPigFlower", entityData.get(FLOWER));
	}
	@Inject(method="readAdditionalSaveData", at=@At("TAIL"))
	protected void MuddyPig_ReadCustomData(ValueInput input, CallbackInfo ci) {
		super.readAdditionalSaveData(input);
		MuddyPig_SetMud(MuddyPigMud.get(input.getIntOr("MuddyPigMud", 0)));
		MuddyPig_SetFlower(MuddyPigFlower.get(input.getIntOr("MuddyPigFlower", -1)));
	}
	@Inject(method="mobInteract", at=@At("HEAD"), cancellable=true)
	public void MuddyPig_InteractMob(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		System.out.println(CauldronInteractions.EMPTY.get(new ItemStack(MuddyPigsMod.MUD_BUCKET)) != CauldronInteraction.DEFAULT);
		System.out.println(CauldronInteractions.EMPTY.get(new ItemStack(Items.WATER_BUCKET)) != CauldronInteraction.DEFAULT);

		ItemStack itemStack = player.getItemInHand(hand);
		if (itemStack.is(Items.SHEARS) && this.readyForShearing()) {
			if (this.level() instanceof ServerLevel serverWorld) {
				this.shear(serverWorld, SoundSource.PLAYERS, itemStack);
				this.gameEvent(GameEvent.SHEAR, player);
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}
	@Override
	public void shear(ServerLevel world, @NonNull SoundSource shearedSoundCategory, @NonNull ItemStack shears) {
		world.playSound(null, this, MuddyPigsMod.ENTITY_PIG_MUDDY_SHEAR, shearedSoundCategory, 1, 1);
		MuddyPigFlower flower = MuddyPig_GetFlower();
		if (flower != null) this.spawnAtLocation(world, new ItemStack(flower.getItem(), 1), this.getBbHeight());
		this.MuddyPig_SetFlower(null);
	}
	@Override
	public boolean readyForShearing() { return this.isAlive() && !this.isBaby() && MuddyPig_GetFlower() != null; }
	@Inject(method="getAmbientSound", at=@At("HEAD"), cancellable=true)
	protected void GetWallowingAsAmbientSound(CallbackInfoReturnable<SoundEvent> cir) {
		if (this instanceof EntityTouchingMud touchingMud && touchingMud.EntityInMud_IsTouchingMud()) {
			cir.setReturnValue(MuddyPigsMod.ENTITY_PIG_MUDDY_WALLOW);
		}
	}
	@Unique
	private boolean OuterIsInRain() {
		BlockPos pos = this.blockPosition();
		return this.level().isRainingAt(pos) || this.level().isRainingAt(BlockPos.containing(pos.getX(), this.getBoundingBox().maxY, pos.getZ()));
	}
	@Override
	public void aiStep() {
		super.aiStep();
		if (this.isAlive()) {
			MuddyPigMud mud = MuddyPig_GetMud();
			if (!(this instanceof EntityTouchingMud touchingMud)) return;
			if (touchingMud.EntityInMud_IsTouchingMud()) MuddyPig_SetMud(MuddyPigMud.MUDDY);
			else if (OuterIsInRain()) MuddyPig_SetMud(MuddyPigMud.CLEAN);
			else if (this.isInWater() && MuddyPig_GetMud() == MuddyPigMud.DRIED) MuddyPig_SetMud(MuddyPigMud.CLEAN);
			if (mud == MuddyPigMud.MUDDY) {
				if (this.age % FLOWER_DELAY == 0 && MuddyPig_GetFlower() == null && random.nextInt(FLOWER_ODDS) == 0) {
					MuddyPigFlower flower = MuddyPigFlower.getRandom((Pig)(Object)this);
					if (MuddyPig_GetFlower() == null) {
						if (flower != null) playSound(MuddyPigsMod.ENTITY_PIG_MUDDY_BLOOM);
						MuddyPig_SetFlower(flower);
					}
					MuddyPig_SetMud(MuddyPigMud.DRIED);
				}
			}
		}
	}
	@Inject(method="registerGoals", at=@At("TAIL"))
	private void AddMoveIntoMudGoal(CallbackInfo ci) { this.goalSelector.addGoal(5, new MoveIntoMudGoal(this)); }
	@Override
	public float getWalkTargetValue(@NonNull BlockPos pos, @NonNull LevelReader world) {
		if (MuddyPig.IsDried(this) && (world.getFluidState(pos.below()).is(MuddyPigsMod.TAG_MUD) || world.getFluidState(pos).is(MuddyPigsMod.TAG_MUD))) return 30F;
		return super.getWalkTargetValue(pos, world);
	}
}
