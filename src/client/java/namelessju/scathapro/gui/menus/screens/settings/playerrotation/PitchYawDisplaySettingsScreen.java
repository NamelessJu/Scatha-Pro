package namelessju.scathapro.gui.menus.screens.settings.playerrotation;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class PitchYawDisplaySettingsScreen extends PlayerRotationSettingsScreen
{
    public PitchYawDisplaySettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Pitch/Yaw Display Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.rotationDisplayEnabled.build());
        gridBuilder.addSingleCell(settingWidgets.rotationDisplayYawOnly.build());
        gridBuilder.addSingleCell(settingWidgets.rotationDisplayDecimalPlaces.build());
        gridBuilder.addSingleCell(settingWidgets.rotationDisplayMinimalYaw.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}