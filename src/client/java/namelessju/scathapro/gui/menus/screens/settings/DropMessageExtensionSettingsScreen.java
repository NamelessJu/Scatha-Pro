package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.Constants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.events.framework.DataEvent;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.miscellaneous.data.enums.DropMessageRarityMode;
import namelessju.scathapro.miscellaneous.data.enums.DropMessageStatMode;
import namelessju.scathapro.miscellaneous.data.enums.Rarity;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringDecomposer;
import org.jspecify.annotations.NonNull;

public class DropMessageExtensionSettingsScreen extends ConfigScreen
{
    private StringWidget previewWidget;

    private final DataEvent.Listener<JsonFile.PrimitiveValueWithDefault<Boolean>> booleanChangeListener
        = _ -> updatePreview();
    private final DataEvent.Listener<JsonFile.PrimitiveValueNullable<DropMessageRarityMode>> rarityModeChangeListener
        = _ -> updatePreview();
    private final DataEvent.Listener<JsonFile.PrimitiveValueNullable<DropMessageStatMode>> statModeChangeListener
        = _ -> updatePreview();

    public DropMessageExtensionSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Drop Message Extension Settings", parentScreen);

        config.miscellaneous.dropMessageRarityMode.onValueChanged(rarityModeChangeListener);
        config.miscellaneous.dropMessageRarityColored.onValueChanged(booleanChangeListener);
        config.miscellaneous.dropMessageRarityUppercase.onValueChanged(booleanChangeListener);
        config.miscellaneous.dropMessageMagicFindMode.onValueChanged(statModeChangeListener);
        config.miscellaneous.dropMessagePetLuckMode.onValueChanged(statModeChangeListener);
        config.miscellaneous.dropMessageEmfMode.onValueChanged(statModeChangeListener);
    }

    @Override
    public void onClose()
    {
        super.onClose();

        config.miscellaneous.dropMessageRarityMode.removeOnValueChanged(rarityModeChangeListener);
        config.miscellaneous.dropMessageRarityColored.removeOnValueChanged(booleanChangeListener);
        config.miscellaneous.dropMessageRarityUppercase.removeOnValueChanged(booleanChangeListener);
        config.miscellaneous.dropMessageMagicFindMode.removeOnValueChanged(statModeChangeListener);
        config.miscellaneous.dropMessagePetLuckMode.removeOnValueChanged(statModeChangeListener);
        config.miscellaneous.dropMessageEmfMode.removeOnValueChanged(statModeChangeListener);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        previewWidget = gridBuilder.addFullWidth(new StringWidget(Component.empty(), font)
            .setMaxWidth(GridBuilder.WIDTH, StringWidget.TextOverflow.SCROLLING));
        gridBuilder.addFullWidth(new MultiLineTextWidget(
            Component.literal("Use \"/" + scathaPro.mainCommand.getCommandName() + " profileStats\" to\nupdate the used stat values")
                .withColor(TextColor.GRAY),
            font
        ).setCentered(true));
        gridBuilder.addGap();
        gridBuilder.addFullWidth(settingWidgets.petDropMessageExtensionAddRarity.build());
        gridBuilder.addSingleCell(settingWidgets.petDropMessageExtensionColoredRarity.build());
        gridBuilder.addSingleCell(settingWidgets.petDropMessageExtensionEmphasizedRarity.build());
        gridBuilder.addGap();
        gridBuilder.addSingleCell(settingWidgets.petDropMessageExtensionMagicFindMode.build());
        gridBuilder.addSingleCell(settingWidgets.petDropMessageExtensionPetLuckMode.build());
        gridBuilder.addFullWidth(settingWidgets.petDropMessageExtensionEMFMode.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();

        updatePreview();
    }

    private void updatePreview()
    {
        if (previewWidget == null) return;

        Component petDropMessage = Constants.generatePetDropMessage(Rarity.EPIC);
        previewWidget.setMessage(
            scathaPro.chatManager.extendPetDropMessage(
                petDropMessage, StringDecomposer.getPlainText(petDropMessage),
                false, false
            )
        );
        getLayout().arrangeElements();
    }
}