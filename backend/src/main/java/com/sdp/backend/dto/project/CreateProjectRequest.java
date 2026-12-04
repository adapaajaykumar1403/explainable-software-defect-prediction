
package com.sdp.backend.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(

        @NotBlank
        @Size(max = 150)
        String project_name,

        @Size(max = 2000)
        String description

) {
}
