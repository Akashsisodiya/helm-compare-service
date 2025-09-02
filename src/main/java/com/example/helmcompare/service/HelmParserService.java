package com.example.helmcompare.service;

import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
public class HelmParserService {

    private final Yaml yaml = new Yaml();

    public Map<String, Object> parseValuesFile(String filePath) throws IOException {
        if (filePath == null) {
            return new HashMap<>();
        }

        try (InputStream inputStream = new FileInputStream(filePath)) {
            Map<String, Object> data = yaml.load(inputStream);
            return data != null ? data : new HashMap<>();
        }
    }

    public Map<String, Object> flattenYaml(Map<String, Object> yamlData) {
        Map<String, Object> flattened = new HashMap<>();
        flattenYamlRecursive("", yamlData, flattened);
        return flattened;
    }

    private void flattenYamlRecursive(String prefix, Map<String, Object> data, Map<String, Object> flattened) {
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                flattenYamlRecursive(key, nestedMap, flattened);
            } else {
                flattened.put(key, value);
            }
        }
    }

    public String convertToString(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}
