package com.hbm.util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Locale;
import java.util.Stack;

public class Calculator {
   private static int factorialCurrentN;

   public static double evaluateExpression(String input) {
      if (input.contains("^")) {
         input = preEvaluatePower(input);
      }

      char[] tokens = input.toCharArray();
      Stack<Double> values = new Stack<>();
      Stack<String> operators = new Stack<>();

      for (int i = 0; i < tokens.length; i++) {
         if (tokens[i] != ' ') {
            if (tokens[i] >= '0' && tokens[i] <= '9' || tokens[i] == '.' || tokens[i] == '-' && (i == 0 || "+-*/%^(".contains(String.valueOf(tokens[i - 1])))) {
               StringBuilder buffer = new StringBuilder();
               if (tokens[i] == '-') {
                  buffer.append('-');
                  i++;
               }

               while (i < tokens.length && (tokens[i] >= '0' && tokens[i] <= '9' || tokens[i] == '.')) {
                  buffer.append(tokens[i++]);
               }

               values.push(Double.parseDouble(buffer.toString()));
               i--;
            } else if (tokens[i] == '(') {
               operators.push(Character.toString(tokens[i]));
            } else if (tokens[i] == ')') {
               while (!operators.isEmpty() && operators.peek().charAt(0) != '(') {
                  values.push(evaluateOperator(operators.pop().charAt(0), values.pop(), values.pop()));
               }

               operators.pop();
               if (!operators.isEmpty() && operators.peek().length() > 1) {
                  values.push(evaluateFunction(operators.pop(), values.pop()));
               }
            } else if (tokens[i] == '+' || tokens[i] == '-' || tokens[i] == '*' || tokens[i] == '/' || tokens[i] == '%' || tokens[i] == '^') {
               while (!operators.isEmpty() && hasPrecedence(String.valueOf(tokens[i]), operators.peek())) {
                  values.push(evaluateOperator(operators.pop().charAt(0), values.pop(), values.pop()));
               }

               operators.push(Character.toString(tokens[i]));
            } else if (tokens[i] == '!') {
               values.push((double)factorial((int)Math.round(values.pop())));
            } else if (tokens[i] >= 'A' && tokens[i] <= 'Z' || tokens[i] >= 'a' && tokens[i] <= 'z') {
               StringBuilder charBuffer = new StringBuilder();

               while (i < tokens.length && (tokens[i] >= 'A' && tokens[i] <= 'Z' || tokens[i] >= 'a' && tokens[i] <= 'z')) {
                  charBuffer.append(tokens[i++]);
               }

               String string = charBuffer.toString();
               if (string.equalsIgnoreCase("pi")) {
                  values.push(Math.PI);
               } else if (string.equalsIgnoreCase("e")) {
                  values.push(Math.E);
               } else {
                  operators.push(string.toLowerCase(Locale.ROOT));
               }

               i--;
            }
         }
      }

      while (!operators.empty()) {
         values.push(evaluateOperator(operators.pop().charAt(0), values.pop(), values.pop()));
      }

      return values.pop();
   }

   private static double evaluateOperator(char operator, double x, double y) {
      switch (operator) {
         case '%':
            return y % x;
         case '*':
            return y * x;
         case '+':
            return y + x;
         case '-':
            return y - x;
         case '/':
            return y / x;
         case '^':
            return Math.pow(y, x);
         default:
            return 0.0;
      }
   }

   private static double evaluateFunction(String function, double x) {
      switch (function) {
         case "sqrt":
            return Math.sqrt(x);
         case "sin":
            return Math.sin(x);
         case "cos":
            return Math.cos(x);
         case "tan":
            return Math.tan(x);
         case "asin":
            return Math.asin(x);
         case "acos":
            return Math.acos(x);
         case "atan":
            return Math.atan(x);
         case "log":
            return Math.log10(x);
         case "ln":
            return Math.log(x);
         case "ceil":
            return Math.ceil(x);
         case "floor":
            return Math.floor(x);
         case "round":
            return Math.round(x);
         default:
            return 0.0;
      }
   }

   private static boolean hasPrecedence(String first, String second) {
      if (second.length() > 1) {
         return false;
      } else {
         char firstChar = first.charAt(0);
         char secondChar = second.charAt(0);
         return secondChar != '(' && secondChar != ')'
            ? firstChar != '*' && firstChar != '/' && firstChar != '%' && firstChar != '^' || secondChar != '+' && secondChar != '-'
            : false;
      }
   }

   private static String preEvaluatePower(String input) {
      do {
         int powerOperatorIndex = input.lastIndexOf(94);
         boolean previousTokenIsParentheses = input.charAt(powerOperatorIndex - 1) == ')';
         int parenthesesDepth = previousTokenIsParentheses ? 1 : 0;

         int baseExpressionStart;
         label97:
         for (baseExpressionStart = previousTokenIsParentheses ? powerOperatorIndex - 2 : powerOperatorIndex - 1;
            baseExpressionStart >= 0;
            baseExpressionStart--
         ) {
            switch (input.charAt(baseExpressionStart)) {
               case '(':
                  if (!previousTokenIsParentheses || parenthesesDepth <= 0) {
                     break label97;
                  }

                  parenthesesDepth--;
                  break;
               case ')':
                  if (!previousTokenIsParentheses) {
                     break label97;
                  }

                  parenthesesDepth++;
                  break;
               case '*':
               case '+':
               case '-':
               case '/':
               case '^':
                  if (parenthesesDepth == 0) {
                     break label97;
                  }
            }
         }

         baseExpressionStart++;
         if (parenthesesDepth > 0) {
            throw new IllegalArgumentException("Incomplete parentheses");
         }

         boolean nextTokenIsParentheses = input.charAt(powerOperatorIndex + 1) == '(';
         parenthesesDepth = nextTokenIsParentheses ? 1 : 0;

         int exponentExpressionEnd;
         label81:
         for (exponentExpressionEnd = nextTokenIsParentheses ? powerOperatorIndex + 2 : powerOperatorIndex + 1;
            exponentExpressionEnd < input.length();
            exponentExpressionEnd++
         ) {
            switch (input.charAt(exponentExpressionEnd)) {
               case '(':
                  if (!nextTokenIsParentheses) {
                     break label81;
                  }

                  parenthesesDepth++;
                  break;
               case ')':
                  if (!nextTokenIsParentheses || parenthesesDepth <= 0) {
                     break label81;
                  }

                  parenthesesDepth--;
                  break;
               case '*':
               case '+':
               case '-':
               case '/':
               case '^':
                  if (parenthesesDepth == 0) {
                     break label81;
                  }
            }
         }

         if (parenthesesDepth > 0) {
            throw new IllegalArgumentException("Incomplete parentheses");
         }

         double base = evaluateExpression(input.substring(baseExpressionStart, powerOperatorIndex));
         double exponent = evaluateExpression(input.substring(powerOperatorIndex + 1, exponentExpressionEnd));
         double result = Math.pow(base, exponent);
         input = input.substring(0, baseExpressionStart)
            + new BigDecimal(result, MathContext.DECIMAL64).toPlainString()
            + input.substring(exponentExpressionEnd);
      } while (input.contains("^"));

      return input;
   }

   private static int factorial(int in) {
      if (in < 0) {
         throw new IllegalArgumentException("Factorial needs n >= 0");
      } else if (in < 2) {
         return 1;
      } else {
         int p = 1;
         int r = 1;
         factorialCurrentN = 1;
         int h = 0;
         int shift = 0;
         int high = 1;
         int log2n = log2(in);

         while (h != in) {
            shift += h;
            h = in >> log2n--;
            int len = high;
            high = h - 1 | 1;
            len = (high - len) / 2;
            if (len > 0) {
               p *= factorialProduct(len);
               r *= p;
            }
         }

         return r << shift;
      }
   }

   private static int factorialProduct(int in) {
      int m = in / 2;
      if (m == 0) {
         return factorialCurrentN += 2;
      } else {
         return in == 2 ? (factorialCurrentN += 2) * (factorialCurrentN += 2) : factorialProduct(in - m) * factorialProduct(m);
      }
   }

   private static int log2(int in) {
      int log = 0;
      if ((in & -65536) != 0) {
         in >>>= 16;
         log = 16;
      }

      if (in >= 256) {
         in >>>= 8;
         log += 8;
      }

      if (in >= 16) {
         in >>>= 4;
         log += 4;
      }

      if (in >= 4) {
         in >>>= 2;
         log += 2;
      }

      return log + (in >>> 1);
   }
}
