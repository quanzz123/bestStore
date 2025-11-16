package com.example.beststore.controlles;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.example.beststore.models.Category;
import com.example.beststore.models.CategoryDto;
import com.example.beststore.models.Product;
import com.example.beststore.models.ProductDto;
import com.example.beststore.services.CategoryRepository;
import com.example.beststore.services.ProductsRespository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProdictsController {
    @Autowired
    private ProductsRespository repo;

    @Autowired
    private CategoryRepository cat;

    @GetMapping({"", "/"})
    public String showProductList(Model model) {
        List<Product> products = repo.findAll();
        List<Category> categories = cat.findAll();
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        return "products/index";
    }

    @GetMapping("/create")
    public String showCreatePage(Model model) {
        model.addAttribute("productDto", new ProductDto());
        model.addAttribute("categories", cat.findAll());
        return "products/createProduct";
    }

    @PostMapping("/create")
    public String createProduct(
            @Valid @ModelAttribute("productDto") ProductDto productDto,
            BindingResult result,
            Model model
    ) {
        // start debug
        /*System.out.println("===== ProductDto =====");
        System.out.println("Name: " + productDto.getName());
        System.out.println("Brand: " + productDto.getBrand());
        System.out.println("Price: " + productDto.getPrice());
        System.out.println("Description: " + productDto.getDescription());
        System.out.println("CategoryId: " + productDto.getCategoryId());
        System.out.println("File empty? " + (productDto.getImageFile() == null || productDto.getImageFile().isEmpty()));
*/
        // end debug
        // Kiểm tra image
        MultipartFile file = productDto.getImageFile();
        System.out.println("File is empty? " + (file == null || file.isEmpty()));
        if (file == null || file.isEmpty()) {
            result.addError(new FieldError("productDto", "imageFile", "The image file is required!"));
        }

        // Nếu có lỗi, trả về trang create với dữ liệu giữ nguyên
        if (result.hasErrors()) {
            // start debug
//            result.getAllErrors().forEach(e -> System.out.println(e));
            // end debug
            model.addAttribute("categories", cat.findAll());
            return "products/createProduct";
        }

        try {
            // Lấy category
            Category category = cat.findById(productDto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            // Lưu file
            String uploadDir = "public/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir + fileName);
            Files.copy(file.getInputStream(), path);

            // Tạo product và lưu DB
            Product product = new Product();
            product.setName(productDto.getName());
            product.setBrand(productDto.getBrand());
            product.setPrice(productDto.getPrice());
            product.setDescription(productDto.getDescription());
            product.setCategory(category);
            product.setCreateAt(new Date());
            product.setImageFileName(fileName);

            repo.save(product);
        } catch (Exception e) {
            e.printStackTrace();
            result.addError(new FieldError("productDto", "imageFile", "Cannot save image file"));
            model.addAttribute("categories", cat.findAll());
            return "products/createProduct";
        }

        return "redirect:/products/";
    }
    @GetMapping("/edit")
    public String showEditPage(Model model, String id) {
        try {
            Product product = repo.findById(Integer.parseInt(id)).get();
            //debug
            System.out.println("product is " + id);
            model.addAttribute("product", product);

            ProductDto productDto = new ProductDto();
            productDto.setName(product.getName());
            productDto.setDescription(product.getDescription());
            productDto.setPrice(product.getPrice());
            productDto.setBrand(product.getBrand());
            productDto.setCategoryId(product.getCategory().getCategoryId());


            model.addAttribute("productDto", productDto);
            model.addAttribute("categories", cat.findAll());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return "redirect:/products/";
        }


        return "products/EditProduct";
    }
    @PostMapping("/edit")
    public String updateProduct(Model model, @RequestParam int id, @Valid @ModelAttribute ProductDto productDto, BindingResult result) {

        if (result.hasErrors()) {
            model.addAttribute("product", productDto);
            return "products/edit"; // quay lại trang edit nếu có lỗi validate
        }

        try {
            Product product = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
            Category category = cat.findById( productDto.getCategoryId()).get();
            // Cập nhật thông tin cơ bản
            product.setName(productDto.getName());
            product.setBrand(productDto.getBrand());
            product.setCategory(category);
            product.setPrice(productDto.getPrice());

            // Xử lý file ảnh mới
            if (!productDto.getImageFile().isEmpty()) {
                String uploadDir = "public/";

                // Xoá ảnh cũ nếu tồn tại
                Path oldImagePath = Paths.get(uploadDir + product.getImageFileName());
                try {
                    Files.deleteIfExists(oldImagePath);
                } catch (Exception e) {
                    System.out.println("Failed to delete old image: " + e.getMessage());
                }

                // Lưu ảnh mới
                String newFileName = productDto.getImageFile().getOriginalFilename();
                Path newFilePath = Paths.get(uploadDir + newFileName);
                try {
                    Files.copy(productDto.getImageFile().getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);
                    product.setImageFileName(newFileName); // cập nhật tên ảnh mới
                } catch ( Exception e) {
                    System.out.println("Failed to save new image: " + e.getMessage());
                }
            }

            // Lưu lại sản phẩm vào database
            repo.save(product);

        } catch (Exception e) {
            System.out.println("Error updating product: " + e.getMessage());
            return "products/edit"; // quay lại trang edit nếu lỗi
        }

        return "redirect:/products/";
    }
    @GetMapping("/delete")
    public String deleteProduct(@RequestParam int id) {
        try {
             Product product = repo.findById(id).get();
             Path oldImagePath = Paths.get("/public"+product.getImageFileName());
             try {
                 Files.deleteIfExists(oldImagePath);
             }
             catch (Exception e) {
                 System.out.println("Failed to delete old image: " + e.getMessage());
             }
             repo.delete(product);
        }
        catch (Exception e) {
            System.out.println("Error deleting product: " + e.getMessage());
        }
        return "redirect:/products/";
    }
}
