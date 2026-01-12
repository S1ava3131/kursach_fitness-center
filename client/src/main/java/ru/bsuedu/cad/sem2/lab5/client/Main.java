package ru.bsuedu.cad.sem2.lab5.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Показываем splash screen
        showSplashScreen();
        
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
    
    private static void showSplashScreen() {
        JWindow splash = new JWindow();
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(41, 128, 185));
        
        // Заголовок
        JLabel title = new JLabel("Фитнес-центр PRO", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(30, 20, 10, 20));
        
        // Подзаголовок
        JLabel subtitle = new JLabel("Курсовой проект - Управление абонементами", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(200, 220, 255));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        
        // Автор
        JLabel author = new JLabel("Студент: [Ваше имя]", SwingConstants.CENTER);
        author.setFont(new Font("Arial", Font.ITALIC, 12));
        author.setForeground(new Color(180, 200, 255));
        author.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Индикатор загрузки
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));
        
        content.add(title, BorderLayout.NORTH);
        content.add(subtitle, BorderLayout.CENTER);
        content.add(author, BorderLayout.SOUTH);
        content.add(progressBar, BorderLayout.SOUTH);
        
        splash.setContentPane(content);
        splash.setSize(500, 300);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);
        
        // Закрываем через 2 секунды
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        splash.dispose();
    }
}