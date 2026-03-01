package com.hackerrank.sample.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ItemVariationResponse {

    private String variationCode;
    private int availableQuantity;
    private BigDecimal priceAmount;
    private String currencyId;
    private List<ItemVariationAttributeResponse> attributes = new ArrayList<>();
    @JsonProperty("picture_ids")
    private List<String> pictureIds = new ArrayList<>();

    // --- Constructors ---
    public ItemVariationResponse() {
    }

    public ItemVariationResponse(String variationCode, int availableQuantity, BigDecimal priceAmount, String currencyId) {
        this.variationCode = variationCode;
        this.availableQuantity = availableQuantity;
        this.priceAmount = priceAmount;
        this.currencyId = currencyId;
    }

    // --- Getters/Setters ---
    public String getVariationCode() {
        return variationCode;
    }

    public void setVariationCode(String variationCode) {
        this.variationCode = variationCode;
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

    public List<ItemVariationAttributeResponse> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<ItemVariationAttributeResponse> attributes) {
        this.attributes = attributes;
    }

    public List<String> getPictureIds() {
        return pictureIds;
    }

    public void setPictureIds(List<String> pictureIds) {
        this.pictureIds = pictureIds;
    }
}
