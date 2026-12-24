package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import de.zyk1or.tweaks.gui.Ui;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Shadow
    @Final
    protected ScreenHandler handler;

    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void zyk$protect(Slot slot, int slotId, int button, SlotActionType type, CallbackInfo ci) {
        if (!Zyk.cfg.protectClicks) return;
        boolean throwSlot = type == SlotActionType.THROW && slot != null && Zyk.isProtected(slot.getStack());
        boolean outside = slotId == -999 && type == SlotActionType.PICKUP && Zyk.isProtected(this.handler.getCursorStack());
        if (throwSlot || outside) {
            Zyk.blocked();
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void zyk$count(DrawContext c, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!Zyk.cfg.modEnabled || !Zyk.cfg.counter) return;
        Map<String, ItemStack> icons = new LinkedHashMap<>();
        Map<String, Integer> sums = new LinkedHashMap<>();
        int own = this.handler.slots.size() - 36;
        int limit = own > 9 ? own : this.handler.slots.size();
        for (int i = 0; i < limit; i++) {
            ItemStack s = this.handler.slots.get(i).getStack();
            if (!s.isEmpty() && Zyk.cfg.counted.contains(Zyk.id(s))) {
                icons.putIfAbsent(Zyk.id(s), s);
                sums.merge(Zyk.id(s), s.getCount(), Integer::sum);
            }
        }
        int x = Zyk.cfg.counterCorner % 2 == 0 ? 6 : c.getScaledWindowWidth() - 52;
        int y = Zyk.cfg.counterCorner < 2 ? 6 : c.getScaledWindowHeight() - 6 - sums.size() * 18;
        for (Map.Entry<String, Integer> e : sums.entrySet()) {
            c.drawItem(icons.get(e.getKey()), x, y);
            Ui.draw(c, (Zyk.cfg.counterNumbersOnly ? "" : "x") + e.getValue(), x + 20, y + 4, 0xFFFFFFFF);
            y += 18;
        }
    }
}
