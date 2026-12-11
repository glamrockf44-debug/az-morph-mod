package azrael.azmorph.client.screen;

import azrael.azmorph.client.LocalSkins;
import azrael.azmorph.client.config.MorphConfig;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lists the PNG files in config/azmorph/skins so the player can pick one. */
public class SkinPickerScreen extends Screen {
	private static final int PER_PAGE = 6;
	private final Screen parent;
	private List<String> files = List.of();
	private int page = 0;
	private String message = "";

	public SkinPickerScreen(Screen parent) {
		super(Component.literal("Load skin"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		files = LocalSkins.listSkins();
		int pages = Math.max(1, (files.size() + PER_PAGE - 1) / PER_PAGE);
		page = Math.min(page, pages - 1);
		int w = Math.min(240, this.width - 40);
		int x = (this.width - w) / 2;
		int y = 40;
		for (int i = page * PER_PAGE; i < Math.min(files.size(), (page + 1) * PER_PAGE); i++) {
			String f = files.get(i);
			String shown = f.length() > 34 ? f.substring(0, 31) + "..." : f;
			addRenderableWidget(Button.builder(Component.literal(shown), b -> pick(f)).bounds(x, y, w, 20).build());
			y += 22;
		}
		int by = this.height - 50;
		Button prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); }).bounds(x, by, 20, 20).build());
		prev.active = page > 0;
		addRenderableWidget(Button.builder(Component.literal("Open skins folder"), b -> LocalSkins.openFolder()).bounds(x + 24, by, w / 2 - 26, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Refresh"), b -> rebuildWidgets()).bounds(x + w / 2 + 2, by, w / 2 - 26, 20).build());
		Button next = addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); }).bounds(x + w - 20, by, 20, 20).build());
		next.active = page < pages - 1;
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(x, this.height - 26, w, 20).build());
	}

	private void pick(String file) {
		if (LocalSkins.select(file)) {
			this.minecraft.gui.setScreen(parent);
		} else {
			message = LocalSkins.lastMessage();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		g.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
		if (files.isEmpty()) {
			g.centeredText(this.font, "No skins yet. Put a 64x64 .png in:", this.width / 2, 50, 0xFFDDDDDD);
			g.centeredText(this.font, "config/azmorph/skins", this.width / 2, 62, 0xFFFFE08A);
			g.centeredText(this.font, "then press Refresh.", this.width / 2, 74, 0xFFDDDDDD);
		} else {
			g.centeredText(this.font, "Pick a 64x64 PNG (" + files.size() + " found)", this.width / 2, 26, 0xFFDDDDDD);
		}
		if (!message.isEmpty()) g.centeredText(this.font, message, this.width / 2, this.height - 64, 0xFFFF8080);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	@Override
	public void removed() {
		MorphConfig.save();
	}
}
