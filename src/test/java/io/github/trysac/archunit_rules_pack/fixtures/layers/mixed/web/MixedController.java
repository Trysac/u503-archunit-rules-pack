package io.github.trysac.archunit_rules_pack.fixtures.layers.mixed.web;

import io.github.trysac.archunit_rules_pack.fixtures.layers.mixed.persistence.MixedRepository;

/** Fixture with exactly one layer violation: the web layer uses the persistence layer. */
public final class MixedController {

  final MixedRepository repository = new MixedRepository();
}
