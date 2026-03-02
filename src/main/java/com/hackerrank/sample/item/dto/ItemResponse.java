package com.hackerrank.sample.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hackerrank.sample.item.model.ItemCondition;
import com.hackerrank.sample.item.model.ItemStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ItemResponse {

    private String id;
    private String siteId;
    private ItemStatus status;
    private String domainId;
    private String categoryId;
    private String productIdentifier;
    private String title;
    private ItemCondition condition;
    private int soldQuantity;
    private int availableQuantity;
    private BigDecimal priceAmount;
    private String currencyId;
    private BigDecimal originalPriceAmount;
    private BigDecimal discountPercent;
    private String sellerId;
    private String sellerNickname;
    private double sellerReputation;
    private String descriptionPlainText;
    private List<ItemPictureResponse> pictures = new ArrayList<>();
    private List<ItemAttributeResponse> attributes = new ArrayList<>();
    private List<ItemVariationResponse> variations = new ArrayList<>();

    @JsonProperty("variation_definitions")
    private List<VariationDefinitionResponse> variationDefinitions = new ArrayList<>();

    @JsonProperty("selected_variation")
    private String selectedVariation;

    @JsonProperty("variation_resolved")
    private boolean variationResolved;

    public ItemResponse() {
    }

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

    public List<ItemPictureResponse> getPictures() {
        return pictures;
    }

    public void setPictures(List<ItemPictureResponse> pictures) {
        this.pictures = pictures;
    }

    public List<ItemAttributeResponse> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<ItemAttributeResponse> attributes) {
        this.attributes = attributes;
    }

    public List<ItemVariationResponse> getVariations() {
        return variations;
    }

    public void setVariations(List<ItemVariationResponse> variations) {
        this.variations = variations;
    }

    public List<VariationDefinitionResponse> getVariationDefinitions() {
        return variationDefinitions;
    }

    public void setVariationDefinitions(List<VariationDefinitionResponse> variationDefinitions) {
        this.variationDefinitions = variationDefinitions;
    }

    public String getSelectedVariation() {
        return selectedVariation;
    }

    public void setSelectedVariation(String selectedVariation) {
        this.selectedVariation = selectedVariation;
    }

    public boolean isVariationResolved() {
        return variationResolved;
    }

    public void setVariationResolved(boolean variationResolved) {
        this.variationResolved = variationResolved;
    }
}