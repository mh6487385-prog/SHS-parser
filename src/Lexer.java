import java.util.*;
import java.util.regex.*;

public class Lexer {
    private String input;
    private int line = 1;

    public Lexer(String input) {
        this.input = input;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        // Basic Regex for grammar symbols
        Pattern pattern = Pattern.compile(
                "(publicclass)|(public|private)|(static)|(void|byte|short|int|long)|(return)|(if)|" +
                        "([a-zA-Z][a-zA-Z0-9]*)|([0-9]+)|(==|!=|<=|>=|<|>)|(\\+|-|\\*|/|%)|(\\{)|(\\})|(\\()|(\\))|(;)|(=)|(\\.)|(\\s+)");
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            if (matcher.group(1) != null)
                tokens.add(new Token(TokenType.PUBLIC_CLASS, matcher.group(1), line));
            else if (matcher.group(2) != null)
                tokens.add(new Token(TokenType.ACCESS_MODIFIER, matcher.group(2), line));
            else if (matcher.group(3) != null)
                tokens.add(new Token(TokenType.STATIC, matcher.group(3), line));
            else if (matcher.group(4) != null)
                tokens.add(new Token(TokenType.DATA_TYPE, matcher.group(4), line));
            else if (matcher.group(5) != null)
                tokens.add(new Token(TokenType.RETURN, matcher.group(5), line));
            else if (matcher.group(6) != null)
                tokens.add(new Token(TokenType.IF, matcher.group(6), line));
            else if (matcher.group(7) != null)
                tokens.add(new Token(TokenType.IDENTIFIER, matcher.group(7), line));
            else if (matcher.group(8) != null)
                tokens.add(new Token(TokenType.INT_LITERAL, matcher.group(8), line));
            else if (matcher.group(9) != null)
                tokens.add(new Token(TokenType.REL_OP, matcher.group(9), line));
            else if (matcher.group(10) != null)
                tokens.add(new Token(TokenType.ARITH_OP, matcher.group(10), line));
            else if (matcher.group(11) != null)
                tokens.add(new Token(TokenType.LBRACE, "{", line));
            else if (matcher.group(12) != null)
                tokens.add(new Token(TokenType.RBRACE, "}", line));
            else if (matcher.group(13) != null)
                tokens.add(new Token(TokenType.LPAREN, "(", line));
            else if (matcher.group(14) != null)
                tokens.add(new Token(TokenType.RPAREN, ")", line));
            else if (matcher.group(15) != null)
                tokens.add(new Token(TokenType.SEMICOLON, ";", line));
            else if (matcher.group(16) != null)
                tokens.add(new Token(TokenType.ASSIGN, "=", line));
            else if (matcher.group(17) != null)
                tokens.add(new Token(TokenType.DOT, ".", line));
            else if (matcher.group(18) != null && matcher.group(18).contains("\n"))
                line++;
        }
        tokens.add(new Token(TokenType.EOF, "End of File", line));
        return tokens;
    }
}