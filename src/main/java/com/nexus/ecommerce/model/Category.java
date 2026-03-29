package com.nexus.ecommerce.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    private String icon;
    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private List<Product> products;

    // ---- Constructors ----
    public Category() {}

    public Category(String name, String slug, String icon, String description) {
        this.name = name;
        this.slug = slug;
        this.icon = icon;
        this.description = description;
    }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }

    @Transient
    public String getImageUrl() {
        return switch (slug) {
            case "electronics" -> commonsFile("Electronics_devices_(8386724198).jpg");
            case "fashion" -> commonsFile("Clothes_rack.jpg");
            case "home" -> commonsFile("Home_Interior.jpg");
            case "sports" -> commonsFile("Local_Gym_equipment.jpg");
            case "beauty" -> commonsFile("Makeup_cosmetics.jpg");
            case "books" -> commonsFile("Stack_of_books.jpg");
            case "food" -> commonsFile("Food_and_drinks_at_Bread_%26_Milk.jpg");
            case "toys" -> commonsFile("Colorful_Toys.jpg");
            default -> null;
        };
    }

    private String commonsFile(String filename) {
        return "https://commons.wikimedia.org/wiki/Special:FilePath/" + filename;
    }
}
