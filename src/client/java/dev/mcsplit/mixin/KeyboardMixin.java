package dev.mcsplit.mixin;

import dev.mcsplit.client.MCSplitClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public abstract class KeyboardMixin {
    @Unique private int mcsplit$consumed = -1;
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void mcsplit$switch(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (window != client.getWindow().getHandle()) return;
        if (key == mcsplit$consumed) {
            if (action == GLFW.GLFW_RELEASE) mcsplit$consumed = -1;
            ci.cancel(); return;
        }
        if (client.player == null || client.currentScreen != null || key != MCSplitClient.switchKey || action != GLFW.GLFW_PRESS) return;
        if (MCSplitClient.usesLeftAltModifier() && !InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_LEFT_ALT)) return;
        if (!MCSplitClient.supported()) return;
        MCSplitClient.send(2, 0, false);
        mcsplit$consumed = key;
        ci.cancel();
    }
}
