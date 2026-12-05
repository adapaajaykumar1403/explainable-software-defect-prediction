package com.sdp.backend.dto.explanation;

public record ExplanationGenerationResponse(

        boolean newly_generated,

        String message,

        StoredExplanationResponse explanation

) {
}