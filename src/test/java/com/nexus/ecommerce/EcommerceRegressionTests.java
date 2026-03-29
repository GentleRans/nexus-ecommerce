package com.nexus.ecommerce;

import com.nexus.ecommerce.dto.CartItem;
import com.nexus.ecommerce.model.Category;
import com.nexus.ecommerce.model.Product;
import com.nexus.ecommerce.model.User;
import com.nexus.ecommerce.repository.CategoryRepository;
import com.nexus.ecommerce.repository.ProductRepository;
import com.nexus.ecommerce.repository.UserRepository;
import com.nexus.ecommerce.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EcommerceRegressionTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ProductRepository productRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private OrderService orderService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminEditKeepsExistingMetadata() throws Exception {
        Category category = categoryRepository.findAll().get(0);
        Product product = productRepository.findByActiveTrue().get(0);
        LocalDateTime originalCreatedAt = product.getCreatedAt();
        int originalReviewCount = product.getReviewCount();

        mockMvc.perform(post("/admin/products/save")
                .with(csrf())
                .param("id", product.getId().toString())
                .param("name", "Updated Name")
                .param("description", "Updated description")
                .param("price", "123.45")
                .param("oldPrice", "150.00")
                .param("stock", "42")
                .param("emoji", "item")
                .param("badge", "Sale")
                .param("tag", "sale")
                .param("rating", "4.3")
                .param("categoryId", category.getId().toString()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/products?saved=true"));

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertEquals("Updated Name", updated.getName());
        assertEquals(originalCreatedAt, updated.getCreatedAt());
        assertEquals(originalReviewCount, updated.getReviewCount());
        assertTrue(updated.isActive());
    }

    @Test
    void placeOrderReducesStock() {
        User user = userRepository.findByEmail("john@example.com").orElseThrow();
        Product product = productRepository.findByActiveTrue().stream()
            .filter(p -> p.getStock() >= 3)
            .findFirst()
            .orElseThrow();
        int startingStock = product.getStock();

        orderService.placeOrder(
            user,
            List.of(new CartItem(product.getId(), product.getName(), product.getEmoji(), product.getPrice(), 3)),
            "123 Main St",
            "Reykjavik",
            "Iceland"
        );

        Product reloaded = productRepository.findById(product.getId()).orElseThrow();
        assertEquals(startingStock - 3, reloaded.getStock());
    }

    @Test
    void placeOrderRejectsInsufficientStock() {
        User user = userRepository.findByEmail("john@example.com").orElseThrow();

        Category category = categoryRepository.findAll().get(0);
        Product lowStock = new Product();
        lowStock.setName("Low Stock");
        lowStock.setDescription("Only one left");
        lowStock.setPrice(BigDecimal.TEN);
        lowStock.setStock(1);
        lowStock.setEmoji("item");
        lowStock.setRating(4.0);
        lowStock.setReviewCount(0);
        lowStock.setCategory(category);
        lowStock = productRepository.save(lowStock);

        Product finalLowStock = lowStock;
        IllegalStateException error = assertThrows(IllegalStateException.class, () ->
            orderService.placeOrder(
                user,
                List.of(new CartItem(finalLowStock.getId(), finalLowStock.getName(), finalLowStock.getEmoji(), finalLowStock.getPrice(), 2)),
                "123 Main St",
                "Reykjavik",
                "Iceland"
            )
        );

        assertTrue(error.getMessage().contains("Insufficient stock"));
    }
}
