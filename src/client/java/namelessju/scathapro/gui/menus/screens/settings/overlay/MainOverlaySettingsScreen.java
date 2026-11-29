package namelessju.scathapro.gui.menus.screens.settings.overlay;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class MainOverlaySettingsScreen extends OverlaySettingsScreen
{
    public MainOverlaySettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "UI Overlay Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.overlayEnabled.build());
        gridBuilder.addSingleCell(settingWidgets.overlayShowImmediately.build());
        gridBuilder.addSingleCell(settingWidgets.overlayWormStatsType.build());
        gridBuilder.addSingleCell(subScreenButton("Position...", OverlayPositionScreen::new));
        gridBuilder.addSingleCell(subScreenButton("Content...", OverlayContentScreen::new));
        gridBuilder.addSingleCell(subScreenButton("Scatha Percentage...", OverlayScathaPercentageSettingsScreen::new));
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}