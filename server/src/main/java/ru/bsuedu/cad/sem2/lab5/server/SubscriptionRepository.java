package ru.bsuedu.cad.sem2.lab5.server;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    // Здесь можно добавить кастомные запросы, если потребуется
    // Например, поиск абонемента по имени клиента
    List<Subscription> findByClientName(String clientName);
}
