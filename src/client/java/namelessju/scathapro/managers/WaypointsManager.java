package namelessju.scathapro.managers;

import namelessju.scathapro.Constants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.util.TextUtil;
import namelessju.scathapro.util.UnicodeSymbol;
import namelessju.scathapro.util.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.math.RoundingMode;

@NullMarked
public class WaypointsManager
{
    private static final String PIN_STRING = String.valueOf(UnicodeSymbol.locationPin);


    private final ScathaPro scathaPro;

    private final Waypoint scathaWaypoint = new Waypoint(Component.literal("Scatha").withColor(TextColor.GOLD));
    private int scathaWaypointTicksLeft = 0;

    private final Waypoint markedPositionWaypoint = new Waypoint(Component.literal("Marked Location").withColor(TextColor.GREEN));
    private boolean canReachMarkedPosition = false;
    private boolean hasReachedMarkedPositionBefore = false;


    public WaypointsManager(ScathaPro scathaPro)
    {
        this.scathaPro = scathaPro;

        scathaWaypoint.clampToScreen = true;
    }

    public void tick()
    {
        if (scathaWaypointTicksLeft > 0)
        {
            scathaWaypointTicksLeft --;
            if (scathaWaypointTicksLeft == 0) scathaWaypoint.hide();
        }

        if (scathaPro.minecraft.player != null)
        {
            Vec3 playerPos = center(scathaPro.minecraft.player);

            if (scathaWaypoint.isReached(playerPos)) scathaWaypoint.hide();

            if (markedPositionWaypoint.isReached(playerPos))
            {
                if (canReachMarkedPosition)
                {
                    if (scathaPro.config.waypoints.removeReachedMarkedLocation.get())
                    {
                        markedPositionWaypoint.hide();
                    }
                    else
                    {
                        canReachMarkedPosition = false;
                        if (!hasReachedMarkedPositionBefore)
                        {
                            String cmd = "/sp removeMarkedLocation";
                            scathaPro.chatManager.sendChatMessage(Component.empty().withColor(TextColor.GRAY)
                                .append("Marked location reached ")
                                .append(TextUtil.componentButtonUncolored(
                                    "Remove Waypoint", TextUtil.tooltipComponent(scathaPro, cmd), new ClickEvent.RunCommand(cmd)
                                ))
                            );
                        }
                    }
                    hasReachedMarkedPositionBefore = true;
                }
            }
            else canReachMarkedPosition = true;
        }
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
    {
        markedPositionWaypoint.extractRenderState(scathaPro, guiGraphics, deltaTracker);
        scathaWaypoint.extractRenderState(scathaPro, guiGraphics, deltaTracker);
    }

    public void showScathaPosition(BlockPos pos)
    {
        scathaWaypoint.setBlockPos(pos);
        scathaWaypointTicksLeft = (Constants.wormLifetime / 1000) * 20;

        scathaPro.chatManager.sendChatMessage(
            Component.literal("Scatha location marked").withColor(TextColor.GRAY)
        );
    }

    public void markPosition()
    {
        if (scathaPro.minecraft.player == null) return;
        markedPositionWaypoint.setPos(center(scathaPro.minecraft.player));
        canReachMarkedPosition = false;
        hasReachedMarkedPositionBefore = false;

        scathaPro.chatManager.sendChatMessage(
            Component.literal("Current position marked").withColor(TextColor.GRAY)
        );
    }

    public void hideMarkedPosition()
    {
        if (!markedPositionWaypoint.isVisible()) return;
        markedPositionWaypoint.hide();
        scathaPro.chatManager.sendChatMessage("Marked location removed");
    }

    public void clearWaypoints()
    {
        scathaWaypoint.hideImmediately();
        scathaWaypointTicksLeft = 0;
        markedPositionWaypoint.hideImmediately();
        canReachMarkedPosition = false;
        hasReachedMarkedPositionBefore = false;
    }

    @SuppressWarnings("unused")
    public static class Waypoint
    {
        public @Nullable Component name;
        private Vec3 pos = Vec3.ZERO;
        private boolean visible = false;
        public boolean clampToScreen = false;

        private float scale = 0f;
        private float distanceScale = 0f;

        public Waypoint(@Nullable Component name)
        {
            this.name = name;
        }

        public Waypoint(@Nullable Component name, BlockPos pos)
        {
            this.name = name;
            setBlockPos(pos);
        }

        public Waypoint(@Nullable Component name, Vec3 pos)
        {
            this.name = name;
            this.pos = pos;
        }

        public void setBlockPos(BlockPos pos)
        {
            setPos(new Vec3(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D));
        }

        public void setPos(Vec3 pos)
        {
            this.pos = pos;
            visible = true;
            scale = 0f;
        }

        public boolean isVisible()
        {
            return visible;
        }

        public void hide()
        {
            visible = false;
        }

        public void hideImmediately()
        {
            visible = false;
            scale = 0f;
        }

        public boolean isReached(Vec3 playerPos)
        {
            if (!visible) return false;
            return playerPos.closerThan(pos, 3D);
        }

        private void extractRenderState(ScathaPro scathaPro, GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
        {
            Minecraft minecraft = scathaPro.minecraft;
            Vec3 ndc = minecraft.gameRenderer.projectPointToScreen(pos);
            if (!clampToScreen && ndc.z < 0) return;

            scale = interpolateScale(scale,
                visible ? 1f : 0f, 0.7f, deltaTracker.getRealtimeDeltaTicks()
            );

            float x = ((float) ndc.x * 0.5f + 0.5f) * guiGraphics.guiWidth();
            float y = (1f - ((float) ndc.y * 0.5f + 0.5f)) * guiGraphics.guiHeight();
            float halfGuiWidth = guiGraphics.guiWidth() / 2f;
            float halfGuiHeight = guiGraphics.guiHeight() / 2f;

            boolean showDistance = ndc.z > 0
                && new Vec2(x, y).distanceToSqr(new Vec2(halfGuiWidth, halfGuiHeight + 4f)) < 400;
            distanceScale = interpolateScale(distanceScale,
                showDistance ? 1f : 0f, 1f, deltaTracker.getRealtimeDeltaTicks()
            );

            if (scale <= 0f) return;

            int halfLineHeight = minecraft.font.lineHeight / 2;
            int arrowType = 0;

            if (clampToScreen)
            {
                Vec2 centerOffset = new Vec2(x - halfGuiWidth, y - halfGuiHeight);
                if (ndc.z < 0)
                {
                    if (Mth.equal(centerOffset.x, 0f) && Mth.equal(centerOffset.y, 0f))
                    {
                        centerOffset = new Vec2(1f, 0f);
                    }
                    centerOffset = centerOffset.normalized().scale(-99999f);
                }
                float progressToEdgeX = Math.abs(centerOffset.x / (halfGuiWidth - 40f));
                float progressToEdgeY = Math.abs(centerOffset.y / (halfGuiHeight - 30f));
                boolean hasOverflowX = ndc.z < 0 || progressToEdgeX > 1f;
                if (hasOverflowX) arrowType = centerOffset.x >= 0 ? 1 : -1;
                if (hasOverflowX || progressToEdgeY > 1f)
                {
                    centerOffset = centerOffset.scale(1f / Math.max(progressToEdgeX, progressToEdgeY));
                }
                x = halfGuiWidth + centerOffset.x;
                y = halfGuiHeight + centerOffset.y;
            }

            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x, y);
            guiGraphics.pose().scale(scale * scathaPro.config.waypoints.scale.get());

            if (name != null)
            {
                guiGraphics.text(minecraft.font, name,
                    -minecraft.font.width(name) / 2, -minecraft.font.lineHeight * 2 - halfLineHeight + 1,
                    Util.Color.WHITE
                );
            }

            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().scale(1.5f);
            guiGraphics.text(minecraft.font, PIN_STRING,
                -minecraft.font.width(PIN_STRING) / 2 - 1, -minecraft.font.lineHeight + 2,
                Util.Color.RED
            );
            guiGraphics.pose().popMatrix();

            if (arrowType != 0)
            {
                boolean isRightArrow = arrowType > 0;
                String arrow = isRightArrow ? ">" : "<";
                guiGraphics.text(minecraft.font, arrow,
                    (isRightArrow ? 8 : (-8 - minecraft.font.width(arrow))), -minecraft.font.lineHeight + 1,
                    Util.Color.GRAY
                );
            }

            if (distanceScale > 0f)
            {
                float distance = minecraft.player != null ? (float) pos.distanceTo(center(minecraft.player)) : -1f;
                Component distanceComponent = Component.empty()
                    .append(TextUtil.numberToComponentOrObf(distance, 1, true, RoundingMode.HALF_UP))
                    .append(" Blocks");
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(0, 4 + halfLineHeight + 1);
                guiGraphics.pose().scale(distanceScale);
                guiGraphics.text(minecraft.font, distanceComponent,
                    -minecraft.font.width(distanceComponent) / 2, -halfLineHeight,
                    Util.Color.GRAY
                );
                guiGraphics.pose().popMatrix();
            }

            guiGraphics.pose().popMatrix();
        }

        private float interpolateScale(float current, float target, float speed, float delta)
        {
            float difference = target - current;
            if (Mth.equal(difference, 0f)) return target;

            double exponent = difference > 0f ? 1.3D : 1D;
            float multiplier = difference > 0f ? speed : speed * 1.3f;
            return current + Math.signum(difference) * Math.min((multiplier * (float) Math.pow(1f - current, exponent) + 0.01f) * delta, Mth.abs(difference));
        }
    }

    private static Vec3 center(LocalPlayer player)
    {
        return player.position().add(0D, 1D, 0D);
    }
}