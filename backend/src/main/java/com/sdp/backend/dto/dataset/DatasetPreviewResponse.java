
package com.sdp.backend.dto.dataset;

import com.sdp.backend.dto.ml.ComponentInput;

import java.util.List;

public record DatasetPreviewResponse(

        String file_name,

        int total_components,

        int number_of_features,

        boolean actual_labels_available,

        Integer actual_defective,

        Integer actual_non_defective,

        List<String> features,

        List<ComponentInput> sample_components

) {}
