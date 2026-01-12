package ru.bsuedu.cad.sem2.lab5.server;

import jakarta.persistence.*;

@Entity
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String clientName;

    @Column(nullable = false)
    private String subscriptionType;

    private String status = "ACTIVE"; // По умолчанию активен

    @Column(nullable = false)
    private String startDate;

    @Column(nullable = false)
    private String expirationDate;

    // Конструкторы
    public Subscription() {}

    public Subscription(String clientName, String subscriptionType, String startDate, String expirationDate) {
        this.clientName = clientName;
        this.subscriptionType = subscriptionType;
        this.startDate = startDate;
        this.expirationDate = expirationDate;
    }

    public Subscription(String clientName, String subscriptionType, String startDate, String expirationDate, String status) {
        this.clientName = clientName;
        this.subscriptionType = subscriptionType;
        this.startDate = startDate;
        this.expirationDate = expirationDate;
        this.status = status != null ? status : "ACTIVE";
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

    @Override
    public String toString() {
        return "Subscription{" +
                "id=" + id +
                ", clientName='" + clientName + '\'' +
                ", type='" + subscriptionType + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}