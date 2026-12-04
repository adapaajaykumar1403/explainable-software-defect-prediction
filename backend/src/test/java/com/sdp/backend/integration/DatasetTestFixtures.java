
package com.sdp.backend.integration;

import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

final class DatasetTestFixtures {

    private static final String HEADER =
            "component,wmc,dit,noc,cbo,rfc,lcom,"
                    + "ca,ce,npm,lcom3,loc,dam,moa,mfa,"
                    + "cam,ic,cbm,amc,max_cc,avg_cc";

    private static final String METRICS_A =
            "3,1,0,10,18,3,1,9,1,1.1,"
                    + "106,0,0,0,0.444444444,"
                    + "0,0,32.66666667,1,0.6667";

    private static final String METRICS_B =
            "12,2,1,8,25,15,3,5,8,0.8,"
                    + "320,0.5,1,0.2,0.3,"
                    + "1,2,25.5,5,2.5";

    private DatasetTestFixtures() {
    }

    static MockMultipartFile labeledCsv() {

        String csv =
                HEADER + ",bug\n"
                        + "com.example.ClassA,"
                        + METRICS_A + ",0\n"
                        + "com.example.ClassB,"
                        + METRICS_B + ",3\n";

        return createFile("labeled.csv", csv);
    }

    static MockMultipartFile unlabeledCsv() {

        String csv =
                HEADER + "\n"
                        + "com.example.ClassA,"
                        + METRICS_A + "\n"
                        + "com.example.ClassB,"
                        + METRICS_B + "\n";

        return createFile("unlabeled.csv", csv);
    }

    static MockMultipartFile invalidCsv() {

        String csv =
                "component,wmc,loc\n"
                        + "com.example.ClassA,3,106\n";

        return createFile("invalid.csv", csv);
    }

    static MockMultipartFile caseSensitiveCsv() {

        String csv =
                HEADER + "\n"
                        + "com.example.ClassA,"
                        + METRICS_A + "\n"
                        + "com.example.Classa,"
                        + METRICS_B + "\n";

        return createFile("case-sensitive.csv", csv);
    }

    private static MockMultipartFile createFile(
            String filename,
            String csv
    ) {

        return new MockMultipartFile(
                "file",
                filename,
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );
    }
}
