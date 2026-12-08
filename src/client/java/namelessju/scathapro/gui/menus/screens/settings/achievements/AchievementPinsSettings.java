package namelessju.scathapro.gui.menus.screens.settings.achievements;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class AchievementPinsSettings extends ConfigScreen
{
    public AchievementPinsSettings(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Achievement Pins Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.achievementPinsVisibility.build());
        gridBuilder.addSingleCell(settingWidgets.achievementPinsScale.build());
        gridBuilder.addSingleCell(settingWidgets.achievementPinsPositionX.build());
        gridBuilder.addSingleCell(settingWidgets.achievementPinsPositionY.build());
        gridBuilder.addSingleCell(settingWidgets.achievementPinsNameSeconds.build());
        gridBuilder.addSingleCell(settingWidgets.achievementPinsDescriptionSeconds.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor guiGraphics, int i, int j, float f)
    {
        super.extractBackground(guiGraphics, i, j, f);

        scathaPro.pinnedAchievementsOverlay.extractPreviewRenderState(guiGraphics, minecraft.getDeltaTracker());
    }
}