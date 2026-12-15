// Class ScoreEntry: one saved game = one line of the scores file.

public class ScoreEntry
{
    private String name;
    private String startMethod;     // "Shuffle" or "Scramble"
    private int hiddenMoves;        // X for Shuffle, 0 for Scramble
    private int rows;
    private int cols;
    private int moves;
    private int seconds;
    private String playedAt;        // date and time, e.g. "2026-12-04 10:15"

    // Constructor:
    public ScoreEntry( String name, String startMethod, int hiddenMoves, int rows, int cols,
            int moves, int seconds, String playedAt )
    {
        this.name = name;
        this.startMethod = startMethod;
        this.hiddenMoves = hiddenMoves;
        this.rows = rows;
        this.cols = cols;
        this.moves = moves;
        this.seconds = seconds;
        this.playedAt = playedAt;
    }

    public String getName()
    {
        return name;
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

    public int getMoves()
    {
        return moves;
    }

    public int getSeconds()
    {
        return seconds;
    }

    public String getPlayedAt()
    {
        return playedAt;
    }

    // Method to give the setting this game was played with:
    public GameSetting getSetting()
    {
        return new GameSetting( startMethod, hiddenMoves, rows, cols );
    }

    // Method to compare two results: fewer moves wins, equal moves -> less time wins.
    public boolean isBetterThan( ScoreEntry other )
    {
        if ( moves != other.moves )
        {
            return moves < other.moves;
        }
        return seconds < other.seconds;
    }
}
