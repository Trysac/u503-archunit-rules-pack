package io.github.trysac.archunit_rules_pack.fixtures.layers.good.service;

import io.github.trysac.archunit_rules_pack.fixtures.layers.good.persistence.GoodRepository;

/** Compliant fixture: the service layer only uses the persistence layer. */
public final class GoodService {

  final GoodRepository repository;

  public GoodService(GoodRepository repository) {
    this.repository = repository;
  }
}
