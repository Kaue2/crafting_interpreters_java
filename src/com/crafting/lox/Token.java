package com.crafting.lox;
// Exemple with "oioi";
public class Token {
  final TokenType type; // STRING
  final String lexeme; // "oioi"
  final Object literal; // oioi
  final int line; // 1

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