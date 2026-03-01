package com.hackerrank.sample.item.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_variation_pictures")
public class ItemVariationPicture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variation_id", nullable = false)
    private ItemVariation variation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "picture_id", nullable = false)
    private ItemPicture picture;

    // --- Constructors ---
    protected ItemVariationPicture() {}

    public ItemVariationPicture(ItemPicture picture) {
        this.picture = picture;
    }

    // --- Helpers to keep bidirectional relations consistent ---
    public void setVariation(ItemVariation variation) {
        this.variation = variation;
    }

    // --- Getters/Setters ---
    public ItemPicture getPicture() {
        return picture;
    }
}
