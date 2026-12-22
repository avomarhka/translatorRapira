import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Gener {
    private final File file;
    private final List<String> code = new ArrayList<>();
    private final Map<String, Integer> slots = new HashMap<>();
    private int depth = 0;
    private int maxDepth = 0;
    private int slotLabel = 1;
    private int logicLab = 0;
    private String currentVar;
    private List<String> condBuf;

    public Gener() {
        file = new File("byteCode.txt");
    }

    public List<String> getCode() {
        return code;
    }

    public void generate(List<String> polis) {
        code.clear();
        depth = 0;
        maxDepth = 0;
        slotLabel = 1;
        logicLab = 0;
        condBuf = null;
        slots.clear();

        for (String elm : polis) {
            if (elm == null || elm.isEmpty()) continue;

            if (elm.equals("cond")) {
                condBuf = new ArrayList<>();
                continue;
            }
            if (condBuf != null) {
                if (elm.startsWith("jf ")) {
                    emitCond(condBuf, condBuf.size() - 1, "L" + elm.substring(3).trim(), true);
                    condBuf = null;
                } else {
                    condBuf.add(elm);
                }
                continue;
            }

            if (elm.equals("_start")) L0();
            else if (elm.equals("_end")) L1();
            else if (elm.equals("s2i")) code.add("s2i");
            else if (elm.startsWith("if_icmp")) {
                code.add(elm);
                depth -= 2;
            } else if (elm.startsWith("ifeq ") || elm.startsWith("ifne ")) {
                code.add(elm);
                depth--;
            }
            else if (elm.startsWith("goto ")) code.add("goto L" + elm.substring(5));
            else if (elm.startsWith("lbl ")) code.add("L" + elm.substring(4) + ":");
            else if (elm.matches("-?\\d+")) L2(elm);
            else if (elm.equals(":=") || elm.equals("=")) L3();
            else if (elm.startsWith("@")) currentVar = elm.substring(1);
            else if (elm.equals("+") || elm.equals("-") || elm.equals("*") || elm.equals("/") || elm.equals("//")) L9(elm);
            else if (!elm.equals(";")) L10(elm);
        }

        List<String> formatted = formatCode(code);
        code.clear();
        code.addAll(formatted);

        try (FileWriter writer = new FileWriter(file)) {
            for (String line : code) {
                writer.write(line);
                writer.write("\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> formatCode(List<String> raw) {
        List<String> out = new ArrayList<>();
        int i = 0;
        if (!raw.isEmpty() && raw.get(0).startsWith("public static main")) {
            out.add("public static main(");
            out.add("[Ljava/lang/String;)V");
            i = 1;
        }
        int labelWidth = 2;
        for (int k = i; k < raw.size(); k++) {
            String line = raw.get(k);
            if (line.endsWith(":")) {
                labelWidth = Math.max(labelWidth, line.length() - 1);
            }
        }
        String indent = " ".repeat(labelWidth + 2);
        while (i < raw.size()) {
            String line = raw.get(i);
            if (line.endsWith(":")) {
                String label = line.substring(0, line.length() - 1);
                if (i + 1 < raw.size() && !raw.get(i + 1).endsWith(":")) {
                    out.add(padLabel(label, labelWidth) + "  " + raw.get(i + 1).toUpperCase());
                    i += 2;
                } else {
                    out.add(label);
                    i++;
                }
            } else {
                out.add(indent + line.toUpperCase());
                i++;
            }
        }
        return out;
    }

    private String padLabel(String label, int width) {
        return label + " ".repeat(Math.max(0, width - label.length()));
    }

    private void L0() {
        code.add("public static main([Ljava/lang/String;)V");
    }

    private void L1() {
        code.add("return");
        code.add("MAXSTACK = " + Math.max(maxDepth, 1));
        code.add("MAXLOCALS = " + Math.max(slotLabel, 1));
    }

    private void L2(String lit) {
        int v = Integer.parseInt(lit);
        if (v == -1) code.add("iconst_m1");
        else if (v >= 0 && v <= 5) code.add("iconst_" + v);
        else if (v >= -128 && v <= 127) code.add("bipush " + v);
        else if (v >= -32768 && v <= 32767) code.add("sipush " + v);
        else code.add("ldc " + v);
        depth++;
        if (depth > maxDepth) maxDepth = depth;
    }

    private void L3() {
        code.add("istore " + slot(currentVar));
        depth--;
    }

    private void L9(String op) {
        switch (op) {
            case "+":  code.add("iadd"); break;
            case "-":  code.add("isub"); break;
            case "*":  code.add("imul"); break;
            case "/":
            case "//": code.add("idiv"); break;
            default:   code.add("nop"); break;
        }
        depth--;
    }

    private void L10(String var) {
        code.add("iload " + slot(var));
        depth++;
        if (depth > maxDepth) maxDepth = depth;
    }

    // Начало подвыражения
    private int startOf(List<String> expr, int end) {
        String token = expr.get(end);
        if (token.equals("не")) return startOf(expr, end - 1);
        if (isLogicOp(token)) return startOf(expr, startOf(expr, end - 1) - 1);
        return end;
    }

    private boolean isLogicOp(String token) {
        return token.equals("и") || token.equals("или") || token.equals("=") || token.equals("/=")
                || token.equals("<") || token.equals("<=") || token.equals(">") || token.equals(">=");
    }

    private void emitCond(List<String> expr, int end, String lab, boolean ifFalse) {
        String token = expr.get(end);
        if (token.equals("не")) {
            emitCond(expr, end - 1, lab, !ifFalse);
            return;
        }
        if (isLogicOp(token)) {
            int rightEnd = end - 1;
            int leftEnd = startOf(expr, rightEnd) - 1;
            if (token.equals("и") || token.equals("или")) {
                boolean and = token.equals("и");
                if (and == ifFalse) {
                    emitCond(expr, leftEnd, lab, and);
                    emitCond(expr, rightEnd, lab, and);
                } else {
                    String skip = "B" + logicLab++;
                    emitCond(expr, leftEnd, skip, and);
                    emitCond(expr, rightEnd, lab, !and);
                    code.add(skip + ":");
                }
                return;
            }
            for (int partEnd : new int[] {leftEnd, rightEnd}) {
                String part = expr.get(partEnd);
                if (!part.equals("не") && !isLogicOp(part)) {
                    if (part.matches("-?\\d+")) L2(part);
                    else L10(part);
                } else {
                    String no = "B" + logicLab++;
                    String yes = "B" + logicLab++;
                    emitCond(expr, partEnd, no, true);
                    code.add("iconst_1");
                    depth++;
                    if (depth > maxDepth) maxDepth = depth;
                    code.add("goto " + yes);
                    code.add(no + ":");
                    code.add("iconst_0");
                    code.add(yes + ":");
                }
            }
            String jump;
            if (ifFalse) {
                if (token.equals("=")) jump = "if_icmpne";
                else if (token.equals("/=")) jump = "if_icmpeq";
                else if (token.equals("<")) jump = "if_icmpge";
                else if (token.equals("<=")) jump = "if_icmpgt";
                else if (token.equals(">")) jump = "if_icmple";
                else jump = "if_icmplt";
            } else {
                if (token.equals("=")) jump = "if_icmpeq";
                else if (token.equals("/=")) jump = "if_icmpne";
                else if (token.equals("<")) jump = "if_icmplt";
                else if (token.equals("<=")) jump = "if_icmple";
                else if (token.equals(">")) jump = "if_icmpgt";
                else jump = "if_icmpge";
            }
            code.add(jump + " " + lab);
            depth -= 2;
            return;
        }
        if (token.matches("-?\\d+")) L2(token);
        else L10(token);
        code.add((ifFalse ? "ifeq " : "ifne ") + lab);
        depth--;
    }

    private int slot(String var) {
        Integer s = slots.get(var);
        if (s == null) {
            s = slotLabel;
            slots.put(var, s);
            slotLabel++;
        }
        return s;
    }
}
