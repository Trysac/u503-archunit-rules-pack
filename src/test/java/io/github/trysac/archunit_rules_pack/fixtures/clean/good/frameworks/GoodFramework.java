package io.github.trysac.archunit_rules_pack.fixtures.clean.good.frameworks;

import io.github.trysac.archunit_rules_pack.fixtures.clean.good.adapters.GoodAdapter;

/** Compliant fixture: the outermost ring uses an adapter. */
public final class GoodFramework {

  final GoodAdapter adapter = new GoodAdapter();
}
