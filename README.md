# AI Code Review Assistant

An intelligent AI-powered code review bot for GitHub pull requests built with Spring Boot 3 and Java 21. This application automatically analyzes pull request changes using OpenAI's GPT-4 model and provides comprehensive, actionable feedback as GitHub comments.

## 🎯 Overview

The AI Code Review Assistant streamlines the code review process by providing instant, intelligent feedback on pull requests. It analyzes code changes, identifies potential issues, suggests improvements, and ensures adherence to best practices - all automatically triggered by GitHub webhook events.

## ✨ Features

- 🤖 **Intelligent Code Analysis**: Leverages GPT-4 to provide expert-level code reviews
- 🔒 **Enterprise Security**: HMAC-SHA256 webhook signature validation and secure token handling
- 📝 **Comprehensive Reviews**: Generates PR summaries, detailed code analysis, and actionable suggestions
- 🎯 **Multi-Dimensional Analysis**: Covers code quality, security, performance, maintainability, and testing
- 🚀 **Modern Architecture**: Built with Spring Boot 3.2.0, Java 21, and Spring AI framework
- ⚡ **High Performance**: Asynchronous processing with configurable thread pools
- 🔧 **Flexible Configuration**: Environment-based configuration with sensible defaults
- 📊 **Production Ready**: Built-in health checks, metrics, and structured logging
- 🧪 **Quality Assured**: Comprehensive test suite with custom test implementations
- 🔄 **CI/CD Integration**: Complete GitHub Actions workflow for automated testing and deployment

## 🛠 Tech Stack

- **Backend Framework**: Spring Boot 3.2.0 with Java 21
- **AI Integration**: Spring AI 0.8.1 with OpenAI GPT-4
- **HTTP Client**: OkHttp 4.x for robust GitHub API interactions
- **JSON Processing**: Jackson for webhook payload parsing
- **Security**: HMAC-SHA256 signature validation
- **Testing**: JUnit 5 with custom test implementations (Mockito-free)
- **Build & Dependency Management**: Maven 3.6+
- **Monitoring**: Spring Boot Actuator with health checks and metrics
- **Logging**: Structured logging with file and console output
- **CI/CD**: GitHub Actions with automated testing and deployment

## Project Structure

```
com.example.aicodeassistant
├── controller
│   └── WebhookController.java          # GitHub webhook endpoint
├── service
│   ├── PRAnalysisService.java          # Main orchestration service
│   ├── AIReviewService.java            # AI integration service
│   ├── CommentFormatterService.java    # Markdown comment formatting
│   └── GitHubClientService.java        # GitHub API client
├── model
│   ├── GitHubWebhookEvent.java         # GitHub webhook event models
│   ├── PullRequestFile.java            # Pull request file model
│   └── AIReviewResult.java             # AI review result model
├── config
│   ├── GitHubConfig.java               # GitHub configuration
│   └── SpringAIConfig.java             # Spring AI configuration
└── AiCodeReviewAssistantApplication.java
```

## Quick Start

### Prerequisites

- **Java 21** or higher (OpenJDK or Oracle JDK)
- **Maven 3.6+** for dependency management and building
- **GitHub Personal Access Token** with `repo` scope ([Create one here](https://github.com/settings/tokens))
- **OpenAI API Key** with GPT-4 access ([Get one here](https://platform.openai.com/api-keys))
- **Git** for version control
- **Internet connection** for API calls to GitHub and OpenAI

### Local Development Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/ai-code-review-assistant.git
   cd ai-code-review-assistant
   ```

2. **Set up environment variables**:
   ```bash
   cp .env.example .env
   # Edit .env with your actual values
   ```

3. **Source environment variables**:
   ```bash
   source .env
   ```

4. **Build and run the application**:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Verify the application is running**:
   ```bash
   curl http://localhost:8080/webhook/health
   ```

### GitHub Webhook Configuration

1. Go to your GitHub repository settings
2. Navigate to **Webhooks** → **Add webhook**
3. Configure the webhook:
   - **Payload URL**: `http://your-server:8080/webhook/github`
   - **Content type**: `application/json`
   - **Secret**: Use the same value as `GITHUB_WEBHOOK_SECRET`
   - **Events**: Select "Pull requests"
   - **Active**: ✅ Checked

## Configuration

### Environment Variables

| Variable | Description | Required | Default | Example |
|----------|-------------|----------|---------|----------|
| `GITHUB_TOKEN` | GitHub Personal Access Token with `repo` scope | ✅ | - | `ghp_xxxxxxxxxxxxxxxxxxxx` |
| `GITHUB_WEBHOOK_SECRET` | Secret for webhook signature validation | ✅ | - | `your_secure_random_string` |
| `OPENAI_API_KEY` | OpenAI API key for GPT-4 access | ✅ | - | `sk-xxxxxxxxxxxxxxxxxxxx` |
| `SERVER_PORT` | Application server port | ❌ | `8080` | `8080` |
| `SPRING_PROFILES_ACTIVE` | Spring profile for environment-specific config | ❌ | - | `development` |
| `LOGGING_LEVEL_ROOT` | Root logging level | ❌ | `INFO` | `INFO` |
| `LOGGING_LEVEL_COM_EXAMPLE_AICODEASSISTANT` | Application logging level | ❌ | `DEBUG` | `DEBUG` |

### Application Configuration

The application is configured through `application.yml` with the following key settings:

```yaml
server:
  port: 8080

spring:
  application:
    name: ai-code-review-assistant
  
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4              # Uses GPT-4 for high-quality reviews
          temperature: 0.3          # Low temperature for consistent, focused output
          max-tokens: 2000          # Sufficient tokens for detailed reviews
  
  task:
    execution:
      pool:
        core-size: 2              # Core thread pool size
        max-size: 5               # Maximum thread pool size
        queue-capacity: 100       # Task queue capacity

github:
  token: ${GITHUB_TOKEN}
  webhookSecret: ${GITHUB_WEBHOOK_SECRET}

logging:
  level:
    com.example.aicodeassistant: INFO
    org.springframework.ai: DEBUG
  file:
    name: logs/ai-code-review-assistant.log

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

## 📡 API Documentation

### Webhook Endpoints

#### GitHub Webhook Handler
**POST** `/webhook/github`

Receives and processes GitHub webhook events for pull requests.

**Headers:**
- `Content-Type: application/json`
- `X-Hub-Signature-256: sha256=<signature>` (required for validation)
- `X-GitHub-Event: pull_request`

**Supported Events:**
- `pull_request.opened` - New PR created
- `pull_request.reopened` - PR reopened
- `pull_request.synchronize` - PR updated with new commits

**Example Payload:**
```json
{
  "action": "opened",
  "number": 123,
  "pull_request": {
    "id": 456789,
    "title": "Add new feature",
    "body": "This PR adds a new feature...",
    "head": {
      "sha": "abc123",
      "ref": "feature-branch"
    },
    "base": {
      "sha": "def456",
      "ref": "main"
    }
  },
  "repository": {
    "full_name": "owner/repo",
    "clone_url": "https://github.com/owner/repo.git"
  }
}
```

**Responses:**
- `200 OK` - Event processed successfully
- `200 OK` - Event ignored (unsupported action/event)
- `401 Unauthorized` - Invalid webhook signature
- `500 Internal Server Error` - Processing error

#### Health Check
**GET** `/webhook/health`

Simple health check endpoint for load balancers and monitoring.

**Response:**
```json
"Webhook endpoint is healthy"
```

### Management Endpoints (Spring Boot Actuator)

#### Application Health
**GET** `/actuator/health`

Detailed application health status including component health.

**Response:**
```json
{
  "status": "UP",
  "components": {
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 499963174912,
        "free": 91943821312,
        "threshold": 10485760,
        "exists": true
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

#### Application Information
**GET** `/actuator/info`

Application build and version information.

#### Application Metrics
**GET** `/actuator/metrics`

Available metrics endpoints.

**GET** `/actuator/metrics/{metric-name}`

Specific metric details (e.g., `/actuator/metrics/jvm.memory.used`).

### Example Integration

#### Setting up GitHub Webhook

1. **Repository Settings** → **Webhooks** → **Add webhook**
2. **Configuration:**
   ```
   Payload URL: https://your-domain.com/webhook/github
   Content type: application/json
   Secret: your-webhook-secret
   Events: Pull requests
   Active: ✓
   ```

#### Testing Webhook Locally

```bash
# Using ngrok for local testing
ngrok http 8080

# Use the ngrok URL in GitHub webhook settings
# Example: https://abc123.ngrok.io/webhook/github
```

#### Webhook Signature Validation

The application validates webhook signatures using HMAC-SHA256:

```java
// Signature validation process
String payload = "webhook payload";
String secret = "your-webhook-secret";
String signature = "sha256=" + hmacSha256(payload, secret);

// GitHub sends this in X-Hub-Signature-256 header
```

## AI Review Process

1. **Webhook Reception**: Receives GitHub pull request events (opened, reopened, synchronize)
2. **Signature Validation**: Validates webhook signature for security
3. **File Analysis**: Fetches changed files and diffs from GitHub API
4. **AI Processing**: Sends code changes to OpenAI for analysis using custom prompts
5. **Comment Generation**: Formats AI response into structured Markdown comments
6. **GitHub Integration**: Posts review comments back to the pull request

## 🧠 AI Prompt Engineering

The application uses sophisticated prompt templates located in `src/main/resources/prompts/` to ensure high-quality, consistent reviews:

### Summary Generation (`summarize-changes.txt`)
- Analyzes PR title, description, and file changes
- Generates concise 2-4 sentence summaries
- Highlights main changes and architectural decisions
- Focuses on "what" and "why" rather than implementation details

### Code Review (`review-code.txt`)
Comprehensive analysis covering:
- **Code Quality & Best Practices**: Structure, naming, design patterns
- **Security Considerations**: Input validation, authentication, vulnerabilities
- **Performance & Efficiency**: Algorithm complexity, resource usage, caching
- **Error Handling & Reliability**: Exception handling, logging, edge cases
- **Testing & Documentation**: Coverage, completeness, API docs
- **Maintainability**: Complexity, dependencies, configuration

Both templates use dynamic placeholders for PR metadata and provide structured, actionable feedback.

## 🧪 Testing

The project includes a comprehensive test suite with custom implementations to avoid Mockito compatibility issues with Java 21:

```bash
# Run all tests
mvn test

# Run tests with detailed output
mvn test -X

# Run specific test class
mvn test -Dtest=WebhookControllerTest

# Clean build with tests
mvn clean test
```

### Test Coverage
- **WebhookControllerTest**: Complete webhook endpoint testing with custom `TestPRAnalysisService`
- **Integration Tests**: End-to-end webhook processing
- **Security Tests**: Signature validation and error handling
- **Configuration Tests**: Environment variable and Spring configuration validation

### Testing Strategy
- **No Mockito Dependencies**: Uses custom test implementations for better Java 21 compatibility
- **Real Object Testing**: Tests with actual service instances where possible
- **Reflection-Based Setup**: Uses `ReflectionTestUtils` for private field injection
- **Comprehensive Scenarios**: Covers success paths, error conditions, and edge cases

## Deployment

### Using GitHub Actions

The project includes a comprehensive GitHub Actions workflow (`.github/workflows/deploy.yml`) that provides:

#### Automated Testing
- **Multi-branch Testing**: Runs on `main`, `develop` branches and all PRs
- **Java 21 Setup**: Uses Temurin JDK distribution
- **Maven Caching**: Optimized dependency caching for faster builds
- **Test Reporting**: Automated test result reporting with `dorny/test-reporter`
- **Artifact Upload**: Test results and reports uploaded for analysis

#### Build & Deployment
- **Clean Builds**: Full Maven clean and package process
- **Dependency Verification**: Ensures all dependencies are available
- **JAR Packaging**: Creates deployable JAR artifacts
- **Multi-environment Support**: Configurable for different deployment targets

#### Quality Assurance
- **Automated Testing**: Full test suite execution on every change
- **Build Verification**: Ensures application builds successfully
- **Dependency Security**: Maven dependency vulnerability scanning

### Manual Deployment

1. **Build the application**:
   ```bash
   mvn clean package
   ```

2. **Deploy the JAR file**:
   ```bash
   java -jar target/ai-code-review-assistant-1.0.0.jar
   ```

3. **Using Docker** (recommended for production):
   ```dockerfile
   # Multi-stage build for optimized image size
   FROM openjdk:21-jdk-slim as builder
   WORKDIR /app
   COPY pom.xml .
   COPY src ./src
   RUN apt-get update && apt-get install -y maven
   RUN mvn clean package -DskipTests
   
   # Runtime image
   FROM openjdk:21-jre-slim
   WORKDIR /app
   COPY --from=builder /app/target/ai-code-review-assistant-1.0.0.jar app.jar
   
   # Create non-root user for security
   RUN groupadd -r appuser && useradd -r -g appuser appuser
   RUN chown -R appuser:appuser /app
   USER appuser
   
   EXPOSE 8080
   HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
     CMD curl -f http://localhost:8080/webhook/health || exit 1
   
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```
   
   Build and run:
   ```bash
   docker build -t ai-code-review-assistant .
   docker run -p 8080:8080 --env-file .env ai-code-review-assistant
   ```

## 🔒 Security Considerations

### Implemented Security Measures
- ✅ **Webhook Signature Validation**: HMAC-SHA256 signature verification for all GitHub webhooks
- ✅ **Environment-Based Secrets**: All sensitive data configured via environment variables
- ✅ **Input Validation**: Comprehensive payload validation and sanitization
- ✅ **Secure HTTP Client**: TLS-enabled OkHttp client with proper certificate validation
- ✅ **No Hardcoded Secrets**: Zero secrets committed to version control
- ✅ **Principle of Least Privilege**: GitHub token requires only `repo` scope
- ✅ **Error Handling**: Secure error responses without information leakage
- ✅ **Dependency Security**: Regular dependency updates and vulnerability scanning

### Security Best Practices
- 🔐 **Token Rotation**: Regularly rotate GitHub and OpenAI API keys
- 🛡️ **Network Security**: Deploy behind reverse proxy with rate limiting
- 📝 **Audit Logging**: Monitor webhook events and API usage
- 🔍 **Vulnerability Scanning**: Regular security assessments of dependencies
- 🚫 **Access Control**: Restrict webhook endpoint access to GitHub IPs when possible

## 📊 Monitoring and Observability

### Logging
- **File Logging**: Structured logs written to `logs/ai-code-review-assistant.log`
- **Console Logging**: Real-time console output for development
- **Log Levels**: Configurable logging levels per package
- **Structured Format**: Timestamp, thread, level, logger, and message
- **Rotation**: Automatic log file rotation and archival

### Health Monitoring
- **Health Endpoint**: `/actuator/health` - Application health status
- **Detailed Health**: Shows component-specific health when authorized
- **Custom Health Indicators**: GitHub API connectivity, OpenAI API status

### Metrics and Monitoring
- **Application Metrics**: `/actuator/metrics` - JVM, HTTP, and custom metrics
- **Info Endpoint**: `/actuator/info` - Application build and version information
- **Performance Metrics**: Request duration, success rates, error counts
- **Business Metrics**: PR analysis counts, AI response times, webhook events

### Operational Insights
- **Request Tracing**: Correlation IDs for request tracking
- **Error Tracking**: Detailed error logging with stack traces
- **Performance Monitoring**: Response times and throughput metrics
- **Resource Usage**: Memory, CPU, and thread pool utilization

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a pull request

## 🔧 Troubleshooting

### Common Issues

#### 1. **Webhook Signature Validation Fails**
**Symptoms**: HTTP 401 responses, "Invalid signature" errors
**Solutions**:
- Ensure `GITHUB_WEBHOOK_SECRET` exactly matches the secret configured in GitHub webhook settings
- Verify the webhook is sending the `X-Hub-Signature-256` header
- Check for trailing spaces or special characters in the secret
- Confirm webhook content type is set to `application/json`

#### 2. **AI Review Generation Fails**
**Symptoms**: No comments posted, "AI processing failed" errors
**Solutions**:
- Verify `OPENAI_API_KEY` is valid and active
- Check OpenAI account has sufficient credits/quota
- Monitor OpenAI API rate limits (RPM/TPM)
- Review application logs for detailed error messages
- Ensure GPT-4 access is enabled on your OpenAI account

#### 3. **GitHub API Errors**
**Symptoms**: "Forbidden" errors, failed to fetch PR data
**Solutions**:
- Ensure `GITHUB_TOKEN` has `repo` scope permissions
- Check GitHub API rate limits (5000 requests/hour for authenticated requests)
- Verify token has access to the target repository
- Confirm repository is not private without proper access

#### 4. **Application Startup Issues**
**Symptoms**: Application fails to start, port binding errors
**Solutions**:
- Check if port 8080 is already in use: `lsof -i :8080`
- Verify Java 21 is installed: `java -version`
- Ensure all required environment variables are set
- Check application logs for detailed startup errors

#### 5. **Performance Issues**
**Symptoms**: Slow response times, timeouts
**Solutions**:
- Monitor thread pool utilization in `/actuator/metrics`
- Increase thread pool size in `application.yml`
- Check OpenAI API response times
- Monitor memory usage and garbage collection

### Debug Mode

Enable comprehensive debug logging:

```bash
# Environment variable approach
export LOGGING_LEVEL_COM_EXAMPLE_AICODEASSISTANT=DEBUG
export LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_AI=DEBUG

# Or via application properties
java -jar app.jar --logging.level.com.example.aicodeassistant=DEBUG
```

### Health Check Commands

```bash
# Check application health
curl -f http://localhost:8080/webhook/health

# Check detailed health with authentication
curl -f http://localhost:8080/actuator/health

# Check application metrics
curl -f http://localhost:8080/actuator/metrics

# Test webhook endpoint (without signature)
curl -X POST http://localhost:8080/webhook/github \
  -H "Content-Type: application/json" \
  -d '{"action":"opened","pull_request":{}}'
```

## 🚀 Performance Optimization

### Configuration Tuning

```yaml
# High-throughput configuration
spring:
  task:
    execution:
      pool:
        core-size: 5              # Increase for high PR volume
        max-size: 20              # Scale based on server capacity
        queue-capacity: 500       # Buffer for peak loads
  
  ai:
    openai:
      chat:
        options:
          max-tokens: 1500        # Reduce for faster responses
          temperature: 0.2        # Lower for more consistent output
```

### Monitoring Performance

```bash
# Monitor key metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used
curl http://localhost:8080/actuator/metrics/http.server.requests
curl http://localhost:8080/actuator/metrics/executor.active
```

### Scaling Considerations

- **Horizontal Scaling**: Deploy multiple instances behind a load balancer
- **Database**: Consider adding Redis for caching if processing high volumes
- **Rate Limiting**: Implement rate limiting for webhook endpoints
- **Async Processing**: Large PRs are processed asynchronously by default

## 🌐 Production Deployment

### Cloud Deployment Options

#### AWS Elastic Beanstalk
```bash
# Create deployment package
mvn clean package
zip -r ai-code-review-assistant.zip target/ai-code-review-assistant-1.0.0.jar .ebextensions/

# Deploy via EB CLI
eb init
eb create production
eb deploy
```

#### Google Cloud Run
```bash
# Build and deploy
gcloud builds submit --tag gcr.io/PROJECT-ID/ai-code-review-assistant
gcloud run deploy --image gcr.io/PROJECT-ID/ai-code-review-assistant --platform managed
```

#### Azure Container Instances
```bash
# Build and push to ACR
az acr build --registry myregistry --image ai-code-review-assistant .
az container create --resource-group myRG --name ai-code-review-assistant \
  --image myregistry.azurecr.io/ai-code-review-assistant:latest
```

### Environment-Specific Configurations

#### Production (`application-production.yml`)
```yaml
logging:
  level:
    com.example.aicodeassistant: INFO
    org.springframework.ai: WARN
  file:
    name: /var/log/ai-code-review-assistant/app.log

management:
  endpoints:
    web:
      exposure:
        include: health,info
      base-path: /internal
```

#### Development (`application-development.yml`)
```yaml
logging:
  level:
    com.example.aicodeassistant: DEBUG
    org.springframework.ai: DEBUG

spring:
  ai:
    openai:
      chat:
        options:
          model: gpt-3.5-turbo    # Use cheaper model for development
```

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

If you encounter any issues or have questions:

1. **First Steps**:
   - Check the [troubleshooting section](#-troubleshooting)
   - Review application logs in `logs/ai-code-review-assistant.log`
   - Verify all environment variables are correctly set

2. **Getting Help**:
   - 📖 Review this comprehensive README
   - 🐛 Open an issue on GitHub with:
     - Detailed error description
     - Relevant log excerpts
     - Environment details (Java version, OS, etc.)
     - Steps to reproduce

3. **Community**:
   - 💬 Join discussions in GitHub Issues
   - 🤝 Contribute improvements via Pull Requests
   - ⭐ Star the repository if you find it useful

## 🙏 Acknowledgments

- **Spring Team** for the excellent Spring Boot and Spring AI frameworks
- **OpenAI** for providing powerful GPT models
- **GitHub** for comprehensive webhook and API support
- **Contributors** who help improve this project

---

**Made with ❤️ using Spring Boot 3, Java 21, and OpenAI GPT-4**

*Streamlining code reviews with the power of AI* 🚀