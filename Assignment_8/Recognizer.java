// Recognizer.java
// Checks against EBNF grammer

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// EBNF RULES (TRNSLATED INTO JAVA)
public class Recognizer {

    // BRING OVER FUNCTIONS FROM Common.java
    private static List<Common.Lex> tokens = new ArrayList<>();
    private static int currentIndex = 0;
    private static String outputPath = "";

    public static void main(String[] args) {
        if (args.length < 2) {
            System.exit(1);
        }

        String inputPath = args[0];
        outputPath = args[1];

        loadTokens(inputPath);

        //PARSE IT
        parseFunction();
        if (currentIndex < tokens.size()) {
            reportError("Error: Only consumed " + currentIndex + " of the " + tokens.size() + " given tokens");
        }

        writeAndExit("PARSED!!!");
    }

    // READ TOKENS/LEXEMES
    // PUT THEM IN MEM FOR LATER
    private static void loadTokens(String inputPath) {
        
        //TRY READING
        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                int spaceIdx = line.indexOf(' ');
                String tokenName = line.substring(0, spaceIdx);
                String lexeme = line.substring(spaceIdx + 1);

                Common.Token tokenEnum = Common.Token.valueOf(tokenName);
                tokens.add(new Common.Lex(tokenEnum, lexeme));
            }

        //FAHH
        } catch (IOException e) {
            System.err.println("Error reading token file: " + e.getMessage());
        }
    }

    ///////////////////////
    // EBNF GRAMMAR RULES//
    ///////////////////////


    // function = header, body ;
    // PARSE FUNCTION
    private static void parseFunction() {
        if (peek() == Common.Token.VARTYPE) {
            parseHeader();
        } else {
            reportMissingNonTerminal("function", "header");
        }

        if (peek() == Common.Token.LEFT_BRACKET) {
            parseBody();
        } else {
            reportMissingNonTerminal("function", "body");
        }
    }

    // header = VARTYPE, IDENTIFIER, LEFT_PARENTHESIS, [arg-decl], RIGHT_PARENTHESIS ;
    // PARSE HEADER
    private static void parseHeader() {
    consume(Common.Token.VARTYPE, "header");
    consume(Common.Token.IDENTIFIER, "header");
    consume(Common.Token.LEFT_PARENTHESIS, "header");

    if (peek() == Common.Token.VARTYPE) {
        parseArgDecl();
    }

    consume(Common.Token.RIGHT_PARENTHESIS, "header");
}

    // arg-decl = VARTYPE, IDENTIFIER, {COMMA, VARTYPE, IDENTIFIER} ;
    // PARSE ARGUMENT DECLARATION
    private static void parseArgDecl() {
        consume(Common.Token.VARTYPE, "arg-decl");
        consume(Common.Token.IDENTIFIER, "arg-decl");

        while (peek() == Common.Token.COMMA) {
            consume(Common.Token.COMMA, "arg-decl");
            consume(Common.Token.VARTYPE, "arg-decl");
            consume(Common.Token.IDENTIFIER, "arg-decl");
        }
    }

    // body = LEFT_BRACKET, [statement-list], RIGHT_BRACKET ;
    // PARSE BODY
    private static void parseBody() {
    consume(Common.Token.LEFT_BRACKET, "body");

    if (isStatementStart(peek())) {
        parseStatementList();
    }

    consume(Common.Token.RIGHT_BRACKET, "body");
}
    // statement-list = statement, {statement} ;
    // PARSE STATEMENT LIST
    private static void parseStatementList() {
        if (isStatementStart(peek())) {
            parseStatement();
        } else {
            reportMissingNonTerminal("statement-list", "statement");
        }

        while (isStatementStart(peek())) {
            parseStatement();
        }
    }

    // CHECKER IF TOKEN BELONGS TO FIRST(statement)
    private static boolean isStatementStart(Common.Token token) {
        return token == Common.Token.WHILE_KEYWORD ||
               token == Common.Token.RETURN_KEYWORD ||
               token == Common.Token.IDENTIFIER;
    }

    // statement = while-loop | return | assignment ;
    // PARSE STATEMENT
    private static void parseStatement() {
        Common.Token lookahead = peek();

        if (lookahead == Common.Token.WHILE_KEYWORD) {
            parseWhileLoop();
        } else if (lookahead == Common.Token.RETURN_KEYWORD) {
            parseReturn();
        } else if (lookahead == Common.Token.IDENTIFIER) {
            parseAssignment();
        } else {
            reportMissingNonTerminal("statement", "while-loop, return, or assignment");
        }
    }

    // while-loop = WHILE_KEYWORD, LEFT_PARENTHESIS, expression, RIGHT_PARENTHESIS, body ;
    // PARSE WHILE LOOPS
    private static void parseWhileLoop() {
        consume(Common.Token.WHILE_KEYWORD, "while-loop");
        consume(Common.Token.LEFT_PARENTHESIS, "while-loop");

        if (isExpressionStart(peek())) {
            parseExpression();
        } else {
            reportMissingNonTerminal("while-loop", "expression");
        }

        consume(Common.Token.RIGHT_PARENTHESIS, "while-loop");

        if (peek() == Common.Token.LEFT_BRACKET) {
            parseBody();
        } else {
            reportMissingNonTerminal("while-loop", "body");
        }
    }

    // return = RETURN_KEYWORD, expression, EOL ;
    // PARSE RETURN KEYWORD
    private static void parseReturn() {
        consume(Common.Token.RETURN_KEYWORD, "return");

        if (isExpressionStart(peek())) {
            parseExpression();
        } else {
            reportMissingNonTerminal("return", "expression");
        }

        consume(Common.Token.EOL, "return");
    }

    // assignment = IDENTIFIER, EQUAL, expression, EOL ;
    // PARSE ASSIGNMENT
    private static void parseAssignment() {
        consume(Common.Token.IDENTIFIER, "assignment");
        consume(Common.Token.EQUAL, "assignment");

        if (isExpressionStart(peek())) {
            parseExpression();
        } else {
            reportMissingNonTerminal("assignment", "expression");
        }

        consume(Common.Token.EOL, "assignment");
    }

    // CHECKER TO SEE IF TOKEN BELONGS TO FIRST(assignment)
    private static boolean isExpressionStart(Common.Token token) {
        return token == Common.Token.IDENTIFIER ||
               token == Common.Token.NUMBER ||
               token == Common.Token.LEFT_PARENTHESIS;
    }


    // expression = term, {BINOP, term} | LEFT_PARENTHESIS, expression, RIGHT_PARENTHESIS ;
    // PARSE EXPRESSION
    private static void parseExpression() {
        Common.Token lookahead = peek();

        if (lookahead == Common.Token.IDENTIFIER || lookahead == Common.Token.NUMBER) {
            parseTerm();
            while (peek() == Common.Token.BINOP) {
                consume(Common.Token.BINOP, "expression");
                if (peek() == Common.Token.IDENTIFIER || peek() == Common.Token.NUMBER) {
                    parseTerm();
                } else {
                    reportMissingNonTerminal("expression", "term");
                }
            }
        } else if (lookahead == Common.Token.LEFT_PARENTHESIS) {
            consume(Common.Token.LEFT_PARENTHESIS, "expression");
            if (isExpressionStart(peek())) {
                parseExpression();
            } else {
                reportMissingNonTerminal("expression", "expression");
            }
            consume(Common.Token.RIGHT_PARENTHESIS, "expression");
        } else {
            reportMissingNonTerminal("expression", "term");
        }
    }

    // term = IDENTIFIER | NUMBER ;
    // PARSE TERM
    private static void parseTerm() {
        Common.Token lookahead = peek();

        if (lookahead == Common.Token.IDENTIFIER) {
            consume(Common.Token.IDENTIFIER, "term");
        } else if (lookahead == Common.Token.NUMBER) {
            consume(Common.Token.NUMBER, "term");
        } else {
            reportMissingNonTerminal("term", "IDENTIFIER or NUMBER");
        }
    }

    private static Common.Token peek() {
        if (currentIndex >= tokens.size()) {
            return null;
        }
        return tokens.get(currentIndex).token;
    }

    private static void consume(Common.Token expected, String ruleName) {
        Common.Token actual = peek();
        int tokenNumber = currentIndex + 1;

        if (actual == expected) {
            currentIndex++;
        } else {
            String actualStr = (actual == null) ? "EOF" : actual.name();
            reportError("Error: In grammar rule " + ruleName + ", expected token #" +
                        tokenNumber + " to be " + expected.name() + " but was " + actualStr);
        }
    }

    private static void reportMissingNonTerminal(String ruleName, String expectedNonTerminal) {
        reportError("Error: In grammar rule " + ruleName + ", expected a valid " +
                    expectedNonTerminal + " non-terminal to be present but was not.");
    }

    private static void reportError(String message) {
        writeAndExit(message);
    }

    private static void writeAndExit(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing output file: " + e.getMessage());
        }
        System.exit(0);
    }
}