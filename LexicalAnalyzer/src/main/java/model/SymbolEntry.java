package model;

/**
 * SymbolEntry.java
 * Represents one record inside the Symbol Table.
 *
 * Each entry tracks:
 *   - name          : identifier lexeme (e.g. "x", "counter")
 *   - declaredType  : the data-type keyword used in the declaration ("int", "float", …)
 *   - declareLine   : source line of the declaration
 *   - declareColumn : source column of the declaration
 *   - usageCount    : number of times the identifier is used after declaration
 *   - isDuplicate   : true when the same name is declared more than once
 */
public class SymbolEntry {

    private final String name;
    private final String declaredType;
    private final int    declareLine;
    private final int    declareColumn;
    private       int    usageCount  = 0;
    private       boolean isDuplicate = false;

    public SymbolEntry(String name, String declaredType, int declareLine, int declareColumn) {
        this.name          = name;
        this.declaredType  = declaredType;
        this.declareLine   = declareLine;
        this.declareColumn = declareColumn;
    }

    // ── Getters (PropertyValueFactory naming convention) ───────────────────

    public String  getName()         { return name; }
    public String  getDeclaredType() { return declaredType; }
    public int     getDeclareLine()  { return declareLine; }
    public int     getDeclareColumn(){ return declareColumn; }
    public int     getUsageCount()   { return usageCount; }
    public boolean isDuplicate()     { return isDuplicate; }

    /** Returns "line:col" for display in the Declared At column. */
    public String getDeclaredAt() {
        return declareLine + " : " + declareColumn;
    }

    /**
     * Returns a human-readable status for the Status column.
     * Shown with emoji to stand out visually in the table.
     */
    public String getStatus() {
        return isDuplicate ? "⚠  DUPLICATE" : "✔  OK";
    }

    // ── Mutators ───────────────────────────────────────────────────────────

    public void incrementUsage() { usageCount++; }

    public void setDuplicate(boolean flag) { isDuplicate = flag; }

    @Override
    public String toString() {
        return String.format("SymbolEntry{name='%s', type=%s, line=%d, col=%d, uses=%d, dup=%b}",
                name, declaredType, declareLine, declareColumn, usageCount, isDuplicate);
    }
}
