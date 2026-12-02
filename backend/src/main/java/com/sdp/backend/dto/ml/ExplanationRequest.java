
package com.sdp.backend.dto.ml;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ExplanationRequest(

        @NotNull
        @Valid
        ComponentInput component

) {}
