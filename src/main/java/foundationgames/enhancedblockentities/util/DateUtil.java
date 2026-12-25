package foundationgames.enhancedblockentities.util;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import net.minecraft.client.render.block.entity.ChestBlockEntityRenderer;

public enum DateUtil {
   ;

   public static boolean isChristmas() {
      String config = EnhancedBlockEntities.CONFIG.christmasChests;
      if (config.equals("disabled")) {
         return false;
      } else {
         return config.equals("forced") ? true : ChestBlockEntityRenderer.isAroundChristmas();
      }
   }
}
