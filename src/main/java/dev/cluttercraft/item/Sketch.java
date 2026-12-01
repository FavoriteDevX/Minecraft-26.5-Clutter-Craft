package dev.cluttercraft.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * The drawings inside a Sketchbook: up to {@link #MAX_PAGES} pages of {@link #SIZE}x{@link #SIZE}
 * pixels. Each pixel is one character of {@link #ALPHABET}: '0' is blank paper, the rest index
 * {@link #PALETTE}, a 31-colour palette taken from the game's own materials (grass, dirt, stone,
 * water, wood, gold, redstone, diamond...), so drawings look like they belong in the game.
 */
public record Sketch(List<String> pages) implements TooltipProvider {
	public static final int SIZE = 32;
	public static final int PIXELS = SIZE * SIZE;
	public static final int MAX_PAGES = 8;
	public static final String ALPHABET = "0123456789abcdefghijklmnopqrstuv";
	/** ARGB colours for indices 1..31 (index 0 is the paper). */
	public static final int[] PALETTE = {
		0x00000000,
		0xFF1D1D21, 0xFF3F3F44, 0xFF6B6B6F, 0xFF9D9D97, 0xFFC8C8C8, 0xFFF9FFFE, // black to white (stone ramp)
		0xFF5B3A1F, 0xFF866043, 0xFFB08A5E, 0xFFD8B583,                         // dirt and wood
		0xFF2E5C18, 0xFF5D8F2E, 0xFF8FBF3F, 0xFFC1E36B,                         // grass and leaves
		0xFF1F3F8F, 0xFF3C6EDC, 0xFF6FA8F5, 0xFFA9D6FF,                         // water and sky
		0xFF7A1010, 0xFFC0221A, 0xFFF25C4A,                                     // redstone and wool reds
		0xFFC2621F, 0xFFF39A2C, 0xFFFFD84A, 0xFFFFF4A8,                         // pumpkin, gold, glowstone
		0xFF0E7A66, 0xFF4AEDD9,                                                 // diamond
		0xFF17A346, 0xFF3B1F57, 0xFF8932B8, 0xFFE3A6C8                          // emerald, obsidian, amethyst, pink
	};
	public static final Sketch EMPTY = new Sketch(List.of());
	public static final Codec<Sketch> CODEC = Codec.STRING.listOf().xmap(Sketch::new, Sketch::pages);
	public static final StreamCodec<ByteBuf, Sketch> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(MAX_PAGES))
		.map(Sketch::new, Sketch::pages);

	public Sketch {
		pages = List.copyOf(pages);
	}

	public static String blankPage() {
		return "0".repeat(PIXELS);
	}

	/** Keeps only well-formed pages (right size, known colours), at most {@link #MAX_PAGES}. */
	public static Sketch sanitize(List<String> pages) {
		List<String> clean = new ArrayList<>();
		for (String page : pages) {
			if (clean.size() >= MAX_PAGES) {
				break;
			}
			if (page.length() == PIXELS && page.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0)) {
				clean.add(page);
			} else {
				clean.add(blankPage());
			}
		}
		return new Sketch(clean);
	}

	public int drawnPages() {
		return (int) this.pages.stream().filter(p -> p.chars().anyMatch(c -> c != '0')).count();
	}

	public static int colorAt(String page, int x, int y) {
		return PALETTE[ALPHABET.indexOf(page.charAt(y * SIZE + x))];
	}

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
		consumer.accept(Component.translatable("tooltip.cluttercraft.sketchbook.pages", this.drawnPages(), MAX_PAGES).withColor(0xA8A8A8));
	}
}
