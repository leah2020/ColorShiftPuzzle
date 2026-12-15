// StartMethod: how a new puzzle is made from the solved board (Strategy pattern).

public interface StartMethod
{
    // Method to change the solved board into the starting position:
    public void prepare( Board board );

    // Method to give the name saved in the scores file:
    public String getName();

    // Method to give the number of hidden moves (0 if none):
    public int getHiddenMoves();

    // Method to describe the start method, e.g. "Shuffle, 10 hidden moves":
    public String getDescription();
}
