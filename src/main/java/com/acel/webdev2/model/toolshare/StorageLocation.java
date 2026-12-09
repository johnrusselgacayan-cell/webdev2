
package com.acel.webdev2.model.toolshare;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "storagelocation")
public class StorageLocation {

    @Id
    @Column(name = "location_code", length = 20)
    private String locationCode;

    @Column(name = "description", nullable = false, length = 150)
    private String description;

    public StorageLocation() {
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}