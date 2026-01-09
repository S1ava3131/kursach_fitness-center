package ru.bsuedu.cad.sem2.lab5.server;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    // REST: получить список абонементов (для клиента)
    // USER и MODERATOR могут смотреть
    @GetMapping("/api")
    @PreAuthorize("hasAnyRole('USER','MODERATOR')")
    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    // REST: добавить абонемент (для клиента)
    // Только MODERATOR может добавлять
    @PostMapping("/add")
    @PreAuthorize("hasRole('MODERATOR')")
    public Subscription addSubscription(@RequestBody Subscription subscription) {
        // если статус не передали — сделаем по умолчанию
        if (subscription.getStatus() == null || subscription.getStatus().isBlank()) {
            subscription.setStatus("ACTIVE");
        }
        return subscriptionRepository.save(subscription);
    }

    // REST: обновить статус (для клиента)
    @PostMapping("/update/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Subscription> updateSubscriptionStatus(@PathVariable Long id,
                                                                @RequestParam String status) {
        Subscription subscription = subscriptionRepository.findById(id).orElse(null);
        if (subscription == null) {
            return ResponseEntity.notFound().build();
        }
        subscription.setStatus(status);
        return ResponseEntity.ok(subscriptionRepository.save(subscription));
    }

    // REST: удалить абонемент (для клиента)
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        if (!subscriptionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        subscriptionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
