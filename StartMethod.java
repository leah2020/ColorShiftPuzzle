// Interface StartMethod (Strategy pattern):
// one way to turn the solved board into the starting puzzle.
// Game only knows this interface, so a new start method can be added
// without changing Game (Open-Closed and Dependency Inversion principles).

public interface StartMethod
{
    // Method to change the solved board into the starting position:
    public void prepare( Board board );

    // Method to give the name saved in the scores file: "Shuffle" or "Scramble"
    public String getName();

    // Method to give the number of hidden moves (0 for a start method without them):
    public int getHiddenMoves();

    // Method to describe the start method, e.g. "Shuffle, 10 hidden moves" or "Scramble":
    public String getDescription();
}
