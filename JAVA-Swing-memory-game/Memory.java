import javax.swing.*;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class Memory extends JFrame {
    private JPanel gamePanel;
    private int gridSize = 6;
    private CardButton firstCard = null;
    private CardButton secondCard = null;
    private int pairsFound = 0;
    private int totalPairs;
    private JLabel statusLabel;
    private JLabel timerLabel;
    private Timer gameTimer;
    private int secondsElapsed = 0;

    private final String[] allEmojiPairs = {
            // Животные
            "🐶", "🐶", "🐱", "🐱", "🐭", "🐭", "🐹", "🐹",
            "🐰", "🐰", "🦊", "🦊", "🐻", "🐻", "🐼", "🐼",
            "🦁", "🦁", "🐮", "🐮", "🐷", "🐷", "🐸", "🐸",
            // Фрукты
            "🍎", "🍎", "🍐", "🍐", "🍊", "🍊", "🍋", "🍋",
            "🍌", "🍌", "🍉", "🍉", "🍇", "🍇", "🍓", "🍓",
            // Транспорт
            "🚗", "🚗", "🚕", "🚕", "🚙", "🚙", "🚌", "🚌",
            "🚎", "🚎", "🏎", "🏎", "🚓", "🚓", "🚑", "🚑",
            // Спорт
            "⚽", "⚽", "🏀", "🏀", "🏈", "🏈", "⚾", "⚾",
            "🎾", "🎾", "🏐", "🏐", "🏉", "🏉", "🎱", "🎱"
    };

    public Memory() {
        setTitle("Игра Мемори");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 900);
        setMinimumSize(new Dimension(880, 870));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 243, 248));

        initializeUI();
        startNewGame(gridSize);
    }

    private void initializeUI() {
        // Главная панель
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 243, 248));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Панель заголовка
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Игра Мемори", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(40, 50, 80));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(10));

        // Панель информации
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.X_AXIS));
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerLabel = new JLabel("Время: 00:00");
        timerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        timerLabel.setForeground(new Color(60, 70, 100));

        statusLabel = new JLabel("Найдено пар: 0/0");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        statusLabel.setForeground(new Color(60, 70, 100));

        infoPanel.add(Box.createHorizontalGlue());
        infoPanel.add(timerLabel);
        infoPanel.add(Box.createHorizontalStrut(30));
        infoPanel.add(statusLabel);
        infoPanel.add(Box.createHorizontalGlue());

        headerPanel.add(infoPanel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Игровая панель
        gamePanel = new JPanel();
        gamePanel.setLayout(new GridLayout(gridSize, gridSize, 10, 10));
        gamePanel.setBackground(new Color(230, 235, 240));
        gamePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(gamePanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(230, 235, 240));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель управления
        JPanel controlPanel = new JPanel();
        controlPanel.setOpaque(false);
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JLabel sizeLabel = new JLabel("Размер сетки:");
        sizeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sizeLabel.setForeground(new Color(60, 70, 100));

        JComboBox<String> sizeCombo = new JComboBox<>(new String[]{"4x4 (8 пар)", "6x6 (18 пар)", "8x8 (32 пар)"});
        sizeCombo.setSelectedIndex(1);
        sizeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sizeCombo.setBackground(Color.WHITE);
        sizeCombo.setForeground(new Color(60, 70, 100));
        sizeCombo.setFocusable(false);

        JButton newGameButton = createStyledButton("Новая игра", new Color(70, 130, 220));
        newGameButton.addActionListener(_ -> {
            String selectedSize = (String) sizeCombo.getSelectedItem();
            assert selectedSize != null;
            int newSize = Integer.parseInt(selectedSize.split("x")[0]);
            startNewGame(newSize);
        });

        JButton restartButton = createStyledButton("Сбросить игру", new Color(100, 150, 240));
        restartButton.addActionListener(_ -> startNewGame(gridSize));

        controlPanel.add(sizeLabel);
        controlPanel.add(sizeCombo);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(newGameButton);
        controlPanel.add(restartButton);

        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(color.getRed() - 30,
                        color.getGreen() - 30, color.getBlue() - 30), 2),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(
                        Math.min(color.getRed() + 20, 255),
                        Math.min(color.getGreen() + 20, 255),
                        Math.min(color.getBlue() + 20, 255)));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void startNewGame(int size) {
        if (gameTimer != null) {
            gameTimer.stop();
        }

        gridSize = size;
        pairsFound = 0;
        firstCard = null;
        secondCard = null;
        secondsElapsed = 0;
        updateTimer();
        totalPairs = size * size / 2;
        statusLabel.setText(String.format("Найдено пар: 0/%d", totalPairs));

        gameTimer = new Timer(1000, _ -> {
            secondsElapsed++;
            updateTimer();
        });
        gameTimer.start();

        gamePanel.removeAll();
        gamePanel.setLayout(new GridLayout(size, size, 10, 10));

        String[] gameEmojis = Arrays.copyOfRange(allEmojiPairs, 0, Math.min(size * size, allEmojiPairs.length));
        if (gameEmojis.length < size * size) {
            String[] extendedEmojis = new String[size * size];
            System.arraycopy(gameEmojis, 0, extendedEmojis, 0, gameEmojis.length);
            for (int i = gameEmojis.length; i < extendedEmojis.length; i++) {
                extendedEmojis[i] = gameEmojis[i % gameEmojis.length];
            }
            gameEmojis = extendedEmojis;
        }

        List<String> emojiList = Arrays.asList(gameEmojis);
        Collections.shuffle(emojiList);
        gameEmojis = emojiList.toArray(new String[0]);

        for (int i = 0; i < size * size; i++) {
            CardButton button = new CardButton(gameEmojis[i]);
            button.addActionListener(new CardClickListener());
            gamePanel.add(button);
        }
        gamePanel.revalidate();
        gamePanel.repaint();
    }

    private void updateTimer() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timerLabel.setText(String.format("Время: %02d:%02d", minutes, seconds));
    }

    private void updateStatus() {
        statusLabel.setText(String.format("Найдено пар: %d/%d", pairsFound, totalPairs));
    }

    private class CardClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            CardButton clickedCard = (CardButton) e.getSource();

            if (clickedCard.isMatched() || clickedCard.getText().equals(clickedCard.getValue())) {
                return;
            }

            if (firstCard != null && secondCard != null) {
                firstCard.hide();
                secondCard.hide();
                firstCard = null;
                secondCard = null;
            }

            clickedCard.reveal();

            if (firstCard == null) {
                firstCard = clickedCard;
            } else {
                secondCard = clickedCard;
                checkForMatch();
            }
        }
    }

    private void checkForMatch() {
        if (firstCard.getValue().equals(secondCard.getValue())) {
            firstCard.setMatched(true);
            secondCard.setMatched(true);
            firstCard = null;
            secondCard = null;
            pairsFound++;
            updateStatus();

            if (pairsFound == totalPairs) {
                gameTimer.stop();
                JOptionPane.showMessageDialog(this,
                        String.format("Поздравляем! Вы нашли все %d пар за %d секунд!",
                                totalPairs, secondsElapsed),
                        "Игра завершена",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private static class CardButton extends JButton {
        private final String value;
        private boolean matched = false;

        public CardButton(String value) {
            this.value = value;
            setPreferredSize(new Dimension(90, 90));
            setMinimumSize(new Dimension(70, 70));
            setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 210, 220), 3),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            hide();
        }

        public void reveal() {
            setText(value);
            setBackground(new Color(255, 253, 245));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(180, 190, 200), 3),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
        }

        public void hide() {
            setText("");
            setBackground(new Color(120, 170, 230));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(100, 150, 210), 3),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
        }

        public String getValue() {
            return value;
        }

        public boolean isMatched() {
            return matched;
        }

        public void setMatched(boolean matched) {
            this.matched = matched;
            if (matched) {
                setBackground(new Color(170, 230, 170));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(140, 200, 140), 3),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            Memory game = new Memory();
            game.setVisible(true);
        });
    }
}