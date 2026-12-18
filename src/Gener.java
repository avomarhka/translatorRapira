import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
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
    private int powLab = 0;
    private int logicLab = 0;
    private String currentVar;
    private List<String> condBuf;

    public Gener() {
        file = new File("F:\\projectsIdea\\translator\\byteCode.txt");
    }

    public List<String> getCode() {
        return code;
    }

    public void generate(List<String> polis) {
        code.clear();
        depth = 0;
        maxDepth = 0;
        slotLabel = 1;
        powLab = 0;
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
                    translateLogic(condBuf, elm.substring(3).trim());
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
            else if (elm.equals("**")) emitPow();
            else if (elm.equals("+") || elm.equals("-") || elm.equals("*") || elm.equals("/") || elm.equals("//")) L9(elm);
            else if (!elm.equals(";")) L10(elm);
        }

        try (FileWriter writer = new FileWriter(file)) {
            for (String line : code) {
                writer.write(line);
                writer.write("\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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

    private void emitPow() {
        int exp = slotLabel++;
        int base = slotLabel++;
        int res = slotLabel++;
        int loop = powLab++;
        int nonpos = powLab++;
        int done = powLab++;

        code.add("istore " + exp);
        code.add("istore " + base);
        code.add("iconst_1");
        code.add("istore " + res);
        code.add("P" + loop + ":");
        code.add("iload " + exp);
        code.add("ifle P" + nonpos);
        code.add("iload " + res);
        code.add("iload " + base);
        code.add("imul");
        code.add("istore " + res);
        code.add("iload " + exp);
        code.add("iconst_1");
        code.add("isub");
        code.add("istore " + exp);
        code.add("goto P" + loop);
        code.add("P" + nonpos + ":");
        code.add("iload " + exp);
        code.add("ifeq P" + done);
        code.add("iconst_0");
        code.add("istore " + res);
        code.add("P" + done + ":");
        code.add("iload " + res);
        depth--;
        if (depth > maxDepth) maxDepth = depth;
    }

    private void L10(String var) {
        code.add("iload " + slot(var));
        depth++;
        if (depth > maxDepth) maxDepth = depth;
    }

    private void translateLogic(List<String> expr, String elseLab) {
        Deque<BoolExpr> stack = new ArrayDeque<>();
        for (String token : expr) {
            if (token.equals("не")) {
                stack.push(BoolExpr.op("не", null, stack.pop()));
            } else if (isLogicOp(token)) {
                BoolExpr right = stack.pop();
                BoolExpr left = stack.pop();
                stack.push(BoolExpr.op(token, left, right));
            } else {
                stack.push(BoolExpr.atom(token));
            }
        }
        BoolExpr root = stack.isEmpty() ? BoolExpr.atom("0") : stack.pop();
        emitCond(root, "L" + elseLab, true);
    }

    private boolean isLogicOp(String token) {
        return token.equals("и") || token.equals("или") || token.equals("=") || token.equals("/=")
                || token.equals("<") || token.equals("<=") || token.equals(">") || token.equals(">=");
    }

    private void emitCond(BoolExpr expr, String lab, boolean ifFalse) {
        if (expr.op == null) {
            loadAtom(expr.atom);
            code.add((ifFalse ? "ifeq " : "ifne ") + lab);
            depth--;
            return;
        }
        if (expr.op.equals("не")) {
            emitCond(expr.right, lab, !ifFalse);
        } else if (expr.op.equals("и")) {
            if (ifFalse) {
                emitCond(expr.left, lab, true);
                emitCond(expr.right, lab, true);
            } else {
                String miss = "B" + logicLab++;
                emitCond(expr.left, miss, true);
                emitCond(expr.right, lab, false);
                code.add(miss + ":");
            }
        } else if (expr.op.equals("или")) {
            if (ifFalse) {
                String hit = "B" + logicLab++;
                emitCond(expr.left, hit, false);
                emitCond(expr.right, lab, true);
                code.add(hit + ":");
            } else {
                emitCond(expr.left, lab, false);
                emitCond(expr.right, lab, false);
            }
        } else {
            loadCondValue(expr.left);
            loadCondValue(expr.right);
            code.add(cmp(expr.op, ifFalse) + " " + lab);
            depth -= 2;
        }
    }

    // Вложенное сравнение оставляет на стеке 1 или 0, чтобы его можно было сравнить дальше.
    private void loadCondValue(BoolExpr expr) {
        if (expr.op == null) {
            loadAtom(expr.atom);
            return;
        }
        String no = "B" + logicLab++;
        String yes = "B" + logicLab++;
        emitCond(expr, no, true);
        code.add("iconst_1");
        depth++;
        if (depth > maxDepth) maxDepth = depth;
        code.add("goto " + yes);
        code.add(no + ":");
        code.add("iconst_0");
        code.add(yes + ":");
    }

    private void loadAtom(String atom) {
        if (atom != null && atom.matches("-?\\d+")) L2(atom);
        else L10(atom);
    }

    private String cmp(String op, boolean ifFalse) {
        if (!ifFalse) {
            if (op.equals("=")) op = "/=";
            else if (op.equals("/=")) op = "=";
            else if (op.equals("<")) op = ">=";
            else if (op.equals("<=")) op = ">";
            else if (op.equals(">")) op = "<=";
            else op = "<";
        }
        if (op.equals("=")) return "if_icmpne";
        if (op.equals("/=")) return "if_icmpeq";
        if (op.equals("<")) return "if_icmpge";
        if (op.equals("<=")) return "if_icmpgt";
        if (op.equals(">")) return "if_icmple";
        return "if_icmplt";
    }

    private static final class BoolExpr {
        final String op;
        final String atom;
        final BoolExpr left;
        final BoolExpr right;

        private BoolExpr(String op, String atom, BoolExpr left, BoolExpr right) {
            this.op = op;
            this.atom = atom;
            this.left = left;
            this.right = right;
        }

        static BoolExpr atom(String atom) {
            return new BoolExpr(null, atom, null, null);
        }

        static BoolExpr op(String op, BoolExpr left, BoolExpr right) {
            return new BoolExpr(op, null, left, right);
        }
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
