package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.awt.image.ColorConvertOp;
import java.util.ArrayList;
import java.util.List;
import java.awt.color.ColorSpace;
import file.FileHandler;
import file.PlayerData;

import logic.GameModes.*;
import logic.GameManaging.*;
import logic.PlayerParts.*;
import logic.CardParts.*;

public class BlackJackFrame extends JFrame {
    private final Font bigFont = new Font("Times New Roman", Font.BOLD, 40);
    private final Font midFont = new Font("Times New Roman", Font.BOLD, 20);
    private final Color gold = new Color(255, 215, 0);
    private final Color green = new Color(53,101,77);
    private final Color errorRed = new Color(255, 110, 110);
    private final Color disabledGray = new Color(70, 70, 70);
    private static final int START_CHIPS = 1000;

    private GameController gc;

    //screen switching: "MENU" <-> "GAME"
    private final CardLayout screens = new CardLayout();
    private final JPanel root = new JPanel(screens);

    //game screen elements refreshed by refresh()
    private JPanel dealerCardsJPanel;
    private JPanel playerCardsJPanel;
    private JLabel balanceLabel;
    private JLabel modeLabel;
    private JLabel messageLabel;
    private JLabel betLabel;
    private JTextField betField;
    private final List<JButton> betButtons = new ArrayList<>();
    private JButton doubleButton, hitButton, standButton, splitButton, switchButton;
    private JButton dealButton, menuButton;

    //automatic next round after a short pause
    private static final int NEXT_ROUND_SECONDS = 3;
    private final Timer nextRoundTimer = new Timer(750, e -> tickNextRound());
    private int countdown;
    private int lastBet = 0; //starting bet of the previous round, placed again automatically

    //saved players: name -> balance + Endless stats
    private final FileHandler db = new FileHandler("players.dat");
    private PlayerData current; //the saved record of the player who is playing now

    //returns false if the mode is not implemented yet (nothing changes then)
    private boolean setGameLogic(String str){
        if(str.equals("NORMAL")){
            gc.setGameLogic(new ClassicGameLogic());
        }else if(str.equals("SPANISH")){
            gc.setGameLogic(new SpanishGame());
        }else if(str.equals("SWITCH")){
            gc.setGameLogic(new SwitchGame());
        }else if(str.equals("ENDLESS")){
            gc.setGameLogic(new EndlessMode(current.getEndlessWins(), current.getEndlessStreak()));
        }else{
            return false;
        }
        return true;
    }

    //short rule summary shown under the mode selector
    private String rulesText(String mode){
        switch(mode){
            case "NORMAL":  return "Classic rules · Blackjack pays 3:2 · Double on 2 cards";
            case "SPANISH": return "No 10s in deck · Double on any cards · Your 21 beats the dealer's 21 (not a blackjack) · 5/6/7-card 21 pays 3:2 / 2:1 / 3:1";
            case "SWITCH":  return "Two hands, equal bets · Swap the 2nd cards once · Blackjack pays 1:1 · Dealer 22 pushes";
            case "ENDLESS": return "Win streaks raise your payout · Every 5th win grows the multiplier · A loss resets the streak";
            default:        return "Coming soon";
        }
    }


    public BlackJackFrame() {

        setTitle("BlackJack");
        setSize(1200, 675);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveProgress();
            }
        });
        
        //background image
        ImageIcon ii = icon("pictures/table.jpg");
        JLabel bg = new JLabel(ii);
        bg.setLayout(new BorderLayout(10,10));
        setContentPane(bg);

        //main things
        root.setOpaque(false);
        JPanel menu = this.createMenu();
        menu.setOpaque(false);
        JPanel game = this.createGame();
        game.setOpaque(false);
        root.add(menu, "MENU");
        root.add(game, "GAME");
        add(root);
        screens.show(root, "MENU");
    }

    private JPanel createMenu() {
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);

        JPanel northJPanel = new JPanel(new FlowLayout());
        northJPanel.setOpaque(false);


        JPanel centerJPanel = new JPanel(new GridBagLayout());
        centerJPanel.setOpaque(false);

        JButton playButton = this.initImageButton("PLAY", 300, 149);
        playButton.setPreferredSize(new Dimension(300, 160));
        centerJPanel.add(playButton);
        JButton loadButton = this.initImageButton("LOAD", 300, 149);
        loadButton.setPreferredSize(new Dimension(300, 160));
        centerJPanel.add(loadButton);


        JPanel southJPanel = new JPanel();
        southJPanel.setLayout(new BoxLayout(southJPanel, BoxLayout.Y_AXIS));
        southJPanel.setOpaque(false);

        JPanel comboRow = new JPanel(new FlowLayout());
        comboRow.setOpaque(false);

        //mode selection
        String[] modes = {"NORMAL","SPANISH", "SWITCH", "ENDLESS"};
        JComboBox<String> modeList = new JComboBox<>(modes);
        modeList.setForeground(gold);
        modeList.setBackground(green);
        modeList.setPreferredSize(new Dimension(300,100));
        modeList.setFont(new Font("Times New Roman", Font.BOLD, 25));


        comboRow.add(modeList);

        //rules of the selected mode
        JLabel rules = new JLabel(rulesText((String) modeList.getSelectedItem()), SwingConstants.CENTER);
        rules.setFont(new Font("Times New Roman", Font.BOLD, 18));
        rules.setForeground(gold);
        rules.setAlignmentX(Component.CENTER_ALIGNMENT);
        modeList.addActionListener(e -> rules.setText(rulesText((String) modeList.getSelectedItem())));

        //player name: known name -> saved balance, new name -> new record
        JPanel nameRow = new JPanel(new FlowLayout());
        nameRow.setOpaque(false);
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(midFont);
        nameLabel.setForeground(gold);
        JTextField nameField = new JTextField(15);
        nameField.setFont(midFont);
        nameField.setOpaque(false);
        nameField.setForeground(gold);
        nameField.setCaretColor(gold);
        nameField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, gold));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameRow.add(nameLabel);
        nameRow.add(nameField);

        southJPanel.add(nameRow);
        southJPanel.add(comboRow);
        southJPanel.add(rules);
        southJPanel.add(Box.createVerticalStrut(10));

        ActionListener play = e -> startGame(nameField.getText(), (String) modeList.getSelectedItem());
        playButton.addActionListener(play);
        nameField.addActionListener(play); //Enter in the name field
        loadButton.addActionListener(e -> showLoadDialog(nameField, modeList));
        

        

        main.add(centerJPanel, BorderLayout.CENTER);
        main.add(northJPanel, BorderLayout.NORTH);
        main.add(southJPanel, BorderLayout.SOUTH);
        return main;
    }

    private JPanel createGame(){
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);

        //betting panel
        main.add(this.createBetPanel(),BorderLayout.EAST);

        //cards panel (filled by refresh)
        playerCardsJPanel = new JPanel(new FlowLayout());
        playerCardsJPanel.setPreferredSize(new Dimension(1000,200));
        playerCardsJPanel.setOpaque(false);
        main.add(playerCardsJPanel, BorderLayout.SOUTH);

        //dealer cards (filled by refresh)
        dealerCardsJPanel = new JPanel(new FlowLayout());
        dealerCardsJPanel.setPreferredSize(new Dimension(1000,200));
        dealerCardsJPanel.setOpaque(false);
        main.add(dealerCardsJPanel, BorderLayout.CENTER);

        //deck + menu/balance + messages
        main.add(this.createInfoPanel(), BorderLayout.NORTH);

        //hit, double... buttons
        JPanel westJPanel = new JPanel(new FlowLayout());
        westJPanel.setPreferredSize(new Dimension(250,0));
        westJPanel.setOpaque(false);
        westJPanel.setBorder(null);

        doubleButton = this.initImageButton("DOUBLE");
        hitButton = this.initImageButton("HIT");
        standButton = this.initImageButton("STAND");
        splitButton = this.initImageButton("SPLIT");
        switchButton = this.initImageButton("SWITCH"); //only visible in SWITCH mode
        dealButton = this.initImageButton("DEAL");

        doubleButton.addActionListener(e -> refresh(gc.doubleDown() ? null
                : gc.getModeName().equals("SPANISH") ?"Can't double: enough funds needed."
                : "Can't double: 2 cards and enough funds needed."));
        hitButton.addActionListener(e -> { gc.hit(); refresh(null); });
        standButton.addActionListener(e -> { gc.stand(); refresh(null); });
        splitButton.addActionListener(e -> refresh(gc.split() ? null : "Can't split: a pair and enough funds needed."));
        switchButton.addActionListener(e -> refresh(gc.switchCards() ? null : "Can't switch now."));
        dealButton.addActionListener(e -> {
            lastBet = player().getHands().getFirst().getBet(); //per hand, raiseBet puts it on every hand
            refresh(gc.startRound() ? null : "Place a bet first!");
        });

        westJPanel.add(doubleButton);
        westJPanel.add(hitButton);
        westJPanel.add(standButton);
        westJPanel.add(splitButton);
        westJPanel.add(switchButton);
        westJPanel.add(dealButton);

        main.add(westJPanel, BorderLayout.WEST);


        return main;
    }

    //LOAD
    private void showLoadDialog(JTextField nameField, JComboBox<String> modeList){
        List<PlayerData> saved = new ArrayList<>(db.getPlayers().values());
        if(saved.isEmpty()){
            JOptionPane.showMessageDialog(this, "There are no saved players yet.", "Load a game", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultListModel<PlayerData> model = new DefaultListModel<>();
        model.addAll(saved);
        JList<PlayerData> savedPlayers = new JList<>(model);
        savedPlayers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        savedPlayers.setSelectedIndex(0);
        savedPlayers.setFont(midFont);
        //each row: original name + balance (the map keys are lowercase, so they are not shown)
        savedPlayers.setCellRenderer(new DefaultListCellRenderer(){
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focused){
                PlayerData p = (PlayerData) value;
                return super.getListCellRendererComponent(list, p.getName() + "  -  " + p.getBalance() + " chips", index, selected, focused);
            }
        });

        JScrollPane scroll = new JScrollPane(savedPlayers);
        scroll.setPreferredSize(new Dimension(300, 250));
        JPanel content = new JPanel(new BorderLayout(0, 5));
        content.add(new JLabel("Choose a player, then press OK:"), BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        //delete: removes the selected player from the file (and drops the game if it was theirs)
        JButton deleteButton = new JButton("delete");
        deleteButton.addActionListener(e -> {
            PlayerData chosen = savedPlayers.getSelectedValue();
            if(chosen == null) return;
            int sure = JOptionPane.showConfirmDialog(content, "Delete " + chosen.getName() + "? This cannot be undone.",
                    "Delete player", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(sure != JOptionPane.YES_OPTION) return;

            //the last played game still points to this record -> drop it, so saveProgress() won't use it
            if(chosen == current){
                gc = null;
                current = null;
                lastBet = 0;
            }
            if(nameField.getText().trim().equalsIgnoreCase(chosen.getName())) nameField.setText("");
            db.remove(chosen.getName());
            model.removeElement(chosen);

            if(model.isEmpty()){
                SwingUtilities.getWindowAncestor(content).dispose(); //nothing left to load -> close the dialog
            }else{
                savedPlayers.setSelectedIndex(0);
            }
        });
        content.add(deleteButton, BorderLayout.SOUTH);

        int answer = JOptionPane.showConfirmDialog(this, content, "Load a game",JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        PlayerData chosen = savedPlayers.getSelectedValue();
        if(answer != JOptionPane.OK_OPTION || chosen == null) return;

        nameField.setText(chosen.getName());
        startGame(chosen.getName(), (String) modeList.getSelectedItem());
    }

    //north part of the game screen: menu button + balance + deck + messages
    private JPanel createInfoPanel(){
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(250, 0));
        menuButton = this.initButton("menu");
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuButton.addActionListener(e -> {
            nextRoundTimer.stop(); //restarted by refresh() when coming back
            saveProgress();
            screens.show(root, "MENU");
        });
        balanceLabel = new JLabel("Balance: 0");
        balanceLabel.setFont(midFont);
        balanceLabel.setForeground(gold);
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        modeLabel = new JLabel("Mode: "); //gc does not exist yet, refresh() fills it in
        modeLabel.setFont(midFont);
        modeLabel.setForeground(gold);
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        left.add(Box.createVerticalGlue());
        left.add(menuButton);
        left.add(Box.createVerticalStrut(10));
        left.add(balanceLabel);
        left.add(Box.createVerticalStrut(5));
        left.add(modeLabel);
        left.add(Box.createVerticalGlue());

        //deck
        JPanel deckJPanel = new JPanel(new FlowLayout());
        deckJPanel.add(showCard(null));
        deckJPanel.setOpaque(false);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
        messageLabel.setForeground(gold);
        messageLabel.setPreferredSize(new Dimension(250, 0));

        north.add(left, BorderLayout.WEST);
        north.add(deckJPanel, BorderLayout.CENTER);
        north.add(messageLabel, BorderLayout.EAST);
        return north;
    }

    private JLabel showCard(Card c){
        return showCard(c, 150, 160);
    }

    private JLabel showCard(Card c, int width, int height){
        String file;
        if(c == null){
            file = "pictures/cards/card_back.png";
        }else{
            String colour = c.getCardColour().toString().toLowerCase();
            String name = c.getCardName().toLowerCase();
            file = "pictures/cards/card_" + colour+"_" + name +".png";
        }
        ImageIcon i = icon(file);
        ImageIcon ii = new ImageIcon(i.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
        JLabel product = new JLabel(ii);
        product.setSize(100,160);
        return product;
    }

    private JPanel createBetPanel(){
            JPanel betJPanel = new JPanel();
            betJPanel.setLayout(new BoxLayout(betJPanel, BoxLayout.Y_AXIS));
            betJPanel.setPreferredSize(new Dimension(250, 0));
            betJPanel.setOpaque(false);
            
            //whole bet
            JLabel bet = new JLabel("Current bet: 0"); //value set by refresh()
            betLabel = bet;
            bet.setPreferredSize(new Dimension(250, 25));
            bet.setMaximumSize(new Dimension(250, 25));
            bet.setFont(new Font("Times New Roman", Font.BOLD, 20));
            bet.setForeground(gold);
            bet.setBackground(green);
            bet.setHorizontalAlignment(SwingConstants.CENTER);
            bet.setAlignmentX(Component.CENTER_ALIGNMENT);

            //betting buttons...
            ImageIcon bet5i = icon("pictures/chips/Chip2.png");
            Image bet5im = bet5i.getImage().getScaledInstance(70, 70, Image.SCALE_DEFAULT);
            JButton bet5 = new JButton(new ImageIcon(bet5im));
            
            bet5.setPreferredSize(new Dimension(70,70));
            bet5.setOpaque(false);
            bet5.setBorderPainted(false);
            bet5.setFocusPainted(false);
            bet5.setContentAreaFilled(false);

            

            ImageIcon bet25i = icon("pictures/chips/Chip3.png");
            Image bet25im = bet25i.getImage().getScaledInstance(70, 70, Image.SCALE_DEFAULT);
            JButton bet25 = new JButton(new ImageIcon(bet25im));

            bet25.setPreferredSize(new Dimension(70,70));
            bet25.setOpaque(false);
            bet25.setBorderPainted(false);
            bet25.setFocusPainted(false);
            bet25.setContentAreaFilled(false);

            

            ImageIcon bet50i = icon("pictures/chips/Chip4.png");
            Image bet50im = bet50i.getImage().getScaledInstance(70, 70, Image.SCALE_DEFAULT);
            JButton bet50 = new JButton(new ImageIcon(bet50im));
            
            bet50.setPreferredSize(new Dimension(70,70));
            bet50.setOpaque(false);
            bet50.setBorderPainted(false);
            bet50.setFocusPainted(false);
            bet50.setContentAreaFilled(false);
            
            

            ImageIcon bet100i = icon("pictures/chips/Chip5.png");
            Image bet100im = bet100i.getImage().getScaledInstance(70, 70, Image.SCALE_DEFAULT);
            JButton bet100 = new JButton(new ImageIcon(bet100im));
            
            bet100.setPreferredSize(new Dimension(70,70));
            bet100.setOpaque(false);
            bet100.setBorderPainted(false);
            bet100.setFocusPainted(false);
            bet100.setContentAreaFilled(false);

            //left click raises, right click lowers the bet
            initChip(bet5, 5);
            initChip(bet25, 25);
            initChip(bet50, 50);
            initChip(bet100, 100);


            //custom bet button
            ImageIcon cbeti = icon("pictures/chips/emptychip.png");
            Image cbetim = cbeti.getImage().getScaledInstance(64, 64, Image.SCALE_DEFAULT);
            JButton customBet = new JButton(new ImageIcon(cbetim));
            customBet.setPreferredSize(new Dimension(64, 64));
            customBet.setMaximumSize(new Dimension(64, 64));
            customBet.setMargin(new Insets(0, 0, 0, 0));
            customBet.setOpaque(false);
            customBet.setBorderPainted(false);
            customBet.setFocusPainted(false);
            customBet.setContentAreaFilled(false);

            JTextField betnum = new JTextField("Bet here!");
            betnum.setOpaque(false);
            betnum.setFont(new Font("Times New Roman", Font.BOLD, 16));
            betnum.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, gold));
            betnum.setHorizontalAlignment(SwingConstants.CENTER);
            betnum.setPreferredSize(new Dimension(100, 28));
            betnum.setMaximumSize(new Dimension(100, 28));
            betnum.setForeground(gold);
            betnum.setCaretColor(gold);
            betField = betnum;
            initCustomChip(customBet, betnum);

            JPanel customPanel = new JPanel();
            customPanel.setLayout(new BoxLayout(customPanel, BoxLayout.X_AXIS));
            customPanel.setOpaque(false);
            customPanel.setMaximumSize(new Dimension(220, 64));

            customPanel.add(Box.createHorizontalGlue());
            customPanel.add(customBet);
            customPanel.add(Box.createHorizontalStrut(10));
            customPanel.add(betnum);
            customPanel.add(Box.createHorizontalGlue());

            //for the fix chips 2x2
            JPanel fixedChipsPanel = new JPanel(new GridLayout(2, 2, 10, 6));
            fixedChipsPanel.setOpaque(false);
            fixedChipsPanel.setMaximumSize(new Dimension(150, 146));
            fixedChipsPanel.add(bet5);
            fixedChipsPanel.add(bet25);
            fixedChipsPanel.add(bet50);
            fixedChipsPanel.add(bet100);


            //assembly
            betJPanel.add(Box.createVerticalGlue());
            betJPanel.add(fixedChipsPanel);
            betJPanel.add(Box.createVerticalStrut(6));
            betJPanel.add(customPanel);
            betJPanel.add(Box.createVerticalStrut(6));
            betJPanel.add(bet);
            betJPanel.add(Box.createVerticalGlue());

        return betJPanel;
    } 

    private JButton initButton(String str){
        JButton b = new JButton(str);
        b.setBackground(green);
        b.setFont(midFont);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110,60));
        //active: green + gold text, inactive: dark gray
        b.setForeground(gold);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addPropertyChangeListener("enabled", e -> b.setBackground(b.isEnabled() ? green : disabledGray));
        return b;
    }

    //loads an image from the classpath (works from a jar too),
    //falls back to the src folder when the pictures were not copied next to the classes
    private ImageIcon icon(String path){
        java.net.URL url = getClass().getResource("/" + path);
        if(url != null) return new ImageIcon(url);
        return new ImageIcon("src/" + path);
    }

    //image button from pictures/buttons/<name>.png
    private JButton initImageButton(String name){
        return initImageButton(name, 116, 58);
    }

    private JButton initImageButton(String name, int width, int height){
        ImageIcon raw = icon("pictures/buttons/" + name + ".png");
        BufferedImage base = toBuffered(raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));

        JButton b = new JButton(new ImageIcon(base));
        b.setRolloverIcon(new ImageIcon(rescale(base, 1.2f)));
        b.setPressedIcon(new ImageIcon(rescale(base, 0.8f)));
        b.setDisabledIcon(new ImageIcon(faded(base)));
        b.setRolloverEnabled(true);
        b.setPreferredSize(new Dimension(width, height));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private BufferedImage toBuffered(Image img){
        ImageIcon loaded = new ImageIcon(img); //waits until the image is loaded
        BufferedImage b = new BufferedImage(loaded.getIconWidth(), loaded.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        loaded.paintIcon(null, g, 0, 0);
        g.dispose();
        return b;
    }

    //brighter (>1) or darker (<1) copy, alpha untouched
    private BufferedImage rescale(BufferedImage img, float factor){
        return new RescaleOp(new float[]{factor, factor, factor, 1f}, new float[4], null).filter(img, null);
    }

    //grayscale, half transparent copy for disabled buttons
    private BufferedImage faded(BufferedImage img){
        BufferedImage transparentCopy = new RescaleOp(new float[]{1f, 1f, 1f, 0.6f}, new float[4], null).filter(img, null);
        return new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null).filter(transparentCopy, new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB));
}       

    //---------------------------------------------------------- game flow

    //PLAY: loads / creates the named player (keeps the running game for the same name), then sets the mode
    private void startGame(String name, String mode){
        name = name.trim();
        if(name.isEmpty()){
            JOptionPane.showMessageDialog(this, "Enter your name first!", "No name", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        boolean otherPlayer = current == null || !current.getName().equalsIgnoreCase(name);
        if(gc == null || otherPlayer){
            saveProgress(); //the previous player's game is kept in the file
            current = db.getOrCreate(name, START_CHIPS);
            gc = new GameController(new ClassicGameLogic());
            gc.addPlayer(new Player(current.getName(), current.getBalance()));
            lastBet = 0;
        }
        saveProgress(); //Endless stats are stored before the mode is switched away
        if(!setGameLogic(mode)){ //prepareNewRound refunds an unplayed bet
            JOptionPane.showMessageDialog(this, mode + " mode is not available yet.", "Not available", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        refresh(null);
        screens.show(root, "GAME");
    }

    //copies the running game into the player's record and writes the file
    private void saveProgress(){
        if(gc == null || current == null) return;
        int balance = player().getWallet().getBalance();
        //bets are taken from the wallet when placed: before DEAL they still belong to the player,
        //after DEAL they are at stake -> leaving mid-round loses them
        if(gc.getState() == GameState.BETTING) balance += currentBet();
        current.setBalance(balance);
        if(gc.getGameLogic() instanceof EndlessMode endless){
            current.setEndlessWins(endless.gamesWon());
            current.setEndlessStreak(endless.getStreak());
        }
        db.save();
    }

    private void newRound(){
        gc.prepareNewRound();
        int balance = player().getWallet().getBalance();
        if(balance <= 0){
            JOptionPane.showMessageDialog(this, "You ran out of chips.", "GAME OVER", JOptionPane.INFORMATION_MESSAGE);
            //remove player from the database
            db.remove(current.getName());
            gc = null;
            current = null;
            lastBet = 0;
            screens.show(root, "MENU");
            return;
        }
        saveProgress(); //after every round
        //place the previous starting bet again if it is covered (raiseBet checks it for every hand)
        if(lastBet > 0 && gc.raiseBet(lastBet)){
            refresh(null);
        }else{
            refresh(lastBet > 0 ? "Not enough chips to repeat the last bet." : null);
        }
    }

    //starts the countdown to the next round (once per round over)
    private void scheduleNextRound(){
        if(nextRoundTimer.isRunning()) return;
        countdown = NEXT_ROUND_SECONDS;
        nextRoundTimer.start();
    }

    private void tickNextRound(){
        countdown--;
        if(countdown <= 0){
            nextRoundTimer.stop();
            newRound();
        }else if(!(gc.getGameLogic() instanceof EndlessMode)){ //Endless keeps its stats on screen
            setMessage("Round over. Next round in " + countdown + "...", gold);
        }
    }

    private void setMessage(String msg, Color color){
        messageLabel.setForeground(color);
        messageLabel.setText("<html><div style='text-align:center;width:200px'>" + msg + "</div></html>");
    }

    private Player player(){
        return gc.getPlayers().getFirst();
    }

    //sum of the bets of the player's hands (safe even if the round is already over)
    private int currentBet(){
        int sum = 0;
        for(Hand h : player().getHands()) sum += h.getBet();
        return sum;
    }

    private void changeBet(int amount, boolean raise){
        if(raise){
            if(!gc.raiseBet(amount)){
                refresh("Not enough funds!");
                return;
            }
        }else{
            int lower = Math.min(amount, currentBet()); //never below 0
            if(lower > 0) gc.decreaseBet(lower);
        }
        refresh(null);
    }

    private void initChip(JButton chip, int value){
        betButtons.add(chip);
        chip.setToolTipText("Left click: +" + value + "   Right click: -" + value);
        chip.addActionListener(e -> changeBet(value, true));
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if(SwingUtilities.isRightMouseButton(e) && chip.isEnabled() && chip.contains(e.getPoint())){
                    changeBet(value, false);
                }
            }
        });
    }

    private void initCustomChip(JButton chip, JTextField field){
        betButtons.add(chip);
        chip.setToolTipText("Left click: raise by the typed amount   Right click: lower by it");
        ActionListener raise = e -> {
            Integer v = readCustomBet();
            if(v != null) changeBet(v, true);
        };
        chip.addActionListener(raise);
        field.addActionListener(raise); //Enter in the text field
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if(SwingUtilities.isRightMouseButton(e) && chip.isEnabled() && chip.contains(e.getPoint())){
                    Integer v = readCustomBet();
                    if(v != null) changeBet(v, false);
                }
            }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if(field.getText().equals("Bet here!")) field.setText("");
            }
        });
    }

    private Integer readCustomBet(){
        try{
            int v = Integer.parseInt(betField.getText().trim());
            if(v > 0) return v;
        }catch(NumberFormatException ex){
            //handled below
        }
        refresh("Enter a positive whole number!");
        return null;
    }

    //redraws the game screen from the controller's state; error != null -> shown in red
    private void refresh(String error){
        GameState state = gc.getState();
        boolean betting = state == GameState.BETTING;
        boolean playing = state == GameState.PLAYER_TURN;
        boolean over = state == GameState.ROUND_OVER;

        if(over) scheduleNextRound();

        //labels
        balanceLabel.setText("Balance: " + player().getWallet().getBalance());
        modeLabel.setText("Mode: " + gc.getModeName());
        int handCount = player().getHands().size();
        if(betting && handCount > 1) betLabel.setText("Current bet: " + handCount + " x " + player().getHands().getFirst().getBet());
        else betLabel.setText("Current bet: " + currentBet());
        String msg;
        if(error != null) msg = error;
        else if(gc.getGameLogic() instanceof EndlessMode endless) msg = "Multiplier: x" + endless.getMult()
                + "<br>Streak: " + endless.getStreak()
                + "<br>Wins: " + endless.gamesWon(); //Endless: stats instead of hints
        else if(betting) msg = "Place your bet, then press DEAL.";
        else if(gc.canSwitch()) msg = "Switch the 2nd cards, or play hand 1.";
        else if(playing) msg = "Your turn: hit, stand, double or split.";
        else msg = "Round over. Next round in " + countdown + "...";
        setMessage(msg, error != null ? errorRed : gold);

        //buttons by state
        for(JButton b : betButtons) b.setEnabled(betting);
        betField.setEnabled(betting);
        doubleButton.setEnabled(gc.canDoubleDown()); //only when it is really possible
        hitButton.setEnabled(playing);
        standButton.setEnabled(playing);
        splitButton.setEnabled(gc.canSplit());
        switchButton.setVisible(gc.getModeName().equals("SWITCH"));
        switchButton.setEnabled(gc.canSwitch());
        dealButton.setEnabled(betting);
        menuButton.setEnabled(!playing);

        //dealer: hole card hidden until the round is over
        dealerCardsJPanel.removeAll();
        Hand dh = gc.getDealer().getDealerHand();
        if(!dh.getCards().isEmpty()){
            List<JLabel> imgs = new ArrayList<>();
            String text;
            if(over){
                boolean small = dh.getCards().size() > 4;
                for(Card c : dh.getCards()) imgs.add(small ? showCard(c, 95, 100) : showCard(c));
                text = "Dealer: " + (dh.getScore() > 21 ? "  BUST" : "");
            }else{
                imgs.add(showCard(dh.getCards().getFirst()));
                imgs.add(showCard(null));
                text = "Dealer: ";
            }
            dealerCardsJPanel.add(createHandView(text, imgs, false));
        }

        //player hands, active one framed
        playerCardsJPanel.removeAll();
        int cardCount = 0;
        for(Hand h : player().getHands()) cardCount += h.getCards().size();
        for(Hand h : player().getHands()){
            if(h.getCards().isEmpty()) continue;
            List<JLabel> imgs = new ArrayList<>();
            for(Card c : h.getCards()){
                //long hands (Spanish 21, splits) get smaller cards so they fit the panel
                if(cardCount > 10)     imgs.add(showCard(c, 70, 75));
                else if(cardCount > 6) imgs.add(showCard(c, 95, 100));
                else                   imgs.add(showCard(c));
            }
            //after a split the hand being played is marked
            boolean active = playing && player().getHands().size() > 1 && h == gc.getCurrentHand();
            playerCardsJPanel.add(createHandView(handText(h, over), imgs, active));
        }

        revalidate();
        repaint();
    }

    //text above a player hand: score while playing, result (+ Spanish bonus) when the round is over
    private String handText(Hand h, boolean over){
        int score = h.getScore();
        if(over && h.getResult() != null){
            String text = h.getResult() + " (" + score + ")";
            if(gc.getModeName().equals("SPANISH") &&h.getResult() == Result.WIN && score == 21){
                int n = h.getCards().size();
                if(n >= 7)      text += " - 7-card 21 (3:1)";
                else if(n == 6) text += " - 6-card 21 (2:1)";
                else if(n == 5) text += " - 5-card 21 (3:2)";
            }
            return text;
        }
        if(score > 21) return "BUST (" + score + ")";
        return String.valueOf(score);
    }

    private JPanel createHandView(String text, List<JLabel> cards, boolean active){
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        //active hand: arrow + white text, the others stay gold
        JLabel label = new JLabel(active ? "► " + text + " ◄" : text, SwingConstants.CENTER);
        label.setFont(new Font("Times New Roman", Font.BOLD, 16));
        label.setForeground(active ? Color.WHITE : gold);
        view.add(label, BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        row.setOpaque(false);
        for(JLabel c : cards) row.add(c);
        view.add(row, BorderLayout.CENTER);
        view.setBorder(null);
        return view;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackJackFrame().setVisible(true));
    }
}
