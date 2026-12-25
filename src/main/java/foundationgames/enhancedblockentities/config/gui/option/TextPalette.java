package foundationgames.enhancedblockentities.config.gui.option;

public interface TextPalette {
   TextPalette ON_OFF = opt -> opt < 0.5F ? 7667525 : 16738117;

   int getColor(float var1);

   static TextPalette rainbow(float start) {
      return opt -> {
         opt += start;
         float r = 0.5F * (float)Math.cos((Math.PI * 2) * opt) + 0.5F;
         float g = 0.5F * (float)Math.cos((Math.PI * 2) * (opt - 0.33333334F)) + 0.5F;
         float b = 0.5F * (float)Math.cos((Math.PI * 2) * (opt - 0.6666667F)) + 0.5F;
         return (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
      };
   }
}
