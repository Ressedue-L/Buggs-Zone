package buggs.sync;
import java.lang.reflect.*;
import me.zed_0xff.zombie_buddy.Patch;
import zombie.Lua.Event;
import zombie.Lua.LuaManager;
import se.krka.kahlua.vm.KahluaTable;

@Patch(className="zombie.Lua.Event",methodName="trigger")
public final class WorldClick {
    private static Method first;
    private static Field locked,enabled,allowed,world,active;
    private static boolean held,failed,logged;
    @Patch.OnEnter public static void event(@Patch.This Event event){
        if("OnObjectRightMouseButtonUp".equals(event.name))WorldClick.check(false);
        else if("OnObjectRightMouseButtonDown".equals(event.name))WorldClick.check(true);
    }
    static boolean block(boolean fp,boolean prior,boolean active,boolean locked,boolean enabled,boolean allowed,boolean world){
        return fp && (prior || active || locked || (enabled && allowed && world));
    }
    public static void check(boolean down){
        if(failed)return;
        try{
            if(first==null){
                first=Class.forName("pvads.Api").getMethod("firstPerson");
                Class<?> c=Class.forName("pvads.AimClick");
                locked=Sync.field(c,"locked");enabled=Sync.field(c,"enabled");
                allowed=Sync.field(c,"allowed");world=Sync.field(c,"pressInWorld");
                active=Sync.field(Class.forName("pvads.ADS"),"want");
            }
            boolean fp=Boolean.TRUE.equals(first.invoke(null));
            if(down){held=fp && (locked.getBoolean(null)||active.getBoolean(null));return;}
            boolean own=block(fp,held,active.getBoolean(null),locked.getBoolean(null),enabled.getBoolean(null),allowed.getBoolean(null),world.getBoolean(null));
            held=false;
            if(own && LuaManager.env!=null && LuaManager.env.rawget("ISObjectClickHandler") instanceof KahluaTable h && h.rawget("rdownObject")!=null){
                h.rawset("rdownObject",null);
                if(!logged){logged=true;System.out.println("[ViewSync] Skipped first-person world menu");}
            }
        }catch(Throwable ex){failed=true;System.out.println("[ViewSync] World menu guard unavailable: "+ex);}
    }
}
