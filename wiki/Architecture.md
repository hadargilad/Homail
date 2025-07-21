
# 🏗️ Architecture

This document describes the overall architecture of the **Homail** system, including the backend, frontend, and Android app.

---

## 🧠 System Overview

Homail is a full-stack email client system inspired by Gmail, consisting of:

- 🌐 **Frontend (Web)** – React app with a modern, responsive UI
- 🖥️ **Backend** – Node.js + Express API with MongoDB for persistence
- 🤖 **Mobile App** – Android app built with MVVM architecture using Retrofit and Room

---

## 🧩 Backend Architecture

- 📦 **Framework:** Node.js with Express
- 🛢️ **Database:** MongoDB (via Mongoose ODM)
- 🔐 **Authentication:** JSON Web Tokens (JWT)
- 🧰 **Features:**
  - RESTful API endpoints
  - User authentication and profile management
  - Email management with labels and spam filtering
  - Dockerized for containerized deployment

### Folder Structure

```
/mvc_server
├── controllers/
├── models/
├── routes/
├── services/
├── utils/
└── app.js
```

---

## 🖥️ Frontend Architecture (React)

- ⚛️ **Framework:** React
- 🎨 **Styling:** Plain CSS (light/dark mode toggle supported)
- 🔄 **Communication:** Fetch API or Axios (depending on setup)
- 🗂️ **Structure:**

```
/client
├── components/
|   ├── AuthPage.jsx
│   ├── BulkLabelRemover.jsx
│   ├── BulkLabelSelector.jsx
│   ├── CustomAlert.jsx
│   ├── DraftModal.jsx
│   ├── LabelSideBar.jsx
│   ├── RecipientDiplay.jsx
│   ├── Inbox.jsx
│   ├── TopBar.jsx
│   ├── ComposeModal.jsx
│   └── UserSettingModal.jsx
├── pages/
│   ├── AuthPage.jsx
│   ├── InboxPage.jsx
│   └── NotFound.jsx
├── style/
├── App.jsx
└── index.js
```

---

## 🤖 Android App Architecture

- 📱 **Architecture Pattern:** MVVM
- 🔌 **Networking:** Retrofit
- 🗃️ **Persistence:** Room Database
- 🛠️ **ViewModel & Repository:** For separation of concerns

### Key Layers

```
/android-app
├── ui/               → Api calls manager
├── ui/               → Activities & Fragments
├── viewmodel/        → ViewModel classes
├── repository/       → Business logic & API/database coordination
├── model/            → Data classes (User, Email, Label)
├── network/          → Retrofit setup and service interfaces
└── db/               → Room database DAOs & entities
```

---

## 🔗 Communication Between Layers

- Web client and Android app communicate with the backend through HTTP requests to RESTful endpoints.
- All email data, user info, and labels are stored centrally in MongoDB and accessed via API.
- JWT tokens are passed via headers to authorize API requests securely.

---

## 📌 Summary

Homail's modular architecture ensures scalability, maintainability, and cross-platform functionality.
- Each component is loosely coupled and independently testable.
- The system supports both web and native clients sharing the same backend.

