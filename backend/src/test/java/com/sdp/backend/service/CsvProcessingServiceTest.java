
package com.sdp.backend.service;

import com.sdp.backend.dto.dataset.ParsedDataset;
import com.sdp.backend.dto.dataset.DatasetPreviewResponse;
import com.sdp.backend.dto.ml.ComponentInput;
import com.sdp.backend.exception.InvalidDatasetException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CsvProcessingServiceTest {

    private CsvProcessingService csvProcessingService;

    private static final String FEATURES =
            "wmc,dit,noc,cbo,rfc,lcom,ca,ce,npm,"
                    + "lcom3,loc,dam,moa,mfa,cam,ic,"
                    + "cbm,amc,max_cc,avg_cc";

    private static final String METRICS =
            "3,1,0,10,18,3,1,9,1,"
                    + "1.1,106,0,0,0,0.444444444,"
                    + "0,0,32.66666667,1,0.6667";

    @BeforeEach
    void setUp() {

        csvProcessingService =
                new CsvProcessingService(1000);
    }

    private MockMultipartFile createCsv(String content) {

        return new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String createValidCsv() {

        return "component," + FEATURES + ",bug\n"
                + "com.example.ClassA," + METRICS + ",0\n"
                + "com.example.ClassB," + METRICS + ",3\n";
    }

    @Test
    void shouldParseValidLabeledDataset() {

        // Arrange
        MockMultipartFile file =
                createCsv(createValidCsv());

        // Act
        ParsedDataset result =
                csvProcessingService.parse(file);

        // Assert
        assertEquals("test.csv", result.fileName());

        assertEquals(2, result.components().size());

        assertTrue(result.hasActualLabels());

        assertEquals(
                0,
                result.actualLabels()
                        .get("com.example.ClassA")
        );

        assertEquals(
                1,
                result.actualLabels()
                        .get("com.example.ClassB")
        );
    }

    @Test
    void shouldMapSoftwareMetricsCorrectly() {

        ParsedDataset result =
                csvProcessingService.parse(
                        createCsv(createValidCsv())
                );

        ComponentInput component =
                result.components().get(0);

        assertEquals(
                "com.example.ClassA",
                component.component()
        );

        var metrics = component.metrics();

        assertEquals(3.0, metrics.wmc(), 1e-9);
        assertEquals(1.0, metrics.dit(), 1e-9);
        assertEquals(0.0, metrics.noc(), 1e-9);
        assertEquals(10.0, metrics.cbo(), 1e-9);
        assertEquals(18.0, metrics.rfc(), 1e-9);
        assertEquals(3.0, metrics.lcom(), 1e-9);
        assertEquals(1.0, metrics.ca(), 1e-9);
        assertEquals(9.0, metrics.ce(), 1e-9);
        assertEquals(1.0, metrics.npm(), 1e-9);
        assertEquals(1.1, metrics.lcom3(), 1e-9);
        assertEquals(106.0, metrics.loc(), 1e-9);
        assertEquals(0.0, metrics.dam(), 1e-9);
        assertEquals(0.0, metrics.moa(), 1e-9);
        assertEquals(0.0, metrics.mfa(), 1e-9);
        assertEquals(0.444444444, metrics.cam(), 1e-9);
        assertEquals(0.0, metrics.ic(), 1e-9);
        assertEquals(0.0, metrics.cbm(), 1e-9);
        assertEquals(32.66666667, metrics.amc(), 1e-9);
        assertEquals(1.0, metrics.max_cc(), 1e-9);
        assertEquals(0.6667, metrics.avg_cc(), 1e-9);
    }

    @Test
    void shouldParseUnlabeledDataset() {

        String csv = "component," + FEATURES + "\n"
                + "com.example.ClassA," + METRICS + "\n";

        ParsedDataset result =
                csvProcessingService.parse(createCsv(csv));

        assertEquals(1, result.components().size());

        assertFalse(result.hasActualLabels());

        assertTrue(result.actualLabels().isEmpty());
    }

    @Test
    void shouldSupportOriginalPromiseHeaderFormat() {

        String csv =
                "name,version,name," + FEATURES + ",bug\n"
                        + "ant,1.7,com.example.ClassA,"
                        + METRICS + ",2\n";

        ParsedDataset result =
                csvProcessingService.parse(createCsv(csv));

        assertEquals(1, result.components().size());

        assertEquals(
                "com.example.ClassA",
                result.components().get(0).component()
        );

        assertEquals(
                1,
                result.actualLabels()
                        .get("com.example.ClassA")
        );
    }

    @Test
    void shouldSupportPandasComponentHeader() {

        String csv =
                "name,version,name.1," + FEATURES + ",bug\n"
                        + "ant,1.7,com.example.ClassA,"
                        + METRICS + ",0\n";

        ParsedDataset result =
                csvProcessingService.parse(createCsv(csv));

        assertEquals(
                "com.example.ClassA",
                result.components().get(0).component()
        );
    }

    @Test
    void shouldRejectMissingRequiredMetric() {

        String csv = createValidCsv()
                .replace(",loc,", ",unknown_metric,");

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage().contains("loc")
        );

        assertTrue(
                exception.getMessage()
                        .contains("Missing required")
        );
    }

    @Test
    void shouldRejectDuplicateMetricHeaders() {

        String csv = createValidCsv()
                .replace(",loc,", ",wmc,");

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Duplicate CSV headers")
        );
    }

    @Test
    void shouldRejectDuplicateComponents() {

        String csv = createValidCsv()
                .replace(
                        "com.example.ClassB",
                        "com.example.ClassA"
                );

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Duplicate component")
        );
    }

    @Test
    void shouldRejectInvalidNumericMetric() {

        String csv = createValidCsv()
                .replace(",106,", ",invalid_value,");

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Invalid numerical value")
        );

        assertTrue(
                exception.getMessage().contains("loc")
        );
    }

    @Test
    void shouldRejectMissingMetricValue() {

        String csv = createValidCsv()
                .replace(",106,", ",,");

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Missing value")
        );
    }

    @Test
    void shouldRejectNonFiniteMetrics() {

        String[] invalidValues = {
                "NaN",
                "Infinity",
                "-Infinity"
        };

        for (String value : invalidValues) {

            String csv = createValidCsv()
                    .replace(",106,", "," + value + ",");

            InvalidDatasetException exception =
                    assertThrows(
                            InvalidDatasetException.class,
                            () -> csvProcessingService.parse(
                                    createCsv(csv)
                            )
                    );

            assertTrue(
                    exception.getMessage()
                            .contains("Non-finite value")
            );
        }
    }

    @Test
    void shouldRejectNegativeBugCount() {

        String csv =
                "component," + FEATURES + ",bug\n"
                        + "com.example.ClassA," + METRICS + ",-1\n";

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Bug count must be")
        );
    }

    @Test
    void shouldRejectInconsistentDefectLabels() {

        String csv =
                "component," + FEATURES + ",bug,defective\n"
                        + "com.example.ClassA," + METRICS + ",3,0\n";

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Inconsistent defect labels")
        );
    }

    @Test
    void shouldRejectEmptyDataset() {

        String csv = "component," + FEATURES + ",bug\n";

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("CSV contains no")
        );
    }

    @Test
    void shouldRejectUnsupportedFileExtension() {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.txt",
                        "text/plain",
                        createValidCsv()
                                .getBytes(StandardCharsets.UTF_8)
                );

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> csvProcessingService.parse(file)
                );

        assertTrue(
                exception.getMessage()
                        .contains("Only CSV files")
        );
    }

    @Test
    void shouldRejectDatasetExceedingComponentLimit() {

        CsvProcessingService limitedService =
                new CsvProcessingService(2);

        String csv = "component," + FEATURES + "\n"
                + "ClassA," + METRICS + "\n"
                + "ClassB," + METRICS + "\n"
                + "ClassC," + METRICS + "\n";

        InvalidDatasetException exception =
                assertThrows(
                        InvalidDatasetException.class,
                        () -> limitedService.parse(
                                createCsv(csv)
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Dataset exceeds maximum")
        );
    }

    @Test
    void shouldSupportReorderedColumns() {

        String csv = FEATURES + ",component\n"
                + METRICS + ",com.example.ClassA\n";

        ParsedDataset result =
                csvProcessingService.parse(createCsv(csv));

        ComponentInput component =
                result.components().get(0);

        assertEquals(
                "com.example.ClassA",
                component.component()
        );

        assertEquals(
                106.0,
                component.metrics().loc(),
                1e-9
        );
    }

    @Test
    void shouldSupportUtf8Bom() {

        String csv = "\uFEFF" + createValidCsv();

        ParsedDataset result =
                csvProcessingService.parse(createCsv(csv));

        assertEquals(2, result.components().size());
    }

    @Test
    void shouldGenerateCorrectLabeledPreview() {

        DatasetPreviewResponse preview =
                csvProcessingService.preview(
                        createCsv(createValidCsv())
                );

        assertEquals("test.csv", preview.file_name());

        assertEquals(2, preview.total_components());

        assertEquals(20, preview.number_of_features());

        assertTrue(preview.actual_labels_available());

        assertEquals(1, preview.actual_defective());

        assertEquals(1, preview.actual_non_defective());

        assertEquals(20, preview.features().size());

        assertEquals(2, preview.sample_components().size());
    }

    @Test
    void shouldGenerateCorrectUnlabeledPreview() {

        String csv = "component," + FEATURES + "\n"
                + "ClassA," + METRICS + "\n";

        DatasetPreviewResponse preview =
                csvProcessingService.preview(createCsv(csv));

        assertEquals(1, preview.total_components());

        assertFalse(preview.actual_labels_available());

        assertNull(preview.actual_defective());

        assertNull(preview.actual_non_defective());
    }

    @Test
    void shouldLimitPreviewToFiveComponents() {

        StringBuilder csv = new StringBuilder(
                "component," + FEATURES + "\n"
        );

        for (int i = 1; i <= 7; i++) {

            csv.append("Class")
                    .append(i)
                    .append(",")
                    .append(METRICS)
                    .append("\n");
        }

        DatasetPreviewResponse preview =
                csvProcessingService.preview(
                        createCsv(csv.toString())
                );

        assertEquals(7, preview.total_components());

        assertEquals(5, preview.sample_components().size());
    }
}