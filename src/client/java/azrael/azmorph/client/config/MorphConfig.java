package azrael.azmorph.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Persists the current look and named presets to config/azmorph.json. */
public final class MorphConfig {
	public static final Logger LOG = LoggerFactory.getLogger("azmorph");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	public static final int MAX_PRESETS = 12;

	private static MorphConfig instance;

	public Morph current = new Morph();
	public Map<String, Morph> presets = new LinkedHashMap<>();

	public static MorphConfig get() {
		if (instance == null) load();
		return instance;
	}

	public static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("azmorph.json");
	}

	public static Path skinsDir() {
		return FabricLoader.getInstance().getConfigDir().resolve("azmorph").resolve("skins");
	}

	public static void load() {
		MorphConfig cfg = null;
		Path f = file();
		if (Files.exists(f)) {
			try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
				cfg = GSON.fromJson(r, MorphConfig.class);
			} catch (Exception e) {
				LOG.warn("[AZ Morph] Could not read {}, starting fresh", f, e);
			}
		}
		boolean fresh = cfg == null;
		if (cfg == null) cfg = new MorphConfig();
		if (cfg.current == null) cfg.current = new Morph();
		if (cfg.presets == null) cfg.presets = new LinkedHashMap<>();
		cfg.current.sanitize();
		cfg.presets.values().removeIf(m -> m == null);
		cfg.presets.values().forEach(Morph::sanitize);
		if (fresh) cfg.addStarterPresets();
		instance = cfg;
		try {
			Files.createDirectories(skinsDir());
		} catch (IOException e) {
			LOG.warn("[AZ Morph] Could not create skins folder", e);
		}
		if (fresh) save();
	}

	private void addStarterPresets() {
		presets.put("Classic", new Morph());
		Morph kitty = new Morph();
		kitty.catEars = true; kitty.tail = true; kitty.headSize = 1.15f;
		presets.put("Kitty", kitty);
		Morph angel = new Morph();
		angel.wings = true; angel.wingsColor = 0xFFF6D8; angel.overallScale = 0.8f; angel.headSize = 1.25f;
		presets.put("Little Angel", angel);
		Morph tall = new Morph();
		tall.legLength = 1.3f; tall.armLength = 1.2f; tall.bodyWidth = 0.9f; tall.armStyle = Morph.ARMS_SLIM;
		presets.put("Tall & Slim", tall);
	}

	public static void save() {
		if (instance == null) return;
		Path f = file();
		try {
			Files.createDirectories(f.getParent());
			Path tmp = f.resolveSibling("azmorph.json.tmp");
			try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, w);
			}
			Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOG.warn("[AZ Morph] Could not save {}", f, e);
		}
	}
}
