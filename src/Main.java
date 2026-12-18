//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.util.List;
//
//public class Main {
//    public static void main(String[] args) throws IOException {
//        String filePath = "input.txt";
//
//        String text = Files.readString(Paths.get(filePath));
//        Analyz analyz = new Analyz(text);
//        Exception lexError = null;
//        try {
//            analyz.analyze();
//        } catch (Exception ex) {
//            lexError = ex;
//        }
//
//        System.out.println("--Токены--");
//        List<Token> tokens = analyz.getTokens();
//        for (Token t : tokens) {
//            System.out.println(t);
//        }
//
//        System.out.println("\n--Лексические ошибки--");
//        if (lexError == null) {
//            System.out.println("Ошибок не обнаружено.");
//        } else {
//            System.out.println(lexError.getMessage());
//        }
//
//        System.out.println("\n--Синтаксис--");
//        if (lexError != null) {
//            System.out.println("Разбор не выполнен: во входном тексте есть лексические ошибки.");
//        } else {
//            //SintaxLL sintaxLL = new SintaxLL(tokens);
//            Semantics semantics = new Semantics();
//            SintaxLR_Gener sintaxLR = new SintaxLR_Gener(tokens, semantics);
//            try {
//                //sintaxLL .prog();
//                //System.out.println("Синтаксических ошибок не обнаружено.");
//                int kod = sintaxLR.sintaxLR();
//                if (kod < 0) {
//                    System.out.println("Синтаксических ошибок не обнаружено.");
//
//                    Gener gener = new Gener();
//                    gener.generate(semantics.getPolis());
//                    System.out.println("\n--Байт-код--");
//                    gener.getCode().forEach(System.out::println);
//
//                } else {
//                    System.out.println("!! Ошибка в состоянии " + kod + " !!");
//                }
//
//                if (!semantics.getSemanticErrors().isEmpty()) {
//                    System.out.println("\n--Семантические ошибки--");
//                    semantics.getSemanticErrors().forEach(System.out::println);
//                }
//
//                // Обратная польская запись для генератора
//                System.out.println("\n--Обратная польская запись--");
//                System.out.println(String.join(" ", semantics.getPolis()));
//
//                // Только логические выражения
//                System.out.println("\n--Польская запись логических выражений--");
//                if (semantics.getLogicPolis().isEmpty()) {
//                    System.out.println("нет");
//                } else {
//                    semantics.getLogicPolis().forEach(System.out::println);
//                }
//
//                // Матрица
//                System.out.println("\n--Матрица логических выражений--");
//                semantics.getMatrix().forEach(System.out::println);
//
//
//                // Таблица идентификаторов
//                System.out.println("\n--Таблица идентификаторов--");
//                semantics.getTablID().forEach((k, v) -> System.out.println(k + " : " + v));
//
//
//
//            } catch (Exception ex) {
//                System.out.println(ex.getMessage());
//            }
//        }
//    }
//}
