package foundationgames.enhancedblockentities.client.resource.template;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import org.jetbrains.annotations.NotNull;

public interface TemplateDefinitions {
   default TemplateDefinitions def(String k, Object v) {
      return this.def(k, templates -> String.valueOf(v));
   }

   TemplateDefinitions def(String var1, TemplateProvider.TemplateApplyingFunction var2);

   public static class Impl implements TemplateDefinitions, Iterable<Entry<String, TemplateProvider.TemplateApplyingFunction>> {
      private final Deque<HashMap<String, TemplateProvider.TemplateApplyingFunction>> stack = new ArrayDeque<>();

      public void push() {
         this.stack.addLast(new HashMap<>());
      }

      public void pop() {
         this.stack.removeLast();
      }

      public TemplateDefinitions def(String k, String v) {
         return this.def(k, templates -> v);
      }

      @Override
      public TemplateDefinitions def(String k, TemplateProvider.TemplateApplyingFunction v) {
         this.stack.getLast().put(k, v);
         return this;
      }

      @NotNull
      @Override
      public Iterator<Entry<String, TemplateProvider.TemplateApplyingFunction>> iterator() {
         return this.stack.getLast().entrySet().iterator();
      }
   }
}
