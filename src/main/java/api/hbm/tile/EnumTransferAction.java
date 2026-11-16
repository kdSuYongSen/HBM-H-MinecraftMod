package api.hbm.tile;

@Deprecated
public enum EnumTransferAction {
   NOTHING(20),
   CONNECT_NET(10),
   PROVIDE_DIRECT(1),
   REQUEST_IMMEDIATE_UPDATE(1);

   public final int delay;

   private EnumTransferAction(int delay) {
      this.delay = delay;
   }
}
