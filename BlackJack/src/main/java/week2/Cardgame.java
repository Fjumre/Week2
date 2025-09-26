package week2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class Cardgame {


    private class Card {
        String value;
        String type;

        Card(String value, String type) {
            this.value = value;
            this.type = type;
        }

        public String toString() {
            return value + "-" + type;
        }

        public int getValue() {
            if ("JQK".contains(value)) return 10;
            if ("A".equals(value)) return 11;
            return Integer.parseInt(value);
        }

        public boolean isAce() {
            return "A".equals(value);
        }

        public String getImagePath() {
            return "./cards/" + toString() + ".png";
        }
    }

 
    private class Hand {
        ArrayList<Card> cards = new ArrayList<>();
        int sum = 0;
        int aceCount = 0;
        boolean stayed = false;
        boolean busted = false;
        String resultText = "";

        void addCard(Card c) {
            cards.add(c);
            sum += c.getValue();
            if (c.isAce()) aceCount++;
            reduceAce();
            if (sum > 21) {
                busted = true;
                stayed = true;
            }
        }

        void reduceAce() {
            while (sum > 21 && aceCount > 0) {
                sum -= 10;
                aceCount--;
            }
        }

        boolean canSplit() {
            if (cards.size() != 2) return false;
            return cards.get(0).value.equals(cards.get(1).value);
        }
    }

   
    private class Player {
        String name;
        ArrayList<Hand> hands = new ArrayList<>();
        int activeHandIndex = 0;
        boolean hasSplit = false;

        Player(String name) {
            this.name = name;
            hands.add(new Hand());
        }

        Hand currentHand() {
            return hands.get(activeHandIndex);
        }

        boolean allHandsDone() {
            for (Hand h : hands) if (!h.stayed) return false;
            return true;
        }

        boolean advanceHand() {
            for (int i = 0; i < hands.size(); i++) {
                int idx = (activeHandIndex + 1 + i) % hands.size();
                if (!hands.get(idx).stayed) {
                    activeHandIndex = idx;
                    return true;
                }
            }
            return false;
        }

        boolean canSplitCurrent() {
            return !hasSplit && hands.size() < 2 && currentHand().canSplit();
        }
    }

    
    ArrayList<Card> deck;
    Random random = new Random();

    Card hiddenCard;
    ArrayList<Card> dealerHand = new ArrayList<>();
    int dealerSum;
    int dealerAceCount;

    ArrayList<Player> players = new ArrayList<>();
    int currentPlayerIndex = 0;
    int numberOfPlayers = 1;

    
    int boardWidth = 900;
    int boardHeight = 680;
    int cardHeight = 154;
    int cardWidth = 100;
    int rowGap = 220;
    
    JFrame frame = new JFrame("Blackjack");
    JPanel gamePanel = new JPanel() {
        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            try {
                setBackground(new Color(53, 101, 77));

                // Dealer area
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 18));
                g.drawString("Dealer", 20, 25);

                Image hiddenCardImg = new ImageIcon(getClass().getResource("./cards/Back.png")).getImage();
                boolean revealDealer = dealerPlayed;
                if (revealDealer) {
                    hiddenCardImg = new ImageIcon(getClass().getResource(hiddenCard.getImagePath())).getImage();
                }
                g.drawImage(hiddenCardImg, 20, 35, cardWidth, cardHeight, null);

                for (int i = 0; i < dealerHand.size(); i++) {
                    Card c = dealerHand.get(i);
                    Image img = new ImageIcon(getClass().getResource(c.getImagePath())).getImage();
                    g.drawImage(img, 20 + (cardWidth + 5) * (i + 1), 35, cardWidth, cardHeight, null);
                }

                g.setFont(new Font("Arial", Font.PLAIN, 16));
                g.setColor(Color.ORANGE);
                g.drawString("Dealer: " + (revealDealer ? String.valueOf(dealerSum) : "?"), 20, 205);

                
                int startY = 250;
                int rowGap = 220;

                for (int p = 0; p < players.size(); p++) {
                    Player pl = players.get(p);
                    int y = startY + p * rowGap;

                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.BOLD, 16));
                    g.drawString(pl.name, 20, y - 10);

                    for (int h = 0; h < pl.hands.size(); h++) {
                        Hand hand = pl.hands.get(h);
                        int x = 20 + h * (cardWidth * 5 / 2 + 20);

                        if (p == currentPlayerIndex && h == pl.activeHandIndex && hitButton.isEnabled()) {
                            g.setColor(new Color(255, 255, 255, 40));
                            g.fillRoundRect(x - 8, y - 8, cardWidth * 5 / 2 + 16, cardHeight + 40, 16, 16);
                            g.setColor(Color.YELLOW);
                            g.drawRoundRect(x - 8, y - 8, cardWidth * 5 / 2 + 16, cardHeight + 40, 16, 16);
                        }

                        for (int i = 0; i < hand.cards.size(); i++) {
                            Card c = hand.cards.get(i);
                            Image img = new ImageIcon(getClass().getResource(c.getImagePath())).getImage();
                            g.drawImage(img, x + (cardWidth + 5) * i, y, cardWidth, cardHeight, null);
                        }

                        g.setFont(new Font("Arial", Font.PLAIN, 14));
                        g.setColor(Color.CYAN);
                        String status = "Total: " + hand.sum;
                        if (hand.busted) status += " (BUST)";
                        if (!hand.resultText.isEmpty()) status += "  —  " + hand.resultText;
                        g.drawString(status, x, y + cardHeight + 20);
                        g.setColor(Color.LIGHT_GRAY);
                        
                    }
                }

                if (dealerPlayed) {
                    g.setFont(new Font("Arial", Font.BOLD, 22));
                    g.setColor(Color.MAGENTA);
                    g.drawString("Round complete — Press 'Play Again' to start a new game", 20, boardHeight - 100);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    JPanel buttonPanel = new JPanel();
    JButton hitButton = new JButton("Hit");
    JButton stayButton = new JButton("Stay");
    JButton splitButton = new JButton("Split");
    JButton nextButton = new JButton("Next");
    JButton playAgainButton = new JButton("Play Again");

    boolean dealerPlayed = false;

    
    public Cardgame() {
        askNumberOfPlayers();
        startGame();

        /*int rowGap = 180;
        int totalHeight = 250 + (players.size() * rowGap);
        gamePanel.setPreferredSize(new java.awt.Dimension(boardWidth, Math.max(boardHeight, totalHeight)));*/

        frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        gamePanel.setLayout(new BorderLayout());
        JScrollPane scrollPane = new JScrollPane(gamePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        frame.add(scrollPane, BorderLayout.CENTER);

        buttonPanel.add(hitButton);
        buttonPanel.add(stayButton);
        buttonPanel.add(splitButton);
        buttonPanel.add(nextButton);
        buttonPanel.add(playAgainButton);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        hitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Player pl = players.get(currentPlayerIndex);
                Hand hand = pl.currentHand();
                if (!hand.stayed) {
                    dealToHand(hand, 1);
                }
                if (hand.busted) {
                    advanceTurn();
                }
                refreshButtons();
                gamePanel.repaint();
            }
        });

        stayButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                players.get(currentPlayerIndex).currentHand().stayed = true;
                advanceTurn();
                refreshButtons();
                gamePanel.repaint();
            }
        });

        splitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Player pl = players.get(currentPlayerIndex);
                if (pl.canSplitCurrent()) {
                    Hand h = pl.currentHand();
                    Card second = h.cards.remove(1);
                    h.sum = h.cards.get(0).getValue();
                    h.aceCount = h.cards.get(0).isAce() ? 1 : 0;
                    h.busted = false;

                    Hand newHand = new Hand();
                    newHand.addCard(second);

                    pl.hands.add(pl.activeHandIndex + 1, newHand);
                    pl.hasSplit = true;

                    dealToHand(h, 1);
                    dealToHand(newHand, 1);

                    refreshButtons();
                    gamePanel.repaint();
                }
            }
        });

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                advanceTurn();
                refreshButtons();
                gamePanel.repaint();
            }
        });

        playAgainButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                askNumberOfPlayers();
                startGame();
                refreshButtons();
                gamePanel.repaint();
            }
        });

        refreshButtons();
        gamePanel.repaint();
    }

    private void askNumberOfPlayers() {
        String input = JOptionPane.showInputDialog(
            null,
            "Enter number of players (1–4):",
            "Blackjack Setup",
            JOptionPane.QUESTION_MESSAGE
        );

        try {
            int chosen = Integer.parseInt(input);
            if (chosen >= 1 && chosen <= 4) {
                numberOfPlayers = chosen;
            } else {
                numberOfPlayers = 1;
            }
        } catch (Exception e) {
            numberOfPlayers = 1;
        }
    }

    private void startGame() {
        dealerPlayed = false;
        buildDeck();
        shuffleDeck();

        dealerHand.clear();
        dealerSum = 0;
        dealerAceCount = 0;

        hiddenCard = draw();
        dealerSum += hiddenCard.getValue();
        if (hiddenCard.isAce()) dealerAceCount++;

        Card d = draw();
        dealerSum += d.getValue();
        if (d.isAce()) dealerAceCount++;
        dealerHand.add(d);

        players.clear();
        for (int i = 1; i <= numberOfPlayers; i++) {
            players.add(new Player("Player " + i));
        }

        for (Player pl : players) {
            dealToHand(pl.currentHand(), 2);
        }

        currentPlayerIndex = 0;
        hitButton.setEnabled(true);
        stayButton.setEnabled(true);
        splitButton.setEnabled(players.get(0).canSplitCurrent());
        nextButton.setEnabled(true);

        int totalHeight = 250 + (players.size() * rowGap);
        gamePanel.setPreferredSize(new java.awt.Dimension(boardWidth, Math.max(boardHeight, totalHeight)));
        gamePanel.revalidate();
        
    }

    private void dealerPlay() {
        while (reduceDealerAce() < 17) {
            Card c = draw();
            dealerSum += c.getValue();
            if (c.isAce()) dealerAceCount++;
            dealerHand.add(c);
        }
        dealerPlayed = true;
    }

    private void settleResults() {
        int finalDealer = reduceDealerAce();
        boolean dealerBust = finalDealer > 21;

        for (Player pl : players) {
            for (Hand h : pl.hands) {
                int playerTotal = h.sum;
                if (h.busted) {
                    h.resultText = "You Lose";
                } else if (dealerBust) {
                    h.resultText = "You Win";
                } else if (playerTotal > finalDealer) {
                    h.resultText = "You Win";
                } else if (playerTotal < finalDealer) {
                    h.resultText = "You Lose";
                } else {
                    h.resultText = "Tie";
                }
            }
        }
    }

    private void advanceTurn() {
        Player pl = players.get(currentPlayerIndex);
        if (!pl.advanceHand()) {
            for (Hand h : pl.hands) h.stayed = true;

            int next = -1;
            for (int i = 1; i <= players.size(); i++) {
                int idx = (currentPlayerIndex + i) % players.size();
                if (!players.get(idx).allHandsDone()) {
                    next = idx;
                    break;
                }
            }
            if (next == -1) {
                hitButton.setEnabled(false);
                stayButton.setEnabled(false);
                splitButton.setEnabled(false);
                nextButton.setEnabled(false);

                dealerPlay();
                settleResults();
            } else {
                currentPlayerIndex = next;
            }
        }
    }

    private void refreshButtons() {
        if (dealerPlayed) {
            hitButton.setEnabled(false);
            stayButton.setEnabled(false);
            splitButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }

        Player pl = players.get(currentPlayerIndex);
        Hand h = pl.currentHand();
        boolean canAct = !h.stayed;
        hitButton.setEnabled(canAct);
        stayButton.setEnabled(canAct);
        splitButton.setEnabled(canAct && pl.canSplitCurrent());
        nextButton.setEnabled(true);
    }

    private void dealToHand(Hand h, int n) {
        for (int i = 0; i < n; i++) {
            h.addCard(draw());
        }
    }

    private Card draw() {
        return deck.remove(deck.size() - 1);
    }

    private void buildDeck() {
        deck = new ArrayList<>();
        String[] values = { "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K" };
        String[] types = { "H", "S", "D", "C" };
        for (String t : types) {
            for (String v : values) {
                deck.add(new Card(v, t));
            }
        }
    }

    private void shuffleDeck() {
        for (int i = 0; i < deck.size(); i++) {
            int j = random.nextInt(deck.size());
            Card a = deck.get(i);
            Card b = deck.get(j);
            deck.set(i, b);
            deck.set(j, a);
        }
    }

    private int reduceDealerAce() {
        while (dealerSum > 21 && dealerAceCount > 0) {
            dealerSum -= 10;
            dealerAceCount--;
        }
        return dealerSum;
    }
}