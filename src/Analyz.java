import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Analyz {
    private String buff = "";
    private char curS;
    private String stroka;
    private final List<Token> tokens = new ArrayList<>();
    private final Map<String, Integer> identifiers = new HashMap<>();
    private final Map<String, Integer> literals = new HashMap<>();
    private int idNum;
    private int litNum;

    public Analyz(String s) {
        this.stroka = s;
    }

    public List<Token> getTokens() { return tokens; }

    public Map<String, Integer> getIdentifiers() { return identifiers; }

    public Map<String, Integer> getLiterals() { return literals; }

    private static final String DELIMITERS = "+-*/=,()<>;: \n\r\t";

    private static boolean isDELIMITERS(char c) {
        return DELIMITERS.indexOf(c) >= 0;
    }
    private static boolean isAlpha(char c) {
        return (c >= 'а' && c <= 'я') || (c >= 'А' && c <= 'Я')
                || c == 'ё' || c == 'Ё'
                || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }



    public void analyze() throws Exception {
        for (int i = 0; i < stroka.length(); i++) {
            curS = stroka.charAt(i);
            boolean last = (i == stroka.length() - 1);

            if (i + 1 < stroka.length()) {
                String two = stroka.substring(i, i + 2);
                if (Token.isSpecialSymbols(two)) {
                   if (!buff.isEmpty()) {
                         if (isAlpha(buff.charAt(0))) {
                             if (Token.isSpecialWord(buff)) {
                                 tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                             } else {
                                 tokens.add(identifier(buff));
                             }
                             buff = "";
                         } else {
                             tokens.add(literal(buff));
                             buff = "";
                         }
                   }
                    tokens.add(new Token(Token.SpecialSymbols.get(two), two));
                    i += 1;
                    continue;
                }
            }

            if (buff.isEmpty()) {

                if (Character.isLetter(curS)) {
                    if (isAlpha(curS)) {
                        buff += curS;

                        if (last) {
                            if (Token.isSpecialWord(buff)) {
                                tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                            } else {
                                tokens.add(identifier(buff));
                            }
                            buff = "";
                        }
                    } else {
                        throw new Exception("Подмножество поддерживает только буквы "
                                + "латинского и русского алфавитов.");
                    }
                } else if (isDigit(curS)) {
                    buff += curS;
                    if (last) {
                        tokens.add(literal(buff));
                        buff = "";
                    }
                } else {
                    if (isDELIMITERS(curS)) {
                        if (curS != ' ' && curS != '\n' && curS != '\r' && curS != '\t') {
                            if (curS == '-' && i + 1 < stroka.length() && isDigit(stroka.charAt(i + 1))) {
                                boolean sign = tokens.isEmpty()
                                        || (tokens.get(tokens.size() - 1).type != TokenType.IDENTIFIER
                                        && tokens.get(tokens.size() - 1).type != TokenType.LITERAL);
                                if (sign) {
                                    buff = "-";
                                    continue;
                                }
                            }
                            String sym = String.valueOf(curS);
                            if (Token.isSpecialSymbols(sym)) {
                                tokens.add(new Token(Token.SpecialSymbols.get(sym), sym));
                            } else {
                                throw new Exception("Символ '" + curS + "' не описан в таблице спецсимволов.");
                            }
                        }
                    } else {
                        throw new Exception("Разделитель " + curS
                                + " не поддерживается подмножеством.");
                    }
                }
            } else {

                if (isAlpha(buff.charAt(0))) {

                    if (Character.isLetter(curS)) {
                        if (isAlpha(curS)) {
                            buff += curS;
                            if (buff.length() > 12) {
                                throw new Exception("Идентификатор не может содержать более 12 символов.");
                            }

                            if (last) {
                                if (Token.isSpecialWord(buff)) {
                                    tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                                } else {
                                    tokens.add(identifier(buff));
                                }
                                buff = "";
                            }
                        } else {
                            throw new Exception("Подмножество поддерживает только буквы "
                                    + "латинского и русского алфавитов.");
                        }
                    } else if (isDigit(curS)) {
                        buff += curS;
                        if (buff.length() > 12) {
                            throw new Exception("Идентификатор не может содержать более 12 символов.");
                        }

                        if (last) {
                            if (Token.isSpecialWord(buff)) {
                                tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                            } else {
                                tokens.add(identifier(buff));
                            }
                            buff = "";
                        }
                    } else {
                        if (Token.isSpecialWord(buff)) {
                            tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                        } else {
                            tokens.add(identifier(buff));
                        }
                        buff = "";

                        if (isDELIMITERS(curS)) {
                            if (curS != ' ' && curS != '\n' && curS != '\r' && curS != '\t') {
                                String sym = String.valueOf(curS);
                                if (Token.isSpecialSymbols(sym)) {
                                    tokens.add(new Token(Token.SpecialSymbols.get(sym), sym));
                                } else {
                                    throw new Exception("Символ '" + curS + "' не описан в таблице спецсимволов.");
                                }
                            }
                        } else {
                            throw new Exception("Разделитель " + curS
                                    + " не поддерживается подмножеством.");
                        }
                    }
                } else {
                   if (isDigit(curS)) {
                        buff += curS;
                        if (last) {
                            tokens.add(literal(buff));
                            buff = "";
                        }
                   } else {
                        if (Character.isLetter(curS)) {
                            throw new Exception("Следующим символом литерала "
                                    + "не может быть символ " + curS + ".");
                        }
                        tokens.add(literal(buff));
                        buff = "";

                        if (isDELIMITERS(curS)) {
                            if (curS != ' ' && curS != '\n' && curS != '\r' && curS != '\t') {
                                String sym = String.valueOf(curS);
                                if (Token.isSpecialSymbols(sym)) {
                                    tokens.add(new Token(Token.SpecialSymbols.get(sym), sym));
                                } else {
                                    throw new Exception("Символ '" + curS + "' не описан в таблице спецсимволов.");
                                }
                            }
                        } else {
                            throw new Exception("Разделитель " + curS
                                    + " не поддерживается подмножеством");
                        }
                   }
                }
            }
        }

        if (!buff.isEmpty()) {
            if (isAlpha(buff.charAt(0))) {
                if (Token.isSpecialWord(buff)) {
                    tokens.add(new Token(Token.SpecialWords.get(buff), buff));
                } else {
                    tokens.add(identifier(buff));
                }
                buff = "";
            } else {
                tokens.add(literal(buff));
                buff = "";
            }
        }
    }

    private Token identifier(String word) {
        Integer n = identifiers.get(word);
        if (n == null) {
            identifiers.put(word, n = ++idNum);
        }
        return new Token(TokenType.IDENTIFIER, word, n);
    }

    private Token literal(String word) {
        Integer n = literals.get(word);
        if (n == null) {
            literals.put(word, n = ++litNum);
        }
        return new Token(TokenType.LITERAL, word, n);
    }
}
