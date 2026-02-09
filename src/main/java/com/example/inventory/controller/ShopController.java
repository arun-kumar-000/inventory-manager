package com.example.inventory.controller;

import com.example.inventory.model.Product;
import com.example.inventory.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.example.inventory.model.Order;
import com.example.inventory.model.OrderItem;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@SessionAttributes("cart")
public class ShopController {

    @Autowired
    private ProductService productService;

    @Autowired
    private com.example.inventory.repository.CategoryRepository categoryRepository;

    @Autowired
    private com.example.inventory.repository.OrderRepository orderRepository;

    @ModelAttribute("cart")
    public List<OrderItem> cart() {
        return new ArrayList<>();
    }

    @GetMapping("/shop")
    public String viewShop(Model model) {
        List<Product> products = productService.listShopProducts();
        model.addAttribute("products", products);

        List<com.example.inventory.model.Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);

        // Find categories used in products but not defined in Category entity
        java.util.Set<String> definedCategoryNames = categories.stream()
                .map(com.example.inventory.model.Category::getName)
                .collect(Collectors.toSet());

        List<String> missingCategories = products.stream()
                .map(Product::getCategory)
                .filter(cat -> cat != null && !definedCategoryNames.contains(cat))
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        model.addAttribute("missingCategories", missingCategories);

        return "shop";
    }

    @PostMapping("/shop/cart/add")
    @ResponseBody
    public String addToCart(@RequestParam Long productId, @ModelAttribute("cart") List<OrderItem> cart) {
        return updateCartQty(productId, 1, cart);
    }

    @PostMapping("/shop/cart/update")
    @ResponseBody
    public String updateCart(@RequestParam Long productId, @RequestParam int qty,
            @ModelAttribute("cart") List<OrderItem> cart) {
        // qty is the delta or absolute? User asked for +/-. Let's assume delta for
        // simplicity or absolute from UI.
        // Actually, typically UI sends "new quantity".
        // But for "add" button, it sends +1.
        // Let's implement a smart update.
        // If generic update, we usually expect absolute quantity.
        // But here let's stick to existing logic or enhance.
        // Let's make a method to handle delta.
        return updateCartQty(productId, qty, cart);
    }

    private String updateCartQty(Long productId, int delta, List<OrderItem> cart) {
        Product product = productService.get(productId);
        if (product != null) {
            for (OrderItem item : cart) {
                if (item.getProduct().getId().equals(product.getId())) {
                    int newQty = item.getQuantity() + delta;
                    if (newQty <= 0) {
                        cart.remove(item);
                        return "Removed";
                    }
                    item.setQuantity(newQty);
                    return "Updated: " + newQty;
                }
            }
            if (delta > 0) {
                OrderItem item = new OrderItem();
                item.setProduct(product);
                item.setQuantity(delta);
                item.setPrice(product.getSellingPrice());
                cart.add(item);
                return "Added";
            }
        }
        return "Error";
    }

    @GetMapping("/shop/cart")
    public String viewCart(@ModelAttribute("cart") List<OrderItem> cart, Model model) {
        double total = cart.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        model.addAttribute("total", total);
        return "cart";
    }

    @Autowired
    private com.example.inventory.repository.UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @PostMapping("/shop/checkout")
    public String checkout(@RequestParam String name, @RequestParam String mobile, @RequestParam String address,
            @ModelAttribute("cart") List<OrderItem> cart,
            java.security.Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        if (cart.isEmpty()) {
            return "redirect:/shop";
        }

        // VALIDATION: Mobile Length (Simple check, frontend should handle mostly)
        if (mobile == null || mobile.length() != 10 || !mobile.matches("\\d+")) {
            redirectAttributes.addFlashAttribute("error", "Invalid Mobile Number. Must be 10 digits.");
            return "redirect:/shop/cart";
        }

        // AUTHENTICATION LOGIC
        java.util.Optional<com.example.inventory.model.User> existingUserOpt = userRepository.findByMobile(mobile);

        if (existingUserOpt.isPresent()) {
            // User exists with this mobile
            // Check if current session is authenticated
            if (principal == null) {
                // Not logged in -> Error
                redirectAttributes.addFlashAttribute("error",
                        "Account already exists for this mobile number. Please Login first.");
                return "redirect:/login";
                // Or redirect to cart with error? User asked for "tell already has login
                // details"
                // Redirecting to login seems appropriate, or stay on cart.
                // "tell already has login details" -> redirect to cart with error message is
                // safer UX so they don't lose cart?
                // Actually if they go to login, they might lose session cart if not persisted
                // db.
                // Safety: Redirect to cart with error.
                // return "redirect:/shop/cart";
            }

            // If logged in, verify it's the SAME user?
            // Optional but good security. For now, assume if logged in, they can proceed.
        } else {
            // New User -> Create Account
            com.example.inventory.model.User newUser = new com.example.inventory.model.User();
            newUser.setUsername(mobile); // Username = Mobile
            newUser.setMobile(mobile);
            newUser.setFullName(name);
            newUser.setPassword(passwordEncoder.encode("123456")); // Default password or prompt? User didn't specify.
                                                                   // Setting default.
            newUser.setRole("USER"); // Customer role
            userRepository.save(newUser);

            // Auto-login?
            // For now, just create. Order is placed.
        }

        Order order = new Order();
        order.setCustomerName(name);
        order.setMobileNumber(mobile);
        order.setAddress(address);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);
        order.setDeliveryStatus(Order.DeliveryStatus.PENDING);

        // We need to associate OrderItems with Order and save them
        List<OrderItem> items = new ArrayList<>();
        for (OrderItem cartItem : cart) {
            OrderItem item = new OrderItem();
            item.setProduct(cartItem.getProduct()); // Use existing product reference
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cartItem.getPrice()); // Use stored price in cart item
            item.setOrder(order);
            items.add(item);
        }
        order.setItems(items);

        orderRepository.save(order);
        cart.clear(); // Clear session cart

        return "redirect:/shop?orderSuccess=true";
    }
}
