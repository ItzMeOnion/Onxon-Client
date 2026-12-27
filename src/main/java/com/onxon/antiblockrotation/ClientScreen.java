package com.onxon.antiblockrotation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class ClientScreen extends Screen {
    private static final String TITLE = "Onxon client";
    private static final String[] LABELS = {"Name", "Balance", "Shards", "Kills", "Deaths", "Playtime"};

    private static final int PANEL_BG = 0xA0050509;
    private static final int PANEL_BORDER = 0xFF2A2A40;
    private static final int HEADER_BG = 0xF0101018;

    private final Screen parent;
    private ButtonWidget toggle;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;

    public ClientScreen(Screen parent) {
        super(Text.literal(TITLE));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config config = Config.INSTANCE;
        panelW = 300;
        panelH = 290;
        panelX = this.width / 2 - panelW / 2;
        panelY = Math.max(6, this.height / 2 - panelH / 2);

        String[] values = {config.name, config.balance, config.shards, config.kills, config.deaths, config.playtime};
        @SuppressWarnings("unchecked")
        Consumer<String>[] setters = new Consumer[] {
                (Consumer<String>) v -> config.name = v,
                (Consumer<String>) v -> config.balance = v,
                (Consumer<String>) v -> config.shards = v,
                (Consumer<String>) v -> config.kills = v,
                (Consumer<String>) v -> config.deaths = v,
                (Consumer<String>) v -> config.playtime = v,
        };

        for (int i = 0; i < LABELS.length; i++) {
            int y = panelY + 48 + i * 30;
            TextFieldWidget field = new TextFieldWidget(this.textRenderer, panelX + 90, y, 194, 20,
                    Text.literal(LABELS[i]));
            field.setMaxLength(64);
            field.setText(values[i] == null ? "" : values[i]);
            field.setPlaceholder(Text.literal("Original").formatted(net.minecraft.util.Formatting.DARK_GRAY));
            field.setChangedListener(setters[i]);
            this.addDrawableChild(field);
        }

        toggle = ButtonWidget.builder(toggleText(), button -> {
                    config.enabled = !config.enabled;
                    button.setMessage(toggleText());
                    Config.save();
                })
                .dimensions(panelX + 16, panelY + 236, 130, 20)
                .build();
        this.addDrawableChild(toggle);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> this.close())
                .dimensions(panelX + panelW - 16 - 130, panelY + 236, 130, 20)
                .build());
    }

    private Text toggleText() {
        return Text.literal("Sidebar: " + (Config.INSTANCE.enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        drawFancyTitle(context);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        // Panel: border, body, header strip, then an animated accent line.
        context.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, PANEL_BORDER);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL_BG);
        context.fill(panelX, panelY, panelX + panelW, panelY + 34, HEADER_BG);

        long phase = System.currentTimeMillis() % 6000L;
        float t = phase / 6000f;
        int segments = panelW / 4;
        for (int i = 0; i < segments; i++) {
            float along = (float) i / segments;
            int color = gradient(t, along);
            int x = panelX + i * 4;
            context.fill(x, panelY + 33, Math.min(x + 4, panelX + panelW), panelY + 35, color);
        }
    }

    private void drawFancyTitle(DrawContext context) {
        String title = TITLE;
        float scale = 1.5f;
        int totalWidth = (int) (this.textRenderer.getWidth(title) * scale);
        int x = this.width / 2 - totalWidth / 2;
        int y = panelY + 10;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x, y);
        context.getMatrices().scale(scale, scale);
        int cx = 0;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            float along = (float) i / Math.max(1, title.length() - 1);
            int color = gradient((System.currentTimeMillis() % 6000L) / 6000f, along);
            Text letter = Text.literal(ch).setStyle(Style.EMPTY.withColor(color).withBold(true));
            context.drawText(this.textRenderer, letter, cx, 0, color, true);
            cx += this.textRenderer.getWidth(ch);
        }
        context.getMatrices().popMatrix();
    }

    /** Cycles through a cyan-to-violet-to-pink palette. t and along are both 0..1. */
    private static int gradient(float t, float along) {
        float p = (t + along) % 1f;
        float a = (float) (0.5 + 0.5 * Math.sin(p * Math.PI * 2));
        int r = (int) (110 + 130 * a);
        int g = (int) (90 + 80 * (1 - a));
        int b = (int) (210 + 45 * a);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        Config.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}
