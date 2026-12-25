package foundationgames.enhancedblockentities.util;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.World;

public enum WorldUtil {
   EVENT_LISTENER;

   public static final Map<ChunkSectionPos, ExecutableRunnableHashSet> CHUNK_UPDATE_TASKS = new ConcurrentHashMap<>();
   private static final Map<RegistryKey<World>, Long2ObjectMap<ExecutableRunnableHashSet>> TIMED_TASKS = new ConcurrentHashMap<>();

   public static void rebuildChunk(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      MinecraftClient.getInstance().worldRenderer.updateBlock(world, pos, state, state, 8);
   }

   public static void rebuildChunkAndThen(World world, BlockPos pos, Runnable action) {
      CHUNK_UPDATE_TASKS.computeIfAbsent(ChunkSectionPos.from(pos), k -> new ExecutableRunnableHashSet()).add(action);
      rebuildChunk(world, pos);
   }

   public static void scheduleTimed(World world, long time, Runnable action) {
      ((ExecutableRunnableHashSet)TIMED_TASKS.computeIfAbsent(world.getRegistryKey(), k -> new Long2ObjectOpenHashMap())
            .computeIfAbsent(time, k -> new ExecutableRunnableHashSet()))
         .add(action);
   }

   public void onEndTick(ClientWorld world) {
      RegistryKey<World> key = world.getRegistryKey();
      if (TIMED_TASKS.containsKey(key)) {
         TIMED_TASKS.get(key).long2ObjectEntrySet().removeIf(entry -> {
            if (world.getTime() >= entry.getLongKey()) {
               ((ExecutableRunnableHashSet)entry.getValue()).run();
               return true;
            } else {
               return false;
            }
         });
      }
   }
}
