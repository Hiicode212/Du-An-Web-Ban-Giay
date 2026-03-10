package poly.com.asm.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.com.asm.dao.*;
import poly.com.asm.entity.*;
import poly.com.asm.service.*;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired OrderDAO odao;
    @Autowired ProductDAO pdao; 
    @Autowired CartService cart; 

    @Transactional
    @Override
    public Order create(Order order) {
        // Tự động tạo danh sách chi tiết kèm SIZE từ giỏ hàng
        List<OrderDetail> details = cart.getItems().stream().map(item -> {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(pdao.findById(item.getId()).get()); 
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQty()); 
            detail.setSize(item.getSize()); // Quan trọng: Lưu size giày
            return detail;
        }).collect(Collectors.toList());

        order.setOrderDetails(details); // Gán vào order để Cascade tự lưu
        Order savedOrder = odao.save(order);
        cart.clear(); 
        return savedOrder;
    }

    @Override
    public void update(Order order) { odao.save(order); }
    
    @Override
    public Order findById(Long id) { return odao.findById(id).orElse(null); }
    
    @Override
    public List<Order> findByAccount(Account acc) { return odao.findByAccount(acc); }
    
    @Override
    public List<Order> findAll() { return odao.findAll(); }
}