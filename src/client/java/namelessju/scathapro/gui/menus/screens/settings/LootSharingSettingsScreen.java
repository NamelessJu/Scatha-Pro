package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class LootSharingSettingsScreen extends ConfigScreen
{
    public LootSharingSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Loot Sharing Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addFullWidth(settingWidgets.partyChatScathaCoordsAction.build());
        gridBuilder.addFullWidth(settingWidgets.partyChatScathaCoordsWaypoint.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }
}