
package com.sdp.backend.dto.ml;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PredictionRequest(

        @NotNull
        @Size(min = 1, max = 1000)
        List<@NotNull @Valid ComponentInput> components

) {}
