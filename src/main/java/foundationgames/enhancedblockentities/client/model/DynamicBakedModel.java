package foundationgames.enhancedblockentities.client.model;

import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;

public class DynamicBakedModel implements BlockStateModel, FabricBlockStateModel {
   private final BlockModelPart[] models;
   private final ModelSelector selector;
   private final DynamicModelEffects effects;
   private final ThreadLocal<int[]> activeModelIndices;

   public DynamicBakedModel(BlockModelPart[] models, ModelSelector selector, DynamicModelEffects effects) {
      this.models = new BlockModelPart[models.length];

      for (int i = 0; i < models.length; i++) {
         this.models[i] = models[i] != null ? new DynamicBakedModel.EffectPart(models[i], effects) : null;
      }

      this.selector = selector;
      this.effects = effects;
      this.activeModelIndices = ThreadLocal.withInitial(() -> new int[selector.displayedModelCount]);
   }

   public void emitQuads(QuadEmitter emitter, BlockRenderView view, BlockPos pos, BlockState state, Random random, Predicate<Direction> cullTest) {
      int[] indices = this.activeModelIndices.get();
      this.getSelector().writeModelIndices(view, state, pos, () -> random, indices);

      for (int modelIndex : indices) {
         if (modelIndex >= 0 && modelIndex < this.models.length) {
            BlockModelPart model = this.models[modelIndex];
            if (model != null) {
               model.emitQuads(emitter, cullTest);
            }
         }
      }
   }

   public void addParts(Random random, List<BlockModelPart> parts) {
      BlockModelPart model = this.models[this.getSelector().getParticleModelIndex()];
      if (model != null) {
         parts.add(model);
      }
   }

   public Sprite particleSprite() {
      return this.models[this.getSelector().getParticleModelIndex()].particleSprite();
   }

   public BlockModelPart[] getModels() {
      return this.models;
   }

   public ModelSelector getSelector() {
      return this.selector;
   }

   public DynamicModelEffects getEffects() {
      return this.effects;
   }

   private record EffectPart(BlockModelPart delegate, DynamicModelEffects effects) implements BlockModelPart {
      public List<BakedQuad> getQuads(@Nullable Direction side) {
         return this.delegate.getQuads(side);
      }

      public boolean useAmbientOcclusion() {
         return this.effects.ambientOcclusion();
      }

      public Sprite particleSprite() {
         return this.delegate.particleSprite();
      }
   }
}
