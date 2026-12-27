package io.github.trysac.archunit_rules_pack;

import java.util.List;

/** The packages of the four clean architecture rings checked by {@link CleanRules}. */
public final class CleanConfig {

  private final Layer entities;
  private final Layer usecases;
  private final Layer adapters;
  private final Layer frameworks;

  /**
   * Creates a configuration; each package also covers its sub-packages.
   *
   * @param entities the innermost ring, for example {@code com.example.entities}
   * @param usecases the use case ring
   * @param adapters the interface adapter ring
   * @param frameworks the outermost ring
   * @throws ArchRulesException when a package name is invalid
   */
  public CleanConfig(String entities, String usecases, String adapters, String frameworks) {
    this.entities = Layer.of("entities", entities);
    this.usecases = Layer.of("usecases", usecases);
    this.adapters = Layer.of("adapters", adapters);
    this.frameworks = Layer.of("frameworks", frameworks);
  }

  /**
   * Returns the package of the entities ring.
   *
   * @return the package name
   */
  public String entities() {
    return entities.text();
  }

  /**
   * Returns the package of the use cases ring.
   *
   * @return the package name
   */
  public String usecases() {
    return usecases.text();
  }

  /**
   * Returns the package of the adapters ring.
   *
   * @return the package name
   */
  public String adapters() {
    return adapters.text();
  }

  /**
   * Returns the package of the frameworks ring.
   *
   * @return the package name
   */
  public String frameworks() {
    return frameworks.text();
  }

  List<Layer> layersInwardFirst() {
    return List.of(entities, usecases, adapters, frameworks);
  }
}
