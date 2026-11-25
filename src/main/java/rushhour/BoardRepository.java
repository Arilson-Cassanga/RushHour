
package rushhour;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BoardRepository {

    // Save a board configuration to the database
    public int saveBoard(Board board, String configurationName)
            throws SQLException {

        String sql = "INSERT INTO board_configurations " +
                "(configuration_name, rows, columns, " +
                "human_hero_vehicle_id, human_exit_row, human_exit_column, " +
                "machine_hero_vehicle_id, machine_exit_row, machine_exit_column) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int configurationId;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql,
                                     PreparedStatement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, configurationName);
                    statement.setInt(2, board.getRows());
                    statement.setInt(3, board.getColumns());

                    statement.setString(4,
                            board.getHumanPlayer().getHeroVehicleId());
                    statement.setInt(5,
                            board.getHumanPlayer().getExitRow());
                    statement.setInt(6,
                            board.getHumanPlayer().getExitColumn());

                    statement.setString(7,
                            board.getMachinePlayer().getHeroVehicleId());
                    statement.setInt(8,
                            board.getMachinePlayer().getExitRow());
                    statement.setInt(9,
                            board.getMachinePlayer().getExitColumn());

                    int insertedRows = statement.executeUpdate();

                    if (insertedRows != 1) {
                        throw new SQLException(
                                "Could not save board configuration!");
                    }

                    try (ResultSet result = statement.getGeneratedKeys()) {

                        if (result.next()) {
                            configurationId = result.getInt(1);
                        } else {
                            throw new SQLException(
                                    "Could not get configuration ID!");
                        }
                    }
                }

                String vehicleSql = "INSERT INTO board_vehicles " +
                        "(configuration_id, vehicle_id, vehicle_row, " +
                        "vehicle_column, vehicle_length, orientation) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement statement =
                             connection.prepareStatement(vehicleSql)) {

                    for (Vehicle vehicle : board.getVehicles()) {

                        statement.setInt(1, configurationId);
                        statement.setString(2, vehicle.getId());
                        statement.setInt(3, vehicle.getRow());
                        statement.setInt(4, vehicle.getColumn());
                        statement.setInt(5, vehicle.getLength());
                        statement.setString(6,
                                vehicle.getOrientation().toString());

                        int insertedRows = statement.executeUpdate();

                        if (insertedRows != 1) {
                            throw new SQLException(
                                    "Could not save vehicle!");
                        }
                    }
                }

                connection.commit();

                return configurationId;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Load a board configuration from the database
    public Board loadBoard(int configurationId) throws SQLException {

        String sql = "SELECT rows, columns, " +
                "human_hero_vehicle_id, human_exit_row, human_exit_column, " +
                "machine_hero_vehicle_id, machine_exit_row, machine_exit_column " +
                "FROM board_configurations WHERE configuration_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            Board board;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, configurationId);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        System.out.println(
                                "Board configuration not found!");
                        return null;
                    }

                    int rows = result.getInt("rows");
                    int columns = result.getInt("columns");

                    Player human = new Player(
                            "Human",
                            result.getString("human_hero_vehicle_id"),
                            result.getInt("human_exit_row"),
                            result.getInt("human_exit_column")
                    );

                    Player machine = new Player(
                            "Machine",
                            result.getString("machine_hero_vehicle_id"),
                            result.getInt("machine_exit_row"),
                            result.getInt("machine_exit_column")
                    );

                    board = new Board(rows, columns);
                    board.setPlayers(human, machine);

                    // Check whether both players were configured
                    if (board.getHumanPlayer() == null ||
                            board.getMachinePlayer() == null) {
                        throw new SQLException(
                                "Invalid player configuration!");
                    }
                }
            }

            String vehicleSql = "SELECT vehicle_id, vehicle_row, " +
                    "vehicle_column, vehicle_length, orientation " +
                    "FROM board_vehicles WHERE configuration_id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(vehicleSql)) {

                statement.setInt(1, configurationId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Vehicle vehicle = new Vehicle(
                                result.getString("vehicle_id"),
                                result.getInt("vehicle_row"),
                                result.getInt("vehicle_column"),
                                result.getInt("vehicle_length"),
                                Orientation.valueOf(
                                        result.getString("orientation"))
                        );

                        // Check whether the vehicle was actually added
                        int oldCount = board.getVehicleCount();

                        board.addVehicle(vehicle);

                        if (board.getVehicleCount() == oldCount) {
                            throw new SQLException(
                                    "Invalid vehicle in database!");
                        }
                    }
                }
            }

            // Check whether the configuration contains vehicles
            if (board.getVehicleCount() == 0) {
                throw new SQLException(
                        "No vehicles found for this board!");
            }

            board.saveStartingConfiguration();

            System.out.println("Board loaded from database!");

            return board;
        }
    }
}
