package model;

import util.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Lexer.java — Core lexical analysis engine.
 *
 * This version keeps the existing token categories, but makes STRING and
 * COMMENT recognition explicit DFA-based recognizers. A token is emitted as a
 * valid STRING / BLOCK_COMMENT only when its DFA reaches an accepting state.
 * Otherwise, the lexer emits TokenType.ERROR and records a lexical error.
 */
public class Lexer {

    // ── Language definition ────────────────────────────────────────────────

    private static final Set<String> KEYWORDS = Set.of(
            "int", "float", "bool", "string",
            "if", "else", "while", "return", "print",
            "true", "false"
    );

    private static final Set<Character> ARITHMETIC_OPS =
            Set.of('=', '+', '-', '*', '/', '%');

    private static final Set<Character> DELIMITERS =
            Set.of(';', '(', ')', '{', '}', ',', '[', ']');

    private static final Set<Character> VALID_STRING_ESCAPES =
            Set.of('n', 't', '"', '\\');

    // ── DFA state definitions ──────────────────────────────────────────────

    private enum StringState {
        START,
        STRING_BODY,
        ESCAPE,
        ACCEPT,
        ERROR
    }

    private enum CommentState {
        START,
        LINE_COMMENT_BODY,
        BLOCK_COMMENT_BODY,
        BLOCK_COMMENT_STAR,
        ACCEPT,
        ERROR
    }

    // ── Mutable scan state ─────────────────────────────────────────────────

    private String source;
    private int    pos;
    private int    line;
    private int    column;
    private boolean        hasError;
    private final List<String> errorMessages = new ArrayList<>();

    // ── Public API ─────────────────────────────────────────────────────────

    public List<Token> tokenize(String input) {
        if (input == null) throw new IllegalArgumentException("Input must not be null.");

        source   = input;
        pos      = 0;
        line     = 1;
        column   = 1;
        hasError = false;
        errorMessages.clear();

        List<Token> tokens = new ArrayList<>();

        while (pos < source.length()) {
            char ch = current();

            // 1. Whitespace
            if (ch == ' ' || ch == '\t' || ch == '\r' || ch == '\n') {
                advance();
                continue;
            }

            // 2. Comment DFA: line comment //... or block comment /*...*/
            if (ch == '/' && (peek() == '/' || peek() == '*')) {
                Token commentToken = readCommentDfa();
                if (commentToken != null) tokens.add(commentToken);
                continue;
            }

            // 3. String literal DFA: "..."
            if (ch == '"') {
                tokens.add(readStringDfa());
                continue;
            }

            // 4. Identifier or keyword
            if (Character.isLetter(ch) || ch == '_') {
                tokens.add(readWord());
                continue;
            }

            // 5. Number (integer or float)
            if (Character.isDigit(ch)) {
                tokens.add(readNumber());
                continue;
            }

            // 6. Two-character comparison operators
            if (ch == '=' && peek() == '=') { tokens.add(twoCharToken("==", TokenType.COMPARISON_OP)); continue; }
            if (ch == '!' && peek() == '=') { tokens.add(twoCharToken("!=", TokenType.COMPARISON_OP)); continue; }
            if (ch == '<' && peek() == '=') { tokens.add(twoCharToken("<=", TokenType.COMPARISON_OP)); continue; }
            if (ch == '>' && peek() == '=') { tokens.add(twoCharToken(">=", TokenType.COMPARISON_OP)); continue; }

            // 7. Two-character logical operators
            if (ch == '&' && peek() == '&') { tokens.add(twoCharToken("&&", TokenType.LOGICAL_OP)); continue; }
            if (ch == '|' && peek() == '|') { tokens.add(twoCharToken("||", TokenType.LOGICAL_OP)); continue; }

            // 8. Single-character comparison < >
            if (ch == '<') { tokens.add(oneCharToken("<", TokenType.COMPARISON_OP)); continue; }
            if (ch == '>') { tokens.add(oneCharToken(">", TokenType.COMPARISON_OP)); continue; }

            // 9. Logical NOT !
            if (ch == '!') { tokens.add(oneCharToken("!", TokenType.LOGICAL_OP)); continue; }

            // 10. Invalid logical-op DFA transitions for single & or |
            if (ch == '&') {
                tokens.add(errorTokenAndAdvance(
                        "Invalid DFA transition for logical operator: expected '&' after '&'"));
                continue;
            }
            if (ch == '|') {
                tokens.add(errorTokenAndAdvance(
                        "Invalid DFA transition for logical operator: expected '|' after '|'"));
                continue;
            }

            // 11. Arithmetic / assignment operator. A single '/' remains valid
            //     because the project already defines '/' as OPERATOR.
            if (ARITHMETIC_OPS.contains(ch)) {
                tokens.add(oneCharToken(String.valueOf(ch), TokenType.OPERATOR));
                continue;
            }

            // 12. Delimiter
            if (DELIMITERS.contains(ch)) {
                tokens.add(oneCharToken(String.valueOf(ch), TokenType.DELIMITER));
                continue;
            }

            // 13. Unknown / invalid character
            int errLine = line;
            int errCol  = column;
            String unknown = String.valueOf(ch);
            tokens.add(new Token(unknown, TokenType.UNKNOWN, errLine, errCol));
            addError(errLine, errCol, "Unrecognised character '" + printableChar(ch) + "'");
            advance();
        }

        return tokens;
    }

    public boolean      hasErrors()        { return hasError; }
    public List<String> getErrorMessages() { return List.copyOf(errorMessages); }

    // ── Private helpers ────────────────────────────────────────────────────

    /** Returns the current character without consuming it. */
    private char current() {
        return (pos < source.length()) ? source.charAt(pos) : '\0';
    }

    /** Peeks at pos+1 without consuming; returns '\0' at end. */
    private char peek() {
        return (pos + 1 < source.length()) ? source.charAt(pos + 1) : '\0';
    }

    /**
     * Advances position by one and updates line/column tracking consistently.
     */
    private void advance() {
        if (pos >= source.length()) return;

        char consumed = source.charAt(pos++);
        if (consumed == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
    }

    /** Emits a single-character token and advances. */
    private Token oneCharToken(String value, TokenType type) {
        int startLine = line;
        int startCol  = column;
        advance();
        return new Token(value, type, startLine, startCol);
    }

    /** Emits a two-character token and advances twice. */
    private Token twoCharToken(String value, TokenType type) {
        int startLine = line;
        int startCol  = column;
        advance();
        advance();
        return new Token(value, type, startLine, startCol);
    }

    /** Reads a maximal word [a-zA-Z_][a-zA-Z0-9_]* then classifies it. */
    private Token readWord() {
        int startLine = line;
        int startCol  = column;
        int start     = pos;

        while (pos < source.length()
                && (Character.isLetterOrDigit(current()) || current() == '_')) {
            advance();
        }

        String word = source.substring(start, pos);
        TokenType type = KEYWORDS.contains(word) ? TokenType.KEYWORD : TokenType.IDENTIFIER;
        return new Token(word, type, startLine, startCol);
    }

    /**
     * Reads [0-9]+ and optionally a fractional part .[0-9]+.
     * Emits NUMBER for integers and FLOAT for decimals.
     */
    private Token readNumber() {
        int startLine = line;
        int startCol  = column;
        int start     = pos;

        while (pos < source.length() && Character.isDigit(current())) advance();

        // Float DFA accepting form: digits '.' digits.
        if (pos < source.length()
                && current() == '.'
                && pos + 1 < source.length()
                && Character.isDigit(source.charAt(pos + 1))) {
            advance(); // consume '.'
            while (pos < source.length() && Character.isDigit(current())) advance();
            return new Token(source.substring(start, pos), TokenType.FLOAT, startLine, startCol);
        }

        return new Token(source.substring(start, pos), TokenType.NUMBER, startLine, startCol);
    }

    /**
     * Explicit DFA for string literals.
     *
     * START       -- '"'             --> STRING_BODY
     * STRING_BODY -- normal char     --> STRING_BODY
     * STRING_BODY -- '\\'            --> ESCAPE
     * STRING_BODY -- '"'             --> ACCEPT
     * STRING_BODY -- EOF/newline     --> ERROR
     * ESCAPE      -- n|t|"|\\        --> STRING_BODY
     * ESCAPE      -- other/EOF       --> ERROR
     */
    private Token readStringDfa() {
        int startLine = line;
        int startCol  = column;
        int start     = pos;

        StringState state = StringState.START;
        int errorLine = startLine;
        int errorCol  = startCol;
        String errorMessage = null;

        int escapeLine = -1;
        int escapeCol  = -1;

        while (true) {
            switch (state) {
                case START -> {
                    if (pos >= source.length() || current() != '"') {
                        errorMessage = "Invalid DFA transition for STRING: expected opening quote";
                        state = StringState.ERROR;
                    } else {
                        advance(); // consume opening quote
                        state = StringState.STRING_BODY;
                    }
                }

                case STRING_BODY -> {
                    if (pos >= source.length()) {
                        addError(startLine, startCol, "Unterminated string literal");
                        return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                    }

                    char ch = current();
                    if (ch == '"') {
                        advance(); // consume closing quote
                        state = StringState.ACCEPT;
                    } else if (ch == '\\') {
                        escapeLine = line;
                        escapeCol  = column;
                        advance(); // consume escape prefix
                        state = StringState.ESCAPE;
                    } else if (ch == '\n' || ch == '\r') {
                        errorLine = startLine;
                        errorCol  = startCol;
                        errorMessage = "Unterminated string literal";
                        state = StringState.ERROR;
                    } else {
                        advance();
                    }
                }

                case ESCAPE -> {
                    if (pos >= source.length()) {
                        addError(startLine, startCol, "Unterminated string literal");
                        return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                    }

                    char ch = current();
                    if (VALID_STRING_ESCAPES.contains(ch)) {
                        advance();
                        state = StringState.STRING_BODY;
                    } else if (ch == '\n' || ch == '\r') {
                        errorLine = startLine;
                        errorCol  = startCol;
                        errorMessage = "Unterminated string literal";
                        state = StringState.ERROR;
                    } else {
                        errorLine = escapeLine;
                        errorCol  = escapeCol;
                        errorMessage = "Invalid escape sequence '" + formatEscapeSequence(ch) + "'";
                        advance(); // consume the invalid escaped character
                        state = StringState.ERROR;
                    }
                }

                case ACCEPT -> {
                    return new Token(source.substring(start, pos), TokenType.STRING, startLine, startCol);
                }

                case ERROR -> {
                    // Error recovery only: consume the rest of the malformed
                    // literal up to the next quote or EOF. This state is not
                    // accepting and never produces a STRING token.
                    recoverMalformedString();
                    addError(errorLine, errorCol, errorMessage);
                    return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                }
            }
        }
    }

    /**
     * Explicit DFA for line and block comments.
     *
     * START -- '//' --> LINE_COMMENT_BODY -- newline/EOF --> ACCEPT
     * START -- '/*' --> BLOCK_COMMENT_BODY
     * BLOCK_COMMENT_BODY -- '*' --> BLOCK_COMMENT_STAR
     * BLOCK_COMMENT_STAR -- '/' --> ACCEPT
     * BLOCK_COMMENT_BODY/BLOCK_COMMENT_STAR -- EOF --> ERROR
     */
    private Token readCommentDfa() {
        int startLine = line;
        int startCol  = column;
        int start     = pos;

        CommentState state = CommentState.START;
        boolean blockComment = false;

        while (true) {
            switch (state) {
                case START -> {
                    if (pos >= source.length() || current() != '/') {
                        addError(startLine, startCol,
                                "Invalid DFA transition for COMMENT: expected '/' opener");
                        return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                    }

                    advance(); // consume first '/'

                    if (pos >= source.length()) {
                        addError(startLine, startCol,
                                "Invalid DFA transition for COMMENT: expected '/' or '*' after '/'");
                        return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                    }

                    if (current() == '/') {
                        advance(); // consume second '/'
                        state = CommentState.LINE_COMMENT_BODY;
                    } else if (current() == '*') {
                        advance(); // consume '*'
                        blockComment = true;
                        state = CommentState.BLOCK_COMMENT_BODY;
                    } else {
                        addError(startLine, startCol,
                                "Invalid DFA transition for COMMENT: expected '/' or '*' after '/'");
                        return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                    }
                }

                case LINE_COMMENT_BODY -> {
                    if (pos >= source.length() || current() == '\n') {
                        state = CommentState.ACCEPT;
                    } else {
                        advance();
                    }
                }

                case BLOCK_COMMENT_BODY -> {
                    if (pos >= source.length()) {
                        state = CommentState.ERROR;
                    } else if (current() == '*') {
                        advance();
                        state = CommentState.BLOCK_COMMENT_STAR;
                    } else {
                        advance();
                    }
                }

                case BLOCK_COMMENT_STAR -> {
                    if (pos >= source.length()) {
                        state = CommentState.ERROR;
                    } else if (current() == '/') {
                        advance();
                        state = CommentState.ACCEPT;
                    } else if (current() == '*') {
                        advance(); // stay in STAR to allow /***/
                    } else {
                        advance();
                        state = CommentState.BLOCK_COMMENT_BODY;
                    }
                }

                case ACCEPT -> {
                    if (blockComment) {
                        return new Token(source.substring(start, pos), TokenType.BLOCK_COMMENT, startLine, startCol);
                    }

                    // Existing behavior is preserved: line comments are skipped,
                    // not emitted into the token table.
                    return null;
                }

                case ERROR -> {
                    addError(startLine, startCol, "Unterminated block comment");
                    return new Token(source.substring(start, pos), TokenType.ERROR, startLine, startCol);
                }
            }
        }
    }

    /** Consumes a malformed string until a synchronizing quote or EOF. */
    private void recoverMalformedString() {
        while (pos < source.length()) {
            char ch = current();
            advance();
            if (ch == '"') break;
        }
    }

    /** Creates one ERROR token for a single invalid character and advances once. */
    private Token errorTokenAndAdvance(String message) {
        int errLine = line;
        int errCol  = column;
        String value = String.valueOf(current());
        addError(errLine, errCol, message);
        advance();
        return new Token(value, TokenType.ERROR, errLine, errCol);
    }

    /** Records a lexical error and flips the global error flag. */
    private void addError(int errLine, int errCol, String message) {
        hasError = true;
        errorMessages.add(String.format("Line %d, Col %d: %s", errLine, errCol, message));
    }

    /** Returns a display-safe escape sequence, including two visible backslashes. */
    private String formatEscapeSequence(char ch) {
        return "\\\\" + printableChar(ch);
    }

    /** Makes control characters readable in error messages. */
    private String printableChar(char ch) {
        return switch (ch) {
            case '\n' -> "\\n";
            case '\r' -> "\\r";
            case '\t' -> "\\t";
            case '\0' -> "EOF";
            default -> String.valueOf(ch);
        };
    }
}
