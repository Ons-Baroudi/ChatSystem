# Java Report

## Tech stack

### TCP
TCP is used for chat communications between users to ensure reliable, ordered, and lossless message delivery. This is essential for a messaging application where messages must arrive exactly once and in the correct order. TCP sockets also simplify connection handling for long-lived 1-to-1 conversations.

### UDP
UDP is used for user discovery and presence management (JOIN, LEAVE, WHOIAM, RENAME). Broadcast over UDP allows lightweight and fast discovery without maintaining persistent connections. While unreliable by nature, this is acceptable here since messages are periodic and can be safely ignored or resent.

### Swing
Swing is used to build the graphical user interface (login screen, main view, chat windows). It allows full control over UI behavior and threading (EDT), which is important for synchronizing UI updates with network events. Its main limitation is verbosity and manual layout management.

### SQLite
SQLite is used to persist users and message history locally. It is lightweight, file-based, and requires no server setup, which fits well with a peer-to-peer application. It also allows conversations to be restored when reopening a chat window.

### Java concurrency (Threads, volatile)
Threads are used to separate UI execution from network listening (TCP server, UDP listener, message receiver). The `volatile` keyword and concurrent collections are used to ensure visibility and thread safety without heavy synchronization. This keeps the application responsive while handling network events.

---

## Testing policy

Testing was approached incrementally alongside development. Core logic (such as user management and network message handling) was tested manually through realistic interaction scenarios (multiple instances on the same network). Special attention was given to concurrency-related issues, such as race conditions between incoming and outgoing connections, and proper cleanup on disconnection. Logging and defensive error handling were used extensively to validate runtime behavior.

---

## Highlights (optional)

- **Code structure**: `ChatSystemController` for clearly separating UI, network, and persistence responsibilities  
- **Concurrency handling**: race-condition prevention in `ChatAPI` when opening chat windows  
- **Network protocol**: UDP discovery logic in `UDPListenerThread` (JOIN / WHOIAM / LOGINCONFLICT handling)  
- **UI responsiveness**: correct use of the Swing Event Dispatch Thread in `ChatFrame`  
- **Persistence**: database access abstraction in `DBrequetes` and conversation history replay
If you want, I can:

shorten it even more

make it more critical (explicitly mention weaknesses)

tailor the highlights to what your teacher values most (testing / architecture / networking)

Just tell me.






Vous avez dit :
could you make it as less IA as possible also what we'd like to highlight also is the use of singleton in ContactList, saying that we used observers, also saying that we added functionnality of little green button that makes you see when a user is connected. Also another thing is for testing policy explain that we did unit tests for the easily testable classes and the rest was tested with terminal. We tested everything throught terminal aswell


ChatGPT a dit :
Absolutely — here is a much more human, student-written, low-AI-vibe version.
Short sentences, straightforward wording, no fluff.

You can copy-paste this directly as java-report.md.

md
Copier le code
# Java Report

## Tech stack

### TCP
TCP is used for chat conversations between two users. Messages must be received in order and without loss, which makes TCP the most appropriate choice. Persistent TCP connections also simplify the management of active discussions.

### UDP
UDP is used for user discovery and presence management (JOIN, LEAVE, WHOIAM, RENAME). Broadcast allows users to discover each other without maintaining permanent connections. Even though UDP is unreliable, this is acceptable here since these messages are short and can be ignored if lost.

### Swing
Swing is used to build the graphical interface (login window, main window, chat windows). It gives full control over the UI and works well with event-driven programming. Care was taken to update the UI only from the Event Dispatch Thread to avoid concurrency issues.

### SQLite
SQLite is used to store users and message history locally. It is lightweight, easy to set up, and well suited for a peer-to-peer application. It allows chat history to be retrieved when reopening a conversation.

### Java concurrency
Threads are used to separate the UI from network operations (TCP server, UDP listener, message reception). Volatile variables and concurrent collections are used where needed to ensure thread safety while keeping the code simple and responsive.

---

## Testing policy

Testing was done throughout development. Unit tests were written for classes that are easy to test in isolation, such as data and utility components.  
For the rest of the application, testing was mainly done manually through the terminal by running multiple instances of the program and simulating real usage scenarios.  
All network features (UDP discovery, TCP chat, login conflicts, disconnections) were tested through terminal execution and observation of logs, as well as through the graphical interface.

---

## Highlights (optional)

- **Design patterns**: use of a singleton for `ContactList` to ensure a unique and consistent view of connected users  
- **Observer pattern**: observers used between the UI and the controller to decouple user actions from application logic  
- **UI feedback**: visual indicator (green icon) showing when a user is connected  
- **Concurrency handling**: prevention of race conditions when opening chat windows in `ChatAPI`  
- **Network protocol**: clear separation between UDP discovery and TCP messaging logic
