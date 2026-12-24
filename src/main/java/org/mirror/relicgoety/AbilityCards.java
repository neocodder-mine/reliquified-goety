package org.mirror.relicgoety;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;

final class AbilityCards {
    private AbilityCards() {}

    // Relics 0.8 expects a texture even when the ability has no custom artwork.
    static void reload(ResourceManager resources) {
        for (var entry : ReliquifiedGoety.ITEMS.getEntries()) {
            if (!(entry.get() instanceof ResearchRelicItem item)) continue;
            var id = entry.getId().getPath();
            for (var ability : item.getAbilitiesData().getAbilities().keySet()) {
                var card = ResourceLocation.fromNamespaceAndPath("relics",
                        "textures/gui/description/cards/" + id + "/" + ability + ".png");
                if (resources.getResource(card).isPresent()) continue;
                var icon = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "textures/item/" + id + ".png");
                try (var stream = resources.open(icon); var image = NativeImage.read(stream)) {
                    var background = new NativeImage(20, 29, false);
                    background.fillRect(0, 0, 20, 29, 0xff271532);
                    int size = Math.min(image.getWidth(), image.getHeight());
                    for (int y = 0; y < 16; y++) {
                        for (int x = 0; x < 16; x++) {
                            int color = image.getPixelRGBA(x * size / 16, y * size / 16);
                            if (color >>> 24 != 0) background.setPixelRGBA(x + 2, y + 6, color);
                        }
                    }
                    Minecraft.getInstance().getTextureManager().register(card, new DynamicTexture(background));
                } catch (IOException e) {
                    com.mojang.logging.LogUtils.getLogger().warn("Cannot load ability icon {}", icon, e);
                }
            }
        }
    }
}
