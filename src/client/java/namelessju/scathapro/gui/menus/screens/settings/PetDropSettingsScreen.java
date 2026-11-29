package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.Constants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.miscellaneous.data.enums.Rarity;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public class PetDropSettingsScreen extends ConfigScreen
{
    public PetDropSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Scatha Pet Drop Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.petDropFirework.build());
        gridBuilder.addSingleCell(settingWidgets.petDropAutoScreenshot.build());
        gridBuilder.addFullWidth(subScreenButton("Drop Message Extension...", DropMessageExtensionSettingsScreen::new));

        gridBuilder.addTitle(Component.literal("Scatha Pet Item Popup"), font);
        gridBuilder.addSingleCell(settingWidgets.petDropItemPopupEnabled.build());
        gridBuilder.addSingleCell(settingWidgets.petDropItemPopupAnimationDuration.build());
        gridBuilder.addSingleCell(settingWidgets.petDropItemPopupAlrRotAnimCurve.build());
        Button popupPreviewButton;
        gridBuilder.addSingleCell(popupPreviewButton = Button.builder(Component.literal("Play Preview"),
            _ -> scathaPro.itemPopupRenderer.popup(
                Constants.generateScathaPetItem(Rarity.LEGENDARY),
                Mth.clamp(scathaPro.config.petDrop.itemPopupAnimationTicks.get(), 1, 200),
                scathaPro.config.petDrop.itemPopupUseAltRotAnimCurve.get(),
                true
            )
        ).build());
        if (!BuiltInRegistries.ITEM.wrapAsHolder(Items.PLAYER_HEAD).areComponentsBound())
        {
            popupPreviewButton.active = false;
            popupPreviewButton.setTooltip(tooltip(
                Component.literal("Items aren't loaded yet,\ncannot render preview").withColor(TextColor.YELLOW)
            ));
        }

        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void removed()
    {
        super.removed();

        scathaPro.itemPopupRenderer.clear();
    }
}