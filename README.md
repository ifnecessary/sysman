# sysman (Jysec)

[![Language](https://img.shields.io/badge/language-Java%20%2B%20C%2B%2B-orange)](#)
[![Platform](https://img.shields.io/badge/platform-Windows%20(primary)-blue)](#)
[![Status](https://img.shields.io/badge/status-experimental-yellow)](#)

A Java utility for Windows system administration and security tasks, with a small
native helper library (`jysec.dll`). It runs as an interactive local console or as a
TCP server that accepts commands from a single remote client.

> [!WARNING]
> **Authorized use only.** This project includes remote-control and process-injection
> features. Server mode has no authentication. Run it only on systems you own or have
> written permission to test.

## Table of contents

- [Features](#features)
- [How it works](#how-it-works)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Usage](#usage)
- [Wire protocol](#wire-protocol)
- [Known issues](#known-issues)
- [Security notes](#security-notes)
- [Background](#background)
- [License](#license)

## Features

Each feature is identified by a numeric API code.

| Code | Feature | Input | Output |
|:----:|---------|-------|--------|
| 111 | Screenshot | none | PNG of the primary screen |
| 117 | List processes | none | PID, parent PID, user, CPU time, start time, command line |
| 119 | System info | none | Architecture, OS version, CPU count, thread list |
| 125 | Read clipboard | none | Clipboard text |
| 159 | Scan subnets | none | Open ports on reachable hosts (about 48 well-known services) |
| 303 | Terminate process | PID | Success flag |
| 308 | Start process | executable path | PID of the new process |
| 350 | Create file | file name | Success or error message |
| 351 | Read file | file path | File contents |
| 352 | File hash | file path | SHA-256 digest (hex) |
| 372 | Schedule process | path, delay, unit (SEC / MIN / HOUR) | Success flag |
| 222 | Encrypt file | file path | AES-256-GCM encrypted file plus key file |
| 444 | Decrypt file | encrypted path, key path | Restored original file |
| 999 | Inject shellcode | PID, shellcode | Success flag (Windows, native) |
| 1000 | Inject DLL | PID, DLL path | Success flag (Windows, native) |
| 9999 | Windows update log | none | Recent update titles and dates (Windows, native) |

## How it works

The code is organized as a small library of interfaces, each covering one area:

- **`SystemAPI`**: system info, clipboard, and update log
- **`ProcessAPI`**: process listing, start, termination, and injection
- **`FileAPI`**: file create, read, and hash
- **`NetAPI`**: subnet scanning
- **`CryptoAPI`**: file encryption and decryption
- **`DisplayAPI`**: screenshots
- **`SchedulerAPI`**: delayed process start

Each method takes an `InboundData` request and a flag that says whether the call came
over the network. The same code path serves both local and remote use. `Local` prints
results to the console. `Server` sends them back as serialized `OutboundData`.

## Project structure

```
src/main/java/
├── sysman/
│   ├── Main.java            # entry point
│   ├── config.json          # address and port (currently not read)
│   ├── classes/             # Local and Server front ends
│   ├── abstracts/           # dispatch table and request routing
│   ├── interfaces/          # feature implementations
│   ├── GlobalTypes/         # serializable request and response types
│   └── LocalTypes/          # functional-interface helpers
└── lib/
    ├── Jysec/               # JNI bindings (Winject, WinLogs)
    └── native/              # jysec.cpp, JNI headers, and prebuilt jysec.dll
```

## Getting started

### Requirements

- JDK 21 or newer (uses `List.getFirst()` and `HexFormat`)
- `org.jetbrains:annotations` on the classpath
- Windows for the native features (injection and update log) and for the DLL

The repository has no build file (no Maven, Gradle, or Ant). Compile manually:

```bash
javac -cp path/to/annotations.jar -d out $(find src/main/java -name "*.java")
```

The native features load `jysec.dll` with `System.loadLibrary("jysec")`, so the DLL must
be on `java.library.path`:

```bash
java -Djava.library.path=src/main/java/lib/native -cp out sysman.Main
```

### Run

```bash
java -cp out sysman.Main          # local console mode
java -cp out sysman.Main net      # server mode, listens on 0.0.0.0:4444
```

## Usage

**Local mode** shows a numbered menu of API codes. Type a code and press Enter. Enter
`0` to exit. Features that need input prompt for it.

**Server mode** waits for one client connection, then processes requests until it
receives code `0`.

## Wire protocol

- Requests are Java-serialized `InboundData` objects: an integer `code` and an `arguments` list.
- Responses are Java-serialized `OutboundData` objects: a failure flag, a length, and a byte payload.
- The server accepts one connection at a time.

## Known issues

- **Native calls will not link.** The DLL exports `Java_Winject_*` and `Java_WinLogs_*`, but the Java classes are in the `sysman.lib.Jysec` package, so the JVM expects `Java_sysman_lib_Jysec_Winject_*`. Loading the library succeeds, but calling a native method throws `UnsatisfiedLinkError`.
- **Native signatures don't match.** `injectDll` takes a Java `long` PID but the C++ side uses `jint`. `injectCode` takes a Java `String` but the C++ side expects `jbyteArray`.
- `config.json` contains an IP and port, but `Main` ignores it and hard-codes `0.0.0.0:4444`.
- The subnet scan returns before its worker threads finish, so results can be incomplete.
- The decrypt routine deletes the key before the decrypted data is confirmed written.
- `Main` contains a leftover `System.getProperty` call with no effect.
- There are no tests.

## Security notes

- Server mode binds to all interfaces with no authentication or encryption.
- Requests are read with `ObjectInputStream` from untrusted network input. Java deserialization of untrusted data can lead to remote code execution. Switching to a fixed, non-serialized format with an allow-list would remove this risk.
- Process injection (codes 999 and 1000) and remote process control are high-impact capabilities. Expose the server only on isolated lab networks.
- Encryption writes the key next to the encrypted file, so it provides no protection against anyone who can read that folder.

If you find a security issue in this project, open a private security advisory on GitHub rather than a public issue.

## Background

The author describes the project in `lib/description.txt`: it was built because no
public Java library covered Windows security tasks, and the name stands for "Java
security."

## License

No license file is included. All rights are reserved by the author until one is added.
