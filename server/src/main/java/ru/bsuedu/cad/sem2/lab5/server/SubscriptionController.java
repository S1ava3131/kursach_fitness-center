package ru.bsuedu.cad.sem2.lab5.server;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @GetMapping("/api")
    @PreAuthorize("hasAnyRole('USER','MODERATOR','TASK_CREATOR')")
    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Subscription> addSubscription(@RequestBody Subscription subscription) {
        if (subscription.getStatus() == null || subscription.getStatus().isBlank()) {
            subscription.setStatus("ACTIVE");
        }
        Subscription saved = subscriptionRepository.save(subscription);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<?> updateSubscriptionStatus(@PathVariable Long id,
                                                     @RequestParam String status) {
        return subscriptionRepository.findById(id)
                .map(subscription -> {
                    subscription.setStatus(status);
                    Subscription updated = subscriptionRepository.save(subscription);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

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