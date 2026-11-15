package com.example.projektsklep.utils;

import com.example.projektsklep.config.JwtTokens;
import com.example.projektsklep.model.entities.role.Role;
import com.example.projektsklep.model.enums.AdminOrUser;
import com.example.projektsklep.model.repository.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "app.demo-data.enabled=true",
        "app.demo-data.user-password=local-demo-user",
        "app.demo-data.admin-password=local-demo-admin",
        "spring.datasource.url=jdbc:h2:mem:demoseed;DB_CLOSE_DELAY=-1"
})
class DemoSeedTest {
    @Autowired DbInit init;
    @Autowired ProductRepository products;
    @Autowired UserRepository users;
    @Autowired OrderRepository orders;
    @Autowired PasswordEncoder passwords;
    @Autowired MockMvc mvc;

    @Test
    void explicitDemoSeedCreatesCatalogOnlyOnce() {
        var originalProducts = products.findAll().stream().map(product -> product.getId()).sorted().toList();
        init.run(null);

        assertEquals(20, originalProducts.size());
        assertEquals(originalProducts, products.findAll().stream().map(product -> product.getId()).sorted().toList());
        assertEquals(2, users.count());
        assertEquals(3, orders.count());
        assertTrue(products.findAll().stream().allMatch(product -> product.isPublished()
                && product.getStockQuantity() > 0
                && product.getMiniature().startsWith("/img/products/")));
    }

    @Test
    void seedAssignsExpectedRolesAndConfiguredPasswords() {
        var user = users.findByEmail("user@example.com").orElseThrow();
        var admin = users.findByEmail("admin@example.com").orElseThrow();

        assertEquals(List.of(AdminOrUser.USER), user.getRoles().stream().map(Role::getRoleType).toList());
        assertEquals(List.of(AdminOrUser.ADMIN), admin.getRoles().stream().map(Role::getRoleType).toList());
        assertTrue(passwords.matches("local-demo-user", user.getPasswordHash()));
        assertTrue(passwords.matches("local-demo-admin", admin.getPasswordHash()));
        assertFalse(passwords.matches("admin", admin.getPasswordHash()));
    }

    @Test
    void seededAccountsCanLogInAndAccessTheirViews() throws Exception {
        Cookie user = logIn("user@example.com", "local-demo-user");
        mvc.perform(get("/account/my_orders").cookie(user)).andExpect(status().isOk());
        mvc.perform(get("/admin/panel").cookie(user)).andExpect(status().isForbidden());

        Cookie admin = logIn("admin@example.com", "local-demo-admin");
        mvc.perform(get("/admin/panel").cookie(admin)).andExpect(status().isOk());
    }

    private Cookie logIn(String email, String password) throws Exception {
        return mvc.perform(post("/user/login").with(csrf()).param("username", email).param("password", password))
                .andExpect(redirectedUrl("/home"))
                .andExpect(cookie().exists(JwtTokens.COOKIE))
                .andReturn().getResponse().getCookie(JwtTokens.COOKIE);
    }
}
