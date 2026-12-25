package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import foundationgames.enhancedblockentities.client.render.entity.ChestBlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LidOpenable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChestBlockEntity.class})
public abstract class ChestBlockEntityMixin extends BlockEntity implements AppearanceStateHolder {
   @Unique
   private int enhanced_bes$modelState = 0;
   @Unique
   private int enhanced_bes$renderState = 0;

   private ChestBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Inject(
      method = {"clientTick"},
      at = {@At("TAIL")}
   )
   private static void enhanced_bes$listenForOpenClose(World world, BlockPos pos, BlockState state, ChestBlockEntity blockEntity, CallbackInfo ci) {
      LidOpenable lid = ChestBlockEntityRendererOverride.getLidAnimationHolder(blockEntity, 0.5F);
      int mState = lid.getAnimationProgress(0.5F) > 0.0F ? 1 : 0;
      if (EnhancedBlockEntityRegistry.BLOCKS.contains(state.getBlock())) {
         if (EnhancedBlockEntities.CONFIG.renderEnhancedChests && ((AppearanceStateHolder)blockEntity).getModelState() != mState) {
            ((AppearanceStateHolder)blockEntity).updateAppearanceState(mState, world, pos);
         }
      }
   }

   @Override
   public int getModelState() {
      return this.enhanced_bes$modelState;
   }

   @Override
   public void setModelState(int state) {
      this.enhanced_bes$modelState = state;
   }

   @Override
   public int getRenderState() {
      return this.enhanced_bes$renderState;
   }

   @Override
   public void setRenderState(int state) {
      this.enhanced_bes$renderState = state;
   }
}
