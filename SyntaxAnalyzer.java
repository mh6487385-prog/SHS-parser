import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SyntaxAnalyzer {

    private enum TokenType {
        IDENTIFIER,
        PRINT,
        ASSIGN,
        PLUS,
        STAR,
        LPAREN,
        RPAREN,
        SEMICOLON,
        UNKNOWN,
        EOF
    }

    private static class Token {
        final TokenType type;
        final String value;

        Token(TokenType type, String value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public String toString() {
            return String.format("%s('%s')", type, value);
        }
    }

    private static class Lexer {
        private static final Pattern TOKEN_PATTERN = Pattern.compile(
                "(print)|([a-zA-Z][a-zA-Z0-9_]*)|(=)|(\\+)|(\\*)|(\\()|(\\))|(;)|(\\s+)");

        static List<Token> tokenize(String input) {
            List<Token> tokens = new ArrayList<>();
            Matcher matcher = TOKEN_PATTERN.matcher(input);
            int position = 0;

            while (position < input.length()) {
                if (!matcher.find(position) || matcher.start() != position) {
                    tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(input.charAt(position))));
                    break;
                }

                if (matcher.group(1) != null) {
                    tokens.add(new Token(TokenType.PRINT, matcher.group(1)));
                } else if (matcher.group(2) != null) {
                    tokens.add(new Token(TokenType.IDENTIFIER, matcher.group(2)));
                } else if (matcher.group(3) != null) {
                    tokens.add(new Token(TokenType.ASSIGN, matcher.group(3)));
                } else if (matcher.group(4) != null) {
                    tokens.add(new Token(TokenType.PLUS, matcher.group(4)));
                } else if (matcher.group(5) != null) {
                    tokens.add(new Token(TokenType.STAR, matcher.group(5)));
                } else if (matcher.group(6) != null) {
                    tokens.add(new Token(TokenType.LPAREN, matcher.group(6)));
                } else if (matcher.group(7) != null) {
                    tokens.add(new Token(TokenType.RPAREN, matcher.group(7)));
                } else if (matcher.group(8) != null) {
                    tokens.add(new Token(TokenType.SEMICOLON, matcher.group(8)));
                }
                position = matcher.end();
            }

            tokens.add(new Token(TokenType.EOF, ""));
            return tokens;
        }
    }

    private static class Parser {
        private final List<Token> tokens;
        private int index;
        private int matchedRule;

        Parser(List<Token> tokens) {
            this.tokens = tokens;
            this.index = 0;
            this.matchedRule = 0;
        }

        Token peek() {
            return tokens.get(index);
        }

        boolean consume(TokenType expected) {
            if (peek().type == expected) {
                index++;
                return true;
            }
            return false;
        }

        boolean parse() {
            int saved = index;
            if (parsePrint()) {
                matchedRule = 3;
                return peek().type == TokenType.EOF;
            }

            index = saved;
            if (parseAssignment()) {
                return peek().type == TokenType.EOF;
            }

            return false;
        }

        boolean parsePrint() {
            if (!consume(TokenType.PRINT)) {
                return false;
            }
            if (!consume(TokenType.LPAREN)) {
                return false;
            }
            if (!consume(TokenType.IDENTIFIER)) {
                return false;
            }
            if (!consume(TokenType.RPAREN)) {
                return false;
            }
            if (!consume(TokenType.SEMICOLON)) {
                return false;
            }
            matchedRule = 3;
            return true;
        }

        boolean parseAssignment() {
            if (!consume(TokenType.IDENTIFIER)) {
                return false;
            }
            if (!consume(TokenType.ASSIGN)) {
                return false;
            }
            if (!consume(TokenType.IDENTIFIER)) {
                return false;
            }

            if (consume(TokenType.PLUS)) {
                matchedRule = 1;
            } else if (consume(TokenType.STAR)) {
                matchedRule = 2;
            } else {
                return false;
            }

            if (!consume(TokenType.IDENTIFIER)) {
                return false;
            }
            if (!consume(TokenType.SEMICOLON)) {
                return false;
            }
            return true;
        }

        int getMatchedRule() {
            return matchedRule;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter Statement:");
        String statement = scanner.nextLine();
        scanner.close();

        List<Token> tokens = Lexer.tokenize(statement);
        System.out.println("Tokens:");
        for (Token token : tokens) {
            if (token.type != TokenType.EOF) {
                System.out.println("  " + token);
            }
        }

        boolean hasUnknown = tokens.stream().anyMatch(token -> token.type == TokenType.UNKNOWN);
        if (hasUnknown) {
            System.out.println("Invalid Statement");
            return;
        }

        Parser parser = new Parser(tokens);
        boolean valid = parser.parse();

        if (valid) {
            System.out.println("Valid Statement (Rule " + parser.getMatchedRule() + ")");
        } else {
            System.out.println("Invalid Statement");
        }
    }
}
