package namelessju.scathapro.gui.overlay;

import com.mojang.blaze3d.platform.Window;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.achievements.Achievement;
import namelessju.scathapro.achievements.AchievementType;
import namelessju.scathapro.achievements.UnlockedAchievement;
import namelessju.scathapro.events.ScathaProEvents;
import namelessju.scathapro.events.framework.DatalessEvent;
import namelessju.scathapro.gui.menus.screens.settings.achievements.AchievementPinsSettings;
import namelessju.scathapro.gui.overlay.elements.OverlayDynamicContainer;
import namelessju.scathapro.gui.overlay.elements.OverlayElement;
import namelessju.scathapro.util.AchievementRenderingUtil;
import namelessju.scathapro.util.TextUtil;
import namelessju.scathapro.util.TimeUtil;
import namelessju.scathapro.util.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class PinnedAchievementsOverlay
{
    private final ScathaPro scathaPro;

    private final OverlayDynamicContainer container
        = new OverlayDynamicContainer(0, 0, 1f, OverlayDynamicContainer.Direction.VERTICAL);
    private final OverlayDynamicContainer noPinsPreviewContainer
        = new OverlayDynamicContainer(0, 0, 1f, OverlayDynamicContainer.Direction.VERTICAL);
    private boolean showTitle = false;

    public PinnedAchievementsOverlay(ScathaPro scathaPro)
    {
        this.scathaPro = scathaPro;
    }

    public void init()
    {
        updateScale();
        updateEntries();

        noPinsPreviewContainer.add(new PreviewCard(0, 0).setMargin(0, 4));
        noPinsPreviewContainer.add(new PreviewCard(0, 0).setMargin(0, 4));
        noPinsPreviewContainer.add(new PreviewCard(0, 0).setMargin(0, 4));

        scathaPro.config.achievements.pinsOverlayScale.onValueChanged(_ -> updateScale());
        scathaPro.config.achievements.listShowRepeatCounts.onValueChanged(_ -> updateCardStates());
        DatalessEvent.Listener pinsChangeListener = this::updateEntries;
        scathaPro.getProfileData().pinnedAchievements.onPinsChanged(pinsChangeListener);
        scathaPro.persistentDataProfileManager.onProfileChanged(
            eventData -> eventData.profileData().pinnedAchievements.onPinsChanged(pinsChangeListener)
        );
        ScathaProEvents.achievementUnlockedEvent.addListener(_ -> updateCardStates());
    }

    private void updateScale()
    {
        container.setScale(scathaPro.config.achievements.pinsOverlayScale.get());
        noPinsPreviewContainer.setScale(container.getScale());
        // would require position updating as well but that
        // is always done before each render extraction anyways
    }

    private void updateEntries()
    {
        container.clearChildren();
        for (Achievement achievement : scathaPro.getProfileData().pinnedAchievements)
        {
            container.add(new AchievementCard(achievement, 0, 0).setMargin(0, 4));
        }
    }

    private void updateCardStates()
    {
        for (OverlayElement card : container.getChildren())
        {
            if (card instanceof AchievementCard achievementCard) achievementCard.updateState();
        }
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
    {
        if (!scathaPro.config.achievements.pinsVisibility.get().visibilityFunction.apply(scathaPro)
            || !scathaPro.coreManager.shouldRenderOverlays()
            || scathaPro.minecraft.gui.screen() instanceof AchievementPinsSettings
            || !container.isVisible() || container.getChildren().isEmpty())
        {
            return;
        }
        extractRenderStateInternal(guiGraphics, deltaTracker, false);
    }

    public void extractPreviewRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
    {
        extractRenderStateInternal(guiGraphics, deltaTracker, true);
    }

    private void extractRenderStateInternal(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, boolean isPreview)
    {
        showTitle = TimeUtil.getAnimationState(
            Math.max(scathaPro.config.achievements.pinsTextCycleNameSeconds.get(), 0) * 1000,
            Math.max(scathaPro.config.achievements.pinsTextCycleDescriptionSeconds.get(), 1) * 1000
        );

        Window window = scathaPro.minecraft.getWindow();
        OverlayDynamicContainer renderedContainer = isPreview && container.getChildren().isEmpty() ? noPinsPreviewContainer : container;
        renderedContainer.setResponsivePosition(window,
            scathaPro.config.achievements.pinsOverlayPositionX.get(), scathaPro.config.achievements.pinsOverlayPositionY.get(),
            window.getGuiScaledWidth() - 10 - renderedContainer.getScaledWidth(), 10,
            OverlayElement.Alignment.LEFT
        );
        renderedContainer.extractRenderState(guiGraphics, deltaTracker, true, true, null);
    }


    private abstract static class Card extends OverlayElement
    {
        protected static final float PADDING = 5f;
        protected static final int CONTENT_WIDTH = 190;
        protected static final int CONTENT_HEIGHT = 15;

        public Card(int x, int y)
        {
            super(x, y, 1f);
        }

        @Override
        protected void extractContent(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
        {
            AchievementRenderingUtil.extractBackground(guiGraphics, 0, 0, getWidth(), getHeight());
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(PADDING, PADDING);
            extractCardContent(guiGraphics, deltaTracker);
            guiGraphics.pose().popMatrix();
        }

        protected abstract void extractCardContent(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker);

        @Override
        public int getWidth()
        {
            return 200;
        }

        @Override
        public int getHeight()
        {
            return 25;
        }
    }

    private class AchievementCard extends Card
    {
        private static final Identifier IDENTIFIER_TEXTURE_PROGRESS_BAR = ScathaPro.identifier("textures/overlay/pinned_achievements/progress_bar.png");

        private final Achievement achievement;

        private UnlockedAchievement unlockedAchievement;
        private Component titleComponent;
        private Component progressComponent;
        private float lastRenderedProgress = -1f;
        private @Nullable Component descriptionComponent;

        public AchievementCard(Achievement achievement, int x, int y)
        {
            super(x, y);
            this.achievement = achievement;

            updateState();
        }

        public void updateState()
        {
            unlockedAchievement = scathaPro.getProfileData().unlockedAchievements.getFor(achievement);
            boolean isAchievementUnlocked = unlockedAchievement != null;
            titleComponent = AchievementRenderingUtil.buildAchievementTitleComponent(achievement, isAchievementUnlocked, true);
            TextColor contrastableGray = TextUtil.contrastableGray(scathaPro);
            descriptionComponent = !detailsHidden() ? Component.literal(achievement.description).withColor(contrastableGray) : null;
        }

        @Override
        protected void extractCardContent(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
        {
            Font font = scathaPro.minecraft.font;
            float progress = achievement.getClampedProgress();
            if (!Mth.equal(lastRenderedProgress, progress))
            {
                progressComponent = AchievementRenderingUtil.buildProgressComponent(
                    achievement, unlockedAchievement, detailsHidden(), scathaPro.config.achievements.listShowRepeatCounts.get()
                );
            }
            lastRenderedProgress = progress;
            int progressTextWidth = font.width(progressComponent);

            AchievementRenderingUtil.extractScrollingText(guiGraphics, font,
                showTitle || descriptionComponent == null ? titleComponent : descriptionComponent,
                0, 0, CONTENT_WIDTH - progressTextWidth - 4
            );
            guiGraphics.text(font, progressComponent, CONTENT_WIDTH - progressTextWidth, 0, Util.Color.WHITE);
            AchievementRenderingUtil.extractProgressBar(guiGraphics,
                achievement, unlockedAchievement != null, true,
                IDENTIFIER_TEXTURE_PROGRESS_BAR, 0, 9 + 3, 190
            );
        }

        private boolean detailsHidden()
        {
            return achievement.type.lockedVisibility == AchievementType.LockedVisibility.TITLE_ONLY && unlockedAchievement == null;
        }
    }

    private class PreviewCard extends Card
    {
        private static final Component TEXT = Component.literal("Placeholder Card").withColor(TextColor.GRAY);

        public PreviewCard(int x, int y)
        {
            super(x, y);
        }

        @Override
        protected void extractCardContent(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
        {
            guiGraphics.text(scathaPro.minecraft.font,
                TEXT, 0, (CONTENT_HEIGHT - scathaPro.minecraft.font.lineHeight) / 2,
                Util.Color.WHITE
            );
        }
    }
}