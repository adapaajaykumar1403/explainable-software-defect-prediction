
package com.sdp.backend.dto.dataset;

import com.sdp.backend.dto.ml.SoftwareMetrics;

public record StoredComponentResponse(

        Long id,

        String component,

        int component_order,

        SoftwareMetrics metrics,

        Integer actual_defect_label

) {
}
