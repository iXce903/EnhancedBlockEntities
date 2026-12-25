package foundationgames.enhancedblockentities.config.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AbstractTextWidget;
import net.minecraft.text.Text;

public class SectionTextWidget extends AbstractTextWidget {
   public SectionTextWidget(Text message, TextRenderer textRenderer) {
      this(0, 0, 200, 20, message, textRenderer);
   }

   public SectionTextWidget(int x, int y, int width, int height, Text message, TextRenderer textRenderer) {
      super(x, y, width, height, message, textRenderer);
      this.active = false;
   }

   public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      int white = -1;
      TextRenderer font = this.getTextRenderer();
      Text msg = this.getMessage();
      int l = this.getX();
      int w = this.getWidth();
      int r = l + w;
      int y = this.getY() + this.getHeight() - 6;
      int tx = l + w / 2;
      int ty = y - 9 / 2;
      int tw = font.getWidth(msg);
      int ml = l + (w - tw) / 2 - 5;
      int mr = ml + tw + 10;
      l++;
      r--;
      context.fill(l, y, ml, y + 2, -1);
      context.fill(mr, y, r, y + 2, -1);
      context.drawCenteredTextWithShadow(font, msg, tx, ty, -1);
   }
}
