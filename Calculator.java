import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculator extends JFrame implements ActionListener {
    private final JTextField display;
    private String operator = "";
    private double firstOperand = 0;
    private boolean startNewNumber = true;

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(display, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 5, 5));

        String[] buttons = {
            "C", "÷", "×", "-",
            "7", "8", "9", "+",
            "4", "5", "6", "=",
            "1", "2", "3", ".",
            "0", "", "", ""
        };

        for (String text : buttons) {
            if (text.isEmpty()) {
                buttonPanel.add(new JLabel());
                continue;
            }
            JButton button = new JButton(text);
            button.setFont(new Font("SansSerif", Font.PLAIN, 22));
            button.addActionListener(this);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("C")) {
            clear();
            return;
        }

        if (command.equals("+") || command.equals("-") || command.equals("×") || command.equals("÷")) {
            applyOperator(command);
            return;
        }

        if (command.equals("=")) {
            calculateResult();
            operator = "";
            startNewNumber = true;
            return;
        }

        if (command.equals(".")) {
            appendDecimalPoint();
            return;
        }

        appendDigit(command);
    }

    private void clear() {
        display.setText("0");
        operator = "";
        firstOperand = 0;
        startNewNumber = true;
    }

    private void applyOperator(String op) {
        try {
            double currentValue = Double.parseDouble(display.getText());
            if (!operator.isEmpty()) {
                firstOperand = performCalculation(firstOperand, currentValue, operator);
                display.setText(formatNumber(firstOperand));
            } else {
                firstOperand = currentValue;
            }
        } catch (NumberFormatException ex) {
            display.setText("Error");
            startNewNumber = true;
            operator = "";
            return;
        }
        operator = op;
        startNewNumber = true;
    }

    private void calculateResult() {
        if (operator.isEmpty()) {
            return;
        }

        try {
            double currentValue = Double.parseDouble(display.getText());
            double result = performCalculation(firstOperand, currentValue, operator);
            display.setText(formatNumber(result));
            firstOperand = result;
        } catch (ArithmeticException ex) {
            display.setText("Error");
            firstOperand = 0;
        } catch (NumberFormatException ex) {
            display.setText("Error");
        }
        startNewNumber = true;
    }

    private double performCalculation(double left, double right, String op) {
        switch (op) {
            case "+":
                return left + right;
            case "-":
                return left - right;
            case "×":
                return left * right;
            case "÷":
                if (right == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return left / right;
            default:
                return right;
        }
    }

    private void appendDigit(String digit) {
        if (startNewNumber || display.getText().equals("0")) {
            display.setText(digit);
        } else {
            display.setText(display.getText() + digit);
        }
        startNewNumber = false;
    }

    private void appendDecimalPoint() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
            return;
        }
        if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        }
        return String.format("%s", value);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Calculator calc = new Calculator();
            calc.setVisible(true);
        });
    }
}
