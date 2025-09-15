public enum EventCategory {
  FESTA,
  ESPORTE,
  SHOW,
  CONFERENCIA,
  OUTROS;
  
    public static void printAll(){
      for (EventCategory c : values()){
           System.out.println((c.ordinal()+1)+ " - " + c);
     }
    }
    public static EventCategory fromInt(int i){
        if (i < 1 || i > values().length) return OUTROS;
        return values()[i - 1];
    }
}
