package io.github.trysac.archunit_rules_pack;

/** The packages of the web, service and persistence layers checked by {@link LayeredRules}. */
public final class LayerConfig {

  private final Layer web;
  private final Layer service;
  private final Layer persistence;

  /**
   * Creates a configuration; each package also covers its sub-packages.
   *
   * @param web the package of the web layer, for example {@code com.example.web}
   * @param service the package of the service layer
   * @param persistence the package of the persistence layer
   * @throws ArchRulesException when a package name is invalid
   */
  public LayerConfig(String web, String service, String persistence) {
    this.web = Layer.of("web", web);
    this.service = Layer.of("service", service);
    this.persistence = Layer.of("persistence", persistence);
  }

  /**
   * Returns the package of the web layer.
   *
   * @return the package name
   */
  public String web() {
    return web.text();
  }

  /**
   * Returns the package of the service layer.
   *
   * @return the package name
   */
  public String service() {
    return service.text();
  }

  /**
   * Returns the package of the persistence layer.
   *
   * @return the package name
   */
  public String persistence() {
    return persistence.text();
  }

  Layer webLayer() {
    return web;
  }

  Layer serviceLayer() {
    return service;
  }

  Layer persistenceLayer() {
    return persistence;
  }
}
