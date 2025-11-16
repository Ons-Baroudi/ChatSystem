# ChatSystem — Milestone 1: Contact Discovery  
_First release — network scanning & peer discovery_

This milestone delivers the **contact discovery component** of the ChatSystem project.  
It demonstrates how multiple clients on the same network can automatically:

- announce their presence,
- discover already-connected peers,
- maintain a synchronized list of online users.

This release is **minimal, functional, clean**, and follows the expected software quality standards for the final deliverable.


###  Contact Discovery Library

This release includes reusable components enabling:

- **UDP broadcast-based discovery**
  - Sending `JOIN` when connecting  
  - Sending `LEAVE` when exiting  
  - Answering newcomers with `WHOIAM`

- **Peer identification**
  Every client receives the identity of all users already online.

- **Local synchronized contact list**
  `ContactList` is a **thread-safe Singleton** storing usernames and IP addresses.

- **Login validation (business logic)**
  Implemented in `Control`:
  - username length constraints  
  - local uniqueness  
  - clean update on rename  
  - controlled disconnect  

###  Demonstration CLI Application

A very simple **terminal-based interface** (`App.java`) was chosen for this milestone, as recommended in the assignment.  
It allows testing:

- login creation and validation  
- network announcement
- reception of JOIN / WHOIAM / RENAME / LEAVE  
- display of known online users  

This interface is intentionally minimal to focus on discovery logic.

### Available Commands in the CLI

When the application starts, users can interact with the chat discovery system using the following commands:

- `r <newLogin>` —> rename your current username

- `s` —> show the list of connected users

- `l` —> leave the chat (all other users will be notified)

**Note on the `LEAVE` command**

When typing: `l` in the console the client broadcasts a `LEAVE` message and removes itself from the local `ContactList`.

Since the UDP listener runs in a background thread, the application may take **up to one minute** to fully close after leaving.  
This delay is normal for this milestone and does not affect functionality.

### Compile the code
This project uses Maven.

In order to compile the project type: 
`mvn compile`

### Run the project
In order to run the demonstration CLI Application type:
`mvn exec:java`



