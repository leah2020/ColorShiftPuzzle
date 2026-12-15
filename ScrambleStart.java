// ScrambleStart: puts all tiles in random places.

public class ScrambleStart implements StartMethod
{
    // Fisher-Yates shuffle over all cells (cell k = row k / cols, column k % cols)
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

    // no hidden moves for Scramble
    public int getHiddenMoves()
    {
        return 0;
    }

    public String getDescription()
    {
        return "Scramble";
    }
}
