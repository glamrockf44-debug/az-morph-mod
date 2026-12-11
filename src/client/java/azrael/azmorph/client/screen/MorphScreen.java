package azrael.azmorph.client.screen;

import azrael.azmorph.client.LocalSkins;
import azrael.azmorph.client.config.Morph;
import azrael.azmorph.client.config.MorphConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The Morph customization screen: live rotating preview on the left, three tabs on the right. */
public class MorphScreen extends Screen {
	private enum Tab { BODY, PARTS, SKIN }

	private static Tab tab = Tab.BODY;
	private static int part = 0; // 0 cat ears, 1 tail, 2 wings
	private static final String[] PART_NAMES = {"Cat ears", "Tail", "Wings"};

	private int previewX0, previewY0, previewX1, previewY1;
	private int contentX, contentW;
	private String message = "";
	private EditBox presetName;
	private int presetIndex = 0;
	private int swatchX, swatchY;
	private int skinLabelX, skinLabelY, presetLabelY;

	public MorphScreen() {
		super(Component.literal("Morph"));
	}

	private Morph m() { return MorphConfig.get().current; }

	@Override
	protected void init() {
		int pw = Math.max(90, Math.min(140, this.width / 3));
		previewX0 = 8; previewY0 = 22; previewX1 = 8 + pw; previewY1 = this.height - 32;
		contentX = previewX1 + 10;
		contentW = Math.min(330, this.width - contentX - 8);
		int tabW = (contentW - 8) / 3;
		int ty = 22;
		addTab("Body", Tab.BODY, contentX, ty, tabW);
		addTab("Parts", Tab.PARTS, contentX + tabW + 4, ty, tabW);
		addTab("Skin & Presets", Tab.SKIN, contentX + 2 * (tabW + 4), ty, tabW);
		int y = 48;
		switch (tab) {
			case BODY -> initBody(y);
			case PARTS -> initParts(y);
			case SKIN -> initSkin(y);
		}
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
			.bounds(this.width / 2 - 75, this.height - 26, 150, 20).build());
	}

	private void addTab(String label, Tab t, int x, int y, int w) {
		Button b = addRenderableWidget(Button.builder(Component.literal(label), btn -> { tab = t; message = ""; rebuildWidgets(); })
			.bounds(x, y, w, 20).build());
		b.active = tab != t;
	}

	private void initBody(int y) {
		int colW = (contentW - 4) / 2;
		int x2 = contentX + colW + 4;
		Morph m = m();
		addRenderableWidget(new MorphSlider(contentX, y, colW, "Scale", 0.5, 1.5, false, () -> m.overallScale, v -> m().overallScale = v.floatValue()));
		addRenderableWidget(new MorphSlider(x2, y, colW, "Head", 0.5, 2.0, false, () -> m.headSize, v -> m().headSize = v.floatValue()));
		y += 24;
		addRenderableWidget(new MorphSlider(contentX, y, colW, "Arm length", 0.5, 1.5, false, () -> m.armLength, v -> m().armLength = v.floatValue()));
		addRenderableWidget(new MorphSlider(x2, y, colW, "Arm size", 0.5, 1.75, false, () -> m.armSize, v -> m().armSize = v.floatValue()));
		y += 24;
		addRenderableWidget(new MorphSlider(contentX, y, colW, "Leg length", 0.5, 1.5, false, () -> m.legLength, v -> m().legLength = v.floatValue()));
		addRenderableWidget(new MorphSlider(x2, y, colW, "Body width", 0.6, 1.6, false, () -> m.bodyWidth, v -> m().bodyWidth = v.floatValue()));
		y += 24;
		addRenderableWidget(Button.builder(armLabel(), b -> {
			Morph mm = m();
			mm.armStyle = switch (mm.armStyle) {
				case Morph.ARMS_AUTO -> Morph.ARMS_CLASSIC;
				case Morph.ARMS_CLASSIC -> Morph.ARMS_SLIM;
				default -> Morph.ARMS_AUTO;
			};
			b.setMessage(armLabel());
		}).bounds(contentX, y, colW, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Reset body"), b -> { m().resetBody(); rebuildWidgets(); })
			.bounds(x2, y, colW, 20).build());
	}

	private Component armLabel() {
		String s = switch (m().armStyle) {
			case Morph.ARMS_CLASSIC -> "Classic";
			case Morph.ARMS_SLIM -> "Slim";
			default -> "Auto (from skin)";
		};
		return Component.literal("Arms: " + s);
	}

	private boolean partOn() {
		Morph m = m();
		return switch (part) { case 0 -> m.catEars; case 1 -> m.tail; default -> m.wings; };
	}

	private void setPartOn(boolean on) {
		Morph m = m();
		switch (part) { case 0 -> m.catEars = on; case 1 -> m.tail = on; default -> m.wings = on; }
	}

	private int partColor() {
		Morph m = m();
		return switch (part) { case 0 -> m.catEarsColor; case 1 -> m.tailColor; default -> m.wingsColor; };
	}

	private void setPartColor(int rgb) {
		Morph m = m();
		switch (part) { case 0 -> m.catEarsColor = rgb; case 1 -> m.tailColor = rgb; default -> m.wingsColor = rgb; }
	}

	private void initParts(int y) {
		int colW = (contentW - 4) / 2;
		int x2 = contentX + colW + 4;
		addRenderableWidget(Button.builder(Component.literal("Part: " + PART_NAMES[part]), b -> { part = (part + 1) % 3; rebuildWidgets(); })
			.bounds(contentX, y, colW, 20).build());
		addRenderableWidget(Button.builder(onOff(), b -> { setPartOn(!partOn()); b.setMessage(onOff()); })
			.bounds(x2, y, colW, 20).build());
		y += 26;
		int sw = contentW - 30;
		addRenderableWidget(new MorphSlider(contentX, y, sw, "Red", 0, 255, true, () -> (partColor() >> 16) & 255,
			v -> setPartColor((partColor() & 0x00FFFF) | (v.intValue() << 16))));
		swatchX = contentX + sw + 4; swatchY = y;
		y += 24;
		addRenderableWidget(new MorphSlider(contentX, y, sw, "Green", 0, 255, true, () -> (partColor() >> 8) & 255,
			v -> setPartColor((partColor() & 0xFF00FF) | (v.intValue() << 8))));
		y += 24;
		addRenderableWidget(new MorphSlider(contentX, y, sw, "Blue", 0, 255, true, () -> partColor() & 255,
			v -> setPartColor((partColor() & 0xFFFF00) | v.intValue())));
		y += 26;
		int[] quick = {0xF2A65A, 0x3B3B3B, 0xFFFFFF, 0xFF9EC7, 0x8FD3FF, 0xB48CFF};
		String[] names = {"Ginger", "Coal", "Snow", "Pink", "Sky", "Lilac"};
		int qw = (contentW - 5 * 3) / 6;
		for (int i = 0; i < quick.length; i++) {
			int c = quick[i];
			addRenderableWidget(Button.builder(Component.literal(names[i]), b -> { setPartColor(c); rebuildWidgets(); })
				.bounds(contentX + i * (qw + 3), y, qw, 20).build());
		}
	}

	private Component onOff() {
		return Component.literal(PART_NAMES[part] + ": " + (partOn() ? "ON" : "OFF"));
	}

	private List<String> presetNames() {
		return new ArrayList<>(MorphConfig.get().presets.keySet());
	}

	private void initSkin(int y) {
		int colW = (contentW - 4) / 2;
		int x2 = contentX + colW + 4;
		addRenderableWidget(Button.builder(Component.literal("Load skin..."), b -> this.minecraft.gui.setScreen(new SkinPickerScreen(this)))
			.bounds(contentX, y, colW, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Open skins folder"), b -> LocalSkins.openFolder())
			.bounds(x2, y, colW, 20).build());
		y += 24;
		addRenderableWidget(Button.builder(Component.literal("Reset to default"), b -> { LocalSkins.reset(); message = LocalSkins.lastMessage(); })
			.bounds(contentX, y, colW, 20).build());
		skinLabelX = x2 + 2; skinLabelY = y + 6;
		y += 38;
		presetLabelY = y - 11;
		presetName = new EditBox(this.font, contentX, y, colW, 20, Component.literal("Preset name"));
		presetName.setMaxLength(24);
		presetName.setHint(Component.literal("Preset name"));
		addRenderableWidget(presetName);
		addRenderableWidget(Button.builder(Component.literal("Save preset"), b -> savePreset()).bounds(x2, y, colW, 20).build());
		y += 24;
		List<String> names = presetNames();
		if (presetIndex >= names.size()) presetIndex = 0;
		String sel = names.isEmpty() ? "(none)" : names.get(presetIndex);
		Button cycle = addRenderableWidget(Button.builder(Component.literal("Preset: " + sel), b -> {
			if (!names.isEmpty()) presetIndex = (presetIndex + 1) % names.size();
			rebuildWidgets();
		}).bounds(contentX, y, colW, 20).build());
		cycle.active = names.size() > 1;
		int hw = (colW - 4) / 2;
		Button load = addRenderableWidget(Button.builder(Component.literal("Load"), b -> loadPreset(sel)).bounds(x2, y, hw, 20).build());
		Button del = addRenderableWidget(Button.builder(Component.literal("Delete"), b -> deletePreset(sel)).bounds(x2 + hw + 4, y, hw, 20).build());
		load.active = del.active = !names.isEmpty();
	}

	private void savePreset() {
		String name = presetName == null ? "" : presetName.getValue().trim();
		if (name.isEmpty()) { message = "Type a name for the preset first"; return; }
		MorphConfig cfg = MorphConfig.get();
		if (!cfg.presets.containsKey(name) && cfg.presets.size() >= MorphConfig.MAX_PRESETS) {
			message = "Preset list is full (" + MorphConfig.MAX_PRESETS + "). Delete one first.";
			return;
		}
		cfg.presets.put(name, cfg.current.copy());
		MorphConfig.save();
		presetIndex = presetNames().indexOf(name);
		message = "Saved preset \"" + name + "\"";
		rebuildWidgets();
	}

	private void loadPreset(String name) {
		Morph p = MorphConfig.get().presets.get(name);
		if (p == null) return;
		MorphConfig.get().current = p.copy().sanitize();
		MorphConfig.save();
		message = "Loaded \"" + name + "\"";
		rebuildWidgets();
	}

	private void deletePreset(String name) {
		if (MorphConfig.get().presets.remove(name) != null) {
			MorphConfig.save();
			message = "Deleted \"" + name + "\"";
			presetIndex = 0;
			rebuildWidgets();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		g.centeredText(this.font, "AZ Morph", this.width / 2, 8, 0xFFFFFFFF);
		g.fill(previewX0, previewY0, previewX1, previewY1, 0x66000000);
		g.outline(previewX0, previewY0, previewX1 - previewX0, previewY1 - previewY0, 0xFF8A6BE0);
		extractPreview(g);
		if (tab == Tab.PARTS) {
			g.fill(swatchX, swatchY, swatchX + 24, swatchY + 68, 0xFF000000 | partColor());
			g.outline(swatchX, swatchY, 24, 68, 0xFFFFFFFF);
		}
		if (tab == Tab.SKIN) {
			String skin = m().skinFile == null ? "Normal skin" : m().skinFile;
			int maxW = contentX + contentW - skinLabelX;
			String shown = this.font.plainSubstrByWidth("Skin: " + skin, maxW);
			g.text(this.font, shown, skinLabelX, skinLabelY, 0xFFFFE08A);
			g.text(this.font, "Presets", contentX, presetLabelY, 0xFFFFFFFF);
		}
		if (!message.isEmpty()) g.centeredText(this.font, message, contentX + contentW / 2, this.height - 44, 0xFFB8F0B8);
	}

	private void extractPreview(GuiGraphicsExtractor g) {
		LocalPlayer player = this.minecraft.player;
		if (player == null) {
			g.centeredText(this.font, "Join a world", (previewX0 + previewX1) / 2, (previewY0 + previewY1) / 2, 0xFFCCCCCC);
			return;
		}
		EntityRenderDispatcher dispatcher = this.minecraft.getEntityRenderDispatcher();
		EntityRenderer<? super LocalPlayer, ?> renderer = dispatcher.getRenderer(player);
		EntityRenderState state = renderer.createRenderState(player, 1.0f);
		state.shadowPieces.clear();
		state.outlineColor = 0;
		float spin = (float) ((System.currentTimeMillis() % 9000L) / 9000.0 * 360.0);
		if (state instanceof LivingEntityRenderState living) {
			living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
			living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
			living.eyeHeight = living.eyeHeight / living.scale;
			living.scale = 1.0f;
			living.bodyRot = 180.0f + spin;
			living.yRot = 0.0f;
			living.xRot = 0.0f;
			if (living.pose == Pose.FALL_FLYING) living.xRot = 0.0f;
		}
		Morph m = m();
		float grow = m.overallScale * (1.0f + Math.max(0f, m.legLength - 1.0f) * 0.4f + Math.max(0f, m.headSize - 1.0f) * 0.3f);
		float boxH = previewY1 - previewY0;
		float boxW = previewX1 - previewX0;
		float size = Math.min(boxH * 0.40f, boxW * 0.75f) / Math.max(1.0f, grow);
		float translateY = state.boundingBoxHeight * Math.max(1.0f, grow) / 2.0f + 0.0625f;
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
		Quaternionf camera = new Quaternionf();
		g.entity(state, size, new Vector3f(0.0f, translateY, 0.0f), rotation, camera, previewX0 + 1, previewY0 + 1, previewX1 - 1, previewY1 - 1);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		MorphConfig.save();
	}
}
