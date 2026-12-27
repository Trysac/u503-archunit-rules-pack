package io.github.trysac.archunit_rules_pack.fixtures.layers.mixed.service;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Fixture with two injected fields, using annotations named like the framework ones. */
public final class MixedService {

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.FIELD)
  @interface Autowired {}

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.FIELD)
  @interface Inject {}

  @Autowired Object first;
  @Inject Object second;
}
