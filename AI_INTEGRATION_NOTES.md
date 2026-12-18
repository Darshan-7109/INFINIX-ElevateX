# ElevateX AI integration

The latest ElevateX-main project remains the base. The AI integration adds Gemini-backed
Career Mentor chat, performance insights, contextual preparation advice, and personalized
Career DAG generation.

## Configure Gemini

Set the API key as an environment variable before starting the application:

Linux/macOS:
```bash
export GEMINI_API_KEY="your_google_ai_studio_api_key"
```

Windows PowerShell:
```powershell
$env:GEMINI_API_KEY="your_google_ai_studio_api_key"
```

The default model order is configured in `src/main/resources/application.properties`:

1. `gemini-3.5-flash-lite` (primary)
2. `gemini-3.8-flash`
3. `gemini-3.1-flash-lite`
4. `gemini-3-flash-preview`

You can override the order with `GEMINI_MODELS`, using comma-separated model IDs.
Free-tier access and quota depend on the Google AI Studio project and may change.

## Career DAG

The existing `Roadmap`, `RoadmapNode`, and `RoadmapEdge` entities and roadmap APIs are reused.
A student enters a free-form target role. The backend gathers the authenticated student's
saved preparation data, asks Gemini for prerequisite-ordered nodes and dependency references,
validates dependencies against earlier node sequence numbers, and persists nodes and edges.
The existing frontend DAG renderer displays the saved roadmap. Node completion, roadmap
loading, switching and deletion continue to use the existing roadmap endpoints.

Personal Preparation Goals remain separate and retain their existing auto-sync behaviour.

## AI endpoints

- `POST /api/v1/ai-assistant/generate-path`
- `POST /api/v1/ai-assistant/chat`
- `GET /api/v1/ai-assistant/insights`

The Career DAG generation continues through the existing `POST /api/v1/roadmaps/generate`
endpoint, now backed by Gemini.

## Notes on verification

The JavaScript bundle was syntax-checked with Node. A Maven package build was attempted,
but the Maven wrapper could not download Maven in this environment, so a full Java build
could not be completed here. Please run `./mvnw clean test` in an environment with Maven
repository access before deployment.
