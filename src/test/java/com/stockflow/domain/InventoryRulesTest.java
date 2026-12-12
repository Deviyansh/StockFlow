package com.stockflow.domain;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class InventoryRulesTest {
 @Test void availableExcludesReserved(){assertEquals(7,InventoryRules.available(10,3));}
 @Test void exactAvailableQuantityCanBeReserved(){assertTrue(InventoryRules.canReserve(10,3,7));}
 @Test void oversellingIsRejected(){assertFalse(InventoryRules.canReserve(10,3,8));}
 @Test void invalidInventorySnapshotFails(){assertThrows(IllegalArgumentException.class,()->InventoryRules.available(2,3));}
}
