package dev.cluttercraft.gameplay;

import dev.cluttercraft.ClutterCraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

/**
 * Crying Obsidian sobs: every pickaxe hit while mining it plays a short, quiet whimper instead of
 * the stone "tick". Only the hit sound changes; placing, breaking and stepping sound as before.
 */
public final class CryingObsidian {
	public static final SoundEvent SOB = Registry.register(BuiltInRegistries.SOUND_EVENT, ClutterCraft.id("block.crying_obsidian.sob"),
		SoundEvent.createVariableRangeEvent(ClutterCraft.id("block.crying_obsidian.sob")));
	private static SoundType wrapped;
	private static SoundType base;

	private CryingObsidian() {}

	public static SoundType sobbing(SoundType original) {
		if (original != base) {
			base = original;
			wrapped = new SoundType(original.getVolume(), original.getPitch(), original.getBreakSound(), original.getStepSound(),
				original.getPlaceSound(), SOB, original.getFallSound());
		}
		return wrapped;
	}

	public static void init() {}
}
