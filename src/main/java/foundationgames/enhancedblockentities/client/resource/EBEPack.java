package foundationgames.enhancedblockentities.client.resource;

import foundationgames.enhancedblockentities.client.resource.template.TemplateLoader;
import foundationgames.enhancedblockentities.client.resource.template.TemplateProvider;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.client.texture.atlas.AtlasSource;
import net.minecraft.client.texture.atlas.DirectoryAtlasSource;
import net.minecraft.client.texture.atlas.SingleAtlasSource;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ResourcePack.ResultConsumer;
import net.minecraft.resource.metadata.PackResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public class EBEPack implements ResourcePack {
   public static final Identifier BLOCK_ATLAS = Identifier.of("blocks");
   private final Map<Identifier, AtlasResourceBuilder> atlases = new HashMap<>();
   private final Map<Identifier, InputSupplier<InputStream>> resources = new HashMap<>();
   private final Set<String> namespaces = new HashSet<>();
   private final TemplateLoader templates;
   private final PackResourceMetadata packMeta;
   private final ResourcePackInfo packInfo;

   public EBEPack(Identifier id, TemplateLoader templates) {
      this.templates = templates;
      this.packMeta = new PackResourceMetadata(
         Text.literal("Enhanced Block Entities Resources"), SharedConstants.getGameVersion().packVersion(ResourceType.CLIENT_RESOURCES), Optional.empty()
      );
      this.packInfo = new ResourcePackInfo(id.toString(), Text.literal(id.toString()), ResourcePackSource.BUILTIN, Optional.empty());
   }

   public void addAtlasSprite(Identifier atlas, AtlasSource source) {
      AtlasResourceBuilder resource = this.atlases.computeIfAbsent(atlas, id -> new AtlasResourceBuilder());
      resource.put(source);
      this.addResource(Identifier.of(atlas.getNamespace(), "atlases/" + atlas.getPath() + ".json"), resource::toBytes);
   }

   public void addSingleBlockSprite(Identifier path) {
      this.addAtlasSprite(BLOCK_ATLAS, new SingleAtlasSource(path, Optional.empty()));
   }

   public void addDirBlockSprites(String dir, String prefix) {
      this.addAtlasSprite(BLOCK_ATLAS, new DirectoryAtlasSource(dir, prefix));
   }

   public void addResource(Identifier id, InputSupplier<byte[]> resource) {
      this.namespaces.add(id.getNamespace());
      this.resources.put(id, new EBEPack.LazyBufferedResource(resource));
   }

   public void addResource(Identifier id, byte[] resource) {
      this.namespaces.add(id.getNamespace());
      this.resources.put(id, () -> new ByteArrayInputStream(resource));
   }

   public void addPlainTextResource(Identifier id, String plainText) {
      this.addResource(id, plainText.getBytes(StandardCharsets.UTF_8));
   }

   public void addTemplateResource(Identifier id, TemplateProvider.TemplateApplyingFunction template) {
      this.addResource(id, () -> template.getAndApplyTemplate(new TemplateProvider(this.templates)).getBytes(StandardCharsets.UTF_8));
   }

   public void addTemplateResource(Identifier id, String templatePath) {
      this.addTemplateResource(id, t -> t.load(templatePath, d -> {}));
   }

   @Nullable
   public InputSupplier<InputStream> openRoot(String... segments) {
      return null;
   }

   @Nullable
   public InputSupplier<InputStream> open(ResourceType type, Identifier id) {
      return type != ResourceType.CLIENT_RESOURCES ? null : this.resources.get(id);
   }

   public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer) {
      if (type == ResourceType.CLIENT_RESOURCES) {
         for (Entry<Identifier, InputSupplier<InputStream>> entry : this.resources.entrySet()) {
            Identifier id = entry.getKey();
            if (id.getNamespace().startsWith(namespace) && id.getPath().startsWith(prefix)) {
               consumer.accept(id, entry.getValue());
            }
         }
      }
   }

   public Set<String> getNamespaces(ResourceType type) {
      return type != ResourceType.CLIENT_RESOURCES ? Set.of() : this.namespaces;
   }

   @Nullable
   public <T> T parseMetadata(ResourceMetadataSerializer<T> metadataSerializer) {
      return (T)ResourceMetadataMap.of(PackResourceMetadata.SERIALIZER, this.packMeta).get(metadataSerializer);
   }

   public ResourcePackInfo getInfo() {
      return this.packInfo;
   }

   public void close() {
   }

   public void dump(Path dir) throws IOException {
      dir = dir.resolve("assets");

      for (Entry<Identifier, InputSupplier<InputStream>> entry : this.resources.entrySet()) {
         Identifier id = entry.getKey();
         Path file = dir.resolve(id.getNamespace()).resolve(id.getPath());
         Files.createDirectories(file.getParent());

         try (OutputStream out = Files.newOutputStream(file)) {
            InputStream in = (InputStream)entry.getValue().get();

            int i;
            while ((i = in.read()) >= 0) {
               out.write(i);
            }
         }
      }
   }

   public static class LazyBufferedResource implements InputSupplier<InputStream> {
      private final InputSupplier<byte[]> backing;
      private byte[] buffer = null;

      public LazyBufferedResource(InputSupplier<byte[]> backing) {
         this.backing = backing;
      }

      public InputStream get() throws IOException {
         if (this.buffer == null) {
            this.buffer = (byte[])this.backing.get();
         }

         return new ByteArrayInputStream(this.buffer);
      }
   }

   public static class PropertyBuilder {
      private Properties properties = new Properties();

      private PropertyBuilder() {
      }

      public EBEPack.PropertyBuilder def(String k, String v) {
         if (this.properties != null) {
            this.properties.setProperty(k, v);
         }

         return this;
      }

      private Properties build() {
         Properties properties = this.properties;
         this.properties = null;
         return properties;
      }
   }
}
