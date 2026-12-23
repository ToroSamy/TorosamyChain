package net.torosamy.torosamyChain.utils;


import net.torosamy.torosamyChain.TorosamyChain;
import net.torosamy.torosamyChain.listener.BlockBreakListener;
import net.torosamy.torosamyChain.listener.BlockInteractListener;
import net.torosamy.torosamyChain.listener.UpdateListener;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyChain.getInstance().getServer().getPluginManager().registerEvents(new BlockBreakListener(), TorosamyChain.getInstance());
        TorosamyChain.getInstance().getServer().getPluginManager().registerEvents(new UpdateListener(), TorosamyChain.getInstance());
        TorosamyChain.getInstance().getServer().getPluginManager().registerEvents(new BlockInteractListener(), TorosamyChain.getInstance());
     }
}
