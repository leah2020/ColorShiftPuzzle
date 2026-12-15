// Class PuzzleWindow (View + Controller): the Swing window.
// Arrow buttons around the grid shift a whole row or column (wrap-around).
// Flow: settings -> New Game (generate puzzle) -> player solves -> system checks.

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class PuzzleWindow implements ActionListener, Tickable
{
    // The board gets at most about this many pixels, so big boards still fit on a small screen.
    private static final int BOARD_PIXELS = 520;
    private static final int MAX_CELL_SIZE = 72;
    private static final Font TEXT_FONT = new Font( "Arial", Font.PLAIN, 15 );
    private static final Font BOLD_FONT = new Font( "Arial", Font.BOLD, 15 );

    // One color per row: row 1 red, row 2 blue, row 3 yellow, ...
    private static final Color[] COLORS = { new Color( 231, 76, 60 ), new Color( 52, 152, 219 ),
            new Color( 241, 196, 15 ), new Color( 46, 204, 113 ), new Color( 230, 126, 34 ),
            new Color( 155, 89, 182 ), new Color( 26, 188, 156 ), new Color( 255, 121, 168 ),
            new Color( 127, 140, 141 ), new Color( 121, 85, 72 ) };
    private static final String[] COLOR_NAMES = { "Red", "Blue", "Yellow", "Green",
            "Orange", "Purple", "Teal", "Pink", "Gray", "Brown" };

    // colors of the window itself
    private static final Color BOARD_COLOR = new Color( 222, 228, 236 );       // light blue-gray
    private static final Color ARROW_COLOR = Color.WHITE;
    private static final Color ARROW_TEXT_COLOR = new Color( 44, 62, 80 );     // dark blue-gray
    private static final Color LINE_COLOR = new Color( 200, 200, 200 );        // thin lines
    private static final Color SOLVED_COLOR = new Color( 39, 174, 96 );        // green

    private String[] startNames = { "Shuffle", "Scramble" };

    // Rest reminder: after the chosen time of playing, tell the player to take a break.
    private String[] reminderNames = { "1 minute", "1 hour", "24 hours" };
    private int[] reminderSeconds = { 60, 60 * 60, 24 * 60 * 60 };

    private JFrame frame;

    // Settings
    private JTextField nameField = new JTextField( 8 );
    private JTextField rowsField = new JTextField( 3 );
    private JTextField colsField = new JTextField( 3 );
    private JComboBox<String> startBox = new JComboBox<String>( startNames );
    private JTextField hiddenMovesField = new JTextField( 3 );
    private JButton newGameButton = new JButton( "New Game" );
    private JButton restartButton = new JButton( "Restart" );
    private JButton scoreboardButton = new JButton( "Scoreboard" );
    private JComboBox<String> reminderBox = new JComboBox<String>( reminderNames );

    // Board and status
    private JPanel boardPanel = new JPanel();
    private JPanel targetPanel = new JPanel();
    private JLabel statusLabel = new JLabel( " " );
    private JPanel[][] cellPanels;
    private JButton[] upButtons;
    private JButton[] downButtons;
    private JButton[] leftButtons;
    private JButton[] rightButtons;

    private Game game;
    // The scores file is next to the program, so start the game from this folder;
    // the scoreboard dialog shows the full path.
    private Scoreboard scoreboard = new Scoreboard( "scores.csv" );
    private int cellSize;                       // size of one tile, depends on the board size
    private int secondsSinceReminder = 0;       // for the rest reminder
    private boolean reminderShowing = false;    // no second reminder while one is still open

    // Constructor:
    public PuzzleWindow()
    {
        frame = new JFrame( "Color Shift Puzzle" );
        frame.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );

        // default settings: 3 x 3 board, Shuffle with 10 hidden moves
        nameField.setText( "Player" );
        rowsField.setText( "3" );
        colsField.setText( "3" );
        hiddenMovesField.setText( "10" );

        // Panel at the top, first line: settings
        JPanel settingsPanel = new JPanel();
        settingsPanel.add( new JLabel( "Player:" ) );
        settingsPanel.add( nameField );
        settingsPanel.add( new JLabel( "Rows:" ) );
        settingsPanel.add( rowsField );
        settingsPanel.add( new JLabel( "Cols:" ) );
        settingsPanel.add( colsField );
        settingsPanel.add( new JLabel( "Start:" ) );
        settingsPanel.add( startBox );
        settingsPanel.add( new JLabel( "Hidden moves:" ) );
        settingsPanel.add( hiddenMovesField );

        // Panel at the top, second line: buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.add( newGameButton );
        buttonPanel.add( restartButton );
        buttonPanel.add( scoreboardButton );
        buttonPanel.add( new JLabel( "      Rest reminder after:" ) );
        buttonPanel.add( reminderBox );
        reminderBox.setSelectedIndex( reminderNames.length - 1 );     // 24 hours

        JPanel topPanel = new JPanel( new GridLayout( 2, 1 ) );
        topPanel.setBorder( new CompoundBorder( new MatteBorder( 0, 0, 1, 0, LINE_COLOR ),
                new EmptyBorder( 4, 4, 4, 4 ) ) );
        topPanel.add( settingsPanel );
        topPanel.add( buttonPanel );
        setBigFont( settingsPanel );
        setBigFont( buttonPanel );

        boardPanel.setBorder( new EmptyBorder( 10, 10, 10, 10 ) );
        boardPanel.setBackground( BOARD_COLOR );
        targetPanel.setBorder( new EmptyBorder( 10, 10, 0, 10 ) );
        statusLabel.setHorizontalAlignment( JLabel.CENTER );
        statusLabel.setFont( BOLD_FONT );
        statusLabel.setBorder( new CompoundBorder( new MatteBorder( 1, 0, 0, 0, LINE_COLOR ),
                new EmptyBorder( 10, 0, 10, 0 ) ) );

        frame.getContentPane().add( BorderLayout.NORTH, topPanel );
        frame.getContentPane().add( BorderLayout.CENTER, boardPanel );
        frame.getContentPane().add( BorderLayout.EAST, targetPanel );
        frame.getContentPane().add( BorderLayout.SOUTH, statusLabel );

        newGameButton.addActionListener( this );
        restartButton.addActionListener( this );
        scoreboardButton.addActionListener( this );
        startBox.addActionListener( this );
        reminderBox.addActionListener( this );

        startNewGame();
        frame.setLocationRelativeTo( null );
        frame.setVisible( true );

        // the clock counts playing time and checks the rest reminder
        new ClockThread( this ).start();
    }

    public void actionPerformed( ActionEvent e )
    {
        Object source = e.getSource();

        if ( source == newGameButton )
        {
            startNewGame();
        }
        else if ( source == restartButton )
        {
            restartGame();
        }
        else if ( source == scoreboardButton )
        {
            showScoreboard( "" );
        }
        else if ( source == startBox )
        {
            // hidden moves are only used by Shuffle
            hiddenMovesField.setEditable( isShuffleSelected() );
        }
        else if ( source == reminderBox )
        {
            secondsSinceReminder = 0;       // a new reminder time counts from now
        }
        else
        {
            checkArrowButtons( source );
        }
    }

    // Method to find which arrow button was pressed and make that move:
    private void checkArrowButtons( Object source )
    {
        for ( int c = 0; c < upButtons.length; c++ )
        {
            if ( source == upButtons[c] )
            {
                move( false, c, -1 );
            }
            else if ( source == downButtons[c] )
            {
                move( false, c, 1 );
            }
        }
        for ( int r = 0; r < leftButtons.length; r++ )
        {
            if ( source == leftButtons[r] )
            {
                move( true, r, -1 );
            }
            else if ( source == rightButtons[r] )
            {
                move( true, r, 1 );
            }
        }
    }

    private boolean isShuffleSelected()
    {
        return startBox.getSelectedIndex() == 0;
    }

    // Method to read the settings, check them and create a new puzzle:
    private void startNewGame()
    {
        int rows;
        int cols;
        int hiddenMoves = 0;
        try
        {
            rows = Integer.parseInt( rowsField.getText().trim() );
            cols = Integer.parseInt( colsField.getText().trim() );
            if ( isShuffleSelected() )
            {
                hiddenMoves = Integer.parseInt( hiddenMovesField.getText().trim() );
            }
        }
        catch ( NumberFormatException e )
        {
            JOptionPane.showMessageDialog( frame, "Please enter whole numbers." );
            return;
        }

        if ( rows < 2 || rows > COLORS.length || cols < 2 || cols > 10 )
        {
            JOptionPane.showMessageDialog( frame,
                    "Rows must be between 2 and " + COLORS.length + ", cols between 2 and 10." );
            return;
        }
        if ( isShuffleSelected() && ( hiddenMoves < 1 || hiddenMoves > 500 ) )
        {
            JOptionPane.showMessageDialog( frame, "Hidden moves must be between 1 and 500." );
            return;
        }

        // Polymorphism: the variable has the interface type,
        // the object is a ShuffleStart or a ScrambleStart.
        StartMethod startMethod;
        if ( isShuffleSelected() )
        {
            startMethod = new ShuffleStart( hiddenMoves );
        }
        else
        {
            startMethod = new ScrambleStart();
        }

        game = new Game( rows, cols, startMethod );
        buildBoardPanel( rows, cols );
        buildTargetPanel( rows );
        refreshBoard();
        updateStatus();
        frame.pack();
        frame.repaint();
    }

    // Method to go back to the same starting position:
    private void restartGame()
    {
        game.restart();
        refreshBoard();
        updateStatus();
    }

    // Grid of (rows + 2) x (cols + 2): arrow buttons on the edges, colored cells inside.
    private void buildBoardPanel( int rows, int cols )
    {
        // big tiles for small boards, smaller tiles for big boards
        cellSize = Math.min( MAX_CELL_SIZE, BOARD_PIXELS / ( Math.max( rows, cols ) + 2 ) );

        boardPanel.removeAll();
        boardPanel.setLayout( new GridLayout( rows + 2, cols + 2, 2, 2 ) );
        cellPanels = new JPanel[rows][cols];
        upButtons = new JButton[cols];
        downButtons = new JButton[cols];
        leftButtons = new JButton[rows];
        rightButtons = new JButton[rows];

        for ( int i = 0; i < rows + 2; i++ )
        {
            for ( int j = 0; j < cols + 2; j++ )
            {
                boolean topOrBottom = ( i == 0 || i == rows + 1 );
                boolean leftOrRight = ( j == 0 || j == cols + 1 );

                if ( topOrBottom && leftOrRight )
                {
                    boardPanel.add( new JLabel() );            // empty corner
                }
                else if ( i == 0 )
                {
                    upButtons[j - 1] = makeArrowButton( "↑" );
                    boardPanel.add( upButtons[j - 1] );
                }
                else if ( i == rows + 1 )
                {
                    downButtons[j - 1] = makeArrowButton( "↓" );
                    boardPanel.add( downButtons[j - 1] );
                }
                else if ( j == 0 )
                {
                    leftButtons[i - 1] = makeArrowButton( "←" );
                    boardPanel.add( leftButtons[i - 1] );
                }
                else if ( j == cols + 1 )
                {
                    rightButtons[i - 1] = makeArrowButton( "→" );
                    boardPanel.add( rightButtons[i - 1] );
                }
                else
                {
                    // a JPanel shows its background color, so it works as a colored tile
                    JPanel cell = new JPanel();
                    cell.setBorder( new MatteBorder( 1, 1, 1, 1, BOARD_COLOR ) );
                    cellPanels[i - 1][j - 1] = cell;
                    boardPanel.add( cell );
                }
            }
        }
    }

    // Method to show the solved color order, so players know which row gets which color:
    private void buildTargetPanel( int rows )
    {
        targetPanel.removeAll();
        targetPanel.setLayout( new BorderLayout() );

        JPanel rowsPanel = new JPanel( new GridLayout( rows, 2, 4, 4 ) );
        for ( int r = 0; r < rows; r++ )
        {
            JPanel swatch = new JPanel();
            swatch.setBackground( COLORS[r] );
            swatch.setBorder( new MatteBorder( 1, 1, 1, 1, Color.DARK_GRAY ) );
            JLabel rowLabel = new JLabel( "Row " + ( r + 1 ) + ": " + COLOR_NAMES[r] + "  " );
            rowLabel.setFont( BOLD_FONT );
            rowsPanel.add( rowLabel );
            rowsPanel.add( swatch );
        }

        JLabel title = new JLabel( "Target" );
        title.setFont( BOLD_FONT );
        title.setHorizontalAlignment( JLabel.CENTER );
        title.setBorder( new EmptyBorder( 0, 0, 5, 0 ) );

        JPanel inner = new JPanel( new BorderLayout() );
        inner.setBorder( new CompoundBorder( new MatteBorder( 1, 1, 1, 1, LINE_COLOR ),
                new EmptyBorder( 8, 10, 10, 10 ) ) );
        inner.add( BorderLayout.NORTH, title );
        inner.add( BorderLayout.CENTER, rowsPanel );
        targetPanel.add( BorderLayout.NORTH, inner );     // keep it at the top
    }

    private JButton makeArrowButton( String text )
    {
        JButton button = new JButton( text );
        // the arrow buttons decide the size of every grid cell, so the tiles are square
        button.setPreferredSize( new Dimension( cellSize, cellSize ) );
        button.setFont( new Font( "Arial", Font.BOLD, cellSize / 3 ) );
        button.setMargin( new Insets( 0, 0, 0, 0 ) );     // small buttons still have room for the arrow
        button.setBackground( ARROW_COLOR );
        button.setForeground( ARROW_TEXT_COLOR );
        button.addActionListener( this );
        return button;
    }

    // Method to make one move and check whether the puzzle is solved:
    private void move( boolean isRow, int index, int step )
    {
        if ( game.isSolved() )
        {
            return;      // the game is over: arrows do nothing until New Game or Restart
        }

        if ( isRow )
        {
            game.shiftRow( index, step );
        }
        else
        {
            game.shiftCol( index, step );
        }
        refreshBoard();
        updateStatus();

        if ( game.isSolved() )
        {
            String message = "Solved in " + game.getMoves() + " moves, time "
                    + Game.formatTime( game.getSeconds() );
            if ( !game.countsForScoreboard() )
            {
                message += "\nYou restarted this puzzle, so this result is practice and is not saved."
                        + "\nPress New Game for a new puzzle that counts.";
            }
            else if ( !saveScore() )
            {
                message += "\nThe score could not be saved to " + scoreboard.getFileName() + ".";
            }
            showScoreboard( message );
        }
    }

    // Method to read the player name. A comma would break the file format,
    // so it is replaced before the empty check.
    private String getPlayerName()
    {
        String name = nameField.getText().replace( ",", " " ).trim();
        if ( name.isEmpty() )
        {
            name = "Player";
        }
        return name;
    }

    // Method to save the finished game under the player's name; false if saving failed:
    private boolean saveScore()
    {
        return scoreboard.addScore( getPlayerName(), game.getSetting(), game.getMoves(), game.getSeconds() );
    }

    // Method to show the scoreboard dialog (message lines on top, e.g. "Solved in 7 moves"):
    private void showScoreboard( String message )
    {
        ScoreboardDialog dialog = new ScoreboardDialog( scoreboard, game.getSetting() );
        dialog.show( frame, message );
    }

    // Method called by ClockThread once per second:
    public void tick()
    {
        game.addSecond();
        updateStatus();

        secondsSinceReminder++;
        int choice = reminderBox.getSelectedIndex();
        if ( !reminderShowing && secondsSinceReminder >= reminderSeconds[choice] )
        {
            reminderShowing = true;
            JOptionPane.showMessageDialog( frame, "You have been playing for " + reminderNames[choice]
                    + ". Please take a break!" );
            reminderShowing = false;
            secondsSinceReminder = 0;       // the next reminder counts from when this one was closed
        }
    }

    // Method to redraw the cell colors from the model:
    private void refreshBoard()
    {
        for ( int r = 0; r < game.getRows(); r++ )
        {
            for ( int c = 0; c < game.getCols(); c++ )
            {
                cellPanels[r][c].setBackground( COLORS[game.getCell( r, c )] );
            }
        }
    }

    private void updateStatus()
    {
        String text = "Moves: " + game.getMoves() + "   |   Time: " + Game.formatTime( game.getSeconds() )
                + "   |   " + game.getStartMethod().getDescription();
        statusLabel.setForeground( Color.BLACK );
        if ( game.isSolved() )
        {
            text += "   |   Solved!";
            statusLabel.setForeground( SOLVED_COLOR );
        }
        else if ( game.isRestarted() )
        {
            text += "   |   Practice (restarted)";
        }
        statusLabel.setText( text );
    }

    // Method to give every part of a panel the bigger font (labels bold):
    private void setBigFont( JPanel panel )
    {
        for ( int i = 0; i < panel.getComponentCount(); i++ )
        {
            Component part = panel.getComponent( i );
            if ( part instanceof JLabel )
            {
                part.setFont( BOLD_FONT );
            }
            else
            {
                part.setFont( TEXT_FONT );
            }
        }
    }
}
