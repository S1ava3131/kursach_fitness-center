package ru.bsuedu.cad.sem2.lab5.client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

public class SubscriptionManagerForm extends JFrame {

    private final String authHeader;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel statsLabel;
    
    // Цвета для красивого дизайна
    private final Color PRIMARY_COLOR = new Color(52, 73, 94);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(230, 126, 34);
    private final Color ERROR_COLOR = new Color(231, 76, 60);
    private final Color INFO_COLOR = new Color(52, 152, 219);

    public SubscriptionManagerForm(String authHeader) {
        this.authHeader = authHeader;

        setTitle("Фитнес-центр — Управление абонементами");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Основной контейнер
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // ========== ВЕРХНЯЯ ПАНЕЛЬ ==========
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(PRIMARY_COLOR);
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel("Управление абонементами фитнес-центра");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        
        statsLabel = new JLabel("Загрузка...");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(200, 200, 200));
        
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(statsLabel, BorderLayout.EAST);
        
        // ========== ПАНЕЛЬ УПРАВЛЕНИЯ ==========
        JPanel controlPanel = new JPanel(new BorderLayout(10, 0));
        controlPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        // Кнопки действий
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        JButton refreshBtn = createStyledButton("Обновить", INFO_COLOR);
        JButton addBtn = createStyledButton("Добавить", SUCCESS_COLOR);
        JButton deleteBtn = createStyledButton("Удалить", ERROR_COLOR);
        JButton statusBtn = createStyledButton("Изменить статус", WARNING_COLOR);
        
        refreshBtn.addActionListener(e -> loadSubscriptions());
        addBtn.addActionListener(e -> showAddDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        statusBtn.addActionListener(e -> changeStatus());
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(statusBtn);
        
        controlPanel.add(buttonPanel, BorderLayout.WEST);
        
        // ========== ТАБЛИЦА ==========
        tableModel = new DefaultTableModel(
            new Object[]{"ID", "Клиент", "Тип", "Начало", "Окончание", "Статус", "Действия"},
            0
        ) {
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Только кнопка действий
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Настройка ширины столбцов
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        
        // Рендерер для статуса
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        
        // Рендерер для кнопки действий
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(200, 200, 200), 1));
        
        // ========== СТАТУСНАЯ ПАНЕЛЬ ==========
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        statusLabel = new JLabel("Готово к работе");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(Color.GRAY);
        
        // Обновление времени
        Timer clockTimer = new Timer(1000, e -> {
            timeLabel.setText(new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()));
        });
        clockTimer.start();
        
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(timeLabel, BorderLayout.EAST);
        
        // ========== СБОРКА ИНТЕРФЕЙСА ==========
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(controlPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        // Разделитель между controlPanel и таблицей
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, controlPanel, scrollPane);
        splitPane.setDividerLocation(60);
        splitPane.setEnabled(false);
        
        mainPanel.remove(scrollPane);
        mainPanel.remove(controlPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        
        // Загрузка данных при запуске
        loadSubscriptions();
        
        // Автообновление каждые 30 секунд
        Timer refreshTimer = new Timer(30000, e -> loadSubscriptions());
        refreshTimer.start();
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(color.darker(), 1),
            new EmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    /* ===================== ЗАГРУЗКА ДАННЫХ ===================== */

    private void loadSubscriptions() {
        statusLabel.setText("Загрузка данных...");
        statusLabel.setForeground(Color.BLACK);
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private String result;
            
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/subscriptions/api");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    
                    if (conn.getResponseCode() != 200) {
                        result = "Ошибка " + conn.getResponseCode();
                        return null;
                    }
                    
                    try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                        StringBuilder json = new StringBuilder();
                        String line;
                        while ((line = in.readLine()) != null) {
                            json.append(line);
                        }
                        result = json.toString();
                    }
                    
                } catch (Exception ex) {
                    result = "Ошибка: " + ex.getMessage();
                }
                return null;
            }
            
            @Override
            protected void done() {
                if (result == null || result.startsWith("Ошибка")) {
                    statusLabel.setText("✗ " + (result != null ? result : "Неизвестная ошибка"));
                    statusLabel.setForeground(ERROR_COLOR);
                } else {
                    parseAndFillTable(result);
                    updateStats();
                    statusLabel.setText("✓ Данные загружены: " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
                    statusLabel.setForeground(new Color(60, 180, 60));
                }
            }
        };
        
        worker.execute();
    }

    private void parseAndFillTable(String json) {
        tableModel.setRowCount(0);
        
        if (json == null || json.length() < 3) {
            return;
        }
        
        try {
            // Упрощенный парсинг JSON (без внешних библиотек)
            json = json.trim();
            
            // Убираем внешние квадратные скобки
            if (json.startsWith("[") && json.endsWith("]")) {
                json = json.substring(1, json.length() - 1);
            }
            
            if (json.isBlank()) return;
            
            // Разделяем объекты
            String[] items = json.split("\\},\\s*\\{");
            
            int active = 0, expired = 0, suspended = 0;
            
            for (int i = 0; i < items.length; i++) {
                String item = items[i];
                // Убираем фигурные скобки
                if (i == 0 && item.startsWith("{")) item = item.substring(1);
                if (i == items.length - 1 && item.endsWith("}")) item = item.substring(0, item.length() - 1);
                
                String[] fields = item.split(",");
                
                Object[] row = new Object[7];
                for (String f : fields) {
                    String[] kv = f.split(":", 2); // Разделяем только по первому двоеточию
                    if (kv.length < 2) continue;
                    
                    String key = kv[0].trim().replace("\"", "");
                    String val = kv[1].trim().replace("\"", "");
                    
                    switch (key) {
                        case "id" -> row[0] = val;
                        case "clientName" -> row[1] = val;
                        case "subscriptionType" -> row[2] = val;
                        case "startDate" -> row[3] = val;
                        case "expirationDate" -> row[4] = val;
                        case "status" -> {
                            row[5] = val;
                            if ("ACTIVE".equals(val)) active++;
                            else if ("EXPIRED".equals(val)) expired++;
                            else if ("SUSPENDED".equals(val)) suspended++;
                        }
                    }
                }
                
                row[6] = "Действия";
                tableModel.addRow(row);
            }
            
            // Обновляем статистику
            statsLabel.setText(String.format("Активных: %d | Просроченных: %d | Приостановленных: %d", 
                active, expired, suspended));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка парсинга: " + e.getMessage(), 
                "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void updateStats() {
        int total = tableModel.getRowCount();
        statsLabel.setText("Всего абонементов: " + total);
    }

    /* ===================== ДОБАВЛЕНИЕ ===================== */

    private void showAddDialog() {
        JDialog dialog = new JDialog(this, "Добавить абонемент", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(245, 245, 245));
        
        // Заголовок
        JLabel headerLabel = new JLabel("Новый абонемент", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(PRIMARY_COLOR);
        headerLabel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Основная форма
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Поле: Имя клиента
        JLabel clientLabel = new JLabel("Имя клиента:*");
        clientLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(clientLabel, gbc);
        
        JTextField clientField = new JTextField(20);
        clientField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clientField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(clientField, gbc);
        
        // Поле: Тип абонемента (выпадающий список)
        JLabel typeLabel = new JLabel("Тип абонемента:*");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(typeLabel, gbc);
        
        String[] types = {"Месячный", "Квартальный", "Полугодовой", "Годовой", "Разовый"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeCombo.setBackground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(typeCombo, gbc);
        
        // Поле: Дата начала (используем JTextField с подсказкой)
        JLabel startLabel = new JLabel("Дата начала:*");
        startLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        formPanel.add(startLabel, gbc);
        
        JTextField startField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 10);
        startField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        startField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(startField, gbc);
        
        // Поле: Дата окончания
        JLabel endLabel = new JLabel("Дата окончания:*");
        endLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(endLabel, gbc);
        
        JTextField endField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 10);
        endField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        endField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(endField, gbc);
        
        // Панель быстрых кнопок для дат
        JPanel quickDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        quickDatePanel.setBackground(Color.WHITE);
        
        JButton todayBtn = new JButton("Сегодня");
        todayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        todayBtn.setBackground(new Color(240, 240, 240));
        todayBtn.addActionListener(e -> {
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            startField.setText(today);
        });
        
        JButton monthBtn = new JButton("+1 месяц");
        monthBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        monthBtn.setBackground(new Color(240, 240, 240));
        monthBtn.addActionListener(e -> {
            try {
                String startDate = startField.getText();
                if (startDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date date = sdf.parse(startDate);
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(date);
                    cal.add(Calendar.MONTH, 1);
                    endField.setText(sdf.format(cal.getTime()));
                }
            } catch (Exception ex) {
                // ignore
            }
        });
        
        quickDatePanel.add(todayBtn);
        quickDatePanel.add(monthBtn);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(quickDatePanel, gbc);
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JButton cancelBtn = new JButton("Отмена");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setBackground(new Color(200, 200, 200));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        JButton saveBtn = new JButton("Сохранить");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveBtn.setBackground(SUCCESS_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String clientName = clientField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String startDate = startField.getText().trim();
            String endDate = endField.getText().trim();
            
            // Валидация
            StringBuilder errors = new StringBuilder();
            
            if (clientName.isEmpty()) {
                errors.append("• Имя клиента обязательно\n");
                clientField.setBackground(new Color(255, 230, 230));
            }
            
            if (!startDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                errors.append("• Дата начала должна быть в формате ГГГГ-ММ-ДД\n");
                startField.setBackground(new Color(255, 230, 230));
            }
            
            if (!endDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                errors.append("• Дата окончания должна быть в формате ГГГГ-ММ-ДД\n");
                endField.setBackground(new Color(255, 230, 230));
            }
            
            if (errors.length() > 0) {
                JOptionPane.showMessageDialog(dialog, 
                    "Исправьте ошибки:\n" + errors.toString(),
                    "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Создаем JSON
            String json = String.format(
                "{\"clientName\":\"%s\",\"subscriptionType\":\"%s\",\"startDate\":\"%s\",\"expirationDate\":\"%s\"}",
                clientName, type, startDate, endDate
            );
            
            // Отправляем запрос
            if (sendHttpRequest("http://localhost:8080/subscriptions/add", "POST", json)) {
                dialog.dispose();
                loadSubscriptions();
                JOptionPane.showMessageDialog(SubscriptionManagerForm.this, 
                    "Абонемент успешно добавлен", "Успех", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, 
                    "Ошибка при добавлении абонемента", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // Сброс цвета полей при фокусе
        clientField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) { clientField.setBackground(Color.WHITE); }
            public void focusLost(FocusEvent e) {}
        });
        
        startField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) { startField.setBackground(Color.WHITE); }
            public void focusLost(FocusEvent e) {}
        });
        
        endField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) { endField.setBackground(Color.WHITE); }
            public void focusLost(FocusEvent e) {}
        });
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        // Собираем диалог
        dialog.add(headerLabel, BorderLayout.NORTH);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Устанавливаем фокус на первое поле
        SwingUtilities.invokeLater(() -> clientField.requestFocus());
        
        dialog.setVisible(true);
    }

    /* ===================== УДАЛЕНИЕ ===================== */

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите абонемент для удаления", 
                "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();
        String client = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Удалить абонемент клиента '" + client + "'?",
            "Подтверждение удаления",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            statusLabel.setText("Удаление...");
            
            if (sendHttpRequest("http://localhost:8080/subscriptions/delete/" + id, "DELETE", null)) {
                loadSubscriptions();
                JOptionPane.showMessageDialog(this, 
                    "Абонемент успешно удален", "Успех", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Ошибка при удалении абонемента", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* ===================== ИЗМЕНЕНИЕ СТАТУСА ===================== */

    private void changeStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите абонемент", 
                "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();
        String currentStatus = tableModel.getValueAt(row, 5).toString();
        
        String[] statuses = {"ACTIVE", "EXPIRED", "SUSPENDED"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
            "Текущий статус: " + currentStatus + "\nВыберите новый статус:",
            "Изменение статуса",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            currentStatus);

        if (newStatus != null && !newStatus.isEmpty()) {
            statusLabel.setText("Обновление статуса...");
            
            try {
                // Отправляем POST запрос с параметром status
                String url = "http://localhost:8080/subscriptions/update/" + id + "?status=" + newStatus;
                
                if (sendHttpRequest(url, "POST", null)) {
                    loadSubscriptions();
                    JOptionPane.showMessageDialog(this, 
                        "Статус успешно изменен на: " + newStatus, 
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Ошибка при изменении статуса", "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Ошибка: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /* ===================== ОБЩИЙ МЕТОД ДЛЯ HTTP ЗАПРОСОВ ===================== */
    
    private boolean sendHttpRequest(String urlString, String method, String jsonBody) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            if (jsonBody != null && (method.equals("POST") || method.equals("PUT"))) {
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonBody.getBytes("UTF-8");
                    os.write(input, 0, input.length);
                }
            }
            
            int responseCode = conn.getResponseCode();
            System.out.println("HTTP " + method + " " + urlString + " - " + responseCode);
            
            return responseCode == 200 || responseCode == 201 || responseCode == 204;
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Ошибка соединения: " + ex.getMessage(), 
                "Ошибка сети", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    /* ===================== КЛАССЫ РЕНДЕРЕРОВ ===================== */
    
    class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String status = value.toString();
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                
                switch (status) {
                    case "ACTIVE":
                        setForeground(new Color(39, 174, 96));
                        setText("АКТИВЕН");
                        break;
                    case "EXPIRED":
                        setForeground(new Color(192, 57, 43));
                        setText("ПРОСРОЧЕН");
                        break;
                    case "SUSPENDED":
                        setForeground(new Color(243, 156, 18));
                        setText("ПРИОСТАНОВЛЕН");
                        break;
                    default:
                        setText(status);
                }
            }
            
            return c;
        }
    }
    
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(INFO_COLOR);
            setForeground(Color.WHITE);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int row;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed) {
                String id = tableModel.getValueAt(row, 0).toString();
                String client = tableModel.getValueAt(row, 1).toString();
                
                String[] options = {"Продлить на месяц", "Приостановить", "Детали", "Отмена"};
                int choice = JOptionPane.showOptionDialog(button,
                    "Действия для абонемента клиента: " + client,
                    "Выберите действие",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);
                
                // Обработка выбора
                switch (choice) {
                    case 0: // Продлить на месяц
                        // Здесь можно добавить логику продления
                        JOptionPane.showMessageDialog(button, 
                            "Функция продления в разработке", "Инфо", JOptionPane.INFORMATION_MESSAGE);
                        break;
                    case 1: // Приостановить
                        // Автоматически меняем статус на SUSPENDED
                        String url = "http://localhost:8080/subscriptions/update/" + id + "?status=SUSPENDED";
                        if (sendHttpRequest(url, "POST", null)) {
                            loadSubscriptions();
                        }
                        break;
                    case 2: // Детали
                        String details = String.format(
                            "ID: %s\nКлиент: %s\nТип: %s\nНачало: %s\nОкончание: %s\nСтатус: %s",
                            tableModel.getValueAt(row, 0),
                            tableModel.getValueAt(row, 1),
                            tableModel.getValueAt(row, 2),
                            tableModel.getValueAt(row, 3),
                            tableModel.getValueAt(row, 4),
                            tableModel.getValueAt(row, 5)
                        );
                        JOptionPane.showMessageDialog(button, details, "Детали абонемента", 
                            JOptionPane.INFORMATION_MESSAGE);
                        break;
                }
            }
            isPushed = false;
            return label;
        }
        
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}