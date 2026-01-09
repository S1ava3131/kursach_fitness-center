package ru.bsuedu.cad.sem2.lab5.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class SubscriptionManagerForm extends JFrame {

    private final String authHeader;
    private JTable table;
    private DefaultTableModel tableModel;

    public SubscriptionManagerForm(String authHeader) {
        this.authHeader = authHeader;

        setTitle("Фитнес-центр — Абонементы");
        setSize(850, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        // Заголовок
        JLabel title = new JLabel("Управление абонементами");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(new Color(50, 100, 150)); // красивый цвет
        root.add(title, BorderLayout.NORTH);

        // Таблица
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Клиент", "Тип абонемента", "Дата начала", "Дата окончания", "Статус"},
                0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);

        root.add(new JScrollPane(table), BorderLayout.CENTER);

        // Кнопки
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        JButton refreshBtn = new JButton("Обновить список");
        JButton addBtn = new JButton("Добавить абонемент");
        JButton deleteBtn = new JButton("Удалить");
        JButton statusBtn = new JButton("Изменить статус");

        refreshBtn.setBackground(new Color(100, 200, 100)); // зелёный цвет
        addBtn.setBackground(new Color(50, 120, 250)); // синий цвет
        deleteBtn.setBackground(new Color(250, 80, 80)); // красный цвет
        statusBtn.setBackground(new Color(255, 165, 0)); // оранжевый цвет

        refreshBtn.setForeground(Color.WHITE);
        addBtn.setForeground(Color.WHITE);
        deleteBtn.setForeground(Color.WHITE);
        statusBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> loadSubscriptions());
        addBtn.addActionListener(e -> showAddDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        statusBtn.addActionListener(e -> changeStatus());

        buttons.add(refreshBtn);
        buttons.add(addBtn);
        buttons.add(deleteBtn);
        buttons.add(statusBtn);

        root.add(buttons, BorderLayout.SOUTH);

        // Загрузка при старте
        loadSubscriptions();
    }

    /* ===================== ЗАГРУЗКА ===================== */

    private void loadSubscriptions() {
        try {
            URL url = new URL("http://localhost:8080/subscriptions/api");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() != 200) {
                showError("Не удалось загрузить список абонементов (код " + conn.getResponseCode() + ")");
                return;
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String json = in.readLine();
            in.close();

            parseAndFillTable(json);

        } catch (Exception ex) {
            showError("Ошибка подключения к серверу:\n" + ex.getMessage());
        }
    }

    private void parseAndFillTable(String json) {
        tableModel.setRowCount(0);
        if (json == null || json.length() < 2) return;

        json = json.substring(1, json.length() - 1); // убрать [ ]

        if (json.isBlank()) return;

        String[] items = json.split("\\},\\{");

        for (String item : items) {
            item = item.replace("{", "").replace("}", "");
            String[] fields = item.split(",");

            Object[] row = new Object[6];
            for (String f : fields) {
                String[] kv = f.split(":");
                if (kv.length != 2) continue;

                String key = kv[0].replace("\"", "").trim();
                String val = kv[1].replace("\"", "").trim();

                switch (key) {
                    case "id" -> row[0] = val;
                    case "clientName" -> row[1] = val;
                    case "subscriptionType" -> row[2] = val;
                    case "startDate" -> row[3] = val;
                    case "expirationDate" -> row[4] = val;
                    case "status" -> row[5] = val;
                }
            }
            tableModel.addRow(row);
        }
    }

    /* ===================== ДОБАВЛЕНИЕ ===================== */

    private void showAddDialog() {
        JTextField client = new JTextField();
        JTextField type = new JTextField();
        JTextField start = new JTextField("2026-01-01");
        JTextField end = new JTextField("2026-12-31");

        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel("Имя клиента:"));
        p.add(client);
        p.add(new JLabel("Тип абонемента (например: Месячный):"));
        p.add(type);
        p.add(new JLabel("Дата начала (YYYY-MM-DD):"));
        p.add(start);
        p.add(new JLabel("Дата окончания (YYYY-MM-DD):"));
        p.add(end);

        int res = JOptionPane.showConfirmDialog(this, p,
                "Добавление абонемента", JOptionPane.OK_CANCEL_OPTION);

        if (res != JOptionPane.OK_OPTION) return;

        try {
            URL url = new URL("http://localhost:8080/subscriptions/add");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = String.format(
                    "{\"clientName\":\"%s\",\"subscriptionType\":\"%s\",\"startDate\":\"%s\",\"expirationDate\":\"%s\"}",
                    client.getText(), type.getText(), start.getText(), end.getText()
            );

            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes());
            }

            if (conn.getResponseCode() == 200 || conn.getResponseCode() == 201) {
                loadSubscriptions();
            } else {
                showError("Не удалось добавить абонемент (код " + conn.getResponseCode() + ")");
            }

        } catch (Exception ex) {
            showError("Ошибка при добавлении:\n" + ex.getMessage());
        }
    }

    /* ===================== УДАЛЕНИЕ ===================== */

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Выберите абонемент для удаления.");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        if (JOptionPane.showConfirmDialog(this,
                "Удалить выбранный абонемент?", "Подтверждение",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try {
            URL url = new URL("http://localhost:8080/subscriptions/delete/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() == 204) {
                loadSubscriptions();
            } else {
                showError("Ошибка удаления (код " + conn.getResponseCode() + ")");
            }

        } catch (Exception ex) {
            showError("Ошибка подключения:\n" + ex.getMessage());
        }
    }

    /* ===================== СТАТУС ===================== */

    private void changeStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Выберите абонемент для изменения статуса.");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        String newStatus = JOptionPane.showInputDialog(this,
                "Введите новый статус (например: ACTIVE / EXPIRED):");

        if (newStatus == null || newStatus.isBlank()) return;

        try {
            URL url = new URL("http://localhost:8080/subscriptions/update/" + id + "?status=" + newStatus);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() == 200) {
                loadSubscriptions();
            } else {
                showError("Ошибка обновления (код " + conn.getResponseCode() + ")");
            }

        } catch (Exception ex) {
            showError("Ошибка:\n" + ex.getMessage());
        }
    }

    /* ===================== ВСПОМОГАТЕЛЬНОЕ ===================== */

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
