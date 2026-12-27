package io.github.trysac.archunit_rules_pack.fixtures.clean.bad.entities;

import io.github.trysac.archunit_rules_pack.fixtures.clean.bad.adapters.BadAdapter;

/** Violating fixture: an entity that uses an adapter, which also closes a package cycle. */
public final class BadEntity {

  final BadAdapter adapter = new BadAdapter();
}
