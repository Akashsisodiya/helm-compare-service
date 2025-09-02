package com.example.helmcompare.service;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class GitService {

    private static final String TEMP_DIR_PREFIX = "helm-compare-";

    public String cloneRepository(String repoUrl, String branch) throws GitAPIException, IOException {
        // Create a temporary directory for the repository
        String tempDirName = TEMP_DIR_PREFIX + UUID.randomUUID().toString();
        Path tempDir = Files.createTempDirectory(tempDirName);
        
        try {
            // Clone the repository
            Git git = Git.cloneRepository()
                    .setURI(repoUrl)
                    .setDirectory(tempDir.toFile())
                    .setBranch(branch)
                    .call();
            
            git.close();
            
            return tempDir.toString();
        } catch (GitAPIException e) {
            // Clean up on failure
            deleteDirectory(tempDir);
            throw e;
        }
    }

    public void deleteRepository(String repoPath) throws IOException {
        deleteDirectory(Paths.get(repoPath));
    }

    private void deleteDirectory(Path directory) throws IOException {
        if (Files.exists(directory)) {
            Files.walk(directory)
                    .sorted((a, b) -> b.compareTo(a)) // Delete files before directories
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            // Log error but continue cleanup
                            System.err.println("Failed to delete: " + path + " - " + e.getMessage());
                        }
                    });
        }
    }

    public String getValuesFilePath(String repoPath, String environment) {
        // Common paths for Helm values files
        String[] possiblePaths = {
            "values-" + environment + ".yaml",
            "values-" + environment + ".yml",
            environment + "/values.yaml",
            environment + "/values.yml",
            "environments/" + environment + "/values.yaml",
            "environments/" + environment + "/values.yml",
            "helm/values-" + environment + ".yaml",
            "helm/values-" + environment + ".yml"
        };

        for (String path : possiblePaths) {
            Path fullPath = Paths.get(repoPath, path);
            if (Files.exists(fullPath)) {
                return fullPath.toString();
            }
        }

        return null;
    }
}
