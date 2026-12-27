package io.github.trysac.archunit_rules_pack.fixtures.layers.good.web;

import io.github.trysac.archunit_rules_pack.fixtures.layers.good.service.GoodService;

/** Compliant fixture: the web layer only uses the service layer. */
public final class GoodController {

  final GoodService service;

  public GoodController(GoodService service) {
    this.service = service;
  }
}
