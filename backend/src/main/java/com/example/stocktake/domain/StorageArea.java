package com.example.stocktake.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "storage_area")
public class StorageArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "area_name", nullable = false, unique = true, length = 64)
    private String areaName;

    protected StorageArea() {
    }

    public StorageArea(String areaName) {
        this.areaName = areaName;
    }

    public Long getId() {
        return id;
    }

    public String getAreaName() {
        return areaName;
    }
}
