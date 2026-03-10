package poly.com.asm.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    Integer id;
    String name;
    Double price;
    Integer qty = 1;
    String image;
    String size; 
}