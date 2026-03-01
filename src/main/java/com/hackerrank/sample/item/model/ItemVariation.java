package com.hackerrank.sample.item.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "item_variations")
public class ItemVariation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "variation_code", nullable = false, unique = true, length = 64)
    private String variationCode;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "price_amount", precision = 18, scale = 2)
    private BigDecimal priceAmount;

    @Column(name = "currency_id", length = 8)
    private String currencyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @OneToMany(mappedBy = "variation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "attribute_order")
    private List<ItemVariationAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "variation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "picture_order")
    private List<ItemVariationPicture> pictures = new ArrayList<>();

    // --- Constructors ---
    protected ItemVariation() {}

    public ItemVariation(String variationCode, int availableQuantity) {
        this.variationCode = variationCode;
        this.availableQuantity = availableQuantity;
    }

    // --- Helpers to keep bidirectional relations consistent ---
    public void setItem(Item item) {
        this.item = item;
    }

    public void addAttribute(ItemVariationAttribute attribute) {
        attributes.add(attribute);
        attribute.setVariation(this);
    }

    public void addPicture(ItemVariationPicture picture) {
        pictures.add(picture);
        picture.setVariation(this);
    }

    // --- Getters/Setters ---
    public Long getId() { return id; }
    public String getVariationCode() { return variationCode; }
    public int getAvailableQuantity() { return availableQuantity; }
    public BigDecimal getPriceAmount() { return priceAmount; }
    public String getCurrencyId() { return currencyId; }

    public void setPriceAmount(BigDecimal priceAmount) { this.priceAmount = priceAmount; }
    public void setCurrencyId(String currencyId) { this.currencyId = currencyId; }

    public List<ItemVariationAttribute> getAttributes() { return attributes; }
    public List<ItemVariationPicture> getPictures() { return pictures; }
}
