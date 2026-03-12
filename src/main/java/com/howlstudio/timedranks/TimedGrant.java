package com.howlstudio.timedranks;
import java.util.UUID;
public class TimedGrant {
    private final UUID uid;
    private final String playerName, rank, grantedBy;
    private final long expiresAt;
    public TimedGrant(UUID uid,String playerName,String rank,String grantedBy,long durationMs){
        this.uid=uid;this.playerName=playerName;this.rank=rank;this.grantedBy=grantedBy;this.expiresAt=System.currentTimeMillis()+durationMs;
    }
    public UUID getUuid(){return uid;} public String getName(){return playerName;}
    public String getRank(){return rank;} public String getGrantedBy(){return grantedBy;}
    public long getExpiresAt(){return expiresAt;}
    public boolean isExpired(){return System.currentTimeMillis()>expiresAt;}
    public long minutesLeft(){return Math.max(0,(expiresAt-System.currentTimeMillis())/60_000);}
    public String toConfig(){return uid+"|"+playerName+"|"+rank+"|"+grantedBy+"|"+expiresAt;}
    public static TimedGrant fromConfig(String s){String[]p=s.split("\\|",5);if(p.length<5)return null;
        TimedGrant g=new TimedGrant(UUID.fromString(p[0]),p[1],p[2],p[3],0L);
        try{java.lang.reflect.Field f=g.getClass().getDeclaredField("expiresAt");f.setAccessible(true);f.setLong(g,Long.parseLong(p[4]));}catch(Exception e){}
        return g;
    }
}
