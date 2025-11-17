package levelUp_backEnd.levelup.controller;

import levelUp_backEnd.levelup.model.Payment;
import levelUp_backEnd.levelup.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    // DTO para el procesamiento de pago real
    public static class ProcesarPagoRequest {

        @NotNull
        public Long productId;

        @NotNull
        @Positive
        public Integer cantidad;
    }

    @PostMapping("/procesar")
    public ResponseEntity<?> procesarPago(@Valid @RequestBody ProcesarPagoRequest req) {
        try {
            Payment p = service.procesarPago(req.productId, req.cantidad);
            return ResponseEntity.status(201).body(p);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());

        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Error interno al procesar pago");
        }
    }
}
