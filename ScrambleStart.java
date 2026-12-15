// Class ScrambleStart: place all tiles on the board randomly.
// The tiles stay the same (each color appears cols times in total),
// only their positions are random.
// Every random arrangement can be restored with row/column shifts.

public class ScrambleStart implements StartMethod
{
    // Fisher-Yates shuffle: number the cells 0 .. rows*cols-1
    // (cell k is at row k / cols, column k % cols) and swap each cell
    // with a random cell that has not been visited yet.
    public void prepare( Board board )
    {
        int cols = board.getCols();
        int total = board.getRows() * cols;

        do
        {
            board.reset();
            for ( int i = total - 1; i > 0; i-- )
            {
                int j = (int) ( Math.random() * ( i + 1 ) );
                board.swapCells( i / cols, i % cols, j / cols, j % cols );
            }
        } while ( board.isSolved() );
    }

    public String getName()
    {
        return "Scramble";
    }

    // Scramble places the tiles directly, so there are no hidden moves
    public int getHiddenMoves()
    {
        return 0;
    }

    public String getDescription()
    {
        return "Scramble";
    }
}
