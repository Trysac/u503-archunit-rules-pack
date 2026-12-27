package io.github.trysac.archunit_rules_pack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Rules for a layered architecture with a web, a service and a persistence layer. */
public final class LayeredRules {

  private LayeredRules() {}

  /**
   * Builds the rules that keep the web, service and persistence layers in order.
   *
   * @param config the packages of the three layers
   * @return a pack with the four layer rules
   * @throws NullPointerException when {@code config} is null
   */
  public static RulePack of(LayerConfig config) {
    Objects.requireNonNull(config, "config");
    Layer web = config.webLayer();
    Layer service = config.serviceLayer();
    Layer persistence = config.persistenceLayer();
    List<Layer> all = List.of(web, service, persistence);
    List<ArchitectureRule> rules = new ArrayList<>();
    rules.add(ArchitectureRule.forbid("layers.web-persistence", web, persistence, all));
    rules.add(ArchitectureRule.forbid("layers.service-web", service, web, all));
    rules.add(ArchitectureRule.forbid("layers.persistence-web", persistence, web, all));
    rules.add(ArchitectureRule.forbid("layers.persistence-service", persistence, service, all));
    return RulePack.of(rules);
  }
}
