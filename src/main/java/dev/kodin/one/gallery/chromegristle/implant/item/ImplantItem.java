package dev.kodin.one.gallery.chromegristle.implant.item;

import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class ImplantItem extends Item {
    private final ImplantType implantType;

    public ImplantItem(ImplantType implantType, Properties properties) {
        super(properties.stacksTo(1));
        this.implantType = implantType;
    }

    public ImplantType implantType() {
        return implantType;
    }

    public Set<ImplantSlot> supportedSlots() {
        return implantType.supportedSlots();
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        String slots = implantType.supportedSlots().stream()
                .map(slot -> slot.name().toLowerCase(Locale.ROOT).replace('_', ' '))
                .sorted()
                .collect(Collectors.joining(", "));
        tooltip.accept(Component.translatable("tooltip.one.implant.slot", slots)
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.one.implant.corruption", implantType.corruption())
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.accept(Component.translatable("tooltip.one.implant." + implantType.id())
                .withStyle(ChatFormatting.DARK_GREEN));
        tooltip.accept(Component.translatable("tooltip.one.implant.install_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
