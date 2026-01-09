package ru.bsuedu.cad.sem2.lab5.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.Base64;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginForm() {
        setTitle("Фитнес-центр — Вход");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // по центру экрана

        // Основная панель
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(root);

        // Заголовок
        JLabel title = new JLabel("Вход в систему фитнес-центра");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setForeground(new Color(50, 100, 150)); // красивый цвет
        root.add(title, BorderLayout.NORTH);

        // Панель для формы
        JPanel form = new JPanel();
        form.setLayout(new GridBagLayout());
        root.add(form, BorderLayout.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // Подсказка
        JLabel hint = new JLabel("<html>Введите логин и пароль.<br/>"
                + "Для проверки можно использовать: <b>moderator</b> / <b>password</b></html>");
        hint.setForeground(new Color(60, 60, 60));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        form.add(hint, c);

        // Логин
        JLabel userLabel = new JLabel("Логин:");
        c.gridy = 1;
        c.gridwidth = 1;
        c.gridx = 0;
        form.add(userLabel, c);

        usernameField = new JTextField();
        usernameField.setToolTipText("Например: moderator");
        c.gridx = 1;
        form.add(usernameField, c);

        // Пароль
        JLabel passLabel = new JLabel("Пароль:");
        c.gridy = 2;
        c.gridx = 0;
        form.add(passLabel, c);

        passwordField = new JPasswordField();
        passwordField.setToolTipText("Например: password");
        c.gridx = 1;
        form.add(passwordField, c);

        // Статус
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(140, 20, 20));
        c.gridy = 3;
        c.gridx = 0;
        c.gridwidth = 2;
        form.add(statusLabel, c);

        // Кнопки
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        root.add(buttons, BorderLayout.SOUTH);

        JButton exampleButton = new JButton("Подставить пример");
        exampleButton.setBackground(new Color(100, 200, 100)); // зелёный цвет
        exampleButton.setForeground(Color.WHITE);
        exampleButton.addActionListener(e -> {
            usernameField.setText("moderator");
            passwordField.setText("password");
            statusLabel.setText(" ");
        });

        JButton loginButton = new JButton("Войти");
        loginButton.setFocusPainted(false);
        loginButton.setBackground(new Color(50, 120, 250)); // синий цвет
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(this::doLogin);

        buttons.add(exampleButton);
        buttons.add(loginButton);

        // Enter = вход
        getRootPane().setDefaultButton(loginButton);
    }

    private void doLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            statusLabel.setText("Введите логин.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            statusLabel.setText("Введите пароль.");
            passwordField.requestFocus();
            return;
        }

        // base64(username:password)
        String encodedAuth = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes());

        // Открываем основную форму
        SubscriptionManagerForm subscriptionManagerForm = new SubscriptionManagerForm(encodedAuth);
        subscriptionManagerForm.setVisible(true);
        dispose();
    }
}
