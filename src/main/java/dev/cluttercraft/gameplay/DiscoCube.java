package dev.cluttercraft.gameplay;

import dev.cluttercraft.registry.CCAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Disco Cube: a Sulfur Cube that swallows a Beacon becomes a disco ball. It lights up the room
 * (an invisible light block follows it), sweeps coloured light beams around and plays a little
 * tune on note-block sounds. It swallows the beacon like any other block (the "disco" archetype
 * in {@code data/cluttercraft/sulfur_cube_archetype/disco.json} makes it extra bouncy).
 */
public final class DiscoCube {
	public static final int LIGHT_LEVEL = 15;
	private static final int[] MELODY = {12, 16, 19, 24, 19, 16, 14, 17, 21, 24, 21, 17, 12, 16, 19, 23};
	private static final int[] COLORS = {0xFF3B3B, 0xFFA43B, 0xFFF23B, 0x3BFF5E, 0x3BC8FF, 0x6E3BFF, 0xF03BFF};

	private DiscoCube() {}

	/**
	 * Takes the light away when a disco cube is killed, discarded or picked up in a bucket. When its
	 * chunk is only unloaded the light stays (the chunk is going away too) and the saved position lets
	 * the cube clean it up when it comes back.
	 */
	public static void init() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			BlockPos light = entity instanceof SulfurCube ? entity.getAttached(CCAttachments.DISCO_LIGHT) : null;
			if (light != null && entity.getRemovalReason() != null && entity.getRemovalReason().shouldDestroy() && level.isLoaded(light)) {
				clearLight(level, light);
			}
		});
	}

	public static boolean isDisco(SulfurCube cube) {
		return cube.getItemBySlot(EquipmentSlot.BODY).is(Items.BEACON);
	}

	public static void tick(SulfurCube cube) {
		Level level = cube.level();
		boolean disco = isDisco(cube) && cube.isAlive();
		if (level instanceof ServerLevel server) {
			moveLight(server, cube, disco);
			if (disco && cube.tickCount % 5 == 0) {
				int note = MELODY[(cube.tickCount / 5) % MELODY.length];
				float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
				server.playSound(null, cube.getX(), cube.getY(), cube.getZ(),
					(cube.tickCount / 5) % 4 == 0 ? SoundEvents.NOTE_BLOCK_BASEDRUM.value() : SoundEvents.NOTE_BLOCK_PLING.value(),
					SoundSource.NEUTRAL, 0.7F, pitch);
			}
		} else if (disco) {
			beams(level, cube);
		}
	}

	private static void beams(Level level, SulfurCube cube) {
		Vec3 centre = cube.getBoundingBox().getCenter();
		float spin = cube.tickCount * 0.12F;
		for (int beam = 0; beam < 6; beam++) {
			float yaw = spin + beam * (Mth.TWO_PI / 6.0F);
			float pitch = Mth.sin(cube.tickCount * 0.05F + beam) * 0.6F;
			Vec3 direction = new Vec3(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch));
			int color = COLORS[(beam + cube.tickCount / 10) % COLORS.length];
			for (int i = 0; i < 3; i++) {
				double distance = 0.8 + cube.getRandom().nextDouble() * 6.0;
				Vec3 at = centre.add(direction.scale(distance));
				level.addParticle(new DustParticleOptions(color, 1.2F), at.x, at.y, at.z, 0.0, 0.0, 0.0);
			}
		}
		if (cube.tickCount % 6 == 0) {
			level.addParticle(ParticleTypes.NOTE, centre.x, cube.getBoundingBox().maxY + 0.3, centre.z, (cube.tickCount / 6 % 24) / 24.0, 0.0, 0.0);
		}
	}

	private static void moveLight(ServerLevel level, SulfurCube cube, boolean disco) {
		BlockPos old = cube.getAttached(CCAttachments.DISCO_LIGHT);
		BlockPos wanted = disco ? BlockPos.containing(cube.getBoundingBox().getCenter()) : null;
		if (old != null && old.equals(wanted)) {
			return;
		}
		if (old != null) {
			if (level.isLoaded(old)) {
				clearLight(level, old);
			}
			cube.removeAttached(CCAttachments.DISCO_LIGHT);
		}
		if (wanted != null && level.isLoaded(wanted) && level.getBlockState(wanted).isAir()) {
			level.setBlock(wanted, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, LIGHT_LEVEL), 3);
			cube.setAttached(CCAttachments.DISCO_LIGHT, wanted);
		}
	}

	public static void clearLight(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == LIGHT_LEVEL) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		}
	}
}
