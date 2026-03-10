package poly.com.asm.service;

import java.util.Collection;
import poly.com.asm.model.CartItem;

public interface CartService {

    void add(Integer id, String size, Integer qty);


    void remove(String key);

    void update(String key, int qty);

    void clear();

    Collection<CartItem> getItems();

    int getCount();

    double getAmount();
}