// Color Shift Puzzle: the program starts here.

import java.awt.EventQueue;

public class PuzzleApp
{
    public static void main( String[] args )
    {
        // build the window on the Swing event thread
        EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new PuzzleWindow();
            }
        } );
    }
}
