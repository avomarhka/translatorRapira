import java.util.*;

public class Semantics {
    Deque<String> operandy;
    Deque<String> operacii;
    Deque<String> elseLabs;
    Deque<String> endLabs;
    String tip;
    int metka;
    int temp;
    Map<String, String> tablID;
    Map<String, String> tempTypes;
    Map<String, String> logic;
    List<String> semanticErrors = new ArrayList<>();
    List<String> matrix;
    List<String> polis;
    List<String> logicPolis;

    private static final Map<String, Integer> PRIO = new HashMap<>();
    static {
        PRIO.put("(", 0);
        PRIO.put(")", 1);
        PRIO.put("или", 2);
        PRIO.put("и", 3);
        PRIO.put("не", 4);
        PRIO.put("=", 5);
        PRIO.put("/=", 5);
        PRIO.put("<", 5);
        PRIO.put("<=", 5);
        PRIO.put(">", 5);
        PRIO.put(">=", 5);
        PRIO.put("+", 6);
        PRIO.put("-", 6);
        PRIO.put("*", 7);
        PRIO.put("/", 7);
        PRIO.put("//", 7);
        PRIO.put("**", 8);
        PRIO.put("^", 8);
    }

    public Semantics() {
        operandy = new ArrayDeque<>();
        operacii = new ArrayDeque<>();
        elseLabs = new ArrayDeque<>();
        endLabs = new ArrayDeque<>();
        tablID = new HashMap<>();
        tempTypes = new HashMap<>();
        logic = new HashMap<>();
        matrix = new ArrayList<>();
        polis = new ArrayList<>();
        logicPolis = new ArrayList<>();
    }

    public List<String> getSemanticErrors() { return semanticErrors; }
    public List<String> getMatrix() { return matrix; }
    public List<String> getPolis() { return polis; }
    public List<String> getLogicPolis() { return logicPolis; }
    public Map<String, String> getTablID() { return tablID; }

    //Начало программы.
    public void startProgram() {
        polis.add("_start");
    }

    // Конец программы.
    public void endProgram() {
        polis.add("_end");
    }

    // Запоминает тип из объявления.
    public void D1(Token t) {
        tip = t.getValue();
    }

    //Заносит имя в таблицу, если его ещё нет.
    public void D2(Token t) {
        String name = t.getValue();
        if (tablID.containsKey(name)) {
            semanticErrors.add("Error: Переменная '" + name + "' уже объявлена с типом " + tablID.get(name));
        } else {
            tablID.put(name, tip);
        }
    }

    //Метка «иначе» и переход, если условие ложно.
    public int D4() {
        endLogic();
        String elseLab = String.valueOf(metka++);
        elseLabs.push(elseLab);
        String result = operandy.isEmpty() ? "0" : operandy.pop();
        List<String> shown = new ArrayList<>();
        emitLogic(result, shown, false);
        logicPolis.add(String.join(" ", shown));
        revealTemps(result, logicPolis, new HashSet<>());
        List<String> expr = new ArrayList<>();
        emitLogic(result, expr, true);
        polis.add("cond");
        polis.addAll(expr);
        polis.add("jf " + elseLab);
        operandy.clear();
        operacii.clear();
        return Integer.parseInt(elseLab);
    }

    // Метка «иначе». Повторный вызов ничего не делает.
    public void emitInache() {
        if (elseLabs.isEmpty() || elseLabs.peek().isEmpty()) return;
        String elseLab = elseLabs.pop();
        polis.add("lbl " + elseLab);
        elseLabs.push("");
    }

    // Прыжок через ветку «иначе» в конец если.
    public int D5() {
        String endLab = String.valueOf(metka++);
        endLabs.push(endLab);
        polis.add("goto " + endLab);
        return Integer.parseInt(endLab);
    }

    // Конец если. Без «иначе» метка иначе ставится здесь.
    public void D6() {
        if (endLabs.isEmpty() || elseLabs.isEmpty()) return;
        String endLab = endLabs.pop();
        String elseLab = elseLabs.pop();
        if (!elseLab.isEmpty()) {
            polis.add("lbl " + elseLab);
        }
        polis.add("lbl " + endLab);
    }


    public void D7(Token t) {
        String name = t.getValue();
        if (!tablID.containsKey(name)) {
            semanticErrors.add("Error: Переменная '" + name + "' не объявлена");
            operandy.push("?");
        } else {
            operandy.push(name);
        }
    }

    //Операнд-литерал.
    public void D8(Token t) {
        operandy.push(t.getValue());
    }

    // Присваивание
    public void D9(Token t) {
        String value = operandy.isEmpty() ? "?" : operandy.pop();
        String var = t.getValue();
        if (!tempTypes.containsKey(value)) load(value);

        if (!tablID.containsKey(var)) {
            semanticErrors.add("Error: Переменная '" + var + "' не объявлена");
        } else if ("целое".equals(tablID.get(var)) && "короткое".equals(typeOf(value))) {
            polis.add("s2i");
        }
        polis.add("@" + var);
        polis.add(":=");
        operandy.clear();
        operacii.clear();
    }

    //Конец выражения
    public void endLogic() {
        op("$");
    }

    public void op(String operand) {
        if (operand == null) return;
        if (operand.equals(")")) {
            while (!operacii.isEmpty() && !operacii.peek().equals("(")) reduce();
            if (!operacii.isEmpty() && operacii.peek().equals("(")) operacii.pop();
            else semanticErrors.add("Error: несбалансированные скобки (лишняя ')')");
            return;
        }
        if (operand.equals("(")) {
            operacii.push(operand);
            return;
        }
        if (operand.equals("$")) {
            while (!operacii.isEmpty()) reduce();
            return;
        }
        while (!operacii.isEmpty() && !operacii.peek().equals("(")) {
            int top = PRIO.getOrDefault(operacii.peek(), 0);
            int incoming = PRIO.getOrDefault(operand, 0);
            boolean right = operand.equals("**") || operand.equals("^") || operand.equals("не");
            if (top > incoming || (top == incoming && !right)) reduce();
            else break;
        }
        operacii.push(operand);
    }

    //арифметика пишется в полис, условие запоминается для перехода.
    public void reduce() {
        if (operacii.isEmpty()) {
            semanticErrors.add("Error: стек операций пуст при свёртке");
            return;
        }
        String op = operacii.pop();
        if (op.equals("(")) {
            semanticErrors.add("Error: несбалансированные скобки (лишняя '(')");
            return;
        }
        String left, right;
        if (op.equals("не")) {
            if (operandy.isEmpty()) {
                semanticErrors.add("Error: недостаточно операндов для унарной операции '" + op + "'");
                return;
            }
            right = operandy.pop();
            left = "_";
        } else {
            if (operandy.size() < 2) {
                semanticErrors.add("Error: недостаточно операндов для свёртки '" + op + "'");
                return;
            }
            right = operandy.pop();
            left = operandy.pop();
        }
        String result = "t" + (++temp);
        if (isLogic(op)) {
            matrix.add("(" + op + "," + left + "," + right + "," + result + ")");
        }
        if (op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/") || op.equals("//") || op.equals("**")) {
            load(left);
            load(right);
            polis.add(op);
            String wider = "целое".equals(typeOf(left)) || "целое".equals(typeOf(right)) ? "целое" : "короткое";
            tempTypes.put(result, wider);
        } else {
            logic.put(result, op + "|" + left + "|" + right);
        }
        operandy.push(result);
    }

    // expand = false оставляет временные имена (t1). expand = true раскрывает их для генератора.
    private void emitLogic(String node, List<String> out, boolean expand) {
        String rec = logic.get(node);
        if (rec == null) {
            out.add(node == null || node.equals("?") || node.equals("_") ? "0" : node);
            return;
        }
        String[] p = rec.split("\\|", -1);
        String op = p[0];
        String left = p[1];
        String right = p[2];
        if (expand) {
            if (!op.equals("не")) emitLogic(left, out, true);
            emitLogic(right, out, true);
        } else {
            if (!op.equals("не")) out.add(left == null || left.equals("_") ? "0" : left);
            out.add(right == null || right.equals("_") ? "0" : right);
        }
        out.add(op);
    }

    // Под строкой условия печатает, из чего состоит каждое временное имя.
    private void revealTemps(String node, List<String> lines, Set<String> seen) {
        String rec = logic.get(node);
        if (rec == null) return;
        String[] p = rec.split("\\|", -1);
        if (p[1] != null && logic.containsKey(p[1])) addReveal(p[1], lines, seen);
        if (p.length > 2 && p[2] != null && logic.containsKey(p[2])) addReveal(p[2], lines, seen);
    }

    private void addReveal(String temp, List<String> lines, Set<String> seen) {
        if (!seen.add(temp)) return;
        revealTemps(temp, lines, seen);
        List<String> body = new ArrayList<>();
        emitLogic(temp, body, false);
        lines.add(temp + ": " + String.join(" ", body));
    }

    private boolean isLogic(String op) {
        return op.equals("не") || op.equals("и") || op.equals("или")
                || op.equals("=") || op.equals("/=")
                || op.equals("<") || op.equals("<=")
                || op.equals(">") || op.equals(">=");
    }

    private void load(String operand) {
        if (operand == null || operand.equals("?") || operand.equals("_")) polis.add("0");
        else polis.add(operand);
    }

    private String typeOf(String operand) {
        if (operand != null && tablID.containsKey(operand)) return tablID.get(operand);
        if (operand != null && tempTypes.containsKey(operand)) return tempTypes.get(operand);
        if (operand != null && operand.matches("-?\\d{1,5}")) {
            long v = Long.parseLong(operand);
            if (v >= -32768 && v <= 32767) return "короткое";
        }
        return "целое";
    }
}
