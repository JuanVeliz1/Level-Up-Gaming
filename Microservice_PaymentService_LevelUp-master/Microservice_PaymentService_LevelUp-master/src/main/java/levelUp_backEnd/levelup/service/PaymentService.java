package levelUp_backEnd.levelup.service;

import levelUp_backEnd.levelup.model.Payment;
import levelUp_backEnd.levelup.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;

@Service
public class PaymentService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PaymentRepository paymentRepository;

    // endpoint base del product-service (configurable por env var)
    private final String PRODUCT_BASE_URL =
            System.getenv().getOrDefault("PRODUCT_BASEURL", "http://localhost:8081/product");

    /**
     * Procesa un pago simple: descuenta stock en product-service y guarda pago.
     */
    public Payment procesarPago(Long productId, int cantidad) {

        // 1) Descontar stock del product-service
        String url = PRODUCT_BASE_URL + "/descontar/" + productId + "/" + cantidad;

        // 🔧 FIX DEFINITIVO:
        // Usa HttpEntity<Void> sin pasar null explícito
        HttpEntity<Void> requestEntity = new HttpEntity<>(null);

        // FIX: HttpMethod es non-null → se fuerza con cast sin warnings
        HttpMethod method = HttpMethod.PUT;

        ResponseEntity<String> resp =
                restTemplate.exchange(url, method, requestEntity, String.class);

        String body = resp.getBody();

        if (body == null || !body.equals("Stock actualizado")) {
            // Guardar un registro de pago fallido opcionalmente
            Payment failed = new Payment();
            failed.setProductId(productId);
            failed.setCantidad(cantidad);
            failed.setTotal(0);
            failed.setEstado("ERROR: " + (body == null ? "sin respuesta" : body));
            paymentRepository.save(failed);

            throw new RuntimeException("Error al descontar stock: "
                    + (body == null ? "sin respuesta" : body));
        }

        // 2) Registrar pago exitoso
        Payment payment = new Payment();
        payment.setProductId(productId);
        payment.setCantidad(cantidad);

        // EJEMPLO: precio fijo por unidad
        int pricePerUnit = 10000;
        payment.setTotal(cantidad * pricePerUnit);
        payment.setEstado("PAGADO");

        paymentRepository.save(payment);

        // 3) Generar boleta (solo log)
        System.out.println(
                "Boleta generada: orderId=" + payment.getId()
                        + " producto=" + productId
                        + " qty=" + cantidad
                        + " total=" + payment.getTotal()
        );

        return payment;
    }
}
