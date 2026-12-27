package io.github.trysac.archunit_rules_pack.fixtures.clean.good.usecases;

import io.github.trysac.archunit_rules_pack.fixtures.clean.good.entities.GoodEntity;

/** Compliant fixture: a use case that uses an entity. */
public final class GoodUseCase {

  final GoodEntity entity = new GoodEntity();
}
