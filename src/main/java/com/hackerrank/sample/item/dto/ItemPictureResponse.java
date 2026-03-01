package com.hackerrank.sample.item.dto;

public class ItemPictureResponse {

    private String pictureCode;
    private String url;
    private Integer position;

    // --- Constructors ---
    public ItemPictureResponse() {
    }

    public ItemPictureResponse(String pictureCode, String url, Integer position) {
        this.pictureCode = pictureCode;
        this.url = url;
        this.position = position;
    }

    // --- Getters/Setters ---
    public String getPictureCode() {
        return pictureCode;
    }

    public void setPictureCode(String pictureCode) {
        this.pictureCode = pictureCode;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
