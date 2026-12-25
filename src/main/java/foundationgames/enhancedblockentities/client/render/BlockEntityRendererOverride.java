package foundationgames.enhancedblockentities.client.render;

import foundationgames.enhancedblockentities.event.EBEEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;

public abstract class BlockEntityRendererOverride {
   public static final BlockEntityRendererOverride NO_OP = new BlockEntityRendererOverride() {
      @Override
      public void render(
         BlockEntityRenderer<BlockEntity> renderer,
         BlockEntity blockEntity,
         float tickDelta,
         MatrixStack matrices,
         VertexConsumerProvider output,
         int light,
         int overlay
      ) {
      }
   };

   public BlockEntityRendererOverride() {
      EBEEvents.RESOURCE_RELOAD.register(this::onModelsReload);
   }

   public abstract void render(
      BlockEntityRenderer<BlockEntity> var1, BlockEntity var2, float var3, MatrixStack var4, VertexConsumerProvider var5, int var6, int var7
   );

   public void onModelsReload() {
   }
}
