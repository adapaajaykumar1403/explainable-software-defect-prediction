
package com.sdp.backend.util;

import com.sdp.backend.dto.ml.SoftwareMetrics;

import java.util.List;
import java.util.Set;

public final class MetricSchema {

    public static final String VERSION =
            "promise-20-v1";

    public static final List<String> FEATURES =
            List.of(
                    "wmc", "dit", "noc", "cbo", "rfc",
                    "lcom", "ca", "ce", "npm", "lcom3",
                    "loc", "dam", "moa", "mfa", "cam",
                    "ic", "cbm", "amc", "max_cc", "avg_cc"
            );

    public static final int FEATURE_COUNT =
            FEATURES.size();

    private static final Set<String> FEATURE_SET =
            Set.copyOf(FEATURES);

    private MetricSchema() {
    }

    public static boolean isSupportedFeature(
            String feature
    ) {

        return feature != null
                && FEATURE_SET.contains(feature);
    }

    public static double getFeatureValue(
            SoftwareMetrics metrics,
            String feature
    ) {

        if (metrics == null
                || !isSupportedFeature(feature)) {

            throw new IllegalArgumentException(
                    "Invalid software metric: " + feature
            );
        }

        return switch (feature) {

            case "wmc" -> metrics.wmc();

            case "dit" -> metrics.dit();

            case "noc" -> metrics.noc();

            case "cbo" -> metrics.cbo();

            case "rfc" -> metrics.rfc();

            case "lcom" -> metrics.lcom();

            case "ca" -> metrics.ca();

            case "ce" -> metrics.ce();

            case "npm" -> metrics.npm();

            case "lcom3" -> metrics.lcom3();

            case "loc" -> metrics.loc();

            case "dam" -> metrics.dam();

            case "moa" -> metrics.moa();

            case "mfa" -> metrics.mfa();

            case "cam" -> metrics.cam();

            case "ic" -> metrics.ic();

            case "cbm" -> metrics.cbm();

            case "amc" -> metrics.amc();

            case "max_cc" -> metrics.max_cc();

            case "avg_cc" -> metrics.avg_cc();

            default -> throw new IllegalArgumentException(
                    "Unsupported feature: " + feature
            );
        };
    }
}
