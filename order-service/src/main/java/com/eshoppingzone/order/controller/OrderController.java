package com.eshoppingzone.order.controller;

import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order Processing, Checkout, Delivery & Status Endpoints")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Place a new order (Checkout from Cart with Wallet/COD)")
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderDto created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Get all orders (Admin / General list)")
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details by ID")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all orders for a specific customer")
    public ResponseEntity<List<OrderDto>> getOrdersByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomerId(customerId));
    }

    @GetMapping("/delivery/{deliveryAgentId}")
    @Operation(summary = "Get orders assigned to a specific delivery agent")
    public ResponseEntity<List<OrderDto>> getOrdersByDeliveryAgent(@PathVariable Long deliveryAgentId) {
        return ResponseEntity.ok(orderService.getOrdersByDeliveryAgentId(deliveryAgentId));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all orders across the system")
    public ResponseEntity<List<OrderDto>> getAdminAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status (ORDERED -> SHIPPED -> DELIVERED)")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id,
                                                      @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }

    @PostMapping("/admin/{id}/assign/{deliveryAgentId}")
    @Operation(summary = "Admin: Assign delivery agent to an order")
    public ResponseEntity<OrderDto> assignDeliveryAgent(@PathVariable Long id,
                                                        @PathVariable Long deliveryAgentId) {
        return ResponseEntity.ok(orderService.assignDeliveryAgent(id, new AssignDeliveryAgentRequest(deliveryAgentId)));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order (Allowed only before SHIPPED, refunds wallet if applicable)")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable Long id,
                                                @RequestParam(name = "customerId", required = false) Long customerId,
                                                @RequestParam(name = "isAdmin", defaultValue = "false") boolean isAdmin) {
        return ResponseEntity.ok(orderService.cancelOrder(id, customerId, isAdmin));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete or cancel order alias")
    public ResponseEntity<OrderDto> deleteOrder(@PathVariable Long id,
                                                @RequestParam(name = "customerId", required = false) Long customerId,
                                                @RequestParam(name = "isAdmin", defaultValue = "false") boolean isAdmin) {
        return ResponseEntity.ok(orderService.cancelOrder(id, customerId, isAdmin));
    }

    @GetMapping("/merchant/{merchantId}")
    @Operation(summary = "Get orders containing items sold by a specific merchant")
    public ResponseEntity<List<OrderDto>> getOrdersByMerchant(@PathVariable Long merchantId) {
        return ResponseEntity.ok(orderService.getOrdersByMerchantId(merchantId));
    }

    @PutMapping("/{id}/accept-delivery")
    @Operation(summary = "Delivery Agent: Accept assigned delivery order")
    public ResponseEntity<OrderDto> acceptDelivery(
            @PathVariable Long id,
            @RequestParam Long deliveryAgentId) {
        return ResponseEntity.ok(orderService.acceptDelivery(id, deliveryAgentId));
    }

    @PutMapping("/{id}/reject-delivery")
    @Operation(summary = "Delivery Agent: Reject assigned delivery order")
    public ResponseEntity<OrderDto> rejectDelivery(
            @PathVariable Long id,
            @RequestParam Long deliveryAgentId) {
        return ResponseEntity.ok(orderService.rejectDelivery(id, deliveryAgentId));
    }

    @GetMapping("/{id}/invoice")
    @Operation(summary = "Generate and fetch detailed customer invoice for an order")
    public ResponseEntity<com.eshoppingzone.order.dto.InvoiceDto> getInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getInvoice(id));
    }
}
