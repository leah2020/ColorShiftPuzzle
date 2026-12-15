// Class PuzzleTest: unit tests for the model classes
// (Board, ShuffleStart, ScrambleStart, Game, GameSetting, Scoreboard). No Swing needed.
// Run:  java PuzzleTest

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class PuzzleTest
{
    private static int passed = 0;
    private static int failed = 0;

    public static void main( String[] args )
    {
        testNewBoardIsSolved();
        testShiftAndShiftBack();
        testRowOrderMatters();
        testWrapAround();
        testColumnShiftMovesColors();
        testSwapCells();
        testShuffleStart();
        testScrambleStart();
        testGameMovesAndRestart();
        testGameTime();
        testGameSetting();
        testScoreboard();

        System.out.println();
        System.out.println( "Passed: " + passed + "   Failed: " + failed );

        // exit code 1 tells package.bat that a test failed, so no package is built
        if ( failed > 0 )
        {
            System.exit( 1 );
        }
    }

    private static void check( boolean condition, String testName )
    {
        if ( condition )
        {
            passed++;
            System.out.println( "PASS  " + testName );
        }
        else
        {
            failed++;
            System.out.println( "FAIL  " + testName );
        }
    }

    // Each color must still appear exactly cols times:
    private static boolean sameTiles( Board board )
    {
        int[] count = new int[board.getRows()];
        for ( int r = 0; r < board.getRows(); r++ )
        {
            for ( int c = 0; c < board.getCols(); c++ )
            {
                count[board.getCell( r, c )]++;
            }
        }
        for ( int i = 0; i < count.length; i++ )
        {
            if ( count[i] != board.getCols() )
            {
                return false;
            }
        }
        return true;
    }

    private static void testNewBoardIsSolved()
    {
        Board board = new Board( 3, 4 );
        check( board.isSolved(), "a new board is solved" );
    }

    private static void testShiftAndShiftBack()
    {
        Board board = new Board( 3, 3 );
        board.shiftCol( 1, 1 );
        check( !board.isSolved(), "after one column shift the board is not solved" );
        board.shiftCol( 1, -1 );
        check( board.isSolved(), "shifting the column back solves it again" );
    }

    // Win condition: every row one color AND the rows keep their order (red, blue, yellow, ...)
    private static void testRowOrderMatters()
    {
        Board board = new Board( 3, 3 );
        board.shiftCol( 0, 1 );
        board.shiftCol( 1, 1 );
        board.shiftCol( 2, 1 );
        check( !board.isSolved(), "every row one color but in another order: not solved" );
    }

    private static void testWrapAround()
    {
        Board board = new Board( 3, 4 );
        board.shiftCol( 0, 1 );
        board.shiftCol( 0, 1 );
        board.shiftCol( 0, 1 );
        check( board.isSolved(), "3 shifts of a 3-cell column bring it back (wrap-around)" );

        board.shiftCol( 2, -1 );     // row 0 of column 2 now has color 1
        int before = board.getCell( 0, 2 );
        for ( int i = 0; i < 4; i++ )
        {
            board.shiftRow( 0, 1 );
        }
        check( board.getCell( 0, 2 ) == before, "4 shifts of a 4-cell row bring it back (wrap-around)" );
    }

    private static void testColumnShiftMovesColors()
    {
        Board board = new Board( 3, 3 );
        board.shiftCol( 0, 1 );      // down: bottom cell comes back at the top
        check( board.getCell( 0, 0 ) == 2 && board.getCell( 1, 0 ) == 0 && board.getCell( 2, 0 ) == 1,
                "column shift down moves colors down and wraps the bottom one to the top" );
        board.shiftRow( 0, -1 );     // left: first cell comes back at the end
        check( board.getCell( 0, 2 ) == 2 && board.getCell( 0, 0 ) == 0,
                "row shift left wraps the first cell to the end" );
    }

    private static void testSwapCells()
    {
        Board board = new Board( 3, 3 );
        board.swapCells( 0, 0, 2, 2 );
        check( board.getCell( 0, 0 ) == 2 && board.getCell( 2, 2 ) == 0 && sameTiles( board ),
                "swapCells swaps two tiles and keeps the same tiles" );
    }

    private static void testShuffleStart()
    {
        boolean allGood = true;
        for ( int i = 0; i < 200; i++ )
        {
            Board board = new Board( 4, 5 );
            new ShuffleStart( 10 ).prepare( board );
            if ( board.isSolved() || !sameTiles( board ) )
            {
                allGood = false;
            }
        }
        check( allGood, "Shuffle: never starts solved and keeps the same tiles (200 runs)" );

        allGood = true;
        for ( int i = 0; i < 200; i++ )
        {
            Board board = new Board( 2, 2 );      // lines of 2 cells: +1 and -1 are the same move
            new ShuffleStart( 3 ).prepare( board );
            if ( board.isSolved() || !sameTiles( board ) )
            {
                allGood = false;
            }
        }
        check( allGood, "Shuffle on a 2 x 2 board: never starts solved (200 runs)" );
        check( new ShuffleStart( 10 ).getDescription().equals( "Shuffle, 10 hidden moves" )
                && new ShuffleStart( 1 ).getDescription().equals( "Shuffle, 1 hidden move" ), "Shuffle description" );
        check( new ShuffleStart( 10 ).getName().equals( "Shuffle" ) && new ShuffleStart( 10 ).getHiddenMoves() == 10,
                "Shuffle name and hidden moves (saved in the scores file)" );
    }

    private static void testScrambleStart()
    {
        boolean allGood = true;
        for ( int i = 0; i < 200; i++ )
        {
            Board board = new Board( 2, 2 );      // small board: solved by chance is likely, must be retried
            new ScrambleStart().prepare( board );
            if ( board.isSolved() || !sameTiles( board ) )
            {
                allGood = false;
            }
        }
        check( allGood, "Scramble: never starts solved and keeps the same tiles (200 runs)" );
        check( new ScrambleStart().getDescription().equals( "Scramble" ), "Scramble description" );
        check( new ScrambleStart().getName().equals( "Scramble" ) && new ScrambleStart().getHiddenMoves() == 0,
                "Scramble name and 0 hidden moves" );
    }

    // Shuffle with 1 hidden move: the hidden move is a column shift
    // (a row shift does nothing on the solved board). Find it and undo it.
    private static void undoOneHiddenMove( Game game )
    {
        for ( int c = 0; c < game.getCols(); c++ )
        {
            if ( game.getCell( 0, c ) == game.getRows() - 1 )
            {
                game.shiftCol( c, -1 );     // it was moved down, so move it up
                return;
            }
            if ( game.getCell( 0, c ) == 1 )
            {
                game.shiftCol( c, 1 );      // it was moved up, so move it down
                return;
            }
        }
    }

    private static void testGameMovesAndRestart()
    {
        Game game = new Game( 3, 3, new ShuffleStart( 1 ) );
        int[][] start = new int[3][3];
        for ( int r = 0; r < 3; r++ )
        {
            for ( int c = 0; c < 3; c++ )
            {
                start[r][c] = game.getCell( r, c );
            }
        }
        check( !game.isSolved() && game.getMoves() == 0 && !game.isRestarted(), "a new game: not solved, 0 moves" );

        undoOneHiddenMove( game );
        check( game.isSolved() && game.getMoves() == 1, "Shuffle 1: undoing the hidden move solves it, moves = 1" );
        check( game.countsForScoreboard(), "solved without restart: counts for the scoreboard" );

        game.shiftRow( 0, 1 );
        check( game.getMoves() == 1, "no moves are counted after the puzzle is solved" );

        game.restart();
        boolean backToStart = true;
        for ( int r = 0; r < 3; r++ )
        {
            for ( int c = 0; c < 3; c++ )
            {
                if ( game.getCell( r, c ) != start[r][c] )
                {
                    backToStart = false;
                }
            }
        }
        check( backToStart && game.getMoves() == 0 && !game.isSolved(),
                "restart returns to the same start position with 0 moves" );

        undoOneHiddenMove( game );
        check( game.isSolved() && !game.countsForScoreboard(),
                "a restarted puzzle is practice: solving it does not count" );
    }

    private static void testGameTime()
    {
        Game game = new Game( 3, 3, new ShuffleStart( 1 ) );
        game.addSecond();
        check( game.getSeconds() == 0, "time does not run before the first move" );

        game.shiftRow( 0, 1 );       // a wrong move: the hidden move was a column shift
        game.addSecond();
        game.addSecond();
        check( game.getSeconds() == 2, "time runs after the first move" );

        game.shiftRow( 0, -1 );
        undoOneHiddenMove( game );
        game.addSecond();
        check( game.isSolved() && game.getSeconds() == 2, "time stops when the puzzle is solved" );
    }

    // Method to count the lines of a file that are equal to the given text:
    private static int countLines( String fileName, String text )
    {
        int count = 0;
        try
        {
            Scanner myReader = new Scanner( new File( fileName ) );
            while ( myReader.hasNextLine() )
            {
                if ( myReader.nextLine().equals( text ) )
                {
                    count++;
                }
            }
            myReader.close();
        }
        catch ( IOException e )
        {
            System.out.println( "could not read " + fileName );
        }
        return count;
    }

    private static void testGameSetting()
    {
        GameSetting shuffle10 = new GameSetting( "Shuffle", 10, 3, 3 );
        GameSetting scramble = new GameSetting( "Scramble", 0, 3, 3 );
        check( shuffle10.getDescription().equals( "Shuffle, 10 hidden moves, 3 x 3" )
                && new GameSetting( "Shuffle", 1, 3, 3 ).getDescription().equals( "Shuffle, 1 hidden move, 3 x 3" )
                && scramble.getDescription().equals( "Scramble, 3 x 3" ), "setting descriptions show the hidden moves" );
        check( shuffle10.isSameAs( new GameSetting( "Shuffle", 10, 3, 3 ) )
                && !shuffle10.isSameAs( new GameSetting( "Shuffle", 20, 3, 3 ) )
                && !shuffle10.isSameAs( new GameSetting( "Shuffle", 10, 3, 4 ) ), "isSameAs compares all four parts" );
        check( new Game( 3, 3, new ShuffleStart( 10 ) ).getSetting().isSameAs( shuffle10 ), "Game gives its setting" );
        check( Game.formatTime( 75 ).equals( "1:15" ) && Game.formatTime( 5 ).equals( "0:05" ), "time shown as m:ss" );
    }

    private static void testScoreboard()
    {
        String fileName = "test_scores.csv";
        new File( fileName ).delete();

        GameSetting scramble33 = new GameSetting( "Scramble", 0, 3, 3 );
        GameSetting scramble44 = new GameSetting( "Scramble", 0, 4, 4 );
        GameSetting shuffle10 = new GameSetting( "Shuffle", 10, 3, 3 );
        GameSetting shuffle20 = new GameSetting( "Shuffle", 20, 3, 3 );

        Scoreboard scoreboard = new Scoreboard( fileName );
        check( scoreboard.getRanking( scramble33 ).isEmpty() && scoreboard.getSettings().isEmpty(),
                "no file yet: empty scoreboard" );

        boolean saved = scoreboard.addScore( "Anna", scramble33, 20, 50 );
        check( saved, "addScore returns true when the file is written" );
        scoreboard.addScore( "Tom", scramble33, 12, 90 );
        scoreboard.addScore( "Mike", scramble33, 12, 40 );
        scoreboard.addScore( "Lee", scramble44, 5, 10 );         // other size
        scoreboard.addScore( "Kim", shuffle10, 3, 5 );           // other start method
        scoreboard.addScore( "Kim", shuffle20, 4, 6 );           // other hidden moves
        scoreboard.addScore( "A,B", scramble33, 30, 60 );        // comma in name
        scoreboard.addScore( "Tom", scramble33, 15, 30 );        // Tom again, worse
        scoreboard.addScore( "Anna", scramble33, 10, 70 );       // Anna again, better
        scoreboard.addScore( "Kim", shuffle10, 5, 9 );           // Kim again, worse
        check( countLines( fileName, Scoreboard.HEADER ) == 1, "the file starts with one header line" );

        // broken lines must be skipped
        try
        {
            FileWriter myWriter = new FileWriter( fileName, true );
            myWriter.write( "garbage\n" );
            myWriter.write( "Bad,Scramble,0,3,3,abc,5,2026-12-04 10:00\n" );
            myWriter.close();
        }
        catch ( IOException e )
        {
            System.out.println( "could not write the test file" );
        }

        // Scramble 3 x 3, best first: Anna 10, Mike 12 (40 s), Tom 12 (90 s), Tom 15, Anna 20, A B 30
        ArrayList<ScoreEntry> ranking = scoreboard.getRanking( scramble33 );
        check( ranking.size() == 6, "every game of the same setting is listed, header and broken lines skipped" );
        check( ranking.get( 0 ).getName().equals( "Anna" ) && ranking.get( 0 ).getMoves() == 10,
                "fewest moves first" );
        check( ranking.get( 1 ).getName().equals( "Mike" ) && ranking.get( 2 ).getName().equals( "Tom" )
                && ranking.get( 2 ).getMoves() == 12, "equal moves -> less time first" );
        check( ranking.get( 3 ).getName().equals( "Tom" ) && ranking.get( 4 ).getName().equals( "Anna" ),
                "a player who played more than once is listed with every game" );
        check( ranking.get( 5 ).getName().equals( "A B" ), "a comma in the name does not break the file" );
        check( ranking.get( 0 ).getPlayedAt().length() == 16, "the date and time are saved, e.g. 2026-12-04 10:15" );
        check( scoreboard.getRanking( shuffle10 ).size() == 2 && scoreboard.getRanking( shuffle20 ).size() == 1
                && scoreboard.getRanking( shuffle10 ).get( 0 ).getMoves() == 3,
                "Shuffle 10 and Shuffle 20 are different settings" );

        // the setting list of the scoreboard dialog
        ArrayList<GameSetting> settings = scoreboard.getSettings();
        check( settings.size() == 4 && settings.get( 0 ).isSameAs( scramble33 ) && settings.get( 1 ).isSameAs( scramble44 )
                && settings.get( 2 ).isSameAs( shuffle10 ) && settings.get( 3 ).isSameAs( shuffle20 ),
                "every setting is listed once, in the order it first appears" );
        check( scoreboard.countGames( scramble33 ) == 6, "the games of one setting are counted" );

        new File( fileName ).delete();

        // a folder name instead of a file: writing must fail and return false
        Scoreboard broken = new Scoreboard( "." );
        check( !broken.addScore( "X", scramble33, 1, 1 ), "addScore returns false when it cannot write" );
    }
}
