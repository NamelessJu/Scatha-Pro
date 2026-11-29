package namelessju.scathapro.gui.menus.screens.settings.overlay;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class OverlayPositionScreen extends OverlaySettingsScreen
{
    public OverlayPositionScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Overlay Position", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.overlayPositionX.build());
        gridBuilder.addSingleCell(settingWidgets.overlayPositionY.build());
        gridBuilder.addSingleCell(settingWidgets.overlayScale.build());
        gridBuilder.addSingleCell(settingWidgets.overlayAlignment.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}