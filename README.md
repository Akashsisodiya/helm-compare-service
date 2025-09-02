# Helm Values Comparison Service

A Spring Boot 3.1.3 application that compares Helm `values.yaml` files across different environments (dev, preprod, prod) and provides a web interface to visualize the differences.

## Features

- 🔍 **Git Repository Integration**: Clone and analyze Helm charts from any Git repository
- 📊 **Environment Comparison**: Compare values across dev, preprod, and prod environments
- 🎨 **Visual Interface**: Color-coded table showing differences (green=same, red=different, yellow=missing)
- 📈 **Statistics**: Summary of comparison results
- 📄 **CSV Export**: Export comparison results to CSV format
- 🚀 **REST API**: Programmatic access to comparison functionality

## Tech Stack

- **Java 17**
- **Spring Boot 3.1.3**
- **JGit** for Git operations
- **SnakeYAML** for YAML parsing
- **HTML/CSS/JavaScript** for the web interface

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone or navigate to the project directory:**
   ```bash
   cd helm-compare-service
   ```

2. **Build and run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the web interface:**
   Open your browser and navigate to: `http://localhost:8080/index.html`

### Using the Web Interface

1. **Enter Repository Details:**
   - Repository URL: The Git URL of your Helm chart repository
   - Branch: The branch to analyze (defaults to "main")

2. **Click "Compare Helm Values"** to start the analysis

3. **View Results:**
   - The table shows all properties found across environments
   - Color coding indicates the status of each property:
     - 🟢 **Green**: Same value across all environments
     - 🔴 **Red**: Different values across environments  
     - 🟡 **Yellow**: Missing in some environments

4. **Export Results:**
   - Click "Export to CSV" to download the comparison results

## API Endpoints

### POST /helm/compare
Compare Helm values across environments.

**Parameters:**
- `repoUrl` (required): Git repository URL
- `branch` (optional): Branch name (defaults to "main")

**Example:**
```bash
curl -X POST "http://localhost:8080/helm/compare?repoUrl=https://github.com/bitnami/charts.git&branch=main"
```

**Response:**
```json
{
  "properties": [
    {
      "property": "image.repository",
      "devValue": "nginx",
      "preprodValue": "nginx",
      "prodValue": "nginx",
      "status": "SAME"
    },
    {
      "property": "image.tag",
      "devValue": "latest",
      "preprodValue": "1.21",
      "prodValue": "1.20",
      "status": "DIFFERENT"
    }
  ]
}
```

### GET /helm/health
Health check endpoint.

## Supported File Patterns

The service automatically detects Helm values files using these patterns:

- `values-{environment}.yaml`
- `values-{environment}.yml`
- `{environment}/values.yaml`
- `{environment}/values.yml`
- `environments/{environment}/values.yaml`
- `environments/{environment}/values.yml`
- `helm/values-{environment}.yaml`
- `helm/values-{environment}.yml`

## Project Structure

```
helm-compare-service/
├── src/main/java/com/example/helmcompare/
│   ├── HelmCompareApplication.java          # Main Spring Boot application
│   ├── controller/
│   │   └── HelmController.java             # REST API endpoints
│   └── service/
│       ├── GitService.java                 # Git repository operations
│       ├── HelmParserService.java          # YAML parsing and flattening
│       └── CompareService.java             # Environment comparison logic
├── src/main/resources/
│   ├── static/
│   │   └── index.html                      # Web interface
│   └── application.yml                     # Application configuration
└── pom.xml                                 # Maven dependencies
```

## Configuration

The application can be configured via `application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: helm-compare-service

logging:
  level:
    com.example.helmcompare: INFO
```

## Development

### Building from Source

```bash
mvn clean compile
```

### Running Tests

```bash
mvn test
```

### Creating a JAR

```bash
mvn clean package
java -jar target/helm-compare-service-1.0.0.jar
```

## Troubleshooting

### Common Issues

1. **Repository Access**: Ensure the Git repository is publicly accessible or you have proper authentication configured.

2. **File Not Found**: The service looks for common Helm values file patterns. Ensure your repository follows standard Helm chart structure.

3. **Memory Issues**: For large repositories, you may need to increase JVM memory:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx2g"
   ```

### Logs

Check the application logs for detailed error information. The service logs Git operations and YAML parsing activities.

## License

This project is open source and available under the MIT License.
