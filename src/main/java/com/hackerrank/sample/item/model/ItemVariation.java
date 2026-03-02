package com.hackerrank.sample.item.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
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

    @Column(name = "original_price_amount", precision = 18, scale = 2)
    private BigDecimal originalPriceAmount;

    @Column(name = "discount_percent")
    private BigDecimal discountPercent;

    @Column(name = "currency_id", length = 8)
    private String currencyId;

    @Column(name = "title_override", length = 128)
    private String titleOverride;

    @Column(name = "product_identifier_override", length = 64)
    private String productIdentifierOverride;

    @Column(name = "description_plain_text_override", length = 2000)
    private String descriptionPlainTextOverride;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @OneToMany(mappedBy = "variation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "attribute_order")
    private List<ItemVariationAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "variation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "picture_order")
    private List<ItemVariationPicture> pictures = new ArrayList<>();

    protected ItemVariation() {
    }

    public ItemVariation(String variationCode, int availableQuantity) {
        this.variationCode = variationCode;
        this.availableQuantity = availableQuantity;
    }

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

    public Long getId() {
        return id;
    }

    public String getVariationCode() {
        return variationCode;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public BigDecimal getPriceAmount() {
        return priceAmount;
    }

    public BigDecimal getOriginalPriceAmount() {
        return originalPriceAmount;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public String getCurrencyId() {
        return currencyId;
    }

    public String getTitleOverride() {
        return titleOverride;
    }

    public String getProductIdentifierOverride() {
        return productIdentifierOverride;
    }

    public String getDescriptionPlainTextOverride() {
        return descriptionPlainTextOverride;
    }

    public void setPriceAmount(BigDecimal priceAmount) {
        this.priceAmount = priceAmount;
    }

    public void setOriginalPriceAmount(BigDecimal originalPriceAmount) {
        this.originalPriceAmount = originalPriceAmount;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }

    public void setTitleOverride(String titleOverride) {
        this.titleOverride = titleOverride;
    }

    public void setProductIdentifierOverride(String productIdentifierOverride) {
        this.productIdentifierOverride = productIdentifierOverride;
    }

    public void setDescriptionPlainTextOverride(String descriptionPlainTextOverride) {
        this.descriptionPlainTextOverride = descriptionPlainTextOverride;
    }

    public List<ItemVariationAttribute> getAttributes() {
        return attributes;
    }

    public List<ItemVariationPicture> getPictures() {
        return pictures;
    }
}