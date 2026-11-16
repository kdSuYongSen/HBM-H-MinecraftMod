package com.hbm.module;

import com.hbm.tileentity.network.RTTYSystem;
import java.util.Locale;
import java.util.regex.Pattern;

public class ParseMSES1Ext1 extends ParseMSES1 {
   @Override
   public IParse.EnumStatementReturn eval(IParse.ParseContext ctx, String line) {
      String lower = line.toLowerCase(Locale.US);
      if (lower.startsWith("splitter ")) {
         if (line.length() <= 9) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            String splitter = this.substitute(ctx, line.substring(9), false);
            ctx.splitString = splitter;
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.startsWith("split ")) {
         if (line.length() <= 6) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            try {
               String statement = this.substitute(ctx, line.substring(6), true);
               int index = Integer.parseInt(statement);
               if (index < 1) {
                  return IParse.EnumStatementReturn.PARAMETER_OOB;
               } else {
                  String[] frags = ctx.readBuffer().split(Pattern.quote(ctx.splitString));
                  if (index > frags.length) {
                     return IParse.EnumStatementReturn.PARAMETER_OOB;
                  } else {
                     ctx.writeBuffer(frags[index - 1]);
                     return IParse.EnumStatementReturn.OK;
                  }
               }
            } catch (Throwable var7) {
               return IParse.EnumStatementReturn.PARAMETER_PARSE_ERROR;
            }
         }
      } else if (lower.equals("splitcount")) {
         if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            String[] frags = ctx.readBuffer().split(Pattern.quote(ctx.splitString));
            ctx.writeBuffer(frags.length + "");
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("push")) {
         if (ctx.readBuffer().isEmpty()) {
            return IParse.EnumStatementReturn.BUFFER_EMPTY;
         } else {
            boolean succ = ctx.push(ctx.readBuffer());
            return succ ? IParse.EnumStatementReturn.OK : IParse.EnumStatementReturn.STACK_EXCEEDED;
         }
      } else if (lower.startsWith("push ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            boolean succ = ctx.push(this.substitute(ctx, line.substring(5), false));
            return succ ? IParse.EnumStatementReturn.OK : IParse.EnumStatementReturn.STACK_EXCEEDED;
         }
      } else if (lower.equals("pop")) {
         String val = ctx.pop();
         if (val == null) {
            return IParse.EnumStatementReturn.UNDEFINED;
         } else {
            ctx.writeBuffer(val);
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("peek")) {
         String val = ctx.peek();
         if (val == null) {
            return IParse.EnumStatementReturn.UNDEFINED;
         } else {
            ctx.writeBuffer(val);
            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("length")) {
         ctx.writeBuffer("" + ctx.readBuffer().length());
         return IParse.EnumStatementReturn.OK;
      } else if (lower.startsWith("first ")) {
         if (line.length() <= 6) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            try {
               int length = Integer.parseInt(this.substitute(ctx, line.substring(6), true));
               int max = ctx.readBuffer().length();
               if (length > max) {
                  length = max;
               }

               ctx.writeBuffer(ctx.readBuffer().substring(0, length));
               return IParse.EnumStatementReturn.OK;
            } catch (Exception var8) {
               return IParse.EnumStatementReturn.PARAMETER_PARSE_ERROR;
            }
         }
      } else if (lower.startsWith("last ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            try {
               int length = Integer.parseInt(this.substitute(ctx, line.substring(5), true));
               int max = ctx.readBuffer().length();
               if (length > max) {
                  length = max;
               }

               ctx.writeBuffer(ctx.readBuffer().substring(max - length, max));
               return IParse.EnumStatementReturn.OK;
            } catch (Exception var9) {
               return IParse.EnumStatementReturn.PARAMETER_PARSE_ERROR;
            }
         }
      } else if (lower.startsWith("poll ")) {
         if (line.length() <= 5) {
            return IParse.EnumStatementReturn.PARAMETER_MISSING;
         } else {
            RTTYSystem.RTTYChannel chan = RTTYSystem.listen(ctx.world, this.substitute(ctx, line.substring(5), false));
            if (chan != null && chan.timeStamp >= ctx.world.getTotalWorldTime() - 1L) {
               ctx.writeBuffer(chan.signal + "");
            }

            return IParse.EnumStatementReturn.OK;
         }
      } else if (lower.equals("worldtime")) {
         ctx.writeBuffer("" + ctx.world.getTotalWorldTime());
         return IParse.EnumStatementReturn.OK;
      } else {
         return super.eval(ctx, line);
      }
   }
}
