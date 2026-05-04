package model;

import util.TokenType;

import java.util.List;
import java.util.Set;

/**
 * SemanticAnalyzer.java
 * Performs a single-pass semantic analysis over the token list produced
 * by the Lexer to:
 *
 *   1. Build a Symbol Table by detecting declaration patterns.
 *   2. Detect duplicate variable declarations.
 *   3. Detect uses of undeclared variables.
 *
 * Declaration pattern recognised
 * ────────────────────────────────
 *   TYPE_KEYWORD  IDENTIFIER  …
 *   e.g.  int x = 10;
 *         float pi = 3.14;
 *         bool active = true;
 *         string name = "hello";
 *
 * Any IDENTIFIER token that does NOT immediately follow a type keyword
 * is treated as a variable usage and is verified against the symbol table.
 *
 * Limitations (acceptable for a mini-language)
 * ─────────────────────────────────────────────
 *   • No scope handling (all variables are in a single global scope).
 *   • Function parameters and return types are not analysed.
 *   • Array declarations are not specially handled.
 */
public class SemanticAnalyzer {

    /** Keywords that introduce a variable declaration. */
    private static final Set<String> TYPE_KEYWORDS = Set.of("int", "float", "bool", "string");

    /**
     * Walks the token list, builds the symbol table, and returns it.
     *
     * @param tokens ordered list of tokens from the Lexer
     * @return a populated SymbolTable (may contain errors)
     */
    public SymbolTable analyze(List<Token> tokens) {
        SymbolTable table = new SymbolTable();
        int i = 0;

        while (i < tokens.size()) {
            Token current = tokens.get(i);

            // ── Skip non-code tokens ─────────────────────────────────────
            if (current.getType() == TokenType.BLOCK_COMMENT) { i++; continue; }

            // ── Declaration: TYPE_KEYWORD  IDENTIFIER ────────────────────
            if (current.getType() == TokenType.KEYWORD
                    && TYPE_KEYWORDS.contains(current.getValue())) {

                // Look ahead (past any block comments) for an identifier
                int j = i + 1;
                while (j < tokens.size()
                       && tokens.get(j).getType() == TokenType.BLOCK_COMMENT) j++;

                if (j < tokens.size()
                        && tokens.get(j).getType() == TokenType.IDENTIFIER) {

                    Token idToken = tokens.get(j);
                    table.declare(idToken.getValue(),
                                  current.getValue(),
                                  idToken.getLine(),
                                  idToken.getColumn());
                    i = j + 1; // skip past the identifier
                    continue;
                }
            }

            // ── Usage: any IDENTIFIER not following a type keyword ────────
            if (current.getType() == TokenType.IDENTIFIER) {
                table.use(current.getValue(), current.getLine(), current.getColumn());
            }

            i++;
        }

        return table;
    }
}
