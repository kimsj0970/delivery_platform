package com.delivery.member.presentation.dto.request;

import com.delivery.member.application.dto.command.UpdateLocationCommandV1;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record UpdateLocationRequestV1(
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
        Double latitude,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
        Double longitude
) {
    public UpdateLocationCommandV1 toCommand() {
        return new UpdateLocationCommandV1(latitude, longitude);
    }
}
