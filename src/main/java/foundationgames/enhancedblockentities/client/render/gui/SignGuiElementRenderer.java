package foundationgames.enhancedblockentities.client.render.gui;

import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.DiffuseLighting.Type;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import org.jetbrains.annotations.Nullable;

public class SignGuiElementRenderer extends SpecialGuiElementRenderer<SignGuiElementRenderer.State> {
   public static final int FULL_BRIGHT = 15728880;

   public SignGuiElementRenderer(Immediate bufferSource) {
      super(bufferSource);
   }

   public Class<SignGuiElementRenderer.State> getElementClass() {
      return SignGuiElementRenderer.State.class;
   }

   protected String getName() {
      return "ebe sign";
   }

   @Override
   protected void render(SignGuiElementRenderer.State state, MatrixStack matrices) {
      MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(Type.ITEMS_3D);
      matrices.scale(1.0F, -1.0F, 1.0F);
      float areaHeight = (state.y2() - state.y1()) / state.scale();
      matrices.translate(-0.5F, areaHeight * 0.5F - 0.5F + state.up(), 0.0F);
      EBEUtil.renderBakedModel(this.vertexConsumers, state.blockState(), matrices, state.model(), 15728880, OverlayTexture.DEFAULT_UV);
   }

   public record State(
      BlockStateModel model, BlockState blockState, float up, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRect scissorArea, ScreenRect bounds
   ) implements SpecialGuiElementRenderState {
      public State(BlockStateModel model, BlockState blockState, float up, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRect scissorArea) {
         this(model, blockState, up, x0, y0, x1, y1, scale, scissorArea, SpecialGuiElementRenderState.createBounds(x0, y0, x1, y1, scissorArea));
      }

      public int x1() {
         return this.x0;
      }

      public int y1() {
         return this.y0;
      }

      public int x2() {
         return this.x1;
      }

      public int y2() {
         return this.y1;
      }
   }
}
