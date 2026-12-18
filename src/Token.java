import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Token {
    public TokenType type;
    public String value;
    public int number;



    public Token(TokenType type, String value) {
        this(type, value, type.ordinal() + 1);
    }

    public Token(TokenType type, String value, int number) {
        this.type = type;
        this.value = value;
        this.number = number;
    }
    public TokenType getType (){return type;}
    public  String getValue (){return value;}

    public  String toString() {
        if (number > 0) {
            return type + "-" + number + ": " + value;
        }
        return String.format("%s, %s", type, value);
    }
    static TokenType[] Delimiters = new TokenType[] {
            TokenType.SEMICOLON, TokenType.COMMA, TokenType.MORE,
            TokenType.ASSIGN,   TokenType.EQUAL,
            TokenType.LESS_EQ,  TokenType.MORE_EQ, TokenType.NOT_EQUAL,
            TokenType.PLUS,     TokenType.MINUS,   TokenType.MUL, TokenType.DIV,
            TokenType.POW,      TokenType.IDIV
    };

    public static boolean isDelimiters(Token token) {
        return Arrays.asList(Delimiters).contains(token.type);
    }


    public static final Map<String, TokenType> SpecialWords = new HashMap<>();//ключевое слово
    static {
        SpecialWords.put("целое", TokenType.INT); //1
        SpecialWords.put("короткое", TokenType.SHORT); //2
        SpecialWords.put("если", TokenType.IF); //3
        SpecialWords.put("то", TokenType.THEN); //4
        SpecialWords.put("иначе", TokenType.ELSE); //5
        SpecialWords.put("все", TokenType.ALL); //6
        SpecialWords.put("кнц", TokenType.END); //7
        SpecialWords.put("или", TokenType.OR); //8
        SpecialWords.put("и", TokenType.AND); //9
        SpecialWords.put("не", TokenType.NOT); //10
    }

    public static boolean isSpecialWord(String word) {
        if (word == null)
        {
            return false;
        }
        return (SpecialWords.containsKey(word));
    }

    public static final Map<String, TokenType> SpecialSymbols = new HashMap<>();
    static {
        SpecialSymbols.put("(", TokenType.LPAR); //11
        SpecialSymbols.put(")", TokenType.RPAR); //12
        SpecialSymbols.put(";", TokenType.SEMICOLON); //13
        SpecialSymbols.put(",", TokenType.COMMA); //14

        SpecialSymbols.put(">", TokenType.MORE); //15
        SpecialSymbols.put("/=", TokenType.NOT_EQUAL); //16
        SpecialSymbols.put("->", TokenType.ASSIGN);  //17
        SpecialSymbols.put("=", TokenType.EQUAL); //18
        SpecialSymbols.put("<", TokenType.LESS); //19
        SpecialSymbols.put("<=", TokenType.LESS_EQ); //20
        SpecialSymbols.put(">=", TokenType.MORE_EQ); //21

        SpecialSymbols.put("+", TokenType.PLUS); //22
        SpecialSymbols.put("-", TokenType.MINUS); //23
        SpecialSymbols.put("*", TokenType.MUL);//24
        SpecialSymbols.put("/", TokenType.DIV);//25
        SpecialSymbols.put("**", TokenType.POW);//26
        SpecialSymbols.put("//", TokenType.IDIV);//27
    }

    public static boolean isSpecialSymbols(String word) {
        return (SpecialSymbols.containsKey(word));
    }
}