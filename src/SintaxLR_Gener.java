import java.util.*;

public class SintaxLR_Gener {
    private final List<Token> tokens;
    private final Semantics semantics;
    int index = 0;
    Deque<Integer> sost;
    Deque<TokenType> razb;

    public SintaxLR_Gener(List<Token> tokens, Semantics semantics) {
        this.tokens = tokens;
        this.semantics = semantics;
        sost = new ArrayDeque<>(100);
        razb = new ArrayDeque<>(100);
        sost.push(0);
    }

    void sdvig() {
        razb.push(tokens.get(index).getType());
        index++;
    }

    void pereh(int num) {
        sost.push(num);
    }

    void priv(int kol, TokenType elem) {
        for (int i = 0; i < kol; i++) {
            sost.pop();
            razb.pop();
        }
        razb.push(elem);
    }

    int sintaxLR() {
        semantics.startProgram();

        while (true) {
            try {
            switch (sost.peek()) {
                case 0: {
                    if (razb.isEmpty()) sdvig();
                    else if (razb.peek() == TokenType.PROG) {
                        semantics.endProgram();
                        return -1;
                    }
                    else if (razb.peek() == TokenType.SPIS_OPIS) pereh(9);
                    else if (razb.peek() == TokenType.OPIS) pereh(3);
                    else if (razb.peek() == TokenType.TYPE) pereh(4);
                    else if (razb.peek() == TokenType.INT) pereh(1);
                    else if (razb.peek() == TokenType.SHORT) pereh(2);
                    else return sost.peek();
                    break;
                }

                case 1: {
                    if (razb.peek() == TokenType.INT) {
                        semantics.D1(tokens.get(index - 1));
                        priv(1, TokenType.TYPE);
                    }
                    else return sost.peek();
                    break;
                }

                case 2: {
                    if (razb.peek() == TokenType.SHORT) {
                        semantics.D1(tokens.get(index - 1));
                        priv(1, TokenType.TYPE);
                    }
                    else return sost.peek();
                    break;
                }

                case 3: {
                    if (razb.peek() == TokenType.OPIS) priv(1, TokenType.SPIS_OPIS);
                    else return sost.peek();
                    break;
                }

                case 4: {
                    if (razb.peek() == TokenType.TYPE) sdvig();
                    else if (razb.peek() == TokenType.SPIS_PER) pereh(6);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(5);
                    else return sost.peek();
                    break;
                }

                case 5: {
                    if (razb.peek() == TokenType.IDENTIFIER) {
                        semantics.D2(tokens.get(index - 1));
                        priv(1, TokenType.SPIS_PER);
                    }
                    else return sost.peek();
                    break;
                }

                case 6: {
                    if (razb.peek() == TokenType.SPIS_PER && tokens.get(index).getType() == TokenType.COMMA) {
                        sdvig();
                        pereh(7);
                    } else if (razb.peek() == TokenType.SPIS_PER && tokens.get(index).getType() == TokenType.SEMICOLON) {
                        priv(2, TokenType.OPIS);
                    } else {
                        return sost.peek();
                    }
                    break;
                }

                case 7: {
                    if (razb.peek() == TokenType.COMMA) sdvig();
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(8);
                    else return sost.peek();
                    break;
                }

                case 8: {
                    if (razb.peek() == TokenType.IDENTIFIER) {
                        semantics.D2(tokens.get(index - 1));
                        priv(3, TokenType.SPIS_PER);
                    }
                    else return sost.peek();
                    break;
                }

                case 9: {
                    if (razb.peek() == TokenType.SPIS_OPIS) sdvig();
                    else if (razb.peek() == TokenType.SEMICOLON) pereh(10);
                    else return sost.peek();
                    break;
                }

                case 10: {
                    if (razb.peek() == TokenType.SEMICOLON) sdvig();
                    else if (razb.peek() == TokenType.SPIS_OPER) pereh(71);
                    else if (razb.peek() == TokenType.OPIS) pereh(11);
                    else if (razb.peek() == TokenType.OPER) pereh(21);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else if (razb.peek() == TokenType.TYPE) pereh(4);
                    else if (razb.peek() == TokenType.INT) pereh(1);
                    else if (razb.peek() == TokenType.SHORT) pereh(2);
                    else return sost.peek();
                    break;
                }

                case 11: {
                    if (razb.peek() == TokenType.OPIS) priv(3, TokenType.SPIS_OPIS);
                    else return sost.peek();
                    break;
                }

                case 12: {
                    if (razb.peek() == TokenType.IDENTIFIER) {
                        semantics.D7(tokens.get(index - 1));
                        priv(1, TokenType.ElEM);
                    }
                    else return sost.peek();
                    break;
                }

                case 13: {
                    if (razb.peek() == TokenType.LITERAL) {
                        semantics.D8(tokens.get(index - 1));
                        priv(1, TokenType.ElEM);
                    }
                    else return sost.peek();
                    break;
                }

                case 14: {
                    if (razb.peek() == TokenType.ElEM && tokens.get(index).getType() == TokenType.ASSIGN) {
                        priv(1, TokenType.A_F);
                    }
                    else if (razb.peek() == TokenType.ElEM && (tokens.get(index).getType() == TokenType.PLUS
                            || tokens.get(index).getType() == TokenType.MINUS
                            || tokens.get(index).getType() == TokenType.MUL
                            || tokens.get(index).getType() == TokenType.DIV
                            || tokens.get(index).getType() == TokenType.POW
                            || tokens.get(index).getType() == TokenType.IDIV)) {
                        sdvig();
                    }
                    else if (razb.peek() == TokenType.DEISTV) pereh(24);
                    else if (razb.peek() == TokenType.PLUS) pereh(15);
                    else if (razb.peek() == TokenType.MINUS) pereh(16);
                    else if (razb.peek() == TokenType.MUL) pereh(17);
                    else if (razb.peek() == TokenType.DIV) pereh(18);
                    else if (razb.peek() == TokenType.POW) pereh(19);
                    else if (razb.peek() == TokenType.IDIV) pereh(20);
                    else return sost.peek();
                    break;
                }

                case 15: {
                    if (razb.peek() == TokenType.PLUS) {
                        semantics.op("+");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 16: {
                    if (razb.peek() == TokenType.MINUS) {
                        semantics.op("-");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 17: {
                    if (razb.peek() == TokenType.MUL) {
                        semantics.op("*");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 18: {
                    if (razb.peek() == TokenType.DIV) {
                        semantics.op("/");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 19: {
                    if (razb.peek() == TokenType.POW) {
                        semantics.op("**");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 20: {
                    if (razb.peek() == TokenType.IDIV) {
                        semantics.op("//");
                        priv(1, TokenType.DEISTV);
                        pereh(23);
                    }
                    else return sost.peek();
                    break;
                }

                case 21: {
                    if (razb.peek() == TokenType.OPER) priv(1, TokenType.SPIS_OPER);
                    else return sost.peek();
                    break;
                }

                case 22: {
                    if (razb.peek() == TokenType.YSL) priv(1, TokenType.OPER);
                    else return sost.peek();
                    break;
                }

                case 23: {
                    if (razb.peek() == TokenType.DEISTV) sdvig();
                    else if (razb.peek() == TokenType.ElEM) pereh(24);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else return sost.peek();
                    break;
                }

                case 24: {
                    if (razb.peek() == TokenType.ElEM) {
                        priv(3, TokenType.A_F);
                        pereh(26);
                    }
                    else return sost.peek();
                    break;
                }

                case 25: {
                    if (razb.peek() == TokenType.PR_ARIF) priv(1, TokenType.OPER);
                    else return sost.peek();
                    break;
                }

                case 26: {
                    if (razb.peek() == TokenType.A_F && tokens.get(index).getType() == TokenType.ASSIGN) {
                        semantics.op("$");
                        sdvig();
                        pereh(27);
                    }
                    else return sost.peek();
                    break;
                }

                case 27: {
                    if (razb.peek() == TokenType.ASSIGN) sdvig();
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(28);
                    else return sost.peek();
                    break;
                }

                case 28: {
                    if (razb.peek() == TokenType.IDENTIFIER) {
                        semantics.D9(tokens.get(index - 1));
                        priv(3, TokenType.PR_ARIF);
                    }
                    else return sost.peek();
                    break;
                }

                case 29: {
                    if (razb.peek() == TokenType.IF) sdvig();
                    else if (razb.peek() == TokenType.LOG_VIR) pereh(59);
                    else if (razb.peek() == TokenType.A) pereh(40);
                    else if (razb.peek() == TokenType.B) pereh(37);
                    else if (razb.peek() == TokenType.C) pereh(36);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 30: {
                    if (razb.peek() == TokenType.LPAR) { semantics.op("("); sdvig(); }
                    else if (razb.peek() == TokenType.LOG_VIR) pereh(45);
                    else if (razb.peek() == TokenType.A) pereh(40);
                    else if (razb.peek() == TokenType.B) pereh(37);
                    else if (razb.peek() == TokenType.C) pereh(36);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 31: {
                    if (razb.peek() == TokenType.IDENTIFIER) {
                        semantics.D7(tokens.get(index - 1));
                        priv(1, TokenType.D);
                    }
                    else return sost.peek();
                    break;
                }

                case 32: {
                    if (razb.peek() == TokenType.LITERAL) {
                        semantics.D8(tokens.get(index - 1));
                        priv(1, TokenType.D);
                    }
                    else return sost.peek();
                    break;
                }

                case 33: {
                    if (razb.peek() == TokenType.D) priv(1, TokenType.C);
                    else return sost.peek();
                    break;
                }

                case 34: {
                    if (razb.peek() == TokenType.NOT) { semantics.op("не"); sdvig(); }
                    else if (razb.peek() == TokenType.D) pereh(35);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 35: {
                    if (razb.peek() == TokenType.D) priv(2, TokenType.C);
                    else return sost.peek();
                    break;
                }

                case 36: {
                    if (razb.peek() == TokenType.C) priv(1, TokenType.B);
                    else return sost.peek();
                    break;
                }

                case 37: {
                    if (razb.peek() == TokenType.B && (tokens.get(index).getType() == TokenType.OR
                            || tokens.get(index).getType() == TokenType.THEN
                            || tokens.get(index).getType() == TokenType.RPAR
                            || tokens.get(index).getType() == TokenType.EQUAL
                            || tokens.get(index).getType() == TokenType.NOT_EQUAL
                            || tokens.get(index).getType() == TokenType.MORE
                            || tokens.get(index).getType() == TokenType.MORE_EQ
                            || tokens.get(index).getType() == TokenType.LESS
                            || tokens.get(index).getType() == TokenType.LESS_EQ)) {
                        priv(1, TokenType.A);
                    }
                    else if (razb.peek() == TokenType.B && tokens.get(index).getType() == TokenType.AND) {
                        semantics.op("и");
                        sdvig();
                        pereh(38);
                    }
                    else return sost.peek();
                    break;
                }

                case 38: {
                    if (razb.peek() == TokenType.AND) sdvig();
                    else if (razb.peek() == TokenType.C) pereh(39);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 39: {
                    if (razb.peek() == TokenType.C) priv(3, TokenType.B);
                    else return sost.peek();
                    break;
                }

                case 40: {
                    if (razb.peek() == TokenType.A && (tokens.get(index).getType() == TokenType.THEN
                            || tokens.get(index).getType() == TokenType.RPAR
                            || tokens.get(index).getType() == TokenType.EQUAL
                            || tokens.get(index).getType() == TokenType.NOT_EQUAL
                            || tokens.get(index).getType() == TokenType.MORE
                            || tokens.get(index).getType() == TokenType.MORE_EQ
                            || tokens.get(index).getType() == TokenType.LESS
                            || tokens.get(index).getType() == TokenType.LESS_EQ)) {
                        priv(1, TokenType.LOG_VIR);
                    }
                    else if (razb.peek() == TokenType.A && tokens.get(index).getType() == TokenType.OR) {
                        semantics.op("или");
                        sdvig();
                        pereh(41);
                    }
                    else return sost.peek();
                    break;
                }

                case 41: {
                    if (razb.peek() == TokenType.OR) sdvig();
                    else if (razb.peek() == TokenType.B) pereh(42);
                    else if (razb.peek() == TokenType.C) pereh(36);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 42: {
                    if (razb.peek() == TokenType.B && (tokens.get(index).getType() == TokenType.OR
                            || tokens.get(index).getType() == TokenType.THEN
                            || tokens.get(index).getType() == TokenType.RPAR
                            || tokens.get(index).getType() == TokenType.EQUAL
                            || tokens.get(index).getType() == TokenType.NOT_EQUAL
                            || tokens.get(index).getType() == TokenType.MORE
                            || tokens.get(index).getType() == TokenType.MORE_EQ
                            || tokens.get(index).getType() == TokenType.LESS
                            || tokens.get(index).getType() == TokenType.LESS_EQ)) {
                        priv(3, TokenType.A);
                    }
                    else if (razb.peek() == TokenType.B && tokens.get(index).getType() == TokenType.AND) {
                        semantics.op("и");
                        sdvig();
                        pereh(43);
                    }
                    else return sost.peek();
                    break;
                }

                case 43: {
                    if (razb.peek() == TokenType.AND) sdvig();
                    else if (razb.peek() == TokenType.C) pereh(44);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 44: {
                    if (razb.peek() == TokenType.C) priv(3, TokenType.B);
                    else return sost.peek();
                    break;
                }

                case 45: {
                    if (razb.peek() == TokenType.LOG_VIR) sdvig();
                    else if (razb.peek() == TokenType.RPAR) pereh(46);
                    else if (razb.peek() == TokenType.OPER_SR) pereh(53);
                    else if (razb.peek() == TokenType.EQUAL) pereh(47);
                    else if (razb.peek() == TokenType.NOT_EQUAL) pereh(48);
                    else if (razb.peek() == TokenType.LESS) pereh(49);
                    else if (razb.peek() == TokenType.LESS_EQ) pereh(50);
                    else if (razb.peek() == TokenType.MORE) pereh(51);
                    else if (razb.peek() == TokenType.MORE_EQ) pereh(52);
                    else return sost.peek();
                    break;
                }

                case 46: {
                    if (razb.peek() == TokenType.RPAR) { semantics.op(")"); priv(3, TokenType.D); }
                    else return sost.peek();
                    break;
                }

                case 47: {
                    if (razb.peek() == TokenType.EQUAL) { semantics.op("="); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 48: {
                    if (razb.peek() == TokenType.NOT_EQUAL) { semantics.op("/="); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 49: {
                    if (razb.peek() == TokenType.LESS) { semantics.op("<"); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 50: {
                    if (razb.peek() == TokenType.LESS_EQ) { semantics.op("<="); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 51: {
                    if (razb.peek() == TokenType.MORE) { semantics.op(">"); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 52: {
                    if (razb.peek() == TokenType.MORE_EQ) { semantics.op(">="); priv(1, TokenType.OPER_SR); }
                    else return sost.peek();
                    break;
                }

                case 53: {
                    if (razb.peek() == TokenType.OPER_SR) sdvig();
                    else if (razb.peek() == TokenType.A) pereh(54);
                    else if (razb.peek() == TokenType.B) pereh(37);
                    else if (razb.peek() == TokenType.C) pereh(36);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 54: {
                    if (razb.peek() == TokenType.A && (tokens.get(index).getType() == TokenType.THEN
                            || tokens.get(index).getType() == TokenType.RPAR
                            || tokens.get(index).getType() == TokenType.EQUAL
                            || tokens.get(index).getType() == TokenType.NOT_EQUAL
                            || tokens.get(index).getType() == TokenType.MORE
                            || tokens.get(index).getType() == TokenType.MORE_EQ
                            || tokens.get(index).getType() == TokenType.LESS
                            || tokens.get(index).getType() == TokenType.LESS_EQ)) {
                        priv(3, TokenType.LOG_VIR);
                    }
                    else if (razb.peek() == TokenType.A && tokens.get(index).getType() == TokenType.OR) {
                        semantics.op("или");
                        sdvig();
                        pereh(55);
                    }
                    else return sost.peek();
                    break;
                }

                case 55: {
                    if (razb.peek() == TokenType.OR) sdvig();
                    else if (razb.peek() == TokenType.B) pereh(56);
                    else if (razb.peek() == TokenType.C) pereh(36);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 56: {
                    if (razb.peek() == TokenType.B && (tokens.get(index).getType() == TokenType.OR
                            || tokens.get(index).getType() == TokenType.THEN
                            || tokens.get(index).getType() == TokenType.RPAR
                            || tokens.get(index).getType() == TokenType.EQUAL
                            || tokens.get(index).getType() == TokenType.NOT_EQUAL
                            || tokens.get(index).getType() == TokenType.MORE
                            || tokens.get(index).getType() == TokenType.MORE_EQ
                            || tokens.get(index).getType() == TokenType.LESS
                            || tokens.get(index).getType() == TokenType.LESS_EQ)) {
                        priv(3, TokenType.A);
                    }
                    else if (razb.peek() == TokenType.B && tokens.get(index).getType() == TokenType.AND) {
                        semantics.op("и");
                        sdvig();
                        pereh(57);
                    }
                    else return sost.peek();
                    break;
                }

                case 57: {
                    if (razb.peek() == TokenType.AND) sdvig();
                    else if (razb.peek() == TokenType.C) pereh(58);
                    else if (razb.peek() == TokenType.NOT) pereh(34);
                    else if (razb.peek() == TokenType.D) pereh(33);
                    else if (razb.peek() == TokenType.LPAR) pereh(30);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(31);
                    else if (razb.peek() == TokenType.LITERAL) pereh(32);
                    else return sost.peek();
                    break;
                }

                case 58: {
                    if (razb.peek() == TokenType.C) priv(3, TokenType.B);
                    else return sost.peek();
                    break;
                }

                case 59: {
                    if (razb.peek() == TokenType.LOG_VIR) {
                        sdvig();
                        if (razb.peek() == TokenType.THEN) {
                            semantics.endLogic();
                            semantics.D4();
                            pereh(60);
                        }
                    }
                    else if (razb.peek() == TokenType.THEN) pereh(60);
                    else if (razb.peek() == TokenType.OPER_SR) pereh(53);
                    else if (razb.peek() == TokenType.EQUAL) pereh(47);
                    else if (razb.peek() == TokenType.NOT_EQUAL) pereh(48);
                    else if (razb.peek() == TokenType.LESS) pereh(49);
                    else if (razb.peek() == TokenType.LESS_EQ) pereh(50);
                    else if (razb.peek() == TokenType.MORE) pereh(51);
                    else if (razb.peek() == TokenType.MORE_EQ) pereh(52);
                    else return sost.peek();
                    break;
                }

                case 60: {
                    if (razb.peek() == TokenType.THEN) sdvig();
                    else if (razb.peek() == TokenType.SPIS_OPER) pereh(61);
                    else if (razb.peek() == TokenType.OPER) pereh(21);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else return sost.peek();
                    break;
                }

                case 61: {
                    if (razb.peek() == TokenType.SPIS_OPER) sdvig();
                    else if (razb.peek() == TokenType.SEMICOLON) {
                        semantics.D5();
                        pereh(62);
                    }
                    else return sost.peek();
                    break;
                }

                case 62: {
                    if (razb.peek() == TokenType.SEMICOLON && tokens.get(index).getType() == TokenType.ALL) {
                        priv(0, TokenType.N_CH);
                        pereh(68);
                    }
                    else if (razb.peek() == TokenType.SEMICOLON && (tokens.get(index).getType() == TokenType.IF
                            || tokens.get(index).getType() == TokenType.ELSE
                            || tokens.get(index).getType() == TokenType.IDENTIFIER
                            || tokens.get(index).getType() == TokenType.LITERAL)) {
                        sdvig();
                    }
                    else if (razb.peek() == TokenType.N_CH) pereh(68);
                    else if (razb.peek() == TokenType.OPER) pereh(63);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else if (razb.peek() == TokenType.ELSE) pereh(65);
                    else return sost.peek();
                    break;
                }

                case 63: {
                    if (razb.peek() == TokenType.OPER) priv(3, TokenType.SPIS_OPER);
                    else return sost.peek();
                    break;
                }

                case 65: {
                    if (razb.peek() == TokenType.ELSE) {
                        semantics.emitInache();
                        sdvig();
                    }
                    else if (razb.peek() == TokenType.SPIS_OPER) pereh(66);
                    else if (razb.peek() == TokenType.OPER) pereh(21);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else return sost.peek();
                    break;
                }

                case 66: {
                    if (razb.peek() == TokenType.SPIS_OPER) sdvig();
                    else if (razb.peek() == TokenType.SEMICOLON) pereh(67);
                    else return sost.peek();
                    break;
                }

                case 67: {
                    if (razb.peek() == TokenType.SEMICOLON && tokens.get(index).getType() == TokenType.ALL) {
                        priv(3, TokenType.N_CH);
                        pereh(68);
                    }
                    else if (razb.peek() == TokenType.SEMICOLON && (tokens.get(index).getType() == TokenType.IF
                            || tokens.get(index).getType() == TokenType.IDENTIFIER
                            || tokens.get(index).getType() == TokenType.LITERAL)) {
                        sdvig();
                    }
                    else if (razb.peek() == TokenType.OPER) pereh(63);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else return sost.peek();
                    break;
                }

                case 68: {
                    if (razb.peek() == TokenType.N_CH) sdvig();
                    else if (razb.peek() == TokenType.ALL) pereh(69);
                    else return sost.peek();
                    break;
                }

                case 69: {
                    if (razb.peek() == TokenType.ALL) {
                        semantics.D6();
                        priv(7, TokenType.YSL);
                    }
                    else return sost.peek();
                    break;
                }

                case 71: {
                    if (razb.peek() == TokenType.SPIS_OPER) sdvig();
                    else if (razb.peek() == TokenType.SEMICOLON) pereh(72);
                    else return sost.peek();
                    break;
                }

                case 72: {
                    if (razb.peek() == TokenType.SEMICOLON && tokens.get(index).getType() == TokenType.END)
                        sdvig();
                    else if (razb.peek() == TokenType.END) pereh(73);
                    else if (razb.peek() == TokenType.SEMICOLON && (tokens.get(index).getType() == TokenType.IF
                            || tokens.get(index).getType() == TokenType.IDENTIFIER
                            || tokens.get(index).getType() == TokenType.LITERAL)) {
                        sdvig();
                    }
                    else if (razb.peek() == TokenType.OPER) pereh(63);
                    else if (razb.peek() == TokenType.YSL) pereh(22);
                    else if (razb.peek() == TokenType.PR_ARIF) pereh(25);
                    else if (razb.peek() == TokenType.IF) pereh(29);
                    else if (razb.peek() == TokenType.A_F) pereh(26);
                    else if (razb.peek() == TokenType.ElEM) pereh(14);
                    else if (razb.peek() == TokenType.IDENTIFIER) pereh(12);
                    else if (razb.peek() == TokenType.LITERAL) pereh(13);
                    else return sost.peek();
                    break;
                }

                case 73: {
                    if (razb.peek() == TokenType.END) sdvig();
                    else if (razb.peek() == TokenType.SEMICOLON) pereh(74);
                    else return sost.peek();
                    break;
                }

                case 74: {
                    if (razb.peek() == TokenType.SEMICOLON) priv(6, TokenType.PROG);
                    else return sost.peek();
                    break;
                }

            }
            } catch (IndexOutOfBoundsException ex) {
                return sost.peek();
            }
        }
    }
}