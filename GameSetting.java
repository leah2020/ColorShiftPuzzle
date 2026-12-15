// Class GameSetting: one setting of the game - start method, hidden moves and board size.
// Players are only compared with players who used the same setting.

public class GameSetting
{
    private String startMethod;     // "Shuffle" or "Scramble"
    private int hiddenMoves;        // X for Shuffle, 0 for Scramble
    private int rows;
    private int cols;

    // Constructor:
    public GameSetting( String startMethod, int hiddenMoves, int rows, int cols )
    {
        this.startMethod = startMethod;
        this.hiddenMoves = hiddenMoves;
        this.rows = rows;
        this.cols = cols;
    }

    public String getStartMethod()
    {
        return startMethod;
    }

    public int getHiddenMoves()
    {
        return hiddenMoves;
    }

    public int getRows()
    {
        return rows;
    }

    public int getCols()
    {
        return cols;
    }

    // Method to check whether two settings are the same:
    public boolean isSameAs( GameSetting other )
    {
        return startMethod.equals( other.startMethod ) && hiddenMoves == other.hiddenMoves
                && rows == other.rows && cols == other.cols;
    }

    // Method to describe the setting, e.g. "Shuffle, 10 hidden moves, 3 x 3" or "Scramble, 3 x 3":
    public String getDescription()
    {
        String text = startMethod + ", ";
        if ( hiddenMoves == 1 )
        {
            text += "1 hidden move, ";
        }
        else if ( hiddenMoves > 1 )
        {
            text += hiddenMoves + " hidden moves, ";
        }
        return text + rows + " x " + cols;
    }
}
