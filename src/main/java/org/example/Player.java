package org.example;

import java.util.Objects;

enum PlayerPositionEnum {
    GK, DEF, MIDF, STR
}

public class Player {

    private int id;
    private String name;
    private int age;
    private PlayerPositionEnum position;
    private Team team;
    private Integer goalNb;

    public Player(int id, String name, int age, PlayerPositionEnum position, Team team, Integer goalNb) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.position = position;
        this.team = team;
        this.goalNb = goalNb;
    }

    public Player(int i, String judeBellingham, int i1, PlayerPositionEnum playerPositionEnum, Object o) {
    }

    public Player() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public PlayerPositionEnum getPosition() {
        return position;
    }

    public void setPosition(PlayerPositionEnum position) {
        this.position = position;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Integer getGoalNb() {
        return goalNb;
    }

    public void setGoalNb(Integer goalNb) {
        this.goalNb = goalNb;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return id == player.id && age == player.age && Objects.equals(name, player.name) && position == player.position && Objects.equals(team, player.team) && Objects.equals(goalNb, player.goalNb);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, age, position, team, goalNb);
    }

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", position=" + position +
                ", team=" + team +
                ", goalNb=" + goalNb +
                '}';
    }
}
