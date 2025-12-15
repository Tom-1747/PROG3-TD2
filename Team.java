package org.example;

import java.util.List;

enum ContinentEnum {
    AFRICA, EUROPA, ASIA, AMERICA
}

public class Team {
    private final int id;
    private final String name;
    private final ContinentEnum continent;
    private final List<Player> players;

    public Team(int id, String name, ContinentEnum continent, List<Player> players) {
        this.id = id;
        this.name = name;
        this.continent = continent;
        this.players = players;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ContinentEnum getContinent() {
        return continent;
    }

    public List<Player> getPlayers() {
        return players;
    }
}
