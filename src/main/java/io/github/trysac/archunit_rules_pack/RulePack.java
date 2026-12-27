package io.github.trysac.archunit_rules_pack;

import com.tngtech.archunit.core.domain.JavaClasses;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** An ordered set of rules that are checked together. */
public final class RulePack {

  private static final int MAX_RULES = 1000;

  private final List<ArchitectureRule> rules;

  private RulePack(List<ArchitectureRule> rules) {
    this.rules = List.copyOf(rules);
  }

  /**
   * Creates a pack from rules.
   *
   * @param rules the rules, in the order they are checked
   * @return the pack
   * @throws ArchRulesException when there are more than 1000 rules
   */
  public static RulePack of(ArchitectureRule... rules) {
    return of(Arrays.asList(rules));
  }

  /**
   * Creates a pack from a list of rules.
   *
   * @param rules the rules, in the order they are checked
   * @return the pack
   * @throws ArchRulesException when there are more than 1000 rules
   */
  public static RulePack of(List<ArchitectureRule> rules) {
    Objects.requireNonNull(rules, "rules");
    if (rules.size() > MAX_RULES) {
      throw new ArchRulesException("pack.too-large", "a pack holds at most 1000 rules");
    }
    return new RulePack(rules);
  }

  /**
   * Returns a pack with the rules of this pack followed by the rules of another pack.
   *
   * @param other the pack to append
   * @return the combined pack
   */
  public RulePack and(RulePack other) {
    Objects.requireNonNull(other, "other");
    List<ArchitectureRule> merged = new ArrayList<>(rules);
    merged.addAll(other.rules);
    return of(merged);
  }

  /**
   * Returns a pack with the rules of this pack followed by one more rule.
   *
   * @param rule the rule to append
   * @return the combined pack
   */
  public RulePack and(ArchitectureRule rule) {
    Objects.requireNonNull(rule, "rule");
    List<ArchitectureRule> merged = new ArrayList<>(rules);
    merged.add(rule);
    return of(merged);
  }

  /**
   * Returns the rules of this pack.
   *
   * @return an immutable list of rules
   */
  public List<ArchitectureRule> rules() {
    return rules;
  }

  /**
   * Runs every rule and collects all violations; it does not stop at the first failing rule.
   *
   * @param classes the imported classes
   * @return the report with the violations of every rule
   * @throws EmptyLayerException when a configured package matches no class
   * @throws NullPointerException when {@code classes} is null
   */
  public ViolationReport check(JavaClasses classes) {
    Objects.requireNonNull(classes, "classes");
    List<ViolationReport.Violation> all = new ArrayList<>();
    for (ArchitectureRule rule : rules) {
      all.addAll(rule.check(classes).violations());
    }
    return new ViolationReport(all);
  }
}
