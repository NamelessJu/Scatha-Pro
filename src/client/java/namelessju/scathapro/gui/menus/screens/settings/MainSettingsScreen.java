package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.ScathaProEditBox;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import namelessju.scathapro.gui.menus.screens.backups.BackupsScreen;
import namelessju.scathapro.gui.menus.screens.settings.achievements.AchievementSettingsScreen;
import namelessju.scathapro.gui.menus.screens.settings.alerts.MainAlertSettingsScreen;
import namelessju.scathapro.gui.menus.screens.settings.overlay.MainOverlaySettingsScreen;
import namelessju.scathapro.gui.menus.screens.settings.playerrotation.MainPlayerRotationSettingsScreen;
import namelessju.scathapro.gui.menus.widgets.SettingWidgets;
import namelessju.scathapro.miscellaneous.data.mixindata.IKeyBindsListExtraData;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;

public class MainSettingsScreen extends ConfigScreen
{
    private TwoColumnGuiList list;
    private ScathaProEditBox searchEditBox;

    private int searchResultWaitTicksLeft = 0;

    public MainSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader(searchEditBox = new ScathaProEditBox(font, 200, 20, Component.literal("Search")));
        searchEditBox.setHint(Component.literal("Search..."));
        searchEditBox.setResponder(_ -> updateList(true));

        list = addScrollList();
        updateList(false);

        addDoneButtonFooter();
    }

    @Override
    public void tick()
    {
        if (searchResultWaitTicksLeft > 0)
        {
            searchResultWaitTicksLeft--;
            if (searchResultWaitTicksLeft == 0) setSearchResultEntries();
        }
    }

    private void updateList(boolean delaySearchResults)
    {
        if (searchEditBox.getValue().isBlank()) setDefaultEntries();
        else
        {
            if (delaySearchResults) searchResultWaitTicksLeft = 12;
            else setSearchResultEntries();
        }
    }

    private void setDefaultEntries()
    {
        searchResultWaitTicksLeft = 0;
        list.clearEntries();
        list.addFilledSingleColumn(settingWidgets.injectMenuButtons.build());
        list.addFilledSingleColumn(settingWidgets.automaticUpdateChecks.build());
        subScreenEntry(list, "Chat Messages...", ChatMessageSettingsScreen::new);
        subScreenEntry(list, "Sounds...", SoundSettingsScreen::new);
        subScreenEntry(list, "UI Overlay...", MainOverlaySettingsScreen::new);
        subScreenEntry(list, "Alerts...", MainAlertSettingsScreen::new);
        subScreenEntry(list, "Worms...", WormSettingsScreen::new);
        subScreenEntry(list, "Scatha Pet Drop...", PetDropSettingsScreen::new);
        subScreenEntry(list, "Player Rotation...", MainPlayerRotationSettingsScreen::new);
        subScreenEntry(list, "Loot Sharing...", LootSharingSettingsScreen::new);
        subScreenEntry(list, "Waypoints...", WaypointSettingsScreen::new);
        subScreenEntry(list, "Scatha Gambling Reel...", ScathaDropsGamblingReelSettingsScreen::new);
        subScreenEntry(list, "Achievement Settings...", AchievementSettingsScreen::new);
        subScreenEntry(list, "Key Binds...", (_, parent) -> {
            KeyBindsScreen keyBindsScreen = new KeyBindsScreen(parent, minecraft.options);
            ((IKeyBindsListExtraData) keyBindsScreen).scathaPro$setScathaProOnly();
            return keyBindsScreen;
        });
        subScreenEntry(list, "Accessibility...", AccessibilitySettingsScreen::new);
        subScreenEntry(list, "Backups...", BackupsScreen::new);
        subScreenEntryCentered(list, "Miscellaneous...", MiscellaneousSettingsScreen::new);
    }

    private void setSearchResultEntries()
    {
        searchResultWaitTicksLeft = 0;
        list.clearEntries();

        List<SettingWidgets.WidgetsSection> results = settingWidgets.search(searchEditBox.getValue());
        if (!results.isEmpty())
        {
            for (SettingWidgets.WidgetsSection section : results)
            {
                String sectionName = section.getSectionName();
                if (sectionName != null) list.addTitle((Component.literal(sectionName)));

                Iterator<SettingWidgets.WidgetDefinition<?>> iterator = section.iterator();
                boolean isEven = true;
                while (iterator.hasNext())
                {
                    isEven = !isEven;
                    AbstractWidget widget = iterator.next().build();
                    if (!isEven && !iterator.hasNext()) list.addFilledCentered(widget);
                    else list.addFilledSingleColumn(widget);
                }
            }
        }
        else list.addEmptyListHint("Nothing found :(");
    }

    private void subScreenEntry(TwoColumnGuiList list, String text, BiFunction<ScathaPro, Screen, Screen> screenConstructor)
    {
        list.addFilledSingleColumn(subScreenButton(text, screenConstructor));
    }

    @SuppressWarnings("unused SameParameterValue")
    private void subScreenEntryCentered(TwoColumnGuiList list, String text, BiFunction<ScathaPro, Screen, Screen> screenConstructor)
    {
        list.addFilledCentered(subScreenButton(text, screenConstructor));
    }
}