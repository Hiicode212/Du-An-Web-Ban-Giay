package poly.com.asm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid; // Thêm thư viện validation
import poly.com.asm.entity.Product;
import poly.com.asm.service.CategoryService;
import poly.com.asm.service.ProductService;
import poly.com.asm.service.ParamService;

@Controller
@RequestMapping("/admin/product")
public class ProductAController {
    @Autowired ProductService productService;
    @Autowired CategoryService categoryService;
    @Autowired ParamService paramService;

    @RequestMapping("/index")
    public String index(Model model) {
        if (!model.containsAttribute("item")) {
            model.addAttribute("item", new Product());
        }
        model.addAttribute("items", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("view", "admin/product.html");
        return "layout/index";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("item") Product item, BindingResult result, 
                      @RequestParam("photo_file") MultipartFile file, 
                      RedirectAttributes params, Model model) {
        
        // 1. Kiểm tra lỗi Validation (Size, Mô tả, Tên, Giá không được để trống)
        if (result.hasErrors()) {
            model.addAttribute("items", productService.findAll());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("view", "admin/product.html");
            return "layout/index"; // Trả về trang kèm thông báo lỗi
        }

        // 2. Xử lý ảnh sản phẩm
        if (!file.isEmpty()) {
            paramService.save(file, "/images/");
            item.setImage(file.getOriginalFilename());
        }

        // 3. Thực hiện lưu hoặc cập nhật vào Database
        String msg = (item.getId() != null) ? "Cập nhật sản phẩm thành công!" : "Thêm mới sản phẩm thành công!";
        if (item.getId() != null) {
            productService.update(item);
        } else {
            productService.create(item);
        }
        
        params.addFlashAttribute("message", msg);
        return "redirect:/admin/product/index";
    }

    @RequestMapping("/edit/{id}")
    public String edit(Model model, @PathVariable("id") Integer id) {
        model.addAttribute("item", productService.findById(id));
        model.addAttribute("items", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("view", "admin/product.html");
        return "layout/index";
    }

    @RequestMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes params) {
        productService.delete(id);
        params.addFlashAttribute("message", "Xóa sản phẩm thành công!");
        return "redirect:/admin/product/index";
    }
}