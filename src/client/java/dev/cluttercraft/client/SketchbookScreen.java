package dev.cluttercraft.client;

import dev.cluttercraft.item.SaveSketchPayload;
import dev.cluttercraft.item.Sketch;
import dev.cluttercraft.registry.CCComponents;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * The Sketchbook's paint screen: a 32x32 pixel canvas, the 31-colour palette taken from the game's
 * materials, and four tools (pencil, eraser, bucket fill, colour picker). Left click paints, right
 * click erases. Pages are saved into the item when the screen closes.
 */
public class SketchbookScreen extends Screen {
	public enum Tool { PENCIL, ERASER, FILL, PICKER }

	private static final int PAPER = 0xFFF3ECD8;
	private static final int PAPER_DARK = 0xFFE6DCC2;
	private static final int FRAME = 0xFF6B4A2B;
	private final InteractionHand hand;
	private final List<char[]> pages = new ArrayList<>();
	private int page;
	private int color = 1;
	private Tool tool = Tool.PENCIL;
	private int cell;
	private int canvasX;
	private int canvasY;
	private boolean changed;

	public SketchbookScreen(ItemStack stack, InteractionHand hand) {
		super(Component.translatable("item.cluttercraft.sketchbook"));
		this.hand = hand;
		Sketch sketch = stack.getOrDefault(CCComponents.SKETCH, Sketch.EMPTY);
		for (String page : sketch.pages()) {
			this.pages.add(page.toCharArray());
		}
		while (this.pages.size() < Sketch.MAX_PAGES) {
			this.pages.add(Sketch.blankPage().toCharArray());
		}
	}

	public int page() {
		return this.page;
	}

	public void showPage(int page) {
		this.page = Math.max(0, Math.min(Sketch.MAX_PAGES - 1, page));
	}

	public char[] pixels() {
		return this.pages.get(this.page);
	}

	public void setColor(int color) {
		this.color = Math.max(1, Math.min(Sketch.PALETTE.length - 1, color));
	}

	public void setTool(Tool tool) {
		this.tool = tool;
	}

	@Override
	protected void init() {
		this.cell = Math.max(3, Math.min(6, (this.height - 90) / Sketch.SIZE));
		int size = this.cell * Sketch.SIZE;
		this.canvasX = (this.width - size) / 2;
		this.canvasY = 22;
		int right = this.canvasX + size + 10;
		int y = this.canvasY;
		for (Tool t : Tool.values()) {
			this.addRenderableWidget(Button.builder(Component.translatable("sketchbook.cluttercraft.tool." + t.name().toLowerCase()), b -> this.tool = t)
				.bounds(right, y, 70, 18).build());
			y += 22;
		}
		this.addRenderableWidget(Button.builder(Component.translatable("sketchbook.cluttercraft.clear"), b -> {
			java.util.Arrays.fill(this.pixels(), '0');
			this.changed = true;
		}).bounds(right, y + 8, 70, 18).build());
		int left = this.canvasX - 80;
		this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.page = Math.max(0, this.page - 1)).bounds(left, this.canvasY, 30, 18).build());
		this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.page = Math.min(Sketch.MAX_PAGES - 1, this.page + 1))
			.bounds(left + 40, this.canvasY, 30, 18).build());
		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
			.bounds(this.width / 2 - 50, this.height - 24, 100, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		int size = this.cell * Sketch.SIZE;
		graphics.fill(this.canvasX - 4, this.canvasY - 4, this.canvasX + size + 4, this.canvasY + size + 4, FRAME);
		char[] pixels = this.pixels();
		for (int y = 0; y < Sketch.SIZE; y++) {
			for (int x = 0; x < Sketch.SIZE; x++) {
				int index = Sketch.ALPHABET.indexOf(pixels[y * Sketch.SIZE + x]);
				int argb = index <= 0 ? (((x / 4 + y / 4) & 1) == 0 ? PAPER : PAPER_DARK) : Sketch.PALETTE[index];
				int px = this.canvasX + x * this.cell;
				int py = this.canvasY + y * this.cell;
				graphics.fill(px, py, px + this.cell, py + this.cell, argb);
			}
		}
		int hx = (mouseX - this.canvasX) / Math.max(1, this.cell);
		int hy = (mouseY - this.canvasY) / Math.max(1, this.cell);
		if (mouseX >= this.canvasX && mouseY >= this.canvasY && hx < Sketch.SIZE && hy < Sketch.SIZE) {
			graphics.outline(this.canvasX + hx * this.cell, this.canvasY + hy * this.cell, this.cell, this.cell, 0xAA000000);
		}

		// palette
		int swatch = 12;
		int perRow = 16;
		int paletteX = (this.width - perRow * swatch) / 2;
		int paletteY = this.canvasY + size + 10;
		for (int i = 1; i < Sketch.PALETTE.length; i++) {
			int sx = paletteX + ((i - 1) % perRow) * swatch;
			int sy = paletteY + ((i - 1) / perRow) * swatch;
			graphics.fill(sx, sy, sx + swatch - 1, sy + swatch - 1, Sketch.PALETTE[i]);
			if (i == this.color) {
				graphics.outline(sx - 1, sy - 1, swatch + 1, swatch + 1, 0xFFFFFFFF);
			}
		}
		graphics.centeredText(this.font, this.title, this.width / 2, 6, 0xFFFFFFFF);
		graphics.text(this.font, Component.translatable("sketchbook.cluttercraft.page", this.page + 1, Sketch.MAX_PAGES), this.canvasX - 80, this.canvasY + 24,
			0xFFFFFFFF);
		graphics.text(this.font, Component.translatable("sketchbook.cluttercraft.tool." + this.tool.name().toLowerCase()), this.canvasX - 80,
			this.canvasY + 38, 0xFFFFD84A);
		graphics.fill(this.canvasX - 80, this.canvasY + 52, this.canvasX - 60, this.canvasY + 72, Sketch.PALETTE[this.color]);
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.paletteClick(event.x(), event.y())) {
			return true;
		}
		if (this.paint(event.x(), event.y(), event.button() == 3)) {
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if ((this.tool == Tool.PENCIL || this.tool == Tool.ERASER) && this.paint(event.x(), event.y(), event.button() == 3)) {
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	private boolean paletteClick(double mx, double my) {
		int swatch = 12;
		int perRow = 16;
		int paletteX = (this.width - perRow * swatch) / 2;
		int paletteY = this.canvasY + this.cell * Sketch.SIZE + 10;
		int col = (int) Math.floor((mx - paletteX) / swatch);
		int row = (int) Math.floor((my - paletteY) / swatch);
		if (mx < paletteX || my < paletteY || col >= perRow || row > 1) {
			return false;
		}
		int index = row * perRow + col + 1;
		if (index < Sketch.PALETTE.length) {
			this.color = index;
			if (this.tool == Tool.ERASER || this.tool == Tool.PICKER) {
				this.tool = Tool.PENCIL;
			}
			return true;
		}
		return false;
	}

	/** Applies the current tool at a screen position; returns true if it was on the canvas. */
	public boolean paint(double mx, double my, boolean erase) {
		int x = (int) Math.floor((mx - this.canvasX) / this.cell);
		int y = (int) Math.floor((my - this.canvasY) / this.cell);
		if (mx < this.canvasX || my < this.canvasY || x >= Sketch.SIZE || y >= Sketch.SIZE) {
			return false;
		}
		this.paintPixel(x, y, erase ? Tool.ERASER : this.tool);
		return true;
	}

	public void paintPixel(int x, int y, Tool use) {
		char[] pixels = this.pixels();
		char ink = Sketch.ALPHABET.charAt(this.color);
		switch (use) {
			case PENCIL -> pixels[y * Sketch.SIZE + x] = ink;
			case ERASER -> pixels[y * Sketch.SIZE + x] = '0';
			case FILL -> fill(pixels, x, y, ink);
			case PICKER -> {
				int index = Sketch.ALPHABET.indexOf(pixels[y * Sketch.SIZE + x]);
				if (index > 0) {
					this.color = index;
				}
				this.tool = Tool.PENCIL;
			}
		}
		this.changed = true;
	}

	private static void fill(char[] pixels, int x, int y, char ink) {
		char target = pixels[y * Sketch.SIZE + x];
		if (target == ink) {
			return;
		}
		Deque<int[]> queue = new ArrayDeque<>();
		queue.add(new int[]{x, y});
		while (!queue.isEmpty()) {
			int[] p = queue.poll();
			if (p[0] < 0 || p[1] < 0 || p[0] >= Sketch.SIZE || p[1] >= Sketch.SIZE || pixels[p[1] * Sketch.SIZE + p[0]] != target) {
				continue;
			}
			pixels[p[1] * Sketch.SIZE + p[0]] = ink;
			queue.add(new int[]{p[0] + 1, p[1]});
			queue.add(new int[]{p[0] - 1, p[1]});
			queue.add(new int[]{p[0], p[1] + 1});
			queue.add(new int[]{p[0], p[1] - 1});
		}
	}

	/** Pages as strings, trailing blank pages dropped. */
	public List<String> pagesForSaving() {
		List<String> out = new ArrayList<>();
		for (char[] page : this.pages) {
			out.add(new String(page));
		}
		while (!out.isEmpty() && out.getLast().chars().allMatch(c -> c == '0')) {
			out.removeLast();
		}
		return out;
	}

	@Override
	public void removed() {
		if (this.changed && ClientPlayNetworking.canSend(SaveSketchPayload.TYPE)) {
			ClientPlayNetworking.send(new SaveSketchPayload(this.hand == InteractionHand.OFF_HAND, this.pagesForSaving()));
		}
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
