package com.learning.concurrency_core.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryUpdateRequest {
    private Long inventoryId;
    private Integer quantityToDeduct; // quantity to reduce from inventory
    private String updatedBy;
}