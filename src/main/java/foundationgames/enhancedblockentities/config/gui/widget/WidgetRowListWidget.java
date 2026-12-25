package foundationgames.enhancedblockentities.config.gui.widget;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.GridWidget.Adder;

public class WidgetRowListWidget extends ElementListWidget<WidgetRowListWidget.Entry> {
   public static final int SPACING = 3;
   public final int rowWidth;
   public final int rowHeight;

   public WidgetRowListWidget(MinecraftClient mc, int w, int h, int y, int rowWidth, int rowHeight) {
      super(mc, w, h, y, rowHeight + 3);
      this.rowWidth = rowWidth;
      this.rowHeight = rowHeight;
   }

   public void add(ClickableWidget... widgets) {
      if (widgets.length != 0) {
         GridWidget grid = new GridWidget();
         grid.setColumnSpacing(3);
         Adder adder = grid.createAdder(widgets.length);
         int width = (this.rowWidth - (widgets.length - 1) * 3) / widgets.length;

         for (ClickableWidget widget : widgets) {
            widget.setDimensions(width, this.rowHeight);
            adder.add(widget);
         }

         grid.refreshPositions();
         this.addEntry(new WidgetRowListWidget.Entry(grid));
      }
   }

   public int getRowWidth() {
      return this.rowWidth;
   }

   protected int getScrollbarX() {
      return this.width - 6;
   }

   protected void drawMenuListBackground(DrawContext context) {
   }

   public static class Entry extends net.minecraft.client.gui.widget.ElementListWidget.Entry<WidgetRowListWidget.Entry> {
      private final GridWidget widget;
      private final List<ClickableWidget> children = new ArrayList<>();

      public Entry(GridWidget widget) {
         this.widget = widget;
         widget.forEachChild(this.children::add);
      }

      public List<? extends Element> children() {
         return this.children;
      }

      public List<? extends Selectable> selectableChildren() {
         return this.children;
      }

      public void render(
         DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickProgress
      ) {
         this.widget.setPosition(x - 3, y);
         this.widget.refreshPositions();
         this.widget.forEachChild(c -> c.render(context, mouseX, mouseY, tickProgress));
      }
   }
}
