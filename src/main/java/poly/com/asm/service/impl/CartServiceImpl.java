package poly.com.asm.service.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import poly.com.asm.dao.ProductDAO;
import poly.com.asm.entity.Product;
import poly.com.asm.model.CartItem;
import poly.com.asm.service.CartService;

@Service
@SessionScope
public class CartServiceImpl implements CartService {

    @Autowired
    ProductDAO pdao;

    // Đổi Key thành String để lưu theo cấu trúc "id-size"
    Map<String, CartItem> map = new HashMap<>();

    @Override
    public void add(Integer id, String size, Integer qty) {
        // Tạo mã định danh duy nhất cho sản phẩm kèm size
        String key = id + (size != null ? "-" + size : ""); 
        
        CartItem item = map.get(key);
        if (item == null) {
            Product p = pdao.findById(id).orElse(null);
            if (p != null) {
                item = new CartItem(p.getId(), p.getName(), p.getPrice(), qty, p.getImage(), size);
                map.put(key, item);
            }
        } else {
            item.setQty(item.getQty() + qty);
        }
    }

    @Override
    public void remove(String key) { 
        map.remove(key);
    }

    @Override
    public void update(String key, int qty) {
        CartItem item = map.get(key);
        if (item != null) {
            item.setQty(qty);
        }
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Collection<CartItem> getItems() {
        return map.values();
    }

    @Override
    public int getCount() {
        return map.values().stream().mapToInt(item -> item.getQty()).sum();
    }

    @Override
    public double getAmount() {
        return map.values().stream().mapToDouble(item -> item.getPrice() * item.getQty()).sum();
    }
}