package com.crafting.lox;

public class Token {
  final TokenType type;
  final String lexeme;
  final Object literal; // literal value of the token
  final int line;

  public Token(TokenType type, String lexeme, Object literal, int line) {
    this.type = type;
    this.lexeme = lexeme;
    this.literal = literal;
    this.line = line;
  }
  
  public String toString() {
    return type + " " + lexeme + " " + literal;
  }
}