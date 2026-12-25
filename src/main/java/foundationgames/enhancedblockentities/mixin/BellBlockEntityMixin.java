package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;

@Mixin({BellBlockEntity.class})
public class BellBlockEntityMixin extends BlockEntity implements AppearanceStateHolder {
   @Unique
   private int enhanced_bes$modelState = 0;
   @Unique
   private int enhanced_bes$renderState = 0;

   public BellBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @ModifyVariable(
      method = {"tick"},
      at = @At(
         value = "JUMP",
         opcode = 161,
         ordinal = 0,
         shift = Shift.BEFORE
      ),
      index = 3
   )
   private static BellBlockEntity enhanced_bes$listenForStopRinging(BellBlockEntity blockEntity) {
      int mState = blockEntity.ringTicks > 0 ? 1 : 0;
      if (EnhancedBlockEntities.CONFIG.renderEnhancedBells && ((AppearanceStateHolder)blockEntity).getModelState() != mState) {
         ((AppearanceStateHolder)blockEntity).updateAppearanceState(mState, blockEntity.getWorld(), blockEntity.getPos());
      }

      return blockEntity;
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
