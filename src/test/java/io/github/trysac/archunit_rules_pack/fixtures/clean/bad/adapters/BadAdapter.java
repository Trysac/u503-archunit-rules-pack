package io.github.trysac.archunit_rules_pack.fixtures.clean.bad.adapters;

import io.github.trysac.archunit_rules_pack.fixtures.clean.bad.entities.BadEntity;

/** Fixture: an adapter that uses an entity, which is allowed. */
public final class BadAdapter {

  final BadEntity entity = new BadEntity();
}
