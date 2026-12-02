
package com.sdp.backend.dto.error;

import java.util.Map;

public record ErrorResponse(

        String timestamp,

        int status,

        String error,

        String message,

        String path,

        Map<String, String> field_errors

) {}
