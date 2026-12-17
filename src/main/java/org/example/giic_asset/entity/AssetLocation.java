package org.example.giic_asset.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "asset_locations")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    public AssetLocation(String name) {
        this.name = name;
    }
}
