
package com.sdp.backend.service;

import com.sdp.backend.dto.dataset.ParsedDataset;
import com.sdp.backend.dto.dataset.DatasetPreviewResponse;
import com.sdp.backend.dto.ml.ComponentInput;
import com.sdp.backend.dto.ml.SoftwareMetrics;
import com.sdp.backend.exception.InvalidDatasetException;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CsvProcessingService {

    private static final List<String> REQUIRED_FEATURES =
            List.of(
                    "wmc", "dit", "noc", "cbo", "rfc",
                    "lcom", "ca", "ce", "npm", "lcom3",
                    "loc", "dam", "moa", "mfa", "cam",
                    "ic", "cbm", "amc", "max_cc", "avg_cc"
            );

    private final int maxComponents;

    public CsvProcessingService(
            @Value("${dataset.max-components:1000}")
            int maxComponents
    ) {

        this.maxComponents = maxComponents;
    }

    public ParsedDataset parse(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidDatasetException(
                    "Uploaded CSV file is empty"
            );
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null ||
                !fileName.toLowerCase(java.util.Locale.ROOT)
                        .endsWith(".csv")) {

            throw new InvalidDatasetException(
                    "Only CSV files are supported"
            );
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .setIgnoreEmptyLines(true)
                .setAllowMissingColumnNames(false)
                .setDuplicateHeaderMode(
                        DuplicateHeaderMode.ALLOW_ALL
                )
                .get();

        List<ComponentInput> components =
                new ArrayList<>();

        Map<String, Integer> actualLabels =
                new LinkedHashMap<>();

        Set<String> componentNames =
                new HashSet<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8.newDecoder()
                )
        )) {

            // Handle optional UTF-8 BOM
            reader.mark(1);

            if (reader.read() != '\uFEFF') {
                reader.reset();
            }

            try (CSVParser parser = format.parse(reader)) {

                List<String> headerNames =
                        parser.getHeaderNames();

                Set<String> headers =
                        new HashSet<>(headerNames);

                String componentColumn =
                        validateHeaders(headerNames);

                for (CSVRecord record : parser) {

                    if (components.size() >= maxComponents) {

                        throw new InvalidDatasetException(
                                "Dataset exceeds maximum of "
                                        + maxComponents
                                        + " components"
                        );
                    }

                    long rowNumber =
                            record.getRecordNumber();

                    if (record.size() != headerNames.size()) {

                        throw new InvalidDatasetException(
                                "Invalid column count at record "
                                        + rowNumber
                                        + ". Expected "
                                        + headerNames.size()
                                        + " columns but found "
                                        + record.size()
                        );
                    }

                    String componentName;

                    if (componentColumn.equals("name")) {

                        // Original PROMISE dataset:
                        // the third column contains the class name
                        componentName = record.get(2).trim();

                    } else {

                        componentName =
                                record.get(componentColumn).trim();
                    }

                    validateComponent(
                            componentName,
                            componentNames,
                            rowNumber
                    );

                    SoftwareMetrics metrics =
                            parseMetrics(record);

                    components.add(
                            new ComponentInput(
                                    componentName,
                                    metrics
                            )
                    );

                    Integer label =
                            parseActualLabel(record, headers);

                    if (label != null) {

                        actualLabels.put(
                                componentName,
                                label
                        );
                    }
                }
            }

        } catch (IOException |
                 UncheckedIOException |
                 IllegalArgumentException error) {

            throw new InvalidDatasetException(
                    "Unable to parse CSV: "
                            + error.getMessage(),
                    error
            );
        }

        if (components.isEmpty()) {

            throw new InvalidDatasetException(
                    "CSV contains no software components"
            );
        }

        return new ParsedDataset(
                fileName,
                List.copyOf(components),
                Map.copyOf(actualLabels)
        );
    }


    private String validateHeaders(
            List<String> headerNames
    ) {

        Set<String> headers =
                new HashSet<>(headerNames);

        // Identify duplicate headers
        Set<String> seenHeaders =
                new HashSet<>();

        Set<String> duplicateHeaders =
                new HashSet<>();

        for (String header : headerNames) {

            if (!seenHeaders.add(header)) {
                duplicateHeaders.add(header);
            }
        }

        // Identify original PROMISE dataset format:
        // name,version,name,wmc,dit,...
        boolean originalPromiseFormat =

                headerNames.size() >= 3

                        && headerNames.get(0).equals("name")

                        && headerNames.get(1).equals("version")

                        && headerNames.get(2).equals("name")

                        && java.util.Collections.frequency(
                        headerNames, "name"
                ) == 2

                        && !headers.contains("component")

                        && !headers.contains("name.1");


        // Allow only the known PROMISE duplicate
        if (!duplicateHeaders.isEmpty()) {

            boolean allowedDuplicate =

                    originalPromiseFormat

                            && duplicateHeaders.equals(
                            Set.of("name")
                    );

            if (!allowedDuplicate) {

                throw new InvalidDatasetException(
                        "Duplicate CSV headers found: "
                                + duplicateHeaders
                );
            }
        }


        // Identify component column
        String componentColumn;

        if (headers.contains("component")) {

            componentColumn = "component";

        } else if (headers.contains("name.1")) {

            componentColumn = "name.1";

        } else if (originalPromiseFormat) {

            componentColumn = "name";

        } else {

            throw new InvalidDatasetException(
                    "Missing component identifier column. "
                            + "Expected 'component', 'name.1', "
                            + "or original PROMISE dataset format"
            );
        }


        // Validate all required software metrics
        List<String> missingFeatures =
                new ArrayList<>();

        for (String feature : REQUIRED_FEATURES) {

            if (!headers.contains(feature)) {

                missingFeatures.add(feature);
            }
        }

        if (!missingFeatures.isEmpty()) {

            throw new InvalidDatasetException(
                    "Missing required software metrics: "
                            + missingFeatures
            );
        }

        return componentColumn;
    }


    private void validateComponent(
            String componentName,
            Set<String> componentNames,
            long rowNumber
    ) {

        if (componentName.isBlank()) {

            throw new InvalidDatasetException(
                    "Empty component name at record "
                            + rowNumber
            );
        }

        if (componentName.length() > 500) {

            throw new InvalidDatasetException(
                    "Component name exceeds 500 characters "
                            + "at record " + rowNumber
            );
        }

        if (!componentNames.add(componentName)) {

            throw new InvalidDatasetException(
                    "Duplicate component identifier: "
                            + componentName
                            + " at record "
                            + rowNumber
            );
        }
    }

    private double readMetric(
            CSVRecord record,
            String feature
    ) {

        String value = record.get(feature);

        if (value == null || value.isBlank()) {

            throw new InvalidDatasetException(
                    "Missing value for metric '"
                            + feature
                            + "' at record "
                            + record.getRecordNumber()
            );
        }

        try {

            double number = Double.parseDouble(value);

            if (!Double.isFinite(number)) {

                throw new InvalidDatasetException(
                        "Non-finite value for metric '"
                                + feature
                                + "' at record "
                                + record.getRecordNumber()
                );
            }

            return number;

        } catch (NumberFormatException error) {

            throw new InvalidDatasetException(
                    "Invalid numerical value for metric '"
                            + feature
                            + "' at record "
                            + record.getRecordNumber()
                            + ": " + value
            );
        }
    }

    private SoftwareMetrics parseMetrics(
            CSVRecord record
    ) {

        return new SoftwareMetrics(

                readMetric(record, "wmc"),
                readMetric(record, "dit"),
                readMetric(record, "noc"),
                readMetric(record, "cbo"),
                readMetric(record, "rfc"),
                readMetric(record, "lcom"),
                readMetric(record, "ca"),
                readMetric(record, "ce"),
                readMetric(record, "npm"),
                readMetric(record, "lcom3"),
                readMetric(record, "loc"),
                readMetric(record, "dam"),
                readMetric(record, "moa"),
                readMetric(record, "mfa"),
                readMetric(record, "cam"),
                readMetric(record, "ic"),
                readMetric(record, "cbm"),
                readMetric(record, "amc"),
                readMetric(record, "max_cc"),
                readMetric(record, "avg_cc")
        );
    }

    private Integer parseActualLabel(
            CSVRecord record,
            Set<String> headers
    ) {

        Integer bugLabel = null;
        Integer defectiveLabel = null;

        if (headers.contains("bug")) {

            double bugCount = readMetric(record, "bug");

            if (bugCount < 0 ||
                    bugCount != Math.floor(bugCount)) {

                throw new InvalidDatasetException(
                        "Bug count must be a non-negative "
                                + "integer at record "
                                + record.getRecordNumber()
                );
            }

            bugLabel = bugCount > 0 ? 1 : 0;
        }

        if (headers.contains("defective")) {

            double label = readMetric(
                    record,
                    "defective"
            );

            if (label != 0 && label != 1) {

                throw new InvalidDatasetException(
                        "Defective label must be 0 or 1 "
                                + "at record "
                                + record.getRecordNumber()
                );
            }

            defectiveLabel = (int) label;
        }

        if (bugLabel != null &&
                defectiveLabel != null &&
                !bugLabel.equals(defectiveLabel)) {

            throw new InvalidDatasetException(
                    "Inconsistent defect labels at record "
                            + record.getRecordNumber()
            );
        }

        return defectiveLabel != null
                ? defectiveLabel
                : bugLabel;
    }

    public DatasetPreviewResponse preview(
            MultipartFile file
    ) {

        ParsedDataset dataset = parse(file);

        boolean labelsAvailable =
                dataset.hasActualLabels();

        Integer actualDefective = null;
        Integer actualNonDefective = null;

        if (labelsAvailable) {

            actualDefective = dataset.actualLabels()
                    .values()
                    .stream()
                    .mapToInt(Integer::intValue)
                    .sum();

            actualNonDefective =
                    dataset.components().size()
                            - actualDefective;
        }

        List<ComponentInput> sampleComponents =
                dataset.components()
                        .stream()
                        .limit(5)
                        .toList();

        return new DatasetPreviewResponse(

                dataset.fileName(),

                dataset.components().size(),

                REQUIRED_FEATURES.size(),

                labelsAvailable,

                actualDefective,

                actualNonDefective,

                REQUIRED_FEATURES,

                sampleComponents
        );
    }
}

