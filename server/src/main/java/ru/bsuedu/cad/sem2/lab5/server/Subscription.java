package ru.bsuedu.cad.sem2.lab5.server;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String clientName; // Имя клиента

    @Column(nullable = false)
    private String subscriptionType; // Тип абонемента

    private String status; // Статус абонемента (активен или неактивен)

    @Column(nullable = false)
    private String startDate; // Дата начала абонемента

    @Column(nullable = false)
    private String expirationDate; // Дата окончания абонемента

    // Конструктор по умолчанию
    public Subscription() {}

    // Конструктор с параметрами
    public Subscription(String clientName, String subscriptionType, String startDate, String expirationDate, String status) {
        this.clientName = clientName;
        this.subscriptionType = subscriptionType;
        this.startDate = startDate;
        this.expirationDate = expirationDate;
        this.status = status;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }
}
