package io.github.trysac.archunit_rules_pack;

/** Base class of every error raised by this library, with a stable machine-readable code. */
public class ArchRulesException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;
  private static final int MAX_MESSAGE = 200;

  private final String code;

  /**
   * Creates the error.
   *
   * @param code the stable machine-readable code, for example {@code config.invalid}
   * @param message the human-readable message, shortened to at most 200 characters
   */
  public ArchRulesException(String code, String message) {
    super(abbreviate(message, MAX_MESSAGE));
    this.code = code;
  }

  /**
   * Returns the stable machine-readable code of this error.
   *
   * @return the code
   */
  public String code() {
    return code;
  }

  static String abbreviate(String text, int max) {
    if (text.length() <= max) {
      return text;
    }
    return text.substring(0, max - 3) + "...";
  }
}
