package io.github.trysac.archunit_rules_pack.fixtures.layers.bad.persistence;

import io.github.trysac.archunit_rules_pack.fixtures.layers.bad.service.BadService;
import io.github.trysac.archunit_rules_pack.fixtures.layers.bad.web.BadController;

/** Violating fixture: the persistence layer uses the service layer and the web layer. */
public final class BadRepository {

  final BadService service = new BadService();

  static final class Dao {

    final BadController controller = new BadController();
  }
}
