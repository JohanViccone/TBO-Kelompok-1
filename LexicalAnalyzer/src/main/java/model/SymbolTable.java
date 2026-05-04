package model;

import java.util.*;

/**
 * SymbolTable.java
 * Maintains a registry of every declared identifier encountered during
 * semantic analysis, and collects errors for duplicate declarations and
 * uses of undeclared variables.
 *
 * Usage
 * -----
 *   SymbolTable st = new SymbolTable();
 *   st.declare("x", "int", 2, 5);   // int x declared at line 2, col 5
 *   st.use("x", 4, 9);              // x referenced at line 4, col 9  → OK
 *   st.use("y", 5, 3);              // y never declared               → error
 *   st.declare("x", "int", 6, 1);   // second declaration of x        → error
 */
public class SymbolTable {

    /** Insertion-ordered map so the table displays in declaration order. */
    private final Map<String, SymbolEntry> table = new LinkedHashMap<>();

    /** Accumulated semantic error messages. */
    private final List<String> errors = new ArrayList<>();

    // ── Public API ─────────────────────────────────────────────────────────

    /**
     * Records a variable declaration.
     * If the name was already declared, marks it as DUPLICATE and records an error.
     */
    public void declare(String name, String type, int line, int col) {
        if (table.containsKey(name)) {
            SymbolEntry existing = table.get(name);
            existing.setDuplicate(true);
            errors.add(String.format(
                "Line %d, Col %d: Duplicate declaration of '%s'  (first declared at line %d, col %d)",
                line, col, name, existing.getDeclareLine(), existing.getDeclareColumn()));
        } else {
            table.put(name, new SymbolEntry(name, type, line, col));
        }
    }

    /**
     * Records a variable usage.
     * Increments the usage counter if declared; otherwise records an "undeclared" error.
     */
    public void use(String name, int line, int col) {
        if (table.containsKey(name)) {
            table.get(name).incrementUsage();
        } else {
            errors.add(String.format(
                "Line %d, Col %d: Undeclared variable '%s'", line, col, name));
        }
    }

    /** Returns all symbol entries in declaration order. */
    public Collection<SymbolEntry> getEntries() {
        return Collections.unmodifiableCollection(table.values());
    }

    /** Returns the accumulated semantic error messages. */
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /** Returns true if any semantic errors were found. */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /** Resets the table (called before each analysis run). */
    public void clear() {
        table.clear();
        errors.clear();
    }

    /** Returns the total number of declared identifiers. */
    public int size() {
        return table.size();
    }
}
