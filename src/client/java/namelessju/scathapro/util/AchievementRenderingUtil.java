package namelessju.scathapro.util;

import namelessju.scathapro.achievements.Achievement;
import namelessju.scathapro.achievements.UnlockedAchievement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.math.RoundingMode;

@NullMarked
public final class AchievementRenderingUtil
{
    private AchievementRenderingUtil() {}

    private static final int TEXT_SCROLL_SPEED = 40; // in pixels per second
    private static final int TEXT_SCROLL_STAY_DURATION = 70; // in pixels scrolled (affected by scroll speed)

    public static Component buildProgressComponent(Achievement achievement, @Nullable UnlockedAchievement unlockedAchievement,
                                                   boolean hideDetails, boolean showRepeatCount)
    {
        MutableComponent progressComponent;
        if (hideDetails)
        {
            progressComponent = Component.empty().withColor(TextColor.YELLOW)
                .append(Component.literal("?").withStyle(Style.EMPTY.withObfuscated(true)))
                .append("/")
                .append(Component.literal("?").withStyle(Style.EMPTY.withObfuscated(true)));
        }
        else
        {
            if (unlockedAchievement != null)
            {
                progressComponent = Component.empty().withColor(TextColor.GREEN);
                if (achievement.isRepeatable && showRepeatCount)
                {
                    if (achievement.getProgress() >= 0.01f)
                    {
                        progressComponent.append(unlockedAchievement.getRepeatCountUnlockComponent())
                            .append(Component.literal(" " + TextUtil.numberToString(achievement.getClampedProgress(), 2, false, RoundingMode.FLOOR))
                                .setStyle(UnlockedAchievement.repeatStyle));
                    }
                    else
                    {
                        progressComponent.append(unlockedAchievement.getRepeatCountUnlockComponent())
                            .append(" " + TextUtil.numberToString(achievement.goal, 2));
                    }
                }
                else progressComponent.append(TextUtil.numberToString(achievement.goal, 2));
            }
            else progressComponent = Component.empty().withColor(TextColor.YELLOW)
                .append(TextUtil.numberToString(Math.min(achievement.getClampedProgress(), achievement.goal), 2, false, RoundingMode.FLOOR));

            progressComponent.append("/" + TextUtil.numberToString(achievement.goal, 2));
        }
        return progressComponent;
    }

    public static Component buildAchievementTitleComponent(Achievement achievement, boolean isUnlocked, boolean useShortTypeName)
    {
        Component typeComponent = null;
        if (useShortTypeName)
        {
            if (achievement.type.typeNameShort != null) typeComponent = achievement.type.getShortNameComponent();
        }
        else
        {
            if (achievement.type.typeName != null) typeComponent = achievement.type.getNameComponent();
        }
        if (typeComponent != null) typeComponent =  Component.empty().append("[").append(typeComponent).append("] ");
        else typeComponent = CommonComponents.EMPTY;

        Component nameComponent = Component.literal(achievement.achievementName);

        if (isUnlocked)
        {
            typeComponent = Component.empty().append(typeComponent)
                .withColor(TextColor.GREEN);
            nameComponent = Component.empty().append(nameComponent)
                .withStyle(Style.EMPTY.withColor(TextColor.GREEN).withBold(true));
        }

        return Component.empty().append(typeComponent).append(nameComponent);
    }

    public static void extractBackground(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height)
    {
        guiGraphics.fill(x, y, x + width, y + height, 0xA008080A);
    }

    public static void extractScrollingText(GuiGraphicsExtractor guiGraphics, Font font, Component component, int x, int y, int maxWidth)
    {
        int overflow = Math.max(font.width(component) - maxWidth, 0);
        int animatedOffset = overflow != 0 && TEXT_SCROLL_SPEED != 0
            ? Mth.clamp((int) ((TimeUtil.getEpochMilliseconds() / (1000/ TEXT_SCROLL_SPEED)) % (overflow + TEXT_SCROLL_STAY_DURATION * 2)) - TEXT_SCROLL_STAY_DURATION, 0, overflow)
            : 0;
        if (overflow != 0)
        {
            guiGraphics.enableScissor(x, y, x + maxWidth, y + font.lineHeight);
        }
        guiGraphics.text(font, component,
            x - animatedOffset, y,
            Util.Color.WHITE, true
        );
        if (overflow != 0) guiGraphics.disableScissor();
    }

    public static void extractProgressBar(GuiGraphicsExtractor guiGraphics,
                                          Achievement achievement, boolean isAchievementUnlocked, boolean showRepeatCount,
                                          Identifier textureIdentifier, int x, int y, int width)
    {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureIdentifier,
            x, y,
            0, isAchievementUnlocked ? 6 : 0,
            width, 3,
            width, 12
        );
        float foregroundWidthFloat = width * Mth.clamp(achievement.getProgress() / achievement.goal, 0f, 1f);
        int foregroundWidth = foregroundWidthFloat > 0.001f && foregroundWidthFloat < 1f ? 1 : (int) (foregroundWidthFloat);
        if (foregroundWidth > 0)
        {
            if (isAchievementUnlocked)
            {
                if (achievement.isRepeatable && showRepeatCount)
                {
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureIdentifier,
                        x, y,
                        0, 9,
                        foregroundWidth, 3,
                        300, 12
                    );
                }
            }
            else
            {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureIdentifier,
                    x, y,
                    0, 3,
                    foregroundWidth, 3,
                    300, 12
                );
            }
        }
    }
}