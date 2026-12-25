package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public class ShulkerBoxBlockEntityRendererOverride extends BlockEntityRendererOverride {
   private final Map<DyeColor, BlockStateModel> models = new HashMap<>();
   private final Consumer<Map<DyeColor, BlockStateModel>> modelMapFiller;

   public ShulkerBoxBlockEntityRendererOverride(Consumer<Map<DyeColor, BlockStateModel>> modelMapFiller) {
      this.modelMapFiller = modelMapFiller;
   }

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
      if (this.models.isEmpty()) {
         this.modelMapFiller.accept(this.models);
      }

      if (blockEntity instanceof ShulkerBoxBlockEntity entity) {
         Direction dir = Direction.UP;
         BlockState state = entity.getWorld().getBlockState(entity.getPos());
         if (state.getBlock() instanceof ShulkerBoxBlock) {
            dir = (Direction)state.get(ShulkerBoxBlock.FACING);
         }

         matrices.push();
         float animation = entity.getAnimationProgress(tickDelta);
         matrices.translate(0.5, 0.5, 0.5);
         EBEUtil.rotate(matrices, dir.getRotationQuaternion());
         EBEUtil.rotate(matrices, RotationAxis.POSITIVE_Y.rotationDegrees(270.0F * animation));
         matrices.translate(-0.5, -0.5, -0.5);
         matrices.translate(0.0F, animation * 0.5F, 0.0F);
         BlockStateModel lidModel = this.models.get(entity.getColor());
         if (lidModel != null) {
            EBEUtil.renderBakedModel(output, blockEntity.getCachedState(), matrices, lidModel, light, overlay);
         }

         matrices.pop();
      }
   }

   @Override
   public void onModelsReload() {
      this.models.clear();
   }
}
