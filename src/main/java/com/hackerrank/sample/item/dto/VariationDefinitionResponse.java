package com.hackerrank.sample.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class VariationDefinitionResponse {

    @JsonProperty("technical_name")
    private String technicalName;

    private String name;

    @JsonProperty("value_names")
    private List<String> valueNames = new ArrayList<>();

    // --- Constructors ---
    public VariationDefinitionResponse() {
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

    public List<String> getValueNames() {
        return valueNames;
    }

    public void setValueNames(List<String> valueNames) {
        this.valueNames = valueNames;
    }
}
