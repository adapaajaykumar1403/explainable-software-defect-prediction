
package com.sdp.backend.dto.ml;

import jakarta.validation.constraints.NotNull;

public record SoftwareMetrics(

        @NotNull Double wmc,
        @NotNull Double dit,
        @NotNull Double noc,
        @NotNull Double cbo,
        @NotNull Double rfc,
        @NotNull Double lcom,
        @NotNull Double ca,
        @NotNull Double ce,
        @NotNull Double npm,
        @NotNull Double lcom3,
        @NotNull Double loc,
        @NotNull Double dam,
        @NotNull Double moa,
        @NotNull Double mfa,
        @NotNull Double cam,
        @NotNull Double ic,
        @NotNull Double cbm,
        @NotNull Double amc,
        @NotNull Double max_cc,
        @NotNull Double avg_cc

) {}
