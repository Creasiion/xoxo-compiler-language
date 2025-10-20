import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javassist.bytecode.ClassFile;

public class ProcessorCompiler {
    private final Path outDir;

    public ProcessorCompiler(Path outDir) throws Exception {
        this.outDir = outDir;
        Files.createDirectories(outDir);
    }

    public void compile(Path sourceFile) throws Exception {
        System.err.println("→ compile(...) started");
        // Step 1: Lex and parse the source
        CharStream cs = CharStreams.fromPath(sourceFile);
        FormalGrammarLexer lexer = new FormalGrammarLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FormalGrammarParser parser = new FormalGrammarParser(tokens);
        ParseTree tree = parser.program();

        // Step 2: Walk the parse tree with the bytecode-generating listener
        /*FormalGrammarJVMBytecodeTreeListener bytecodeListener = new FormalGrammarJVMBytecodeTreeListener();
        ParseTreeWalker walker = new ParseTreeWalker();
        walker.walk(bytecodeListener, tree);*/
        JVMBytecodeTreeVisitor visitor = new JVMBytecodeTreeVisitor();
        visitor.visit(tree);
        ClassFile classFile = visitor.getClassFile();
        System.err.println("→ back from visitor.visit(...) without exception");

        // Step 3: Retrieve the generated ClassFile and write to disk
        Path classFilePath = outDir.resolve("Generated.class");

        try (DataOutputStream os = new DataOutputStream(new FileOutputStream(classFilePath.toFile()))) {
            classFile.write(os);
        }

        System.out.println("Class generated at: " + classFilePath);
    }
}