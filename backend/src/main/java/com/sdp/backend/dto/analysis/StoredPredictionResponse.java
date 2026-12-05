
package com.sdp.backend.dto.analysis;

public record StoredPredictionResponse(

        Long id,

        Long analysis_id,

        Long component_id,

        String component,

        int component_order,

        double defect_probability,

        int predicted_defect,

        String prediction_label,

        int risk_rank,

        Integer actual_defect_label

) {
}
