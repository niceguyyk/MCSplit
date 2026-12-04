package dev.mcsplit.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class SplitScreen extends Screen {
    private final Screen parent;
    private int desiredCount;
    private boolean damage;
    private boolean loaded;
    private boolean binding;
    public SplitScreen(Screen parent) { super(Text.literal("MCSplit")); this.parent = parent; }
    @Override protected void init() {
        if (!loaded) { desiredCount = MCSplitClient.count; damage = MCSplitClient.vulnerable; loaded = true; }
        build();
        MCSplitClient.send(0, 0, false);
    }
    public void received() {
        desiredCount = MCSplitClient.count; damage = MCSplitClient.vulnerable; build();
    }
    private void build() {
        clearChildren();
        int x = width / 2 - 150, y = height / 2 - 116;
        boolean supported = MCSplitClient.supported();
        addDrawableChild(ButtonWidget.builder(Text.literal("−"), b -> { desiredCount = Math.max(1, desiredCount - 1); build(); }).dimensions(x, y + 40, 30, 20).build()).active = supported;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> { desiredCount = Math.min(8, desiredCount + 1); build(); }).dimensions(x + 270, y + 40, 30, 20).build()).active = supported;
        addDrawableChild(ButtonWidget.builder(Text.literal("Idle body damage: " + (damage ? "On" : "Off")), b -> { damage = !damage; build(); }).dimensions(x, y + 64, 300, 20).build()).active = supported;
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply player settings"), b -> MCSplitClient.send(1, desiredCount, damage)).dimensions(x, y + 88, 300, 20).build()).active = supported;
        addDrawableChild(ButtonWidget.builder(Text.literal("Switch to next player"), b -> { MCSplitClient.send(2, 0, false); client.setScreen(null); }).dimensions(x, y + 112, 300, 20).build()).active = supported && MCSplitClient.count > 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Require Left Alt: " + (MCSplitClient.requireLeftAlt ? "On" : "Off")), b -> { MCSplitClient.requireLeftAlt = !MCSplitClient.requireLeftAlt; ClientSettings.save(); build(); }).tooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal("Hold Left Alt while pressing your switch key. If Left Alt is the switch key, press it alone."))).dimensions(x, y + 136, 147, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD: " + (MCSplitClient.showHud ? "On" : "Off")), b -> { MCSplitClient.showHud = !MCSplitClient.showHud; ClientSettings.save(); build(); }).dimensions(x + 153, y + 136, 147, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(binding ? "Press a key (Esc to cancel)" : "Switch key: " + (MCSplitClient.usesLeftAltModifier() ? "Left Alt + " : "") + MCSplitClient.keyName()), b -> { binding = true; build(); }).dimensions(x, y + 160, 300, 18).build());
        for (int i = 0; i < MCSplitClient.count; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((i == MCSplitClient.active ? "[" : "") + (i + 1) + (i == MCSplitClient.active ? "]" : "")), b -> { MCSplitClient.send(3, index, false); client.setScreen(null); }).tooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal(MCSplitClient.names.get(i)))).dimensions(x + i * 38, y + 180, 34, 16).build()).active = supported && i != MCSplitClient.active;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(x, y + 200, 300, 20).build());
    }
    @Override public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        super.render(draw, mouseX, mouseY, delta);
        int y = height / 2 - 116;
        draw.drawCenteredTextWithShadow(textRenderer, title, width / 2, y, 0x80EDAE);
        draw.drawCenteredTextWithShadow(textRenderer, "One account. Multiple bodies.", width / 2, y + 12, 0xCCCCCC);
        draw.drawCenteredTextWithShadow(textRenderer, "Players: " + desiredCount + " / 8 (including you)", width / 2, y + 46, 0xFFFFFF);

        String status = MCSplitClient.supported() ? MCSplitClient.message : "Install MCSplit on this server to use it.";
        draw.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(status, width - 16), width / 2, y + 224, 0xCCCCCC);
        if (MCSplitClient.supported() && MCSplitClient.active < MCSplitClient.names.size())
            draw.drawCenteredTextWithShadow(textRenderer, "Active: " + MCSplitClient.names.get(MCSplitClient.active), width / 2, y + 24, 0x80EDAE);
    }
    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (binding) {
            if (key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && key >= 32 && key <= 348) {
                MCSplitClient.switchKey = key; ClientSettings.save();
            }
            binding = false; build(); return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { client.setScreen(parent); }
}
