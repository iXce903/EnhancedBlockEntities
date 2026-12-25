package foundationgames.enhancedblockentities.util.duck;

import foundationgames.enhancedblockentities.util.WorldUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface AppearanceStateHolder {
   int getModelState();

   void setModelState(int var1);

   int getRenderState();

   void setRenderState(int var1);

   default void updateAppearanceState(int state, World world, BlockPos pos) {
      if (world.isClient()) {
         this.setModelState(state);
         WorldUtil.rebuildChunkAndThen(world, pos, () -> this.setRenderState(state));
      }
   }
}
