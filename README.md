# Gmail Project
# Homail

## Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Usage](#usage)
- [Screenshots](#screenshots)
- [Build and Run](#build-and-run)
- [Environment Configuration](#environment-configuration)

## Overview

Homail is a web-based email client that offers a simple and intuitive user experience similar to Gmail. The application enables users to send, receive, organize, and manage emails efficiently through a clean interface.

## Features

| Feature                | Description                                          |
|------------------------|------------------------------------------------------|
| **Inbox Management**   | View, read, and organize emails effortlessly.        |
| **Compose Emails**     | Rich-text editor for drafting and sending messages.  |
| **Labels & Folders**   | Apply labels or move messages into folders.          |
| **Advanced Search**    | Find emails quickly via keyword search.              |
| **Spam Filter**        | Automatically blocks blacklisted URLs in messages.   |
| **Trash Management**   | Recover or permanently delete removed emails.        |
| **User Authentication**| Secure signup/login powered by JWT sessions.         |

## Technology Stack

- **Backend:** Node.js · Express  
- **Auth:** JSON Web Tokens (JWT)  
- **Frontend Styling:** CSS (with Light/Dark mode toggle)  
- **Containerization:** Docker · Docker Compose  

## Usage

1. **Register** or **Log in** to your account.  
2. Navigate to **Inbox** to view and organize your emails.  
3. Click **Compose** to draft new messages.  
4. Use **Labels** to tag or filter emails.  
5. Employ the **Search** bar for quick lookups.


## Home Screen

The home screen is divided into three main sections:

- **Top:** Displays the user’s full name, along with their profile picture. Next to it is a toggle switch that allows the user to switch between Light Mode and Dark Mode according to their preference.

   <img src="assets/topbar.png"/>

- **Left side:** Contains a label bar with a **Compose** button at the top for creating a new email. Below the button is a list of default labels available for the user to organize their emails. Users can also add new custom labels here.

  <img src="assets/labelsidebar.png" height="400" />

- **Center:** Shows the list of emails corresponding to the label selected from the label bar. Users can select multiple emails from this list and assign them to different labels.

When an email is selected from the list, it opens in a larger view displaying relevant details such as the sender, time sent, subject, and the body of the message. On the right side of this detailed view, there are options to assign the email to different labels, as well as buttons to **Forward** or **Reply** to the message.

## Login Screen

Upon opening the login page, the **left side** displays the login form where users can enter their **username** and **password** to access their account securely.

<img src="assets/login.png" width="600"/>

## Signup Screen

If the user does not have an account yet, they can click the **Sign Up** button located on the **right side**, which will reveal the registration form. This form collects all necessary user details such as full name, email address, desired username, password, and any other essential information needed to create a new account.

<img src="assets/signup.png" width="600"/>

The login process incorporates proper validation and error handling to ensure users enter valid credentials and receive clear feedback in case of incorrect login attempts. Passwords are securely handled and encrypted to protect user data.

The design is responsive and user-friendly, providing a smooth experience across both desktop and mobile devices. Additionally, the interface supports accessibility standards to ensure usability for all users.

Security features such as session management via JWT tokens ensure that authenticated users can maintain secure sessions, with automatic token expiration and renewal mechanisms in place.

Overall, the login screen balances simplicity with robust security measures to provide a trustworthy entry point to the Homail platform.



# 🐳 Docker Setup Guide

### 📦 Build and Run
To build and start the application, run from the projects' root:

```bash
docker-compose up --build
```

![App Screenshot](image.png)

---

### 🔑 Custom Secret Key
If you want to run the app with a different secret key:

1. Open the `.env` file.
2. Change the value of the secret key.
3. Rebuild the app with the same command.

---

### 🚀 Activate
Open your browser and go to:

[http://localhost:3000/](http://localhost:3000/)

---

### 🛑 Shut Down
To stop and remove the containers, run:

```bash
docker-compose down
```




### To watch the example videos go to the assets folder, or click the links below:
## 🧑‍💻 Sign Up
👉 [🎥 Sign Up example](https://streamable.com/7ele1l)

## 🧑‍💻 Log in
👉 [🎥 Log In example](https://streamable.com/hn2dvp)

## Send a mail
👉 [🎥 Send An email example](https://streamable.com/kqnwz6)

## Label a mail
👉 [🎥 Add a new Label example](https://streamable.com/4yz0el)

## Search a mail
👉 [🎥 Search an email example](https://streamable.com/k3gbv6)

## Light and Dark mode
👉 [🎥Light and Dark Mode example](https://streamable.com/hw5wve)

## Edit personal Details
👉 [🎥Edit Personal Details example](https://streamable.com/r20qrm)