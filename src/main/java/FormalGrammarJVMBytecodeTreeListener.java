import javassist.bytecode.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import javassist.CannotCompileException;


public class FormalGrammarJVMBytecodeTreeListener extends FormalGrammarBaseListener {
    private final ClassFile classFile;
    private final ConstPool cp;
    private Bytecode mainCode;
    private MethodInfo mainMethod;

    private int localIndex = 1;
    private Map<String, Integer> variableSlots = new HashMap<>();
    private final Map<String, String> variableTypes = new HashMap<>();
    private final List<Integer> jumpFixupPositions = new ArrayList<>();


    public ClassFile getClassFile() {
        return classFile;
    }

    public FormalGrammarJVMBytecodeTreeListener() {
        try {
            ClassFile classFile = new ClassFile(false, "Generated", null);
            classFile.setVersionToJava5();
            classFile.setAccessFlags(AccessFlag.PUBLIC);
            this.classFile = classFile;
            this.cp = classFile.getConstPool();

            MethodInfo constructor = new MethodInfo(cp, "<init>", "()V");
            constructor.setAccessFlags(AccessFlag.PUBLIC);
            Bytecode initCode = new Bytecode(cp, /*maxStack*/1, /*maxLocals*/1);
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
    public void enterProgram(FormalGrammarParser.ProgramContext ctx) {
        mainMethod = new MethodInfo(cp, "main", "([Ljava/lang/String;)V");
        mainMethod.setAccessFlags(AccessFlag.PUBLIC | AccessFlag.STATIC);
        mainCode = new Bytecode(cp, 5, 10);
    }

    @Override
    public void exitProgram(FormalGrammarParser.ProgramContext ctx) {
        mainCode.addReturn(null);
        mainMethod.setCodeAttribute(mainCode.toCodeAttribute());

        try {
            classFile.addMethod(mainMethod);
        }
        catch (CannotCompileException e) {
            throw new RuntimeException("Failed to finalize main()", e);
        }
    }

    private int emitIfEqPlaceholder(int slotIndex, boolean compareToTrue) {
        // Load the boolean variable from its slot:
        mainCode.addIload(slotIndex);

        // If we want “if (var == true)”: use IFEQ (jump when var==0).
        // If we want “if (var == false)”: use IFNE (jump when var!=0).
        int opcode = compareToTrue ? Bytecode.IFEQ : Bytecode.IFNE;

        int pos = mainCode.currentPc();
        mainCode.addOpcode(opcode);
        mainCode.addIndex(0);   // reserve exactly 2 bytes for the 16‐bit offset
        return pos;
    }

    @Override
    public void enterIfStatement(FormalGrammarParser.IfStatementContext ctx) {
        System.err.println("⌦ enterIfStatement → " + ctx.getText());

        // 1) Extract the left‐hand variable name (e.g. "isSlay") from condition:
        //    condition : expr (==) expr
        String varName = ctx.condition(0).expr(0).getText();    // e.g. "isSlay"
        Integer slot   = variableSlots.get(varName);
        if (slot == null) {
            throw new RuntimeException("Unknown variable in if: " + varName);
        }

        // 2) Extract the literal side ("true" or "false"):
        String literalSide = ctx.condition(0).expr(1).getText(); // e.g. "true"
        boolean compareToTrue = literalSide.equals("true");

        // 3) Emit “iload <slot>; ifeq/ifne <placeholder>”:
        int branchPos = emitIfEqPlaceholder(slot, compareToTrue);
        jumpFixupPositions.add(branchPos);
    }

    @Override
    public void exitIfStatement(FormalGrammarParser.IfStatementContext ctx) {
        System.err.println("⌦ exit if-statement() 🔍 → " + ctx.getText());
        int afterThen = mainCode.currentPc();
        int pos = jumpFixupPositions.remove(jumpFixupPositions.size() - 1);
        int offset = afterThen - (pos + 3);
        mainCode.write16bit(offset, pos + 1);
    }

    @Override
    public void enterPrint(FormalGrammarParser.PrintContext ctx) {
        System.err.println("⌦ enterPrint() 🔍 → " + ctx.getText());
        String exprText = ctx.expr().getText();

        // Check if it's a string literal (e.g., gossip("Hello"))
        if (exprText.startsWith("\"") && exprText.endsWith("\"")) {
            String lit = exprText.substring(1, exprText.length() - 1); // remove quotes
            mainCode.addGetstatic("java/lang/System", "out", "Ljava/io/PrintStream;");
            int index = cp.addStringInfo(lit);
            mainCode.addLdc(index);
            mainCode.addInvokevirtual("java/io/PrintStream", "println", "(Ljava/lang/String;)V");
        }
        // Otherwise assume it's a variable
        else if (variableSlots.containsKey(exprText)) {
            int slot = variableSlots.get(exprText);
            String type = variableTypes.get(exprText);

            mainCode.addGetstatic("java/lang/System", "out", "Ljava/io/PrintStream;");
            if ("double".equals(type)) {
                mainCode.addDload(slot);
                mainCode.addInvokevirtual("java/io/PrintStream", "println", "(D)V");
            } else if ("int".equals(type)) {
                mainCode.addIload(slot);
                mainCode.addInvokevirtual("java/io/PrintStream", "println", "(I)V");
            } else if ("boolean".equals(type)) {
                mainCode.addIload(slot);
                mainCode.addInvokevirtual("java/io/PrintStream", "println", "(Z)V");
            } else {
                throw new RuntimeException("Unsupported type for gossip: " + type);
            }
        } else {
            throw new RuntimeException("Unknown identifier in gossip: " + exprText);
        }
    }


    @Override
    public void enterDeclaration(FormalGrammarParser.DeclarationContext ctx) {
        if (ctx.TYPES() != null && ctx.ID() != null && ctx.expr().size() > 0) {
            String type = ctx.TYPES().getText();
            String var = ctx.ID().get(0).getText();

            FormalGrammarParser.ExprContext expr = ctx.expr(0);

            if (type.equals("int")) {
                handleIntAssignment(var, expr);
            }
            if (type.equals("double")) {
                handleDoubleAssignment(var, expr);
            }if (type.equals("boolean")) {
                handleBooleanAssignment(var, expr);
            }
        }else if (ctx.ID() != null && ctx.OPERATIONS() != null && ctx.expr().size() > 0) {
            String var = ctx.ID().get(0).getText();
            String op = ctx.OPERATIONS().getText();
            FormalGrammarParser.ExprContext expr = ctx.expr(0);
            handleCompoundAssignment(var, op, expr);
        }

    }

    private void handleIntAssignment(String var, FormalGrammarParser.ExprContext expr) {
        if (expr.getChildCount() == 3 &&
                expr.getChild(0) instanceof FormalGrammarParser.ExprContext &&
                expr.getChild(2) instanceof FormalGrammarParser.ExprContext) {

            // expr OP expr
            FormalGrammarParser.ExprContext left = (FormalGrammarParser.ExprContext) expr.getChild(0);
            FormalGrammarParser.ExprContext right = (FormalGrammarParser.ExprContext) expr.getChild(2);
            String op = expr.getChild(1).getText();

            int leftVal = Integer.parseInt(left.getText());
            int rightVal = Integer.parseInt(right.getText());

            mainCode.addIconst(leftVal);
            mainCode.addIconst(rightVal);
            emitIntBinaryOperation(op);

            mainCode.addIstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "int");
            localIndex++;
        } else if (expr.INT() != null) {

            int val = Integer.parseInt(expr.INT().getText());
            mainCode.addIconst(val);
            mainCode.addIstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "int");
            localIndex++;
        } else {
            throw new RuntimeException("Unsupported expression type for int assignment.");
        }
    }

    private void handleDoubleAssignment(String var, FormalGrammarParser.ExprContext expr) {
        if (expr.getChildCount() == 3 &&
                expr.getChild(0) instanceof FormalGrammarParser.ExprContext &&
                expr.getChild(2) instanceof FormalGrammarParser.ExprContext) {

            FormalGrammarParser.ExprContext left = (FormalGrammarParser.ExprContext) expr.getChild(0);
            FormalGrammarParser.ExprContext right = (FormalGrammarParser.ExprContext) expr.getChild(2);
            String op = expr.getChild(1).getText();

            double leftVal = Double.parseDouble(left.getText());
            double rightVal = Double.parseDouble(right.getText());

            mainCode.addLdc2w(leftVal);
            mainCode.addLdc2w(rightVal);
            emitDoubleBinaryOperation(op);

            mainCode.addDstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "double");
            localIndex += 2; // double uses 2 slots
        } else if (expr.DOUBLE() != null) {
            double val = Double.parseDouble(expr.DOUBLE().getText());
            mainCode.addLdc2w(val);
            mainCode.addDstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "double");
            localIndex += 2;
        } else {
            throw new RuntimeException("Unsupported double assignment expression.");
        }
    }

    private void emitIntBinaryOperation(String op) {
        switch (op) {
            case "+" -> mainCode.add(Bytecode.IADD);
            case "-" -> mainCode.add(Bytecode.ISUB);
            case "*" -> mainCode.add(Bytecode.IMUL);
            case "/" -> mainCode.add(Bytecode.IDIV);
            case "%" -> mainCode.add(Bytecode.IREM);
            case "**" -> mainCode.addInvokestatic("java/lang/Math", "pow", "(DD)D");
            default -> throw new RuntimeException("Unsupported op: " + op);
        }
    }

    private void emitDoubleBinaryOperation(String op) {
        switch (op) {
            case "+" -> mainCode.add(Bytecode.DADD);
            case "-" -> mainCode.add(Bytecode.DSUB);
            case "*" -> mainCode.add(Bytecode.DMUL);
            case "/" -> mainCode.add(Bytecode.DDIV);
            case "%" -> mainCode.add(Bytecode.DREM);
            case "**" -> mainCode.addInvokestatic("java/lang/Math", "pow", "(DD)D");
            default -> throw new RuntimeException("Invalid double operator: " + op);
        }
    }

    private void handleCompoundAssignment(String var, String op, FormalGrammarParser.ExprContext expr) {
        if (!variableSlots.containsKey(var) || !variableTypes.containsKey(var)) {
            throw new RuntimeException("Variable '" + var + "' not declared before compound assignment.");
        }

        int slot = variableSlots.get(var);
        String type = variableTypes.get(var);

        switch (type) {
            case "int" -> {
                // Load original value
                mainCode.addIload(slot);

                // Load right-hand value
                if (expr.INT() != null) {
                    int value = Integer.parseInt(expr.INT().getText());
                    mainCode.addIconst(value);
                } else {
                    throw new RuntimeException("Only int literals are supported in compound assignment for now.");
                }

                // Apply operation
                emitIntBinaryOperation(op.replace("=", "")); // "+=" → "+"

                // Store result
                mainCode.addIstore(slot);
            }

            case "double" -> {
                // Load original value
                mainCode.addDload(slot);

                // Load right-hand value
                if (expr.DOUBLE() != null) {
                    double value = Double.parseDouble(expr.DOUBLE().getText());
                    mainCode.addLdc2w(value);
                } else {
                    throw new RuntimeException("Only double literals are supported in compound assignment for now.");
                }

                // Apply operation
                emitDoubleBinaryOperation(op.replace("=", "")); // "*=" → "*"

                // Store result
                mainCode.addDstore(slot);
            }

            default -> throw new RuntimeException("Compound assignment not supported for type: " + type);
        }
    }

    private void handleBooleanAssignment(String var, FormalGrammarParser.ExprContext expr) {
        if (expr.getChildCount() == 3 &&
                expr.getChild(0) instanceof FormalGrammarParser.ExprContext &&
                expr.getChild(2) instanceof FormalGrammarParser.ExprContext) {

            FormalGrammarParser.ExprContext left = (FormalGrammarParser.ExprContext) expr.getChild(0);
            FormalGrammarParser.ExprContext right = (FormalGrammarParser.ExprContext) expr.getChild(2);
            String op = expr.getChild(1).getText();

            // Load boolean values
            mainCode.addIconst(booleanLiteralToInt(left.getText()));
            mainCode.addIconst(booleanLiteralToInt(right.getText()));

            // Apply boolean operation
            if (op.equals("and")) {
                mainCode.add(Bytecode.IAND);
            } else if (op.equals("or")) {
                mainCode.add(Bytecode.IOR);
            } else {
                throw new RuntimeException("Unsupported boolean operator: " + op);
            }

            mainCode.addIstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "boolean");
            localIndex++;
        } else if (expr.TRUE() != null || expr.FALSE() != null) {
            int val = expr.TRUE() != null ? 1 : 0;
            mainCode.addIconst(val);
            mainCode.addIstore(localIndex);
            variableSlots.put(var, localIndex);
            variableTypes.put(var, "boolean");
            localIndex++;
        } else {
            throw new RuntimeException("Unsupported boolean assignment expression.");
        }
    }

    private int booleanLiteralToInt(String boolText) {
        return switch (boolText) {
            case "true" -> 1;
            case "false" -> 0;
            default -> throw new RuntimeException("Invalid boolean literal: " + boolText);
        };
    }

}