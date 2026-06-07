# Odysseus Companion App

This subdirectory contains the native Android hybrid companion app for **Odysseus**. It is built using modern Jetpack Compose and wraps the premium, mobile-optimized web dashboard served by the Odysseus server.

---

## Architecture Overview

The companion app follows a hybrid local-first architecture:
1. **Onboarding & Pairing**: 
   * When first opened, the app displays a dark-themed pairing screen.
   * Users can scan a pairing QR code using the **Google Play Services Code Scanner API** (runs out-of-process and requires **zero camera permission declarations**).
   * The scanned QR code payload contains the server hostname, port, and a cryptographically signed API token scoped to `companion`.
   * Credentials are saved locally in `SharedPreferences`.
2. **WebView Core**:
   * Once paired, the app renders a native Android `WebView` that loads `http://<host>:<port>/companion-ui?token=<token>`.
   * The WebView enables DOM storage and JavaScript to execute the real-time Server-Sent Events (SSE) stream and AJAX requests.
   * The server extracts the token from the query parameters, redirects to clean the browser URL bar, and the client JS saves the token to local storage for subsequent Bearer authorization headers.

---

## Building and Running the App

### Prerequisites
* Android SDK (compile SDK 36, target SDK 36, min SDK 24).
* Gradle 8.x + JDK 17.

### Running with Android CLI
If you installed the `android` CLI tool locally, you can deploy the app to an emulator or connected device:
```bash
android run --project_dir=./companion-android
```

### Developing in Android Studio
1. Open Android Studio.
2. Select **Open an Existing Project** and navigate to the `companion-android` folder in this repository.
3. Android Studio will automatically index the Gradle structure. Press **Run** (`Shift + F10`) to deploy to a connected phone or emulator.

---

## Extracting to a Separate Repository
The Android app is completely self-contained within this `companion-android/` subdirectory. If you wish to manage it as a separate repository:
1. Copy the `companion-android/` directory contents to a new workspace.
2. Initialize git:
   ```bash
   git init
   git add .
   git commit -m "Initialize Odysseus Companion Android App"
   ```
3. Push to your separate remote repository.

---

## Changes Made to the Odysseus Base Codebase

To support this mobile companion client, the following changes were introduced to the main Odysseus repository:

### 1. Server Authentication (`app.py`)
* **Path-Specific Query Parameter Auth**: Extended the `AuthMiddleware` to parse and authenticate incoming API tokens via the query parameter `?token=ody_...` specifically for the `/companion-ui` page and `/api/companion/events` SSE endpoint. This allows standard browser EventSource elements (which cannot customize headers) to establish secure streaming connections.

### 2. Companion API Endpoints (`companion/routes.py`)
* **Syntax Corrective**: Added a missing `finally` block to the `/api/companion/models` endpoint to guarantee database connection closure and resolve Python compilation syntax errors.
* **GET `/api/companion/status`**: Added a status route returning active (unarchived) sessions, background agent execution states, pending `ask_user` cards, and active scheduled or cookbook tasks.
* **GET `/api/companion/events`**: Created a real-time Server-Sent Events (SSE) broadcaster that pushes `ask_user` requests to the companion client instantly.
* **POST `/api/companion/respond`**: Created a resumption handler that pops a pending question and wakes up the detached agent loop via an internal loopback post to `/api/chat_stream`.

### 3. Agent Loop Hook (`src/agent_loop.py` & `companion/pairing.py`)
* **Event Broadcasting & Notifications**: Patched the `ask_user` tool execution path. When the agent is waiting on user input, it now broadcasts an `"ask_user"` SSE payload and fires a high-priority push notification via the configured `ntfy` integration to alert the user on their phone.
* **Token Scopes**: Switched companion-minted API tokens to use a unified `"companion"` scope instead of the legacy `"chat"` scope for proper capability sandboxing.

### 4. Companion UI Static Assets (`static/`)
* **`static/companion_ui.html`**: The premium, mobile-optimized glassmorphic dashboard styled using Outfit & Inter Google Fonts and Odysseus theme CSS variables.
* **`static/js/companion_ui.js`**: Frontend script that manages SSE connections, renders active chats, tracks pending tasks, and sends responses to `/api/companion/respond`.

### 5. Test Coverage (`tests/`)
* **`tests/test_companion_control.py`**: Added a new test suite that validates authentication, status data serialization, SSE stream initiation, and loopback resumption.
* **`tests/test_companion_pairing.py`**: Updated token scope assertions to verify the newly minted `"companion"` scope.
