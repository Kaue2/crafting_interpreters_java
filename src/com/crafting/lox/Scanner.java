package com.crafting.lox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.crafting.lox.TokenType.*;

public class Scanner {
  private final String source;
  private final List<Token> tokens = new ArrayList<>();
  private int start = 0;
  private int current = 0;
  private int line = 1;
  private static final Map<String, TokenType> keywords;

  static {
    keywords = new HashMap<>();
    keywords.put("and", AND);
    keywords.put("class", CLASS);
    keywords.put("else", ELSE);
    keywords.put("false", FALSE);
    keywords.put("for", FOR);
    keywords.put("fun", FUN);
    keywords.put("if", IF);
    keywords.put("nil", NIL);
    keywords.put("or", OR);
    keywords.put("print", PRINT);
    keywords.put("return", RETURN);
    keywords.put("super", SUPER);
    keywords.put("this", THIS);
    keywords.put("true", TRUE);
    keywords.put("var", VAR);
    keywords.put("while", WHILE);
  }
  
  public Scanner(String source) {
    this.source = source;
  }
  
  private boolean isAtEnd() {
    return current >= source.length(); 
  }
  
  private char advance() {
    // returns char at current, after this go to the next char
    return source.charAt(current++); 
  }

  private void addToken(TokenType type) {
    addToken(type, null);
  }

  private void addToken(TokenType type, Object literal) {
    String text = source.substring(start, current); // gets lexeme value
    // create and push new token to the list
    tokens.add(new Token(type, text, literal, line)); 
  }

  // some languages use 1, some times even 2 chars ahead 
  // from what they are seeing fortunately here our match
  // will only see 1 char ahead
  private boolean match(char expected) { 
    if(isAtEnd()) return false;
    if(source.charAt(current) != expected) return false;

    current++;
    return true;
  }

  // peek the current char but not advance
  private char peek() {
    if(isAtEnd()) return '\0';
    return source.charAt(current);
  }

  // like i said in some languages use the tecnique
  // "lookahead": the same ideia of match. See if the next char is 
  // what we are expecting
  private char peekNext() {
    if(current + 1 >= source.length()) return '\0';
    return source.charAt(current + 1);
  }

  private void string() {
    while (peek() != '"' && !isAtEnd()) {
      if (peek() == '\n') line++;
      advance();
    }

    if (isAtEnd()) {
      Lox.error(line, "Unterminated string. ");
      return;
    }

    // here we are at the final "
    advance(); 
    // now we are just after the end of the string

    // getting the string value between " "
    String value = source.substring(start + 1, current - 1);
    addToken(STRING, value);
  }

  private boolean isDigit(char c) {
    return c >= '0' && c <= '9' ;
  }

  private void number() {
    while (isDigit(peek())) advance();
    
    // Looking for a fractional part
    if(peek() == '.' && isDigit(peekNext())) {
      // consume .
      advance();

      while (isDigit(peek())) advance();
    }
    // here we are at the end of the number
    addToken(NUMBER, Double.parseDouble(source.substring(start, current)));
  }

  private boolean isAlpha(char c) { 
    return (c >= 'a' && c <= 'z') ||
           (c >= 'A' && c <= 'Z') ||
           c == '_';
  }

  private boolean isAlphaNumeric(char c) {
    return isAlpha(c) || isDigit(c);
  }

  private void identifier() {
    while (isAlphaNumeric(peek())) advance();

    String text = source.substring(start, current);
    TokenType type = keywords.get(text);
    if(type == null) type = IDENTIFIER; 
    addToken(type);
  }

  private void scanToken() {
    char c = advance();
    switch (c) {
      // one char tokens
      case '(': addToken(LEFT_PAREN); break;
      case ')': addToken(RIGHT_PAREN); break;
      case '{': addToken(LEFT_BRACE); break;
      case '}': addToken(RIGHT_BRACE); break;
      case ',': addToken(COMMA); break;
      case '.': addToken(DOT); break;
      case '-': addToken(MINUS); break;
      case '+': addToken(PLUS); break;
      case ';': addToken(SEMICOLON); break;
      case '*': addToken(STAR); break; 

      // one or two char tokens
      case '!':
        addToken(match('=') ? BANG_EQUAL : BANG);
        break;
      case '=':
        addToken(match('=') ? EQUAL_EQUAL : EQUAL);
        break;
      case '<':
        addToken(match('=') ? LESS_EQUAL : LESS);
        break;
      case '>':
        addToken(match('=') ? GREATER_EQUAL : GREATER);
        break;

      // longer lexemes
      case '/':
        if (match('/')) {
          // the comment goes until the end of the line
          while (peek() != '\n' && !isAtEnd()) advance();
        } else { 
          addToken(SLASH);
        }
        break;

      // ignoring whitespaces
      case ' ':
      case '\r':
      case '\t':
        break;
      
      case '\n':
        line++;
        break;

      case '"': string(); break;

      default:
        if(isDigit(c)) {
          number();
        } else if (isAlphaNumeric(c)) {
          identifier();
        } else {
          Lox.error(current, "Unexpected character.");
        }
        break;
    }
  }

  List<Token> scanTokens() {
    while (!isAtEnd()) {
      // we start at the beginning of the next lexeme
      start = current;
      scanToken();
    }

    tokens.add(new Token(EOF, "", null, line));
    return tokens;
  }
}