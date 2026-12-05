
package com.sdp.backend.dto.analysis;

public record ModelIdentity(

        String modelKey,

        String modelVersion,

        String artifactSha256,

        String configSha256

) {
}
