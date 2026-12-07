# PulseDesk – Comment to Ticket app

A Spring Boot app where users leave comments and a Hugging Face AI model decides if a comment should become a support ticket. If yes, it creates a ticket with a title, category, priority and summary.

**Live demo:** https://pulsedesk-x2ne.onrender.com

(hosted on Render's free tier, so the first request after inactivity may take about a minute)

<img width="1088" height="1120" alt="image" src="https://github.com/user-attachments/assets/553b7f8d-6059-4d20-912b-ad54e7f72e89" />

## Tech stack

- Java 25, Spring Boot 4
- Spring Data JPA + H2 (in-memory database)
- Hugging Face API (`meta-llama/Llama-3.1-8B-Instruct`)
- HTML, CSS, JavaScript for the UI
- Docker, Render (deployment)

## How it works

1. A user submits a comment.
2. The comment is saved to the database.
3. The comment text is sent to the Hugging Face model.
4. The model answers in JSON if it is a ticket, and if yes, it generates title, category, priority and summary.
5. If it is a ticket, the ticket is saved and linked to the comment.
6. If the AI request fails, the comment is still saved, because it's stored before calling the AI.

## Project structure

```
controller  – REST endpoints
service     – logic (save comment, call AI, create ticket)
repository  – database access
model       – Comment and Ticket classes
dto         – AiResult (AI answer)
client      – Hugging Face API calls
```

## Running locally

You need Java 25 and a Hugging Face token (with Inference Providers access).

```bash
git clone https://github.com/dziugasvas/ticket-system.git
cd ticket-system
export HF_TOKEN=your_token
./mvnw spring-boot:run
```

Then open: http://localhost:8080

## Deployment

The app is deployed on Render using Docker.

- `HF_TOKEN` is set as an environment variable in Render, so it's not stored in the code.
- Every push to `main` deploys a new version automatically.

## Running tests

```
./mvnw test
```

The tests check that a ticket is returned by ID, that a missing ticket returns 404 and that empty comments are rejected.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/comments` | Submit a comment |
| GET | `/comments` | Get all comments |
| GET | `/tickets` | Get all tickets |
| GET | `/tickets/{ticketId}` | Get one ticket (404 if not found) |

Example:

```bash
curl -X POST http://localhost:8080/comments \
  -H "Content-Type: application/json" \
  -d '{"text": "The app crashes every time I log in"}'
```

## Hugging Face model

The suggested models (flan-t5-base, Mistral-7B-Instruct, falcon-7b-instruct) are no longer supported by Hugging Face Inference Providers, so I used Llama-3.1-8B-Instruct. It's fast and cheap.

The AI model temperature is 0.1, so the answers are more consistent and the JSON doesn't break.

## Limitations

- One comment creates at most one ticket.
- The AI is not always 100% correct.
- Data is lost when the app restarts.
