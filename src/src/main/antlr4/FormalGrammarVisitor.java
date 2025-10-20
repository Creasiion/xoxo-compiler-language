// Generated from /Users/imani/Documents/GitHub/compiler-Creasiion/src/main/antlr4/FormalGrammar.g4 by ANTLR 4.13.2
package src.main.antlr4;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link FormalGrammarParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface FormalGrammarVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(FormalGrammarParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#print}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrint(FormalGrammarParser.PrintContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#addToPrint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddToPrint(FormalGrammarParser.AddToPrintContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#returnStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnStmt(FormalGrammarParser.ReturnStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#func}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunc(FormalGrammarParser.FuncContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#multiParamFunc}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultiParamFunc(FormalGrammarParser.MultiParamFuncContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#param}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParam(FormalGrammarParser.ParamContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#callingFunc}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCallingFunc(FormalGrammarParser.CallingFuncContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#argumentList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgumentList(FormalGrammarParser.ArgumentListContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpr(FormalGrammarParser.ExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#forLoop}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForLoop(FormalGrammarParser.ForLoopContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#whileLoop}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhileLoop(FormalGrammarParser.WhileLoopContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#ifStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfStatement(FormalGrammarParser.IfStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#array}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArray(FormalGrammarParser.ArrayContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#arrayEle}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayEle(FormalGrammarParser.ArrayEleContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#constructor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConstructor(FormalGrammarParser.ConstructorContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#constParams}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConstParams(FormalGrammarParser.ConstParamsContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#deconstructor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeconstructor(FormalGrammarParser.DeconstructorContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#houses}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHouses(FormalGrammarParser.HousesContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#objectDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObjectDeclaration(FormalGrammarParser.ObjectDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#methodCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMethodCall(FormalGrammarParser.MethodCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#composite}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComposite(FormalGrammarParser.CompositeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#condition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCondition(FormalGrammarParser.ConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(FormalGrammarParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#declaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclaration(FormalGrammarParser.DeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#main}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMain(FormalGrammarParser.MainContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#lineComment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLineComment(FormalGrammarParser.LineCommentContext ctx);
	/**
	 * Visit a parse tree produced by {@link FormalGrammarParser#blockComment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlockComment(FormalGrammarParser.BlockCommentContext ctx);
}