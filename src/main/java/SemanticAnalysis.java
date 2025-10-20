import java.util.*;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

public class SemanticAnalysis extends FormalGrammarBaseListener {
    Map<String, SymbolTable> scopes = new LinkedHashMap<>();
    Map<String, List<String>> inheritanceTree = new HashMap<>();
    List<String> errors = new ArrayList<>();
    SymbolTable currentScope;

    public SemanticAnalysis() {
        currentScope = new SymbolTable("Global", null);
        scopes.put("Global", currentScope);

        // Predefine built-in struct-like fields for Array
        SymbolTable arrayStruct = new SymbolTable("Array", null);
        arrayStruct.addSymbol("size", "int");
        scopes.put("Array", arrayStruct);
    }

    @Override
    public void enterMain(FormalGrammarParser.MainContext ctx) {
        String funcName = "Ballroom";

        SymbolTable mainScope = new SymbolTable(funcName, currentScope);
        if (!currentScope.addSymbol(funcName, "function")) {
            errors.add("Duplicate function: " + funcName);
        }
        currentScope = mainScope;
        scopes.put(funcName, mainScope);
    }

    @Override
    public void exitMain(FormalGrammarParser.MainContext ctx) {
        currentScope = currentScope.parent;
    }

    @Override
    public void enterDeclaration(FormalGrammarParser.DeclarationContext ctx) {
        // Handle array-style declaration like: Array fameScores[3 : int];
        if (ctx.array() != null) {
            String name = ctx.array().ID().getText();
            if (!currentScope.addSymbol(name, "Array")) {
                errors.add("Duplicate array field '" + name + "' in " + currentScope.getScopeName());
            }
            return;
        }

        // Handle standard variable declarations (e.g., int grade = ...)
        if (ctx.TYPES() != null && ctx.ID() != null) {
            String type = ctx.TYPES().getText();
            String name = ctx.ID().get(0).getText();

            if (!currentScope.addSymbol(name, type)) {
                errors.add("Duplicate variable '" + name + "' in " + currentScope.getScopeName());
            }
            return;
        }

        // Fallback if TYPES + ID weren't detected directly
        List<String> ids = extractIDs(ctx);
        if (ids.size() < 2) return;

        String type = ids.get(0);
        String name = ids.get(1);

        Symbol typeSymbol = scopes.get("Global").lookup(type);
        boolean validType =
                type.matches("(?i)int|boolean|string|void|double|Array") ||
                        (typeSymbol != null && (
                                typeSymbol.getSymbolType().equals("struct") ||
                                        typeSymbol.getSymbolType().equals("class")
                        ));

        if (!validType) {
            errors.add("Unrecognized type for variable '" + name + "' in " + currentScope.getScopeName());
            return;
        }

        if (!currentScope.addSymbol(name, type)) {
            errors.add("Duplicate variable '" + name + "' in " + currentScope.getScopeName());
        }
    }

    @Override
    public void enterExpr(FormalGrammarParser.ExprContext ctx) {
        // Handle booleans
        if (ctx.TRUE() != null || ctx.FALSE() != null) {
            return;
        }

        // Handle booleans written as IDs (due to lexer order)
        if (ctx.ID() != null) {
            String name = ctx.ID().getText();
            if (name.equals("true") || name.equals("false")) {
                return; // ✅ Treat literal boolean keywords as valid
            }

            Symbol entry = currentScope.lookup(name);
            if (entry == null) {
                entry = lookupFromClassHierarchy(name);
            }
            if (entry == null) {
                errors.add("Undeclared variable: " + name + " in " + currentScope.getScopeName());
            }
        }


        // Handle field/method access: e.g., stats.fameScores or mother.mix
        if (ctx.getChildCount() == 3 && ctx.getChild(1).getText().equals(".")) {
            String base = ctx.getChild(0).getText();
            String field = ctx.getChild(2).getText();

            // Special handling for `mother.<field>` or `mother.<method>`
            if (base.equals("mother")) {
                SymbolTable currentClass = findEnclosingClass(currentScope);
                if (currentClass != null) {
                    String childName = currentClass.getScopeName();
                    List<String> parents = inheritanceTree.get(childName);
                    if (parents != null && !parents.isEmpty()) {
                        String parentName = parents.get(0); // Only support single inheritance
                        SymbolTable parentScope = scopes.get(parentName);
                        if (parentScope == null || !parentScope.getTable().containsKey(field)) {
                            errors.add("Field or method '" + field + "' not found in parent class '" + parentName + "'");
                        }
                        return;
                    }
                }
                errors.add("No parent class found for 'mother' in " + currentScope.getScopeName());
                return;
            }

            // Handle regular object.field
            Symbol baseSymbol = currentScope.lookupWithInheritance(base, inheritanceTree, scopes);
            if (baseSymbol == null) {
                errors.add("Undeclared variable: " + base + " in " + currentScope.getScopeName());
                return;
            }

            SymbolTable baseScope = scopes.get(baseSymbol.getSymbolType());
            if (baseScope == null || !baseScope.getTable().containsKey(field)) {
                errors.add("Field '" + field + "' not found in struct or class '" + baseSymbol.getSymbolType() + "'");
            }
            return;
        }

        // Simple variable reference: e.g., trophies
        if (ctx.ID() != null) {
            String name = ctx.ID().getText();
            Symbol entry = currentScope.lookup(name);
            if (entry == null) {
                entry = lookupFromClassHierarchy(name);
            }
            if (entry == null) {
                errors.add("Undeclared variable: " + name + " in " + currentScope.getScopeName());
            }
        }

    }


    private SymbolTable findEnclosingClass(SymbolTable scope) {
        SymbolTable current = scope;
        while (current != null) {
            Symbol s = scopes.get("Global").lookup(current.getScopeName());
            if (s != null && s.getSymbolType().equals("class")) {
                return current;
            }
            current = current.parent;
        }
        return null;
    }

    private Symbol lookupFromClassHierarchy(String name) {
        SymbolTable classScope = findEnclosingClass(currentScope);
        if (classScope == null) return null;
        return classScope.lookupWithInheritance(name, inheritanceTree, scopes);
    }

    @Override
    public void enterObjectDeclaration(FormalGrammarParser.ObjectDeclarationContext ctx) {
        if (ctx.ID().size() < 3) return;

        String type = ctx.ID(0).getText();         // e.g., FashionHouse
        String name = ctx.ID(1).getText();         // e.g., balenciaga
        String constructorType = ctx.ID(2).getText(); // e.g., FashionHouse (after 'new')

        if (!type.equals(constructorType)) {
            errors.add("Type mismatch: variable '" + name + "' declared as " + type + " but constructed with " + constructorType);
            return;
        }

        Symbol typeSymbol = scopes.get("Global").lookup(type);
        if (typeSymbol == null || !typeSymbol.getSymbolType().equals("class")) {
            errors.add("Undeclared or invalid class: " + type + " in object instantiation");
            return;
        }

        if (!currentScope.addSymbol(name, type)) {
            errors.add("Duplicate object variable '" + name + "' in " + currentScope.getScopeName());
        }
    }

    @Override
    public void enterConstructor(FormalGrammarParser.ConstructorContext ctx) {
        SymbolTable classScope = findEnclosingClass(currentScope);
        String className = (classScope != null) ? classScope.getScopeName() : "UnknownClass";
        String constructorScopeName = className + ".constructor";

        SymbolTable constructorScope = new SymbolTable(constructorScopeName, currentScope);
        currentScope = constructorScope;
        scopes.put(constructorScopeName, constructorScope);

        // Add parameters
        FormalGrammarParser.ConstParamsContext paramsCtx = ctx.constParams();
        if (paramsCtx != null) {
            for (FormalGrammarParser.ParamContext paramCtx : paramsCtx.param()) {
                if (paramCtx.getChildCount() >= 2) {
                    String type = paramCtx.getChild(0).getText();
                    String name = paramCtx.getChild(1).getText();
                    currentScope.addSymbol(name, type);
                }
            }
        }

        // Add mother
        if (classScope != null) {
            currentScope.addSymbol("mother", "mother");
        }
    }

    @Override
    public void exitConstructor(FormalGrammarParser.ConstructorContext ctx) {
        currentScope = currentScope.parent;
    }


    // Handling For Loops
    @Override
    public void enterForLoop(FormalGrammarParser.ForLoopContext ctx) {
        List<String> ids = extractIDs(ctx);
        String varName = ids.get(0); // i in `repeatAfterMe(i = 0;...)`
        if (!currentScope.addSymbol(varName, "int")) {
            errors.add("Loop variable '" + varName + "' already declared in " + currentScope.getScopeName());
        }
    }

    @Override
    public void exitForLoop(FormalGrammarParser.ForLoopContext ctx) {
        List<String> ids = extractIDs(ctx);
        if (ids.size() < 2) return;

        String declaredVar = ids.get(0); // repeatAfterMe(i = 0; ...)
        String updatedVar = ids.get(1);  // encore(i += 1)

        if (!declaredVar.equals(updatedVar)) {
            errors.add("Mismatched loop variable: initialized '" + declaredVar + "', but updated '" + updatedVar + "'");
        }
    }

    @Override
    public void enterParam(FormalGrammarParser.ParamContext ctx) {
        // Skip if currently inside a constructor scope
        if (currentScope.getScopeName().endsWith(".constructor")) {
            return;
        }

        if (ctx.getChildCount() >= 2) {
            String first = ctx.getChild(0).getText();
            String second = ctx.getChild(1).getText();

            // Handle array parameter: Array icons[string]
            if (first.equals("Array")) {
                String name = second;
                if (!currentScope.addSymbol(name, "Array")) {
                    errors.add("Duplicate array parameter '" + name + "' in " + currentScope.getScopeName());
                }
                return;
            }

            // Handle regular param: int a, string n, etc.
            String type = first;
            String name = second;

            Symbol typeSymbol = scopes.get("Global").lookup(type);
            boolean validType =
                    type.matches("(?i)int|boolean|string|void|double|Array") ||
                            (typeSymbol != null && (
                                    typeSymbol.getSymbolType().equals("struct") ||
                                            typeSymbol.getSymbolType().equals("class")
                            ));

            if (!validType) {
                errors.add("Unrecognized type for parameter '" + name + "' in " + currentScope.getScopeName());
                return;
            }

            if (!currentScope.addSymbol(name, type)) {
                errors.add("Duplicate parameter '" + name + "' in " + currentScope.getScopeName());
            }
        }
    }

    @Override
    public void enterFunc(FormalGrammarParser.FuncContext ctx) {
        List<String> ids = extractIDs(ctx);
        if (ids.isEmpty()) return;

        String funcName = ids.get(0);

        SymbolTable funcScope = new SymbolTable(funcName, currentScope);
        if (!currentScope.addSymbol(funcName, "function")) {
            errors.add("Duplicate function name: " + funcName);
        }

        currentScope = funcScope;
        scopes.put(funcName, funcScope);
    }

    @Override
    public void exitFunc(FormalGrammarParser.FuncContext ctx) {
        currentScope = currentScope.parent;
    }

    @Override
    public void enterHouses(FormalGrammarParser.HousesContext ctx) {
        List<String> ids = extractIDs(ctx);
        if (ids.isEmpty()) return;

        String className = ids.get(0);

        if (!currentScope.addSymbol(className, "class")) {
            errors.add("Duplicate class: " + className);
        }

        SymbolTable classScope = new SymbolTable(className, currentScope);
        currentScope = classScope;
        scopes.put(className, classScope);

        List<String> parents = new ArrayList<>();
        for (int i = 1; i < ids.size(); i++) {
            String parent = ids.get(i);
            Symbol parentEntry = scopes.get("Global").lookup(parent);
            if (parentEntry == null || !parentEntry.getSymbolType().equals("class")) {
                errors.add("Unresolved or invalid parent class: " + parent + " for child " + className);
            }
            parents.add(parent);
        }

        inheritanceTree.put(className, parents);
    }

    @Override
    public void exitHouses(FormalGrammarParser.HousesContext ctx) {
        currentScope = currentScope.parent;
    }

    @Override
    public void enterComposite(FormalGrammarParser.CompositeContext ctx) {
        List<String> ids = extractIDs(ctx);
        if (ids.isEmpty()) return;

        String structName = ids.get(0);

        if (!scopes.get("Global").addSymbol(structName, "struct")) {
            errors.add("Duplicate struct name: " + structName);
        }

        SymbolTable structScope = new SymbolTable(structName, currentScope);
        currentScope = structScope;
        scopes.put(structName, structScope);
    }


    @Override
    public void exitComposite(FormalGrammarParser.CompositeContext ctx) {
        currentScope = currentScope.parent;
    }

    // Helper method to extract all ID tokens from any rule context
    private List<String> extractIDs(ParserRuleContext ctx) {
        List<TerminalNode> idTokens = ctx.getTokens(FormalGrammarParser.ID);
        List<String> names = new ArrayList<>();
        for (TerminalNode token : idTokens) {
            names.add(token.getText());
        }
        return names;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void printSymbolTables() {
        for (var scope : scopes.entrySet()) {
            System.out.println("## Scope: " + scope.getKey());
            for (var entry : scope.getValue().getTable().entrySet()) {
                System.out.println("- `" + entry.getKey() + "`: `" + entry.getValue().getSymbolType() + "`");
            }
            System.out.println();
        }
    }
}