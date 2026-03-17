import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Improved GUI for the Grocery Store Simulation.
 * Keeps the same simulation logic, but presents it in a cleaner
 * portfolio-friendly interface.
 */
class SimGUI {

    /**
     * Frame for the GUI
     */
    private JFrame f;

    /**
     * Current simulation
     */
    private GroceryStore store = null;

    /**
     * Panel that holds the visual display of the lanes
     */
    private JPanel displayPanel = null;

    /**
     * Scroll container for the lane display
     */
    private JScrollPane storeScrollPane = null;

    /**
     * Right-side control panel
     */
    private JPanel sidePanel = null;

    /**
     * Whether or not a simulation is currently auto-playing
     */
    private boolean playing = false;

    /**
     * Swing timer used for auto-play
     */
    private Timer playTimer = null;

    /**
     * Seed used by GroceryStore
     */
    private final int seed;

    /**
     * Maximum number of visible spots per row including the arrow slot
     */
    private final int MAX_PERSON_DISPLAY = 10;

    /**
     * Number of checkout lines
     */
    private final int NUM_LINES = 5;

    /**
     * Person card sizing
     */
    private final int PERSON_CARD_WIDTH = 82;
    private final int PERSON_CARD_HEIGHT = 58;

    /**
     * Counter for simulation steps
     */
    private int stepCounts = 0;

    /**
     * Step limit for the simulation
     */
    private final int MAX_STEPS = 480;

    /**
     * GUI components reused during updates
     */
    private ArrowButton[] arrowButtons;
    private PersonButton[][] personButtons;

    private JButton stepButton;
    private JButton resetButton;
    private JButton playButton;

    private JLabel modeValue;
    private JLabel stepValue;
    private JLabel visibleCustomersValue;
    private JLabel busiestLaneValue;
    private JLabel suggestedLaneValue;
    private JLabel seedValue;

    private JTextArea logArea;

    /**
     * Current mode text
     */
    private String currentMode = "Ready";

    /**
     * Colors
     */
    private static final Color APP_BG = new Color(243, 246, 250);
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(220, 226, 232);
    private static final Color TEXT_MAIN = new Color(33, 37, 41);
    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color ACCENT = new Color(46, 125, 218);

    private static final Color EMPTY_SLOT = new Color(248, 249, 251);
    private static final Color HIGH_PATIENCE = new Color(220, 247, 223);
    private static final Color MID_PATIENCE = new Color(255, 244, 214);
    private static final Color LOW_PATIENCE = new Color(255, 230, 204);
    private static final Color CRITICAL_PATIENCE = new Color(255, 219, 219);

    /**
     * Load up the GUI
     *
     * @param seed seed for the random number generator in GroceryStore
     */
    public SimGUI(int seed) {
        this.seed = seed;
        this.arrowButtons = new ArrowButton[NUM_LINES];
        this.personButtons = new PersonButton[NUM_LINES][MAX_PERSON_DISPLAY - 1];

        installLookAndFeel();

        f = new JFrame("Grocery Store Queue Simulation");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(1220, 780);
        f.setMinimumSize(new Dimension(1080, 700));
        f.setLocationRelativeTo(null);

        buildMainLayout();
        makeMenu();
        resetStore();

        f.setVisible(true);
    }

    /**
     * Set a cleaner look and feel
     */
    private void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    /**
     * Build the main frame layout
     */
    private void buildMainLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(16, 16));
        mainPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        mainPanel.setBackground(APP_BG);

        mainPanel.add(buildHeaderPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(16, 0));
        centerPanel.setOpaque(false);

        JPanel storeContainer = new JPanel(new BorderLayout());
        storeContainer.setOpaque(false);
        storeContainer.setBorder(createSectionBorder("Checkout Lanes"));

        storeScrollPane = new JScrollPane();
        storeScrollPane.setBorder(null);
        storeScrollPane.getViewport().setBackground(PANEL_BG);
        storeScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        storeContainer.add(storeScrollPane, BorderLayout.CENTER);

        sidePanel = buildSidePanel();

        centerPanel.add(storeContainer, BorderLayout.CENTER);
        centerPanel.add(sidePanel, BorderLayout.EAST);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buildLogPanel(), BorderLayout.SOUTH);

        f.setContentPane(mainPanel);
    }

    /**
     * Header area
     */
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel title = new JLabel("Grocery Store Queue Simulation");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel(
                "Visualizing queue behavior, recommended lane selection, and live simulation progress"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        return header;
    }

    /**
     * Right side panel with controls and stats
     */
    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(buildControlsPanel());
        panel.add(Box.createVerticalStrut(12));
        panel.add(buildStatsPanel());
        panel.add(Box.createVerticalStrut(12));
        panel.add(buildNotesPanel());

        return panel;
    }

    /**
     * Control buttons
     */
    private JPanel buildControlsPanel() {
        JPanel controlsWrapper = new JPanel(new BorderLayout());
        controlsWrapper.setOpaque(false);
        controlsWrapper.setBorder(createSectionBorder("Controls"));

        JPanel controls = new JPanel(new GridLayout(0, 1, 10, 10));
        controls.setOpaque(false);

        stepButton = new JButton("Step");
        resetButton = new JButton("Reset");
        playButton = new JButton("Play");

        styleSecondaryButton(stepButton);
        styleSecondaryButton(resetButton);
        stylePrimaryButton(playButton);

        stepButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                setMode("Manual Step");
                boolean success = step();
                if (!success) {
                    setMode("Complete");
                }
            }
        });

        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                resetStore();
            }
        });

        playButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                togglePlay();
            }
        });

        controls.add(stepButton);
        controls.add(playButton);
        controls.add(resetButton);

        controlsWrapper.add(controls, BorderLayout.CENTER);
        return controlsWrapper;
    }

    /**
     * Stats area
     */
    private JPanel buildStatsPanel() {
        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.setOpaque(false);
        statsWrapper.setBorder(createSectionBorder("Simulation Stats"));

        JPanel stats = new JPanel();
        stats.setOpaque(false);
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));

        seedValue = createValueLabel("");
        modeValue = createValueLabel("");
        stepValue = createValueLabel("");
        visibleCustomersValue = createValueLabel("");
        busiestLaneValue = createValueLabel("");
        suggestedLaneValue = createValueLabel("");

        stats.add(createStatRow("Seed", seedValue));
        stats.add(Box.createVerticalStrut(10));
        stats.add(createStatRow("Mode", modeValue));
        stats.add(Box.createVerticalStrut(10));
        stats.add(createStatRow("Step", stepValue));
        stats.add(Box.createVerticalStrut(10));
        stats.add(createStatRow("Visible Customers", visibleCustomersValue));
        stats.add(Box.createVerticalStrut(10));
        stats.add(createStatRow("Busiest Visible Lane", busiestLaneValue));
        stats.add(Box.createVerticalStrut(10));
        stats.add(createStatRow("Suggested Lane", suggestedLaneValue));

        statsWrapper.add(stats, BorderLayout.CENTER);
        return statsWrapper;
    }

    /**
     * Notes panel
     */
    private JPanel buildNotesPanel() {
        JPanel notesWrapper = new JPanel(new BorderLayout());
        notesWrapper.setOpaque(false);
        notesWrapper.setBorder(createSectionBorder("Display Notes"));

        JTextArea notes = new JTextArea(
                "• The display shows up to " + (MAX_PERSON_DISPLAY - 1) + " visible customer slots per lane.\n"
                        + "• The arrow marks the currently recommended lane.\n"
                        + "• Card color reflects patience level.\n"
                        + "• The simulation stops after " + MAX_STEPS + " steps."
        );
        notes.setWrapStyleWord(true);
        notes.setLineWrap(true);
        notes.setEditable(false);
        notes.setFocusable(false);
        notes.setOpaque(false);
        notes.setForeground(TEXT_MUTED);
        notes.setFont(new Font("SansSerif", Font.PLAIN, 12));

        notesWrapper.add(notes, BorderLayout.CENTER);
        return notesWrapper;
    }

    /**
     * Bottom log panel
     */
    private JPanel buildLogPanel() {
        JPanel logWrapper = new JPanel(new BorderLayout());
        logWrapper.setOpaque(false);
        logWrapper.setBorder(createSectionBorder("Event Log"));

        logArea = new JTextArea(7, 20);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(PANEL_BG);
        logArea.setForeground(TEXT_MAIN);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL_BG);

        logWrapper.add(scroll, BorderLayout.CENTER);
        return logWrapper;
    }

    /**
     * Makes the menu for the simulation
     */
    public void makeMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Simulation");

        JMenuItem reset = new JMenuItem("Reset");
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                resetStore();
            }
        });

        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                System.exit(0);
            }
        });

        menu.add(reset);
        menu.addSeparator();
        menu.add(exit);

        menuBar.add(menu);
        f.setJMenuBar(menuBar);
    }

    /**
     * Makes the improved store panel
     */
    public void makeStorePanel() {
        if (store == null) return;

        displayPanel = new JPanel(new GridBagLayout());
        displayPanel.setBackground(PANEL_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        for (int l = 0; l < NUM_LINES; l++) {
            JPanel lanePanel = new JPanel(new BorderLayout(12, 0));
            lanePanel.setBackground(new Color(252, 253, 255));
            lanePanel.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_COLOR, 1, true),
                    new EmptyBorder(10, 12, 10, 12)
            ));

            JLabel laneLabel = new JLabel("Lane " + (l + 1));
            laneLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            laneLabel.setForeground(TEXT_MAIN);
            laneLabel.setPreferredSize(new Dimension(80, PERSON_CARD_HEIGHT));

            JPanel queuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            queuePanel.setOpaque(false);

            ArrowButton arrow = new ArrowButton(l + 1);
            arrowButtons[l] = arrow;
            queuePanel.add(arrow);

            for (int p = 1; p < MAX_PERSON_DISPLAY; p++) {
                PersonButton b = new PersonButton(l + 1, p);
                personButtons[l][p - 1] = b;
                queuePanel.add(b);
            }

            lanePanel.add(laneLabel, BorderLayout.WEST);
            lanePanel.add(queuePanel, BorderLayout.CENTER);

            gbc.gridy = l;
            displayPanel.add(lanePanel, gbc);
        }

        storeScrollPane.setViewportView(displayPanel);
        displayPanel.revalidate();
        displayPanel.repaint();
    }

    /**
     * Toggle auto-play
     */
    private void togglePlay() {
        if (playing) {
            stopPlaying(true);
        } else {
            startPlaying();
        }
    }

    /**
     * Start auto-play
     */
    private void startPlaying() {
        if (playing) return;

        playing = true;
        setMode("Auto Play");
        updateButtonState();
        log("Auto-play started.");

        if (playTimer == null) {
            playTimer = new Timer(250, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    boolean success = step();
                    if (!success) {
                        stopPlaying(false);
                        setMode("Complete");
                        updateButtonState();
                    }
                }
            });
        }

        playTimer.start();
    }

    /**
     * Stop auto-play
     */
    private void stopPlaying(boolean writeToLog) {
        playing = false;
        if (playTimer != null) {
            playTimer.stop();
        }
        if (!"Complete".equals(currentMode)) {
            currentMode = "Paused";
        }
        updateButtonState();

		if(store != null){
			updateStats();
		}

        if (writeToLog && logArea != null) {
            log("Auto-play stopped.");
        }
    }

    /**
     * Update button states based on current mode
     */
    private void updateButtonState() {
        stepButton.setEnabled(!playing);
        resetButton.setEnabled(!playing);
        playButton.setText(playing ? "Pause" : "Play");
    }

    /**
     * Calls the step button on the simulation and updates the GUI
     *
     * @return whether or not the simulation was able to step
     */
    public boolean step() {
        if (stepCounts >= MAX_STEPS) {
            log("Maximum number of steps reached.");
            return false;
        }

        store.simulate(1);

        for (int y = 0; y < NUM_LINES; y++) {
            arrowButtons[y].update();
            for (int x = 0; x < MAX_PERSON_DISPLAY - 1; x++) {
                personButtons[y][x].update();
            }
        }

        stepCounts++;
        updateStats();

        log("Step " + stepCounts + " completed. Suggested lane: " + store.lines.element().getId());

        if (stepCounts >= MAX_STEPS) {
            setMode("Complete");
        }

        return true;
    }

    /**
     * Load a new simulation
     */
    public void resetStore() {
		playing = false;

		if(playTimer != null){
			playTimer.stop();
		}

		store = new GroceryStore(NUM_LINES, this.seed);
		stepCounts = 0;
		currentMode = "Ready";

		makeStorePanel();
		updateButtonState();
		updateStats();

		if(logArea != null){
			logArea.setText("");
			log("Simulation reset.");
			log("Seed: " + seed);
			log("Ready to begin.");
		}
    }

    /**
     * Update the stats panel
     */
    private void updateStats() {

		if (seedValue == null || modeValue == null || stepValue == null
            || visibleCustomersValue == null || busiestLaneValue == null
            || suggestedLaneValue == null) {
        return;
    }

    seedValue.setText(String.valueOf(seed));
    modeValue.setText(currentMode);

    if (store == null) {
        stepValue.setText("0 / " + MAX_STEPS);
        visibleCustomersValue.setText("0");
        busiestLaneValue.setText("-");
        suggestedLaneValue.setText("-");
        return;
    }

        int visibleCustomers = 0;
        int busiestLane = 1;
        int busiestCount = -1;

        for (int line = 1; line <= NUM_LINES; line++) {
            int count = 0;
            for (int place = 1; place < MAX_PERSON_DISPLAY; place++) {
                int items = store.getPersonItems(line, place);
                if (items >= 0) {
                    visibleCustomers++;
                    count++;
                }
            }

            if (count > busiestCount) {
                busiestCount = count;
                busiestLane = line;
            }
        }

        seedValue.setText(String.valueOf(seed));
        modeValue.setText(currentMode);
        stepValue.setText(stepCounts + " / " + MAX_STEPS);
        visibleCustomersValue.setText(String.valueOf(visibleCustomers));
        busiestLaneValue.setText("Lane " + busiestLane + " (" + busiestCount + ")");
        suggestedLaneValue.setText("Lane " + store.lines.element().getId());
    }

    /**
     * Set mode and refresh stats
     */
    private void setMode(String mode) {
        currentMode = mode;
        updateStats();
    }

    /**
     * Add a line to the log area and cap log size
     */
    private void log(String message) {
        logArea.append("• " + message + "\n");

        while (logArea.getLineCount() > 120) {
            try {
                int end = logArea.getLineEndOffset(0);
                logArea.replaceRange("", 0, end);
            } catch (Exception ignored) {
                break;
            }
        }

        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    /**
     * Create a titled border for sections
     */
    private Border createSectionBorder(String title) {
        TitledBorder titled = BorderFactory.createTitledBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                title
        );
        titled.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
        titled.setTitleColor(TEXT_MAIN);

        return new CompoundBorder(titled, new EmptyBorder(10, 10, 10, 10));
    }

    /**
     * Create a value label for the stats panel
     */
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(TEXT_MAIN);
        return label;
    }

    /**
     * Create a row in the stats panel
     */
    private JPanel createStatRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_MUTED);

        row.add(label, BorderLayout.NORTH);
        row.add(valueLabel, BorderLayout.CENTER);
        return row;
    }

    /**
     * Style primary button
     */
    private void stylePrimaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(ACCENT);
        button.setForeground(Color.BLACK);
        button.setOpaque(true);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBorder(new CompoundBorder(
                new LineBorder(ACCENT.darker(), 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Style secondary button
     */
    private void styleSecondaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(PANEL_BG);
        button.setForeground(TEXT_MAIN);
        button.setOpaque(true);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Returns a display emoji based on patience level
     */
    private String getPatienceEmoji(int patience) {
        int cp = 0x1F600; // grinning face

        if (patience < 51 && patience > 40) {
            cp = 0x1F642; // slightly smiling face
        } else if (patience < 41 && patience > 30) {
            cp = 0x1F928; // face with raised eyebrow
        } else if (patience < 31 && patience > 20) {
            cp = 0x1F61F; // worried face
        } else if (patience < 21 && patience > 10) {
            cp = 0x1F914; // thinking face
        } else if (patience < 11 && patience > 0) {
            cp = 0x1F620; // angry face
        } else if (patience == 0) {
            cp = 0x1F621; // pouting face
        }

        return new String(Character.toChars(cp));
    }

    /**
     * Returns a card color based on patience
     */
    private Color getPatienceColor(int patience) {
        if (patience > 40) {
            return HIGH_PATIENCE;
        } else if (patience > 25) {
            return MID_PATIENCE;
        } else if (patience > 10) {
            return LOW_PATIENCE;
        } else {
            return CRITICAL_PATIENCE;
        }
    }

    /**
     * Main method to run the simulation with GUI
     *
     * @param args [0] = the seed for the store's random number generator
     */
    public static void main(String[] args) {
        int parsedSeed = 42;

        if (args.length > 0) {
            try {
                parsedSeed = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid seed provided. Using default seed 42.");
            }
        }

        final int finalSeed = parsedSeed;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new SimGUI(finalSeed);
            }
        });
    }

    /**
     * Inner class representing the lane recommendation arrow
     */
    class ArrowButton extends JButton {
        private int line;

        public ArrowButton(int line) {
            super("");
            this.line = line;

            setPreferredSize(new Dimension(42, PERSON_CARD_HEIGHT));
            setFocusPainted(false);
            setBorder(new LineBorder(BORDER_COLOR, 1, true));
            setBackground(EMPTY_SLOT);
            setOpaque(true);
            setFont(new Font("SansSerif", Font.BOLD, 18));
            setForeground(TEXT_MUTED);
            setEnabled(false);

            update();
        }

        public void update() {
            int bestId = store.lines.element().getId();

            if (bestId == this.line) {
                setText("\u279C");
                setForeground(ACCENT);
                setBackground(new Color(232, 241, 253));
                setBorder(new LineBorder(ACCENT, 2, true));
            } else {
                setText("");
                setForeground(TEXT_MUTED);
                setBackground(EMPTY_SLOT);
                setBorder(new LineBorder(BORDER_COLOR, 1, true));
            }
        }
    }

    /**
     * Inner class representing a single visible customer slot in line
     */
    class PersonButton extends JButton {
        private int place;
        private int line;

        public PersonButton(int line, int place) {
            super("");
            this.line = line;
            this.place = place;

            setPreferredSize(new Dimension(PERSON_CARD_WIDTH, PERSON_CARD_HEIGHT));
            setFocusPainted(false);
            setBorder(new LineBorder(BORDER_COLOR, 1, true));
            setOpaque(true);
            setBackground(EMPTY_SLOT);
            setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            setMargin(new Insets(0, 0, 0, 0));
            setEnabled(false);

            update();
        }

        public void update() {
            int numItems = store.getPersonItems(line, place);
            int patience = store.getPersonPatience(line, place);

            if (numItems < 0) {
                setText("<html><center><span style='color:#9AA4AF;'>Empty</span></center></html>");
                setBackground(EMPTY_SLOT);
                setBorder(new LineBorder(BORDER_COLOR, 1, true));
                setToolTipText("Lane " + line + " • Position " + place + " • Empty");
            } else {
                String emoji = getPatienceEmoji(patience);
                setBackground(getPatienceColor(patience));

                if (patience <= 10) {
                    setBorder(new LineBorder(new Color(220, 53, 69), 2, true));
                } else {
                    setBorder(new LineBorder(BORDER_COLOR, 1, true));
                }

                setText(
                        "<html><center><b>[" + numItems + "]</b><br>"
                                + "<span style='font-size:16px;'>" + emoji + "</span></center></html>"
                );

                setToolTipText(
                        "Lane " + line
                                + " • Position " + place
                                + " • Items: " + numItems
                                + " • Patience: " + patience
                );
            }
        }
    }
}