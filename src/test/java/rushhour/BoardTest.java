
package rushhour;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    @Test
    public void testValidVehicleMovement() {

        Board board = new Board(6, 12);

        Vehicle vehicle = new Vehicle(
                "A", 2, 2, 2, Orientation.HORIZONTAL
        );

        board.addVehicle(vehicle);

        boolean result = board.moveVehicle("A", 2);

        assertTrue(result);
        assertEquals(4, vehicle.getColumn());
    }


    @Test
    public void testInvalidVehicleMovement() {

        Board board = new Board(6, 12);

        Vehicle vehicle = new Vehicle(
                "A", 2, 2, 2, Orientation.HORIZONTAL
        );

        board.addVehicle(vehicle);

        boolean result = board.moveVehicle("A", -3);

        assertFalse(result);
        assertEquals(2, vehicle.getColumn());
    }


    @Test
    public void testBlockedVehicleMovement() {

        Board board = new Board(6, 12);

        Vehicle a = new Vehicle("A", 2, 2, 2, Orientation.HORIZONTAL);
        Vehicle b = new Vehicle("B", 2, 5, 2, Orientation.HORIZONTAL);

        board.addVehicle(a);
        board.addVehicle(b);

        boolean result = board.moveVehicle("A", 2);

        assertFalse(result);
        assertEquals(2, a.getColumn());
    }



    @Test
    public void testHumanHeroCarExit() {

        Board board = new Board(6, 12);

        Player human = new Player("Human", "A", 2, 12);
        Player machine = new Player("Machine", "B", 4, -1);

        board.setPlayers(human, machine);

        Vehicle a = new Vehicle("A", 2, 2, 2, Orientation.HORIZONTAL);

        board.addVehicle(a);

        boolean result = board.moveVehicle("A", 10);

        assertTrue(result);
        assertTrue(board.hasWon());
        assertEquals("Human", board.getWinnerName());
    }



    @Test
    public void testMachineHeroCarExit() {

        Board board = new Board(6, 12);

        Player human = new Player("Human", "A", 2, 12);
        Player machine = new Player("Machine", "B", 4, -1);

        board.setPlayers(human, machine);

        Vehicle b = new Vehicle(
                "B", 4, 3, 2, Orientation.HORIZONTAL
        );

        board.addVehicle(b);

        boolean result = board.moveVehicle("B", -5);

        assertTrue(result);
        assertTrue(board.hasWon());
        assertEquals("Machine", board.getWinnerName());
    }


    @Test
    public void testMachineMoveGeneration() {

        Board board = new Board(6, 12);

        Vehicle a = new Vehicle(
                "A", 2, 2, 2, Orientation.HORIZONTAL
        );

        board.addVehicle(a);

        MachinePlayer machine = new MachinePlayer();

        Move move = machine.chooseMove(board);

        assertNotNull(move);
        assertTrue(board.isValidMove(
                move.getVehicleId(),
                move.getSteps()
        ));
    }


    @Test
    public void testMachineExecutesMove() {

        Board board = new Board(6, 12);

        Vehicle a = new Vehicle(
                "A", 2, 2, 2, Orientation.HORIZONTAL
        );

        board.addVehicle(a);

        MachinePlayer machine = new MachinePlayer();

        Move move = machine.chooseMove(board);

        int oldColumn = a.getColumn();

        board.moveVehicle(move.getVehicleId(), move.getSteps());

        assertNotEquals(oldColumn, a.getColumn());
    }



    @Test
    public void testMachineAlwaysSelectsValidMoves() {

        Board board = new Board(6, 12);

        Vehicle a = new Vehicle(
                "A", 2, 2, 2, Orientation.HORIZONTAL
        );

        Vehicle c = new Vehicle(
                "C", 0, 7, 2, Orientation.VERTICAL
        );

        board.addVehicle(a);
        board.addVehicle(c);

        MachinePlayer machine = new MachinePlayer();

        for (int i = 0; i < 100; i++) {

            Move move = machine.chooseMove(board);

            assertNotNull(move);

            assertTrue(board.isValidMove(
                    move.getVehicleId(),
                    move.getSteps()
            ));
        }
    }

}
