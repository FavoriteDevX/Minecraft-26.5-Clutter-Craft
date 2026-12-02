package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.CryingObsidian;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CryingObsidianBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Crying Obsidian whimpers on every pickaxe hit (see {@link CryingObsidian}). */
@Mixin(CryingObsidianBlock.class)
public abstract class CryingObsidianBlockMixin extends Block {
	protected CryingObsidianBlockMixin(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected SoundType getSoundType(BlockState state) {
		return CryingObsidian.sobbing(super.getSoundType(state));
	}
}
