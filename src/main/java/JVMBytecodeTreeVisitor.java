import javassist.bytecode.*;
import javassist.CannotCompileException;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.*;

public class JVMBytecodeTreeVisitor extends FormalGrammarBaseVisitor<Void>{
    private final ClassFile classFile;
    private final ConstPool cp;
    private Bytecode mainCode;
    private MethodInfo mainMethod;

    private int localIndex = 1;
    private Map<String,Integer> variableSlots = new HashMap<>();
    private Map<String, String> variableTypes = new HashMap<>();
    private Map<String,String> arrayElementTypes = new HashMap<>();
    private Map<String,String> functionDescriptors = new HashMap<>();
    private String currentReturnType = "void";
    private boolean sawReturn;

    public ClassFile getClassFile() {
        return classFile;
    }

    public JVMBytecodeTreeVisitor() {
        try {
            ClassFile classFile = new ClassFile(false, "Generated", null);
            classFile.setVersionToJava5();
            classFile.setAccessFlags(AccessFlag.PUBLIC);
            this.classFile = classFile;
            this.cp = classFile.getConstPool();

            MethodInfo constructor = new MethodInfo(cp, "<init>", "()V");
            constructor.setAccessFlags(AccessFlag.PUBLIC);
            Bytecode initCode = new Bytecode(cp, 1, 1);
            initCode.addAload(0);
            initCode.addInvokespecial("java/lang/Object", "<init>", "()V");
            initCode.addReturn(null);
            constructor.setCodeAttribute(initCode.toCodeAttribute());
            classFile.addMethod(constructor);

        } catch (Exception e) {
            throw new RuntimeException("Bytecode generation failed", e);
        }
    }

    @Override
    public Void visitProgram(FormalGrammarParser.ProgramContext ctx) {
        for (FormalGrammarParser.StatementContext st : ctx.statement()) {
            if (st.func() != null) {
                visitFunc(st.func());
            }
        }

        mainMethod = new MethodInfo(cp, "main", "([Ljava/lang/String;)V");
        mainMethod.setAccessFlags(AccessFlag.PUBLIC | AccessFlag.STATIC);
        mainCode = new Bytecode(cp, 10, 10);

        for (FormalGrammarParser.MainContext mc : ctx.main()) {
            visitMain(mc);
        }

        mainCode.addReturn(null);
        mainMethod.setCodeAttribute(mainCode.toCodeAttribute());
        try {
            classFile.addMethod(mainMethod);
        } catch (CannotCompileException e) {
            throw new RuntimeException("Failed to add main()", e);
        }
        return null;
    }

    @Override
    public Void visitReturn(FormalGrammarParser.ReturnContext ctx) {
        sawReturn = true;
        visit(ctx.expr());
        switch (currentReturnType) {
            case "int", "boolean" -> mainCode.add(Bytecode.IRETURN);
            case "double" -> mainCode.add(Bytecode.DRETURN);
            case "string" -> mainCode.add(Bytecode.ARETURN);
            case "void" -> mainCode.add(Bytecode.RETURN);
            default -> throw new RuntimeException("Unexpected return type: " + currentReturnType);
        }
        return null;
    }

    @Override
    public Void visitDeclaration(FormalGrammarParser.DeclarationContext ctx) {
        // Standalone element assignment like array[1] = 4
        if (ctx.arrayEle() != null
                && ctx.TYPES() == null
                && ctx.getChildCount() >= 3
                && ctx.getChild(1).getText().equals("=")
                && ctx.expr().size() == 1)
        {
            FormalGrammarParser.ArrayEleContext arr = ctx.arrayEle();
            String name = arr.ID().getText();
            int index = Integer.parseInt(arr.INT().getText());
            int slot = variableSlots.get(name);
            String elemType = arrayElementTypes.get(name);

            mainCode.addAload(slot);
            mainCode.addIconst(index);
            visit(ctx.expr(0));
            switch (elemType) {
                case "int": mainCode.add(Bytecode.IASTORE); break;
                case "boolean": mainCode.add(Bytecode.BASTORE); break;
                case "double":  mainCode.add(Bytecode.DASTORE); break;
                default: mainCode.add(Bytecode.AASTORE); break;
            }
            return null;
        }

        // Array declaration + optional initializer
        if (ctx.array() != null) {
            visitArray(ctx.array());

            if (!ctx.expr().isEmpty()) {
                String name = ctx.array().ID().getText();
                String elemType = arrayElementTypes.get(name);
                int slot = variableSlots.get(name);

                for (int i = 0; i < ctx.expr().size(); i++) {
                    mainCode.addAload(slot);
                    mainCode.addIconst(i);
                    visit(ctx.expr(i));
                    switch (elemType) {
                        case "int":     mainCode.add(Bytecode.IASTORE); break;
                        case "boolean": mainCode.add(Bytecode.BASTORE); break;
                        case "double":  mainCode.add(Bytecode.DASTORE); break;
                        default:        mainCode.add(Bytecode.AASTORE); break;
                    }

                }
            }
            return null;
        }

        // Compound assignment i.e. “x += 12;”
        if (ctx.ID().size()>0 && ctx.OPERATIONS()!=null && !ctx.expr().isEmpty()) {
            String var = ctx.ID(0).getText();
            String op = ctx.OPERATIONS().getText();
            FormalGrammarParser.ExprContext rhs = ctx.expr(0);
            handleCompoundAssignment(var, op, rhs);
            return null;
        }

        // Typed declaration with no “= expr”
        if (ctx.TYPES() != null && ctx.ID().size()>0 && ctx.expr().isEmpty()) {
            String type = ctx.TYPES().getText();
            String var  = ctx.ID().get(0).getText();
            switch (type) {
                case "int" -> {
                    mainCode.addIconst(0);
                    mainCode.addIstore(localIndex);
                    variableTypes.put(var, "int");
                    variableSlots.put(var, localIndex++);
                }
                case "double" -> {
                    mainCode.addLdc2w(0.0);
                    mainCode.addDstore(localIndex);
                    variableTypes.put(var, "double");
                    variableSlots.put(var, localIndex);
                    localIndex += 2;
                }
                case "boolean" -> {
                    mainCode.addIconst(0);
                    mainCode.addIstore(localIndex);
                    variableTypes.put(var, "boolean");
                    variableSlots.put(var, localIndex++);
                }
                case "string"  -> {
                    mainCode.add(Bytecode.ACONST_NULL);
                    mainCode.addAstore(localIndex);
                    variableTypes.put(var, "string");
                    variableSlots.put(var, localIndex);
                    localIndex++;
                }
                default -> throw new RuntimeException("Unsupported type in declaration: " + type);
            }
            return null;
        }

        // Typed declaration with “= expr”
        if (ctx.TYPES() != null && ctx.ID().size()>0 && !ctx.expr().isEmpty()) {
            String type = ctx.TYPES().getText();
            String var  = ctx.ID().get(0).getText();
            FormalGrammarParser.ExprContext expr = ctx.expr(0);

            switch (type) {
                case "int" -> handleIntAssignment(var, expr);
                case "double"  -> handleDoubleAssignment(var, expr);
                case "boolean" -> handleBooleanAssignment(var, expr);
                case "string"  -> handleStringAssignment(var, expr);
                default -> throw new RuntimeException("Unsupported type in declaration: " + type);
            }
            return null;
        }

        // Regular assignments i.e. “x = expr;”
        if (ctx.TYPES() == null && ctx.ID().size()>0 && !ctx.expr().isEmpty()) {
            String var = ctx.ID().get(0).getText();
            FormalGrammarParser.ExprContext expr = ctx.expr(0);
            String type = variableTypes.get(var);
            if (type == null) {
                throw new RuntimeException("Assignment to undeclared var: " + var);
            }

            // 1) push the RHS
            visit(expr);

            // 2) store into the existing slot
            int slot = variableSlots.get(var);
            switch (type) {
                case "int", "boolean" -> mainCode.addIstore(slot);
                case "double" -> mainCode.addDstore(slot);
                case "string" -> mainCode.addAstore(slot);
                default -> throw new RuntimeException("Unsupported assignment type: " + type);
            }
            return null;
        }

        return null;
    }

    @Override
    public Void visitFunc(FormalGrammarParser.FuncContext ctx) {
        sawReturn = false;

        String name = ctx.ID().getText();
        String returnType = ctx.TYPES().getText().toLowerCase();
        List<FormalGrammarParser.ParamContext> params = ctx.multiParamFunc() != null ? ctx.multiParamFunc().param() : Collections.emptyList();

        String desc = makeDescriptor(params, returnType);
        functionDescriptors.put(name, desc);

        MethodInfo mi = new MethodInfo(cp, name, desc);
        mi.setAccessFlags(AccessFlag.PUBLIC | AccessFlag.STATIC);
        Bytecode code = new Bytecode(cp, 20, 20);

        // register params
        int slot = 0;
        for (var p : params) {
            String t = p.TYPES().getText().toLowerCase();
            String id = p.ID(0).getText();
            variableSlots.put(id, slot);
            variableTypes.put(id, t);
            slot += t.equals("double") ? 2 : 1;
        }

        // compile body
        Bytecode oldMain = mainCode;
        String oldReturn = currentReturnType;
        mainCode = code;
        currentReturnType = returnType;
        for (var stmt : ctx.statement()) {
            visit(stmt);
        }

        if (!sawReturn) {
            switch (currentReturnType) {
                case "void" -> code.add(Bytecode.RETURN);
                case "int", "boolean" -> {
                    code.addIconst(0);
                    code.add(Bytecode.IRETURN);
                }
                case "double" -> {
                    code.addLdc2w(0.0);
                    code.add(Bytecode.DRETURN);
                }
                case "string" -> {
                    code.add(Bytecode.ACONST_NULL);
                    code.add(Bytecode.ARETURN);
                }
            }
        }

        mainCode = oldMain;
        currentReturnType = oldReturn;
        mi.setCodeAttribute(code.toCodeAttribute());

        // add method (ignore duplicates)
        try {
            classFile.addMethod(mi);
        } catch (DuplicateMemberException ignored) {}

        return null;
    }

    @Override
    public Void visitStatement(FormalGrammarParser.StatementContext ctx) {
        // array‐element assignment, e.g. fameScores[1] = 4;
        if (ctx.expr().size() == 2 && ctx.getChildCount() >= 3 && ctx.getChild(1).getText().equals("=")) {
            ParseTree lhs = ctx.getChild(0);
            FormalGrammarParser.ExprContext rhs = ctx.expr(1);

            // Check if it's an array element assignment
            boolean isBracketedArray = lhs.getChildCount() == 4 &&
                    lhs.getChild(1).getText().equals("[") &&
                    lhs.getChild(3).getText().equals("]");

            if (ctx.expr(0).arrayEle() != null || isBracketedArray) {
                String name;
                int index;

                if (ctx.expr(0).arrayEle() != null) {
                    var arr = ctx.expr(0).arrayEle();
                    name = arr.ID().getText();
                    index = Integer.parseInt(arr.INT().getText());
                } else {
                    name = lhs.getChild(0).getText();
                    index = Integer.parseInt(lhs.getChild(2).getText());
                }

                int slot = variableSlots.get(name);
                String elemType = arrayElementTypes.get(name);

                mainCode.addAload(slot);     // load array ref
                mainCode.addIconst(index);   // push index
                visit(rhs);                  // push value

                switch (elemType) {
                    case "int":     mainCode.add(Bytecode.IASTORE); break;
                    case "boolean": mainCode.add(Bytecode.BASTORE); break;
                    case "double":  mainCode.add(Bytecode.DASTORE); break;
                    default:        mainCode.add(Bytecode.AASTORE); break;
                }
                return null;
            }
        }

        if (ctx.return_() != null) {
            return visitReturn(ctx.return_());
        }

        // Declaration
        if (ctx.declaration() != null) {
            return visitDeclaration(ctx.declaration());
        }

        // print(...)
        if (ctx.print() != null) {
            return visitPrint(ctx.print());
        }

        // if-statement
        if (ctx.ifStatement() != null) {
            return visitIfStatement(ctx.ifStatement());
        }

        // plain “x = y;” assignment
        if (ctx.expr().size() == 2 && ctx.getChildCount() >= 3 && ctx.getChild(1).getText().equals("=")) {
            String varName = ctx.expr(0).getText();
            FormalGrammarParser.ExprContext rhs = ctx.expr(1);

            String type = variableTypes.get(varName);
            Integer slot = variableSlots.get(varName);
            if (type == null || slot == null) {
                throw new RuntimeException("Assignment to undeclared var: " + varName);
            }

            // generate RHS
            visit(rhs);

            // store back into the slot
            switch (type) {
                case "int", "boolean" -> mainCode.addIstore(slot);
                case "double" -> mainCode.addDstore(slot);
                case "string" -> mainCode.addAstore(slot);
                default -> throw new RuntimeException("Unsupported type for assignment: " + type);
            }
            return null;
        }

        // any other single-expr statement (e.g. a function call)
        if (ctx.expr().size() == 1 && ctx.getChildCount() == 2) {
            return visitExpr(ctx.expr(0));
        }

        // nothing matched
        return null;
    }

    @Override
    public Void visitExpr(FormalGrammarParser.ExprContext ctx) {
        // 0) inline array‐load: ID '[' expr ']'
        if (ctx.getChildCount() == 4 && ctx.ID() != null && ctx.getChild(1).getText().equals("[") && ctx.getChild(3).getText().equals("]")) {
            String name = ctx.ID().getText();
            int slot = variableSlots.get(name);
            String elemT = arrayElementTypes.get(name);

            mainCode.addAload(slot);

            visit(ctx.expr(0));

            switch (elemT) {
                case "int" -> mainCode.add(Bytecode.IALOAD);
                case "boolean" -> mainCode.add(Bytecode.BALOAD);
                case "double"  -> mainCode.add(Bytecode.DALOAD);
                default -> mainCode.add(Bytecode.AALOAD);
            }
            return null;
        }


        // Parentheses: (expr)
        if (ctx.getChildCount() == 3 &&
                ctx.getChild(0).getText().equals("(") &&
                ctx.getChild(2).getText().equals(")")) {
            return visit(ctx.expr(0));
        }

        // Function call
        if ( ctx.callingFunc() != null ) {
            String fname = ctx.callingFunc().ID().getText();
            String descriptor = functionDescriptors.get(fname);
            if (descriptor == null) {
                throw new RuntimeException("Function not found or descriptor missing for: " + fname);
            }
            if (ctx.callingFunc().argumentList() != null) {
                for (FormalGrammarParser.ExprContext a : ctx.callingFunc().argumentList().expr()) {
                    visit(a);
                }
            }
            mainCode.addInvokestatic("Generated", fname, functionDescriptors.get(fname));
            return null;
        }


        // 2) Literals & variable refs & array-loads
        if (ctx.INT() != null) {
            mainCode.addIconst(Integer.parseInt(ctx.INT().getText()));
            return null;
        } else if (ctx.DOUBLE() != null) {
            mainCode.addLdc2w(Double.parseDouble(ctx.DOUBLE().getText()));
            return null;
        } else if (ctx.TRUE() != null || ctx.FALSE() != null) {
            mainCode.addIconst(ctx.TRUE() != null ? 1 : 0);
            return null;
        } else if (ctx.STRING() != null) {
            String lit = ctx.STRING().getText();
            mainCode.addLdc(lit.substring(1, lit.length()-1));
            return null;
        } else if (ctx.ID() != null && ctx.getChildCount() == 1) {
            String var = ctx.ID().getText();
            String type = variableTypes.get(var);
            int slot    = variableSlots.get(var);
            switch(type) {
                case "int", "boolean" -> mainCode.addIload(slot);
                case "double"         -> mainCode.addDload(slot);
                case "string"         -> mainCode.addAload(slot);
                default -> throw new RuntimeException("Unsupported var type: "+type);
            }
            return null;
        } else if (ctx.arrayEle() != null) {
            visitArrayEle(ctx.arrayEle());
            return null;
        }

        // 3) Boolean logic (must come *before* arithmetic/comparison)
        if (ctx.NOT() != null) {
            visit(ctx.expr(0));
            mainCode.addIconst(1);
            mainCode.add(Bytecode.IXOR);
            return null;
        }
        if (ctx.AND() != null) {
            visit(ctx.expr(0));
            visit(ctx.expr(1));
            mainCode.add(Bytecode.IAND);
            return null;
        }
        if (ctx.OR() != null) {
            visit(ctx.expr(0));
            visit(ctx.expr(1));
            mainCode.add(Bytecode.IOR);
            return null;
        }

        // 4) Arithmetic (only when OPERATIONS token is present)
        if (ctx.OPERATIONS() != null) {
            visit(ctx.expr(0));
            visit(ctx.expr(1));
            String op = ctx.OPERATIONS().getText();
            // detect double vs int if you need double support:
            // boolean isDouble = ... ;
            // if (isDouble) emitDoubleBinaryOperation(op);
            // else         emitIntBinaryOperation(op);
            emitIntBinaryOperation(op);
            return null;
        }

        // 5) Comparison (==, <>, <, etc.) and remainder of childCount==3
        if (ctx.getChildCount() == 3
                && ctx.expr(0) != null
                && ctx.expr(1) != null) {
            String op = ctx.getChild(1).getText();
            visit(ctx.expr(0));
            visit(ctx.expr(1));
            boolean isDouble = ctx.expr(0).getText().contains(".")
                    || ctx.expr(1).getText().contains(".");
            switch (op) {
                case "==" -> mainCode.add(isDouble ? Bytecode.DCMPL : Bytecode.IF_ICMPEQ);
                // ... your other comparators ...
                default -> throw new RuntimeException("Unsupported op: " + op);
            }
            return null;
        }

        throw new RuntimeException("Unsupported expr: " + ctx.getText());
    }


    @Override
    public Void visitIfStatement(FormalGrammarParser.IfStatementContext ctx) {
        // 1) compile the two sides
        visit(ctx.condition(0).expr(0));
        visit(ctx.condition(0).expr(1));

        // 2) pick the right opcode
        String op = ctx.condition(0).COMPARATOR().getText();
        int cmp = switch(op) {
            case "==" -> Bytecode.IF_ICMPNE;
            case "<>" -> Bytecode.IF_ICMPEQ;
            case "<"  -> Bytecode.IF_ICMPGE;
            case "<=" -> Bytecode.IF_ICMPGT;
            case ">"  -> Bytecode.IF_ICMPLE;
            case ">=" -> Bytecode.IF_ICMPLT;
            default   -> throw new RuntimeException("Unknown comparator: "+op);
        };

        // 3) emit compare + two-byte placeholder
        int startPc    = mainCode.currentPc();
        mainCode.addOpcode(cmp);
        int placeholder = mainCode.currentPc();
        mainCode.add((byte)0);
        mainCode.add((byte)0);

        // 4) THEN block
        for (var stmt : ctx.statement()) {
            visit(stmt);
        }

        // 5) patch “false→afterThen”
        int afterThen = mainCode.currentPc();
        int offset    = afterThen - (startPc + 3);
        mainCode.write16bit(offset, placeholder);

        return null;
    }

    @Override
    public Void visitArray(FormalGrammarParser.ArrayContext ctx) {
        // Array ID LSQUARE ((INT COLN TYPES) | (TYPES)) RSQUARE
        String name     = ctx.ID().getText();
        boolean hasSize = ctx.INT() != null;
        String elemType = ctx.TYPES().getText(); // e.g. "int", "string", "boolean", "double"

        if (hasSize) {
            int len = Integer.parseInt(ctx.INT().getText());
            mainCode.addIconst(len);
        } else {
            // dynamic: start empty
            mainCode.addIconst(0);
        }

        switch (elemType) {
            case "int" -> {
                mainCode.addOpcode(Bytecode.NEWARRAY);
                mainCode.add(Bytecode.T_INT);
            }
            case "boolean" -> {
                mainCode.addOpcode(Bytecode.NEWARRAY);
                mainCode.add(Bytecode.T_BOOLEAN);
            }
            case "double" -> {
                mainCode.addOpcode(Bytecode.NEWARRAY);
                mainCode.add(Bytecode.T_DOUBLE);
            }
            default -> {
                mainCode.addOpcode(Bytecode.ANEWARRAY);
                int classIndex = cp.addClassInfo("java/lang/String");
                mainCode.addIndex(classIndex);
            }
        }

        int slot = localIndex++;
        mainCode.addAstore(slot);
        variableSlots.put(name, slot);
        arrayElementTypes.put(name, elemType);

        return null;
    }

    @Override
    public Void visitArrayEle(FormalGrammarParser.ArrayEleContext ctx) {
        // ArrayEle: ID LSQUARE INT RSQUARE
        String name     = ctx.ID().getText();
        int slot = variableSlots.get(name);
        String elemType = arrayElementTypes.get(name);
        int index = Integer.parseInt(ctx.INT().getText());

        mainCode.addAload(slot);
        mainCode.addIconst(index);

        switch (elemType) {
            case "int" -> mainCode.add(Bytecode.IALOAD);
            case "boolean" -> mainCode.add(Bytecode.BALOAD);
            case "double" -> mainCode.add(Bytecode.DALOAD);
            default -> mainCode.add(Bytecode.AALOAD);
        }
        return null;
    }

    @Override
    public Void visitPrint(FormalGrammarParser.PrintContext ctx) {
        mainCode.addGetstatic("java/lang/System", "out", "Ljava/io/PrintStream;");

        FormalGrammarParser.ExprContext e = ctx.expr();
        visit(e);

        if (e.expr().size()==1 && e.getText().startsWith("(") && e.getText().endsWith(")")) {
            e = e.expr(0);
        }

        String desc;
        boolean isInlineIndex = e.getChildCount()==4 && e.getChild(1).getText().equals("[") && e.getChild(3).getText().equals("]");
        if (e.arrayEle()!=null || isInlineIndex) {
            String arrName;
            if (e.arrayEle()!=null) {
                arrName = e.arrayEle().ID().getText();
            } else {
                arrName = e.getChild(0).getText();  // inline ID '[' idx ']'
            }
            String elemType = arrayElementTypes.get(arrName);
            switch(elemType) {
                case "int":     desc="(I)V"; break;
                case "boolean": desc="(Z)V"; break;
                case "double":  desc="(D)V"; break;
                default: desc="(Ljava/lang/Object;)V"; break;
            }
        }
        else if (e.STRING()!=null || "string".equals(variableTypes.get(e.getText())))
        {
            desc="(Ljava/lang/String;)V";
        }
        else if (e.TRUE()!=null || e.FALSE()!=null || "boolean".equals(variableTypes.get(e.getText())) || e.AND()!=null || e.OR()!=null || e.NOT()!=null)
        {
            desc="(Z)V";
        }
        else if (e.INT()!=null || "int".equals(variableTypes.get(e.getText())))
        {
            desc="(I)V";
        }
        else if (e.DOUBLE()!=null || "double".equals(variableTypes.get(e.getText())))
        {
            desc="(D)V";
        }
        else {
            desc="(Ljava/lang/Object;)V";
        }

        mainCode.addInvokevirtual("java/io/PrintStream", "println", desc);
        return null;
    }

    private void handleStringAssignment(String var, FormalGrammarParser.ExprContext expr) {
        int slot = localIndex++;
        variableSlots.put(var, slot);
        variableTypes.put(var, "string");

        if (expr.STRING() != null) {
            String raw = expr.STRING().getText();
            String lit = raw.substring(1, raw.length() - 1);
            mainCode.addLdc(lit);
        }
        else if (expr.ID() != null) {
            String srcVar = expr.ID().getText();
            Integer srcSlot = variableSlots.get(srcVar);
            if (srcSlot == null) {
                throw new RuntimeException("Undeclared string var: " + srcVar);
            }
            mainCode.addAload(srcSlot);
        }
        else {
            throw new RuntimeException(
                    "Unsupported expression for string assignment: " + expr.getText());
        }
        mainCode.addAstore(slot);
    }

    private void handleIntAssignment(String var, FormalGrammarParser.ExprContext expr) {
        // 1) allocate a new slot
        int slot = localIndex++;
        variableSlots.put(var, slot);
        variableTypes.put(var, "int");

        // 2) compile ANY expression: literal, arithmetic, or a function call
        visit(expr);

        // 3) store the int result
        mainCode.addIstore(slot);
    }

    private void handleDoubleAssignment(String var, FormalGrammarParser.ExprContext expr) {
        // “expr OP expr”
        if (expr.getChildCount() == 3
                && expr.expr(0) instanceof FormalGrammarParser.ExprContext
                && expr.expr(1) instanceof FormalGrammarParser.ExprContext)
        {
            visit(expr.expr(0));
            visit(expr.expr(1));
            String op = expr.getChild(1).getText();
            emitDoubleBinaryOperation(op);

            mainCode.addDstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "double");
            localIndex += 2;  // double uses two slots
        }
        // simple literal i.e. “double var = 3.14;”
        else if (expr.DOUBLE() != null) {
            double val = Double.parseDouble(expr.DOUBLE().getText());
            mainCode.addLdc2w(val);
            mainCode.addDstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "double");
            localIndex += 2;
        }
        else {
            throw new RuntimeException("Unsupported expression for double assignment: " + expr.getText());
        }
    }

    private void handleBooleanAssignment(String var, FormalGrammarParser.ExprContext expr) {
        // 1) allocate your local slot
        int slot = localIndex++;
        variableSlots.put(var, slot);
        variableTypes.put(var, "boolean");

        // 2) compile *any* boolean expression—nested, with AND/OR/NOT, parentheses, etc.
        visit(expr);

        // 3) store the resulting 0/1 into the slot
        mainCode.addIstore(slot);
    }

    private void handleCompoundAssignment(String var, String op, FormalGrammarParser.ExprContext expr) {
        if (!variableSlots.containsKey(var) || !variableTypes.containsKey(var)) {
            throw new RuntimeException("Compound assignment on undeclared var: " + var);
        }
        int slot = variableSlots.get(var);
        String type = variableTypes.get(var);

        switch (type) {
            case "int" -> {
                // Load original value (ILOAD <slot>)
                mainCode.addIload(slot);

                // Load right‐hand int literal
                if (expr.INT() != null) {
                    int val = Integer.parseInt(expr.INT().getText());
                    mainCode.addIconst(val);
                } else {
                    throw new RuntimeException("Compound assignment requires int literal: " + expr.getText());
                }

                String baseOp = op.replace("=", "");
                emitIntBinaryOperation(baseOp);

                // Store result back into slot
                mainCode.addIstore(slot);
            }
            case "double" -> {
                mainCode.addDload(slot);

                if (expr.DOUBLE() != null) {
                    double val = Double.parseDouble(expr.DOUBLE().getText());
                    mainCode.addLdc2w(val);
                } else {
                    throw new RuntimeException("Compound assignment requires double literal: " + expr.getText());
                }

                String baseOp = op.replace("=", "");
                emitDoubleBinaryOperation(baseOp);

                mainCode.addDstore(slot);
            }
            default -> throw new RuntimeException("Compound assignment not supported for type: " + type);
        }
    }

    private void emitIntBinaryOperation(String op) {
        switch (op) {
            case "+"  -> mainCode.add(Bytecode.IADD);
            case "-"  -> mainCode.add(Bytecode.ISUB);
            case "*"  -> mainCode.add(Bytecode.IMUL);
            case "/"  -> mainCode.add(Bytecode.IDIV);
            case "%"  -> mainCode.add(Bytecode.IREM);
            case "**" -> mainCode.addInvokestatic("java/lang/Math", "pow", "(DD)D");
            default   -> throw new RuntimeException("Unsupported int op: " + op);
        }
    }

    private void emitDoubleBinaryOperation(String op) {
        switch (op) {
            case "+"  -> mainCode.add(Bytecode.DADD);
            case "-"  -> mainCode.add(Bytecode.DSUB);
            case "*"  -> mainCode.add(Bytecode.DMUL);
            case "/"  -> mainCode.add(Bytecode.DDIV);
            case "%"  -> mainCode.add(Bytecode.DREM);
            case "**" -> mainCode.addInvokestatic("java/lang/Math", "pow", "(DD)D");
            default   -> throw new RuntimeException("Unsupported double op: " + op);
        }
    }

    private int booleanLiteralToInt(String boolText) {
        switch (boolText) {
            case "true" -> {
                return 1;
            }
            case "false" -> {
                return 0;
            }
            default -> throw new RuntimeException("Invalid boolean literal: " + boolText);
        }
    }

    private String makeDescriptor(List<FormalGrammarParser.ParamContext> params, String returnType) {
        StringBuilder sb = new StringBuilder("(");
        for (FormalGrammarParser.ParamContext p : params) {
            String t = p.TYPES().getText();
            switch (t) {
                case "int", "boolean" -> sb.append("I");
                case "double" -> sb.append("D");
                case "string" -> sb.append("Ljava/lang/String;");
                default -> sb.append("Ljava/lang/Object;");
            }
        }
        sb.append(")");
        switch (returnType) {
            case "int", "boolean" -> sb.append("I");
            case "double" -> sb.append("D");
            case "string" -> sb.append("Ljava/lang/String;");
            case "void" -> sb.append("V");
            default -> sb.append("Ljava/lang/Object;");
        }
        return sb.toString();
    }


}
