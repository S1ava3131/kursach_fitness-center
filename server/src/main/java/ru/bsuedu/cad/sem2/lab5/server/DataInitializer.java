package ru.bsuedu.cad.sem2.lab5.server;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createUserIfNotExists("user", "user@example.com", "password", Role.USER);
        createUserIfNotExists("moderator", "moderator@example.com", "password", Role.MODERATOR);
        createUserIfNotExists("creator", "creator@example.com", "password", Role.TASK_CREATOR);
        
        // Добавляем тестовые абонементы, если их нет
        if (subscriptionRepository.count() == 0) {
            subscriptionRepository.save(new Subscription("Иван Петров", "Месячный", "2024-01-01", "2024-01-31", "ACTIVE"));
            subscriptionRepository.save(new Subscription("Мария Сидорова", "Годовой", "2024-01-01", "2024-12-31", "ACTIVE"));
            subscriptionRepository.save(new Subscription("Алексей Иванов", "Разовый", "2024-01-15", "2024-01-15", "EXPIRED"));
            subscriptionRepository.save(new Subscription("Елена Смирнова", "Месячный", "2024-02-01", "2024-02-28", "SUSPENDED"));
            subscriptionRepository.save(new Subscription("Дмитрий Козлов", "Квартальный", "2024-03-01", "2024-05-31", "ACTIVE"));
            System.out.println("Создано 5 тестовых абонементов");
        }
        
        System.out.println("Инициализация данных завершена");
        System.out.println("Доступные пользователи:");
        System.out.println("- user/password (роль: USER)");
        System.out.println("- moderator/password (роль: MODERATOR)");
        System.out.println("- creator/password (роль: TASK_CREATOR)");
    }

    private void createUserIfNotExists(String name, String email, String password, Role role) {
        if (userRepository.findByName(name).isEmpty()) {
            User user = new User(name, email, passwordEncoder.encode(password), role);
            userRepository.save(user);
            System.out.println("Создан пользователь: " + name + " (роль: " + role + ")");
        }
    }
}