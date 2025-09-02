package com.example.helmcompare.controller;

import com.example.helmcompare.service.CompareService;
import com.example.helmcompare.service.CompareService.ComparisonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/helm")
@CrossOrigin(origins = "*")
public class HelmController {

    @Autowired
    private CompareService compareService;

    @PostMapping("/compare")
    public ResponseEntity<?> compareHelmValues(
            @RequestParam String repoUrl,
            @RequestParam(defaultValue = "main") String branch) {
        
        try {
            ComparisonResult result = compareService.compareEnvironments(repoUrl, branch);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to compare Helm values: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/export")
    public ResponseEntity<?> exportToCsv(
            @RequestParam String repoUrl,
            @RequestParam(defaultValue = "main") String branch) {
        
        try {
            ComparisonResult result = compareService.compareEnvironments(repoUrl, branch);
            String csvContent = generateCsv(result);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "helm-values-comparison.csv");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csvContent);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to export comparison: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "helm-compare-service");
        return ResponseEntity.ok(status);
    }

    private String generateCsv(ComparisonResult result) {
        StringBuilder csv = new StringBuilder();
        csv.append("Property,Dev,Preprod,Prod,Status\n");
        
        for (CompareService.PropertyComparison property : result.getProperties()) {
            csv.append("\"").append(property.getProperty()).append("\",");
            csv.append("\"").append(property.getDevValue() != null ? property.getDevValue() : "").append("\",");
            csv.append("\"").append(property.getPreprodValue() != null ? property.getPreprodValue() : "").append("\",");
            csv.append("\"").append(property.getProdValue() != null ? property.getProdValue() : "").append("\",");
            csv.append("\"").append(property.getStatus()).append("\"\n");
        }
        
        return csv.toString();
    }
}
