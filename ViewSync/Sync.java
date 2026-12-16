package buggs.sync;
import me.zed_0xff.zombie_buddy.Patch;
import java.lang.reflect.*;

public final class Sync {
    private static volatile boolean ready, stopped;
    private static long frame;
    private static float blend;
    private static Method start;
    private static Field modelPass, originalModels, drawn, origin;
    private static boolean noted;
    private static Class<?> type(String name)throws Exception {
        return Class.forName(name,false,Sync.class.getClassLoader());
    }
    static Field field(Class<?> c,String name)throws Exception{
        Field f=c.getDeclaredField(name); f.setAccessible(true);return f;
    }
    static void pairs(Class<?> target,Class<?> owner,String... map)throws Exception {
        for(int i=0;i<map.length;i+=2) field(target,map[i]).set(null,field(owner,map[i+1]));
    }
    static void init()throws Exception{
        Class<?> pip=type("pvads.Pip"),wr=type("viewpoint.render.WorldRenderer"),
          scene=type("viewpoint.render.SceneData"),matrix=type("org.joml.Matrix4f");
        Field entry=field(pip,"mBegin");
        if(entry.get(null)!=null){stopped=true;return;}
        start=wr.getMethod("begin",scene,long.class,float.class,matrix,float.class,float.class,float.class);
        modelPass=field(wr,"models");originalModels=field(scene,"models");
        drawn=field(modelPass.getType(),"draws");origin=field(modelPass.getType(),"own");
        pairs(pip,wr,"fWrFrame","frame","fWrTemporal","temporal","fWrIsolate","isolate");
        pairs(pip,type("viewpoint.render.FrameContext"),"fOutDraw","outputDrawFbo","fOutRead","outputReadFbo","fViewport","viewport");
        pairs(pip,type("viewpoint.render.TemporalPass"),"fHistIdx","historyIndex","fHistValid","historyValid","fLastNanos","lastFrameNanos",
              "fPrevX","previousOriginX","fPrevY","previousOriginY","fPrevZ","previousOriginZ","fPrevVP","previousViewProjection");
        pairs(pip,type("viewpoint.SceneDrawer"),"fSdEye","eye","fSdFrame","frame","fSdView","view","fSdFailed","failed");
        pairs(pip,type("viewpoint.core.Frame"),"fFrameScene","scene");
        pairs(pip,scene,"fSceneProj","projection");
        field(pip,"mOutlines").set(null,wr.getMethod("drawOutlines"));
        field(pip,"mTranslucent").set(null,wr.getMethod("drawTranslucent",scene));
        field(pip,"mWeather").set(null,wr.getMethod("drawWeather",scene,float.class,float.class,float.class));
        field(pip,"mFinish").set(null,wr.getMethod("finish",scene));
        entry.set(null,Sync.class.getMethod("begin",Object.class,Object.class,float.class,float.class,float.class));
        ready=true; System.out.println("[ViewSync] Bound Viewpoint 0.1.7.2 renderer");
    }
    public static void tick(long id,float alpha){
        if(stopped)return;
        frame=id;blend=alpha;
        if(!ready)try{init();}catch(Throwable e){stopped=true;System.out.println("[ViewSync] Incompatible renderer: "+e);}
    }
    public static boolean begin(Object scene,Object view,float x,float y,float z)throws Exception{
        return (boolean)start.invoke(null,scene,frame,blend,view,x,y,z);
    }
    @Patch(className="viewpoint.render.WorldRenderer",methodName="begin")
    public static class Timing {
        @Patch.OnEnter public static void capture(@Patch.Argument(1) long n,@Patch.Argument(2) float f){Sync.tick(n,f);}
    }
    public static final class Source {
        public Object models;
    }
    private static final ThreadLocal<Source> scratch=ThreadLocal.withInitial(Source::new);
    public static Object select(Object scene){
        if(scene==null)return null;
        try{
            if(originalModels==null)originalModels=field(scene.getClass(),"models");
            Object src=originalModels.get(scene),chosen=src;
            if(ready){
                Object pass=modelPass.get(null);
                if(pass!=null && origin.get(pass)==src){
                    Object rendered=drawn.get(pass);
                    if(rendered!=null){
                        chosen=rendered;
                        if(!noted && rendered!=src){noted=true;System.out.println("[ViewSync] Inset follows interpolated render data");}
                    }
                }
            }
            Source ref=scratch.get();ref.models=chosen;return ref;
        }catch(Exception ex){return scene;}
    }
    @Patch(className="pvads.Pip",methodName="fromDrawnModel")
    public static class Models {
        @Patch.OnEnter public static void source(@Patch.Argument(value=0,readOnly=false) Object scene){scene=Sync.select(scene);}
    }
    private static Method near,snapshot;
    private static boolean noCamera;
    public static void camera(Object frame){
        if(noCamera || frame==null)return;
        try{
            if(snapshot==null){
                try{type("pvads.ViewportBridge");noCamera=true;return;}catch(ClassNotFoundException absent){}
                near=type("pvads.NearClip").getMethod("afterSnapshot",Object.class);
                snapshot=type("pvads.Pip").getMethod("snapshotted",Object.class);
                near.setAccessible(true);snapshot.setAccessible(true);
            }
            near.invoke(null,frame);snapshot.invoke(null,frame);
        }catch(Throwable e){noCamera=true;System.out.println("[ViewSync] Snapshot callback unavailable: "+e);}
    }
    @Patch(className="viewpoint.light.Headlights",methodName="snapshot")
    public static class Camera {
        @Patch.OnExit public static void snap(@Patch.Argument(0) Object frame){Sync.camera(frame);}
    }
}
