package org.example;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        DataRetriever dataRetriever = new DataRetriever();

        try {
            Team team1 = dataRetriever.findTeamById(1);
            System.out.println(team1.getName());
            team1.getPlayers().forEach(p ->
                    System.out.println(" - " + p.getName())
            );
            System.out.println();


            Team team5 = dataRetriever.findTeamById(5);
            System.out.println(team5.getName());
            System.out.println("Nombre de joueurs : " + team5.getPlayers().size());
            System.out.println();



            List<Player> playersPage1 = dataRetriever.findPlayersByCriteria(
                    null, null, null, null, 1, 2
            );
            playersPage1.forEach(p ->
                    System.out.println(p.getName())
            );
            System.out.println();


            List<Player> playersPage3 = dataRetriever.findPlayersByCriteria(
                    null, null, null, null, 3, 5
            );
            System.out.println("Résultat : " + playersPage3.size() + " joueurs");
            System.out.println();


            List<Team> teams = dataRetriever.findTeamsByPlayerName("an");
            teams.forEach(t ->
                    System.out.println(t.getName())
            );
            System.out.println();


            List<Player> filteredPlayers = dataRetriever.findPlayersByCriteria(
                    "ud",
                    PlayerPositionEnum.MIDF,
                    "Madrid",
                    ContinentEnum.EUROPA,
                    1,
                    10
            );
            filteredPlayers.forEach(p ->
                    System.out.println(p.getName())
            );
            System.out.println();



            List<Player> invalidPlayers = new ArrayList<>();

            Player p1 = new Player();
            p1.setName("Jude Bellingham");
            p1.setAge(23);
            p1.setPosition(PlayerPositionEnum.STR);
            p1.setTeam(null);

            Player p2 = new Player();
            p2.setName("Pedri");
            p2.setAge(24);
            p2.setPosition(PlayerPositionEnum.MIDF);
            p2.setTeam(null);

            invalidPlayers.add(p1);
            invalidPlayers.add(p2);

            try {
                dataRetriever.createPlayers(invalidPlayers);
            } catch (RuntimeException e) {
                System.out.println("Exception levée correctement ✔");
            }
            System.out.println();



            Team realMadrid = dataRetriever.findTeamById(1);

            Player vini = new Player();
            vini.setName("Vini");
            vini.setAge(25);
            vini.setPosition(PlayerPositionEnum.STR);
            vini.setTeam(realMadrid);

            Player pedri = new Player();
            pedri.setName("Pedri");
            pedri.setAge(24);
            pedri.setPosition(PlayerPositionEnum.MIDF);
            pedri.setTeam(realMadrid);

            List<Player> validPlayers = List.of(vini, pedri);
            List<Player> createdPlayers = dataRetriever.createPlayers(validPlayers);

            createdPlayers.forEach(p ->
                    System.out.println("Créé : " + p.getName())
            );
            System.out.println();


            System.out.println("TEST i) saveTeam - ajout joueur");

            Team teamToUpdate = dataRetriever.findTeamById(1);
            teamToUpdate.getPlayers().add(vini);

            dataRetriever.saveTeam(teamToUpdate);

            Team updatedTeam = dataRetriever.findTeamById(1);
            System.out.println("Joueurs après ajout :");
            updatedTeam.getPlayers().forEach(p ->
                    System.out.println(p.getName())
            );
            System.out.println();



            Team barca = dataRetriever.findTeamById(2);
            barca.setPlayers(new ArrayList<>()); // liste vide

            dataRetriever.saveTeam(barca);

            Team barcaUpdated = dataRetriever.findTeamById(2);
            System.out.println("Nombre de joueurs FC Barcelona : "
                    + barcaUpdated.getPlayers().size());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

