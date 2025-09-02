package com.example.helmcompare.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class CompareService {

    @Autowired
    private GitService gitService;

    @Autowired
    private HelmParserService helmParserService;

    public ComparisonResult compareEnvironments(String repoUrl, String branch) throws Exception {
        String repoPath = null;
        try {
            // Clone the repository
            repoPath = gitService.cloneRepository(repoUrl, branch);

            // Parse values files for each environment
            Map<String, Object> devValues = parseEnvironmentValues(repoPath, "dev");
            Map<String, Object> preprodValues = parseEnvironmentValues(repoPath, "preprod");
            Map<String, Object> prodValues = parseEnvironmentValues(repoPath, "prod");

            // Flatten the YAML structures
            Map<String, Object> devFlattened = helmParserService.flattenYaml(devValues);
            Map<String, Object> preprodFlattened = helmParserService.flattenYaml(preprodValues);
            Map<String, Object> prodFlattened = helmParserService.flattenYaml(prodValues);

            // Compare the environments
            return compareFlattenedValues(devFlattened, preprodFlattened, prodFlattened);

        } finally {
            // Clean up the cloned repository
            if (repoPath != null) {
                try {
                    gitService.deleteRepository(repoPath);
                } catch (IOException e) {
                    System.err.println("Failed to clean up repository: " + e.getMessage());
                }
            }
        }
    }

    private Map<String, Object> parseEnvironmentValues(String repoPath, String environment) {
        try {
            String valuesFilePath = gitService.getValuesFilePath(repoPath, environment);
            if (valuesFilePath != null) {
                return helmParserService.parseValuesFile(valuesFilePath);
            }
        } catch (IOException e) {
            System.err.println("Failed to parse values for " + environment + ": " + e.getMessage());
        }
        return new HashMap<>();
    }

    private ComparisonResult compareFlattenedValues(Map<String, Object> dev, Map<String, Object> preprod, Map<String, Object> prod) {
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(dev.keySet());
        allKeys.addAll(preprod.keySet());
        allKeys.addAll(prod.keySet());

        List<PropertyComparison> comparisons = new ArrayList<>();

        for (String key : allKeys) {
            String devValue = helmParserService.convertToString(dev.get(key));
            String preprodValue = helmParserService.convertToString(preprod.get(key));
            String prodValue = helmParserService.convertToString(prod.get(key));

            ComparisonStatus status = determineStatus(devValue, preprodValue, prodValue);
            comparisons.add(new PropertyComparison(key, devValue, preprodValue, prodValue, status));
        }

        // Sort by property name for consistent ordering
        comparisons.sort(Comparator.comparing(PropertyComparison::getProperty));

        return new ComparisonResult(comparisons);
    }

    private ComparisonStatus determineStatus(String devValue, String preprodValue, String prodValue) {
        boolean devExists = !devValue.isEmpty();
        boolean preprodExists = !preprodValue.isEmpty();
        boolean prodExists = !prodValue.isEmpty();

        // Check if any environment is missing this property
        if (!devExists || !preprodExists || !prodExists) {
            return ComparisonStatus.MISSING;
        }

        // Check if all values are the same
        if (devValue.equals(preprodValue) && preprodValue.equals(prodValue)) {
            return ComparisonStatus.SAME;
        }

        // Values are different
        return ComparisonStatus.DIFFERENT;
    }

    // Data classes for the comparison result
    public static class ComparisonResult {
        private final List<PropertyComparison> properties;

        public ComparisonResult(List<PropertyComparison> properties) {
            this.properties = properties;
        }

        public List<PropertyComparison> getProperties() {
            return properties;
        }
    }

    public static class PropertyComparison {
        private final String property;
        private final String devValue;
        private final String preprodValue;
        private final String prodValue;
        private final ComparisonStatus status;

        public PropertyComparison(String property, String devValue, String preprodValue, String prodValue, ComparisonStatus status) {
            this.property = property;
            this.devValue = devValue;
            this.preprodValue = preprodValue;
            this.prodValue = prodValue;
            this.status = status;
        }

        public String getProperty() { return property; }
        public String getDevValue() { return devValue; }
        public String getPreprodValue() { return preprodValue; }
        public String getProdValue() { return prodValue; }
        public ComparisonStatus getStatus() { return status; }
    }

    public enum ComparisonStatus {
        SAME,      // ✅ Same across all environments (green)
        DIFFERENT, // ⚠️ Different values across environments (red)
        MISSING    // ❌ Missing in some environments (yellow)
    }
}
