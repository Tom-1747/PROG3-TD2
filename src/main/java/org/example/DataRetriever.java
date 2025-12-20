package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    Team findTeamById(Integer id) throws SQLException {
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(""" 
            select team.id, team.name, continent
                                        from team
                                        where team.id =\s
            """);
            preparedStatement.setInt(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Team team = new Team();
                Integer teamId = resultSet.getInt("team.id");
                team.setId(teamId);
                team.setName(resultSet.getString("team.name"));
                team.setContinent(ContinentEnum.valueOf(resultSet.getString("continent")));
                team.setPlayers(findPlayersByIdTeam(teamId));
                dbconnexion.close(connection);
                return team;
            }
            dbconnexion.close(connection);
            throw new SQLException("Team " + id +" not found");

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Player> findPlayersByIdTeam(Integer teamId) {
        List<Player> players = new ArrayList<>();
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement("select id, name, age, position from player where team_id = ?");
            preparedStatement.setInt(1, teamId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Player player = new Player();
                Player.setId(resultSet.getInt("id"));
                Player.setName(resultSet.getString("name"));
                Player.setAge(resultSet.getInt("age"));
                Player.setPosition(PlayerPositionEnum.valueOf(resultSet.getString("position")));
                players.add(player);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        dbconnexion.close(connection);
        return players;
    }


    List<Player> createPlayers(List<Player> newPlayers) {
        List<Player> createPlayers = new ArrayList<>();
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO player (name, age, position, team_id) VALUES (?, ?, ?, ?)" +
                            "");

            for (Player player : newPlayers) {
                preparedStatement.setString(1, player.getName());
                preparedStatement.setInt(2, player.getAge());
                preparedStatement.setString(3, player.getPosition().name());
                preparedStatement.setInt(4, player.getTeam().getId());

                preparedStatement.executeUpdate();

                createPlayers.add(player);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        dbconnexion.close(connection);
        return createPlayers;
    }

    Team saveTeam(Team teamToSave) {
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            // Vérifie si l'équipe existe déjà (par id)
            boolean exists = false;
            if (teamToSave.getId() > 0) {
                PreparedStatement checkStmt = connection.prepareStatement(
                        "SELECT id FROM team WHERE id = ?"
                );
                checkStmt.setInt(1, teamToSave.getId());
                ResultSet rs = checkStmt.executeQuery();
                exists = rs.next(); // true si l'équipe existe
            }

            if (exists) {
                PreparedStatement updateStmt = connection.prepareStatement(
                        "UPDATE team SET name = ?, continent = ? WHERE id = ?"
                );
                updateStmt.setString(1, teamToSave.getName());
                updateStmt.setString(2, teamToSave.getContinent().name());
                updateStmt.setInt(3, teamToSave.getId());
                updateStmt.executeUpdate();
            } else {
                PreparedStatement insertStmt = connection.prepareStatement(
                        "INSERT INTO team (name, continent) VALUES (?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS
                );
                insertStmt.setString(1, teamToSave.getName());
                insertStmt.setString(2, teamToSave.getContinent().name());
                insertStmt.executeUpdate();

                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    teamToSave.setId(generatedKeys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        dbconnexion.closeConnection(connection);
        return teamToSave;
    }


    List<Team> findTeamsByPlayerName(String playerName) {

        List<Team> teams = new ArrayList<>();
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT DISTINCT t.id, t.name, t.continent " +
                            "FROM team t " +
                            "JOIN player p ON t.id = p.team_id " +
                            "WHERE p.name ILIKE ?"
            );

            preparedStatement.setString(1, "%" + playerName + "%");

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Team team = new Team();
                team.setId(resultSet.getInt("id"));
                team.setName(resultSet.getString("name"));
                team.setContinent(ContinentEnum.valueOf(resultSet.getString("continent")));
                teams.add(team);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        dbconnexion.closeConnection(connection);
        return teams;
    }


    List<Player> findPlayersByCriteria(
            String playerName,
            PlayerPositionEnum position,
            String teamName,
            ContinentEnum continent,
            int page,
            int size
    ) {

        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("Page et size doivent être >= 1");
        }

        List<Player> players = new ArrayList<>();
        DBConnexion dbconnexion = new DBConnexion();
        Connection connection = dbconnexion.getConnection();

        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT p.id, p.name, p.age, p.position, t.id AS team_id, t.name AS team_name, t.continent " +
                            "FROM player p " +
                            "JOIN team t ON p.team_id = t.id " +
                            "WHERE 1=1 "
            );

            List<Object> parameters = new ArrayList<>();

            if (playerName != null && !playerName.isEmpty()) {
                sql.append("AND p.name ILIKE ? ");
                parameters.add("%" + playerName + "%");
            }

            if (position != null) {
                sql.append("AND p.position = ? ");
                parameters.add(position.name());
            }

            if (teamName != null && !teamName.isEmpty()) {
                sql.append("AND t.name ILIKE ? ");
                parameters.add("%" + teamName + "%");
            }

            if (continent != null) {
                sql.append("AND t.continent = ? ");
                parameters.add(continent.name());
            }

            sql.append("ORDER BY p.id LIMIT ? OFFSET ?");
            parameters.add(size);
            parameters.add((page - 1) * size);

            PreparedStatement preparedStatement = connection.prepareStatement(sql.toString());

            for (int i = 0; i < parameters.size(); i++) {
                Object param = parameters.get(i);
                if (param instanceof String) {
                    preparedStatement.setString(i + 1, (String) param);
                } else if (param instanceof Integer) {
                    preparedStatement.setInt(i + 1, (Integer) param);
                }
            }

            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setAge(rs.getInt("age"));
                player.setPosition(PlayerPositionEnum.valueOf(rs.getString("position")));

                Team team = new Team();
                team.setId(rs.getInt("team_id"));
                team.setName(rs.getString("team_name"));
                team.setContinent(ContinentEnum.valueOf(rs.getString("continent")));

                player.setTeam(team);

                players.add(player);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        dbconnexion.closeConnection(connection);
        return players;
    }

}
