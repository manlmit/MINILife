import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class MINILife extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public MINILife() {
        setTitle("MINI Life");
        setSize(2000, 1200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        JPanel menuPanel = createMenuPanel();
        JPanel selectPanel = createCharacterSelectPanel();

        mainPanel.add(menuPanel, "menu");
        mainPanel.add(selectPanel, "select");

        setContentPane(mainPanel);
        cardLayout.show(mainPanel, "menu");

        setVisible(true);
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel() {
            private final Image bg = new ImageIcon("res/sss.png").getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);

        ImageIcon startIcon = new ImageIcon(new ImageIcon("res/pl.png").getImage().getScaledInstance(350, 120, Image.SCALE_SMOOTH));
        ImageIcon exitIcon = new ImageIcon(new ImageIcon("res/ex.png").getImage().getScaledInstance(350, 120, Image.SCALE_SMOOTH));

        JButton startBtn = new JButton(startIcon);
        JButton exitBtn = new JButton(exitIcon);

        for (JButton btn : new JButton[]{startBtn, exitBtn}) {
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setOpaque(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFocusable(false);
        }

        startBtn.addActionListener(e -> cardLayout.show(mainPanel, "select"));
        exitBtn.addActionListener(e -> System.exit(0));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 300, 100, 300));
        bottomPanel.add(startBtn, BorderLayout.WEST);
        bottomPanel.add(exitBtn, BorderLayout.EAST);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCharacterSelectPanel() {
        JPanel selectPanel = new JPanel(new GridLayout(1, 2, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int halfWidth = getWidth() / 2;
                g.setColor(new Color(255, 182, 193));
                g.fillRect(0, 0, halfWidth, getHeight());
                g.setColor(new Color(135, 206, 250));
                g.fillRect(halfWidth, 0, halfWidth, getHeight());
            }
        };

        ImageIcon femaleIcon = new ImageIcon(new ImageIcon("res/P11.png").getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH));
        ImageIcon maleIcon = new ImageIcon(new ImageIcon("res/P21.png").getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH));

        JPanel femalePanel = new JPanel();
        femalePanel.setOpaque(false);
        femalePanel.setLayout(new BoxLayout(femalePanel, BoxLayout.Y_AXIS));

        JButton femaleBtn = new JButton(femaleIcon);
        femaleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        femaleBtn.setFocusPainted(false);
        femaleBtn.setBorderPainted(false);
        femaleBtn.setContentAreaFilled(false);
        femaleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        femaleBtn.addActionListener(e -> startGame("female"));

        JLabel femaleLabel = new JLabel("Olivia");
        femaleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        femaleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        femaleLabel.setForeground(Color.WHITE);
        femaleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        femalePanel.add(Box.createVerticalGlue());
        femalePanel.add(femaleBtn);
        femalePanel.add(femaleLabel);
        femalePanel.add(Box.createVerticalGlue());

        JPanel malePanel = new JPanel();
        malePanel.setOpaque(false);
        malePanel.setLayout(new BoxLayout(malePanel, BoxLayout.Y_AXIS));

        JButton maleBtn = new JButton(maleIcon);
        maleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        maleBtn.setFocusPainted(false);
        maleBtn.setBorderPainted(false);
        maleBtn.setContentAreaFilled(false);
        maleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        maleBtn.addActionListener(e -> startGame("male"));

        JLabel maleLabel = new JLabel("Sky");
        maleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        maleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        maleLabel.setForeground(Color.WHITE);
        maleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        malePanel.add(Box.createVerticalGlue());
        malePanel.add(maleBtn);
        malePanel.add(maleLabel);
        malePanel.add(Box.createVerticalGlue());

        selectPanel.add(femalePanel);
        selectPanel.add(malePanel);

        return selectPanel;
    }

    private void startGame(String selectedCharacter) {
        GamePanel game = new GamePanel(selectedCharacter);
        setContentPane(game);
        revalidate();
        game.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MINILife::new);
    }
}

class GamePanel extends JPanel implements KeyListener {
    private Image[] characterImages;
    private int currentCharacterIndex = 0;
    private int characterWidth = 100, characterHeight = 100;
    private int x = 100, y = 100;
    private boolean upPressed, downPressed, leftPressed, rightPressed;

    private Image[][] mapBackgrounds;
    private int currentMapIndex = 0;
    private int currentSeasonIndex = 0;
    private boolean isFadingMap = false;
    private int fadeAlpha = 0;
    private boolean mapChangedOnce = false;
    private boolean gameEnded = false;
    private Image endImage;

    private class Plot {
        int x, y;
        Image image;
        String cropType = null;
        long plantedTime = 0;
        int growth = 0;
        Plot(int x, int y, Image image) { this.x=x; this.y=y; this.image=image; }
    }

    private ArrayList<Plot> plots = new ArrayList<>();
    private Image plotEmpty;
    private Random random = new Random();

    private Image riceSeedImg, riceYoungImg, riceFullImg;
    private Image berrySeedImg, berryYoungImg, berryFullImg;
    private Image cabbageSeedImg, cabbageYoungImg, cabbageFullImg;

    private int money = 0;
    private int riceSeeds = 2, berrySeeds = 2, cabbageSeeds = 2;

    public GamePanel(String selectedCharacter) {
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(this);

        mapBackgrounds = new Image[2][2];
        mapBackgrounds[0][0] = new ImageIcon("res/M11.jpg").getImage();
        mapBackgrounds[0][1] = new ImageIcon("res/M12.jpg").getImage();
        mapBackgrounds[1][0] = new ImageIcon("res/M21.jpg").getImage();
        mapBackgrounds[1][1] = new ImageIcon("res/M22.jpg").getImage();

        if (selectedCharacter.equals("male")) {
            characterImages = new Image[]{
                    new ImageIcon("res/P21.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH),
                    new ImageIcon("res/P22.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH)
            };
        } else {
            characterImages = new Image[]{
                    new ImageIcon("res/P11.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH),
                    new ImageIcon("res/P12.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH)
            };
        }

        plotEmpty = new ImageIcon("res/A.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceSeedImg = new ImageIcon("res/R1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceYoungImg = new ImageIcon("res/R2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceFullImg = new ImageIcon("res/R3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berrySeedImg = new ImageIcon("res/V1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berryYoungImg = new ImageIcon("res/V2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berryFullImg = new ImageIcon("res/V3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageSeedImg = new ImageIcon("res/K1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageYoungImg = new ImageIcon("res/K2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageFullImg = new ImageIcon("res/K3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);

        endImage = new ImageIcon("res/end.png").getImage().getScaledInstance(2000, 1200, Image.SCALE_SMOOTH);

        setupPlots();

        new Timer(200, e -> { currentCharacterIndex = (currentCharacterIndex + 1) % characterImages.length; repaint(); }).start();
        new Timer(60000, e -> changeSeason()).start();

        new Timer(50, e -> {
            if (!gameEnded) {
                int speed = 3;
                if (upPressed) y -= speed;
                if (downPressed) y += speed;
                if (leftPressed) x -= speed;
                if (rightPressed) x += speed;

                x = Math.max(0, Math.min(x, getWidth() - characterWidth));
                y = Math.max(0, Math.min(y, getHeight() - characterHeight));

                updateCrops();
                checkMapChange();
            }
            repaint();
        }).start();
    }

    private void setupPlots() {
        plots.clear();
        int startX = 600, startY = 350;
        int spacingX = 90, spacingY = 75;

        if (currentMapIndex == 0) {
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < 4; col++)
                    plots.add(new Plot(startX + col * spacingX, startY + row * spacingY, plotEmpty));
        } else {
            int[] cols = {4, 3, 2, 1};
            int shiftRight = 250;
            for (int row = 0; row < cols.length; row++) {
                int numCols = cols[row];
                int offsetX = (4 - numCols) * spacingX / 2;
                for (int col = 0; col < numCols; col++)
                    plots.add(new Plot(startX + offsetX + col * spacingX + shiftRight, startY + row * spacingY, plotEmpty));
            }
        }
    }

    private void changeSeason() {
        currentSeasonIndex = 1 - currentSeasonIndex;
        System.out.println("Season changed to: " + (currentSeasonIndex == 0 ? "Summer" : "Winter"));
        repaint();
    }

    private void updateCrops() {
        long now = System.currentTimeMillis();
        for (Plot p : plots) {
            if (p.cropType != null) {
                int growTime = switch (p.cropType) {
                    case "rice" -> 10000;
                    case "cabbage" -> 20000;
                    case "berry" -> 30000;
                    default -> 0;
                };

                if (currentSeasonIndex == 0) {
                    growTime += switch (p.cropType) {
                        case "rice" -> -2000;
                        case "berry" -> +3000;
                        default -> 0;
                    };
                } else {
                    growTime += switch (p.cropType) {
                        case "rice" -> +3000;
                        case "berry" -> -5000;
                        default -> 0;
                    };
                }

                long elapsed = now - p.plantedTime;
                p.growth = (int) Math.min(100, (elapsed * 100.0 / growTime));

                if (p.growth <= 40)
                    p.image = switch (p.cropType) {
                        case "rice" -> riceSeedImg;
                        case "berry" -> berrySeedImg;
                        case "cabbage" -> cabbageSeedImg;
                        default -> plotEmpty;
                    };
                else if (p.growth < 100)
                    p.image = switch (p.cropType) {
                        case "rice" -> riceYoungImg;
                        case "berry" -> berryYoungImg;
                        case "cabbage" -> cabbageYoungImg;
                        default -> plotEmpty;
                    };
                else
                    p.image = switch (p.cropType) {
                        case "rice" -> riceFullImg;
                        case "berry" -> berryFullImg;
                        case "cabbage" -> cabbageFullImg;
                        default -> plotEmpty;
                    };
            }
        }
    }

    private void checkMapChange() {
        if (money >= 300 && !isFadingMap && !mapChangedOnce && !gameEnded) {
            mapChangedOnce = true;
            isFadingMap = true;
            fadeAlpha = 0;

            Timer fadeIn = new Timer(30, null);
            fadeIn.addActionListener(e -> {
                fadeAlpha += 25;
                if (fadeAlpha >= 255) {
                    fadeAlpha = 255;
                    ((Timer)e.getSource()).stop();

                    new Timer(500, ev -> {
                        ((Timer)ev.getSource()).stop();

                        currentMapIndex = (currentMapIndex + 1) % 2;
                        setupPlots();

                        Timer fadeOut = new Timer(30, null);
                        fadeOut.addActionListener(ev2 -> {
                            fadeAlpha -= 25;
                            if (fadeAlpha <= 0) {
                                fadeAlpha = 0;
                                isFadingMap = false;
                                ((Timer)ev2.getSource()).stop();
                            }
                            repaint();
                        });
                        fadeOut.start();
                    }).start();
                }
                repaint();
            });
            fadeIn.start();
        }

        if (money >= 1000 && !gameEnded) {
            gameEnded = true;
            isFadingMap = true;
            fadeAlpha = 0;

            Timer fadeToBlack = new Timer(30, null);
            fadeToBlack.addActionListener(e -> {
                fadeAlpha += 25;
                if (fadeAlpha >= 255) {
                    fadeAlpha = 255;
                    ((Timer)e.getSource()).stop();

                    Timer fadeInEnd = new Timer(300, null);
                    fadeInEnd.addActionListener(ev -> {
                        fadeAlpha -= 25;
                        if (fadeAlpha <= 0) {
                            fadeAlpha = 0;
                            isFadingMap = false;
                            ((Timer)ev.getSource()).stop();
                        }
                        repaint();
                    });
                    fadeInEnd.start();
                }
                repaint();
            });
            fadeToBlack.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!gameEnded)
            g.drawImage(mapBackgrounds[currentMapIndex][currentSeasonIndex], 0, 0, getWidth(), getHeight(), this);

        for (Plot p : plots) g.drawImage(p.image, p.x, p.y, this);
        g.drawImage(characterImages[currentCharacterIndex], x, y, this);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Money: " + money, 20, 30);
        g.drawString("Season: " + (currentSeasonIndex==0?"Summer":"Winter"), 20, 60);
        g.drawString("Rice: " + riceSeeds + "  Berry: " + berrySeeds + "  Cabbage: " + cabbageSeeds, 20, 90);

        if (isFadingMap) {
            g.setColor(new Color(0, 0, 0, fadeAlpha));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        if (gameEnded && endImage != null) {
            g.drawImage(endImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) upPressed = true;
        if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) downPressed = true;
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) leftPressed = true;
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) rightPressed = true;

        if (code == KeyEvent.VK_1 || code == KeyEvent.VK_NUMPAD1) plantOrHarvest("rice");
        if (code == KeyEvent.VK_2 || code == KeyEvent.VK_NUMPAD2) plantOrHarvest("berry");
        if (code == KeyEvent.VK_3 || code == KeyEvent.VK_NUMPAD3) plantOrHarvest("cabbage");
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) upPressed = false;
        if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) downPressed = false;
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) leftPressed = false;
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) rightPressed = false;
    }
  
    @Override public void keyTyped(KeyEvent e) {}

    private void plantOrHarvest(String crop) {
        if (gameEnded) return;

        Rectangle charRect = new Rectangle(x, y, characterWidth, characterHeight);
        for (Plot p : plots) {
            Rectangle plotRect = new Rectangle(p.x, p.y, 60, 60);
            if (charRect.intersects(plotRect)) {
                if (p.cropType == null) {
                    if ((crop.equals("rice") && riceSeeds > 0) ||
                        (crop.equals("berry") && berrySeeds > 0) ||
                        (crop.equals("cabbage") && cabbageSeeds > 0)) {
                        p.cropType = crop;
                        p.growth = 0;
                        p.plantedTime = System.currentTimeMillis();
                        switch (crop) {
                            case "rice" -> riceSeeds--;
                            case "berry" -> berrySeeds--;
                            case "cabbage" -> cabbageSeeds--;
                        }
                    }
                } else if (p.growth >= 100) {
                    int earn = switch (p.cropType) {
                        case "rice" -> 10;
                        case "berry" -> 30;
                        case "cabbage" -> 20;
                        default -> 0;
                    };

                    if (currentSeasonIndex == 0 && p.cropType.equals("cabbage")) earn -= 2;
                    if (currentSeasonIndex == 1 && p.cropType.equals("rice")) earn += 1;

                    earn = Math.max(0, earn);
                    money += earn;

                    int newSeeds = random.nextInt(3) + 1;
                    switch (p.cropType) {
                        case "rice" -> riceSeeds += newSeeds;
                        case "berry" -> berrySeeds += newSeeds;
                        case "cabbage" -> cabbageSeeds += newSeeds;
                    }

                    p.cropType = null;
                    p.growth = 0;
                    p.image = plotEmpty;
                }
                break;
            }
        }
    }
}
