# 🔬 Mini Language — Lexical Analyzer
A clean JavaFX application that tokenises source code written in a mini programming language.

---

## 📁 Project Structure

```
LexicalAnalyzer/
├── pom.xml                                  ← Maven build file
└── src/
    └── main/
        ├── java/
        │   ├── app/
        │   │   └── MainApp.java             ← JavaFX entry point
        │   ├── controller/
        │   │   └── MainController.java      ← UI / event logic (MVC Controller)
        │   ├── model/
        │   │   ├── Token.java               ← Token data class
        │   │   └── Lexer.java               ← Tokenisation engine (MVC Model)
        │   └── util/
        │       └── TokenType.java           ← Token category enum
        └── resources/
            ├── view/
            │   └── main.fxml                ← FXML UI layout
            └── css/
                └── style.css               ← Modern CSS theme
```

---

## ✅ Prerequisites

| Tool | Minimum version |
|------|----------------|
| JDK  | 17             |
| Maven | 3.8+          |

> Maven will automatically download the JavaFX 17 SDK — no manual SDK installation required.

---

## 🚀 How to Run

### Option A — Maven (recommended, works everywhere)

```bash
# 1. Open a terminal in the project root
cd LexicalAnalyzer

# 2. Run directly with the JavaFX Maven plugin
mvn javafx:run
```

### Option B — IntelliJ IDEA

1. **File → Open** → select the `LexicalAnalyzer` folder.
2. IntelliJ detects the `pom.xml` and imports the Maven project automatically.
3. Wait for indexing to finish.
4. Open `src/main/java/app/MainApp.java`.
5. Click the green ▶ button next to `public static void main`.

### Option C — VS Code

1. Install extensions: **Extension Pack for Java** + **Maven for Java**.
2. Open the `LexicalAnalyzer` folder (`File → Open Folder`).
3. In the Maven sidebar expand **Plugins → javafx → javafx:run** and click ▶.
   — OR —
   Open a terminal inside VS Code and run `mvn javafx:run`.

---

## 🧪 Sample Input

Paste the following into the input area and click **▶ Analyze**:

```
// Variable declarations
int x = 10;
int y = 20;

// Conditional
if (x) {
    print y;
}

int result = x + y - 5;
```

### Expected Output (partial)

| Lexeme  | Token Type | Line |
|---------|------------|------|
| int     | KEYWORD    | 2    |
| x       | IDENTIFIER | 2    |
| =       | OPERATOR   | 2    |
| 10      | NUMBER     | 2    |
| ;       | DELIMITER  | 2    |
| …       | …          | …    |

---

## 🔤 Language Specification

### Keywords
`int`  `if`  `print`  `else`  `while`  `return`

### Operators
`=`  `+`  `-`  `*`  `/`  `%`

### Delimiters
`;`  `(`  `)`  `{`  `}`  `,`

### Identifiers
Pattern: `[a-zA-Z_][a-zA-Z0-9_]*`

### Numbers
Pattern: `[0-9]+`

### Comments
Single-line: `// text` — skipped by the lexer, not tokenised.

---

## 🐛 Error Handling

Any character that does not match the rules above is emitted as an **UNKNOWN** token.
- The token row is highlighted in red in the table.
- The status bar displays the line number and the invalid character.

---

## 🏗️ Architecture (MVC)

```
View  (main.fxml + style.css)
  ↕  FXML injection
Controller  (MainController.java)
  ↕  calls
Model  (Lexer.java  →  List<Token>)
  uses
Util  (TokenType.java)
```

---

## 📦 Build a Standalone JAR

```bash
mvn package
java -jar target/LexicalAnalyzer-1.0.0.jar
```
