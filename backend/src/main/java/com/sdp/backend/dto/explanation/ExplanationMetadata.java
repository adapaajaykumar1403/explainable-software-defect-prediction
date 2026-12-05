package com.sdp.backend.dto.explanation;

public record ExplanationMetadata(

        String explainerMethod,

        String explainerVersion,

        String outputSpace,

        String explanationSchemaVersion

) {
}