package com.sdp.backend.dto.analysis;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAnalysisRequest(

        @NotNull
        @Positive
        Long model_id

) {
}