package foundationgames.enhancedblockentities.client.resource.template;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TemplateProvider {
   private final TemplateLoader loader;
   private final TemplateDefinitions.Impl definitions = new TemplateDefinitions.Impl();

   public TemplateProvider(TemplateLoader loader) {
      this.loader = loader;
   }

   public String load(String templatePath, Consumer<TemplateDefinitions> definitions) throws IOException {
      this.definitions.push();
      definitions.accept(this.definitions);

      try {
         HashMap<String, String> substitutions = new HashMap<>();

         for (Entry<String, TemplateProvider.TemplateApplyingFunction> entry : this.definitions) {
            substitutions.put(entry.getKey(), entry.getValue().getAndApplyTemplate(this));
         }

         String templateRaw = this.loader.getOrLoadRaw(templatePath);
         Matcher matcher = Pattern.compile("!\\[(" + String.join("|", substitutions.keySet()) + ")]").matcher(templateRaw);
         StringBuilder result = new StringBuilder();

         while (matcher.find()) {
            matcher.appendReplacement(result, substitutions.get(matcher.group(1)));
         }

         matcher.appendTail(result);
         this.definitions.pop();
         return result.toString();
      } catch (IOException var7) {
         this.definitions.pop();
         throw var7;
      }
   }

   @FunctionalInterface
   public interface TemplateApplyingFunction {
      String getAndApplyTemplate(TemplateProvider var1) throws IOException;
   }
}
