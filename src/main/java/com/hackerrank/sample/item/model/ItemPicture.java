package com.hackerrank.sample.item.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_pictures")
public class ItemPicture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "picture_code", nullable = false, unique = true, length = 64)
    private String pictureCode;

    @Column(name = "url", nullable = false, length = 512)
    private String url;

    @Column(name = "position")
    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    // --- Constructors ---
    protected ItemPicture() {}

    public ItemPicture(String pictureCode, String url) {
        this.pictureCode = pictureCode;
        this.url = url;
    }

    // --- Helpers to keep bidirectional relations consistent ---
    public void setItem(Item item) {
        this.item = item;
    }

    // --- Getters/Setters ---
    public Long getId() { return id; }
    public String getPictureCode() { return pictureCode; }
    public String getUrl() { return url; }
    public Integer getPosition() { return position; }

    public void setPosition(Integer position) { this.position = position; }
}
