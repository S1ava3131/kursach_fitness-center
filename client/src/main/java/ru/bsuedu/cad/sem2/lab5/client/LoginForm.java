package ru.bsuedu.cad.sem2.lab5.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.Base64;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginButton;
    private int failedAttempts = 0;
    
    // Цвета
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(44, 62, 80);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color ERROR_COLOR = new Color(231, 76, 60);
    private final Color INFO_COLOR = new Color(52, 152, 219);

    public LoginForm() {
        setTitle("Фитнес-центр PRO — Вход в систему");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Основная панель с градиентом
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Заголовок
        JLabel title = new JLabel("Фитнес-центр PRO", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        // Подзаголовок
        JLabel subtitle = new JLabel("Система управления абонементами", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 220, 220));
        subtitle.setBorder(new EmptyBorder(0, 0, 25, 0));
        
        // Панель формы
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(255, 255, 255, 150), 1, true),
            new EmptyBorder(25, 25, 15, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Поле логина
        JLabel userLabel = new JLabel("Логин:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(userLabel, gbc);
        
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(180, 180, 180), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        usernameField.setBackground(new Color(250, 250, 250));
        usernameField.setToolTipText("Введите имя пользователя");
        
        // Подсказка в поле логина
        usernameField.setText("Введите логин");
        usernameField.setForeground(Color.GRAY);
        
        usernameField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (usernameField.getText().equals("Введите логин")) {
                    usernameField.setText("");
                    usernameField.setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (usernameField.getText().isEmpty()) {
                    usernameField.setText("Введите логин");
                    usernameField.setForeground(Color.GRAY);
                }
            }
        });
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(usernameField, gbc);
        
        // Поле пароля
        JLabel passLabel = new JLabel("Пароль:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(passLabel, gbc);
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(180, 180, 180), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        passwordField.setBackground(new Color(250, 250, 250));
        passwordField.setEchoChar('•');
        passwordField.setToolTipText("Введите пароль");
        
        // Подсказка под полем пароля
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(passwordPanel, gbc);
        
        // Подсказка под полями
        JLabel fieldHint = new JLabel("<html><i>Для теста: moderator / password</i></html>");
        fieldHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        fieldHint.setForeground(new Color(200, 200, 200));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(fieldHint, gbc);
        
        // Статус
        statusLabel = new JLabel("Введите данные для входа");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(255, 255, 200));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(statusLabel, gbc);
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        GridBagConstraints gbcButtons = new GridBagConstraints();
        gbcButtons.insets = new Insets(5, 10, 5, 10);
        
        // Кнопка с тестовыми данными
        JButton testButton = new JButton("Тестовый доступ");
        testButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        testButton.setBackground(INFO_COLOR);
        testButton.setForeground(Color.WHITE);
        testButton.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(INFO_COLOR.darker(), 1),
            new EmptyBorder(8, 20, 8, 20)
        ));
        testButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        testButton.addActionListener(e -> {
            usernameField.setText("moderator");
            usernameField.setForeground(Color.BLACK);
            passwordField.setText("password");
            statusLabel.setText("Данные подставлены. Нажмите 'Войти'");
            statusLabel.setForeground(SUCCESS_COLOR);
        });
        
        gbcButtons.gridx = 0;
        gbcButtons.gridy = 0;
        buttonPanel.add(testButton, gbcButtons);
        
        // Кнопка входа
        loginButton = new JButton("Войти в систему");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(SUCCESS_COLOR);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(SUCCESS_COLOR.darker(), 1),
            new EmptyBorder(10, 30, 10, 30)
        ));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(this::doLogin);
        
        gbcButtons.gridx = 1;
        buttonPanel.add(loginButton, gbcButtons);
        
        // Подсказка с данными для входа
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        hintPanel.setOpaque(false);
        
        JLabel hintLabel = new JLabel("<html><center>"
            + "<b>Другие тестовые пользователи:</b><br>"
            + "• <b>user</b> / password (только просмотр)<br>"
            + "• <b>creator</b> / password (просмотр)"
            + "</center></html>");
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(new Color(220, 220, 220));
        hintLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        hintPanel.add(hintLabel);
        
        // Собираем интерфейс
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(title, BorderLayout.NORTH);
        centerPanel.add(subtitle, BorderLayout.CENTER);
        centerPanel.add(formPanel, BorderLayout.SOUTH);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setOpaque(false);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(hintPanel, BorderLayout.SOUTH);
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        
        // Enter = вход
        getRootPane().setDefaultButton(loginButton);
        
        // Фокус на поле логина
        SwingUtilities.invokeLater(() -> {
            usernameField.requestFocus();
            usernameField.selectAll();
        });
    }

    private void doLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Проверка подсказок
        if (username.equals("Введите логин") || username.isEmpty()) {
            showError("Введите логин");
            usernameField.requestFocus();
            usernameField.selectAll();
            return;
        }
        
        if (password.isEmpty()) {
            showError("Введите пароль");
            passwordField.requestFocus();
            return;
        }
        
        // Анимация загрузки
        loginButton.setEnabled(false);
        loginButton.setText("Подключение...");
        statusLabel.setText("Проверка данных...");
        statusLabel.setForeground(Color.YELLOW);
        
        // Имитация задержки
        Timer delayTimer = new Timer(1500, ev -> {
            try {
                String encodedAuth = Base64.getEncoder()
                        .encodeToString((username + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                
                // Проверка соединения
                if (testConnection(encodedAuth)) {
                    statusLabel.setText("✓ Авторизация успешна");
                    statusLabel.setForeground(SUCCESS_COLOR);
                    
                    // Плавное открытие новой формы
                    SwingUtilities.invokeLater(() -> {
                        SubscriptionManagerForm mainForm = new SubscriptionManagerForm(encodedAuth);
                        mainForm.setVisible(true);
                        dispose();
                    });
                } else {
                    failedAttempts++;
                    showError("Неверный логин или пароль (попытка " + failedAttempts + " из 3)");
                    
                    // Капча после 3 попыток
                    if (failedAttempts >= 3) {
                        showCaptcha();
                    }
                }
            } catch (Exception ex) {
                showError("Ошибка подключения: " + ex.getMessage());
            } finally {
                loginButton.setEnabled(true);
                loginButton.setText("Войти в систему");
            }
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }
    
    private boolean testConnection(String authHeader) {
        try {
            java.net.URL url = new java.net.URL("http://localhost:8080/subscriptions/api");
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            
            int responseCode = conn.getResponseCode();
            System.out.println("Проверка подключения: код " + responseCode);
            
            return responseCode == 200;
        } catch (Exception e) {
            System.out.println("Ошибка подключения: " + e.getMessage());
            return false;
        }
    }
    
    private void showError(String message) {
        statusLabel.setText("✗ " + message);
        statusLabel.setForeground(ERROR_COLOR);
        
        // Анимация ошибки
        Timer blinkTimer = new Timer(200, ev -> {
            usernameField.setBackground(new Color(255, 230, 230));
            passwordField.setBackground(new Color(255, 230, 230));
        });
        blinkTimer.setRepeats(false);
        blinkTimer.start();
        
        Timer resetTimer = new Timer(1000, ev -> {
            usernameField.setBackground(new Color(250, 250, 250));
            passwordField.setBackground(new Color(250, 250, 250));
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }
    
    private void showCaptcha() {
        String captcha = generateCaptcha(5);
        
        // Создаем кастомное окно капчи
        JPanel captchaPanel = new JPanel(new BorderLayout(10, 10));
        captchaPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel captchaLabel = new JLabel("<html><div style='text-align:center;'>"
            + "<h3>Подтвердите, что вы не робот</h3>"
            + "<p>Введите текст ниже:</p>"
            + "<div style='font-size:24px; font-weight:bold; letter-spacing:5px; "
            + "background:#f0f0f0; padding:10px; border:2px dashed #ccc;'>"
            + captcha + "</div>"
            + "</div></html>", SwingConstants.CENTER);
        
        JTextField captchaField = new JTextField(10);
        captchaField.setFont(new Font("Arial", Font.BOLD, 16));
        captchaField.setHorizontalAlignment(JTextField.CENTER);
        
        captchaPanel.add(captchaLabel, BorderLayout.NORTH);
        captchaPanel.add(captchaField, BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(this, captchaPanel,
            "Подтверждение", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            String input = captchaField.getText().trim();
            if (input.equalsIgnoreCase(captcha)) {
                statusLabel.setText("✓ Капча пройдена успешно");
                statusLabel.setForeground(SUCCESS_COLOR);
                failedAttempts = 0; // Сброс счетчика
            } else {
                showError("Неверная капча! Попробуйте еще раз.");
            }
        } else {
            showError("Ввод капчи отменен");
        }
    }
    
    private String generateCaptcha(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    // Панель с градиентом
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, getWidth(), getHeight(), SECONDARY_COLOR);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}