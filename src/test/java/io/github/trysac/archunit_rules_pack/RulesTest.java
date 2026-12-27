package io.github.trysac.archunit_rules_pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of the layered, clean and common rules against the fixture packages. */
class RulesTest {

  private static final String FIXTURES = "io.github.trysac.archunit_rules_pack.fixtures";

  private static JavaClasses load(String scenario) {
    return new ClassFileImporter().importPackages(FIXTURES + "." + scenario);
  }

  private static LayerConfig layers(String scenario) {
    String base = FIXTURES + ".layers." + scenario;
    return new LayerConfig(base + ".web", base + ".service", base + ".persistence");
  }

  private static CleanConfig clean(String scenario) {
    return cleanWith(scenario, "usecases");
  }

  private static CleanConfig cleanWith(String scenario, String usecasesName) {
    String base = FIXTURES + ".clean." + scenario;
    String entities = base + ".entities";
    String usecases = base + "." + usecasesName;
    String adapters = base + ".adapters";
    String frameworks = base + ".frameworks";
    return new CleanConfig(entities, usecases, adapters, frameworks);
  }

  private static String verify(ArchitectureRule good, ArchitectureRule bad, String ok, String ko) {
    assertEquals(good.id(), bad.id());
    assertEquals(0, good.check(load(ok)).violations().size());
    ViolationReport report = bad.check(load(ko));
    assertTrue(report.violations().size() >= 1);
    for (ViolationReport.Violation violation : report.violations()) {
      assertEquals(bad.id(), violation.ruleId());
    }
    return good.id();
  }

  @Test
  void webUsingPersistenceGivesOneViolation() {
    ViolationReport report = LayeredRules.of(layers("mixed")).check(load("layers.mixed"));
    assertEquals(1, report.violations().size());
    ViolationReport.Violation violation = report.violations().get(0);
    assertEquals("layers.web-persistence", violation.ruleId());
    assertEquals("web must not depend on persistence", violation.description());
    assertTrue(violation.message().startsWith("web class "));
    assertTrue(violation.message().contains("MixedController"));
    assertTrue(violation.message().contains("persistence class "));
    assertTrue(violation.message().contains("MixedRepository"));
  }

  @Test
  void everyLayeredRuleReportsItsOwnViolation() {
    ViolationReport report = LayeredRules.of(layers("bad")).check(load("layers.bad"));
    Map<String, Integer> counts = report.countsByRule();
    assertEquals(4, counts.size());
    assertEquals(1, counts.get("layers.persistence-service"));
    assertEquals(1, counts.get("layers.persistence-web"));
    assertEquals(1, counts.get("layers.service-web"));
    assertEquals(1, counts.get("layers.web-persistence"));
  }

  @Test
  void compliantLayersGiveNoViolation() {
    ViolationReport report = LayeredRules.of(layers("good")).check(load("layers.good"));
    assertTrue(report.isClean());
  }

  @Test
  void entityUsingAnAdapterBreaksTheInwardOnlyRule() {
    ViolationReport report = CleanRules.of(clean("bad")).check(load("clean.bad"));
    assertEquals(1, report.violations().size());
    ViolationReport.Violation violation = report.violations().get(0);
    assertEquals("clean.inward-only", violation.ruleId());
    assertTrue(violation.message().startsWith("entities class "));
    assertTrue(violation.message().contains("depends on adapters class "));
    assertTrue(CleanRules.of(clean("good")).check(load("clean.good")).isClean());
  }

  @Test
  void cycleReportNamesBothPackages() {
    String root = FIXTURES + ".clean.bad..";
    ViolationReport report = CommonRules.noCycles(root).check(load("clean.bad"));
    assertEquals(1, report.violations().size());
    ViolationReport.Violation violation = report.violations().get(0);
    assertEquals("common.no-cycles", violation.ruleId());
    assertTrue(violation.message().contains(FIXTURES + ".clean.bad.entities"));
    assertTrue(violation.message().contains(FIXTURES + ".clean.bad.adapters"));
  }

  @Test
  void rootPackageThatMatchesNothingIsRejected() {
    ArchitectureRule rule = CommonRules.noCycles("com.example..");
    JavaClasses classes = load("layers.good");
    EmptyLayerException ex = assertThrows(EmptyLayerException.class, () -> rule.check(classes));
    assertEquals("layer 'com.example..' matches no classes", ex.getMessage());
  }

  @Test
  void fieldInjectionIsFoundBySimpleName() {
    ViolationReport report = CommonRules.noFieldInjection().check(load("layers.mixed"));
    assertEquals(2, report.violations().size());
    String first = report.violations().get(0).message();
    String second = report.violations().get(1).message();
    assertTrue(first.endsWith("MixedService.first is annotated with @Autowired"));
    assertTrue(second.endsWith("MixedService.second is annotated with @Inject"));
    assertEquals("common.no-field-injection", report.violations().get(0).ruleId());
    assertTrue(CommonRules.noFieldInjection().check(load("layers.good")).isClean());
  }

  @Test
  void aPackageThatMatchesNoClassGivesAnEmptyLayerException() {
    String good = FIXTURES + ".layers.good";
    String missing = FIXTURES + ".layers.nothing";
    LayerConfig config = new LayerConfig(good + ".web", missing, good + ".persistence");
    RulePack pack = LayeredRules.of(config);
    JavaClasses classes = load("layers.good");
    EmptyLayerException ex = assertThrows(EmptyLayerException.class, () -> pack.check(classes));
    assertEquals("layer 'service' matches no classes", ex.getMessage());
    assertEquals("layer.empty", ex.code());
    assertEquals("service", ex.layer());
  }

  @Test
  void aCleanRingThatMatchesNoClassIsRejected() {
    RulePack pack = CleanRules.of(cleanWith("good", "nothing"));
    JavaClasses classes = load("clean.good");
    EmptyLayerException ex = assertThrows(EmptyLayerException.class, () -> pack.check(classes));
    assertEquals("layer 'usecases' matches no classes", ex.getMessage());
  }

  @Test
  @DisplayName("each rule has a compliant and a violating package")
  void eachRuleHasACompliantAndAViolatingPackage() {
    Set<String> covered = new TreeSet<>();
    List<ArchitectureRule> good = new ArrayList<>(LayeredRules.of(layers("good")).rules());
    List<ArchitectureRule> bad = new ArrayList<>(LayeredRules.of(layers("bad")).rules());
    for (int i = 0; i < good.size(); i++) {
      covered.add(verify(good.get(i), bad.get(i), "layers.good", "layers.bad"));
    }
    ArchitectureRule goodClean = CleanRules.of(clean("good")).rules().get(0);
    ArchitectureRule badClean = CleanRules.of(clean("bad")).rules().get(0);
    covered.add(verify(goodClean, badClean, "clean.good", "clean.bad"));
    ArchitectureRule goodCycles = CommonRules.noCycles(FIXTURES + ".layers.good");
    ArchitectureRule badCycles = CommonRules.noCycles(FIXTURES + ".clean.bad");
    covered.add(verify(goodCycles, badCycles, "layers.good", "clean.bad"));
    ArchitectureRule injection = CommonRules.noFieldInjection();
    covered.add(verify(injection, injection, "layers.good", "layers.mixed"));
    assertEquals(7, covered.size());
    assertTrue(covered.contains("layers.web-persistence"));
    assertTrue(covered.contains("layers.service-web"));
    assertTrue(covered.contains("layers.persistence-web"));
    assertTrue(covered.contains("layers.persistence-service"));
    assertTrue(covered.contains("clean.inward-only"));
    assertTrue(covered.contains("common.no-cycles"));
    assertTrue(covered.contains("common.no-field-injection"));
  }

  @Test
  void commonPackHoldsBothRules() {
    RulePack pack = CommonRules.of(FIXTURES + ".layers.good");
    assertEquals(2, pack.rules().size());
    assertEquals("common.no-cycles", pack.rules().get(0).id());
    assertEquals(
        "no cycles between sub-packages of " + FIXTURES + ".layers.good",
        pack.rules().get(0).description());
    assertTrue(pack.check(load("layers.good")).isClean());
  }

  @Test
  void rulesRejectNullInput() {
    assertThrows(NullPointerException.class, () -> LayeredRules.of(null));
    assertThrows(NullPointerException.class, () -> CleanRules.of(null));
    ArchitectureRule rule = CommonRules.noFieldInjection();
    assertThrows(NullPointerException.class, () -> rule.check(null));
  }

  @Test
  void violationsAreCappedWithAnOmissionNote() {
    List<String> messages = List.of("a", "b", "c");
    assertEquals(
        List.of("a", "b", "... and 1 more violations omitted"), ArchitectureRule.cap(messages, 2));
    assertEquals(messages, ArchitectureRule.cap(messages, 3));
  }

  @Test
  void readmeExampleRuns() throws IOException {
    String readme = Files.readString(Path.of("README.md"));
    assertTrue(readme.contains("new ClassFileImporter().importPackages(\"com.example\")"));
    assertTrue(readme.contains("new LayerConfig(\"com.example.web\", \"com.example.service\""));
    assertTrue(readme.contains("LayeredRules.of(config).and(CommonRules.noFieldInjection())"));
    assertTrue(readme.contains("report.assertClean();"));
    RulePack pack = LayeredRules.of(layers("good")).and(CommonRules.noFieldInjection());
    ViolationReport report = pack.check(load("layers.good"));
    assertEquals("no architecture violations", report.toText());
    report.assertClean();
  }
}
