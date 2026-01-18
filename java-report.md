# ChatSystem — Final Release

**Group:** chatsystem-2526-b2-zrid-baroudi  by 
* Ons BAROUDI 
* Kenza ZRID
  
**Due:** January 18th, 2026 23:59  
**Environment:** GEI Lab Machines (Same LAN Required)

## Overview

Complete peer-to-peer chat application with automatic user discovery, private TCP messaging, graphical interface, and persistent message storage. All peers on the same network discover each other automatically and can exchange messages that survive application restarts.

## Features

### Automatic Peer Discovery (UDP)
- Broadcasts presence on login
- Detects online users within ~1 second
- Handles username changes with network-wide synchronization
- Notifies all peers on disconnection
- Maintains thread-safe contact list

### Private Messaging (TCP)
- Click-to-open chat windows per user
- Reliable bidirectional message exchange
- Message history loads automatically
- Supports concurrent chats with multiple users

### Graphical Interface (Swing)
- Main window: Online users list with real-time updates
- Chat windows: Per-user conversations with send button
- Clean closure: All resources released properly

### Message Persistence (SQLite)
- All messages saved to local database
- History reloads on chat reopening
- Timestamps preserved
- Survives application restarts

## Architecture Overview

### Network Topology
The application uses a **decentralized peer-to-peer architecture** with two layers:

#### Layer 1: UDP Discovery (Broadcast)
- **Purpose:** Automatic peer discovery and presence management
- **Topology:** Broadcast (one-to-all)
- **Port:** Fixed UDP port **5000** (or 4450 depending on configuration)
- All peers listen on the same UDP port and broadcast JOIN/LEAVE/RENAME messages
- No central server required

#### Layer 2: TCP Private Messaging (Star per Conversation)
- **Purpose:** Reliable bidirectional chat between two users
- **Topology:** Point-to-point connections (logical star per user)
- **Architecture:** Each peer acts as both **client and server**

**Port Structure:**
- **Fixed Server Port:** Each peer listens on TCP port **5001** (configurable)
- **Dynamic Client Ports:** System assigns ephemeral ports (range 1024-65535) for outgoing connections

**Connection Flow Example:**
- **User Ons (IP: 192.168.1.10)**
  - Listens on TCP 5001 (server role)
  - Opens chats:
    - To Kenza→ Connects to 192.168.1.11:5001 from local port 50234
    - To Charlie → Connects to 192.168.1.12:5001 from local port 51782

- **User Kenza(IP: 192.168.1.11)**
  - Listens on TCP 5001 (server role)
  - Opens chats:
    - To Ons → Connects to 192.168.1.10:5001 from local port 49123
    - To Charlie → Connects to 192.168.1.12:5001 from local port 51782
- **User Ons (IP: 192.168.1.12)**
  - Listens on TCP 5001 (server role)
  - Opens chats:
    - To Ons → Connects to 192.168.1.10:5001 from local port 49123
    - To Kenza→ Connects to 192.168.1.11:5001 from local port 50234

## Prerequisites

### Database Setup
**No manual setup required.** The database is created automatically in your home directory.

After compilation with `mvn compile`, the file `chatSystem.db` will be created in your home directory (or root directory depending on execution context).

**Database Structure:**
Three tables are automatically created:
- `User` — Stores username and IP address mappings
- `Conversation` — Tracks chat sessions between users
- `Messages` — Stores all sent/received messages with timestamps

### Port Assignment Details

**Fixed Ports (Server Role):**
- **UDP Discovery:** 5000 (listening for broadcasts)
- **TCP Chat Server:** 5001 (listening for incoming chat connections)

**Ephemeral Ports (Client Role):**
- **Range:** 1024-65535 (assigned by OS)
- **Assignment:** Automatic when initiating outgoing TCP connection

**Thread Model:**
- **Main Thread:** GUI (Swing Event Dispatch Thread)
- **UDP Listener Thread:** Listens on port 5000 for broadcasts
- **TCP Server Thread:** Listens on port 5001 for incoming chat requests
- **TCP Client Threads:** One per active chat (handles send/receive)

## Verifying Database Creation
Navigate to your home directory and check the database:
```bash
cd ~
ls -la | grep chatSystem.db
```
To inspect tables:
```bash 
sqlite3 chatSystem.db
``` 
 Inside the SQLite console: 
```bash 
.tables
.schema User
.schema Conversation
.schema Messages
SELECT * FROM User;
SELECT * FROM Conversation;
SELECT * FROM Messages;
.exit

```  
##After First Login
Once you execute the application and enter a valid login, go to your home directory and :
```bash
sqlite3 chatSystem.db
SELECT * FROM User;
``` 
You will see: 
```bash
username | ip_address
---------|-------------
Ons    | 192.168.1.10
``` 


## Prerequisites
### Database Setup
**No manual setup required.**
 The database is created automatically in your home directory.After compilation with
  `mvn compile`
  
  , the file
   `chatSystem.db` will be created in your home directory (or root directory depending on execution context).

   **Database Structure:**
   Three tables are automatically created:
   - `User` — Stores username and IP address mappings
   - `Conversation` — Tracks chat sessions between users
   - `Messages` — Stores all sent/received messages with timestamps
### Port Assignment Details
#### Fixed Ports (Server Role):  
- UDP Discovery:
5000 (listening for broadcasts)
- TCP Chat Server:
5001 (listening for incoming chat connections)
#### Ephemeral Ports (Client Role):
* Range:
 1024-65535 (assigned by OS)
* Assignment:
 Automatic when initiating outgoing TCP connection
 **Thread Model:
### Main Thread:
*  GUI (Swing Event Dispatch Thread)
### UDP Listener Thread: 
* Listens on port 5000 for broadcasts
### TCP Server Thread: 
* Listens on port 5001 for incoming chat requests
### TCP Client Threads:
* One per active chat (handles send/receive)

 ## Verifying Database Creation
 * Navigate to your home directory and check the database:
 ```bash 
  cd ~ls -la | grep chatSystem.db
 ```
* To inspect tables:

```bash
sqlite3 chatSystem.db
```
* Inside the SQLite console:
```bash
.tables;

.schema User;
.schema Conversation;
.schema Messages;

SELECT * FROM User;
SELECT * FROM Conversation;
SELECT * FROM Messages;

.exit

  ```

## After First Login

* Once you execute the application and enter a valid login:

```bash
sqlite3 chatSystem.db
SELECT * FROM User;
```
* You will see:

Ons    | 192.168.1.10

## IMPORTANT CONSTRAINTS:

One login per IP address / per machine
Each machine can only have one active user
Attempting multiple logins from the same IP will be rejected

# Compilation & Execution

All commands assume you are in the project directory containing pom.xml.
Port Configuration

The application uses default ports, but you can specify custom ports if needed:

* Default UDP Discovery Port: 5000
*  Default TCP Server Port: 5001

If port conflicts occur, you can modify ports in the application configuration or pass as parameters.
## Single User Test (Default Ports): 
```bash
cd chatsystem_zrid-baroudi
mvn clean compile
mvn exec:java -Dexec.mainClass="App"
```
When prompted, enter your username (3-15 alphanumeric characters, must be unique on the network).
##Single User Test (Custom TCP Port - If Needed)
* If you need to run multiple instances on the same machine for testing:
```bash
mvn exec:java -Dexec.mainClass="App" -Dexec.args="5001"
```
* For a second instance:
```bash
mvn exec:java -Dexec.mainClass="App" -Dexec.args="5003"
```
* For a third instance:
```bash
mvn exec:java -Dexec.mainClass="App" -Dexec.args="6009"

```
Note: Each instance must use a different TCP server port if running on the same machine. The UDP discovery port remains 5000 for all instances.

## Connection Example
User 1 wants to chat with User 2:
* User 1 (server port 5001) connects to User 2's server port (5003)
* User 1's OS assigns ephemeral source port (e.g., 50234)
* Full connection: 192.168.1.10:50234 → 192.168.1.11:5003

## Multi-User Test on Different Machines (Recommended)
### Terminal 1 - First User:
```bash
cd chatsystem_zrid-baroudi
mvn clean compile
mvn exec:java -Dexec.mainClass="App"

```
après->  Login: Ons 

### Terminal 2 - Second User (Different Machine):

```bash
ssh -X yourlogin@gei-machine-XX
cd chatsystem_zrid-baroudi
mvn clean compile
mvn exec:java -Dexec.mainClass="App"
```
 et vous tapez Login: Kenza
 Additional UsersRepeat Terminal 2 steps on additional machines with different usernames

 ## How Discovery Works:
1) Ons broadcasts on UDP 5000: JOIN Ons
2) Kenza receives broadcast, adds Ons to contact list with her IP
3) Kenza responds on UDP 5000: WHOIAM Kenza
4) Ons receives, adds Kenza to contact list
5) Both GUIs refresh showing each other
 ## How Chat Works:
1) Ons double-clicks "Kenza" in user list
2) Ons's app looks up Kenza's IP from contact list
3) TCP connection established
4) Messages flow directly between Ons and Kenza
5) Each message saved to local SQLite database
5) Detailed Usage Guide1. Application Launch
6) Execute mvn exec:java -Dexec.mainClass="App"
7) Enter desired username
## Validation checks (3-15 characters, unique)
### User Discovery
* Login triggers a UDP broadcast
* Contact list populates with username → IP mappings
### Opening a Chat
* Double-click a username in the list
* TCP connection initiated
* Previous message history loaded
### Sending Messages
* Type message and send
* Messages saved in database
### Closing a Chat
* Click X button on the chat window
* TCP socket closes, chat window disappears
### Renaming (If Implemented)
* Broadcast: RENAME old_name new_name on UDP 5000
ajouter un epartie highlights à mon readme : puisque vous avez mon code
#  Highlights : 

This section highlights the parts of the project we are most proud of, both from an architectural and a design perspective.

### Clean and fully distributed architecture
The project is built on a clear separation of concerns between **network discovery (UDP)**, **peer-to-peer communication (TCP)**, **local persistence (database)**, and **graphical interface (Swing)**.  
Each layer is independent, resulting in a modular, readable, and easily extensible system.

###  Serverless peer discovery using UDP broadcast
A lightweight UDP-based protocol (`JOIN`, `LEAVE`, `WHOIAM`, `RENAME`) enables:
- dynamic peer discovery without any central server,
- automatic synchronization of contact lists,
- clean handling of user connections and disconnections.

### Centralized lifecycle management
The `ChatSystemController` acts as the core orchestrator of the application:
- login and network validation,
- opening and closing chat sessions,
- graceful application shutdown (threads, sockets, database).
This design keeps the business logic centralized and prevents inconsistent states.

###  Persistent and transparent message history
Each conversation maintains a persistent local history:
- automatically loaded when a chat is opened,
- updated on message send and receive,
- fully transparent to the end user.
This provides a user experience close to real-world messaging applications.

###  Thread-safe and observable contact model
Connected users are managed through a synchronized and observable model:
- robust against concurrent network events,
- immediately reflected in the GUI,
- consistent even with simultaneous joins and leaves.

###  Chat API as a facade over network complexity
The `ChatAPI` encapsulates low-level details (TCP sockets, background threads, database access) behind a simple and clean interface (`openChat`, `sendMessage`, `closeChat`).  
This improves readability, maintainability, and future evolution of the codebase.

###  Graceful shutdown and network cleanup
Special care has been taken to properly close the application:
- all active chats are closed,
- peers are notified via UDP `LEAVE`,
- network threads are stopped,
- local state is cleaned.
This avoids ghost users, dangling connections, and network inconsistencies.

### Application Exit
* Close main window
* Cleanup sequence initiated
  
## Message from the Group to the correctors: 
Thank you for taking the time to explore this project and  we hope you appreciate it.


