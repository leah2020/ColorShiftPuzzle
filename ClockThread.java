// Class ClockThread: once per second it tells the window to update the time.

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

                // Swing components should be changed on the Swing event thread,
                // so the update is handed over with EventQueue.invokeLater.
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
            // the thread was stopped: nothing to do
        }
    }
}
