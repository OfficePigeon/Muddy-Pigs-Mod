package fun.wich;


import net.minecraft.resources.Identifier;

public enum MuddyPigMud {
	CLEAN(null, null),
	DRIED(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "textures/entity/pig/overlay_dried_mud.png"), Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "textures/entity/pig/overlay_dried_mud_baby.png")),
	MUDDY(Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "textures/entity/pig/overlay_mud.png"), Identifier.fromNamespaceAndPath(MuddyPigsMod.MOD_ID, "textures/entity/pig/overlay_mud_baby.png"));
	private final Identifier texture;
	private final Identifier babyTexture;
	public Identifier getTexture(boolean isBaby) { return isBaby ? babyTexture : this.texture; }
	MuddyPigMud(Identifier texture, Identifier babyTexture) {
		this.texture = texture;
		this.babyTexture = babyTexture;
	}
	public static MuddyPigMud get(int index) {
		MuddyPigMud[] values = MuddyPigMud.values();
		return index < 0 || index >= values.length ? CLEAN : values[index];
	}
}
