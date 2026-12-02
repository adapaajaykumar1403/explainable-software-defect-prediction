
package com.sdp.backend.dto.ml;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComponentInput(

        @NotBlank
        @Size(max = 500)
        String component,

        @NotNull
        @Valid
        SoftwareMetrics metrics

) {}
