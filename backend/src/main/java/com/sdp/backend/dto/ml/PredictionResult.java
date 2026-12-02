
package com.sdp.backend.dto.ml;

public record PredictionResult(

        String component,

        double defect_probability,

        int predicted_defect,

        String prediction_label

) {}
