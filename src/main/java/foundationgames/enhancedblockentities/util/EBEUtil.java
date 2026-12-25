package foundationgames.enhancedblockentities.util;

import foundationgames.enhancedblockentities.platform.Platform;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DecoratedPotPattern;
import net.minecraft.block.DecoratedPotPatterns;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionf;

public enum EBEUtil {
   ;

   private static final Direction[] FACES = Arrays.copyOf(Direction.values(), 7);
   private static final Random dummy = Random.create();
   public static final DyeColor[] DEFAULTED_DYE_COLORS;
   public static final Direction[] HORIZONTAL_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
   public static final String DUMP_FOLDER_NAME = "enhanced_bes_dump";

   public static Direction faceFromIndex(int index) {
      return FACES[index];
   }

   public static RegistryKey<DecoratedPotPattern> potPatternFromSherd(Optional<Item> sherd) {
      return sherd.<RegistryKey<DecoratedPotPattern>>map(DecoratedPotPatterns::fromSherd).orElse(DecoratedPotPatterns.BLANK);
   }

   public static Collection<RegistryKey<DecoratedPotPattern>> potPatternKeys() {
      return Registries.DECORATED_POT_PATTERN.getKeys();
   }

   public static int angle(Direction dir) {
      int h = dir.getHorizontalQuarterTurns();
      return h >= 0 ? h * 90 : 0;
   }

   public static void rotate(MatrixStack matrices, Quaternionf rotation) {
      matrices.multiply(rotation);
   }

   public static void renderBakedModel(
      VertexConsumerProvider vertexConsumers, BlockState state, MatrixStack matrices, BlockStateModel model, int light, int overlay
   ) {
      if (model != null) {
         VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayers.getEntityBlockLayer(state));

         for (BlockModelPart part : model.getParts(dummy)) {
            for (int i = 0; i <= 6; i++) {
               for (BakedQuad q : part.getQuads(faceFromIndex(i))) {
                  vertices.quad(matrices.peek(), q, 1.0F, 1.0F, 1.0F, 1.0F, light, overlay);
               }
            }
         }
      }
   }

   public static boolean isVanillaResourcePack(ResourcePack pack) {
      return pack instanceof DefaultResourcePack || "org.quiltmc.qsl.resource.loader.api.GroupResourcePack$Wrapped".equals(pack.getClass().getName());
   }

   public static Identifier id(String path) {
      return Identifier.of("ebe", path);
   }

   public static void dumpResources() throws IOException {
      Path path = Platform.getGameDir().resolve("enhanced_bes_dump");
      if (!Files.exists(path)) {
         Files.createDirectory(path);
      }

      ResourceUtil.dumpAllPacks(path);
   }

   static {
      DyeColor[] dColors = DyeColor.values();
      DEFAULTED_DYE_COLORS = new DyeColor[dColors.length + 1];
      System.arraycopy(dColors, 0, DEFAULTED_DYE_COLORS, 0, dColors.length);
   }
}
