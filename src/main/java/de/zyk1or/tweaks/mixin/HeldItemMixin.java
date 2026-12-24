package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void zyk$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                            ItemStack item, float equip, MatrixStack m, OrderedRenderCommandQueue queue, int light,
                            CallbackInfo ci) {
        m.push();
        if (Zyk.cfg.modEnabled && Zyk.cfg.handTweak && !item.isEmpty()) {
            float[] s = hand == Hand.MAIN_HAND ? Zyk.cfg.hand : Zyk.cfg.offhand;
            boolean right = hand == Hand.MAIN_HAND == (player.getMainArm() == Arm.RIGHT);
            float px = right ? 0.56F : -0.56F;
            m.translate(px + s[1] * 0.5F, -0.52F + s[2] * 0.5F, -0.72F + s[3] * 0.5F);
            m.scale(s[0], s[0], s[0]);
            m.translate(-px, 0.52F, 0.72F);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void zyk$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                           ItemStack item, float equip, MatrixStack m, OrderedRenderCommandQueue queue, int light,
                           CallbackInfo ci) {
        m.pop();
    }
}
