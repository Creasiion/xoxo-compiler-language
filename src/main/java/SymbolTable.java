import java.util.Map;
import java.util.HashMap;
import java.util.List;

public class SymbolTable {
    String scopeName;
    SymbolTable parent;
    Map<String, Symbol> table = new HashMap<>();

    public SymbolTable(String scopeName, SymbolTable parent) {
        this.scopeName = scopeName;
        this.parent = parent;
    }

    public String getScopeName(){
        return scopeName;
    }
    public Map<String, Symbol> getTable(){
        return table;
    }

    boolean addSymbol(String name, String type) {
        if (table.containsKey(name)) { // Variable already exists
            return false;
        }
        table.put(name, new Symbol(name, type));
        return true;
    }

    public Symbol lookup(String name) {
        SymbolTable t = this;
        while (t != null) {
            if (t.table.containsKey(name)) {
                return t.table.get(name);
            }
            t = t.parent;
        }
        return null;
    }

    public Symbol lookupWithInheritance(String name, Map<String, List<String>> inheritanceTree, Map<String, SymbolTable> scopes) {
        // First check lexical (nested) scopes
        Symbol s = this.lookup(name);
        if (s != null) return s;

        // Now check inherited classes
        List<String> parents = inheritanceTree.get(this.scopeName);
        if (parents != null) {
            for (String parentName : parents) {
                SymbolTable parentScope = scopes.get(parentName);
                if (parentScope != null) {
                    // Recursive inheritance-aware lookup
                    Symbol inherited = parentScope.lookupWithInheritance(name, inheritanceTree, scopes);
                    if (inherited != null) return inherited;
                }
            }
        }

        return null;
    }

}