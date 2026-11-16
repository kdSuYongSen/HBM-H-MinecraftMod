package api.hbm.block;

@Deprecated
public interface IMiningDrill {
   IMiningDrill.DrillType getDrillTier();

   int getDrillRating();

   public static enum DrillType {
      PRIMITIVE,
      INDUSTRIAL,
      HITECH;
   }
}
