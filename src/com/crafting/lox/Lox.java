package com.crafting.lox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
// import java.util.Scanner;

import static com.crafting.lox.Scanner.*;

public class Lox {
  static boolean hadError = false;

  private static void run(String source) { // runs lox source code 
    Scanner scanner = new Scanner(source);
    List<Token> tokens = scanner.scanTokens();

    for (Token token : tokens) {
      System.out.println(token);
    }
  }

  private static void runPrompt() throws IOException{
    InputStreamReader input = new InputStreamReader(System.in);
    BufferedReader reader = new BufferedReader(input);

    for (;;) { // runs in loop on terminal like psql postgres
      System.out.println("> ");
      String line = reader.readLine();
      if (line == null) break;
      run(line);
      hadError = false;
    }
  }

  private static void runFile(String path) throws IOException { 
    // extract code from file
    byte[] bytes = Files.readAllBytes(Paths.get(path));
    run(new String(bytes, Charset.defaultCharset()));

    if (hadError) System.exit(65);
  }

  public static void main(String[] args) throws IOException {
    // lox has two main ways to run code
    if (args.length > 1) {
      // are more args then we expected
      System.out.println("Usage: jlox [script]");
      System.exit(64); 
    } else if (args.length == 1) {
      // the user pass us a file path with lox source code
      runFile(args[0]);
    } else {
      // the user will use lox like psql on postgres via CLI
      runPrompt();
    }
  }

  // Error Handling
  static void report(int line, String where, String message) {
    System.err.println(
      "[line " + line + "] Error" + where + ": " + message
    );
    hadError = true;
  }

  static void error(int line, String message) { // expose the report for others
    report(line, "", message);
  }
}