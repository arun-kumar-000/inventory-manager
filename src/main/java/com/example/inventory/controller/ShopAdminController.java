package com.example.inventory.controller;

import com.example.inventory.model.Order;
import com.example.inventory.model.Product;
import com.example.inventory.repository.OrderRepository;
import com.example.inventory.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class ShopAdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/shop-products")
    public String listShopProductsForManagement(Model model) {
        List<Product> products = productService.listAll();
        model.addAttribute("products", products);
        return "shop_product_mgmt";
    }

    @PostMapping("/shop-products/toggle/{id}")
    public String toggleShopStatus(@PathVariable Long id) {
        Product product = productService.get(id);
        if (product != null) {
            product.setShowInShop(!Boolean.TRUE.equals(product.getShowInShop()));
            productService.save(product);
        }
        return "redirect:/admin/shop-products";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        // Sort by date desc
        List<Order> orders = orderRepository.findAll(org.springframework.data.domain.Sort
                .by(org.springframework.data.domain.Sort.Direction.DESC, "orderDate"));
        model.addAttribute("orders", orders);
        return "order_list";
    }

    @PostMapping("/orders/update-status")
    public String updateOrderStatus(@RequestParam Long id,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String deliveryStatus) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            if (paymentStatus != null) {
                order.setPaymentStatus(Order.PaymentStatus.valueOf(paymentStatus));
            }
            if (deliveryStatus != null) {
                order.setDeliveryStatus(Order.DeliveryStatus.valueOf(deliveryStatus));
            }
            orderRepository.save(order);
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/orders/edit/{id}")
    public String editOrder(@PathVariable Long id, Model model) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null)
            return "redirect:/admin/orders";
        model.addAttribute("order", order);
        return "order_edit";
    }

    @PostMapping("/orders/save")
    public String saveOrder(@ModelAttribute Order order) {
        // We need to carefully merge or save.
        // Simple approach: Load existing, update fields, save.
        // Or if standard JPA merge works with hidden ID.
        // Assuming @ModelAttribute binds items list correctly if simpler form used.
        // However, binding list of items can be tricky.
        // Let's rely on standard binding if names are correct: items[0].quantity

        // Re-saving might need to handle the relationship management if items are
        // added/removed.
        // For simple Qty update, it's easier.
        // Let's fetch original to ensure associations.
        Order existing = orderRepository.findById(order.getId()).orElse(null);
        if (existing != null) {
            existing.setCustomerName(order.getCustomerName());
            existing.setMobileNumber(order.getMobileNumber());
            existing.setAddress(order.getAddress());

            // Loop items and update qty
            // This relies on the form passing back ALL items with IDs.
            if (order.getItems() != null) {
                for (com.example.inventory.model.OrderItem item : order.getItems()) {
                    // Update matching item in existing
                    existing.getItems().stream()
                            .filter(i -> i.getId().equals(item.getId()))
                            .findFirst()
                            .ifPresent(existingItem -> {
                                existingItem.setQuantity(item.getQuantity());
                                // Recalculate price? Price usually fixed at order time.
                            });
                }
            }
            orderRepository.save(existing);
        }
        return "redirect:/admin/orders";
    }
}
