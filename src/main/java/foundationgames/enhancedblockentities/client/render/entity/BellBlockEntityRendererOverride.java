package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class BellBlockEntityRendererOverride extends BlockEntityRendererOverride {
   private BlockStateModel bellModel = null;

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
      if (this.bellModel == null) {
         this.bellModel = this.getBellModel();
      }

      if (this.bellModel != null && blockEntity instanceof BellBlockEntity self) {
         float ringTicks = self.ringTicks + tickDelta;
         float bellPitch = 0.0F;
         float bellRoll = 0.0F;
         if (self.ringing) {
            float swingAngle = MathHelper.sin(ringTicks / (float) Math.PI) / (4.0F + ringTicks / 3.0F);
            if (self.lastSideHit == Direction.NORTH) {
               bellPitch = -swingAngle;
            } else if (self.lastSideHit == Direction.SOUTH) {
               bellPitch = swingAngle;
            } else if (self.lastSideHit == Direction.EAST) {
               bellRoll = -swingAngle;
            } else if (self.lastSideHit == Direction.WEST) {
               bellRoll = swingAngle;
            }
         }

         matrices.push();
         matrices.translate(0.5F, 0.75F, 0.5F);
         EBEUtil.rotate(matrices, RotationAxis.POSITIVE_X.rotation(bellPitch));
         EBEUtil.rotate(matrices, RotationAxis.POSITIVE_Z.rotation(bellRoll));
         matrices.translate(-0.5F, -0.75F, -0.5F);
         EBEUtil.renderBakedModel(output, blockEntity.getCachedState(), matrices, this.bellModel, light, overlay);
         matrices.pop();
      }
   }

   private BlockStateModel getBellModel() {
      return ModelIdentifiers.getBakedModel(ModelIdentifiers.BELL_BODY);
   }

   @Override
   public void onModelsReload() {
      this.bellModel = null;
   }
}
