package foundationgames.enhancedblockentities.client.render.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import java.util.Map;
import net.minecraft.block.DecoratedPotPattern;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.Sherds;
import net.minecraft.block.entity.DecoratedPotBlockEntity.WobbleType;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class DecoratedPotBlockEntityRendererOverride extends BlockEntityRendererOverride {
   public static final float WOBBLE_STRENGTH = 0.015625F;
   private BlockStateModel baseModel = null;
   private Map<RegistryKey<DecoratedPotPattern>, BlockStateModel[]> potPatternModels = null;

   private void tryGetModels() {
      if (this.baseModel == null) {
         this.baseModel = ModelIdentifiers.getBakedModel(ModelIdentifiers.DECORATED_POT_BASE);
      }

      if (this.potPatternModels == null) {
         Builder<RegistryKey<DecoratedPotPattern>, BlockStateModel[]> builder = ImmutableMap.builder();
         EBEUtil.potPatternKeys().forEach(k -> {
            Identifier[] patternModelIDs = ModelIdentifiers.POTTERY_PATTERNS.get(k);
            BlockStateModel[] patternPerFaceModels = new BlockStateModel[patternModelIDs.length];

            for (int i = 0; i < patternModelIDs.length; i++) {
               patternPerFaceModels[i] = ModelIdentifiers.getBakedModel(patternModelIDs[i]);
            }

            builder.put(k, patternPerFaceModels);
         });
         this.potPatternModels = builder.build();
      }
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
      this.tryGetModels();
      if (blockEntity instanceof DecoratedPotBlockEntity pot) {
         matrices.push();
         Direction dir = pot.getHorizontalFacing();
         matrices.translate(0.5F, 0.0F, 0.5F);
         EBEUtil.rotate(matrices, RotationAxis.POSITIVE_Y.rotationDegrees(180 - EBEUtil.angle(dir)));
         matrices.translate(-0.5F, 0.0F, -0.5F);
         WobbleType wobbleType = pot.lastWobbleType;
         if (wobbleType != null && pot.getWorld() != null) {
            float tilt = ((float)(pot.getWorld().getTime() - pot.lastWobbleTime) + tickDelta) / wobbleType.lengthInTicks;
            if (tilt >= 0.0F && tilt <= 1.0F) {
               if (wobbleType == WobbleType.POSITIVE) {
                  float animPeriod = tilt * (float) (Math.PI * 2);
                  float tiltX = -1.5F * (MathHelper.cos(animPeriod) + 0.5F) * MathHelper.sin(animPeriod * 0.5F);
                  matrices.multiply(RotationAxis.POSITIVE_X.rotation(tiltX * 0.015625F), 0.5F, 0.0F, 0.5F);
                  float tiltZ = MathHelper.sin(animPeriod);
                  matrices.multiply(RotationAxis.POSITIVE_Z.rotation(tiltZ * 0.015625F), 0.5F, 0.0F, 0.5F);
               } else {
                  float yaw = (1.0F - tilt) * MathHelper.sin(-tilt * 3.0F * (float) Math.PI) * 0.125F;
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotation(yaw), 0.5F, 0.0F, 0.5F);
               }
            }
         }

         Sherds sherds = pot.getSherds();
         EBEUtil.renderBakedModel(output, blockEntity.getCachedState(), matrices, this.baseModel, light, overlay);
         EBEUtil.renderBakedModel(
            output, blockEntity.getCachedState(), matrices, this.potPatternModels.get(EBEUtil.potPatternFromSherd(sherds.back()))[0], light, overlay
         );
         EBEUtil.renderBakedModel(
            output, blockEntity.getCachedState(), matrices, this.potPatternModels.get(EBEUtil.potPatternFromSherd(sherds.left()))[1], light, overlay
         );
         EBEUtil.renderBakedModel(
            output, blockEntity.getCachedState(), matrices, this.potPatternModels.get(EBEUtil.potPatternFromSherd(sherds.right()))[2], light, overlay
         );
         EBEUtil.renderBakedModel(
            output, blockEntity.getCachedState(), matrices, this.potPatternModels.get(EBEUtil.potPatternFromSherd(sherds.front()))[3], light, overlay
         );
         matrices.pop();
      }
   }

   @Override
   public void onModelsReload() {
      this.baseModel = null;
      this.potPatternModels = null;
   }
}
