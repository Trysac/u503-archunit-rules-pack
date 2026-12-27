package io.github.trysac.archunit_rules_pack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** The violations found by a rule check, reported as text, as JSON or as an assertion. */
public final class ViolationReport {

  private static final int MAX_MESSAGE = 300;

  private final List<Violation> violations;

  ViolationReport(List<Violation> violations) {
    List<Violation> sorted = new ArrayList<>(violations);
    sorted.sort(Comparator.comparing(Violation::ruleId).thenComparing(Violation::message));
    this.violations = List.copyOf(sorted);
  }

  /**
   * Returns every violation, sorted by rule id and message.
   *
   * @return an immutable list of violations
   */
  public List<Violation> violations() {
    return violations;
  }

  /**
   * Tells whether no rule was violated.
   *
   * @return true when there are no violations
   */
  public boolean isClean() {
    return violations.isEmpty();
  }

  /**
   * Counts the violations of each violated rule.
   *
   * @return an immutable map from rule id to count, in alphabetical order of the ids
   */
  public Map<String, Integer> countsByRule() {
    Map<String, Integer> counts = new TreeMap<>();
    for (Map.Entry<String, List<Violation>> entry : grouped().entrySet()) {
      counts.put(entry.getKey(), entry.getValue().size());
    }
    return Collections.unmodifiableMap(counts);
  }

  /**
   * Renders the report as text, grouped by rule id in alphabetical order with the count of each.
   *
   * @return the text, starting with a summary line
   */
  public String toText() {
    if (violations.isEmpty()) {
      return "no architecture violations";
    }
    StringBuilder out = new StringBuilder(summary());
    for (Map.Entry<String, List<Violation>> entry : grouped().entrySet()) {
      List<Violation> group = entry.getValue();
      out.append('\n').append(entry.getKey()).append(" (").append(group.size()).append(')');
      out.append(": ").append(group.get(0).description());
      for (Violation violation : group) {
        out.append("\n  - ").append(violation.message());
      }
    }
    return out.toString();
  }

  /**
   * Renders the report as a JSON array with one object per violated rule.
   *
   * @return JSON whose objects have the keys {@code rule}, {@code description}, {@code violations}
   */
  public String toJson() {
    StringBuilder out = new StringBuilder("[");
    boolean firstRule = true;
    for (Map.Entry<String, List<Violation>> entry : grouped().entrySet()) {
      if (!firstRule) {
        out.append(',');
      }
      firstRule = false;
      List<Violation> group = entry.getValue();
      out.append("{\"rule\":");
      appendString(out, entry.getKey());
      out.append(",\"description\":");
      appendString(out, group.get(0).description());
      out.append(",\"violations\":[");
      for (int i = 0; i < group.size(); i++) {
        if (i > 0) {
          out.append(',');
        }
        appendString(out, group.get(i).message());
      }
      out.append("]}");
    }
    return out.append(']').toString();
  }

  /**
   * Fails when there is any violation.
   *
   * @throws AssertionError with the text report, starting with the summary line
   */
  public void assertClean() {
    if (!violations.isEmpty()) {
      throw new AssertionError(toText());
    }
  }

  private Map<String, List<Violation>> grouped() {
    Map<String, List<Violation>> groups = new TreeMap<>();
    for (Violation violation : violations) {
      groups.computeIfAbsent(violation.ruleId(), key -> new ArrayList<>()).add(violation);
    }
    return groups;
  }

  private String summary() {
    int total = violations.size();
    int rules = grouped().size();
    String violationWord = plural(total, "violation");
    String ruleWord = plural(rules, "rule");
    return total + " architecture " + violationWord + " in " + rules + " " + ruleWord;
  }

  private static String plural(int count, String noun) {
    return count == 1 ? noun : noun + "s";
  }

  private static void appendString(StringBuilder out, String text) {
    out.append('"');
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      switch (c) {
        case '"' -> out.append("\\\"");
        case '\\' -> out.append("\\\\");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        default -> {
          if (c < 0x20) {
            out.append('\\').append('u').append(String.format("%04x", (int) c));
          } else {
            out.append(c);
          }
        }
      }
    }
    out.append('"');
  }

  /** One violation of one rule. */
  public static final class Violation {

    private final String ruleId;
    private final String description;
    private final String message;

    Violation(String ruleId, String description, String message) {
      this.ruleId = ruleId;
      this.description = description;
      this.message = ArchRulesException.abbreviate(message, MAX_MESSAGE);
    }

    /**
     * Returns the id of the violated rule.
     *
     * @return the rule id
     */
    public String ruleId() {
      return ruleId;
    }

    /**
     * Returns the description of the violated rule.
     *
     * @return the description
     */
    public String description() {
      return description;
    }

    /**
     * Returns what was found, for example the classes of a forbidden dependency.
     *
     * @return the message
     */
    public String message() {
      return message;
    }
  }
}
