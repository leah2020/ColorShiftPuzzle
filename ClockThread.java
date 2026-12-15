// ClockThread: tells the window once per second to update the time.

import java.awt.EventQueue;

public class ClockThread extends Thread
{
    private Tickable target;

    // Constructor:
    public ClockThread( Tickable target )
    {
        this.target = target;
    }

    public void run()
    {
        try
        {
            while ( true )
            {
                Thread.sleep( 1000 );

                // update the window on the Swing event thread
                EventQueue.invokeLater( new Runnable()
                {
                    public void run()
                    {
                        target.tick();
                    }
                } );
            }
        }
        catch ( Exception e )
        {
            // thread stopped
        }
    }
}
