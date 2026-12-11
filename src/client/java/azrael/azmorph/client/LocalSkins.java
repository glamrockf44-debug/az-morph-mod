package azrael.azmorph.client;

import azrael.azmorph.client.config.MorphConfig;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** Loads a 64x64 PNG from config/azmorph/skins and registers it as a texture for the local player only. */
public final class LocalSkins {
	private static @Nullable String loadedFile;
	private static ClientAsset.@Nullable ResourceTexture loadedTexture;
	private static @Nullable TextureResources loadedResources;
	private static @Nullable Identifier loadedId;
	private static int counter;
	private static @Nullable String failedFile;
	private static String lastMessage = "";

	private LocalSkins() {}

	public static String lastMessage() { return lastMessage; }

	/** Texture to use for the local player, or null to keep the normal skin. Safe to call every frame. */
	public static ClientAsset.@Nullable ResourceTexture currentTexture() {
		String wanted = MorphConfig.get().current.skinFile;
		if (wanted == null) {
			if (loadedFile != null) unload();
			return null;
		}
		if (wanted.equals(loadedFile)) return loadedTexture;
		if (wanted.equals(failedFile)) return null;
		if (!com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) return null; // texture uploads must happen on the render thread
		if (!load(wanted)) failedFile = wanted;
		return loadedTexture;
	}

	public static List<String> listSkins() {
		List<String> out = new ArrayList<>();
		Path dir = MorphConfig.skinsDir();
		try {
			Files.createDirectories(dir);
			try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
				for (Path p : ds) {
					String n = p.getFileName().toString();
					if (Files.isRegularFile(p) && n.toLowerCase(Locale.ROOT).endsWith(".png")) out.add(n);
				}
			}
		} catch (IOException e) {
			MorphConfig.LOG.warn("[AZ Morph] Could not list skins", e);
		}
		out.sort(String.CASE_INSENSITIVE_ORDER);
		return out;
	}

	/** Checks the file is a real 64x64 PNG. Returns an error message, or null when it is fine. */
	public static @Nullable String validate(String fileName) {
		Path p = MorphConfig.skinsDir().resolve(fileName);
		try (InputStream in = Files.newInputStream(p); NativeImage img = NativeImage.read(in)) {
			if (img.getWidth() != 64 || img.getHeight() != 64) {
				return "Skin must be 64x64 (this one is " + img.getWidth() + "x" + img.getHeight() + ")";
			}
			return null;
		} catch (Exception e) {
			return "Not a readable PNG: " + fileName;
		}
	}

	/** Called from the UI. Returns true when the skin was applied. */
	public static boolean select(String fileName) {
		String err = validate(fileName);
		if (err != null) { lastMessage = err; return false; }
		MorphConfig.get().current.skinFile = fileName;
		failedFile = null;
		boolean ok = load(fileName);
		if (!ok) MorphConfig.get().current.skinFile = null;
		MorphConfig.save();
		return ok;
	}

	public static void reset() {
		MorphConfig.get().current.skinFile = null;
		failedFile = null;
		unload();
		MorphConfig.save();
		lastMessage = "Back to your normal skin";
	}

	private static boolean load(String fileName) {
		Path p = MorphConfig.skinsDir().resolve(fileName);
		try (InputStream in = Files.newInputStream(p); NativeImage img = NativeImage.read(in)) {
			if (img.getWidth() != 64 || img.getHeight() != 64) {
				lastMessage = "Skin must be 64x64";
				return false;
			}
			Identifier id = Identifier.fromNamespaceAndPath("azmorph", "local_skin/" + (counter++));
			TextureResources res = TextureResources.from2dImage(id::toString, img);
			Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(res));
			unload();
			loadedId = id;
			loadedResources = res;
			loadedFile = fileName;
			loadedTexture = new ClientAsset.ResourceTexture(id, id);
			lastMessage = "Skin applied: " + fileName;
			return true;
		} catch (Exception e) {
			MorphConfig.LOG.warn("[AZ Morph] Could not load skin {}", fileName, e);
			lastMessage = "Could not load " + fileName;
			return false;
		}
	}

	private static void unload() {
		if (loadedId != null) Minecraft.getInstance().getTextureManager().release(loadedId);
		if (loadedResources != null) {
			try { loadedResources.close(); } catch (Exception ignored) {}
		}
		loadedId = null; loadedResources = null; loadedFile = null; loadedTexture = null;
	}

	public static void openFolder() {
		try {
			Files.createDirectories(MorphConfig.skinsDir());
		} catch (IOException ignored) {}
		Blaze3D.openPath(MorphConfig.skinsDir());
	}
}
