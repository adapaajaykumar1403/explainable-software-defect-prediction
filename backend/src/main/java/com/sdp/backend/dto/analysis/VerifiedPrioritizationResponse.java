
package com.sdp.backend.dto.analysis;

import java.util.List;

public record VerifiedPrioritizationResponse(

        String model_name,

        Double classification_threshold,

        Integer total_components,

        Integer predicted_defective,

        Integer predicted_non_defective,

        List<VerifiedPrioritizationResult> rankings

) {
}
