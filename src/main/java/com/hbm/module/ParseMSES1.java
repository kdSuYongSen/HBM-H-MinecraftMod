package com.hbm.module;

import com.hbm.config.ServerConfig;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.Calculator;
import java.util.Locale;

public class ParseMSES1 implements IParse {
   @Override
   public IParse.EnumStatementReturn eval(IParse.ParseContext ctx, String line) {
      String lower = line.toLowerCase(Locale.US);
      if (line.isEmpty() || lower.startsWith("dest ") || lower.startsWith("# ")) {
         return IParse.EnumStatementReturn.SKIP;
      } else if (lower.equals("nop")) {
         return IParse.EnumStatementReturn.OK;
      } else if (lower.startsWith("clockspeed ")) {
         if (line.length() <= 11) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            try {
               int speed = Integer.parseInt(line.substring(11));
               if (speed < 1 || speed > ServerConfig.AUTOCAL_MAX_CLOCK.get()) {
                  return IParse.EnumStatementReturn.PARAMETER_OOB;
               }

               ctx.clockSpeed = speed;
            } catch (Throwable var19) {
               return IParse.EnumStatementReturn.PARAMETER_PARSE_ERROR;
            }

            return IParse.EnumStatementReturn.SKIP;
         }
      } else if (lower.startsWith("jmp ")) {
         if (line.length() <= 4) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            String jmpKey = this.substitute(ctx, line.substring(4), false);
            if (ctx.jmp.containsKey(jmpKey)) {
               ctx.current = ctx.jmp.get(jmpKey);
               return IParse.EnumStatementReturn.OK;
            } else {
               return IParse.EnumStatementReturn.NO_DESTINATION;
            }
         }
      } else if (lower.startsWith("jmpif ")) {
         if (line.length() <= 6) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else if (!ctx.readBuffer().equals("true")) {
            return IParse.EnumStatementReturn.OK;
         } else {
            String jmpKey = this.substitute(ctx, line.substring(6), false);
            if (ctx.jmp.containsKey(jmpKey)) {
               ctx.current = ctx.jmp.get(jmpKey);
               return IParse.EnumStatementReturn.OK;
            } else {
               return IParse.EnumStatementReturn.NO_DESTINATION;
            }
         }
      } else if (lower.startsWith("jmpnot ")) {
         if (line.length() <= 7) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else if (ctx.readBuffer().equals("true")) {
            return IParse.EnumStatementReturn.OK;
         } else {
            String jmpKey = this.substitute(ctx, line.substring(7), false);
            if (ctx.jmp.containsKey(jmpKey)) {
               ctx.current = ctx.jmp.get(jmpKey);
               return IParse.EnumStatementReturn.OK;
            } else {
               return IParse.EnumStatementReturn.NO_DESTINATION;
            }
         }
      } else if (lower.equals("endtick")) {
         return IParse.EnumStatementReturn.END_TICK;
      } else if (lower.equals("shutdown")) {
         return IParse.EnumStatementReturn.SHUTDOWN;
      } else if (lower.startsWith("load ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            ctx.writeBuffer(ctx.variables.getString(line.substring(5)));
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.startsWith("save ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            ctx.variables.setString(line.substring(5), ctx.readBuffer());
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.startsWith("buffer ")) {
         if (line.length() <= 7) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            ctx.writeBuffer(line.substring(7));
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.startsWith("eval ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            String statement = this.substitute(ctx, line.substring(5), true);

            try {
               double result = Calculator.evaluateExpression(statement);
               ctx.writeBuffer("" + result);
            } catch (Throwable var8) {
               return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("eval")) {
         if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            String statement = this.substitute(ctx, ctx.readBuffer(), true);

            try {
               double result = Calculator.evaluateExpression(statement);
               ctx.writeBuffer("" + result);
            } catch (Throwable var9) {
               return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.startsWith("evalr ")) {
         if (line.length() <= 6) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            String statement = this.substitute(ctx, line.substring(6), true);

            try {
               double result = Calculator.evaluateExpression(statement);
               ctx.writeBuffer("" + (int)Math.round(result));
            } catch (Throwable var10) {
               return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("evalr")) {
         if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            String statement = this.substitute(ctx, ctx.readBuffer(), true);

            try {
               double result = Calculator.evaluateExpression(statement);
               ctx.writeBuffer("" + (int)Math.round(result));
            } catch (Throwable var11) {
               return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (!lower.equals("rounddown") && !lower.equals("floor")) {
         if (!lower.equals("roundup") && !lower.equals("ceil")) {
            if (!lower.equals("round") && !lower.equals("nearest")) {
               if (lower.startsWith("concat ")) {
                  if (line.length() <= 7) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     String concat = this.substitute(ctx, line.substring(7), false);
                     ctx.writeBuffer(concat);
                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("eq ")) {
                  if (line.length() <= 3) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     ctx.writeBuffer(ctx.readBuffer().equals(this.substitute(ctx, line.substring(3), false)) ? "true" : "false");
                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("gtb ")) {
                  if (line.length() <= 4) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     try {
                        double buffer = Double.parseDouble(ctx.readBuffer());
                        double val = Double.parseDouble(this.substitute(ctx, line.substring(4), false));
                        ctx.writeBuffer(val > buffer ? "true" : "false");
                     } catch (Exception var12) {
                        return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
                     }

                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("ltb ")) {
                  if (line.length() <= 4) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     try {
                        double buffer = Double.parseDouble(ctx.readBuffer());
                        double val = Double.parseDouble(this.substitute(ctx, line.substring(4), false));
                        ctx.writeBuffer(val < buffer ? "true" : "false");
                     } catch (Exception var13) {
                        return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
                     }

                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("geb ")) {
                  if (line.length() <= 4) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     try {
                        double buffer = Double.parseDouble(ctx.readBuffer());
                        double val = Double.parseDouble(this.substitute(ctx, line.substring(4), false));
                        ctx.writeBuffer(val >= buffer ? "true" : "false");
                     } catch (Exception var14) {
                        return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
                     }

                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("leb ")) {
                  if (line.length() <= 4) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     try {
                        double buffer = Double.parseDouble(ctx.readBuffer());
                        double val = Double.parseDouble(this.substitute(ctx, line.substring(4), false));
                        ctx.writeBuffer(val <= buffer ? "true" : "false");
                     } catch (Exception var15) {
                        return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
                     }

                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("send ")) {
                  if (line.length() <= 5) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else if (ctx.readBuffer().isEmpty()) {
                     return IParse.EnumStatementReturn.BUFFER_EMPTY;
                  } else {
                     RTTYSystem.broadcast(ctx.world, this.substitute(ctx, line.substring(5), false), ctx.readBuffer());
                     return IParse.EnumStatementReturn.OK;
                  }
               } else if (lower.startsWith("listen ")) {
                  if (line.length() <= 7) {
                     return IParse.EnumStatementReturn.PARAMETER_MISSING;
                  } else {
                     RTTYSystem.RTTYChannel chan = RTTYSystem.listen(ctx.world, this.substitute(ctx, line.substring(7), false));
                     if (chan != null) {
                        ctx.writeBuffer(chan.signal + "");
                     }

                     return IParse.EnumStatementReturn.OK;
                  }
               } else {
                  return IParse.EnumStatementReturn.UNRECOGNIZED_COMMAND;
               }
            } else if (ctx.readBuffer().isEmpty()) {
               return IParse.EnumStatementReturn.BUFFER_EMPTY;
            } else {
               try {
                  double d = Double.parseDouble(ctx.readBuffer());
                  ctx.writeBuffer("" + (int)Math.round(d));
               } catch (Exception var16) {
                  return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
               }

               return IParse.EnumStatementReturn.OK;
            }
         } else if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            try {
               double d = Double.parseDouble(ctx.readBuffer());
               ctx.writeBuffer("" + (int)Math.ceil(d));
            } catch (Exception var17) {
               return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (ctx.readBuffer().isEmpty()) {
         return IParse.EnumStatementReturn.BUFFER_EMPTY;
      } else {
         try {
            double d = Double.parseDouble(ctx.readBuffer());
            ctx.writeBuffer("" + (int)Math.floor(d));
         } catch (Exception var18) {
            return IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION;
         }

         return IParse.EnumStatementReturn.OK;
      }
   }

   public String substitute(IParse.ParseContext ctx, String statement, boolean forceNumber) {
      if (!statement.contains("$")) {
         return statement;
      } else {
         StringBuilder joined = new StringBuilder("");
         StringBuilder var = new StringBuilder("");
         boolean readingVar = false;

         for (char c : statement.toCharArray()) {
            if (c == '$') {
               if (!readingVar) {
                  readingVar = true;
               } else {
                  String varName = var.toString();
                  if ("buffer".equals(varName)) {
                     String variable = ctx.readBuffer();
                     if (forceNumber && variable.isEmpty()) {
                        variable = "0";
                     }

                     joined.append(variable);
                     var.delete(0, var.length());
                     readingVar = false;
                  } else {
                     String variable = ctx.variables.getString(varName);
                     if (forceNumber && variable.isEmpty()) {
                        variable = "0";
                     }

                     joined.append(variable);
                     var.delete(0, var.length());
                     readingVar = false;
                  }
               }
            } else if (readingVar) {
               var.append(c);
            } else {
               joined.append(c);
            }
         }

         return joined.toString();
      }
   }

   @Override
   public void generateJumpPoints(IParse.ParseContext ctx, String line, int index) {
      if (line.startsWith("dest ") && line.length() > 5) {
         ctx.jmp.put(line.substring(5), index);
      }
   }
}
