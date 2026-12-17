package org.example.giic_asset.service;

import org.example.giic_asset.common.exception.BaseException;
import org.example.giic_asset.entity.AssetLocation;
import org.example.giic_asset.repository.AssetLocationRepository;
import org.example.giic_asset.repository.AssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetLocationServiceTest {
    @Mock private AssetLocationRepository locationRepository;
    @Mock private AssetRepository assetRepository;
    @InjectMocks private AssetLocationService service;

    @Test
    void listsRegisteredLocationsWithoutAssetsAlongsideExistingAssetLocations() {
        when(assetRepository.findDistinctLocations()).thenReturn(Arrays.asList(" 기존 연구실 ", "Lab", "", null));
        when(locationRepository.findAll()).thenReturn(List.of(new AssetLocation("신규 연구실"), new AssetLocation("lab")));

        assertThat(service.getLocations()).containsExactlyInAnyOrder("기존 연구실", "Lab", "신규 연구실");
    }

    @Test
    void newlyRegisteredPlaceIsSelectableBeforeAnyAssetIsAssigned() {
        List<AssetLocation> registered = new ArrayList<>();
        when(assetRepository.findDistinctLocations()).thenReturn(List.of("기존 연구실"));
        when(locationRepository.findAll()).thenAnswer(call -> registered);
        when(locationRepository.saveAndFlush(any())).thenAnswer(call -> {
            AssetLocation location = call.getArgument(0);
            registered.add(location);
            return location;
        });

        assertThat(service.create("  신규 연구실  ")).isEqualTo("신규 연구실");
        assertThat(service.getLocations()).contains("신규 연구실", "기존 연구실");
        verify(assetRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicatesInExistingAssetsAndRegistryIgnoringCaseAndOuterWhitespace() {
        when(assetRepository.findDistinctLocations()).thenReturn(List.of("기존 연구실"));
        when(locationRepository.findAll()).thenReturn(List.of(new AssetLocation("AI Lab")));

        assertThatThrownBy(() -> service.create(" 기존 연구실 ")).isInstanceOf(BaseException.class)
                .hasMessageContaining("이미 등록된 장소");
        assertThatThrownBy(() -> service.create(" ai lab ")).isInstanceOf(BaseException.class)
                .hasMessageContaining("이미 등록된 장소");
        verify(locationRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsBlankAndOversizedNamesBeforeWriting() {
        for (String name : Arrays.asList(null, "", "   ", "가".repeat(256))) {
            assertThatThrownBy(() -> service.create(name)).isInstanceOf(BaseException.class);
        }
        verifyNoInteractions(locationRepository, assetRepository);
    }

    @Test
    void returnsFriendlyDuplicateMessageWhenConcurrentRegistrationHitsUniqueConstraint() {
        when(assetRepository.findDistinctLocations()).thenReturn(List.of());
        when(locationRepository.findAll()).thenReturn(List.of());
        when(locationRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> service.create("연구실")).isInstanceOf(BaseException.class)
                .hasMessageContaining("이미 등록된 장소");
    }
}
