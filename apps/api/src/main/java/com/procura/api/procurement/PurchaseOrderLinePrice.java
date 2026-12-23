package com.procura.api.procurement;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseOrderLinePrice(UUID requisitionLineId, BigDecimal unitPrice) {
}
