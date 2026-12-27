package io.github.trysac.archunit_rules_pack;

import com.tngtech.archunit.core.domain.JavaClasses;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

/** A named architecture rule that evaluates imported classes and reports its violations. */
public final class ArchitectureRule {

  static final int MAX_VIOLATIONS = 1000;

  private final String id;
  private final String description;
  private final List<Layer> layers;
  private final Evaluator evaluator;

  ArchitectureRule(String id, String description, List<Layer> layers, Evaluator evaluator) {
    this.id = id;
    this.description = description;
    this.layers = List.copyOf(layers);
    this.evaluator = evaluator;
  }

  static ArchitectureRule forbid(String id, Layer from, Layer to, List<Layer> layers) {
    String description = from.name() + " must not depend on " + to.name();
    Evaluator evaluator = classes -> Checks.forbidden(classes, from, to);
    return new ArchitectureRule(id, description, layers, evaluator);
  }

  static ArchitectureRule inward(String id, List<Layer> layers) {
    Evaluator evaluator = classes -> Checks.inwardOnly(classes, layers);
    return new ArchitectureRule(id, "dependencies point inwards only", layers, evaluator);
  }

  static ArchitectureRule acyclic(String id, Layer root) {
    String description = "no cycles between sub-packages of " + root.base();
    Evaluator evaluator = classes -> Checks.cycles(classes, root);
    return new ArchitectureRule(id, description, List.of(root), evaluator);
  }

  static ArchitectureRule noFieldInjection(String id) {
    String description = "fields must not be injected by annotation";
    return new ArchitectureRule(id, description, List.of(), Checks::fieldInjection);
  }

  /**
   * Returns the stable id of this rule, for example {@code layers.web-persistence}.
   *
   * @return the rule id
   */
  public String id() {
    return id;
  }

  /**
   * Returns the human-readable description of this rule.
   *
   * @return the description
   */
  public String description() {
    return description;
  }

  /**
   * Checks the classes against this rule.
   *
   * @param classes the imported classes
   * @return the violations of this rule, empty when the classes comply
   * @throws EmptyLayerException when a package the rule needs matches no class
   * @throws NullPointerException when {@code classes} is null
   */
  public ViolationReport check(JavaClasses classes) {
    Objects.requireNonNull(classes, "classes");
    for (Layer layer : layers) {
      layer.requireNonEmpty(classes);
    }
    List<String> messages = new ArrayList<>(new TreeSet<>(evaluator.evaluate(classes)));
    List<ViolationReport.Violation> found = new ArrayList<>();
    for (String message : cap(messages, MAX_VIOLATIONS)) {
      found.add(new ViolationReport.Violation(id, description, message));
    }
    return new ViolationReport(found);
  }

  static List<String> cap(List<String> messages, int max) {
    if (messages.size() <= max) {
      return List.copyOf(messages);
    }
    List<String> kept = new ArrayList<>(messages.subList(0, max));
    kept.add("... and " + (messages.size() - max) + " more violations omitted");
    return List.copyOf(kept);
  }

  /** Computes the violation messages of a rule. */
  @FunctionalInterface
  interface Evaluator {
    List<String> evaluate(JavaClasses classes);
  }
}
