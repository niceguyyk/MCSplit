package dev.mcsplit.mixin;

import dev.mcsplit.client.SplitScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin extends Screen {
    protected GameMenuScreenMixin(Text title) { super(title); }
    @Inject(method = "initWidgets", at = @At("TAIL"))
    private void mcsplit$button(CallbackInfo ci) {
        addDrawableChild(ButtonWidget.builder(Text.literal("MCSplit"), b -> client.setScreen(new SplitScreen(this)))
            .dimensions(8, 8, 100, 20).build());
    }
}
