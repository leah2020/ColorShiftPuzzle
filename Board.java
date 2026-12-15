// Class Board (Model): the puzzle grid. No Swing code here.
// Each cell stores a color number. In the solved state every cell in row r
// has color r, so each row is one color (row 0 red, row 1 blue, row 2 yellow, ...).

public class Board
{
    private int rows;
    private int cols;
    private int[][] cells;

    // Constructor:
    public Board( int rows, int cols )
    {
        this.rows = rows;
        this.cols = cols;
        cells = new int[rows][cols];
        reset();
    }

    // Constructor that copies another board (used to remember the start position):
    public Board( Board other )
    {
        rows = other.rows;
        cols = other.cols;
        cells = new int[rows][cols];
        copyFrom( other );
    }

    // Method to copy all cells from another board of the same size:
    public void copyFrom( Board other )
    {
        for ( int r = 0; r < rows; r++ )
        {
            for ( int c = 0; c < cols; c++ )
            {
                cells[r][c] = other.cells[r][c];
            }
        }
    }

    // Method to put the board back into the solved (initial) state:
    public void reset()
    {
        for ( int r = 0; r < rows; r++ )
        {
            for ( int c = 0; c < cols; c++ )
            {
                cells[r][c] = r;
            }
        }
    }

    public int getRows()
    {
        return rows;
    }

    public int getCols()
    {
        return cols;
    }

    public int getCell( int r, int c )
    {
        return cells[r][c];
    }

    // Method to swap two cells (used by Scramble). The tiles only change places,
    // so every color still appears the same number of times.
    public void swapCells( int r1, int c1, int r2, int c2 )
    {
        int temp = cells[r1][c1];
        cells[r1][c1] = cells[r2][c2];
        cells[r2][c2] = temp;
    }

    // Method to shift a whole row: step = 1 moves it right, step = -1 moves it left.
    // A cell that goes out on one side comes back on the other side (wrap-around).
    public void shiftRow( int r, int step )
    {
        int[] old = new int[cols];
        for ( int c = 0; c < cols; c++ )
        {
            old[c] = cells[r][c];
        }
        for ( int c = 0; c < cols; c++ )
        {
            // + cols keeps the number positive when step = -1 and c = 0
            cells[r][( c + step + cols ) % cols] = old[c];
        }
    }

    // Method to shift a whole column: step = 1 moves it down, step = -1 moves it up.
    public void shiftCol( int c, int step )
    {
        int[] old = new int[rows];
        for ( int r = 0; r < rows; r++ )
        {
            old[r] = cells[r][c];
        }
        for ( int r = 0; r < rows; r++ )
        {
            cells[( r + step + rows ) % rows][c] = old[r];
        }
    }

    // Method to check the goal: every row is entirely its own original color.
    public boolean isSolved()
    {
        for ( int r = 0; r < rows; r++ )
        {
            for ( int c = 0; c < cols; c++ )
            {
                if ( cells[r][c] != r )
                {
                    return false;
                }
            }
        }
        return true;
    }
}
