package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import model.Lexer;
import model.SemanticAnalyzer;
import model.SymbolEntry;
import model.SymbolTable;
import model.Token;
import util.TokenType;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * MainController.java  (v2)
 * MVC Controller — wires the FXML view to the Lexer and SemanticAnalyzer models.
 *
 * New in v2
 * ---------
 *  • Tab 1 — Token List  : same as v1, plus a Column column.
 *  • Tab 2 — Symbol Table: shows all declared identifiers with their
 *    type, declaration position, usage count, and status (OK / DUPLICATE).
 *  • Semantic errors (undeclared variables, duplicate declarations) are
 *    shown in the semanticErrorLabel below the symbol table.
 */
public class MainController implements Initializable {

    // ── FXML controls — Token tab ──────────────────────────────────────────

    @FXML private TextArea  inputArea;
    @FXML private TableView<Token> tokenTable;
    @FXML private TableColumn<Token, String>  colLexeme;
    @FXML private TableColumn<Token, String>  colType;
    @FXML private TableColumn<Token, Integer> colLine;
    @FXML private TableColumn<Token, Integer> colColumn;
    @FXML private Label statusLabel;
    @FXML private Label counterLabel;

    // ── FXML controls — Symbol Table tab ──────────────────────────────────

    @FXML private TableView<SymbolEntry>        symbolTable;
    @FXML private TableColumn<SymbolEntry, String>  colSymName;
    @FXML private TableColumn<SymbolEntry, String>  colSymType;
    @FXML private TableColumn<SymbolEntry, String>  colSymDeclaredAt;
    @FXML private TableColumn<SymbolEntry, Integer> colSymUsages;
    @FXML private TableColumn<SymbolEntry, String>  colSymStatus;
    @FXML private Label semanticErrorLabel;

    // ── Models ─────────────────────────────────────────────────────────────

    private final Lexer            lexer    = new Lexer();
    private final SemanticAnalyzer semantic = new SemanticAnalyzer();

    private final ObservableList<Token>       tokenData  = FXCollections.observableArrayList();
    private final ObservableList<SymbolEntry> symbolData = FXCollections.observableArrayList();

    // ── Initializable ──────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // ── Token table columns ──────────────────────────────────────────
        colLexeme.setCellValueFactory(new PropertyValueFactory<>("value"));
        colType  .setCellValueFactory(new PropertyValueFactory<>("tokenType"));
        colLine  .setCellValueFactory(new PropertyValueFactory<>("line"));
        colColumn.setCellValueFactory(new PropertyValueFactory<>("column"));
        tokenTable.setItems(tokenData);

        // Highlight lexical error rows in red
        tokenTable.setRowFactory(tv -> new TableRow<Token>() {
            @Override
            protected void updateItem(Token token, boolean empty) {
                super.updateItem(token, empty);
                getStyleClass().removeAll("error-row");
                if (!empty && token != null
                        && (token.getType() == TokenType.UNKNOWN || token.getType() == TokenType.ERROR)) {
                    getStyleClass().add("error-row");
                }
            }
        });

        tokenTable.setPlaceholder(new Label("Enter source code above and click  ▶  Analyze"));

        // ── Symbol table columns ─────────────────────────────────────────
        colSymName      .setCellValueFactory(new PropertyValueFactory<>("name"));
        colSymType      .setCellValueFactory(new PropertyValueFactory<>("declaredType"));
        colSymDeclaredAt.setCellValueFactory(new PropertyValueFactory<>("declaredAt"));
        colSymUsages    .setCellValueFactory(new PropertyValueFactory<>("usageCount"));
        colSymStatus    .setCellValueFactory(new PropertyValueFactory<>("status"));
        symbolTable.setItems(symbolData);

        // Highlight DUPLICATE symbol rows in orange
        symbolTable.setRowFactory(tv -> new TableRow<SymbolEntry>() {
            @Override
            protected void updateItem(SymbolEntry entry, boolean empty) {
                super.updateItem(entry, empty);
                getStyleClass().removeAll("duplicate-row");
                if (!empty && entry != null && entry.isDuplicate()) {
                    getStyleClass().add("duplicate-row");
                }
            }
        });

        symbolTable.setPlaceholder(new Label("Run analysis to populate the symbol table"));

        // ── Pre-fill sample program ──────────────────────────────────────
        inputArea.setText(
            "/* ── Advanced Sample Program ── */\n" +
            "int x = 10;\n" +
            "float pi = 3.14;\n" +
            "bool active = true;\n" +
            "string name = \"hello\";\n" +
            "\n" +
            "// Arithmetic and comparison\n" +
            "int result = x + 5;\n" +
            "if (result >= 10 && active) {\n" +
            "    print result;\n" +
            "}\n" +
            "\n" +
            "// ⚠ Duplicate declaration\n" +
            "int x = 99;\n" +
            "\n" +
            "// ⚠ Undeclared variable\n" +
            "int total = x + y;\n"
        );

        setStatus("Ready — press  ▶  Analyze to begin.", false);
    }

    // ── Button handlers ────────────────────────────────────────────────────

    @FXML
    private void handleAnalyze() {
        String source = inputArea.getText();

        if (source == null || source.isBlank()) {
            setStatus("⚠  Input is empty. Please enter some source code.", true);
            tokenData.clear();
            symbolData.clear();
            counterLabel.setText("");
            semanticErrorLabel.setText("");
            return;
        }

        // ── 1. Lexical analysis ──────────────────────────────────────────
        List<Token> tokens = lexer.tokenize(source);
        tokenData.setAll(tokens);
        counterLabel.setText(tokens.size() + " token(s) found");

        // ── 2. Semantic analysis ─────────────────────────────────────────
        // Avoid cascading semantic errors when lexical DFA validation already failed.
        SymbolTable table;
        if (lexer.hasErrors()) {
            table = new SymbolTable();
            symbolData.clear();
        } else {
            table = semantic.analyze(tokens);
            symbolData.setAll(table.getEntries());
        }

        // ── 3. Update error/detail label ─────────────────────────────────
        if (lexer.hasErrors()) {
            String lexErrors = String.join("\n", lexer.getErrorMessages());
            semanticErrorLabel.setText("⚠  Lexical errors:\n" + lexErrors);
            semanticErrorLabel.getStyleClass().removeAll("sem-ok", "sem-error");
            semanticErrorLabel.getStyleClass().add("sem-error");
        } else if (table.hasErrors()) {
            String semErrors = String.join("\n", table.getErrors());
            semanticErrorLabel.setText("⚠  Semantic errors:\n" + semErrors);
            semanticErrorLabel.getStyleClass().removeAll("sem-ok", "sem-error");
            semanticErrorLabel.getStyleClass().add("sem-error");
        } else if (table.size() > 0) {
            semanticErrorLabel.setText("✔  " + table.size() + " symbol(s) — no semantic errors.");
            semanticErrorLabel.getStyleClass().removeAll("sem-ok", "sem-error");
            semanticErrorLabel.getStyleClass().add("sem-ok");
        } else {
            semanticErrorLabel.setText("No identifiers declared.");
            semanticErrorLabel.getStyleClass().removeAll("sem-ok", "sem-error");
        }

        // ── 4. Update global status bar ──────────────────────────────────
        boolean anyError = lexer.hasErrors() || table.hasErrors();
        if (anyError) {
            StringBuilder sb = new StringBuilder("✖  Issues found —");
            if (lexer.hasErrors()) sb.append("  Lexer: ").append(lexer.getErrorMessages().size()).append(" error(s)");
            if (table.hasErrors()) sb.append("  |  Semantics: ").append(table.getErrors().size()).append(" error(s)");
            setStatus(sb.toString(), true);
        } else {
            setStatus("✔  Analysis complete — " + tokens.size() + " token(s), "
                    + table.size() + " symbol(s). No errors.", false);
        }
    }

    @FXML
    private void handleClear() {
        inputArea.clear();
        tokenData.clear();
        symbolData.clear();
        counterLabel.setText("");
        semanticErrorLabel.setText("");
        setStatus("Cleared — enter new source code and click  ▶  Analyze.", false);
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("error-status", "ok-status");
        statusLabel.getStyleClass().add(isError ? "error-status" : "ok-status");
    }
}
