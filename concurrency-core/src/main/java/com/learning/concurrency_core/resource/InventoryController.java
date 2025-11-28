package com.learning.concurrency_core.resource;


import com.learning.concurrency_core.dto.request.InventoryUpdateRequest;
import com.learning.concurrency_core.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/update/optimistic")
    public String updateInventoryOptimistic(@RequestBody InventoryUpdateRequest req) {
        try {
            return inventoryService.updateInventoryOptimistic(req);
        } catch (Exception e) {
            return "Got New Error " + e.getMessage();
        }
    }

    @PostMapping("/update/pessimistic")
    public String updateInventoryPessimistic(@RequestBody InventoryUpdateRequest req) {
        try {
            return inventoryService.updateInventoryPessimistic(req);
        } catch (Exception e) {
            return "Got New Error " + e.getMessage();
        }
    }
}
