package namelessju.scathapro.gui.menus.screens.settings.achievements;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class AchievementSettingsScreen extends ConfigScreen
{
    public AchievementSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Achievement Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.achievementsUnlockAlerts.build());
        gridBuilder.addSingleCell(settingWidgets.achievementsRepeatedUnlockAlerts.build());
        gridBuilder.addCentered(subScreenButton("Achievement Pins...", AchievementPinsSettings::new));
        gridBuilder.addTitle(Component.literal("Achievements List"), font);
        gridBuilder.addFullWidth(settingWidgets.achievementsListPreOpenCategories.build());
        gridBuilder.addFullWidth(settingWidgets.achievementsListShowNonUnlockedBonusAchievements.build());
        gridBuilder.addFullWidth(settingWidgets.achievementsListShowRepeatCounts.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }
}