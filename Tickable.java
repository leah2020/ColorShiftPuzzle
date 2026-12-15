// Interface Tickable: something that wants to be told once per second.
// ClockThread depends on this interface, not on the window class
// (Dependency Inversion principle).

public interface Tickable
{
    public void tick();
}
