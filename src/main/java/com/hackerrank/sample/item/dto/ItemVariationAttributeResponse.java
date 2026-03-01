package com.hackerrank.sample.item.dto;

public class ItemVariationAttributeResponse {

    private String name;
    private String valueName;

    // --- Constructors ---
    public ItemVariationAttributeResponse() {
    }

    public ItemVariationAttributeResponse(String name, String valueName) {
        this.name = name;
        this.valueName = valueName;
    }

    // --- Getters/Setters ---
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValueName() {
        return valueName;
    }

    public void setValueName(String valueName) {
        this.valueName = valueName;
    }
}
