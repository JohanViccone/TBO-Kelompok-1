package util;

/**
 * TokenType.java
 * Defines all possible token categories recognized by the Lexical Analyzer.
 */
public enum TokenType {

    /** Reserved words: int, float, bool, string, if, else, while, return, print, true, false */
    KEYWORD,

    /** User-defined names: [a-zA-Z_][a-zA-Z0-9_]* */
    IDENTIFIER,

    /** Integer literals: [0-9]+ */
    NUMBER,

    /** Floating-point literals: [0-9]+.[0-9]+ */
    FLOAT,

    /** String literals: "..." */
    STRING,

    /** Arithmetic / assignment operators: = + - * / % */
    OPERATOR,

    /** Comparison operators: == != < <= > >= */
    COMPARISON_OP,

    /** Logical operators: && || ! */
    LOGICAL_OP,

    /** Punctuation symbols: ; ( ) { } , [ ] */
    DELIMITER,

    /** Block comments: /* ... *&#47; */
    BLOCK_COMMENT,

    /** Lexical/DFA errors, e.g. unterminated string or block comment */
    ERROR,

    /** Anything the lexer cannot classify */
    UNKNOWN
}
