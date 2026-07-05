package dev.kodin.one.gallery.chromegristle.implant;

import dev.kodin.one.gallery.chromegristle.implant.station.SurgeryStationMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Body screen: five implant slots laid out like a silhouette. Slots reflect
 * what is grafted into the player — take an implant out to remove it.
 */
public final class SurgeryStationScreen extends AbstractContainerScreen<SurgeryStationMenu> {
    private static final int PANEL = 0xF0181114;
    private static final int PANEL_EDGE = 0xFF593941;
    private static final int SLOT_BG = 0xFF241A1E;
    private static final int SLOT_EDGE = 0xFF6D767D;

    public SurgeryStationScreen(SurgeryStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        extractBackground(graphics, mouseX, mouseY, delta);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        extractStatus(graphics);
        extractTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(x - 1, y - 1, x + imageWidth + 1, y + imageHeight + 1, PANEL_EDGE);
        graphics.fill(x, y, x + imageWidth, y + imageHeight, PANEL);

        for (Slot slot : menu.slots) {
            int sx = x + slot.x;
            int sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, SLOT_EDGE);
            graphics.fill(sx, sy, sx + 16, sy + 16, SLOT_BG);
        }
    }

    private void extractStatus(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        var state = ImplantStateAttachments.get(client.player);
        graphics.text(font, "Energy: " + state.energy() + "/1000", leftPos + 8, topPos + 66, 0xFF9BA6AD);
    }
}
