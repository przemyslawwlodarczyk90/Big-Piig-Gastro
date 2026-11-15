package com.example.projektsklep.utils;

import com.example.projektsklep.model.entities.order.LineOfOrder;
import com.example.projektsklep.model.entities.adress.Address;
import com.example.projektsklep.model.entities.order.Order;
import com.example.projektsklep.model.entities.product.Producer;
import com.example.projektsklep.model.entities.product.Category;
import com.example.projektsklep.model.entities.product.Product;
import com.example.projektsklep.model.entities.role.Role;
import com.example.projektsklep.model.entities.user.User;
import com.example.projektsklep.model.enums.AdminOrUser;
import com.example.projektsklep.model.enums.OrderStatus;
import com.example.projektsklep.model.enums.ProductType;
import com.example.projektsklep.model.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class DbInit implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DbInit.class);

    @Value("${app.demo-data.enabled:false}")
    private boolean demoDataEnabled;

    @Value("${app.demo-data.admin-password:}")
    private String adminPassword;

    @Value("${app.demo-data.user-password:}")
    private String userPassword;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final ProducerRepository authorRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public DbInit(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                  CategoryRepository categoryRepository, ProducerRepository authorRepository,
                  ProductRepository productRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoryRepository = categoryRepository;
        this.authorRepository = authorRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        Role adminRole = Role.fromAdminOrUser(AdminOrUser.ADMIN);
        Role userRole = Role.fromAdminOrUser(AdminOrUser.USER);
        Role savedAdminRole = roleRepository.findByRoleType(AdminOrUser.ADMIN).orElseGet(() -> roleRepository.save(adminRole));
        Role savedUserRole = roleRepository.findByRoleType(AdminOrUser.USER).orElseGet(() -> roleRepository.save(userRole));

        if (!demoDataEnabled || userRepository.count() > 0) return;


        User user = User.builder()
                .firstName("Anna")
                .lastName("Demo")
                .email("user@example.com")
                .passwordHash(passwordEncoder.encode(resolvePassword(userPassword, "user@example.com")))
                .address(new Address(null, "ul. Przykładowa 1", "Warszawa", "00-001", "Polska"))
                .roles(Set.of(savedUserRole))
                .build();
        User admin = User.builder()
                .firstName("Adam")
                .lastName("Demo")
                .email("admin@example.com")
                .passwordHash(passwordEncoder.encode(resolvePassword(adminPassword, "admin@example.com")))
                .roles(Set.of(savedAdminRole))
                .build();
        userRepository.save(user);
        userRepository.save(admin);

        List<Product> products = createCatalog();
        createOrders(user, products);
    }

    private String resolvePassword(String configuredPassword, String email) {
        if (configuredPassword != null && !configuredPassword.isBlank()) {
            return configuredPassword;
        }
        logger.warn("Brak skonfigurowanego hasła: konto {} otrzymało losowe, nieznane hasło", email);
        return UUID.randomUUID().toString();
    }

    private record DemoProduct(String category, String image, String producer, String title,
                               String description, String price, int stock) { }

    private static final List<DemoProduct> CATALOG = List.of(
            new DemoProduct("Piece konwekcyjne", "oven", "ThermoChef", "Piec konwekcyjno-parowy 6 GN 1/1",
                    "Sterowanie cyfrowe, 6 poziomów pieczenia i automatyczne czyszczenie. Dla małych restauracji.", "18900.00", 6),
            new DemoProduct("Piece konwekcyjne", "oven", "ThermoChef", "Piec konwekcyjno-parowy 10 GN 1/1",
                    "Wydajny piec do kuchni obsługujących do 150 posiłków dziennie, z sondą temperatury.", "27500.00", 4),
            new DemoProduct("Piece konwekcyjne", "oven", "GastroLine", "Piec konwekcyjny 4 GN 2/3",
                    "Kompaktowy piec na blat do bistro i food trucków. Zasilanie 230 V.", "6490.00", 12),
            new DemoProduct("Piece konwekcyjne", "oven", "GastroLine", "Piec do pizzy dwukomorowy",
                    "Dwie komory na 4 pizze o średnicy 33 cm, kamienne dno, niezależna regulacja temperatury.", "5290.00", 9),
            new DemoProduct("Zmywarki przemysłowe", "dishwasher", "CleanPro", "Zmywarka kapturowa 1080 talerzy/h",
                    "Trzy cykle mycia, dozownik płynu i nabłyszczacza. Dla lokali o dużym obłożeniu.", "14900.00", 5),
            new DemoProduct("Zmywarki przemysłowe", "dishwasher", "CleanPro", "Zmywarka podblatowa do talerzy",
                    "Kosz 50 x 50 cm i cykl 120 s. Mieści się pod standardowym blatem roboczym.", "7890.00", 11),
            new DemoProduct("Zmywarki przemysłowe", "dishwasher", "CleanPro", "Zmywarka do szkła",
                    "Kosz 40 x 40 cm i delikatny program mycia kieliszków. Idealna do baru.", "4590.00", 14),
            new DemoProduct("Zmywarki przemysłowe", "dishwasher", "HydroGast", "Zmiękczacz wody 12 l",
                    "Chroni zmywarki i piece przed kamieniem. Ręczna regeneracja solą.", "890.00", 25),
            new DemoProduct("Chłodnictwo", "fridge", "FrostLine", "Szafa chłodnicza 600 l",
                    "Obudowa ze stali nierdzewnej, zakres od 0 do 8°C, automatyczne odszranianie.", "5990.00", 10),
            new DemoProduct("Chłodnictwo", "fridge", "FrostLine", "Stół chłodniczy 3-drzwiowy",
                    "Blat roboczy z chłodzoną przestrzenią GN 1/1. Podstawa stanowiska przygotowawczego.", "7290.00", 8),
            new DemoProduct("Chłodnictwo", "fridge", "FrostLine", "Szafa mroźnicza 600 l",
                    "Zakres od -18 do -22°C, drzwi z zamkiem i elektroniczny sterownik.", "6790.00", 7),
            new DemoProduct("Chłodnictwo", "fridge", "PolarGast", "Witryna chłodnicza na ciasta",
                    "Podświetlana witryna 130 l na blat, z obrotowymi półkami. Do cukierni i kawiarni.", "3490.00", 13),
            new DemoProduct("Chłodnictwo", "fridge", "PolarGast", "Kostkarka do lodu 30 kg/24 h",
                    "Chłodzenie powietrzem i wbudowany zasobnik 6 kg. Do baru i restauracji.", "3190.00", 15),
            new DemoProduct("Przygotowanie żywności", "mixer", "ChefMix", "Mikser planetarny 10 l",
                    "Trzy narzędzia w zestawie i 10 prędkości. Do ciast, kremów i sosów.", "3290.00", 16),
            new DemoProduct("Przygotowanie żywności", "mixer", "ChefMix", "Krajalnica do warzyw",
                    "Pięć tarcz w zestawie i wydajność do 200 kg/h. Części myte w zmywarce.", "2790.00", 18),
            new DemoProduct("Przygotowanie żywności", "mixer", "ChefMix", "Blender barowy 2 l",
                    "Silnik 1500 W, kruszy lód. Dzbanek z tworzywa odpornego na uderzenia.", "890.00", 22),
            new DemoProduct("Przygotowanie żywności", "mixer", "PrepLine", "Maszynka do mielenia mięsa",
                    "Wydajność 220 kg/h, korpus ze stali nierdzewnej, trzy sitka w zestawie.", "2190.00", 12),
            new DemoProduct("Urządzenia grillowe", "grill", "FireLine", "Płyta grillowa gazowa 80 cm",
                    "Dwie niezależne strefy grzewcze, płyta ryflowana i gładka, szuflada na tłuszcz.", "4190.00", 9),
            new DemoProduct("Urządzenia grillowe", "grill", "FireLine", "Grill lawowy gazowy",
                    "Ruszt żeliwny z regulacją wysokości. Daje charakterystyczny smak grillowanych potraw.", "5490.00", 6),
            new DemoProduct("Urządzenia grillowe", "grill", "FireLine", "Kuchnia gazowa 4-palnikowa",
                    "Palniki o mocy 7 kW z zabezpieczeniem przeciwwypływowym i piekarnik GN 2/1.", "8290.00", 5));

    private List<Product> createCatalog() {
        Map<String, Category> categories = new LinkedHashMap<>();
        Map<String, Producer> producers = new LinkedHashMap<>();
        List<Product> products = new ArrayList<>();
        for (DemoProduct demo : CATALOG) {
            Product product = new Product();
            product.setCategory(categories.computeIfAbsent(demo.category(), name -> categoryRepository.save(new Category(name))));
            product.setAuthor(producers.computeIfAbsent(demo.producer(), name -> authorRepository.save(new Producer(name))));
            product.setTitle(demo.title());
            product.setDescription(demo.description());
            product.setMiniature("/img/products/" + demo.image() + ".svg");
            product.setPrice(new BigDecimal(demo.price()));
            product.setProductType(ProductType.KITCHEN_EQUIPMENT);
            product.setPublished(true);
            product.setDateCreated(LocalDate.now());
            product.setStockQuantity(demo.stock());
            products.add(productRepository.save(product));
        }
        return products;
    }

    private void createOrders(User user, List<Product> products) {
        OrderStatus[] statuses = {OrderStatus.NEW_ORDER, OrderStatus.NEW_ORDER, OrderStatus.DELIVERED};
        for (int i = 0; i < statuses.length; i++) {
            Order order = new Order();
            order.setAccountHolder(user);
            order.setOrderStatus(statuses[i]);
            order.setDateCreated(LocalDate.now().minusDays(i * 7L));
            for (Product product : List.of(products.get(i * 5), products.get(i * 5 + 2))) {
                LineOfOrder line = new LineOfOrder(product, i + 1);
                line.setOrder(order);
                order.getLineOfOrders().add(line);
            }
            order.calculateTotalPrice();
            orderRepository.save(order);
        }
    }
}
