
package com.sdp.backend.dto.ml;

import java.util.List;

public record PrioritizationResponse(

        String model_name,

        double classification_threshold,

        int total_components,

        int predicted_defective,

        int predicted_non_defective,

        List<PrioritizationResult> rankings

) {}
