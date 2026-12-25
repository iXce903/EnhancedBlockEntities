package foundationgames.enhancedblockentities.config.gui.option;

import foundationgames.enhancedblockentities.ReloadType;
import foundationgames.enhancedblockentities.config.EBEConfig;
import foundationgames.enhancedblockentities.util.GuiUtil;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

public final class EBEOption {
   private static final Text NEWLINE = Text.of("\n");
   private static final String OPTION_VALUE = "options.generic_value";
   private static final String DIVIDER = "text.ebe.option_value_division";
   private static final String OVERRIDDEN = "warning.ebe.overridden";
   public final String key;
   public final boolean hasValueComments;
   public final Text comment;
   public final ReloadType reloadType;
   public final TextPalette palette;
   @Nullable
   public final EBEConfig.Override override;
   private final List<String> values;
   private final int defaultValue;
   private int selected;
   private Tooltip tooltip = null;
   private Text text = null;

   public EBEOption(String key, List<String> values, EBEOption.ConfigView config, boolean hasValueComments, TextPalette palette, ReloadType reloadType) {
      this.key = key;
      this.values = values;
      this.defaultValue = MathHelper.clamp(values.indexOf(config.configValues.getProperty(key)), 0, values.size());
      this.override = config.overrides.get(key);
      this.selected = this.defaultValue;
      this.hasValueComments = hasValueComments;
      this.palette = palette;
      this.reloadType = reloadType;
      String commentKey = I18n.translate(String.format("option.ebe.%s.comment", key), new Object[0]);
      this.comment = GuiUtil.shorten(commentKey, 20);
   }

   public String getValue() {
      return this.values.get(this.selected);
   }

   public String getOptionKey() {
      return String.format("option.ebe.%s", this.key);
   }

   public String getValueKey() {
      return String.format("value.ebe.%s", this.getValue());
   }

   public Text getText() {
      MutableText option = Text.translatable(this.getOptionKey()).styled(style -> style.withColor(this.isDefault() ? 16777215 : 16767582));
      MutableText value = Text.translatable(this.getValueKey())
         .styled(style -> style.withColor(this.palette.getColor((float)this.selected / this.values.size())));
      if (this.text == null) {
         this.text = option.append(Text.translatable("text.ebe.option_value_division").append(value));
      }

      return this.text;
   }

   public Tooltip getTooltip() {
      if (this.tooltip == null) {
         if (this.override != null) {
            MutableText text = Text.translatable("warning.ebe.overridden", new Object[]{this.override.modResponsible()})
               .formatted(new Formatting[]{Formatting.RED, Formatting.UNDERLINE});
            if (this.override.reason() != null) {
               text.append(NEWLINE).append(this.override.reason());
            }

            this.tooltip = Tooltip.of(text);
         } else if (this.hasValueComments) {
            this.tooltip = Tooltip.of(
               Text.translatable(String.format("option.ebe.%s.valueComment.%s", this.key, this.getValue()))
                  .append(NEWLINE)
                  .append(this.comment.copyContentOnly())
            );
         } else {
            this.tooltip = Tooltip.of(this.comment.copyContentOnly());
         }
      }

      return this.tooltip;
   }

   public void next() {
      this.selected++;
      if (this.selected >= this.values.size()) {
         this.selected = 0;
      }

      this.tooltip = null;
      this.text = null;
   }

   public boolean isDefault() {
      return this.selected == this.defaultValue;
   }

   public record ConfigView(Properties configValues, Map<String, EBEConfig.Override> overrides) {
   }
}
