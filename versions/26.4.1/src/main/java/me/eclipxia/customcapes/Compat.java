package me.eclipxia.customcapes;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Version specific calls for 26.4.1. */
public final class Compat {
	private Compat() {}

	/** The texture manager does not own external textures, so they are closed here. */
	private static final Map<Identifier, TextureResources> TEXTURES = new HashMap<>();

	/** Registers the png bytes as a texture and returns its {@link Identifier} handle. */
	public static Object registerTexture(String name, byte[] png) throws IOException {
		try (InputStream in = new ByteArrayInputStream(png); NativeImage image = NativeImage.read(in)) {
			final Identifier id = Identifier.fromNamespaceAndPath(
					"custom_capes",
					name.toLowerCase().replaceAll("[^a-z0-9/._-]", "_")
			);
			final TextureResources texture = TextureResources.from2dImage(() -> "custom_capes/" + id.getPath(), image);
			Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture));
			final TextureResources old = TEXTURES.put(id, texture);
			if (old != null) {
				old.close();
			}
			return id;
		}
	}

	/** Frees a texture returned by {@link #registerTexture}. */
	public static void release(Object handle) {
		if (handle instanceof Identifier id) {
			Minecraft.getInstance().getTextureManager().release(id);
			final TextureResources texture = TEXTURES.remove(id);
			if (texture != null) {
				texture.close();
			}
		}
	}
}
