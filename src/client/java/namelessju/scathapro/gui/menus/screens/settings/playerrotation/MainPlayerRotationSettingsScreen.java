package namelessju.scathapro.gui.menus.screens.settings.playerrotation;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class MainPlayerRotationSettingsScreen extends PlayerRotationSettingsScreen
{
    public MainPlayerRotationSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Player Rotation Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.altCrosshairLayout.build());
        gridBuilder.addSingleCell(subScreenButton("Pitch/Yaw Display...", PitchYawDisplaySettingsScreen::new));
        gridBuilder.addSingleCell(subScreenButton("Rotation Lock...", RotationLockSettingsScreen::new));
        gridBuilder.addSingleCell(subScreenButton("Alternative Sensitivity...", AlternativeSensitivitySettingsScreen::new));
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}