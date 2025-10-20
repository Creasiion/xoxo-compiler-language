// Generated from /Users/imani/Documents/GitHub/compiler-Creasiion/src/main/antlr4/FormalGrammar.g4 by ANTLR 4.13.2
package src.main.antlr4;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link FormalGrammarParser}.
 */
public interface FormalGrammarListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(FormalGrammarParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(FormalGrammarParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#print}.
	 * @param ctx the parse tree
	 */
	void enterPrint(FormalGrammarParser.PrintContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#print}.
	 * @param ctx the parse tree
	 */
	void exitPrint(FormalGrammarParser.PrintContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#addToPrint}.
	 * @param ctx the parse tree
	 */
	void enterAddToPrint(FormalGrammarParser.AddToPrintContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#addToPrint}.
	 * @param ctx the parse tree
	 */
	void exitAddToPrint(FormalGrammarParser.AddToPrintContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void enterReturnStmt(FormalGrammarParser.ReturnStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void exitReturnStmt(FormalGrammarParser.ReturnStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#func}.
	 * @param ctx the parse tree
	 */
	void enterFunc(FormalGrammarParser.FuncContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#func}.
	 * @param ctx the parse tree
	 */
	void exitFunc(FormalGrammarParser.FuncContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#multiParamFunc}.
	 * @param ctx the parse tree
	 */
	void enterMultiParamFunc(FormalGrammarParser.MultiParamFuncContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#multiParamFunc}.
	 * @param ctx the parse tree
	 */
	void exitMultiParamFunc(FormalGrammarParser.MultiParamFuncContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#param}.
	 * @param ctx the parse tree
	 */
	void enterParam(FormalGrammarParser.ParamContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#param}.
	 * @param ctx the parse tree
	 */
	void exitParam(FormalGrammarParser.ParamContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#callingFunc}.
	 * @param ctx the parse tree
	 */
	void enterCallingFunc(FormalGrammarParser.CallingFuncContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#callingFunc}.
	 * @param ctx the parse tree
	 */
	void exitCallingFunc(FormalGrammarParser.CallingFuncContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#argumentList}.
	 * @param ctx the parse tree
	 */
	void enterArgumentList(FormalGrammarParser.ArgumentListContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#argumentList}.
	 * @param ctx the parse tree
	 */
	void exitArgumentList(FormalGrammarParser.ArgumentListContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExpr(FormalGrammarParser.ExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExpr(FormalGrammarParser.ExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#forLoop}.
	 * @param ctx the parse tree
	 */
	void enterForLoop(FormalGrammarParser.ForLoopContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#forLoop}.
	 * @param ctx the parse tree
	 */
	void exitForLoop(FormalGrammarParser.ForLoopContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#whileLoop}.
	 * @param ctx the parse tree
	 */
	void enterWhileLoop(FormalGrammarParser.WhileLoopContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#whileLoop}.
	 * @param ctx the parse tree
	 */
	void exitWhileLoop(FormalGrammarParser.WhileLoopContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#ifStatement}.
	 * @param ctx the parse tree
	 */
	void enterIfStatement(FormalGrammarParser.IfStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#ifStatement}.
	 * @param ctx the parse tree
	 */
	void exitIfStatement(FormalGrammarParser.IfStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#array}.
	 * @param ctx the parse tree
	 */
	void enterArray(FormalGrammarParser.ArrayContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#array}.
	 * @param ctx the parse tree
	 */
	void exitArray(FormalGrammarParser.ArrayContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#arrayEle}.
	 * @param ctx the parse tree
	 */
	void enterArrayEle(FormalGrammarParser.ArrayEleContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#arrayEle}.
	 * @param ctx the parse tree
	 */
	void exitArrayEle(FormalGrammarParser.ArrayEleContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#constructor}.
	 * @param ctx the parse tree
	 */
	void enterConstructor(FormalGrammarParser.ConstructorContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#constructor}.
	 * @param ctx the parse tree
	 */
	void exitConstructor(FormalGrammarParser.ConstructorContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#constParams}.
	 * @param ctx the parse tree
	 */
	void enterConstParams(FormalGrammarParser.ConstParamsContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#constParams}.
	 * @param ctx the parse tree
	 */
	void exitConstParams(FormalGrammarParser.ConstParamsContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#deconstructor}.
	 * @param ctx the parse tree
	 */
	void enterDeconstructor(FormalGrammarParser.DeconstructorContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#deconstructor}.
	 * @param ctx the parse tree
	 */
	void exitDeconstructor(FormalGrammarParser.DeconstructorContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#houses}.
	 * @param ctx the parse tree
	 */
	void enterHouses(FormalGrammarParser.HousesContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#houses}.
	 * @param ctx the parse tree
	 */
	void exitHouses(FormalGrammarParser.HousesContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#objectDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterObjectDeclaration(FormalGrammarParser.ObjectDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#objectDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitObjectDeclaration(FormalGrammarParser.ObjectDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#methodCall}.
	 * @param ctx the parse tree
	 */
	void enterMethodCall(FormalGrammarParser.MethodCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#methodCall}.
	 * @param ctx the parse tree
	 */
	void exitMethodCall(FormalGrammarParser.MethodCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#composite}.
	 * @param ctx the parse tree
	 */
	void enterComposite(FormalGrammarParser.CompositeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#composite}.
	 * @param ctx the parse tree
	 */
	void exitComposite(FormalGrammarParser.CompositeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#condition}.
	 * @param ctx the parse tree
	 */
	void enterCondition(FormalGrammarParser.ConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#condition}.
	 * @param ctx the parse tree
	 */
	void exitCondition(FormalGrammarParser.ConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(FormalGrammarParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(FormalGrammarParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#declaration}.
	 * @param ctx the parse tree
	 */
	void enterDeclaration(FormalGrammarParser.DeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#declaration}.
	 * @param ctx the parse tree
	 */
	void exitDeclaration(FormalGrammarParser.DeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#main}.
	 * @param ctx the parse tree
	 */
	void enterMain(FormalGrammarParser.MainContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#main}.
	 * @param ctx the parse tree
	 */
	void exitMain(FormalGrammarParser.MainContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#lineComment}.
	 * @param ctx the parse tree
	 */
	void enterLineComment(FormalGrammarParser.LineCommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#lineComment}.
	 * @param ctx the parse tree
	 */
	void exitLineComment(FormalGrammarParser.LineCommentContext ctx);
	/**
	 * Enter a parse tree produced by {@link FormalGrammarParser#blockComment}.
	 * @param ctx the parse tree
	 */
	void enterBlockComment(FormalGrammarParser.BlockCommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link FormalGrammarParser#blockComment}.
	 * @param ctx the parse tree
	 */
	void exitBlockComment(FormalGrammarParser.BlockCommentContext ctx);
}