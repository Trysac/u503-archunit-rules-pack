package io.github.trysac.archunit_rules_pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests of configuration validation, errors and the graph algorithm. */
class ConfigTest {

  private static ArchRulesException invalid(String text) {
    return assertThrows(ArchRulesException.class, () -> Layer.of("web", text));
  }

  private static void edge(Map<String, Set<String>> graph, String from, String to) {
    graph.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
    graph.computeIfAbsent(to, key -> new TreeSet<>());
  }

  @Test
  void layerKeepsTheBaseOfThePackage() {
    assertEquals("com.example", Layer.of("root", "com.example..").base());
    assertEquals("com.example", Layer.of("root", "com.example").base());
    assertEquals("a_b.$c1", Layer.of("root", "a_b.$c1").base());
    assertEquals("a.b..", Layer.of("root", "a.b..").text());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  ", "a b", "a..b", ".a", "1abc", "com.example...", ".."})
  void layerRejectsInvalidPackages(String text) {
    ArchRulesException error = invalid(text);
    assertEquals("config.invalid", error.code());
    assertTrue(error.getMessage().startsWith("package of 'web'"));
  }

  @Test
  void layerRejectsTooLongPackagesAndKeepsMessagesShort() {
    assertEquals("config.invalid", invalid("a".repeat(501)).code());
    assertEquals("a".repeat(500), Layer.of("root", "a".repeat(500)).base());
    ArchRulesException error =
        assertThrows(ArchRulesException.class, () -> Layer.of("n".repeat(400), "a b"));
    assertEquals(200, error.getMessage().length());
  }

  @Test
  void layerMatchesItsPackageAndSubPackagesOnly() {
    Layer layer = Layer.of("x", "com.example..");
    assertTrue(layer.matches("com.example"));
    assertTrue(layer.matches("com.example.sub.deeper"));
    assertFalse(layer.matches("com.examples"));
    assertFalse(layer.matches("com.exampl"));
    assertFalse(layer.matches(""));
  }

  @Property
  void subPackagesMatchAndSiblingsDoNot(
      @ForAll @AlphaChars @StringLength(min = 1, max = 8) String s) {
    Layer layer = Layer.of("x", "com.example..");
    assertTrue(layer.matches("com.example." + s));
    assertFalse(layer.matches("com.example" + s));
  }

  @Test
  void layerConfigKeepsItsPackages() {
    LayerConfig config = new LayerConfig("a.web", "a.service", "a.persistence..");
    assertEquals("a.web", config.web());
    assertEquals("a.service", config.service());
    assertEquals("a.persistence..", config.persistence());
    assertThrows(ArchRulesException.class, () -> new LayerConfig("a.web", " ", "a.p"));
    assertThrows(ArchRulesException.class, () -> new LayerConfig(null, "a.s", "a.p"));
  }

  @Test
  void cleanConfigKeepsItsPackages() {
    CleanConfig config = new CleanConfig("a.e", "a.u", "a.a", "a.f..");
    assertEquals("a.e", config.entities());
    assertEquals("a.u", config.usecases());
    assertEquals("a.a", config.adapters());
    assertEquals("a.f..", config.frameworks());
    assertEquals(4, config.layersInwardFirst().size());
    assertEquals("entities", config.layersInwardFirst().get(0).name());
    assertThrows(ArchRulesException.class, () -> new CleanConfig("a.e", "a.u", "a.a", ""));
  }

  @Test
  void exceptionsCarryCodesAndShortMessages() {
    ArchRulesException error = new ArchRulesException("some.code", "x".repeat(250));
    assertEquals("some.code", error.code());
    assertEquals(200, error.getMessage().length());
    assertTrue(error.getMessage().endsWith("..."));
    assertEquals("x".repeat(200), new ArchRulesException("c", "x".repeat(200)).getMessage());
    EmptyLayerException empty = new EmptyLayerException("y".repeat(300));
    assertEquals(100, empty.layer().length());
    assertTrue(empty.getMessage().endsWith("' matches no classes"));
  }

  @Test
  void simpleNameHandlesPackagesAndNestedClasses() {
    assertEquals("C", Checks.simpleName("a.b.C"));
    assertEquals("D", Checks.simpleName("a.b.C$D"));
    assertEquals("C", Checks.simpleName("C"));
  }

  @Test
  void componentsFindEveryCycleGroup() {
    Map<String, Set<String>> graph = new TreeMap<>();
    edge(graph, "a", "b");
    edge(graph, "b", "a");
    edge(graph, "c", "a");
    edge(graph, "d", "e");
    edge(graph, "e", "f");
    edge(graph, "f", "d");
    edge(graph, "g", "g");
    List<List<String>> expected = List.of(List.of("a", "b"), List.of("d", "e", "f"));
    assertEquals(expected, Checks.components(graph));
  }

  @Property
  void componentsMatchTheTransitiveClosure(
      @ForAll @Size(max = 24) List<@IntRange(min = 0, max = 5) Integer> codes) {
    Map<String, Set<String>> graph = new TreeMap<>();
    boolean[][] reach = new boolean[6][6];
    for (int i = 0; i + 1 < codes.size(); i += 2) {
      int from = codes.get(i);
      int to = codes.get(i + 1);
      edge(graph, "n" + from, "n" + to);
      reach[from][to] = true;
    }
    for (int k = 0; k < 6; k++) {
      for (int i = 0; i < 6; i++) {
        for (int j = 0; j < 6; j++) {
          if (reach[i][k] && reach[k][j]) {
            reach[i][j] = true;
          }
        }
      }
    }
    Set<List<String>> expected = new HashSet<>();
    for (int i = 0; i < 6; i++) {
      List<String> group = new java.util.ArrayList<>();
      for (int j = 0; j < 6; j++) {
        boolean both = reach[i][j] && reach[j][i];
        if (graph.containsKey("n" + j) && (j == i || both)) {
          group.add("n" + j);
        }
      }
      if (graph.containsKey("n" + i) && group.size() > 1) {
        expected.add(group);
      }
    }
    assertEquals(expected, new HashSet<>(Checks.components(graph)));
  }
}
