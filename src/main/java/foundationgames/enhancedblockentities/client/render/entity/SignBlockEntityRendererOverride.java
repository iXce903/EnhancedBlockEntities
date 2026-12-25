package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.mixin.AbstractSignBlockEntityRenderAccessor;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;

public class SignBlockEntityRendererOverride extends BlockEntityRendererOverride {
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
      if (blockEntity instanceof SignBlockEntity entity) {
         BlockState state = entity.getCachedState();
         AbstractSignBlock block = (AbstractSignBlock)state.getBlock();
         AbstractSignBlockEntityRenderAccessor sign = (AbstractSignBlockEntityRenderAccessor)renderer;
         sign.enhanced_bes$applyTransforms(matrices, -block.getRotationDegrees(state), state);
         sign.enhanced_bes$renderText(
            entity.getPos(), entity.getFrontText(), matrices, output, light, entity.getTextLineHeight(), entity.getMaxTextWidth(), true
         );
         sign.enhanced_bes$renderText(
            entity.getPos(), entity.getBackText(), matrices, output, light, entity.getTextLineHeight(), entity.getMaxTextWidth(), false
         );
      }
   }
}
