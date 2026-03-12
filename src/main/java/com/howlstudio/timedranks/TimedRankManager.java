package com.howlstudio.timedranks;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
public class TimedRankManager {
    private final Path dataDir;
    private final List<TimedGrant> grants=new ArrayList<>();
    private ScheduledExecutorService scheduler;
    public TimedRankManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getCount(){return grants.size();}
    public synchronized void addGrant(TimedGrant g){grants.removeIf(x->x.getUuid().equals(g.getUuid())&&x.getRank().equalsIgnoreCase(g.getRank()));grants.add(g);save();}
    public synchronized List<TimedGrant> getGrants(UUID uid){return grants.stream().filter(g->g.getUuid().equals(uid)&&!g.isExpired()).collect(Collectors.toList());}
    public synchronized void checkExpired(){
        List<TimedGrant> expired=grants.stream().filter(TimedGrant::isExpired).collect(Collectors.toList());
        for(TimedGrant g:expired){grants.remove(g);System.out.println("[TimedRanks] Expired: "+g.getName()+" / "+g.getRank());
            for(PlayerRef p:Universe.get().getPlayers())if(p.getUuid().equals(g.getUuid())){p.sendMessage(Message.raw("[TimedRanks] Your §6"+g.getRank()+"§r rank has expired."));break;}}
        if(!expired.isEmpty())save();
    }
    public void startChecker(){scheduler=Executors.newSingleThreadScheduledExecutor();scheduler.scheduleAtFixedRate(this::checkExpired,30,30,TimeUnit.SECONDS);}
    public void stopChecker(){if(scheduler!=null)scheduler.shutdownNow();}
    public synchronized void save(){try{StringBuilder sb=new StringBuilder();for(TimedGrant g:grants)sb.append(g.toConfig()).append("\n");Files.writeString(dataDir.resolve("grants.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("grants.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){TimedGrant g=TimedGrant.fromConfig(l);if(g!=null&&!g.isExpired())grants.add(g);}}catch(Exception e){}}
    private static long parseDuration(String s){long mult=s.endsWith("d")?1440:s.endsWith("h")?60:1;try{return Long.parseLong(s.replaceAll("[^0-9]",""))*mult*60_000L;}catch(Exception e){return 0;}}
    public AbstractPlayerCommand getGrantCommand(){
        return new AbstractPlayerCommand("grantrank","[Admin] Grant temporary rank. /grantrank <player> <rank> <duration: 1d/6h/30m>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);
                if(args.length<3){playerRef.sendMessage(Message.raw("Usage: /grantrank <player> <rank> <1d/6h/30m>"));return;}
                long dur=parseDuration(args[2]);if(dur<=0){playerRef.sendMessage(Message.raw("Invalid duration. Use: 30m, 6h, 1d"));return;}
                UUID target=null;String tname=args[0];
                for(PlayerRef p:Universe.get().getPlayers())if(p.getUsername().equalsIgnoreCase(tname)){target=p.getUuid();break;}
                if(target==null){playerRef.sendMessage(Message.raw("[TimedRanks] Player not online: "+tname));return;}
                TimedGrant g=new TimedGrant(target,tname,args[1],playerRef.getUsername(),dur);
                addGrant(g);playerRef.sendMessage(Message.raw("[TimedRanks] Granted §6"+args[1]+"§r to "+tname+" for "+args[2]));
                for(PlayerRef p:Universe.get().getPlayers())if(p.getUuid().equals(target)){p.sendMessage(Message.raw("[TimedRanks] You've been granted §6"+args[1]+"§r for "+args[2]));break;}
            }
        };
    }
    public AbstractPlayerCommand getTimedRanksCommand(){
        return new AbstractPlayerCommand("myranks","View your active timed ranks. /myranks"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                List<TimedGrant> active=getGrants(playerRef.getUuid());
                if(active.isEmpty()){playerRef.sendMessage(Message.raw("[TimedRanks] No active timed ranks."));return;}
                playerRef.sendMessage(Message.raw("[TimedRanks] Your active ranks:"));
                for(TimedGrant g:active)playerRef.sendMessage(Message.raw("  §6"+g.getRank()+"§r — expires in "+g.minutesLeft()+"m (granted by "+g.getGrantedBy()+")"));
            }
        };
    }
}
