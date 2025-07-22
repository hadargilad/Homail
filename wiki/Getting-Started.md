
# 🐳 Docker Setup Guide

This section explains how to build, run, and stop the full Homail system using Docker and Docker Compose.

---

## 📦 Build & Run

To start the entire system (backend + client) from the project root, run:

```bash
docker-compose up --build
```

Once the build finishes, open your browser and go to:

🌐 [http://localhost:3000/](http://localhost:3000/)

---

## 🔑 Environment Configuration

To run the app with a custom secret key:

1. Open the `.env` file in the root directory.
2. Change the value of `JWT_SECRET` to your custom key.
3. Rebuild the app:

```bash
docker-compose up --build
```

Default `.env` values:

```env
JWT_SECRET=homail_secret
MONGO_URI=mongodb://mongo:27017/homail
```


## 🤖 Run the Android App (Locally)

To run the native **Homail Android app**, follow these steps:

1. 📂 **Open Android Studio**  
   Launch Android Studio and open the project located in the `android/` directory.

2. 🖥️ **Run an emulator**  
   Make sure an Android emulator is running.

3. 🌐 **server URL**  
   In `ApiClient.java`, base URL is set to connect to 10.0.2.2 local host

   ```java
   .baseUrl("http://10.0.2.2:3000/api/") // Use 10.0.2.2 to access localhost from Android emulator
   ```


4. ▶️ **Click "Run"**  
   Run the project using the green play button in Android Studio.

---
---

## 🛑 Shut Down

To stop and remove the running containers:

```bash
docker-compose down
```

---

## 🎥 Feature Demo Videos

You can also find usage examples in the videos below:

- 🧑‍💻 [Sign Up](https://streamable.com/7ele1l)  
- 🔐 [Log In](https://streamable.com/hn2dvp)  
- ✉️ [Send an Email](https://streamable.com/kqnwz6)  
- 🏷️ [Add a Label](https://streamable.com/4yz0el)  
- 🔍 [Search Emails](https://streamable.com/k3gbv6)  
- 🌓 [Light/Dark Mode](https://streamable.com/hw5wve)  
- ⚙️ [Edit Personal Details](https://streamable.com/r20qrm)

---


