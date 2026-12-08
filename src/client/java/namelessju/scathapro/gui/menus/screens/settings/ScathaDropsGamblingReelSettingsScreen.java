package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.screens.ScathaDropsGamblingReelPreviewScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class ScathaDropsGamblingReelSettingsScreen extends ConfigScreen
{
    public ScathaDropsGamblingReelSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Scatha Drops Gambling Reel Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.gamblingReelEnabled.build());
        gridBuilder.addSingleCell(settingWidgets.gamblingReelScale.build());
        gridBuilder.addSingleCell(settingWidgets.gamblingReelDurationMin.build());
        gridBuilder.addSingleCell(settingWidgets.gamblingReelDurationMax.build());
        gridBuilder.addSingleCell(settingWidgets.gamblingReelScathaPetChance.build());
        gridBuilder.addSingleCell(settingWidgets.gamblingReelPrioritizeNearWin.build());
        gridBuilder.addCentered(settingWidgets.gamblingReelRandomOffset.build());
        gridBuilder.addGap();
        gridBuilder.addCentered(subScreenButton("Preview...", ScathaDropsGamblingReelPreviewScreen::new));
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }
}