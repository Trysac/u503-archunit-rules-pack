package io.github.trysac.archunit_rules_pack;

/** Raised when a configured package matches no class, so that a wrong name never passes. */
public final class EmptyLayerException extends ArchRulesException {

  private static final long serialVersionUID = 1L;
  private static final int MAX_NAME = 100;

  private final String layer;

  /**
   * Creates the error.
   *
   * @param layer the name of the layer that matches no classes
   */
  public EmptyLayerException(String layer) {
    super("layer.empty", "layer '" + abbreviate(layer, MAX_NAME) + "' matches no classes");
    this.layer = abbreviate(layer, MAX_NAME);
  }

  /**
   * Returns the name of the layer that matches no classes.
   *
   * @return the layer name
   */
  public String layer() {
    return layer;
  }
}
