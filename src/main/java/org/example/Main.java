package org.example;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        DataRetriever dataRetriever = new DataRetriever();

        System.out.println("===== TEST a =====");
        try {
            Team team = dataRetriever.findTeamById(1);
            System.out.println("Équipe : " + team.getName());
            System.out.println("Joueurs :");
            team.getPlayers().forEach(p -> System.out.println("- " + p.getName()));
            System.out.println("ATTENDU : Real Madrid avec 3 joueurs\n");
        } catch (Exception e) {
            System.out.println("❌ ERREUR : " + e.getMessage());
        }

        System.out.println("===== TEST b =====");
        try {
            Team team = dataRetriever.findTeamById(5);
            System.out.println("Équipe : " + team.getName());
            System.out.println("Nombre de joueurs : " + team.getPlayers().size());
            System.out.println("ATTENDU : Inter Miami avec liste vide\n");
        } catch (Exception e) {
            System.out.println("❌ ERREUR : " + e.getMessage());
        }

        System.out.println("===== TEST c =====");
        List<Player> playersPage1 = dataRetriever.findPlayers(1, 2);
        playersPage1.forEach(p -> System.out.println("- " + p.getName()));
        System.out.println("ATTENDU : Thibaut Courtois, Dani Carvajal\n");

        System.out.println("===== TEST d =====");
        List<Player> playersPage3 = dataRetriever.findPlayers(3, 5);
        System.out.println("Nombre de joueurs : " + playersPage3.size());
        System.out.println("ATTENDU : liste vide\n");

        System.out.println("===== TEST e =====");
        List<Team> teams = dataRetriever.findTeamsByPlayerName("an");
        teams.forEach(t -> System.out.println("- " + t.getName()));
        System.out.println("ATTENDU : Real Madrid, Atletico Madrid\n");

        System.out.println("===== TEST f =====");
        List<Player> filteredPlayers = dataRetriever.findPlayersByCriteria(
                "ud",
                PlayerPositionEnum.MIDF,
                "Madrid",
                ContinentEnum.EUROPA,
                1,
                10
        );
        filteredPlayers.forEach(p -> System.out.println("- " + p.getName()));
        System.out.println("ATTENDU : Jude Bellingham\n");

        System.out.println("===== TEST g =====");
        try {
            List<Player> players = new ArrayList<>();
            players.add(new Player(6, "Jude Bellingham", 23, PlayerPositionEnum.STR, null));
            players.add(new Player(7, "Pedri", 24, PlayerPositionEnum.MIDF, null));

            dataRetriever.createPlayers(players);
            System.out.println("❌ ERREUR : une exception était attendue");
        } catch (RuntimeException e) {
            System.out.println("✅ Exception levée comme attendu");
        }

        System.out.println("===== TEST h =====");
        try {
            List<Player> players = new ArrayList<>();
            players.add(new Player(6, "Vini", 25, PlayerPositionEnum.STR, null));
            players.add(new Player(7, "Pedri", 24, PlayerPositionEnum.MIDF, null));

            List<Player> createdPlayers = dataRetriever.createPlayers(players);
            System.out.println("Joueurs créés :");
            createdPlayers.forEach(p -> System.out.println("- " + p.getName()));
            System.out.println("ATTENDU : Vini, Pedri\n");
        } catch (Exception e) {
            System.out.println("❌ ERREUR : " + e.getMessage());
        }

        System.out.println("===== TEST i =====");
        try {
            Team realMadrid = dataRetriever.findTeamById(1);

            Player vini = new Player();
            vini.setId(6);
            vini.setName("Vini");
            vini.setAge(25);
            vini.setPosition(PlayerPositionEnum.STR);

            realMadrid.getPlayers().add(vini);

            Team updatedTeam = dataRetriever.saveTeam(realMadrid);
            System.out.println("Joueurs après ajout :");
            updatedTeam.getPlayers().forEach(p -> System.out.println("- " + p.getName()));
            System.out.println("ATTENDU : joueurs existants + Vini\n");
        } catch (Exception e) {
            System.out.println("❌ ERREUR : " + e.getMessage());
        }

        /* ===================== j) ===================== */
        System.out.println("===== TEST j =====");
        try {
            Team barcelona = dataRetriever.findTeamById(2);
            barcelona.setPlayers(new ArrayList<>());

            Team updatedTeam = dataRetriever.saveTeam(barcelona);
            System.out.println("Nombre de joueurs après suppression : "
                    + updatedTeam.getPlayers().size());
            System.out.println("ATTENDU : 0 joueur\n");
        } catch (Exception e) {
            System.out.println("❌ ERREUR : " + e.getMessage());
        }

        System.out.println("===== FIN DES TESTS =====");
    }
}
