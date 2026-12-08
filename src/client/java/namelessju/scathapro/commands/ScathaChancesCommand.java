package namelessju.scathapro.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import namelessju.scathapro.Constants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.managers.ChatManager;
import namelessju.scathapro.util.TextUtil;
import namelessju.scathapro.util.UnicodeSymbol;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ScathaChancesCommand extends ScathaProCommand
{
    public ScathaChancesCommand(ScathaPro scathaPro)
    {
        super(scathaPro);
    }

    @Override
    public String getCommandName()
    {
        return "scathachance";
    }

    @Override
    protected String[] getAliases()
    {
        return new String[] {"scacha", "scathachances"};
    }

    @Override
    protected <T> void buildCommand(LiteralArgumentBuilder<T> builder, CommandBuildContext buildContext)
    {
        builder.executes(_ -> {
                calculateChances(0f, 0);
                return Command.SINGLE_SUCCESS;
            })
            .then(RequiredArgumentBuilder.<T, Float>argument("Magic Find", FloatArgumentType.floatArg(0))
                .executes(commandContext -> {
                    float magicFind = FloatArgumentType.getFloat(commandContext, "Magic Find");
                    calculateChances(magicFind, 0);
                    return Command.SINGLE_SUCCESS;
                })
                .then(RequiredArgumentBuilder.<T, Integer>argument("Scatha Kills", IntegerArgumentType.integer(2))
                    .executes(commandContext -> {
                        float magicFind = FloatArgumentType.getFloat(commandContext, "Magic Find");
                        int kills = IntegerArgumentType.getInteger(commandContext, "Scatha Kills");
                        calculateChances(magicFind, kills);
                        return Command.SINGLE_SUCCESS;
                    })
                )
            );
    }

    private void calculateChances(float magicFind, int kills)
    {
        boolean hasAttributes = magicFind > 0;
        float chance = Constants.calculateScathaPetDropChance(magicFind);
        if (kills > 0) calculateChancesForKills(chance, kills, getAttributesComponent(magicFind));
        else calculateRegularChances(chance, hasAttributes ? getAttributesComponent(magicFind) : null);
    }

    private Component getAttributesComponent(float magicFind)
    {
        return Component.literal(
            UnicodeSymbol.magicFind + " " + TextUtil.numberToString(magicFind, 2) + " Magic Find"
        ).withColor(TextColor.AQUA);
    }

    private void calculateRegularChances(float chance, @Nullable Component attributesComponent)
    {
        int killsAverage = Mth.ceil(1 / chance);

        Style grayItalicStyle = Style.EMPTY.withColor(TextColor.GRAY).withItalic(true);
        scathaPro.chatManager.sendChatDivider();
        scathaPro.chatManager.sendChatMessage(Component.empty().setStyle(ChatManager.HIGHLIGHT_STYLE)
            .append(
                attributesComponent != null
                ? Component.literal("Scatha pet drop chance with ").append(attributesComponent).append(":")
                : Component.literal("Scatha pet drop base chance:")
            ));
        scathaPro.chatManager.sendChatMessage(Component.empty()
            .append(Component.literal(String.valueOf(UnicodeSymbol.scathaPetCommon)).withStyle(TextUtil.ICON_STYLE))
            .append(Component.literal(" " + TextUtil.numberToString(chance * 100, 3) + "% ")
                .withColor(TextColor.WHITE))
            .append(Component.literal("(" + killsAverage + " Scatha kills on average)").withStyle(grayItalicStyle)),
            false
        );
        scathaPro.chatManager.sendChatDivider();
    }

    private void calculateChancesForKills(float chance, int kills, @NonNull Component attributesComponent)
    {
        float chanceAtKills = (float) (1 - Math.pow(1 - chance, kills));

        scathaPro.chatManager.sendChatDivider();
        scathaPro.chatManager.sendChatMessage(Component.empty()
            .setStyle(ChatManager.HIGHLIGHT_STYLE
                .withHoverEvent(new HoverEvent.ShowText(Component.empty()
                    .append(Component.literal("Note:\n").withStyle(Style.EMPTY.withColor(TextColor.YELLOW).withBold(true)))
                    .append("Killing more Scathas does NOT\nincrease the drop chance per kill!\n")
                    .append(
                        Component.literal("""
                            However, the more often you roll
                            the chance (by killing more Scathas)
                            the higher the chance to drop
                            a Scatha pet overall becomes!""")
                            .withColor(TextColor.GRAY)
                    )
                ))
            )
            .append("You have the following chance to drop at least 1 Scatha pet during the process of killing ")
            .append(Component.literal(UnicodeSymbol.sword + " " + kills + " Scatha" + (kills == 1 ? "" : "s"))
                .withColor(TextColor.RED))
            .append(" with ").append(attributesComponent).append(":")
        );
        scathaPro.chatManager.sendChatMessage(Component.empty()
            .append(Component.literal(String.valueOf(UnicodeSymbol.scathaPetCommon)).withStyle(TextUtil.ICON_STYLE))
            .append(Component.literal(" " + TextUtil.numberToString(Math.min(chanceAtKills * 100, 99.999f), 3) + "%")
                .withColor(TextColor.WHITE)),
            false
        );
        scathaPro.chatManager.sendChatDivider();
    }
}