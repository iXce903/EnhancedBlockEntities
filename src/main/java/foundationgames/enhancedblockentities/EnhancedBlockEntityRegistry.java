package foundationgames.enhancedblockentities;

import foundationgames.enhancedblockentities.client.render.BlockEntityRenderCondition;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;

public final class EnhancedBlockEntityRegistry {
   public static final Map<BlockEntityType<?>, EnhancedBlockEntityRegistry.Entry> ENTITIES = new HashMap<>();
   public static final Set<Block> BLOCKS = new HashSet<>();

   private EnhancedBlockEntityRegistry() {
   }

   public static void register(Block block, BlockEntityType<?> type, BlockEntityRenderCondition condition, BlockEntityRendererOverride renderer) {
      ENTITIES.put(type, new EnhancedBlockEntityRegistry.Entry(condition, renderer));
      BLOCKS.add(block);
   }

   public static void clear() {
      ENTITIES.clear();
      BLOCKS.clear();
   }

   public record Entry(BlockEntityRenderCondition condition, BlockEntityRendererOverride renderer) {
   }
}
