
package com.sdp.backend.dto.dataset;

public record DatasetUploadResponse(

        boolean duplicate,

        String message,

        StoredDatasetResponse dataset

) {
}
