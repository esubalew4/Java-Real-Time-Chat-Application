# Java Company LAN Chat

A Java 17+ real-time multi-client chat application using TCP/IP sockets,
multithreading, and a Swing GUI. No external libraries are required.

## Application Preview

![Java Company LAN Chat application interface](docs/images/chat-interface.png)

## Project structure

```text
java-company-chat/
├── docs/
│   └── images/
│       ├── chat-interface.png
│       └── display-name-prompt.png
├── src/
│   ├── client/
│   │   ├── app/
│   │   │   ├── ChatClient.java
│   │   │   └── ChatClientUI.java
│   │   ├── net/
│   │   │   └── ServerConnection.java
│   │   └── ui/
│   │       ├── ChatComposer.java
│   │       ├── ChatComponents.java
│   │       ├── ChatHeader.java
│   │       ├── ChatMessageRenderer.java
│   │       ├── ChatParticipantsPanel.java
│   │       └── ChatTheme.java
│   ├── server/
│   │   ├── app/
│   │   │   └── ChatServer.java
│   │   └── core/
│   │       ├── ChatHistory.java
│   │       ├── ChatRoom.java
│   │       ├── ChatTime.java
│   │       ├── ClientHandler.java
│   │       ├── ClientRegistry.java
│   │       └── UserColorRegistry.java
│   └── common/
│       └── Protocol.java
├── README.md
└── .gitignore
```

## Compile

Run from the project root:

```bash
javac -d out -sourcepath src src/server/app/ChatServer.java src/client/app/ChatClient.java
```

## Start server

```bash
java -cp out server.app.ChatServer
```

The default port is 5555. To use another port:

```bash
java -cp out server.app.ChatServer 6000
```

## Start five clients

Open five separate terminals:

```bash
java -cp out client.app.ChatClient 127.0.0.1 5555 Alice
java -cp out client.app.ChatClient 127.0.0.1 5555 Bob
java -cp out client.app.ChatClient 127.0.0.1 5555 Carol
java -cp out client.app.ChatClient 127.0.0.1 5555 David
java -cp out client.app.ChatClient 127.0.0.1 5555 Eve
```

Omit the display name to be prompted:

```bash
java -cp out client.app.ChatClient 127.0.0.1 5555
```

If you omit the display name, the client opens a prompt before connecting.
Enter the name you want other participants to see, then select **OK**.

![Display name prompt shown when no name is supplied](docs/images/display-name-prompt.png)

For a different computer on the same LAN, replace `127.0.0.1` with the server
computer's private IPv4 address. Allow inbound TCP port 5555 through its firewall.

## Message history

The server keeps the latest 100 broadcast lines in memory. A newly joined client
receives those previous messages, then receives live messages. History includes
chat messages and join/leave notices. Restarting the server clears the history.

## Demo

1. Start the server.
2. Start Alice and Bob; send messages between them.
3. Start Carol and confirm she receives the earlier conversation.
4. Start David and Eve; verify all five clients can chat.
5. Close one client unexpectedly and observe the leave notice.
6. Send another message from a remaining client.
7. Type `/quit` in a client to leave gracefully.

The right-hand "People here" panel lists currently connected users and updates
automatically whenever someone joins or leaves.

## Design notes

- `server.app.ChatServer` accepts connections and creates a handler task per client.
- `ChatRoom` coordinates joins, leaves, history replay, and live broadcasts.
- `ClientHandler` reads commands from one socket and performs client cleanup.
- `ClientRegistry` owns active sockets and display-name uniqueness.
- `ChatHistory` keeps only the bounded 100-line in-memory history.
- `UserColorRegistry` allocates and releases server-assigned sender colors.
- `client.net.ServerConnection` handles client socket I/O on a background reader thread.
- `client.app.ChatClientUI` composes the window from focused classes in `client.ui`.
- `Protocol` centralizes command prefixes and the UTF-8 color-assignment message.
- `ConcurrentHashMap` manages active clients and unique display names.
- Each handler synchronizes writes to its own client socket.
- Disconnects are handled through EOF, socket exceptions, and `finally`.

## Limitations

This is an educational LAN application. It does not include authentication,
encryption, persistent database storage, private messages, or delivery receipts.
