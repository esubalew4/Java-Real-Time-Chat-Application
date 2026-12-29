# Java Company LAN Chat

A Java 17+ real-time multi-client chat application using TCP/IP sockets,
multithreading, and a Swing GUI. No external libraries are required.

## Project structure

```text
java-company-chat/
├── src/
│   ├── server/
│   │   ├── ChatServer.java
│   │   ├── ClientHandler.java
│   │   ├── ChatHistory.java
│   │   └── ChatTime.java
│   ├── client/
│   │   ├── ChatClient.java
│   │   ├── ChatClientUI.java
│   │   └── ServerConnection.java
│   └── common/
│       └── Protocol.java
├── README.md
└── .gitignore
```

## Compile

Run from the project root:

```bash
javac -d out src/common/*.java src/server/*.java src/client/*.java
```

## Start server

```bash
java -cp out server.ChatServer
```

The default port is 5555. To use another port:

```bash
java -cp out server.ChatServer 6000
```

## Start five clients

Open five separate terminals:

```bash
java -cp out client.ChatClient 127.0.0.1 5555 Alice
java -cp out client.ChatClient 127.0.0.1 5555 Bob
java -cp out client.ChatClient 127.0.0.1 5555 Carol
java -cp out client.ChatClient 127.0.0.1 5555 David
java -cp out client.ChatClient 127.0.0.1 5555 Eve
```

Omit the display name to be prompted:

```bash
java -cp out client.ChatClient 127.0.0.1 5555
```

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

## Design notes

- `ChatServer` accepts connections and creates a handler task per client.
- `ClientHandler` reads commands from one socket and performs cleanup.
- `ChatHistory` keeps a bounded 100-line history and coordinates history replay
  with live broadcasts to avoid missing messages during a join. It also assigns
  unique palette colors atomically as clients join and releases them on leave.
- `ServerConnection` handles client socket I/O on a background reader thread.
- `ChatClientUI` handles Swing presentation and user interaction, including
  server-assigned bold sender colors, a green send button, and a modern message
  composer.
- `Protocol` centralizes command prefixes and the UTF-8 color-assignment message.
- `ConcurrentHashMap` manages active clients and unique display names.
- Each handler synchronizes writes to its own client socket.
- Disconnects are handled through EOF, socket exceptions, and `finally`.

## Limitations

This is an educational LAN application. It does not include authentication,
encryption, persistent database storage, private messages, or delivery receipts.
