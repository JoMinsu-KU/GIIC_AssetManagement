package org.example.giic_asset.dto.asset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssetLocationCreateRequest(
        @NotBlank(message = "장소 이름을 입력해주세요.")
        @Size(max = 255, message = "장소 이름은 255자 이내로 입력해주세요.") String name) {
}
