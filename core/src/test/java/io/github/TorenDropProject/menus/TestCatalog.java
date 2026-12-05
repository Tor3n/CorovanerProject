package io.github.TorenDropProject.menus;

import io.github.TorenDropProject.assets.FrontierCatalog;

/** Minimal in-memory rules fixture; no shipped campaign data is required. */
final class TestCatalog {
    private TestCatalog() { }

    static FrontierCatalog create() {
        FrontierCatalog catalog = new FrontierCatalog();
        catalog.origins = new FrontierCatalog.Origin[] {
            origin("caravan", "Survival"), origin("vault", "Technology")
        };
        catalog.archetypes = new FrontierCatalog.Archetype[] {
            archetype("gunslinger", "Perception"), archetype("tinker", "Technology")
        };
        catalog.destinations = new FrontierCatalog.Destination[] {destination("pass"), destination("forest")};
        FrontierCatalog.Route route = new FrontierCatalog.Route();
        route.from = "pass";
        route.to = "forest";
        route.hours = 1;
        route.supplies = 1;
        catalog.routes = new FrontierCatalog.Route[] {route};
        return catalog;
    }

    private static FrontierCatalog.Origin origin(String id, String skill) {
        FrontierCatalog.Origin value = new FrontierCatalog.Origin();
        value.id = id;
        value.name = value.description = "Test origin";
        value.skill = skill;
        return value;
    }

    private static FrontierCatalog.Archetype archetype(String id, String skill) {
        FrontierCatalog.Archetype value = new FrontierCatalog.Archetype();
        value.id = id;
        value.name = value.description = value.weapon = "Test calling";
        value.skill = skill;
        value.hitDie = 8;
        return value;
    }

    private static FrontierCatalog.Destination destination(String id) {
        FrontierCatalog.Destination value = new FrontierCatalog.Destination();
        value.id = id;
        value.name = value.description = value.danger = "Test destination";
        value.worldMap = "test/" + id + ".world.json";
        return value;
    }
}
