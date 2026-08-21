# DocuQuery AI

A full-stack RAG (Retrieval Augmented Generation) application that lets users upload documents and ask questions about them in plain English.

The language model has never seen the uploaded file, so the application splits the document into chunks, stores them in MySQL, retrieves the chunks relevant to a question, and sends only those to the model along with the question.

## Tech Stack

**Backend** — Java 17, Spring Boot, Spring Data JPA, MySQL
**Frontend** — React (Vite)
**AI** — Groq API (Llama 3.1 8B Instant)
**PDF parsing** — Apache PDFBox

## Features

- Upload PDF, CSV, TXT, or JSON files
- Ask natural-language questions about an uploaded document
- Automatic chunking with overlap, and CSV-aware chunking that repeats the header row
- Deterministic arithmetic for CSV columns (sum, average, min, max) computed in Java rather than by the model
- Q&A history stored per document

## How It Works

**Upload flow**

1. `FileParserService` extracts text — PDFBox for PDFs, direct UTF-8 read for text formats
2. `ChunkingService` splits the text into 500-character chunks with 50-character overlap. CSV files are chunked 20 rows at a time with the header repeated on each chunk
3. The document metadata and all chunks are saved to MySQL

**Question flow**

1. The question is split into words; each word longer than two characters is searched against the stored chunks
2. Matching chunks are collected into a `LinkedHashSet` to remove duplicates while preserving order
3. The top 5 chunks are joined to form the context
4. For CSV documents, `CalculationService` computes column statistics in Java and appends them to the context
5. `GroqService` sends the context and question to Llama 3.1 and returns the answer
6. The question and answer are saved to `QAHistory`

## Design Decisions

**Keyword retrieval, not vector embeddings.** Chunks are retrieved using a SQL `LIKE` match on their content. This avoids the need for a vector database, at the cost of exact word matching — a question phrased with synonyms will not match. Embeddings with a vector store would be the natural next step.

**Arithmetic is computed in Java, not by the model.** Language models are unreliable at arithmetic over many rows. `CalculationService` computes sums, averages, minimums, and maximums from CSV data and passes those verified numbers into the context, and the prompt instructs the model to show its working so the user can check.

**Anti-hallucination prompt.** The model is instructed to answer only from the provided data and to state explicitly when the answer is not present.

## Setup

### Prerequisites

- Java 17 or later
- MySQL 8
- Node.js 18 or later
- A Groq API key from https://console.groq.com

### Database

```sql
CREATE DATABASE docuquery_db;
```

Tables are created automatically by Hibernate on first run (`spring.jpa.hibernate.ddl-auto=update`).

### Environment variables

```bash
export GROQ_API_KEY=your_key_here
export DB_USER=your_mysql_username
export DB_PASSWORD=your_mysql_password
```

### Run the backend

```bash
cd docuquery-api
./mvnw spring-boot:run
```

Runs on `http://localhost:8080`.

### Run the frontend

```bash
cd docuquery-ai-frontend
npm install
npm run dev
```

Runs on `http://localhost:5173`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/documents/upload` | Upload and process a file (multipart form field: `file`) |
| POST | `/api/documents/ask` | Ask a question about a document |
| GET | `/api/documents/all` | List all uploaded documents |
| GET | `/api/documents/history/{documentId}` | Q&A history for a document |

**Ask request body**

```json
{
  "documentId": 1,
  "question": "What was the total revenue?"
}
```

## Project Structure

```
docuquery-api/
  src/main/java/com/docuquery/
    controller/    DocumentController — REST endpoints
    service/       FileParserService, ChunkingService, DocumentService,
                   CalculationService, GroqService
    repository/    Spring Data JPA repositories
    entity/        Document, Chunk, QAHistory, User
    dto/           Request and response objects

docuquery-ai-frontend/
  src/
    components/    FileUpload, DocumentList, ChatWindow
```

## Known Limitations

- Retrieval is keyword-based, so synonyms and paraphrased questions may not match
- The `keywords` column is populated but not currently used by the search query
- Fixed-size chunking can split sentences mid-way
- No authentication; the `User` entity exists but is not wired into the request flow
- `GroqService` catches broad exceptions and returns the error as a normal response string

## Possible Improvements

- Replace keyword search with vector embeddings and similarity search
- Split chunks on sentence boundaries rather than fixed character counts
- Add a custom exception type and proper HTTP error responses
- Add authentication and per-user document isolation
