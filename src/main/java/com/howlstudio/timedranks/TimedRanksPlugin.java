package com.howlstudio.timedranks;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** TimedRanks — Grant temporary ranks/permissions that automatically expire. Works with PermissionsPlugin. */
public final class TimedRanksPlugin extends JavaPlugin {
    private TimedRankManager mgr;
    public TimedRanksPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[TimedRanks] Loading...");
        mgr=new TimedRankManager(getDataDirectory());
        new TimedRankListener(mgr).register();
        CommandManager.get().register(mgr.getGrantCommand());
        CommandManager.get().register(mgr.getTimedRanksCommand());
        mgr.startChecker();
        System.out.println("[TimedRanks] Ready. "+mgr.getCount()+" active grants.");
    }
    @Override protected void shutdown(){if(mgr!=null){mgr.stopChecker();mgr.save();}System.out.println("[TimedRanks] Stopped.");}
}
