import java.util.*;

// ----------- Token Definition -----------
enum TokenType {
    NUMBER, PLUS, MINUS, MUL, DIV, LPAREN, RPAREN, EOF
}

class Token {
    TokenType type;
    String value;

    Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    public String toString() {
        return "Token(" + type + ", " + value + ")";
    }
}

// ----------- Lexer (Scanner) -----------
class Lexer {
    private final String text;
    private int pos = 0;
    private char currentChar;

    Lexer(String text) {
        this.text = text;
        this.currentChar = text.charAt(0);
    }

    private void advance() {
        pos++;
        if (pos >= text.length()) {
            currentChar = '\0'; // end of input
        } else {
            currentChar = text.charAt(pos);
        }
    }

    private void skipWhitespace() {
        while (currentChar != '\0' && Character.isWhitespace(currentChar)) {
            advance();
        }
    }

    private String number() {
        StringBuilder result = new StringBuilder();
        while (currentChar != '\0' && (Character.isDigit(currentChar) || currentChar == '.')) {
            result.append(currentChar);
            advance();
        }
        return result.toString();
    }

    Token getNextToken() {
        while (currentChar != '\0') {
            if (Character.isWhitespace(currentChar)) {
                skipWhitespace();
                continue;
            }

            if (Character.isDigit(currentChar)) {
                return new Token(TokenType.NUMBER, number());
            }

            if (currentChar == '+') {
                advance();
                return new Token(TokenType.PLUS, "+");
            }
            if (currentChar == '-') {
                advance();
                return new Token(TokenType.MINUS, "-");
            }
            if (currentChar == '*') {
                advance();
                return new Token(TokenType.MUL, "*");
            }
            if (currentChar == '/') {
                advance();
                return new Token(TokenType.DIV, "/");
            }
            if (currentChar == '(') {
                advance();
                return new Token(TokenType.LPAREN, "(");
            }
            if (currentChar == ')') {
                advance();
                return new Token(TokenType.RPAREN, ")");
            }

            throw new RuntimeException("Invalid character: " + currentChar);
        }

        return new Token(TokenType.EOF, "");
    }
}

// ----------- Parser + Interpreter -----------
class Interpreter {
    private final Lexer lexer;
    private Token currentToken;

    Interpreter(Lexer lexer) {
        this.lexer = lexer;
        this.currentToken = lexer.getNextToken();
    }

    private void eat(TokenType type) {
        if (currentToken.type == type) {
            currentToken = lexer.getNextToken();
        } else {
            throw new RuntimeException("Unexpected token: " + currentToken + " expected: " + type);
        }
    }

    // Grammar:
    // expr   → term ((PLUS | MINUS) term)*
    // term   → factor ((MUL | DIV) factor)*
    // factor → NUMBER | LPAREN expr RPAREN

    private double factor() {
        Token token = currentToken;
        if (token.type == TokenType.NUMBER) {
            eat(TokenType.NUMBER);
            return Double.parseDouble(token.value);
        } else if (token.type == TokenType.LPAREN) {
            eat(TokenType.LPAREN);
            double result = expr();
            eat(TokenType.RPAREN);
            return result;
        }
        throw new RuntimeException("Invalid factor: " + token);
    }

    private double term() {
        double result = factor();
        while (currentToken.type == TokenType.MUL || currentToken.type == TokenType.DIV) {
            Token token = currentToken;
            if (token.type == TokenType.MUL) {
                eat(TokenType.MUL);
                result *= factor();
            } else if (token.type == TokenType.DIV) {
                eat(TokenType.DIV);
                result /= factor();
            }
        }
        return result;
    }

    private double expr() {
        double result = term();
        while (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINUS) {
            Token token = currentToken;
            if (token.type == TokenType.PLUS) {
                eat(TokenType.PLUS);
                result += term();
            } else if (token.type == TokenType.MINUS) {
                eat(TokenType.MINUS);
                result -= term();
            }
        }
        return result;
    }

    double interpret() {
        return expr();
    }
}

// ----------- Main Program -----------
public class MiniInterpreter {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter expression: ");
        String input = scanner.nextLine();

        Lexer lexer = new Lexer(input);
        Interpreter interpreter = new Interpreter(lexer);
        double result = interpreter.interpret();

        System.out.println("Result = " + result);
    }
}
