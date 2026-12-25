package foundationgames.enhancedblockentities.client.model.misc;

import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.model.ModelSelector;
import foundationgames.enhancedblockentities.util.EBEUtil;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.DecoratedPotPattern;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.Sherds;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

public class DecoratedPotModelSelector extends ModelSelector {
   public static final int BUILTIN_MODEL_COUNT = 2;
   public static final int IDX_EMPTY = 0;
   public static final int IDX_BASE_POT = 1;
   private final List<RegistryKey<DecoratedPotPattern>> potteryPatterns = new ArrayList<>(EBEUtil.potPatternKeys());

   public DecoratedPotModelSelector() {
      super(5);
   }

   public Identifier[] createModelIDs() {
      ModelIdentifiers.refreshPotteryPatterns();
      Identifier[] ids = new Identifier[2 + this.potteryPatterns.size() * 4];
      ids[0] = ModelIdentifiers.DECORATED_POT_SHAKING;
      ids[1] = ModelIdentifiers.DECORATED_POT_BASE;
      int idIndex = 2;

      for (int dirIndex = 0; dirIndex < 4; dirIndex++) {
         for (RegistryKey<DecoratedPotPattern> pattern : this.potteryPatterns) {
            ids[idIndex] = ModelIdentifiers.POTTERY_PATTERNS.get(pattern)[dirIndex];
            idIndex++;
         }
      }

      return ids;
   }

   @Override
   public void writeModelIndices(BlockRenderView view, BlockState state, BlockPos pos, Supplier<Random> rand, int[] indices) {
      int patternCount = this.potteryPatterns.size();
      indices[0] = 1;
      if (view.getBlockEntity(pos) instanceof DecoratedPotBlockEntity pot) {
         if (pot instanceof AppearanceStateHolder ms && ms.getModelState() > 0) {
            Arrays.fill(indices, 0);
         } else {
            Sherds sherds = pot.getSherds();
            indices[1] = 2 + this.patternIndex(EBEUtil.potPatternFromSherd(sherds.back()), patternCount);
            indices[2] = 2 + this.patternIndex(EBEUtil.potPatternFromSherd(sherds.left()), patternCount) + patternCount;
            indices[3] = 2 + this.patternIndex(EBEUtil.potPatternFromSherd(sherds.right()), patternCount) + patternCount * 2;
            indices[4] = 2 + this.patternIndex(EBEUtil.potPatternFromSherd(sherds.front()), patternCount) + patternCount * 3;
         }
      } else {
         for (int i = 0; i < 4; i++) {
            indices[1 + i] = 2 + patternCount * i;
         }
      }
   }

   private int patternIndex(RegistryKey<DecoratedPotPattern> patternKey, int max) {
      return MathHelper.clamp(this.potteryPatterns.indexOf(patternKey), 0, max - 1);
   }
}
