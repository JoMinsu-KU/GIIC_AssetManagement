package org.example.giic_asset.service;

import lombok.RequiredArgsConstructor;
import org.example.giic_asset.common.exception.BaseException;
import org.example.giic_asset.common.exception.ErrorCode;
import org.example.giic_asset.entity.AssetLocation;
import org.example.giic_asset.repository.AssetLocationRepository;
import org.example.giic_asset.repository.AssetRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AssetLocationService {
    private final AssetLocationRepository locationRepository;
    private final AssetRepository assetRepository;

    @Transactional(readOnly = true)
    public List<String> getLocations() {
        // Preserve existing asset locations while also offering places with no assets yet.
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Stream.concat(assetRepository.findDistinctLocations().stream(),
                        locationRepository.findAll().stream().map(AssetLocation::getName))
                .filter(name -> name != null && !name.isBlank())
                .map(String::strip)
                .forEach(names::add);
        return List.copyOf(names);
    }

    @Transactional
    public String create(String name) {
        String normalized = name == null ? "" : name.strip();
        if (normalized.isEmpty() || normalized.length() > 255) {
            throw new BaseException(ErrorCode.BAD_REQUEST, "장소 이름은 1~255자로 입력해주세요.");
        }
        if (getLocations().stream().anyMatch(existing -> existing.equalsIgnoreCase(normalized))) {
            throw duplicateLocation();
        }
        try {
            return locationRepository.saveAndFlush(new AssetLocation(normalized)).getName();
        } catch (DataIntegrityViolationException exception) {
            // The unique constraint also protects simultaneous registrations.
            throw duplicateLocation();
        }
    }

    private BaseException duplicateLocation() {
        return new BaseException(ErrorCode.DUPLICATE, "이미 등록된 장소입니다. 기존 장소를 선택해주세요.");
    }
}
