// Common.java
// Holds Token enum and Lex data object
// Pairs each token class with lexeme

public class Common {
    //LIST OF VALID TOKEN CLASSES
    public enum Token {
        LEFT_PARENTHESIS,                    //= "(" ;
        RIGHT_PARENTHESIS,                   //= ")" ;
        LEFT_BRACKET,                        //= "{" ;
        RIGHT_BRACKET ,                      //= "}" ;
        WHILE_KEYWORD,                       //= "while" ;
        RETURN_KEYWORD,                      //= "return" 
        EQUAL,                               //= "=" ;
        COMMA,                               //= "," ;
        EOL,                                 //= ";" ;
        VARTYPE,                             //= "int" | "void" ;
        BINOP,                               //= "+" | "*" | "!=" | "==" | "%" ;
        NUMBER,                              //= [0-9][0-9]* ;
        IDENTIFIER                           //= [a-zA-Z][a-zA-Z0-9]* ;
    }

    

}