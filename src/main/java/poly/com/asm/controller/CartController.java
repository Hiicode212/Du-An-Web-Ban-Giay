package poly.com.asm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import poly.com.asm.service.CartService;

@Controller
public class CartController {

    @Autowired
    CartService cartService;

    @Autowired
    HttpSession session;

    @RequestMapping("/cart/view")
    public String view(Model model) {
        model.addAttribute("cart", cartService);
        session.setAttribute("cart", cartService);
        model.addAttribute("view", "cart/cart.html");
        return "layout/index";
    }

    // Cập nhật hàm add để nhận thêm size và số lượng từ trang chi tiết
    @RequestMapping("/cart/add/{id}")
    public String add(@PathVariable("id") Integer id, 
                      @RequestParam(value = "size", required = false) String size,
                      @RequestParam(value = "qty", defaultValue = "1") Integer qty) {
        cartService.add(id, size, qty); // Truyền dữ liệu vào service xử lý
        session.setAttribute("cart", cartService);
        return "redirect:/cart/view";
    }

    @GetMapping("/api/cart/add/{id}")
    @ResponseBody
    public Integer addToCartApi(@PathVariable("id") Integer id,
                                @RequestParam(value = "size", required = false) String size,
                                @RequestParam(value = "qty", defaultValue = "1") Integer qty) {
        cartService.add(id, size, qty);
        session.setAttribute("cart", cartService);
        return cartService.getCount();
    }

    // Cập nhật hàm remove để xóa theo Key (id-size)
    @RequestMapping("/cart/remove/{key}")
    public String remove(@PathVariable("key") String key) {
        cartService.remove(key);
        session.setAttribute("cart", cartService);
        return "redirect:/cart/view";
    }

    // Cập nhật hàm update để thay đổi số lượng theo Key (id-size)
    @RequestMapping("/cart/update")
    public String update(@RequestParam("key") String key, @RequestParam("qty") int qty) {
        cartService.update(key, qty);
        session.setAttribute("cart", cartService);
        return "redirect:/cart/view";
    }

    @RequestMapping("/cart/clear")
    public String clear() {
        cartService.clear();
        session.setAttribute("cart", cartService);
        return "redirect:/cart/view";
    }
}