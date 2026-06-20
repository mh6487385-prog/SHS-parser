import java.util.List;

public class Parser {
    private List<Token> tokens;
    private int index = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Token peek() {
        return tokens.get(index);
    }

    private void consume() {
        index++;
    }

    private void match(TokenType type) throws Exception {
        if (peek().type == type)
            consume();
        else
            throw new Exception("Expected " + type + " but found " + peek().type + " at line " + peek().line);
    }

    public String parse() {
        try {
            parseClass();
            return "Parsing Successful! Code matches Grammar.";
        } catch (Exception e) {
            return "Syntax Error: " + e.getMessage();
        }
    }

    private void parseClass() throws Exception {
        // class -> publicclass identifier { data_declaration constructor method }
        match(TokenType.PUBLIC_CLASS);
        match(TokenType.IDENTIFIER);
        match(TokenType.LBRACE);
        parseDataDeclaration();
        parseConstructor();
        parseMethod();
        match(TokenType.RBRACE);
    }

    private void parseDataDeclaration() throws Exception {
        // access_modifier static data_type identifier;
        if (peek().type == TokenType.ACCESS_MODIFIER) {
            consume(); // access_modifier
            if (peek().type == TokenType.STATIC)
                consume();
            match(TokenType.DATA_TYPE);
            match(TokenType.IDENTIFIER);
            match(TokenType.SEMICOLON);
            parseDataDeclaration(); // Recursive for epsilon
        }
    }

    private void parseConstructor() throws Exception {
        if (peek().type == TokenType.ACCESS_MODIFIER) {
            consume();
            match(TokenType.IDENTIFIER);
            match(TokenType.LPAREN);
            // Simple parameter check
            if (peek().type == TokenType.DATA_TYPE) {
                consume();
                match(TokenType.IDENTIFIER);
            }
            match(TokenType.RPAREN);
            match(TokenType.LBRACE);
            // Statements would go here
            match(TokenType.RBRACE);
        }
    }

    private void parseMethod() throws Exception {
        // Logic following method_signature
    }
}