package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class SoundSettingsScreen extends ConfigScreen
{
    public SoundSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Sound Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addFullWidth(settingWidgets.soundsVolume.build());
        gridBuilder.addGap();
        gridBuilder.addFullWidth(settingWidgets.muteCrystalHollowsSounds.build());
        gridBuilder.addFullWidth(settingWidgets.keepDragonsLairSounds.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}