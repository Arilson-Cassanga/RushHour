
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

            statement.executeUpdate();

            System.out.println("Game history saved successfully!");
        }
    }
}
