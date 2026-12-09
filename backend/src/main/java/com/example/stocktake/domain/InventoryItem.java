package com.example.stocktake.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_item")
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private StorageArea area;

    @Column(name = "item_code", nullable = false, unique = true, length = 32)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 64)
    private String itemName;

    @Column(name = "system_quantity", nullable = false)
    private int systemQuantity;

    protected InventoryItem() {
    }

    public InventoryItem(StorageArea area, String itemCode, String itemName, int systemQuantity) {
        this.area = area;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.systemQuantity = systemQuantity;
    }

    public Long getId() {
        return id;
    }

    public StorageArea getArea() {
        return area;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public int getSystemQuantity() {
        return systemQuantity;
    }
}
