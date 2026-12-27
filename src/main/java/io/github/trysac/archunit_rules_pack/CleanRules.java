package io.github.trysac.archunit_rules_pack;

import java.util.Objects;

/** Rules for clean architecture: dependencies only point inwards. */
public final class CleanRules {

  private CleanRules() {}

  /**
   * Builds the rule that dependencies only point inwards through the four rings.
   *
   * @param config the packages of entities, usecases, adapters and frameworks
   * @return a pack with the rule {@code clean.inward-only}
   * @throws NullPointerException when {@code config} is null
   */
  public static RulePack of(CleanConfig config) {
    Objects.requireNonNull(config, "config");
    return RulePack.of(ArchitectureRule.inward("clean.inward-only", config.layersInwardFirst()));
  }
}
