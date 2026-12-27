package io.github.trysac.archunit_rules_pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

/** Tests of the pack, the report and its text and JSON output. */
class ReportTest {

  private static final String MIXED = "io.github.trysac.archunit_rules_pack.fixtures.layers.mixed";

  private static JavaClasses mixed() {
    return new ClassFileImporter().importPackages(MIXED);
  }

  private static RulePack mixedPack() {
    LayerConfig config =
        new LayerConfig(MIXED + ".web", MIXED + ".service", MIXED + ".persistence");
    return LayeredRules.of(config).and(CommonRules.noFieldInjection());
  }

  private static ViolationReport single(String message) {
    return new ViolationReport(List.of(new ViolationReport.Violation("r.id", "d", message)));
  }

  @Test
  void packChecksEveryRuleWithoutStoppingAtTheFirstFailure() {
    ViolationReport report = mixedPack().check(mixed());
    assertEquals(3, report.violations().size());
    Map<String, Integer> counts = report.countsByRule();
    assertEquals(2, counts.size());
    assertEquals(2, counts.get("common.no-field-injection"));
    assertEquals(1, counts.get("layers.web-persistence"));
    assertFalse(report.isClean());
  }

  @Test
  void assertCleanThrowsWithTheSummary() {
    ViolationReport report = mixedPack().check(mixed());
    AssertionError error = assertThrows(AssertionError.class, report::assertClean);
    assertTrue(error.getMessage().startsWith("3 architecture violations in 2 rules"));
  }

  @Test
  void textGroupsByRuleIdInAlphabeticalOrderWithCounts() {
    String text = mixedPack().check(mixed()).toText();
    assertTrue(text.startsWith("3 architecture violations in 2 rules\n"));
    int injection = text.indexOf("common.no-field-injection (2): ");
    int layers = text.indexOf("layers.web-persistence (1): ");
    assertTrue(injection > 0);
    assertTrue(layers > injection);
    assertTrue(text.contains("\n  - field "));
  }

  @Test
  void textUsesSingularForOneViolation() {
    RulePack pack = RulePack.of(mixedPack().rules().get(0));
    String text = pack.check(mixed()).toText();
    assertTrue(text.startsWith("1 architecture violation in 1 rule\n"));
  }

  @Test
  void jsonHasRuleDescriptionAndViolationsInThatOrder() {
    List<?> rules = (List<?>) MiniJson.parse(mixedPack().check(mixed()).toJson());
    assertEquals(2, rules.size());
    Map<?, ?> first = (Map<?, ?>) rules.get(0);
    List<Object> keys = new ArrayList<>(first.keySet());
    assertEquals(List.of("rule", "description", "violations"), keys);
    assertEquals("common.no-field-injection", first.get("rule"));
    assertEquals(2, ((List<?>) first.get("violations")).size());
    Map<?, ?> second = (Map<?, ?>) rules.get(1);
    assertEquals("layers.web-persistence", second.get("rule"));
    assertEquals("web must not depend on persistence", second.get("description"));
    assertEquals(1, ((List<?>) second.get("violations")).size());
  }

  @Test
  void cleanReportIsEmpty() {
    ViolationReport report = RulePack.of().check(mixed());
    assertTrue(report.isClean());
    assertTrue(report.countsByRule().isEmpty());
    assertEquals("no architecture violations", report.toText());
    assertEquals("[]", report.toJson());
    report.assertClean();
  }

  @Test
  void jsonEscapesSpecialCharacters() {
    String nasty = "q\"b\\n\nr\rt\t" + (char) 1 + "z";
    String json = single(nasty).toJson();
    assertTrue(json.contains("\\" + "u0001"));
    List<?> rules = (List<?>) MiniJson.parse(json);
    Map<?, ?> entry = (Map<?, ?>) rules.get(0);
    assertEquals(List.of(nasty), entry.get("violations"));
  }

  @Property
  void jsonRoundTrips(@ForAll @StringLength(max = 100) String message) {
    List<?> rules = (List<?>) MiniJson.parse(single(message).toJson());
    Map<?, ?> entry = (Map<?, ?>) rules.get(0);
    assertEquals("r.id", entry.get("rule"));
    assertEquals(List.of(message), entry.get("violations"));
  }

  @Test
  void longMessagesAreShortened() {
    ViolationReport report = single("x".repeat(500));
    String message = report.violations().get(0).message();
    assertEquals(300, message.length());
    assertTrue(message.endsWith("..."));
  }

  @Test
  void reportCollectionsAreImmutable() {
    ViolationReport report = mixedPack().check(mixed());
    ViolationReport.Violation violation = report.violations().get(0);
    Map<String, Integer> counts = report.countsByRule();
    List<ViolationReport.Violation> list = report.violations();
    assertThrows(UnsupportedOperationException.class, () -> list.add(violation));
    assertThrows(UnsupportedOperationException.class, () -> counts.put("x", 1));
  }

  @Test
  void packsCombineAndStayImmutable() {
    ArchitectureRule injection = CommonRules.noFieldInjection();
    RulePack one = RulePack.of(injection);
    RulePack two = one.and(RulePack.of(injection));
    RulePack three = two.and(injection);
    assertEquals(1, one.rules().size());
    assertEquals(2, two.rules().size());
    assertEquals(3, three.rules().size());
    List<ArchitectureRule> rules = one.rules();
    assertThrows(UnsupportedOperationException.class, () -> rules.add(injection));
  }

  @Test
  void packRejectsTooManyRules() {
    ArchitectureRule injection = CommonRules.noFieldInjection();
    RulePack full = RulePack.of(Collections.nCopies(1000, injection));
    assertEquals(1000, full.rules().size());
    ArchRulesException error = assertThrows(ArchRulesException.class, () -> full.and(injection));
    assertEquals("pack.too-large", error.code());
  }

  @Test
  void packRejectsNullClasses() {
    RulePack pack = mixedPack();
    assertThrows(NullPointerException.class, () -> pack.check(null));
  }

  /** Minimal JSON reader for arrays, objects and strings. */
  private static final class MiniJson {

    private final String text;
    private int position;

    private MiniJson(String text) {
      this.text = text;
    }

    static Object parse(String text) {
      MiniJson parser = new MiniJson(text);
      Object value = parser.value();
      assertEquals(text.length(), parser.position);
      return value;
    }

    private Object value() {
      char c = text.charAt(position);
      if (c == '[') {
        return list();
      }
      if (c == '{') {
        return object();
      }
      return string();
    }

    private List<Object> list() {
      List<Object> items = new ArrayList<>();
      position++;
      if (text.charAt(position) == ']') {
        position++;
        return items;
      }
      while (true) {
        items.add(value());
        char next = text.charAt(position++);
        if (next == ']') {
          return items;
        }
        assertEquals(',', next);
      }
    }

    private Map<String, Object> object() {
      Map<String, Object> entries = new LinkedHashMap<>();
      position++;
      while (true) {
        String key = string();
        assertEquals(':', text.charAt(position++));
        entries.put(key, value());
        char next = text.charAt(position++);
        if (next == '}') {
          return entries;
        }
        assertEquals(',', next);
      }
    }

    private String string() {
      assertEquals('"', text.charAt(position++));
      StringBuilder out = new StringBuilder();
      while (true) {
        char c = text.charAt(position++);
        if (c == '"') {
          return out.toString();
        }
        if (c == '\\') {
          out.append(unescape());
        } else {
          out.append(c);
        }
      }
    }

    private char unescape() {
      char c = text.charAt(position++);
      return switch (c) {
        case 'n' -> '\n';
        case 'r' -> '\r';
        case 't' -> '\t';
        case '"', '\\', '/' -> c;
        case 'u' -> unicode();
        default -> throw new AssertionError("bad escape " + c);
      };
    }

    private char unicode() {
      char value = (char) Integer.parseInt(text.substring(position, position + 4), 16);
      position += 4;
      return value;
    }
  }
}
