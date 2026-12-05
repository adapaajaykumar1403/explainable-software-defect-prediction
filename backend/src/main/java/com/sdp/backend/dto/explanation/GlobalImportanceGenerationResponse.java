package com.sdp.backend.dto.explanation;

public record GlobalImportanceGenerationResponse(

        boolean newly_generated,

        String message,

        StoredGlobalImportanceResponse global_importance

) {
}