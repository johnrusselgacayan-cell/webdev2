
package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.model.toolshare.StorageLocation;
import com.acel.webdev2.repository.toolshare.StorageLocationRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toolshare/locations")
public class StorageLocationController {

    private final StorageLocationRepository storageLocationRepository;

    public StorageLocationController(
            StorageLocationRepository storageLocationRepository) {
        this.storageLocationRepository = storageLocationRepository;
    }

    @GetMapping
    public List<StorageLocation> getLocations() {
        return storageLocationRepository.findAll();
    }

    @GetMapping("/{code}")
    public ResponseEntity<StorageLocation> getLocation(
            @PathVariable String code) {
        return storageLocationRepository.findById(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
