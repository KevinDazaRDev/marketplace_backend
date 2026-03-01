package com.hackerrank.sample.item.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_attributes")
public class ItemAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "value_name", nullable = false, length = 255)
    private String valueName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    // --- Constructors ---
    protected ItemAttribute() {}

    public ItemAttribute(String name, String valueName) {
        this.name = name;
        this.valueName = valueName;
    }

    // --- Helpers to keep bidirectional relations consistent ---
    public void setItem(Item item) {
        this.item = item;
    }

    // --- Getters/Setters ---
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getValueName() { return valueName; }
}
