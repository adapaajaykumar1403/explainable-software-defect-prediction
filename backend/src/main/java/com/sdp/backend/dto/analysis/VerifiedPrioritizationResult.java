
package com.sdp.backend.dto.analysis;

public record VerifiedPrioritizationResult(

        String component,

        Double defect_probability,

        Integer predicted_defect,

        String prediction_label,

        Integer risk_rank

) {
}
