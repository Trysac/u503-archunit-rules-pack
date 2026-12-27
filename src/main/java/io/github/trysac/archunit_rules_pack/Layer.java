package io.github.trysac.archunit_rules_pack;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import java.util.regex.Pattern;

/** A named group of classes selected by a package name and its sub-packages. */
record Layer(String name, String text) {

  private static final int MAX_LENGTH = 500;
  private static final String IDENTIFIER = "[\\p{L}_$][\\p{L}\\p{N}_$]*";
  private static final String PACKAGE = IDENTIFIER + "(\\." + IDENTIFIER + ")*(\\.\\.)?";
  private static final Pattern SYNTAX = Pattern.compile(PACKAGE);

  static Layer of(String name, String text) {
    if (text == null || text.isBlank() || text.length() > MAX_LENGTH) {
      String message = "package of '" + name + "' must have 1 to 500 characters";
      throw new ArchRulesException("config.invalid", message);
    }
    if (!SYNTAX.matcher(text).matches()) {
      String message = "package of '" + name + "' is not a valid package name";
      throw new ArchRulesException("config.invalid", message);
    }
    return new Layer(name, text);
  }

  String base() {
    return text.endsWith("..") ? text.substring(0, text.length() - 2) : text;
  }

  boolean matches(String packageName) {
    String base = base();
    return packageName.equals(base) || packageName.startsWith(base + ".");
  }

  boolean contains(JavaClass javaClass) {
    return matches(javaClass.getPackageName());
  }

  void requireNonEmpty(JavaClasses classes) {
    for (JavaClass javaClass : classes) {
      if (contains(javaClass)) {
        return;
      }
    }
    throw new EmptyLayerException(name);
  }
}
