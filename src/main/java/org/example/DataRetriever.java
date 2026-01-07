package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    private final DBConnexion dbConnexion = new DBConnexion();

    public Team findTeamById(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("L'ID de l'équipe doit être un entier positif");
        }

        Connection conn = dbConnexion.getConnection();
        try {
            String sql = "SELECT id, name, continent FROM team WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Team team = new Team();
                team.setId(rs.getInt("id"));
                team.setName(rs.getString("name"));
                team.setContinent(ContinentEnum.valueOf(rs.getString("continent")));
                team.setPlayers(findPlayersByIdTeam(id));
                return team;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de l'équipe avec id " + id, e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        throw new IllegalArgumentException("Équipe non trouvée avec l'id : " + id);
    }

    private List<Player> findPlayersByIdTeam(Integer teamId) {
        List<Player> players = new ArrayList<>();
        Connection conn = dbConnexion.getConnection();

        try {
            String sql = "SELECT id, name, age, position, goal_nb FROM player WHERE id_team = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teamId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setAge(rs.getInt("age"));
                player.setPosition(PlayerPositionEnum.valueOf(rs.getString("position")));
                player.setGoalNb(rs.getObject("goal_nb") != null ? rs.getInt("goal_nb") : null);
                players.add(player);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des joueurs pour l'équipe " + teamId, e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        return players;
    }

    public List<Player> createPlayers(List<Player> newPlayers) {
        if (newPlayers == null || newPlayers.isEmpty()) {
            return new ArrayList<>();
        }

        String sql = "INSERT INTO player (name, age, position, id_team, goal_nb) VALUES (?, ?, ?::player_role, ?, ?)";
        List<Player> createdPlayers = new ArrayList<>();
        Connection conn = null;

        try {
            conn = dbConnexion.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (Player player : newPlayers) {

                    if (player.getName() == null || player.getName().isBlank()) {
                        throw new IllegalArgumentException("Le joueur doit avoir un nom non null ou non vide");
                    }
                    if (player.getPosition() == null) {
                        throw new IllegalArgumentException("Le joueur doit avoir une position non null");
                    }

                    String checkSql = "SELECT 1 FROM player WHERE name = ? AND id_team "
                            + (player.getTeam() != null ? "= ?" : "IS NULL");
                    try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                        checkStmt.setString(1, player.getName());
                        if (player.getTeam() != null) {
                            checkStmt.setInt(2, player.getTeam().getId());
                        }
                        ResultSet rs = checkStmt.executeQuery();
                        if (rs.next()) {
                            continue;
                        }
                    }

                    pstmt.setString(1, player.getName());
                    pstmt.setInt(2, player.getAge());
                    pstmt.setString(3, player.getPosition().name());
                    if (player.getTeam() != null) {
                        pstmt.setInt(4, player.getTeam().getId());
                    } else {
                        pstmt.setNull(4, java.sql.Types.INTEGER);
                    }

                    if (player.getGoalNb() != null) {
                        pstmt.setInt(5, player.getGoalNb());
                    } else {
                        pstmt.setNull(5, java.sql.Types.INTEGER);
                    }

                    pstmt.executeUpdate();
                    createdPlayers.add(player);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création des joueurs", e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        return createdPlayers;
    }

    public Team saveTeam(Team teamToSave) {
        if (teamToSave == null) {
            throw new IllegalArgumentException("L'équipe ne peut pas être null");
        }
        if (teamToSave.getName() == null || teamToSave.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipe est obligatoire");
        }
        if (teamToSave.getContinent() == null) {
            throw new IllegalArgumentException("Le continent de l'équipe est obligatoire");
        }

        Connection conn = null;
        try {
            conn = dbConnexion.getConnection();
            Integer teamId = teamToSave.getId();
            boolean exists = teamId != null && teamId > 0 && teamExists(teamId);

            if (exists) {
                String updateSql = "UPDATE team SET name = ?, continent = ?::team_continent WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setString(1, teamToSave.getName());
                    pstmt.setString(2, teamToSave.getContinent().name());
                    pstmt.setInt(3, teamToSave.getId());
                    pstmt.executeUpdate();
                }
            } else {
                String insertSql = "INSERT INTO team (name, continent) VALUES (?, ?::team_continent) RETURNING id";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setString(1, teamToSave.getName());
                    pstmt.setString(2, teamToSave.getContinent().name());

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            teamToSave.setId(rs.getInt(1));
                        }
                    }
                }
            }

            if (teamToSave.getPlayers() != null && !teamToSave.getPlayers().isEmpty()) {
                for (Player player : teamToSave.getPlayers()) {
                    player.setTeam(teamToSave);
                }
                createPlayers(teamToSave.getPlayers());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de l'équipe : " + teamToSave.getName(), e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        return teamToSave;
    }

    private boolean teamExists(Integer id) {
        Connection conn = dbConnexion.getConnection();
        try {
            String sql = "SELECT 1 FROM team WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification de l'existence de l'équipe id=" + id, e);
        } finally {
            dbConnexion.closeConnection(conn);
        }
    }

    public List<Team> findTeamsByPlayerName(String playerName) {
        List<Team> teams = new ArrayList<>();
        if (playerName == null || playerName.isBlank()) return teams;

        Connection conn = dbConnexion.getConnection();
        try {
            String sql = """
                SELECT DISTINCT t.id, t.name, t.continent
                FROM team t
                JOIN player p ON t.id = p.id_team
                WHERE p.name ILIKE ?
            """;
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + playerName + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Team team = new Team();
                team.setId(rs.getInt("id"));
                team.setName(rs.getString("name"));
                team.setContinent(ContinentEnum.valueOf(rs.getString("continent")));
                teams.add(team);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche des équipes par nom de joueur : " + playerName, e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        return teams;
    }

    public List<Player> findPlayers(int page, int size) {
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("page et size doivent être >= 1");
        }

        List<Player> players = new ArrayList<>();
        int offset = (page - 1) * size;
        Connection conn = dbConnexion.getConnection();

        try {
            String sql = """
                SELECT p.id, p.name, p.age, p.position, p.goal_nb,
                       t.id AS team_id, t.name AS team_name, t.continent
                FROM player p
                LEFT JOIN team t ON p.id_team = t.id
                ORDER BY p.id
                LIMIT ? OFFSET ?
            """;
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, size);
            pstmt.setInt(2, offset);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setAge(rs.getInt("age"));
                player.setPosition(PlayerPositionEnum.valueOf(rs.getString("position")));
                player.setGoalNb(rs.getObject("goal_nb") != null ? rs.getInt("goal_nb") : null);

                if (rs.getObject("team_id") != null) {
                    Team team = new Team();
                    team.setId(rs.getInt("team_id"));
                    team.setName(rs.getString("team_name"));
                    team.setContinent(ContinentEnum.valueOf(rs.getString("continent")));
                    player.setTeam(team);
                }

                players.add(player);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération paginée des joueurs", e);
        } finally {
            dbConnexion.closeConnection(conn);
        }

        return players;
    }

    public List<Player> findPlayersByCriteria(
            String playerName,
            PlayerPositionEnum position,
            String teamName,
            ContinentEnum continent,
            int page,
            int size
    ) {

        List<Player> players = new ArrayList<>();
        DBConnexion dbConnection = new DBConnexion();
        Connection connection = dbConnection.getConnection();

        StringBuilder sql = new StringBuilder("""
        SELECT p.id, p.name, p.age, p.position, p.goal_nb,
               t.id AS team_id, t.name AS team_name, t.continent
        FROM player p
        LEFT JOIN team t ON p.id_team = t.id
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        if (playerName != null && !playerName.isBlank()) {
            sql.append(" AND p.name ILIKE ?");
            params.add("%" + playerName + "%");
        }

        if (position != null) {
            sql.append(" AND p.position::text = ?");
            params.add(position.name());
        }

        if (teamName != null && !teamName.isBlank()) {
            sql.append(" AND t.name ILIKE ?");
            params.add("%" + teamName + "%");
        }

        if (continent != null) {
            sql.append(" AND t.continent::text = ?");
            params.add(continent.name());
        }

        sql.append(" ORDER BY p.id LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);

        try {
            PreparedStatement ps = connection.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setAge(rs.getInt("age"));
                player.setPosition(PlayerPositionEnum.valueOf(rs.getString("position")));
                player.setGoalNb(rs.getObject("goal_nb") != null ? rs.getInt("goal_nb") : null);

                if (rs.getObject("team_id") != null) {
                    Team team = new Team();
                    team.setId(rs.getInt("team_id"));
                    team.setName(rs.getString("team_name"));
                    team.setContinent(ContinentEnum.valueOf(rs.getString("continent")));
                    player.setTeam(team);
                }

                players.add(player);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche des joueurs par critères", e
            );
        } finally {
            dbConnection.closeConnection(connection);
        }

        return players;
    }

}
