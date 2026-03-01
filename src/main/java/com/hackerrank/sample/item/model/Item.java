package com.hackerrank.sample.item.model;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="items")
public class Item {

    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;

    @Column(name = "site_id", nullable = false, length = 8)
    private String siteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private ItemStatus status;

    @Column(name = "domain_id", length = 64)
    private String domainId;

    @Column(name = "category_id", length = 64)
    private String categoryId;

    @Column(name = "product_identifier", length = 64)
    private String productIdentifier;

    @Column(name = "title", nullable = false, length = 64)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_value", nullable = false, length = 16)
    private ItemCondition condition;

    @Column(name = "sold_quantity", nullable = false)
    private int soldQuantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "price_amount", nullable = false, precision = 18, scale =2)
    private BigDecimal priceAmount;

    @Column(name = "currency_id", nullable = false, length = 8)
    private String currencyId;

    @Column(name = "original_price_amount", precision = 18, scale = 2)
    private BigDecimal originalPriceAmount;

    @Column(name = "discount_percent")
    private BigDecimal discountPercent;

    @Column(name = "seller_id", nullable = false, length = 64)
    private String sellerId;

    @Column(name = "seller_nickname", nullable = false, length = 128)
    private String sellerNickname;

    @Column(name = "seller_reputation", nullable = false)
    private double sellerReputation;

    @Lob
    @Column(name = "description_plain_text")
    private String descriptionPlainText;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true , fetch = FetchType.LAZY)
    @OrderBy("position ASC")
    private List<ItemPicture> pictures = new ArrayList<>();

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderColumn(name = "attribute_order")
    private List<ItemAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderColumn(name = "variation_order")
    private List<ItemVariation> variations = new ArrayList<>();

    // --- Constructors ---
    protected Item(){}

    public Item(String id)
    {
        this.id = id;
    }

    // --- Helpers to keep bidirectional relations consistent ---

    public void addPicture(ItemPicture picture)
    {
        pictures.add(picture);
        picture.setItem(this);
    }

    public void addAttribute(ItemAttribute attribute)
    {
        attributes.add(attribute);
        attribute.setItem(this);
    }

    public void addVariation(ItemVariation variation) {
        variations.add(variation);
        variation.setItem(this);
    }

    // --- Getters/Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSiteId() {
        return siteId;
    }

    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public String getDomainId() {
        return domainId;
    }

    public void setDomainId(String domainId) {
        this.domainId = domainId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getProductIdentifier() {
        return productIdentifier;
    }

    public void setProductIdentifier(String productIdentifier) {
        this.productIdentifier = productIdentifier;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public void setCondition(ItemCondition condition) {
        this.condition = condition;
    }

    public int getSoldQuantity() {
        return soldQuantity;
    }

    public void setSoldQuantity(int soldQuantity) {
        this.soldQuantity = soldQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public BigDecimal getPriceAmount() {
        return priceAmount;
    }

    public void setPriceAmount(BigDecimal priceAmount) {
        this.priceAmount = priceAmount;
    }

    public String getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }

    public BigDecimal getOriginalPriceAmount() {
        return originalPriceAmount;
    }

    public void setOriginalPriceAmount(BigDecimal originalPriceAmount) {
        this.originalPriceAmount = originalPriceAmount;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerNickname() {
        return sellerNickname;
    }

    public void setSellerNickname(String sellerNickname) {
        this.sellerNickname = sellerNickname;
    }

    public double getSellerReputation() {
        return sellerReputation;
    }

    public void setSellerReputation(double sellerReputation) {
        this.sellerReputation = sellerReputation;
    }

    public String getDescriptionPlainText() {
        return descriptionPlainText;
    }

    public void setDescriptionPlainText(String descriptionPlainText) {
        this.descriptionPlainText = descriptionPlainText;
    }

    public List<ItemPicture> getPictures() {
        return pictures;
    }

    public void setPictures(List<ItemPicture> pictures) {
        this.pictures = pictures;
    }

    public List<ItemAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<ItemAttribute> attributes) {
        this.attributes = attributes;
    }

    public List<ItemVariation> getVariations() {
        return variations;
    }

    public void setVariations(List<ItemVariation> variations) {
        this.variations = variations;
    }
}

