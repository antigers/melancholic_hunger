package antigers.melancholic_hunger.hud.mixin;

import antigers.melancholic_hunger.hud.DrawHudContext;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocatorBar.class)
public class LocatorBarRendererMixin {
    @Unique
    DrawHudContext drawHudContext;

    /**
     * Makes the locator bar to follow the animation
     */
    @WrapOperation(
            method = "extractBackground",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            )
    )
    private void melancholic_hunger$renderBar(
            GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height,
            Operation<Void> original
    ) {
        var drawHudContext = (DrawHudContext) graphics;
        y += 7 - drawHudContext.getBarAnimation().getCurrentPos();
        original.call(graphics, pipeline, sprite, x, y, width, height);
        drawHudContext.locatorBarWasRendered = true;
    }

    /**
     * Makes so that addons only render when the locator bar itself was actually rendered in this frame
     */
    @WrapMethod(method = "extractRenderState")
    private void melancholic_hunger$renderAddons(
            GuiGraphicsExtractor graphics, Operation<Void> original
    ) {
        drawHudContext = (DrawHudContext) graphics;
        if (drawHudContext.locatorBarWasRendered) {
            original.call(graphics);
        }
    }

    /**
     * Makes the addons of the locator bar to follow the animation
     */
    @ModifyExpressionValue(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/LocatorBar;top(Lcom/mojang/blaze3d/platform/Window;)I"
            )
    )
    private int melancholic_hunger$renderAddonsModifyValueOfY(int original) {
        return original + 7 - drawHudContext.getBarAnimation().getCurrentPos();
    }
}
