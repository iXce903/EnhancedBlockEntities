package foundationgames.enhancedblockentities.config;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.platform.Platform;
import foundationgames.enhancedblockentities.util.ConvUtil;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.BiConsumer;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public class EBEConfig {
   public static final String RENDER_ENHANCED_CHESTS_KEY = "render_enhanced_chests";
   public static final String RENDER_ENHANCED_SIGNS_KEY = "render_enhanced_signs";
   public static final String RENDER_ENHANCED_BELLS_KEY = "render_enhanced_bells";
   public static final String RENDER_ENHANCED_BEDS_KEY = "render_enhanced_beds";
   public static final String RENDER_ENHANCED_SHULKER_BOXES_KEY = "render_enhanced_shulker_boxes";
   public static final String RENDER_ENHANCED_DECORATED_POTS_KEY = "render_enhanced_decorated_pots";
   public static final String CHEST_AO_KEY = "chest_ao";
   public static final String SIGN_AO_KEY = "sign_ao";
   public static final String BELL_AO_KEY = "bell_ao";
   public static final String BED_AO_KEY = "bed_ao";
   public static final String SHULKER_BOX_AO_KEY = "shulker_box_ao";
   public static final String DECORATED_POT_AO_KEY = "decorated_pot_ao";
   public static final String CHRISTMAS_CHESTS_KEY = "christmas_chests";
   public static final String SIGN_TEXT_RENDERING_KEY = "sign_text_rendering";
   public static final String EXPERIMENTAL_CHESTS_KEY = "experimental_chests";
   public static final String EXPERIMENTAL_BEDS_KEY = "experimental_beds";
   public static final String EXPERIMENTAL_SIGNS_KEY = "experimental_signs";
   public static final String FORCE_RESOURCE_PACK_COMPAT_KEY = "force_resource_pack_compat";
   public boolean renderEnhancedChests = true;
   public boolean renderEnhancedSigns = true;
   public boolean renderEnhancedBells = true;
   public boolean renderEnhancedBeds = true;
   public boolean renderEnhancedShulkerBoxes = true;
   public boolean renderEnhancedDecoratedPots = true;
   public boolean chestAO = false;
   public boolean signAO = false;
   public boolean bellAO = true;
   public boolean bedAO = false;
   public boolean shulkerBoxAO = false;
   public boolean decoratedPotAO = false;
   public String christmasChests = "allowed";
   public String signTextRendering = "smart";
   public boolean experimentalChests = true;
   public boolean experimentalBeds = true;
   public boolean experimentalSigns = true;
   public boolean forceResourcePackCompat = false;
   public final Map<String, EBEConfig.Override> overrides = new HashMap<>();

   public void writeTo(Properties properties) {
      properties.setProperty("render_enhanced_chests", Boolean.toString(this.renderEnhancedChests));
      properties.setProperty("render_enhanced_signs", Boolean.toString(this.renderEnhancedSigns));
      properties.setProperty("render_enhanced_bells", Boolean.toString(this.renderEnhancedBells));
      properties.setProperty("render_enhanced_beds", Boolean.toString(this.renderEnhancedBeds));
      properties.setProperty("render_enhanced_shulker_boxes", Boolean.toString(this.renderEnhancedShulkerBoxes));
      properties.setProperty("render_enhanced_decorated_pots", Boolean.toString(this.renderEnhancedDecoratedPots));
      properties.setProperty("chest_ao", Boolean.toString(this.chestAO));
      properties.setProperty("sign_ao", Boolean.toString(this.signAO));
      properties.setProperty("bell_ao", Boolean.toString(this.bellAO));
      properties.setProperty("bed_ao", Boolean.toString(this.bedAO));
      properties.setProperty("shulker_box_ao", Boolean.toString(this.shulkerBoxAO));
      properties.setProperty("decorated_pot_ao", Boolean.toString(this.decoratedPotAO));
      properties.setProperty("christmas_chests", this.christmasChests);
      properties.setProperty("sign_text_rendering", this.signTextRendering);
      properties.setProperty("experimental_chests", Boolean.toString(this.experimentalChests));
      properties.setProperty("experimental_beds", Boolean.toString(this.experimentalBeds));
      properties.setProperty("experimental_signs", Boolean.toString(this.experimentalSigns));
      properties.setProperty("force_resource_pack_compat", Boolean.toString(this.forceResourcePackCompat));
   }

   public void readFrom(Properties properties) {
      this.renderEnhancedChests = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_chests"), true);
      this.renderEnhancedSigns = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_signs"), true);
      this.renderEnhancedBells = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_bells"), true);
      this.renderEnhancedBeds = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_beds"), true);
      this.renderEnhancedShulkerBoxes = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_shulker_boxes"), true);
      this.renderEnhancedDecoratedPots = ConvUtil.defaultedBool(properties.getProperty("render_enhanced_decorated_pots"), true);
      String pCC = properties.getProperty("christmas_chests");
      if (pCC == null || !pCC.equals("allowed") && !pCC.equals("forced") && !pCC.equals("disabled")) {
         EnhancedBlockEntities.LOG.warn("Configuration option 'christmas_chests' must be one of: 'allowed', 'forced', 'disabled'");
         this.christmasChests = "allowed";
      } else {
         this.christmasChests = pCC;
      }

      String sST = properties.getProperty("sign_text_rendering");
      if (sST == null || !sST.equals("smart") && !sST.equals("all") && !sST.equals("most") && !sST.equals("some") && !sST.equals("few")) {
         EnhancedBlockEntities.LOG.warn("Configuration option 'sign_text_rendering' must be one of: 'smart', 'all', 'most', 'some', 'few'");
         this.signTextRendering = "smart";
      } else {
         this.signTextRendering = sST;
      }

      this.chestAO = ConvUtil.defaultedBool(properties.getProperty("chest_ao"), false);
      this.signAO = ConvUtil.defaultedBool(properties.getProperty("sign_ao"), false);
      this.bellAO = ConvUtil.defaultedBool(properties.getProperty("bell_ao"), true);
      this.bedAO = ConvUtil.defaultedBool(properties.getProperty("bed_ao"), false);
      this.shulkerBoxAO = ConvUtil.defaultedBool(properties.getProperty("shulker_box_ao"), false);
      this.decoratedPotAO = ConvUtil.defaultedBool(properties.getProperty("decorated_pot_ao"), false);
      this.experimentalChests = ConvUtil.defaultedBool(properties.getProperty("experimental_chests"), true);
      this.experimentalBeds = ConvUtil.defaultedBool(properties.getProperty("experimental_beds"), true);
      this.experimentalSigns = ConvUtil.defaultedBool(properties.getProperty("experimental_signs"), true);
      this.forceResourcePackCompat = ConvUtil.defaultedBool(properties.getProperty("force_resource_pack_compat"), false);
   }

   public void save() {
      Properties properties = new Properties();
      this.writeTo(properties);
      Path configPath = Platform.getConfigDir().resolve("enhanced_bes.properties");
      if (!Files.exists(configPath)) {
         try {
            Files.createFile(configPath);
         } catch (IOException var5) {
            EnhancedBlockEntities.LOG.error("Failed to create configuration file!", var5);
            return;
         }
      }

      try {
         properties.store(Files.newOutputStream(configPath), "Configuration file for Enhanced Block Entities");
      } catch (IOException var4) {
         EnhancedBlockEntities.LOG.error("Failed to write to configuration file!", var4);
      }
   }

   public void load() {
      Properties properties = new Properties();
      Path configPath = Platform.getConfigDir().resolve("enhanced_bes.properties");
      if (!Files.exists(configPath)) {
         try {
            Files.createFile(configPath);
            this.save();
         } catch (IOException var5) {
            EnhancedBlockEntities.LOG.error("Failed to create configuration file!", var5);
            return;
         }
      }

      try {
         properties.load(Files.newInputStream(configPath));
      } catch (IOException var4) {
         EnhancedBlockEntities.LOG.error("Failed to read configuration file!", var4);
         return;
      }

      this.applyCompatConfigModifiers(properties);
      this.readFrom(properties);
   }

   private void applyCompatConfigModifiers(Properties properties) {
      this.overrides.clear();
      Platform.forEachApiEntrypoint("ebe_v1", BiConsumer.class, (modId, modifier) -> {
         Properties overrides = new Properties();
         HashMap<String, Text> reasons = new HashMap<>();
         modifier.accept(overrides, reasons);

         for (String key : overrides.stringPropertyNames()) {
            Text reason = reasons.get(key);
            this.overrides.put(key, new EBEConfig.Override(modId, reason));
         }

         properties.putAll(overrides);
      });
   }

   public record Override(String modResponsible, @Nullable Text reason) {
   }
}
