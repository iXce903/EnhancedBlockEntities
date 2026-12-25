package foundationgames.enhancedblockentities.config.gui.screen;

import com.google.common.collect.ImmutableList;
import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.ReloadType;
import foundationgames.enhancedblockentities.config.EBEConfig;
import foundationgames.enhancedblockentities.config.gui.option.EBEOption;
import foundationgames.enhancedblockentities.config.gui.option.TextPalette;
import foundationgames.enhancedblockentities.config.gui.widget.SectionTextWidget;
import foundationgames.enhancedblockentities.config.gui.widget.WidgetRowListWidget;
import foundationgames.enhancedblockentities.util.EBEUtil;
import foundationgames.enhancedblockentities.util.GuiUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.GridWidget.Adder;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class EBEConfigScreen extends Screen {
   private WidgetRowListWidget optionsWidget;
   private final List<EBEOption> options = new ArrayList<>();
   private final Screen parent;
   private static final ImmutableList<String> BOOLEAN_OPTIONS = ImmutableList.of("true", "false");
   private static final ImmutableList<String> ALLOWED_FORCED_DISABLED = ImmutableList.of("allowed", "forced", "disabled");
   private static final ImmutableList<String> SIGN_TEXT_OPTIONS = ImmutableList.of("smart", "all", "most", "some", "few");
   private static final Text HOLD_SHIFT = Text.translatable("text.ebe.descriptions").formatted(new Formatting[]{Formatting.GRAY, Formatting.ITALIC});
   private static final Text CHEST_OPTIONS_TITLE = Text.translatable("text.ebe.chest_options");
   private static final Text SIGN_OPTIONS_TITLE = Text.translatable("text.ebe.sign_options");
   private static final Text BELL_OPTIONS_TITLE = Text.translatable("text.ebe.bell_options");
   private static final Text BED_OPTIONS_TITLE = Text.translatable("text.ebe.bed_options");
   private static final Text SHULKER_BOX_OPTIONS_TITLE = Text.translatable("text.ebe.shulker_box_options");
   private static final Text DECORATED_POT_OPTIONS_TITLE = Text.translatable("text.ebe.decorated_pot_options");
   private static final Text ADVANCED_TITLE = Text.translatable("text.ebe.advanced");
   private static final Text DUMP_LABEL = Text.translatable("option.ebe.dump");
   private final Text dumpTooltip = GuiUtil.shorten(I18n.translate("option.ebe.dump.comment", new Object[0]), 20);

   public EBEConfigScreen(Screen screen) {
      super(Text.translatable("screen.ebe.config"));
      this.parent = screen;
   }

   protected void init() {
      super.init();
      this.optionsWidget = new WidgetRowListWidget(this.client, this.width, this.height - 69, 34, 316, 20);
      this.options.clear();
      this.addOptions();
      this.addDrawableChild(this.optionsWidget);
      GridWidget menuButtons = new GridWidget();
      menuButtons.setColumnSpacing(4);
      Adder menuButtonAdder = menuButtons.createAdder(3);
      menuButtonAdder.add(ButtonWidget.builder(ScreenTexts.CANCEL, button -> this.close()).size(100, 20).build());
      menuButtonAdder.add(ButtonWidget.builder(Text.translatable("text.ebe.apply"), button -> this.applyChanges()).size(100, 20).build());
      menuButtonAdder.add(ButtonWidget.builder(ScreenTexts.DONE, button -> {
         this.applyChanges();
         this.close();
      }).size(100, 20).build());
      menuButtons.refreshPositions();
      menuButtons.setPosition((this.width - menuButtons.getWidth()) / 2, this.height - 27);
      menuButtons.forEachChild(child -> {
         child.setNavigationOrder(1);
         this.addDrawableChild(child);
      });
   }

   protected void renderDarkening(DrawContext context) {
      this.renderDarkening(context, 0, 0, this.width, 34);
      this.renderDarkening(context, 0, this.height - 35, this.width, 35);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      context.drawCenteredTextWithShadow(this.textRenderer, this.title, (int)(this.width * 0.5), 8, -1);
      context.drawCenteredTextWithShadow(this.textRenderer, HOLD_SHIFT, (int)(this.width * 0.5), 21, -1);
   }

   public void close() {
      this.client.setScreen(this.parent);
   }

   public void applyChanges() {
      EBEConfig config = EnhancedBlockEntities.CONFIG;
      Properties properties = new Properties();
      AtomicReference<ReloadType> type = new AtomicReference<>(ReloadType.NONE);
      this.options.forEach(option -> {
         if (!option.isDefault()) {
            type.set(type.get().or(option.reloadType));
         }

         properties.setProperty(option.key, option.getValue());
      });
      config.readFrom(properties);
      config.save();
      EnhancedBlockEntities.reload(type.get());
   }

   public void addOptions() {
      Properties config = new Properties();
      EnhancedBlockEntities.CONFIG.writeTo(config);
      EBEOption.ConfigView configView = new EBEOption.ConfigView(config, EnhancedBlockEntities.CONFIG.overrides);
      TextRenderer textRenderer = this.client.textRenderer;
      this.optionsWidget.add(new SectionTextWidget(CHEST_OPTIONS_TITLE, textRenderer));
      this.optionsWidget
         .add(this.option(new EBEOption("render_enhanced_chests", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(this.option(new EBEOption("chest_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget
         .add(
            this.option(new EBEOption("experimental_chests", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)),
            this.option(new EBEOption("christmas_chests", ALLOWED_FORCED_DISABLED, configView, true, TextPalette.rainbow(0.35F), ReloadType.WORLD))
         );
      this.optionsWidget.add(new SectionTextWidget(SIGN_OPTIONS_TITLE, textRenderer));
      this.optionsWidget.add(this.option(new EBEOption("render_enhanced_signs", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget
         .add(this.option(new EBEOption("sign_text_rendering", SIGN_TEXT_OPTIONS, configView, true, TextPalette.rainbow(0.45F), ReloadType.NONE)));
      this.optionsWidget
         .add(
            this.option(new EBEOption("experimental_signs", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)),
            this.option(new EBEOption("sign_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES))
         );
      this.optionsWidget.add(new SectionTextWidget(BELL_OPTIONS_TITLE, textRenderer));
      this.optionsWidget.add(this.option(new EBEOption("render_enhanced_bells", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(this.option(new EBEOption("bell_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(new SectionTextWidget(BED_OPTIONS_TITLE, textRenderer));
      this.optionsWidget.add(this.option(new EBEOption("render_enhanced_beds", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget
         .add(
            this.option(new EBEOption("experimental_beds", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)),
            this.option(new EBEOption("bed_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES))
         );
      this.optionsWidget.add(new SectionTextWidget(SHULKER_BOX_OPTIONS_TITLE, textRenderer));
      this.optionsWidget
         .add(this.option(new EBEOption("render_enhanced_shulker_boxes", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(this.option(new EBEOption("shulker_box_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(new SectionTextWidget(DECORATED_POT_OPTIONS_TITLE, textRenderer));
      this.optionsWidget
         .add(this.option(new EBEOption("render_enhanced_decorated_pots", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(this.option(new EBEOption("decorated_pot_ao", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(new SectionTextWidget(ADVANCED_TITLE, textRenderer));
      this.optionsWidget
         .add(this.option(new EBEOption("force_resource_pack_compat", BOOLEAN_OPTIONS, configView, false, TextPalette.ON_OFF, ReloadType.RESOURCES)));
      this.optionsWidget.add(ButtonWidget.builder(DUMP_LABEL, b -> {
         try {
            EBEUtil.dumpResources();
         } catch (IOException var2x) {
            EnhancedBlockEntities.LOG.error(var2x);
         }
      }).tooltip(Tooltip.of(this.dumpTooltip)).build());
   }

   private ButtonWidget option(EBEOption option) {
      this.options.add(option);
      ButtonWidget button = ButtonWidget.builder(option.getText(), b -> {
         option.next();
         b.setMessage(option.getText());
         b.setTooltip(option.getTooltip());
      }).tooltip(option.getTooltip()).build();
      if (option.override != null) {
         button.active = false;
      }

      return button;
   }
}
