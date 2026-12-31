package dev.legion.filter
import android.os.*
import kotlin.math.abs

class Worker:IFilter.Stub(){
    private fun runCmd(s:String):String {
        val p=ProcessBuilder("sh","-c",s).redirectErrorStream(true).start()
        val text=p.inputStream.bufferedReader().readText().trim()
        check(p.waitFor()==0)
        return text
    }
    private val query="dumpsys -t 2 SurfaceFlinger | grep colorTransformMatrix | tr -d ' '"
    private val presets by lazy {
        listOf("identity","sharp","cyberpunk","ink","night_vision").map { key ->
            val a=runCmd("timeout 2 cmd overlay lookup android android:array/config_color_matrix_"+key).lines().map{it.trim().toDouble()}
            check(a.size==16)
            List(16){a[it%4*4+it/4]}
        }
    }
    private fun read():Int {
        val raw=runCmd(query)
        val a=Regex("-?[0-9]+[.][0-9]+").findAll(raw).map{it.value.toDouble()}.toList()
        check(a.size==16)
        return 1+presets.indexOfFirst { row->a.indices.all{ abs(a[it]-row[it])<0.0006 } }
    }
    private fun put(n:Int):Int{
        val result=runCmd("timeout 2 service call display 77 i32 "+n)
        check(result.contains("00000000") && !result.contains("Error"))
        Thread.sleep(210)
        return read()
    }
    private var owned=0
    private var guard:java.lang.Process?=null
    private fun watch(){
        if(guard?.isAlive==true)return
        val pid=Process.myPid()
        val patterns=presets.drop(1).joinToString("|"){row->
            "'colorTransformMatrix="+row.chunked(4).joinToString("","[","]"){r->r.joinToString(",","[","]"){v->String.format(java.util.Locale.US,"%.3f",v)}}+"'"
        }
        val cmd="while kill -0 $pid 2>/dev/null; do sleep 2; done; case \"\$($query)\" in $patterns) timeout 2 service call display 77 i32 1;; esac"
        guard=ProcessBuilder("nohup","setsid","sh","-c",cmd).redirectErrorStream(true).start()
        Thread.sleep(100)
        check(guard?.isAlive==true)
    }
    @Synchronized override fun change(mode:Int):Int=runCatching {
        if(Process.myUid()!=2000 || Build.DISPLAY!="TB322FC_CN_OPEN_USER_Q00041.1_A17_ZUXOS_2.5.10.031_ST_261126" || runCmd("getprop ro.com.zui.version")!="18.5")return -2
        require(mode in 0..5)
        val old=read()
        if(old==0)return -3
        if(old!=owned)owned=0
        if(mode==0 || old==mode)return old
        if(mode!=1 && old!=1 && owned==0)return -4
        if(mode!=1)watch()
        val actual=runCatching{put(mode)}.getOrDefault(-1)
        if(actual!=mode){
            val restored=runCatching{put(1)}.getOrDefault(-1)
            if(restored==1){owned=0;guard?.destroy();guard=null;return -5}
            return -6
        }
        if(mode==1){owned=0;guard?.destroy();guard=null}else owned=mode
        actual
    }.getOrDefault(-1)
    @Synchronized override fun destroy(){
        runCatching{if(owned>1 && read()==owned)put(1)}
        kotlin.system.exitProcess(0)
    }
}
