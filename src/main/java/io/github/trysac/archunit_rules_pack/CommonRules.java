package io.github.trysac.archunit_rules_pack;

/** Rules that apply to any architecture: no package cycles and no field injection. */
public final class CommonRules {

  private CommonRules() {}

  /**
   * Builds the rule that the direct sub-packages of a root package are free of cycles.
   *
   * @param rootPackage the root package, for example {@code com.example..}
   * @return the rule {@code common.no-cycles}
   * @throws ArchRulesException when the package name is invalid
   */
  public static ArchitectureRule noCycles(String rootPackage) {
    return ArchitectureRule.acyclic("common.no-cycles", Layer.of(rootPackage, rootPackage));
  }

  /**
   * Builds the rule that no field is annotated with an annotation named Autowired or Inject.
   *
   * @return the rule {@code common.no-field-injection}; it matches by simple name, so it needs no
   *     framework on the class path
   */
  public static ArchitectureRule noFieldInjection() {
    return ArchitectureRule.noFieldInjection("common.no-field-injection");
  }

  /**
   * Builds a pack with both common rules.
   *
   * @param rootPackage the root package for the cycle rule
   * @return the pack
   * @throws ArchRulesException when the package name is invalid
   */
  public static RulePack of(String rootPackage) {
    return RulePack.of(noCycles(rootPackage), noFieldInjection());
  }
}
