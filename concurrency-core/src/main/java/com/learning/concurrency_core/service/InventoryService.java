package com.learning.concurrency_core.service;

import com.learning.concurrency_core.dto.request.InventoryUpdateRequest;
import com.learning.concurrency_core.entity.Inventory;
import com.learning.concurrency_core.repository.InventoryRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.hibernate.StaleStateException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class InventoryService {

    static int x = 0;
    private final InventoryRepository inventoryRepository;

    @Retryable(
            value = {
                    OptimisticLockException.class,
                    StaleStateException.class,
                    ObjectOptimisticLockingFailureException.class
            },
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 3, random = true)
    )
    @Transactional
    public String updateInventoryOptimistic(InventoryUpdateRequest req) {
        SimpleDateFormat sdf = new SimpleDateFormat("mm:ss");
        System.out.println(
                "Request Processed: " + x +
                        " " + req.getUpdatedBy() +
                        " | Thread: " + Thread.currentThread().getName() +
                        " | Time: " + sdf.format(new Date())
        );


        Inventory inventory = inventoryRepository.findInventoryForOptimisticLock(req.getInventoryId());
        if (inventory == null) {
            return "Inventory not found";
        }

        int newQuantity = inventory.getQuantity() - req.getQuantityToDeduct();

        if (newQuantity < 0) {
            return "Insufficient stock";
        }

        inventory.setQuantity(newQuantity);

        inventoryRepository.save(inventory);

        return "Inventory updated successfully. Remaining quantity: " + newQuantity;
    }

    @Transactional
    public String updateInventoryPessimistic(InventoryUpdateRequest req) throws InterruptedException {

        SimpleDateFormat sdf = new SimpleDateFormat("mm:ss");
        System.out.println(
                "Request Processed: " + x +
                        " " + req.getUpdatedBy() +
                        " | Thread: " + Thread.currentThread().getName() +
                        " | Time: " + sdf.format(new Date())
        );

        Inventory inventory = inventoryRepository.findInventoryForPessimisticLock(req.getInventoryId());
        if (inventory == null) {
            return "Inventory not found";
        }
        SimpleDateFormat sdf1 = new SimpleDateFormat("mm:ss");

        System.out.println("Request Processed Ended: " + req.getUpdatedBy() + " " + sdf1.format(new Date()));

        if (x == 0) {
            Thread.sleep(10000L);
            x++;
        }

        int newQuantity = inventory.getQuantity() - req.getQuantityToDeduct();

        if (newQuantity < 0) {
            return "Insufficient stock";
        }

        inventory.setQuantity(newQuantity);

        inventoryRepository.save(inventory);

        return "Inventory updated successfully. Remaining quantity: " + newQuantity;
    }
}

