
package rushhour;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class GameRepository {

    // Save a completed game to the database
    public void saveGame(int configurationId,
                         String humanPlayer,
                         String machinePlayer,
                         String winner,
                         Timestamp startedAt,
                         Timestamp finishedAt) throws SQLException {

        // Validate game information
        if (configurationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid configuration ID!");
        }

        if (humanPlayer == null || humanPlayer.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Human player name cannot be empty!");
        }

        if (machinePlayer == null || machinePlayer.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Machine player name cannot be empty!");
        }

        if (!"HUMAN".equals(winner) && !"MACHINE".equals(winner)) {
            throw new IllegalArgumentException(
                    "Invalid game winner!");
        }

        if (startedAt == null || finishedAt == null) {
            throw new IllegalArgumentException(
                    "Game timestamps cannot be null!");
        }

        if (finishedAt.before(startedAt)) {
            throw new IllegalArgumentException(
                    "Finish time cannot be before start time!");
        }

        String sql = "INSERT INTO games " +
                "(configuration_id, human_player, machine_player, " +
                "winner, started_at, finished_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, configurationId);
            statement.setString(2, humanPlayer);
            statement.setString(3, machinePlayer);
            statement.setString(4, winner);
            statement.setTimestamp(5, startedAt);
            statement.setTimestamp(6, finishedAt);

            int insertedRows = statement.executeUpdate();

            if (insertedRows != 1) {
                throw new SQLException(
                        "Could not save game history!");
            }

            System.out.println("Game history saved successfully!");
        }
    }
}
