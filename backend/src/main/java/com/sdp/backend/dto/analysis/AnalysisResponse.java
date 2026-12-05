
package com.sdp.backend.dto.analysis;

import java.time.Instant;

public record AnalysisResponse(

        Long id,

        Long dataset_id,

        String dataset_name,

        Long model_id,

        String model_name,

        String model_version,

        double classification_threshold,

        String status,

        int total_components,

        Integer predicted_defective,

        Integer predicted_non_defective,

        Instant started_at,

        Instant completed_at,

        Long execution_time_ms,

        String failure_reason

) {
}
