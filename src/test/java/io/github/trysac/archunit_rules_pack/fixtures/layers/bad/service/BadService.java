package io.github.trysac.archunit_rules_pack.fixtures.layers.bad.service;

import io.github.trysac.archunit_rules_pack.fixtures.layers.bad.web.BadController;

/** Violating fixture: the service layer uses the web layer. */
public final class BadService {

  final BadController controller = new BadController();
}
