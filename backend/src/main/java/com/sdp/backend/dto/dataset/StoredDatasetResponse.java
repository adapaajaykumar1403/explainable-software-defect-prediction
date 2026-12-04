
package com.sdp.backend.dto.dataset;

import java.time.Instant;

public record StoredDatasetResponse(

        Long id,

        Long project_id,

        String dataset_name,

        String project_version,

        String source_type,

        String source_filename,

        String metric_schema_version,

        String content_sha256,

        int total_components,

        boolean actual_labels_available,

        Integer actual_defective,

        Integer actual_non_defective,

        Instant created_at

) {
}
