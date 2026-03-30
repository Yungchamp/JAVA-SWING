import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class QuizApp extends JFrame {
    private final String[] questions = {
            "What is the keyword used to create an object in Java?",
            "Which method is the entry point of a Java program?",
            "Which of the following is not a primitive data type in Java?",
            "What does JVM stand for?",
            "Which collection class allows duplicate elements?"
    };

    private final String[][] options = {
            {"class", "new", "void", "static"},
            {"main", "start", "run", "begin"},
            {"int", "String", "boolean", "double"},
            {"Java Virtual Machine", "Java Variable Method", "Java Visual Mode", "Java Version Manager"},
            {"HashSet", "TreeMap", "ArrayList", "Hashtable"}
    };

    private final int[] answers = {1, 0, 1, 0, 2};

    private int currentQuestion = 0;
    private int score = 0;
    private int timeLeft = 60;

    private final JLabel questionLabel = new JLabel("", SwingConstants.CENTER);
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JLabel scoreLabel = new JLabel("Score: 0");
    private final JLabel timerLabel = new JLabel("Time left: 60 seconds", SwingConstants.CENTER);
    private final JButton nextButton = new JButton("Next Question");
    private Timer timer;

    public QuizApp() {
        setTitle("Java Quiz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 360);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel northPanel = new JPanel(new GridLayout(2, 1));
        questionLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        northPanel.add(questionLabel);
        northPanel.add(timerLabel);
        add(northPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            optionGroup.add(optionButtons[i]);
            centerPanel.add(optionButtons[i]);
        }
        add(centerPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        scoreLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        southPanel.add(scoreLabel, BorderLayout.WEST);
        southPanel.add(nextButton, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> submitAnswerAndNext());

        initializeTimer();
        loadQuestion();
        setVisible(true);
    }

    private void initializeTimer() {
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                timerLabel.setText("Time left: " + timeLeft + " seconds");
                if (timeLeft <= 0) {
                    timer.stop();
                    JOptionPane.showMessageDialog(QuizApp.this, "Time is up for this question.", "Timeout", JOptionPane.INFORMATION_MESSAGE);
                    submitAnswerAndNext();
                }
            }
        });
    }

    private void loadQuestion() {
        if (currentQuestion >= questions.length) {
            showFinalResults();
            return;
        }

        questionLabel.setText("Question " + (currentQuestion + 1) + ": " + questions[currentQuestion]);
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(options[currentQuestion][i]);
        }
        optionGroup.clearSelection();
        timeLeft = 60;
        timerLabel.setText("Time left: " + timeLeft + " seconds");
        timer.start();
    }

    private void submitAnswerAndNext() {
        timer.stop();
        int selectedIndex = -1;
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isSelected()) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == answers[currentQuestion]) {
            score += 2;
        }

        scoreLabel.setText("Score: " + score);
        currentQuestion++;
        loadQuestion();
    }

    private void showFinalResults() {
        String message = "Quiz Finished!\n" + "Your score: " + score + " out of " + (questions.length * 2) + ".\n";
        int option = JOptionPane.showConfirmDialog(this, message + "Do you want to restart the quiz?", "Final Results", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            restartQuiz();
        } else {
            dispose();
        }
    }

    private void restartQuiz() {
        currentQuestion = 0;
        score = 0;
        scoreLabel.setText("Score: 0");
        loadQuestion();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuizApp());
    }
}
