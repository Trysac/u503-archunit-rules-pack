package io.github.trysac.archunit_rules_pack;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** The checks behind the rules; each returns sorted, de-duplicated violation messages. */
final class Checks {

  private static final Set<String> INJECTION_ANNOTATIONS = Set.of("Autowired", "Inject");

  private Checks() {}

  static List<String> forbidden(JavaClasses classes, Layer from, Layer to) {
    Set<String> found = new TreeSet<>();
    for (JavaClass origin : classes) {
      if (from.contains(origin)) {
        for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
          JavaClass target = dependency.getTargetClass();
          if (to.contains(target) && !origin.getName().equals(target.getName())) {
            found.add(describe(from, origin, to, target));
          }
        }
      }
    }
    return new ArrayList<>(found);
  }

  static List<String> inwardOnly(JavaClasses classes, List<Layer> layers) {
    Set<String> found = new TreeSet<>();
    for (JavaClass origin : classes) {
      int from = indexOf(layers, origin);
      if (from >= 0) {
        for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
          JavaClass target = dependency.getTargetClass();
          int to = indexOf(layers, target);
          if (to > from) {
            found.add(describe(layers.get(from), origin, layers.get(to), target));
          }
        }
      }
    }
    return new ArrayList<>(found);
  }

  static List<String> cycles(JavaClasses classes, Layer root) {
    Map<String, Set<String>> graph = new TreeMap<>();
    for (JavaClass origin : classes) {
      String from = slice(root, origin);
      if (!from.isEmpty()) {
        Set<String> edges = graph.computeIfAbsent(from, key -> new TreeSet<>());
        for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
          String to = slice(root, dependency.getTargetClass());
          if (!to.isEmpty() && !to.equals(from)) {
            edges.add(to);
          }
        }
      }
    }
    List<String> messages = new ArrayList<>();
    for (List<String> component : components(graph)) {
      messages.add("cycle between packages " + String.join(", ", component));
    }
    return messages;
  }

  static List<String> fieldInjection(JavaClasses classes) {
    Set<String> found = new TreeSet<>();
    for (JavaClass owner : classes) {
      for (JavaField field : owner.getFields()) {
        for (JavaAnnotation<JavaField> annotation : field.getAnnotations()) {
          String name = simpleName(annotation.getRawType().getName());
          if (INJECTION_ANNOTATIONS.contains(name)) {
            found.add("field " + field.getFullName() + " is annotated with @" + name);
          }
        }
      }
    }
    return new ArrayList<>(found);
  }

  /** Returns the groups of two or more nodes that reach each other, each group sorted. */
  static List<List<String>> components(Map<String, Set<String>> graph) {
    Map<String, Set<String>> reach = new TreeMap<>();
    for (String node : graph.keySet()) {
      reach.put(node, reachable(graph, node));
    }
    Set<String> assigned = new TreeSet<>();
    List<List<String>> result = new ArrayList<>();
    for (String node : reach.keySet()) {
      if (!assigned.contains(node)) {
        List<String> component = new ArrayList<>();
        for (String other : reach.keySet()) {
          if (other.equals(node) || mutual(reach, node, other)) {
            component.add(other);
          }
        }
        assigned.addAll(component);
        if (component.size() > 1) {
          result.add(component);
        }
      }
    }
    return result;
  }

  static String simpleName(String className) {
    int cut = Math.max(className.lastIndexOf('.'), className.lastIndexOf('$'));
    return className.substring(cut + 1);
  }

  private static boolean mutual(Map<String, Set<String>> reach, String first, String second) {
    return reach.get(first).contains(second) && reach.get(second).contains(first);
  }

  private static Set<String> reachable(Map<String, Set<String>> graph, String start) {
    Set<String> seen = new TreeSet<>();
    Deque<String> queue = new ArrayDeque<>(graph.getOrDefault(start, Set.of()));
    while (!queue.isEmpty()) {
      String next = queue.poll();
      if (seen.add(next)) {
        queue.addAll(graph.getOrDefault(next, Set.of()));
      }
    }
    return seen;
  }

  private static String slice(Layer root, JavaClass javaClass) {
    String packageName = javaClass.getPackageName();
    if (!root.matches(packageName) || packageName.equals(root.base())) {
      return "";
    }
    String rest = packageName.substring(root.base().length() + 1);
    int dot = rest.indexOf('.');
    String first = dot < 0 ? rest : rest.substring(0, dot);
    return root.base() + "." + first;
  }

  private static int indexOf(List<Layer> layers, JavaClass javaClass) {
    for (int i = 0; i < layers.size(); i++) {
      if (layers.get(i).contains(javaClass)) {
        return i;
      }
    }
    return -1;
  }

  private static String describe(Layer from, JavaClass origin, Layer to, JavaClass target) {
    String source = from.name() + " class " + origin.getName();
    return source + " depends on " + to.name() + " class " + target.getName();
  }
}
