# Facetime Signaling Server

WebSocket server for Facetime mod video calling system.

## Run Locally

```bash
npm install
npm start
```

Server runs on port 8080 (or PORT environment variable).

## Deploy

This server is designed to run on Railway, Render, Fly.io, or any Node.js hosting platform.

Environment variables:
- `PORT` - Server port (automatically set by most hosts)
- `HOST` - Bind address (defaults to 0.0.0.0)
