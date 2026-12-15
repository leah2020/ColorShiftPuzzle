// ScoreboardDialog: shows the saved games of one setting, best first.

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;

public class ScoreboardDialog implements ActionListener
{
    private static final int VISIBLE_ROWS = 10;     // more games: scroll down
    private static final int TABLE_WIDTH = 540;
    private static final Font TITLE_FONT = new Font( "Arial", Font.BOLD, 15 );
    private static final Font TEXT_FONT = new Font( "Arial", Font.PLAIN, 14 );

    private Scoreboard scoreboard;
    private ArrayList<GameSetting> settings;
    private JComboBox<String> settingBox = new JComboBox<String>();
    private JLabel tableTitle = new JLabel();
    private JPanel tablePanel = new JPanel( new BorderLayout() );

    // Constructor: current = the setting of the open game
    public ScoreboardDialog( Scoreboard scoreboard, GameSetting current )
    {
        this.scoreboard = scoreboard;

        // all settings with games; the current one goes first
        settings = scoreboard.getSettings();
        if ( indexOfSetting( current ) == -1 )
        {
            settings.add( 0, current );
        }
        int selected = indexOfSetting( current );

        for ( int i = 0; i < settings.size(); i++ )
        {
            GameSetting setting = settings.get( i );
            settingBox.addItem( setting.getDescription() + "   (" + gamesText( scoreboard.countGames( setting ) ) + ")" );
        }
        settingBox.setFont( TEXT_FONT );
        settingBox.setSelectedIndex( selected );
        settingBox.addActionListener( this );     // after setSelectedIndex, so it does not fire now

        tableTitle.setFont( TITLE_FONT );
        showGames( settings.get( selected ) );
    }

    // Method to show the dialog, with the message on top:
    public void show( JFrame owner, String message )
    {
        // message lines
        JPanel messagePanel = new JPanel( new GridLayout( 0, 1 ) );
        String[] lines = message.split( "\n" );
        for ( int i = 0; i < lines.length; i++ )
        {
            if ( !lines[i].isEmpty() )
            {
                JLabel line = new JLabel( lines[i] );
                line.setFont( TEXT_FONT );
                messagePanel.add( line );
            }
        }

        // "Setting: [list]"
        JPanel settingPanel = new JPanel( new FlowLayout( FlowLayout.LEFT, 0, 0 ) );
        JLabel settingLabel = new JLabel( "Setting:  " );
        settingLabel.setFont( TITLE_FONT );
        settingPanel.add( settingLabel );
        settingPanel.add( settingBox );
        settingPanel.setBorder( new EmptyBorder( 6, 0, 8, 0 ) );

        JPanel header = new JPanel( new BorderLayout() );
        header.add( BorderLayout.NORTH, messagePanel );
        header.add( BorderLayout.CENTER, settingPanel );
        header.add( BorderLayout.SOUTH, tableTitle );

        // file location at the bottom
        File scoresFile = new File( scoreboard.getFileName() );
        JLabel fileLabel = new JLabel( "Scores file: " + scoresFile.getAbsolutePath() );
        fileLabel.setFont( new Font( "Arial", Font.PLAIN, 12 ) );
        fileLabel.setBorder( new EmptyBorder( 8, 0, 0, 0 ) );

        JPanel panel = new JPanel( new BorderLayout() );
        panel.add( BorderLayout.NORTH, header );
        panel.add( BorderLayout.CENTER, tablePanel );
        panel.add( BorderLayout.SOUTH, fileLabel );
        JOptionPane.showMessageDialog( owner, panel, "Scoreboard", JOptionPane.PLAIN_MESSAGE );
    }

    // a new setting was chosen
    public void actionPerformed( ActionEvent e )
    {
        showGames( settings.get( settingBox.getSelectedIndex() ) );
    }

    // Method to show the games of one setting in the table:
    private void showGames( GameSetting setting )
    {
        ArrayList<ScoreEntry> games = scoreboard.getRanking( setting );
        if ( games.isEmpty() )
        {
            tableTitle.setText( "No games saved yet for this setting" );
        }
        else
        {
            tableTitle.setText( "All games, best first:  " + setting.getDescription() );
        }

        String[] columnNames = { "Rank", "Player", "Moves", "Time", "Date" };
        String[][] data = new String[games.size()][5];
        for ( int i = 0; i < games.size(); i++ )
        {
            ScoreEntry entry = games.get( i );
            data[i][0] = "" + ( i + 1 );
            data[i][1] = entry.getName();
            data[i][2] = "" + entry.getMoves();
            data[i][3] = Game.formatTime( entry.getSeconds() );
            data[i][4] = entry.getPlayedAt();
        }
        JTable table = new JTable( data, columnNames );
        table.setEnabled( false );     // read only
        table.setFont( TEXT_FONT );
        table.setRowHeight( 22 );
        int[] widths = { 50, 180, 70, 70, 170 };
        for ( int i = 0; i < widths.length; i++ )
        {
            table.getColumnModel().getColumn( i ).setPreferredWidth( widths[i] );
        }
        // room for 10 rows
        table.setPreferredScrollableViewportSize( new Dimension( TABLE_WIDTH, table.getRowHeight() * VISIBLE_ROWS ) );

        tablePanel.removeAll();
        tablePanel.add( BorderLayout.CENTER, new JScrollPane( table ) );
        tablePanel.revalidate();
        tablePanel.repaint();
    }

    // Method to find a setting in the list; -1 if it is not in it:
    private int indexOfSetting( GameSetting setting )
    {
        for ( int i = 0; i < settings.size(); i++ )
        {
            if ( settings.get( i ).isSameAs( setting ) )
            {
                return i;
            }
        }
        return -1;
    }

    // Method to write a number of games, e.g. "1 game", "5 games":
    private String gamesText( int count )
    {
        if ( count == 1 )
        {
            return "1 game";
        }
        return count + " games";
    }
}
