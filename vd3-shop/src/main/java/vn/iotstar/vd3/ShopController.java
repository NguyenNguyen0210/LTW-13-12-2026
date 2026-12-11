package vn.iotstar.vd3;

import java.util.List;
import java.util.Objects;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
class ShopController {
    private final ProductService products;
    private final UserService users;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    ShopController(ProductService products, UserService users, ProductRepository productRepository,
                   UserRepository userRepository) {
        this.products = products;
        this.users = users;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    String home(Model model) {
        UserDTO actor = (UserDTO) model.getAttribute("currentUser");
        if (actor != null) {
            model.addAttribute("productCount", productRepository.countByUserId(actor.id()));
            if (actor.roleName().equals("ADMIN")) {
                model.addAttribute("totalUsers", userRepository.count());
                model.addAttribute("totalProducts", productRepository.count());
            }
        }
        return "home";
    }

    @GetMapping("/products")
    String products(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "5") int size,
                    @ModelAttribute(value = "currentUser", binding = false) UserDTO actor, Model model) {
        model.addAttribute("pageData", products.list(actor, keyword.strip(), pageable(page, size)));
        model.addAttribute("keyword", keyword);
        return "products";
    }

    @GetMapping("/products/create")
    String createProduct(Model model) {
        model.addAttribute("productForm", new ProductForm("", "", null));
        return productForm(model, null, null);
    }

    @PostMapping("/products/create")
    String createProduct(@Valid @ModelAttribute ProductForm productForm, BindingResult result,
                         @RequestParam(required = false) MultipartFile image,
                         @ModelAttribute(value = "currentUser", binding = false) UserDTO actor, Model model) {
        if (!result.hasErrors()) {
            try {
                products.create(actor, productForm, image);
                return "redirect:/products";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", exception.getMessage());
            }
        }
        return productForm(model, null, null);
    }

    @GetMapping("/products/edit/{id}")
    String editProduct(@PathVariable Long id, @ModelAttribute(value = "currentUser", binding = false) UserDTO actor, Model model) {
        ProductDTO product = products.get(actor, id);
        model.addAttribute("productForm", new ProductForm(product.name(), product.description(), product.price()));
        return productForm(model, id, product.imageUrl());
    }

    @PostMapping("/products/edit/{id}")
    String editProduct(@PathVariable Long id, @Valid @ModelAttribute ProductForm productForm, BindingResult result,
                       @RequestParam(required = false) MultipartFile image,
                       @ModelAttribute(value = "currentUser", binding = false) UserDTO actor, Model model) {
        ProductDTO existing = products.get(actor, id);
        if (!result.hasErrors()) {
            try {
                products.edit(actor, id, productForm, image);
                return "redirect:/products";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", exception.getMessage());
            }
        }
        return productForm(model, id, existing.imageUrl());
    }

    @PostMapping("/products/delete/{id}")
    String deleteProduct(@PathVariable Long id, @ModelAttribute(value = "currentUser", binding = false) UserDTO actor) {
        products.delete(actor, id);
        return "redirect:/products";
    }

    @GetMapping("/users")
    String users(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "0") int page,
                 @RequestParam(defaultValue = "5") int size, Model model) {
        model.addAttribute("pageData", users.list(keyword.strip(), pageable(page, size)));
        model.addAttribute("keyword", keyword);
        return "users";
    }

    @GetMapping("/users/create")
    String createUser(Model model) {
        model.addAttribute("userForm", new UserForm("", "", "", "USER", true));
        return userForm(model, null);
    }

    @PostMapping("/users/create")
    String createUser(@Valid @ModelAttribute UserForm userForm, BindingResult result,
                      @RequestParam(defaultValue = "") String password, Model model) {
        if (!result.hasErrors()) {
            try {
                users.create(userForm, password);
                return "redirect:/users";
            } catch (DataIntegrityViolationException exception) {
                model.addAttribute("error", "Username hoặc email đã được sử dụng.");
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", exception.getMessage());
            }
        }
        return userForm(model, null);
    }

    @GetMapping("/users/edit/{id}")
    String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("userForm", UserForm.from(users.get(id)));
        return userForm(model, id);
    }

    @PostMapping("/users/edit/{id}")
    String editUser(@PathVariable Long id, @Valid @ModelAttribute UserForm userForm, BindingResult result,
                    @RequestParam(defaultValue = "") String password,
                    @ModelAttribute(value = "currentUser", binding = false) UserDTO actor, Model model) {
        if (!result.hasErrors()) {
            try {
                users.edit(actor, id, userForm, password);
                return Objects.equals(actor.id(), id) ? "redirect:/login" : "redirect:/users";
            } catch (DataIntegrityViolationException exception) {
                model.addAttribute("error", "Username hoặc email đã được sử dụng.");
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", exception.getMessage());
            }
        }
        return userForm(model, id);
    }

    @PostMapping("/users/delete/{id}")
    String deleteUser(@PathVariable Long id, @ModelAttribute(value = "currentUser", binding = false) UserDTO actor) {
        users.delete(actor, id);
        return "redirect:/users";
    }

    @ModelAttribute("pageSizes")
    List<Integer> pageSizes() { return List.of(5, 10, 20, 50); }

    private PageRequest pageable(int page, int size) {
        return PageRequest.of(Math.max(0, page), Math.clamp(size, 1, 50), Sort.by(Sort.Direction.DESC, "id"));
    }

    private String productForm(Model model, Long id, String imageUrl) {
        model.addAttribute("editing", id != null);
        model.addAttribute("action", id == null ? "/products/create" : "/products/edit/" + id);
        model.addAttribute("imageUrl", imageUrl);
        return "product-form";
    }

    private String userForm(Model model, Long id) {
        model.addAttribute("editing", id != null);
        model.addAttribute("action", id == null ? "/users/create" : "/users/edit/" + id);
        return "user-form";
    }
}
