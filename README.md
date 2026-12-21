# Career Policy Copilot

A Spring Boot (Java 22) REST API that accepts a PDF resume, extracts text, and performs AI-based analysis with structured error handling.

## Features
- PDF Resume Analysis (POST /api/resume/analyze)
- Validation & Error Handling (400 Bad Request, 415 Unsupported Media Type)

## Tech Stack
- Java 22 & Spring Boot 3.4.1
- Maven
- Apache PDFBox
- Global Exception Handling (@RestControllerAdvice)
