
package com.sdp.backend.dto.dataset;

import com.sdp.backend.dto.ml.ComponentInput;

import java.util.List;
import java.util.Map;

public record ParsedDataset(

        String fileName,

        List<ComponentInput> components,

        Map<String, Integer> actualLabels

) {

    public boolean hasActualLabels() {

        return !components.isEmpty()
                && actualLabels.size() == components.size();
    }
}
