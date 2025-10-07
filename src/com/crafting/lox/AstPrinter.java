package com.crafting.lox;

// We pass through each expr in the tree
// we visit each node son for our expr
// if the son is an expr 

// this class is a visitor who knows how to deal with 
// the methods that want to implements
public class AstPrinter implements Expr.Visitor<String>{
  String print(Expr expr) {
    // here we call accept for the root expr
    // in other words, we are visiting the root expr
    return expr.accept(this); 
  }

  // we call this function from the root to down of the tree
  // this is a kind of recursion
  // so we keep visiting the nodes printing it lexeme and 
  // the expressions within
  private String parenthesize(String name, Expr... exprs) {
    StringBuilder builder = new StringBuilder();

    // here we are "printing" the lexeme/operator/symbol
    // which tell us what this expr is doing with it literals
    builder.append("(").append(name);
    for (Expr expr : exprs) {
      builder.append(" ");
      // here we are calling the expr in the vector
      // with our visitor, so we can visit this expression
      builder.append(expr.accept(this)); 
    }
    builder.append(")");

    return builder.toString();
  }

  // interface implementation
  @Override
  public String visitBinaryExpr(Expr.Binary expr) {
    return parenthesize(expr.operator.lexeme, expr.Left, expr.right);
  }

  @Override
  public String visitGroupingExpr(Expr.Grouping expr) {
    return parenthesize("group", expr.expression);
  }

  @Override
  public String visitLiteralExpr(Expr.Literal expr) {
    if(expr.value == null) return "nil";
    return expr.value.toString();
  }

  @Override
  public String visitUnaryExpr(Expr.Unary expr) {
    return parenthesize(expr.operator.lexeme, expr.right);
  }

  // exemple since we dont have a parser yet

  public static void main(String[] args) {
    Expr expression = new Expr.Binary(
      new Expr.Unary(
        new Token(TokenType.MINUS, "-", null, 1), 
        new Expr.Literal(123)), 
      new Token(TokenType.STAR, "*", null, 1), 
      new Expr.Grouping(
        new Expr.Literal(45.67)));

    System.out.println(new AstPrinter().print(expression));
  }
}

