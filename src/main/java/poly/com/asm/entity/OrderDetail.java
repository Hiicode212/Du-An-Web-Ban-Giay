package poly.com.asm.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "Orderdetails")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Double price;
    Integer quantity;
    String size;

    @ManyToOne
    @JoinColumn(name = "Orderid")
    Order order;

    @ManyToOne
    @JoinColumn(name = "Productid")
    Product product;
}