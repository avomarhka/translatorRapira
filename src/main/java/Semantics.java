import java.util.*;

public class Semantics {
    Deque<String> operandy;
    Deque<String> operacii;
    Deque<String> elseLabs;
    Deque<String> endLabs;
    String tip;
    String tipTek;
    int metka;
    Map<String, String> tablID;
    List<String> semanticErrors = new ArrayList<>();
    List<String> matrix;
    List<String> polis;
    List<String> logicPolis;
    List<String> tek;

    private static final Map<String, Integer> PRIO = new HashMap<>();
    static {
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
    }

    public Semantics() {
        operandy = new ArrayDeque<>();
        operacii = new ArrayDeque<>();
        elseLabs = new ArrayDeque<>();
        endLabs = new ArrayDeque<>();
        tablID = new HashMap<>();
        matrix = new ArrayList<>();
        polis = new ArrayList<>();
        logicPolis = new ArrayList<>();
        tek = new ArrayList<>();
    }

    public List<String> getSemanticErrors() { return semanticErrors; }
    public List<String> getMatrix() { return matrix; }
    public List<String> getPolis() { return polis; }
    public List<String> getLogicPolis() { return logicPolis; }
    public Map<String, String> getTablID() { return tablID; }

    public void startProgram() {
        polis.add("_start");
    }

    public void endProgram() {
        polis.add("_end");
    }

    public void D1(Token t) {
        tip = t.getValue();
    }

    public void D2(Token t) {
        String name = t.getValue();
        if (tablID.containsKey(name)) {
            semanticErrors.add("Error: Переменная '" + name + "' уже объявлена с типом " + tablID.get(name));
        } else {
            tablID.put(name, tip);
        }
    }

    public void D4() {
        String elseLab = String.valueOf(metka++);
        elseLabs.push(elseLab);
        if (tek.isEmpty()) tek.add("0");
        logicPolis.add(String.join(" ", tek));
        polis.add("cond");
        polis.addAll(tek);
        polis.add("jf " + elseLab);
        tek.clear();
        operandy.clear();
        operacii.clear();
    }

    public void emitInache() {
        if (elseLabs.isEmpty() || elseLabs.peek().isEmpty()) return;
        String elseLab = elseLabs.pop();
        polis.add("lbl " + elseLab);
        elseLabs.push("");
    }

    public void D5() {
        String endLab = String.valueOf(metka++);
        endLabs.push(endLab);
        polis.add("goto " + endLab);
    }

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
            pushOperand("0", "целое");
        } else {
            pushOperand(name, tablID.get(name));
        }
    }

    public void D8(Token t) {
        pushOperand(t.getValue(), typeOf(t.getValue()));
    }

    public void D9(Token t) {
        String var = t.getValue();
        polis.addAll(tek);
        if (!tablID.containsKey(var)) {
            semanticErrors.add("Error: Переменная '" + var + "' не объявлена");
        } else if ("целое".equals(tablID.get(var)) && "короткое".equals(tipTek)) {
            polis.add("s2i");
        }
        polis.add("@" + var);
        polis.add(":=");
        tek.clear();
        operandy.clear();
        operacii.clear();
    }

    public void endLogic() {
        op("$");
    }

    public void op(String operand) {
        if (operand.equals(")")) {
            while (!operacii.isEmpty() && !operacii.peek().equals("(")) reduce();
            operacii.pop();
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
            if (top >= incoming) reduce();
            else break;
        }
        operacii.push(operand);
    }

    public void reduce() {
        if (operacii.isEmpty() || operandy.isEmpty()) {
            semanticErrors.add("Error: недостаточно операндов для свёртки");
            return;
        }
        String znak = operacii.pop();
        String right = operandy.pop();
        String left = "_";
        if (!znak.equals("не")) {
            if (operandy.isEmpty()) {
                semanticErrors.add("Error: недостаточно операндов для свёртки '" + znak + "'");
                return;
            }
            left = operandy.pop();
        }
        if (isLogic(znak)) {
            matrix.add("(" + znak + "," + left + "," + right + ")");
        } else {
            String lt = typeOf(left);
            String rt = typeOf(right);
            if (lt.equals(rt)) tipTek = lt;
            else tipTek = "целое";
        }
        tek.add(znak);
        operandy.push(znak);
    }

    private void pushOperand(String value, String type) {
        operandy.push(value);
        tek.add(value);
        tipTek = type;
    }

    private boolean isLogic(String op) {
        return op.equals("не") || op.equals("и") || op.equals("или")
                || op.equals("=") || op.equals("/=")
                || op.equals("<") || op.equals("<=")
                || op.equals(">") || op.equals(">=");
    }

    private String typeOf(String operand) {
        if (operand != null && tablID.containsKey(operand)) return tablID.get(operand);
        if (operand != null && operand.matches("-?\\d+")) {
            long v = Long.parseLong(operand);
            if (v >= -32768 && v <= 32767) return "короткое";
        }
        return "целое";
    }
}
