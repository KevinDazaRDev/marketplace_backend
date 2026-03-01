package com.hackerrank.sample.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ItemVariationAttributeResponse {

    @JsonProperty("technical_name")
    private String technicalName;

    private String name;

    @JsonProperty("value_name")
    private String valueName;

    // --- Constructors ---
    public ItemVariationAttributeResponse() {
    }

    public ItemVariationAttributeResponse(String technicalName, String name, String valueName) {
        this.technicalName = technicalName;
        this.name = name;
        this.valueName = valueName;
    }

    // --- Getters/Setters ---
    public String getTechnicalName() {
        return technicalName;
    }

    public void setTechnicalName(String technicalName) {
        this.technicalName = technicalName;
    }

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
