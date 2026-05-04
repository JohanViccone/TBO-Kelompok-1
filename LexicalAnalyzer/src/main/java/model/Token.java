package model;

import util.TokenType;

/**
 * Token.java
 * Represents a single token produced by the Lexer.
 * Each token holds:
 *   - value  : the raw text (lexeme) found in the source code
 *   - type   : the TokenType category it belongs to
 *   - line   : the source line where the token was found (1-based)
 *   - column : the source column where the token starts (1-based)
 */
public class Token {

    private final String    value;
    private final TokenType type;
    private final int       line;
    private final int       column;

    public Token(String value, TokenType type, int line, int column) {
        this.value  = value;
        this.type   = type;
        this.line   = line;
        this.column = column;
    }

    public String    getValue()     { return value; }
    public TokenType getType()      { return type; }
    public String    getTokenType() { return type.name(); }
    public int       getLine()      { return line; }
    public int       getColumn()    { return column; }

    @Override
    public String toString() {
        return String.format("Token{value='%s', type=%s, line=%d, col=%d}",
                value, type, line, column);
    }
}
