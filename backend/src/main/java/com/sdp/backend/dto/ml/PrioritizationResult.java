
package com.sdp.backend.dto.ml;

public record PrioritizationResult(

        String component,

        double defect_probability,

        int predicted_defect,

        String prediction_label,

        int risk_rank

) {}
