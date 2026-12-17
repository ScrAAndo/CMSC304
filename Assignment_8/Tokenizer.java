// Tokenizer.java
// Lexical Analyzer
// Reads source code from an input file
// Configures/Recognizes lexemes
// Takes lexemes and classifies it as the appropriate token
// Output to file

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Tokenizer {

    //PARSE INPUT FILE
    public static void main(String[] args) {
    
        String inputPath = args[0];     //input file
        String outputPath = args[1];    //output file

        //THE BIRDS EYE VIEW
        List<String> lexemes = extractLexemes(inputPath);
        List<Common.Lex> tokens = classifyLexemes(lexemes);
        writeOutput(outputPath, tokens);
    }

    //EXCTRACT LEXEMES FUNCTION
    private static List<String> extractLexemes(String inputPath) {
        List<String> lexemes = new ArrayList<>();

        //READ LINE | THROWS ERROR IF FAILS
        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) {
            String line;

            // whitespace acts as delimiter, so cant use .split
            // instead: iterate over each character
            while ((line = reader.readLine()) != null) {
                int i = 0;
                int len = line.length();

                //ACTUAL PARSING LOGIC
                while (i < len) {
                    char current = line.charAt(i);
                    
                    // SKIP PAST WHITESPACE DELIMITERS
                    if (Character.isWhitespace(current)) {
                        i++;
                    }

                    // GROUP WORDS TOGETHER
                    else if (Character.isLetterOrDigit(current)) {
                        StringBuilder sb = new StringBuilder();
                        while (i < len && Character.isLetterOrDigit(line.charAt(i))) {
                            sb.append(line.charAt(i));
                            i++;
                        }
                        lexemes.add(sb.toString());
                    }

                    // IDENTIFY BINOP THAT ARE +2 CHARACTERS 
                    else {
                        if (current == '=' && (i + 1 < len) && line.charAt(i + 1) == '=') {
                            lexemes.add("==");
                            i += 2;
                        } else if (current == '!' && (i + 1 < len) && line.charAt(i + 1) == '=') {
                            lexemes.add("!=");
                            i += 2;
                        
                        } else {

                    // IDENTIFY SINGLE CHARACTER SYMBOLS
                            lexemes.add(String.valueOf(current));
                            i++;
                        }
                    }
                }
            }
                } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
            System.exit(1);
        }

        return lexemes;
    }

    // TAKE PARSED LEXEMS AND ASSIGN THEM TO THEIR TOKEN
    private static List<Common.Lex> classifyLexemes(List<String> lexemes) {
        List<Common.Lex> tokenList = new ArrayList<>();

        for (String lexeme : lexemes) {
            Common.Token token = determineToken(lexeme);
            tokenList.add(new Common.Lex(token, lexeme));
        }

        return tokenList;
    }

    // FUNC TO ASSIGN LEXEMES TO TOKENS (EPICLY ROAST THEM WITH VULGAR RESERVED KEYWORDS)
    private static Common.Token determineToken(String lexeme) {
        switch (lexeme) {
            case "(":
                return Common.Token.LEFT_PARENTHESIS;
            case ")":
                return Common.Token.RIGHT_PARENTHESIS;
            case "{":
                return Common.Token.LEFT_BRACKET;
            case "}":
                return Common.Token.RIGHT_BRACKET;
            case "while":
                return Common.Token.WHILE_KEYWORD;
            case "return":
                return Common.Token.RETURN_KEYWORD;
            case "=":
                return Common.Token.EQUAL;
            case ",":
                return Common.Token.COMMA;
            case ";":
                return Common.Token.EOL;
            case "int":
            case "void":
                return Common.Token.VARTYPE;
            case "+":
            case "*":
            case "!=":
            case "==":
            case "%":
                return Common.Token.BINOP;
            default:
                if (isAllDigits(lexeme)) {
                    return Common.Token.NUMBER;
                }
                return Common.Token.IDENTIFIER;
        }
    }

    // HELPER FUNC TO PARSE FULL NUMBERS
    private static boolean isAllDigits(String str) {
        if (str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // SLAP IT INTO AN OUTPUT FILE!!!!!!!
    private static void writeOutput(String outputPath, List<Common.Lex> tokens) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            for (Common.Lex item : tokens) {
                writer.write(item.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing output file: " + e.getMessage());
            System.exit(1);
        }
    }
} // NEXT: DID WHAT YOU SAID ACTUALLY MAKE SENSE? -> RECOGNIZER