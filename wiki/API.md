
# 📡 API Documentation

This document provides an overview of the available API endpoints in the Homail backend.

---

## 🧑‍💻 Authentication

### `POST /api/tokens` – Log In
- Request: `{ "email": "user@example.com", "password": "Secret123" }`
- Response: `{ "token": "..." }`

### `POST /api/tokens/logout` – Log Out
- Dummy endpoint to simulate logout (no token invalidation yet).

---

## 👤 Users

### `POST /api/users` – Register new user
- Includes profile picture upload and password validation.

### `GET /api/users/:id` – Get user info (auth required)`  
### `PATCH /api/users/:id` – Update user info  
### `DELETE /api/users/:id` – Delete user  
### `POST /api/users/:id/profile-pic` – Update profile picture  

---

## ✉️ Mails (Requires Auth)

### `GET /api/mails` – All messages (sent + received)  
### `GET /api/mails/search/:query` – Search emails  
### `GET /api/mails/label/:labelName` – Get mails under a specific label  
### `GET /api/mails/:id` – Get mail by ID  

### `POST /api/mails` – Send new mail  
### `PATCH /api/mails/:id` – Edit mail  
### `DELETE /api/mails/:id` – Delete mail  

### `POST /api/mails/:id/labels` – Add label to mail  
### `DELETE /api/mails/:id/labels` – Remove label from mail  

---

## 🏷️ Labels (Requires Auth)

### `GET /api/labels` – Get all labels  
### `POST /api/labels` – Create new label  
### `GET /api/labels/:id` – Get label by ID  
### `PATCH /api/labels/:id` – Update label name  
### `DELETE /api/labels/:id` – Delete label  

---

## 📝 Drafts (Requires Auth)

### `GET /api/drafts` – Get all drafts for logged-in user  
### `GET /api/drafts/:id` – Get draft by ID  
### `PUT /api/drafts/:id` – Update draft  
### `PUT /api/drafts/:id/send` – Send a draft  

---

## ⛔ Blacklist

### `POST /api/blacklist` – Add a blacklisted URL  
### `DELETE /api/blacklist/:id` – Remove a blacklisted entry  

---

## 🔐 Notes

- All `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` routes (except login and signup) require a valid JWT token via `Authorization: Bearer <token>` header.
