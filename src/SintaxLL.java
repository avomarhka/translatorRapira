import java.util.List;

public class SintaxLL {
    private final List<Token> tokens;
    private int index;

    public SintaxLL(List<Token> tokens) {
        this.tokens = tokens;
        index = 0;
    }

    // <прог>::=  <спис_опис>; <спис_опер>; кнц;
    public int prog() throws Exception {
        int kod;
        Token tmp;

        kod = Spis_Opis();
        if (kod >= 0) return kod;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        kod = Spis_Oper();
        if (kod >= 0) return kod;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.END)
            throw new Exception("7. Ожидалось кнц, но было получено " + tmp.type);
        index++;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        return -1;
    }

    //<спис_опис>::=  <опис><X>
    private int Spis_Opis() throws Exception {
        int kod = opis();
        if (kod >= 0) return kod;
        return proc_X();
    }

    //<X> ::= ε             ;| если id lit
    //<X> ::= <спис_опис`>  ;| целое короткое
    private int proc_X() throws Exception {
        Token tmp = tokens.get(index);
        Token next = tokens.get(index + 1);

        if (tmp.type == TokenType.SEMICOLON && (next.type == TokenType.INT || next.type == TokenType.SHORT)) {
            return Spis_OpisH();
        } else {
            return -1;
        }


    }

    //<спис_опис`>::= ; <опис> <X>
    private int Spis_OpisH() throws Exception {
        int kod;
        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        kod = opis();
        if (kod >= 0) return kod;

        return proc_X();
    }

    //<опис>::=  <тип><спис_перемен>
    private int opis() throws Exception {
        int kod = Tip();
        if (kod >= 0) return kod;
        return Spis_Per();
    }

    //<тип>::=  целое
    //<тип>::=  короткое
    private int Tip() throws Exception {
        Token tmp = tokens.get(index);
        switch (tmp.type) {
            case INT:
                index++;
                return -1;
            case SHORT:
                index++;
                return -1;
            default:
                throw new Exception("1. Ожидалось целое или короткое, но было получено " + tmp.type);
        }
    }

    //<спис_перемен>::=  id<T>
    private int Spis_Per() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.IDENTIFIER)
            throw new Exception("30. Ожидалось идентификатор, но было получено " + tmp.type);
        index++;
        return proc_T();
    }

    // <T> ::= ε                ;
    // <T> ::= <спис_перемен`>  ,
    private int proc_T() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.COMMA) {
            return Spis_PerH();
        }
        return -1;
    }

    //<спис_перемен`> ::=   , id <T>
    private int Spis_PerH() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.COMMA)
            throw new Exception("14. Ожидалось ',', но было получено " + tmp.type);
        index++;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.IDENTIFIER)
            throw new Exception("30. Ожидалось идентификатор, но было получено " + tmp.type);
        index++;

        return proc_T();
    }

    //<спис_опер> ::= <опер><W>
    private int Spis_Oper() throws Exception {
        int kod = Oper();
        if (kod >= 0) return kod;
        return proc_W();
    }

    //<W> ::= ε                ;| кнц все иначе
    //<W> ::= <спис_опер`>     ;| если id lit
    private int proc_W() throws Exception {
        Token tmp = tokens.get(index);
        Token next = tokens.get(index + 1);

        if (tmp.type == TokenType.SEMICOLON && (next.type == TokenType.IF || next.type == TokenType.IDENTIFIER
                || next.type == TokenType.LITERAL)) {
            return Spis_OpersH();
        }
        return -1;
    }

    //<спис_опер`> ::= ;<опер><W>
    private int Spis_OpersH() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        int kod = Oper();
        if (kod >= 0) return kod;

        return proc_W();
    }

    //<опер> ::= <усл>            если
    //<опер> ::= <пр. ариф>       id lit
    private int Oper() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.IF) {
            return Ysl();
        }
        if (tmp.type == TokenType.IDENTIFIER || tmp.type == TokenType.LITERAL) {
            return Pr_Arif();
        }
        throw new Exception("30. Ожидалось если, идентификатор или литерал, но было получено " + tmp.type);
    }

    //<усл>::=  если <лог.выраж> то <спис_опер>; <н.ч.> все;
    private int Ysl() throws Exception {
        int kod;
        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.IF)
            throw new Exception("3. Ожидалось если, но было получено " + tmp.type);
        index++;

        kod = Log_Virah();
        if (kod >= 0) return kod;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.THEN)
            throw new Exception("4. Ожидалось то, но было получено " + tmp.type);
        index++;

        kod = Spis_Oper();
        if (kod >= 0) return kod;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.SEMICOLON)
            throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
        index++;

        kod = N_CH();
        if (kod >= 0) return kod;

        tmp = tokens.get(index);
        if (tmp.type != TokenType.ALL)
            throw new Exception("6. Ожидалось все, но было получено " + tmp.type);
        index++;

        return -1;
    }

    //<н.ч.> ::= ε                     все
    //<н.ч.> ::= иначе  <спис_опер>;   иначе
    private int N_CH() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.ELSE) {
            index++;

            int kod = Spis_Oper();
            if (kod >= 0) return kod;

            tmp = tokens.get(index);
            if (tmp.type != TokenType.SEMICOLON)
                throw new Exception("13. Ожидалось ;, но было получено " + tmp.type);
            index++;
        }
        return -1;
    }

    //<лог.выраж>::= <А><Y>
    private int Log_Virah() throws Exception {
        int kod = proc_A();
        if (kod >= 0) return kod;
        return proc_Y();
    }

    // <Y> ::= ε                         то
    // <Y> ::= <опер_ср> <А>             = /= < <= > >=
    private int proc_Y() throws Exception {
        Token tmp = tokens.get(index);

        if (tmp.type == TokenType.EQUAL || tmp.type == TokenType.NOT_EQUAL
                || tmp.type == TokenType.LESS || tmp.type == TokenType.LESS_EQ
                || tmp.type == TokenType.MORE || tmp.type == TokenType.MORE_EQ) {

            int kod = Oper_Sr();
            if (kod >= 0) return kod;
            return proc_A();
        }

        return -1;
    }

    //<опер_ср> ::=   =
    //<опер_ср> ::=   /=
    //<опер_ср> ::=   <
    //<опер_ср> ::=   <=
    //<опер_ср> ::=    >
    //<опер_ср> ::=   >=
    private int Oper_Sr() throws Exception {
        Token tmp = tokens.get(index);
        switch (tmp.type) {
            case EQUAL:
                index++;
                return -1;
            case NOT_EQUAL:
                index++;
                return -1;
            case LESS:
                index++;
                return -1;
            case LESS_EQ:
                index++;
                return -1;
            case MORE:
                index++;
                return -1;
            case MORE_EQ:
                index++;
                return -1;
            default:
                throw new Exception("18. Ожидалось =, /=, <, <=, > или >=, но было получено " + tmp.type);
        }
    }

    // <А> ::= <B><V>
    private int proc_A() throws Exception {
        int kod = proc_B();
        if (kod >= 0) return kod;
        return proc_V();
    }

    // <V> ::= ε             то
    //<V> ::= или <B> <V>    или
    private int proc_V() throws Exception {
        Token tmp = tokens.get(index);

        if (tmp.type == TokenType.OR) {
            index++;
            int kod = proc_B();
            if (kod >= 0) return kod;
            return proc_V();
        }
        return -1;
    }

    // <B> ::= <C><N>
    private int proc_B() throws Exception {
        int kod = proc_C();
        if (kod >= 0) return kod;
        return proc_N();
    }

    // <N> ::= ε            то
    // <N> ::= и <C> <N>    или
    private int proc_N() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.AND) {
            index++;
            int kod = proc_C();
            if (kod >= 0) return kod;
            return proc_N();
        }
        return -1;
    }

    //<C> ::= <O><D>
    private int proc_C() throws Exception {
        int kod = proc_O();
        if (kod >= 0) return kod;
        return proc_D();
    }

    // <O> ::= ε                         (id lit) id lit
    // <O> ::= не                        не
    private int proc_O() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.NOT) {
            index++;
            return -1;
        }
        if (tmp.type == TokenType.IDENTIFIER || tmp.type == TokenType.LITERAL || tmp.type == TokenType.LPAR) {
            return -1;
        }
        throw new Exception("10. Ожидалось не, ( идентификатор или литерал, но было получено " + tmp.type);
    }

    //<D> ::=  <(лог.выраж)>  (
    //<D> ::=  id             id
    //<D> ::=  lit            lit
    private int proc_D() throws Exception {
        Token tmp = tokens.get(index);
        switch (tmp.type) {
            case IDENTIFIER:
                index++;
                return -1;
            case LITERAL:
                index++;
                return -1;
            case LPAR:
                index++;
                int kod = Log_Virah();
                if (kod >= 0) return kod;
                tmp = tokens.get(index);
                if (tmp.type != TokenType.RPAR)
                    throw new Exception("12. Ожидалось ), но было получено " + tmp.type);
                index++;
                return -1;
            default:
                throw new Exception("30. Ожидалось идентификатор, литерал или (, но было получено " + tmp.type);
        }
    }

    //<пр.ариф> ::=  <а.в.> –> id
    private int Pr_Arif() throws Exception {
        int kod = A_B();
        if (kod >= 0) return kod;

        Token tmp = tokens.get(index);
        if (tmp.type != TokenType.ASSIGN)
            throw new Exception("17. Ожидалось ->, но было получено " + tmp.type);
        index++;


        tmp = tokens.get(index);
        if (tmp.type != TokenType.IDENTIFIER)
            throw new Exception("30. Ожидалось идентификатор, но было получено " + tmp.type);
        index++;

        return -1;
    }

    //<а.в.> ::=  <эл> < хвост>
    private int A_B() throws Exception {

        int kod = Elem();
        if (kod >= 0) return kod;
        return Xvost();
    }

    //<хвост> ::= ε                –>
    //<хвост> ::= <действ><эл>     + - * / ** //
    private int Xvost() throws Exception {
        Token tmp = tokens.get(index);
        if (tmp.type == TokenType.ASSIGN){
            return -1;
        }else if (tmp.type == TokenType.PLUS || tmp.type == TokenType.MINUS
                    || tmp.type == TokenType.MUL || tmp.type == TokenType.DIV
                    || tmp.type == TokenType.POW || tmp.type == TokenType.IDIV) {
            int kod = Deist();
            if (kod >= 0) return kod;
            return Elem();
        } else {
            throw new Exception("17. Ожидалось ->, +, -, * или /, но было получено " + tmp.type);
        }
    }

    //<действ>   ::=   +
    //<действ>   ::=   -
    //<действ>   ::=   *
    //<действ>   ::=   /
    //<действ>   ::=  **
    //<действ>   ::=   //
    private int Deist() throws Exception {
        Token tmp = tokens.get(index);
        switch (tmp.type) {
            case PLUS:
                index++;
                return -1;
            case MINUS:
                index++;
                return -1;
            case MUL:
                index++;
                return -1;
            case DIV:
                index++;
                return -1;
            case POW:
                index++;
                return -1;
            case IDIV:
                index++;
                return -1;
            default:
                throw new Exception("22. Ожидалось +, -, * или /, но было получено " + tmp.type);
        }
    }

    //<эл>  ::=  id
    //<эл>  ::=  lit
    private int Elem() throws Exception {
        Token tmp = tokens.get(index);

        if (tmp.type == TokenType.IDENTIFIER || tmp.type == TokenType.LITERAL) {
            index++;
            return -1;
        }
        throw new Exception("30. Ожидалось идентификатор или литерал, но было получено " + tmp.type);
    }
}
