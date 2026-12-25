package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LidOpenable;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public class ChestBlockEntityRendererOverride extends BlockEntityRendererOverride {
   private BlockStateModel[] models = null;
   private final Supplier<BlockStateModel[]> modelGetter;
   private final Function<BlockEntity, Integer> modelSelector;

   public ChestBlockEntityRendererOverride(Supplier<BlockStateModel[]> modelGetter, Function<BlockEntity, Integer> modelSelector) {
      this.modelGetter = modelGetter;
      this.modelSelector = modelSelector;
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
      BlockStateModel[] lids = this.resolveModels();
      if (lids != null) {
         if (blockEntity instanceof LidOpenable) {
            matrices.push();
            LidOpenable chest = getLidAnimationHolder(blockEntity, tickDelta);
            matrices.translate(0.5F, 0.0F, 0.5F);
            Direction dir = (Direction)blockEntity.getCachedState().get(ChestBlock.FACING);
            EBEUtil.rotate(matrices, RotationAxis.POSITIVE_Y.rotationDegrees(180 - EBEUtil.angle(dir)));
            matrices.translate(-0.5F, 0.0F, -0.5F);
            float yPiv = 0.5625F;
            float zPiv = 0.9375F;
            matrices.translate(0.0F, yPiv, zPiv);
            float rot = chest.getAnimationProgress(tickDelta);
            rot = 1.0F - rot;
            rot = 1.0F - rot * rot * rot;
            EBEUtil.rotate(matrices, RotationAxis.POSITIVE_X.rotationDegrees(rot * 90.0F));
            matrices.translate(0.0F, -yPiv, -zPiv);
            EBEUtil.renderBakedModel(output, blockEntity.getCachedState(), matrices, lids[this.modelSelector.apply(blockEntity)], light, overlay);
            matrices.pop();
         }
      }
   }

   private BlockStateModel[] resolveModels() {
      if (this.models != null) {
         return this.models;
      } else {
         BlockStateModel[] fetched = this.modelGetter.get();
         if (fetched == null) {
            return null;
         } else {
            for (BlockStateModel model : fetched) {
               if (model == null) {
                  return fetched;
               }
            }

            this.models = fetched;
            return fetched;
         }
      }
   }

   public static LidOpenable getLidAnimationHolder(BlockEntity blockEntity, float tickDelta) {
      LidOpenable chest = (LidOpenable)blockEntity;
      BlockState state = blockEntity.getCachedState();
      if (state.contains(ChestBlock.CHEST_TYPE) && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
         BlockEntity neighbor = null;
         BlockPos pos = blockEntity.getPos();
         Direction facing = (Direction)state.get(ChestBlock.FACING);
         switch ((ChestType)state.get(ChestBlock.CHEST_TYPE)) {
            case LEFT:
               neighbor = blockEntity.getWorld().getBlockEntity(pos.offset(facing.rotateYClockwise()));
               break;
            case RIGHT:
               neighbor = blockEntity.getWorld().getBlockEntity(pos.offset(facing.rotateYCounterclockwise()));
         }

         if (neighbor instanceof LidOpenable) {
            float nAnim = ((LidOpenable)neighbor).getAnimationProgress(tickDelta);
            if (nAnim > chest.getAnimationProgress(tickDelta)) {
               chest = (LidOpenable)neighbor;
            }
         }
      }

      return chest;
   }

   @Override
   public void onModelsReload() {
      this.models = null;
   }
}
