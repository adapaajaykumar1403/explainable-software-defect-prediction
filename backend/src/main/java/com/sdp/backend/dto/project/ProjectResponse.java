
package com.sdp.backend.dto.project;

import java.time.Instant;

public record ProjectResponse(

        Long id,

        String project_name,

        String description,

        Instant created_at,

        Instant updated_at

) {
}
