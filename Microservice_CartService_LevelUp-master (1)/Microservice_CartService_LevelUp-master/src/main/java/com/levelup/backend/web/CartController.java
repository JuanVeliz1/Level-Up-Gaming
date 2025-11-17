package com.levelup.backend.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.levelup.backend.model.Cart;
import com.levelup.backend.service.CartService;
import com.levelup.backend.web.dto.CartDtos.AddItemRequest;
import com.levelup.backend.web.dto.CartDtos.CartResponse;
import com.levelup.backend.web.dto.CartDtos.ReplaceCartRequest;
import com.levelup.backend.web.dto.CartDtos.UpdateQtyRequest;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin


public class CartController {
    
    private final CartService service;
    private final RestTemplate restTemplate;

    public CartController(CartService service, RestTemplate restTemplate) {
        this.service = service;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/{userId}")
    public CartResponse get(@PathVariable("userId") Long userId) {
        Cart c = service.getOrCreate(userId);
        return CartMappers.toResponse(c);
    }

    @PostMapping("/{userId}/items")
    public CartResponse addItem(@PathVariable("userId") Long userId,
                                @RequestBody AddItemRequest req) {
        Cart c = service.addItem(userId, req);
        return CartMappers.toResponse(c);
    }

    @PatchMapping("/{userId}/items/{itemId}")
    public CartResponse updateQty(@PathVariable("userId") Long userId,
                                  @PathVariable("itemId") Long itemId,
                                  @RequestBody UpdateQtyRequest req) {
        Cart c = service.updateQty(userId, itemId, req.qty);
        return CartMappers.toResponse(c);
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    public CartResponse removeItem(@PathVariable("userId") Long userId,
                                   @PathVariable("itemId") Long itemId) {
        Cart c = service.removeItem(userId, itemId);
        return CartMappers.toResponse(c);
    }

    @DeleteMapping("/{userId}")
    public CartResponse clear(@PathVariable("userId") Long userId) {
        Cart c = service.clear(userId);
        return CartMappers.toResponse(c);
    }

    @PutMapping("/{userId}")
    public CartResponse replace(@PathVariable("userId") Long userId,
                                @RequestBody ReplaceCartRequest req) {
        Cart c = service.replaceCart(userId, req);
        return CartMappers.toResponse(c);
    // Simple local DTO used to send payment data to the payment service
        }
    
// Simple local DTO used to send payment data to the payment service
    public static class PaymentRequest {
        private Long userId;
        private Object items;
        private Double total;

        // no-arg constructor for JSON deserialization
        public PaymentRequest() {
        }

        public PaymentRequest(Long userId, Object items, Double total) {
            this.userId = userId;
            this.items = items;
            this.total = total;
        }

        public Long getUserId() {
            return userId;
        }

        public Object getItems() {
            return items;
        }

        public Double getTotal() {
            return total;
        }
    }

    // DTO representing a created payment returned by the payment service
    public static class Payment {
        private Long id;
        private Long userId;
        private Double total;

        public Payment() {
        }

        public Long getId() {
            return id;
        }

        public Long getUserId() {
            return userId;
        }

        public Double getTotal() {
            return total;
        }
    }

    // DTO used to create a bill in the billing service
    public static class BillRequest {
        private Long paymentId;
        private Long userId;
        private Double total;

        public BillRequest() {
        }

        public BillRequest(Long paymentId, Long userId, Double total) {
            this.paymentId = paymentId;
            this.userId = userId;
            this.total = total;
        }

        public Long getPaymentId() {
            return paymentId;
        }

        public Long getUserId() {
            return userId;
        }

        public Double getTotal() {
            return total;
        }
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody PaymentRequest request) {

        restTemplate.postForObject(
                "http://localhost:8083/payment/create",
                request,
                Void.class
        );

        return ResponseEntity.ok("Checkout enviado al servicio de pagos");
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequest request) {

        // Call payment service directly via restTemplate and receive Payment DTO
        Payment payment = restTemplate.postForObject(
                "http://localhost:8083/payment/create",
                request,
                Payment.class
        );

        // Crear boleta
        BillRequest billReq = new BillRequest(
                payment.getId(),
                payment.getUserId(),
                payment.getTotal()
        );

        restTemplate.postForObject(
                "http://localhost:8084/bill/create",
                billReq,
                Void.class
        );

        return ResponseEntity.ok(payment);
    }

}
    

