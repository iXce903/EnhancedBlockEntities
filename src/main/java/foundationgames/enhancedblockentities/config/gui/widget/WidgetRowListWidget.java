package foundationgames.enhancedblockentities.config.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.narration.NarratableEntry;

import java.util.ArrayList;
import java.util.List;

public class WidgetRowListWidget extends ContainerObjectSelectionList<WidgetRowListWidget.Entry> {
    public static final int SPACING = 3;

    public final int rowWidth;
    public final int rowHeight;

    public WidgetRowListWidget(Minecraft mc, int w, int h, int y, int rowWidth, int rowHeight) {
        super(mc, w, h, y, rowHeight + SPACING);
        this.rowWidth = rowWidth;
        this.rowHeight = rowHeight;
    }

    public void add(AbstractWidget ... widgets) {
        if (widgets.length == 0) return;

        var grid = new GridLayout();
        grid.columnSpacing(SPACING);
        var adder = grid.createRowHelper(widgets.length);

        int width = (this.rowWidth - ((widgets.length - 1) * SPACING)) / widgets.length;

        for (var widget : widgets) {
            widget.setSize(width, this.rowHeight);
            adder.addChild(widget);
        }

        grid.arrangeElements();

        this.addEntry(new Entry(grid));
    }

    @Override
    public int getRowWidth() {
        return rowWidth;
    }

    @Override
    protected int scrollBarX() {
        return this.width - 6;
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor context) {
    }

    public static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        private final GridLayout widget;
        private final List<AbstractWidget> children = new ArrayList<>();

        public Entry(GridLayout widget) {
            this.widget = widget;
            widget.visitWidgets(children::add);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }

        @Override
//? if < 26.4 {
        /*public void extractContent(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float tickDelta) {
*///?}
//? if >= 26.4 {
        public void extractContent(GuiGraphicsExtractor context, boolean hovered) {
//?}
            this.widget.setPosition(this.getContentX() - 3, this.getContentY());
            this.widget.arrangeElements();

//? if < 26.4 {
            /*this.widget.visitWidgets(c -> c.extractRenderState(context, mouseX, mouseY, tickDelta));
*///?}
//? if >= 26.4 {
            this.widget.visitWidgets(c -> c.extractRenderState(context));
//?}
        }
    }
}
