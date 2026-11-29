package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ChatMessageSettingsScreen extends ConfigScreen
{
    public ChatMessageSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Chat Message Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();


        TwoColumnGuiList list = addScrollList();

        list.addFilledDoubleColumn(settingWidgets.chatCopyButton.build());
        list.addFilledDoubleColumn(settingWidgets.hideWormApproachingMessage.build());
        list.addFilledDoubleColumn(settingWidgets.hideChestUncoveredMessage.build());
        list.addFilledDoubleColumn(settingWidgets.compactChestLockpickMessages.build());

        list.addTitle(Component.literal(scathaPro.getModDisplayName() + " Messages"));

        list.addFilledDoubleColumn(settingWidgets.messagePrefix.build());
        list.addFilledDoubleColumn(settingWidgets.dryStreakMessage.build());
        list.addFilledDoubleColumn(settingWidgets.wormSpawnTimerMessage.build());
        list.addFilledDoubleColumn(settingWidgets.scathaFarmingStreakMessages.build());
        list.addFilledDoubleColumn(settingWidgets.savedValueUpdateMessages.build());


        addDoneButtonFooter();
    }
}