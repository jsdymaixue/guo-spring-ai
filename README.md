# AI辅助分析系统

This is an AI-assisted analysis system built with Spring AI framework, Spring Boot, and Vue3. The system can receive user-provided data or questions, process and analyze them through Spring AI components (such as vector storage, prompt engineering, model integration, etc.), and generate structured analysis results. It supports natural language interaction, can understand complex queries, provide data visualization suggestions, and is extensible to integrate different AI models and data sources.

## Core Features

### 1. AI-Powered Analysis
- **Natural Language Interaction**: Understand complex user queries and provide intelligent responses
- **Data Analysis**: Analyze structured and unstructured data
- **Contextual Analysis**: Process queries with additional context information
- **Vector Search**: Search for similar content using vector embeddings

### 2. Technical Architecture
- **Spring AI Core**: Provides the foundation for AI integration
- **OpenAI Integration**: Uses OpenAI models for natural language processing
- **Vector Storage**: Redis-based vector store for similarity search
- **RESTful API**: Provides endpoints for analysis and search
- **Vue3 Frontend**: Interactive user interface for data input and result visualization

### 3. API Endpoints
- **POST /api/analysis/analyze**: Basic data analysis
- **POST /api/analysis/analyze-with-context**: Analysis with additional context
- **POST /api/analysis/search**: Similar content search
- **GET /api/analysis/health**: Health check

### 4. Frontend Interface
- **Basic Analysis**: Input query and data for analysis
- **Context Analysis**: Input query with context information
- **Similarity Search**: Search for similar content
- **Result Visualization**: Display analysis results in a structured format

## Project Structure

```
spring-ai-demo/          # Backend Spring Boot project
├── src/main/java/com/example/springaidemo/
│   ├── Application.java             # Main application class
│   ├── controller/                  # API controllers
│   │   ├── AnalysisController.java  # AI analysis API
│   │   ├── AIController.java        # Kimi API integration
│   │   └── ResumeController.java     # Resume evaluation API
│   ├── config/                      # Configuration classes
│   │   ├── AiAnalysisConfig.java    # Spring AI configuration
│   │   ├── KimiApiConfig.java       # Kimi API configuration
│   │   └── WebConfig.java           # Web configuration (CORS)
│   ├── service/                     # Service layer
│   │   └── AiAnalysisService.java   # AI analysis service
│   ├── client/                      # API clients
│   └── resume/                      # Resume evaluation modules
├── src/main/resources/
│   └── application.properties       # Application configuration
└── pom.xml                          # Maven project configuration

spring-ai-frontend/      # Frontend Vue3 project
├── src/
│   ├── App.vue                      # Main application component
│   ├── components/                  # Components
│   │   ├── AiAnalysis.vue           # AI analysis component
│   │   └── ResumeEvaluator.vue      # Resume evaluation component
│   └── main.js                      # Application entry point
├── package.json                     # npm project configuration
└── vite.config.js                   # Vite configuration
```

## Technology Stack

### Backend
- JDK 17
- Spring Boot 3.2.0
- Spring AI 0.8.1
- OpenAI API
- Redis (vector storage)
- Maven 3.8+
- SpringDoc OpenAPI (API documentation)

### Frontend
- Vue 3
- Axios (HTTP requests)
- Vite (build tool)

## Getting Started

### 1. Configure OpenAI API Key

Edit the `application.properties` file in the backend project:

```properties
# OpenAI API Configuration
spring.ai.openai.api-key=YOUR_OPENAI_API_KEY
spring.ai.openai.chat.model=gpt-3.5-turbo

# Server Configuration
server.port=8080

# Redis Configuration
spring.redis.host=localhost
spring.redis.port=6379
```

Replace `YOUR_OPENAI_API_KEY` with your actual OpenAI API key.

### 2. Build and Run Backend

```bash
# Navigate to backend directory
cd spring-ai-demo

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`.

### 3. Build and Run Frontend

```bash
# Navigate to frontend directory
cd spring-ai-frontend

# Install dependencies
npm install

# Run the development server
npm run dev
```

The frontend will start on `http://localhost:5173`.

## Usage

1. **Basic Analysis**:
   - Enter your analysis query
   - Enter data in JSON format
   - Click "开始分析" to get results

2. **Context Analysis**:
   - Enter your analysis query
   - Enter context information (one item per line)
   - Click "开始分析" to get results with context

3. **Similarity Search**:
   - Enter your search query
   - Click "开始搜索" to find similar content

## API Documentation

Once the backend is running, you can access the API documentation at:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Error Handling

The system includes comprehensive error handling:
- **Input Validation**: Checks for required fields and valid formats
- **API Error Handling**: Catches and handles API errors
- **Network Error Handling**: Handles network connectivity issues
- **Error Response Format**: Consistent error response structure

## Deployment

1. **Backend**: Deploy the generated JAR file from `target` directory
2. **Frontend**: Build the production version with `npm run build` and serve the `dist` directory
3. **Redis**: Ensure Redis is running for vector storage functionality

## License

This project is open source and available under the MIT License.
