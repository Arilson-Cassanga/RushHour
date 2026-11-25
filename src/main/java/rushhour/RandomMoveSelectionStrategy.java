package rushhour;

import java.util.ArrayList;
import java.util.Random;

public class RandomMoveSelectionStrategy implements MoveSelectionStrategy {

    private final Random random;

    public RandomMoveSelectionStrategy() {
        random = new Random();
    }

    @Override
    public Move chooseMove(Board board) {

        ArrayList<Move> validMoves = board.getAllValidMoves();

        if (validMoves.isEmpty()) {
            return null;
        }

        int index = random.nextInt(validMoves.size());

        return validMoves.get(index);
    }
}
