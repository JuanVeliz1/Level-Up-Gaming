package levelUp_backEnd.levelup.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    private int cantidad;
    private int total;
    private String estado;   // PAGADO / ERROR

    @Lob
    private String rawPayload;
}
