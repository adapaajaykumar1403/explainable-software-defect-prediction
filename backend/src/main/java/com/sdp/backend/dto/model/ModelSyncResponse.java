package com.sdp.backend.dto.model;

public record ModelSyncResponse(

        boolean newly_registered,

        String message,

        ModelResponse model

) {
}