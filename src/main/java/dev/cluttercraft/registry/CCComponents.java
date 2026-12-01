package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.item.FusedMaterial;
import dev.cluttercraft.item.Sketch;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

/** Item data components added by Clutter Craft. */
public final class CCComponents {
	/** The second mineral fused into a weapon (see {@link dev.cluttercraft.item.WeaponFusingRecipe}). */
	public static final DataComponentType<FusedMaterial> FUSED_MATERIAL = register("fused_material",
		DataComponentType.<FusedMaterial>builder().persistent(FusedMaterial.CODEC).networkSynchronized(FusedMaterial.STREAM_CODEC).build());

	/** The pixel drawings inside a Sketchbook. */
	public static final DataComponentType<Sketch> SKETCH = register("sketch",
		DataComponentType.<Sketch>builder().persistent(Sketch.CODEC).networkSynchronized(Sketch.STREAM_CODEC).build());

	private CCComponents() {}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ClutterCraft.id(name), type);
	}

	public static void init() {}
}
