package namelessju.scathapro.mixin;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.screens.FakeBanScreen;
import namelessju.scathapro.gui.menus.screens.ScathaDropsGamblingReelPreviewScreen;
import namelessju.scathapro.gui.menus.screens.settings.playerrotation.PlayerRotationSettingsScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin
{
    @Shadow @Final private Minecraft minecraft;
    @Shadow private int titleTime;

    @Inject(
        method = "setTitle",
        at = @At("RETURN")
    )
    private void onSetTitle(CallbackInfo ci)
    {
        if (this.titleTime > 0)
        {
            ScathaPro.instance().alertTitleOverlay.clearTitle();
        }
    }

    @Inject(
        method = "extractRenderState",
        at = @At("HEAD"),
        cancellable = true
    )
    private void beforeExtractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        Screen currentScreen = Minecraft.getInstance().gui.screen();
        if (currentScreen instanceof FakeBanScreen)
        {
            ci.cancel();
        }

        if (!(currentScreen instanceof ScathaDropsGamblingReelPreviewScreen))
        {
            ScathaPro.instance().scathaDropsGamblingReelManager.extractHudRenderState(graphics, deltaTracker);
        }
        if (ScathaPro.instance().scathaDropsGamblingReelManager.shouldHideDrops())
        {
            extractCameraOverlays(graphics, deltaTracker);
            ci.cancel();
        }
    }

    @Inject(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void extractWaypoints(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        ScathaPro.instance().waypointsManager.extractRenderState(graphics, minecraft.getDeltaTracker());
    }

    @Inject(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractEffects(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void extractOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        ScathaPro.instance().pinnedAchievementsOverlay.extractRenderState(graphics, deltaTracker);
        ScathaPro.instance().mainOverlay.extractRenderStateIfVisible(graphics, deltaTracker);
    }

    @Inject(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractTitle(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void afterExtractTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        ScathaPro.instance().alertTitleOverlay.extractRenderState(graphics, deltaTracker);
    }

    @Inject(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractCrosshair(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void afterExtractCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        ScathaPro.instance().crosshairOverlay.render(graphics, deltaTracker);
    }

    @Inject(
        method = "extractCrosshair",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onExtractCrosshair(CallbackInfo ci)
    {
        if (minecraft.gui.screen() instanceof PlayerRotationSettingsScreen)
        {
            ci.cancel();
        }
    }

    @Shadow
    protected abstract void extractCameraOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
}