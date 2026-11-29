package com.example.weather_order_assistant_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.weather_order_assistant_system.entity.PurchaseOrder;
import com.example.weather_order_assistant_system.repository.ProductRepository;
import com.example.weather_order_assistant_system.repository.PurchaseOrderItemRepository;
import com.example.weather_order_assistant_system.repository.PurchaseOrderRepository;
import com.example.weather_order_assistant_system.repository.SupplierRepository;
import com.example.weather_order_assistant_system.request.PurchaseOrderRequest;
import com.example.weather_order_assistant_system.request.PurchaseOrderUpdateRequest;

/**
 * 單張採購單前後端共用最早到貨日政策的 Service 測試。
 * 固定時間邊界 11:59:59／12:00:00 已由 PurchaseDeliveryDatePolicyTest 驗證。
 */
@ExtendWith(MockitoExtension.class)
class PurchaseOrderDeliveryValidationTest {

    @Mock private PurchaseOrderRepository purchaseOrderRepository;
    @Mock private SupplierRepository supplierRepository;
    @Mock private ProductRepository productRepository;
    @Mock private PurchaseOrderItemRepository purchaseOrderItemRepository;
    @InjectMocks private PurchaseOrderService service;

    @Test
    void createRejectsDateEarlierThanPolicyBeforeWritingDatabase() {
        LocalDate earliest = PurchaseDeliveryDatePolicy.earliestDeliveryDate();
        PurchaseOrderRequest request = new PurchaseOrderRequest();
        request.setExpectedDeliveryDate(earliest.minusDays(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.createOrder(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(supplierRepository, productRepository,
                purchaseOrderRepository, purchaseOrderItemRepository);
    }

    @Test
    void updateRejectsDateEarlierThanPolicyBeforeReplacingItems() {
        LocalDate earliest = PurchaseDeliveryDatePolicy.earliestDeliveryDate();
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderStatus("DRAFT");
        when(purchaseOrderRepository.findActiveByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        PurchaseOrderUpdateRequest request = new PurchaseOrderUpdateRequest();
        request.setExpectedDeliveryDate(earliest.minusDays(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.updateOrder(1L, request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(supplierRepository, productRepository, purchaseOrderItemRepository);
    }
}
