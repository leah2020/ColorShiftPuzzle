// Game: one round - the board, moves, time and restart.

public class Game
{
    private Board board;
    private Board start;     // for Restart
    private StartMethod startMethod;    // Shuffle or Scramble
    private int moves;
    private int seconds;
    private boolean solved;
    private boolean restarted;     // restarted games are not saved

    // Constructor:
    public Game( int rows, int cols, StartMethod startMethod )
    {
        board = new Board( rows, cols );
        this.startMethod = startMethod;
        startMethod.prepare( board );
        start = new Board( board );
    }

    public void shiftRow( int r, int step )
    {
        if ( solved )
        {
            return;
        }
        board.shiftRow( r, step );
        afterMove();
    }

    public void shiftCol( int c, int step )
    {
        if ( solved )
        {
            return;
        }
        board.shiftCol( c, step );
        afterMove();
    }

    private void afterMove()
    {
        moves++;
        solved = board.isSolved();
    }

    // Method called once per second; time runs from the first move until solved:
    public void addSecond()
    {
        if ( moves > 0 && !solved )
        {
            seconds++;
        }
    }

    // Method to restart the same puzzle (not saved after that):
    public void restart()
    {
        board.copyFrom( start );
        moves = 0;
        seconds = 0;
        solved = false;
        restarted = true;
    }

    // Method to decide whether the result goes to the scoreboard:
    public boolean countsForScoreboard()
    {
        return solved && !restarted;
    }

    public int getRows()
    {
        return board.getRows();
    }

    public int getCols()
    {
        return board.getCols();
    }

    public int getCell( int r, int c )
    {
        return board.getCell( r, c );
    }

    public StartMethod getStartMethod()
    {
        return startMethod;
    }

    // Method to get the setting of this game:
    public GameSetting getSetting()
    {
        return new GameSetting( startMethod.getName(), startMethod.getHiddenMoves(),
                board.getRows(), board.getCols() );
    }

    public int getMoves()
    {
        return moves;
    }

    public int getSeconds()
    {
        return seconds;
    }

    public boolean isSolved()
    {
        return solved;
    }

    public boolean isRestarted()
    {
        return restarted;
    }

    // Method to show seconds as m:ss, e.g. 75 -> 1:15:
    public static String formatTime( int totalSeconds )
    {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String text = minutes + ":";
        if ( seconds < 10 )
        {
            text += "0";
        }
        return text + seconds;
    }
}
