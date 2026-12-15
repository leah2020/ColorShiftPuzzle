// Class Scoreboard: saves finished games in a CSV text file and reads them back.
// Players compete with other players who played the same setting
// (same start method, same hidden moves and same board size).
// File format: a header line, then one game per line, for example
//   player_name,start_method,hidden_moves,rows,cols,moves,seconds,played_at
//   Lanyu,Shuffle,10,3,3,7,25,2026-12-04 10:15
// The file can also be opened in Excel.

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class Scoreboard
{
    public static final String HEADER = "player_name,start_method,hidden_moves,rows,cols,moves,seconds,played_at";

    private String fileName;

    // Constructor:
    public Scoreboard( String fileName )
    {
        this.fileName = fileName;
    }

    public String getFileName()
    {
        return fileName;
    }

    // Method to add one finished game to the end of the file.
    // The date and time are added here. Returns false if the file could not be written.
    public boolean addScore( String name, GameSetting setting, int moves, int seconds )
    {
        // a comma inside the name would break the file format
        name = name.replace( ",", " " );

        LocalDateTime myDateObj = LocalDateTime.now();
        DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern( "yyyy-MM-dd HH:mm" );
        String playedAt = myDateObj.format( myFormatObj );

        try
        {
            // a new (or empty) file gets the header line first
            File myObj = new File( fileName );
            boolean needsHeader = !myObj.exists() || myObj.length() == 0;

            FileWriter myWriter = new FileWriter( fileName, true );   // true = append
            if ( needsHeader )
            {
                myWriter.write( HEADER + "\n" );
            }
            myWriter.write( name + "," + setting.getStartMethod() + "," + setting.getHiddenMoves() + ","
                    + setting.getRows() + "," + setting.getCols() + ","
                    + moves + "," + seconds + "," + playedAt + "\n" );
            myWriter.close();
            return true;
        }
        catch ( IOException e )
        {
            System.out.println( "An error occurred while writing " + fileName );
            return false;
        }
    }

    // Method to read every saved game. The header line and broken lines are skipped.
    private ArrayList<ScoreEntry> readAll()
    {
        ArrayList<ScoreEntry> list = new ArrayList<ScoreEntry>();
        try
        {
            File myObj = new File( fileName );
            Scanner myReader = new Scanner( myObj );
            while ( myReader.hasNextLine() )
            {
                String[] parts = myReader.nextLine().split( "," );
                if ( parts.length == 8 )
                {
                    try
                    {
                        list.add( new ScoreEntry( parts[0], parts[1], Integer.parseInt( parts[2] ),
                                Integer.parseInt( parts[3] ), Integer.parseInt( parts[4] ),
                                Integer.parseInt( parts[5] ), Integer.parseInt( parts[6] ), parts[7] ) );
                    }
                    catch ( NumberFormatException e )
                    {
                        // the header line or a broken line: skip it
                    }
                }
            }
            myReader.close();
        }
        catch ( FileNotFoundException e )
        {
            // no games saved yet: return the empty list
        }
        return list;
    }

    // Method to pick the saved games of one setting:
    private ArrayList<ScoreEntry> getGames( GameSetting setting )
    {
        ArrayList<ScoreEntry> all = readAll();
        ArrayList<ScoreEntry> games = new ArrayList<ScoreEntry>();
        for ( int i = 0; i < all.size(); i++ )
        {
            if ( all.get( i ).getSetting().isSameAs( setting ) )
            {
                games.add( all.get( i ) );
            }
        }
        return games;
    }

    // Method to list the different settings of the saved games,
    // in the order they first appear in the file:
    public ArrayList<GameSetting> getSettings()
    {
        ArrayList<ScoreEntry> games = readAll();
        ArrayList<GameSetting> settings = new ArrayList<GameSetting>();
        for ( int i = 0; i < games.size(); i++ )
        {
            GameSetting setting = games.get( i ).getSetting();
            boolean found = false;
            for ( int j = 0; j < settings.size(); j++ )
            {
                if ( settings.get( j ).isSameAs( setting ) )
                {
                    found = true;
                }
            }
            if ( !found )
            {
                settings.add( setting );
            }
        }
        return settings;
    }

    // Method to list every saved game of one setting, best first
    // (fewest moves; equal moves -> less time). A player can be listed more than once.
    public ArrayList<ScoreEntry> getRanking( GameSetting setting )
    {
        ArrayList<ScoreEntry> games = getGames( setting );
        ArrayList<ScoreEntry> list = new ArrayList<ScoreEntry>();
        for ( int i = 0; i < games.size(); i++ )
        {
            insertSorted( list, games.get( i ) );
        }
        return list;
    }

    // Method to count the saved games of one setting:
    public int countGames( GameSetting setting )
    {
        return getGames( setting ).size();
    }

    // Method to insert an entry so the list stays sorted (best first):
    // add it at the end, then move it forward while it is better than the one before it.
    private void insertSorted( ArrayList<ScoreEntry> list, ScoreEntry entry )
    {
        list.add( entry );
        int i = list.size() - 1;
        while ( i > 0 && entry.isBetterThan( list.get( i - 1 ) ) )
        {
            list.set( i, list.get( i - 1 ) );
            list.set( i - 1, entry );
            i--;
        }
    }
}
