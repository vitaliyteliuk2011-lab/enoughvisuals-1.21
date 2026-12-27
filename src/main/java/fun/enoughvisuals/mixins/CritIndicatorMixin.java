package fun.enoughvisuals.mixins;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Напис під прицілом, коли удар зараз був би критичним (Minecraft 1.21.4, Yarn). */
@Mixin(InGameHud.class)
public class CritIndicatorMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void enough$renderCritIndicator(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        // Ті самі умови, за яких гра зараховує критичний удар
        boolean crit = player.getAttackCooldownProgress(0.5f) > 0.9f
                && player.fallDistance > 0.0f
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !player.hasVehicle()
                && !player.isSprinting();
        if (!crit) return;

        context.drawCenteredTextWithShadow(client.textRenderer, "✦ КРИТ",
                context.getScaledWindowWidth() / 2,
                context.getScaledWindowHeight() / 2 + 16,
                0xFFFFD700);
    }
}
