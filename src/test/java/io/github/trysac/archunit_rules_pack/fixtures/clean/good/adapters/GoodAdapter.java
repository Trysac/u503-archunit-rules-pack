package io.github.trysac.archunit_rules_pack.fixtures.clean.good.adapters;

import io.github.trysac.archunit_rules_pack.fixtures.clean.good.usecases.GoodUseCase;

/** Compliant fixture: an adapter that uses a use case. */
public final class GoodAdapter {

  final GoodUseCase useCase = new GoodUseCase();
}
