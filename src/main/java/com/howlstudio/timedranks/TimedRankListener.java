package com.howlstudio.timedranks;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
public class TimedRankListener {
    private final TimedRankManager mgr;
    public TimedRankListener(TimedRankManager m){this.mgr=m;}
    public void register(){
        HytaleServer.get().getEventBus().registerGlobal(PlayerReadyEvent.class,e->{
            Player p=e.getPlayer();if(p==null)return;
            PlayerRef ref=p.getPlayerRef();if(ref==null)return;
            var active=mgr.getGrants(ref.getUuid());
            if(!active.isEmpty())ref.sendMessage(com.hypixel.hytale.server.core.Message.raw("[TimedRanks] You have "+active.size()+" active timed rank(s). /myranks"));
        });
    }
}
