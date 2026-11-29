package namelessju.scathapro.miscellaneous.data.enums;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.miscellaneous.data.DisplayNameProvider;
import namelessju.scathapro.util.TextUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.BiConsumer;

public enum ScathaCoordsAction implements DisplayNameProvider
{
    COPY_TO_CLIPBOARD("Copy To Clipboard", null,
        (scathaPro, string) -> {
            scathaPro.minecraft.keyboardHandler.setClipboard(string);
            scathaPro.chatManager.sendChatMessage(
                Component.literal("Scatha coordinates copied to clipboard").withColor(TextColor.DARK_GRAY)
            );
        }
    ),
    SUGGEST_COMMAND("Suggest Command",
        Component.literal("Sends a clickable message that lets you send the coordinates to the party chat"),
        (scathaPro, string) -> {
            String cmd = "/pc " + string;
            scathaPro.chatManager.sendChatMessage(
                TextUtil.componentButton(
                    "Send Scatha Coords To Party",
                    TextUtil.tooltipComponent(scathaPro, "Click to run:\n" + cmd), new ClickEvent.RunCommand(cmd)
                )
            );
        }
    ),
    AUTO_SEND_PARTY_CHAT("Auto Send To Party",
        Component.empty()
            .append("Automatically sends the coordinates to the party chat\n")
            .append(
                Component.literal("Note: as it is unclear whether chat macros like this are allowed, this feature is use-at-your-own-risk!")
                    .withColor(TextColor.YELLOW)
            ),
        (scathaPro, string) -> {
            if (!scathaPro.hypixelContextManager.isInParty) return;
            LocalPlayer player = scathaPro.minecraft.player;
            if (player != null) player.connection.sendCommand("pc " + string);
        }
    );

    private final String displayName;
    public final @Nullable Component explanation;

    private final BiConsumer<ScathaPro, String> coordsStringConsumer;

    ScathaCoordsAction(String displayName, @Nullable Component explanation, BiConsumer<ScathaPro, String> coordsStringConsumer)
    {
        this.displayName = displayName;
        this.explanation = explanation;
        this.coordsStringConsumer = coordsStringConsumer;
    }

    @Override
    public @NonNull String getDisplayName()
    {
        return displayName;
    }

    public void trigger(ScathaPro scathaPro, BlockPos blockPos)
    {
        coordsStringConsumer.accept(scathaPro,
            "Scatha: " + blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ()
        );
    }
}