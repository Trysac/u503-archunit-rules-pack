package io.github.trysac.archunit_rules_pack.fixtures.layers.bad.web;

import io.github.trysac.archunit_rules_pack.fixtures.layers.bad.persistence.BadRepository;

/** Violating fixture: the web layer uses the persistence layer. */
public final class BadController {

  final BadRepository repository = new BadRepository();
}
