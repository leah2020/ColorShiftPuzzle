// ShuffleStart: makes X random moves from the solved board.

public class ShuffleStart implements StartMethod
{
    private int hiddenMoves;

    // Constructor:
    public ShuffleStart( int hiddenMoves )
    {
        this.hiddenMoves = hiddenMoves;
    }

    // never undo the last move, and try again if it ends up solved
    public void prepare( Board board )
    {
        do
        {
            board.reset();
            boolean lastWasRow = false;
            int lastIndex = -1;
            int lastStep = 0;

            for ( int i = 0; i < hiddenMoves; i++ )
            {
                boolean isRow;
                int index;
                int step;
                int lineLength;     // length of the chosen line
                do
                {
                    isRow = Math.random() < 0.5;
                    if ( isRow )
                    {
                        index = (int) ( Math.random() * board.getRows() );
                        lineLength = board.getCols();
                    }
                    else
                    {
                        index = (int) ( Math.random() * board.getCols() );
                        lineLength = board.getRows();
                    }
                    if ( Math.random() < 0.5 )
                    {
                        step = 1;
                    }
                    else
                    {
                        step = -1;
                    }
                    // with 2 cells, +1 and -1 are the same move
                } while ( isRow == lastWasRow && index == lastIndex
                        && ( step == -lastStep || lineLength == 2 ) );

                if ( isRow )
                {
                    board.shiftRow( index, step );
                }
                else
                {
                    board.shiftCol( index, step );
                }
                lastWasRow = isRow;
                lastIndex = index;
                lastStep = step;
            }
        } while ( board.isSolved() );
    }

    public String getName()
    {
        return "Shuffle";
    }

    public int getHiddenMoves()
    {
        return hiddenMoves;
    }

    // e.g. "Shuffle, 10 hidden moves" (shown in the status line)
    public String getDescription()
    {
        if ( hiddenMoves == 1 )
        {
            return "Shuffle, 1 hidden move";
        }
        return "Shuffle, " + hiddenMoves + " hidden moves";
    }
}
