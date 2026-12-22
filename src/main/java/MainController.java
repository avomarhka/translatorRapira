import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainController {
    private static final Path file = Path.of("input.txt").toAbsolutePath();

    @FXML private TextArea sourceArea;
    @FXML private TextArea resultArea;
    @FXML private TableView<Row> idTable;
    @FXML private TableColumn<Row, Integer> idNumCol;
    @FXML private TableColumn<Row, String> idNameCol;
    @FXML private TableColumn<Row, String> idTypeCol;
    @FXML private TableView<Row> literalTable;
    @FXML private TableColumn<Row, Integer> litNumCol;
    @FXML private TableColumn<Row, String> litTextCol;
    @FXML private TableView<Row> wordTable;
    @FXML private TableColumn<Row, Integer> wordNumCol;
    @FXML private TableColumn<Row, String> wordTextCol;
    @FXML private TableView<Row> symbolTable;
    @FXML private TableColumn<Row, Integer> symNumCol;
    @FXML private TableColumn<Row, String> symTextCol;

    private Path currentFile = file;
    private Analyz analyz;
    private Semantics semantics;
    private String analyzedText;
    private boolean lexOk;
    private int syntaxCode = 1;
    private String syntaxError = "";

    @FXML
    private void initialize() {
        bind(idNumCol, idNameCol, idTypeCol);
        bind(litNumCol, litTextCol, null);
        bind(wordNumCol, wordTextCol, null);
        bind(symNumCol, symTextCol, null);
        fillStaticTables();
        sourceArea.setEditable(true);
        resultArea.setFont(Font.font("Consolas", 13));
        if (Files.isRegularFile(file)) {
            try {
                sourceArea.setText(Files.readString(file));
            } catch (Exception ex) {
                resultArea.setText(ex.getMessage());
            }
        }
    }

    @FXML
    private void onEdit(ActionEvent actionEvent) {
        sourceArea.setEditable(true);
        sourceArea.requestFocus();
    }

    @FXML
    private void onOpen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Открыть программу");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текст", "*.txt", "*.*"));
        if (currentFile.getParent() != null && Files.isDirectory(currentFile.getParent())) {
            chooser.setInitialDirectory(currentFile.getParent().toFile());
        }
        File file = chooser.showOpenDialog(sourceArea.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            currentFile = file.toPath();
            sourceArea.setText(Files.readString(currentFile));
            sourceArea.setEditable(true);
            resetAnalysis();
            resultArea.setText("Открыт файл " + currentFile);
        } catch (Exception ex) {
            resultArea.setText(ex.getMessage());
        }
    }

    @FXML
    private void onClear(ActionEvent actionEvent) {
        resultArea.clear();
        resetAnalysis();
    }

    @FXML
    private void onSave(ActionEvent actionEvent) {
        try {
            Files.writeString(currentFile, sourceArea.getText(), StandardCharsets.UTF_8);
            resultArea.setText("Текст сохранён: " + currentFile);
        } catch (Exception ex) {
            resultArea.setText(ex.getMessage());
        }
    }


    @FXML
    private void onLex(ActionEvent actionEvent) {
        resetAnalysis();
        String text = sourceArea.getText();
        analyz = new Analyz(text);
        Exception lexError = null;
        try {
            analyz.analyze();
        } catch (Exception ex) {
            lexError = ex;
        }
        analyzedText = text;
        lexOk = lexError == null;

        StringBuilder out = new StringBuilder();
        out.append("Токены\n");
        out.append(formatTokens(analyz.getTokens()));
        out.append("\nЛексические ошибки\n");
        out.append(lexError == null ? "Ошибок не обнаружено." : lexError.getMessage());
        resultArea.setText(out.toString());
        showLexTables();
    }

    @FXML
    private void onSyntax(ActionEvent actionEvent) {
        if (!readyForSyntax()) {
            return;
        }
        semantics = new Semantics();
        try {
            SintaxLR_Gener sintaxLR = new SintaxLR_Gener(analyz.getTokens(), semantics);
            syntaxCode = sintaxLR.sintaxLR();
            syntaxError = sintaxLR.getError();
        } catch (Exception ex) {
            syntaxCode = 1;
            syntaxError = ex.getMessage() == null ? "Синтаксическая ошибка." : ex.getMessage();
            resultArea.setText(syntaxError);
            return;
        }
        if (syntaxCode < 0) {
            if (semantics.getSemanticErrors().isEmpty()) {
                resultArea.setText("Синтаксических ошибок не обнаружено.");
            } else {
                StringBuilder out = new StringBuilder("Синтаксических ошибок не обнаружено.\n\nСемантические ошибки\n");
                semantics.getSemanticErrors().forEach(line -> out.append(line).append('\n'));
                resultArea.setText(out.toString());
            }
        } else {
            resultArea.setText(syntaxError);
        }
    }

    @FXML
    private void onTranslate(ActionEvent actionEvent) {
        if (!readyForSyntax()) {
            return;
        }

        StringBuilder out = new StringBuilder();
        if (syntaxCode >= 0) {
            resultArea.setText(syntaxError + " Выполнение трансляции невозможно.");
            return;
        }
        if (hasUndeclared()) {
            resultArea.setText(undeclaredMessage("Трансляция не выполнена."));
            return;
        }
        out.append("\nСемантические ошибки\n");
        if (semantics.getSemanticErrors().isEmpty()) {
            out.append("Ошибок не обнаружено.\n");
        } else {
            semantics.getSemanticErrors().forEach(line -> out.append(line).append('\n'));
        }
//        out.append("\nОбратная польская запись\n");
//        out.append(String.join(" ", semantics.getPolis()));
        out.append("\n\nПольская запись логических выражений\n");
        if (semantics.getLogicPolis().isEmpty()) {
            out.append("нет\n");
        } else {
            semantics.getLogicPolis().forEach(line -> out.append(line).append('\n'));
        }
        out.append("\nМатрица логических выражений\n");
        if (semantics.getMatrix().isEmpty()) {
            out.append("нет\n");
        } else {
            semantics.getMatrix().forEach(line -> out.append(line).append('\n'));
        }
        resultArea.setText(out.toString());
        showLexTables();
    }

    @FXML
    private void onGenerate(ActionEvent actionEvent) {
        if (!readyForSyntax()) {
            return;
        }

        if (syntaxCode >= 0) {
            resultArea.setText("Генерация не выполнена. " + syntaxError);
            return;
        }
        if (hasUndeclared()) {
            resultArea.setText(undeclaredMessage("Генерация не выполнена."));
            return;
        }
        Gener gener = new Gener();
        gener.generate(semantics.getPolis());
        StringBuilder out = new StringBuilder();
        if (!semantics.getSemanticErrors().isEmpty()) {
            out.append("Семантические ошибки\n");
            semantics.getSemanticErrors().forEach(line -> out.append(line).append('\n'));
            out.append('\n');
        }
        out.append("Байт-код\n");
        gener.getCode().forEach(line -> out.append(line).append('\n'));
        out.append("\nФайл: ").append(Path.of("byteCode.txt").toAbsolutePath());
        resultArea.setText(out.toString());
    }

    private String formatTokens(List<Token> tokens) {
        int width = 0;
        for (Token token : tokens) {
            width = Math.max(width, tokenLabel(token).length());
        }
        StringBuilder out = new StringBuilder();
        for (Token token : tokens) {
            String label = tokenLabel(token);
            out.append(label);
            out.append(" ".repeat(width - label.length()));
            out.append(": ").append(token.getValue()).append('\n');
        }
        return out.toString();
    }

    private String tokenLabel(Token token) {
        if (token.number > 0) {
            return token.type + "-" + token.number;
        }
        return String.valueOf(token.type);
    }

    private boolean hasUndeclared() {
        if (semantics == null) {
            return false;
        }
        for (String line : semantics.getSemanticErrors()) {
            if (line.contains("не объявлена")) {
                return true;
            }
        }
        return false;
    }

    private String undeclaredMessage(String action) {
        StringBuilder out = new StringBuilder(action);
        out.append("\n\nСемантические ошибки\n");
        semantics.getSemanticErrors().forEach(line -> out.append(line).append('\n'));
        return out.toString();
    }

    private boolean readyForSyntax() {
        if (!lexOk || analyz == null) {
            resultArea.setText("Сначала выполните лексический анализ. Разбор не запущен.");
            return false;
        }
        if (!sourceArea.getText().equals(analyzedText)) {
            resultArea.setText("Текст изменён. Снова нажмите «Лексика», затем «Синтаксис».");
            lexOk = false;
            semantics = null;
            return false;
        }
        return true;
    }

    private void resetAnalysis() {
        analyz = null;
        semantics = null;
        analyzedText = null;
        lexOk = false;
        syntaxCode = 1;
        idTable.getItems().clear();
        literalTable.getItems().clear();
    }

    private void showLexTables() {
        Map<String, String> types = new HashMap<>();
        if (semantics != null) types = semantics.getTablID();
        idTable.getItems().setAll(numbered(analyz.getIdentifiers(), types));
        literalTable.getItems().setAll(numbered(analyz.getLiterals(), new HashMap<>()));
    }

    private List<Row> numbered(Map<String, Integer> table, Map<String, String> extra) {
        List<Row> rows = new ArrayList<>();
        for (Map.Entry<String, Integer> row : table.entrySet()) {
            rows.add(new Row(row.getValue(), row.getKey(), extra.getOrDefault(row.getKey(), "")));
        }
        rows.sort(Comparator.comparingInt(Row::getNum));
        return rows;
    }

    private void fillStaticTables() {
        wordTable.getItems().setAll(dictionary(Token.SpecialWords));
        symbolTable.getItems().setAll(dictionary(Token.SpecialSymbols));
    }

    private List<Row> dictionary(Map<String, TokenType> table) {
        List<Row> rows = new ArrayList<>();
        for (Map.Entry<String, TokenType> entry : table.entrySet()) {
            rows.add(new Row(entry.getValue().ordinal() + 1, entry.getKey(), ""));
        }
        rows.sort(Comparator.comparingInt(Row::getNum));
        return rows;
    }

    private void bind(TableColumn<Row, Integer> num, TableColumn<Row, String> text, TableColumn<Row, String> extra) {
        num.setCellValueFactory(new PropertyValueFactory<>("num"));
        text.setCellValueFactory(new PropertyValueFactory<>("text"));
        if (extra != null) {
            extra.setCellValueFactory(new PropertyValueFactory<>("extra"));
        }
    }

    public static final class Row {
        private final int num;
        private final String text;
        private final String extra;

        public Row(int num, String text, String extra) {
            this.num = num;
            this.text = text;
            this.extra = extra;
        }

        public int getNum() { return num; }
        public String getText() { return text; }
        public String getExtra() { return extra; }
    }
}
