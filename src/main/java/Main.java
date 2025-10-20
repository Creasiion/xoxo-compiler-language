import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;



public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: java Main [--semantic] <file.xoxo>");
            System.exit(1);
        }

        boolean semanticOnly = false;
        String filename = null;
        for (String a : args) {
            if (a.equals("--semantic")) semanticOnly = true;
            else if (filename == null) filename = a;
            else {
                System.err.println("Unknown arg: " + a);
                System.exit(1);
            }
        }
        if (filename == null) {
            System.err.println("No input file.");
            System.exit(1);
        }

        Path source = Paths.get(filename);

        // 1) Lex & parse
        CharStream cs = CharStreams.fromPath(source);
        FormalGrammarLexer lex = new FormalGrammarLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        FormalGrammarParser parser = new FormalGrammarParser(tokens);
        ParseTree tree = parser.program();

        // 2) Semantic analysis
        SemanticAnalysis sem = new SemanticAnalysis();
        ParseTreeWalker.DEFAULT.walk(sem, tree);
        List<String> errs = sem.getErrors();

        if (semanticOnly) {
            if (!errs.isEmpty()) {
                System.err.println("Semantic errors:");
                errs.forEach(e -> System.err.println("- " + e));
            }
            System.out.println("Symbol tables:");
            sem.printSymbolTables();
            return;
        }

        if (!errs.isEmpty()) {
            System.err.println("Aborting codegen due to semantic errors:");
            errs.forEach(e -> System.err.println("- " + e));
            System.exit(1);
        }


        // 3) Codegen using bytecode listener
        ProcessorCompiler gen = new ProcessorCompiler(Paths.get("out"));
        gen.compile(source);

        System.out.println("Compilation finished. To run the generated code, execute:");
        System.out.println("    java -cp " + Paths.get("out").toAbsolutePath() + " Generated");
    }

    // FROM PREVIOUS PART OF IMPLEMENTATION TO MAKE SURE WE CAN LEX, PARSE, AND VIEW SEMANTICS

    private static void runLex(FormalGrammarLexer lexer) {
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill(); // tokenize the whole input to capture errors before printing out tokens

        for (Token token : tokens.getTokens()) {
            String tokenName = lexer.getVocabulary().getSymbolicName(token.getType());
            System.out.printf("Token: %s | Text: %s | Start: line %d, column %d | Stop Index: %d%n",
                    tokenName, token.getText(), token.getLine(), token.getCharPositionInLine(), token.getStopIndex());
        }
    }


    private static void runParse(CommonTokenStream tokenStream) {
        tokenStream.fill(); // Prints out Lexer errors
        FormalGrammarParser parser = new FormalGrammarParser(tokenStream);
        ParseTree tree = parser.program();
        System.out.println();
        System.out.println(tree.toStringTree(parser));
        System.out.println();
    }

    private static void runSemantic(CommonTokenStream tokenStream) {
        FormalGrammarParser parser = new FormalGrammarParser(tokenStream);

        ParseTree tree = parser.program();

        SemanticAnalysis semanticAnalyzer = new SemanticAnalysis();
        ParseTreeWalker.DEFAULT.walk(semanticAnalyzer, tree);

        // Print errors (if any)
        List<String> errors = semanticAnalyzer.getErrors();
        if (!errors.isEmpty()) {
            System.err.println("## Semantic Errors:");
            errors.forEach(error -> System.err.println("- " + error));
        }

        // Print symbol tables in Markdown format
        System.out.println("## Symbol Tables:");
        semanticAnalyzer.printSymbolTables();
    }

}