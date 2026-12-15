package de.cozypixel.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CozyPixelClient implements ClientModInitializer {
    // Tanne-Farben (ARGB)
    static final int GREEN = 0xFF327846, GREEN_L = 0xFF64AA78, DARK = 0xFF0C1E11;
    static final int RED = 0xFFE6323C, GOLD = 0xFFFFDC5A, SNOW = 0xFFFFFFFF;
    static final int[] BULBS = {0xFFFF4650, 0xFFFFD246, 0xFF5ADC6E, 0xFF5AAAFF};

    static Screen lastScreen;
    static long openedAt;
    static float hotbarX = -1;
    static long lastFrame = System.nanoTime();
    static final List<float[]> flakes = new ArrayList<>();
    static final Random RNG = new Random();

    @Override
    public void onInitializeClient() {
        // Screen-Animationen + Deko
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen != lastScreen) { lastScreen = screen; openedAt = System.currentTimeMillis(); }
            if (screen instanceof TitleScreen) return;
            ScreenEvents.beforeRender(screen).register((s, g, mx, my, delta) -> {
                float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 260f);
                float e = easeOutBack(t);
                float scale = 0.88f + 0.12f * e;
                float cx = s.width / 2f, cy = s.height / 2f;
                g.pose().pushMatrix();
                g.pose().translate(cx, cy + (1f - e) * 18f);
                g.pose().scale(scale, scale);
                g.pose().translate(-cx, -cy);
            });
            ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                g.pose().popMatrix();
                boolean container = s instanceof AbstractContainerScreen;
                if (!container) drawFrame(g, s.width, s.height);
                drawSnow(g, s.width, s.height, container ? 25 : 60);
            });
        });

        // Gleitender Hotbar-Rahmen + Schnee im HUD
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath("cozypixel", "slide_selection"), (g, tick) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui) return;
                int w = g.guiWidth(), h = g.guiHeight();
                int target = w / 2 - 91 - 1 + mc.player.getInventory().getSelectedSlot() * 20;
                if (hotbarX < 0) hotbarX = target;
                hotbarX += (target - hotbarX) * 0.35f;
                int x = Math.round(hotbarX), y = h - 23;
                // goldener Glow, der zum neuen Slot gleitet
                outline(g, x - 1, y - 1, 26, 25, 0x66FFDC5A);
                outline(g, x, y, 24, 23, GOLD);
                outline(g, x + 1, y + 1, 22, 21, RED);
            });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("cozypixel", "snow"), (g, tick) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen != null) return;
            drawSnow(g, g.guiWidth(), g.guiHeight(), 18);
        });
    }

    static float easeOutBack(float t) {
        float c1 = 1.70158f, c3 = c1 + 1;
        return 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
    }

    static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c); g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c); g.fill(x + w - 1, y, x + w, y + h, c);
    }

    // Tanne-Rahmen mit Schnee und blinkender Lichterkette um Menüs (z.B. Einstellungen)
    static void drawFrame(GuiGraphics g, int w, int h) {
        g.fill(0, 0, w, 4, DARK); g.fill(0, h - 4, w, h, DARK);
        g.fill(0, 0, 4, h, DARK); g.fill(w - 4, 0, w, h, DARK);
        g.fill(1, 1, w - 1, 3, GREEN); g.fill(1, h - 3, w - 1, h - 1, GREEN);
        g.fill(1, 1, 3, h - 1, GREEN); g.fill(w - 3, 1, w - 1, h - 1, GREEN);
        g.fill(1, 1, w - 1, 2, GREEN_L);
        g.fill(0, 0, w, 2, SNOW);
        for (int x = 3; x < w - 3; x += 7) if ((x * 7) % 11 < 4) g.fill(x, 2, x + 2, 4, SNOW);
        int phase = (int) (System.currentTimeMillis() / 500);
        for (int i = 0, x = 6; x < w - 6; x += 12, i++) {
            int c = BULBS[(i + phase) % 4];
            g.fill(x, 5, x + 2, 8, c); g.fill(x, 5, x + 1, 6, SNOW);
        }
        // Zuckerstangen-Linie unten
        for (int x = 4; x < w - 4; x += 3) g.fill(x, h - 6, x + 2, h - 5, ((x / 3) % 2 == 0) ? RED : SNOW);
    }

    static void drawSnow(GuiGraphics g, int w, int h, int count) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        while (flakes.size() < count) flakes.add(new float[]{RNG.nextFloat() * w, RNG.nextFloat() * h, 8 + RNG.nextFloat() * 14, RNG.nextFloat() * 6.28f, RNG.nextInt(2) + 1});
        while (flakes.size() > count) flakes.remove(flakes.size() - 1);
        for (float[] f : flakes) {
            f[1] += f[2] * dt; f[3] += dt * 1.5f;
            if (f[1] > h) { f[1] = -2; f[0] = RNG.nextFloat() * w; }
            int x = (int) (f[0] + Math.sin(f[3]) * 4), y = (int) f[1], s = (int) f[4];
            g.fill(x, y, x + s, y + s, 0xCCFFFFFF);
        }
    }
}
