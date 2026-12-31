package dev.legion.filter
import android.content.*
import androidx.compose.ui.geometry.Offset
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import rikka.shizuku.Shizuku
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.*

class Main:ComponentActivity(),ServiceConnection {
    private var api by mutableStateOf<IFilter?>(null)
    private var mode by mutableIntStateOf(0)
    private var busy by mutableStateOf(false)
    private var msg by mutableStateOf("请启动 Shizuku，再点连接")
    private val args by lazy{Shizuku.UserServiceArgs(ComponentName(this,Worker::class.java)).daemon(false).processNameSuffix("color").version(2)}
    private fun connect(ask:Boolean){
        runCatching {
            if(!Shizuku.pingBinder()){msg="请先启动 Shizuku";return}
            if(Shizuku.checkSelfPermission()!=0){
                msg="需要 Shizuku 授权"
                if(ask)Shizuku.requestPermission(9)
                return
            }
            if(Shizuku.getUid()!=2000){msg="请使用调试模式启动 Shizuku";return}
            msg="正在连接显示服务"
            Shizuku.bindUserService(args,this)
        }.onFailure{msg="连接失败，请重新启动 Shizuku"}
    }
    private val ready=Shizuku.OnBinderReceivedListener{connect(false)}
    private val grant=Shizuku.OnRequestPermissionResultListener{_,r->if(r==0)connect(false) else msg="未授权，请在 Shizuku 中允许游戏滤镜"}
    private val dead=Shizuku.OnBinderDeadListener{runOnUiThread{offline()}}
    private fun offline(){api=null;mode=0;msg="服务断开，请重连并检查原色"}
    override fun onServiceConnected(n:ComponentName,b:IBinder){api=IFilter.Stub.asInterface(b);applyMode(0)}
    override fun onServiceDisconnected(n:ComponentName)=offline()
    private fun applyMode(m:Int){
        if(busy)return
        val service=api?:return connect(true)
        busy=true
        Thread{
            val r=runCatching{service.change(m)}.getOrDefault(-9)
            runOnUiThread{
                busy=false
                if(service!==api)return@runOnUiThread
                if(r==-9){offline();return@runOnUiThread}
                mode=if(r>0)r else if(r==-5)1 else 0
                msg=when(r){
                    -2->"仅支持 TB322FC · ZUXOS 2.5.10.031"
                    -3->"其他调色正在生效，请先关闭护眼或系统滤镜"
                    -4->"检测到外部预设，请先恢复原色"
                    -5->"切换失败，已恢复原色"
                    -6->"恢复未确认，请再次点恢复原色"
                    in 1..5->"Shizuku 已连接  /  已核对屏幕矩阵"
                    else->"读取失败，请刷新或重启 Shizuku"
                }
                android.util.Log.i("LegionFilter","mode=$r")
            }
        }.start()
    }
    override fun onResume(){super.onResume();if(api!=null)applyMode(0)}
    override fun onDestroy(){
        Shizuku.removeBinderReceivedListener(ready)
        Shizuku.removeRequestPermissionResultListener(grant)
        Shizuku.removeBinderDeadListener(dead)
        if(isFinishing && api!=null)runCatching{Shizuku.unbindUserService(args,this,true)}
        super.onDestroy()
    }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        Shizuku.addRequestPermissionResultListener(grant)
        Shizuku.addBinderDeadListener(dead)
        Shizuku.addBinderReceivedListenerSticky(ready)
        setContent { Studio() }
    }
    val names=listOf("","原色","锐利","赛博朋克","水墨","夜视")
    val desc=listOf("","保留系统原有色彩","提升色差与对比度","突出冷蓝与紫色","压低彩度，柔化明暗","提亮暗部，偏向绿色")
    val filters=listOf(null,null,
        floatArrayOf(1.2f,-.03f,-.03f,0f,-25.5f,-.03f,1.2f,-.03f,0f,-25.5f,-.03f,-.03f,1.2f,0f,-25.5f,0f,0f,0f,1f,0f),
        floatArrayOf(1.12f,-.03f,.03f,0f,-25.5f,-.03f,1.2f,-.03f,0f,-25.5f,.03f,-.03f,1.42f,0f,-25.5f,0f,0f,0f,1f,0f),
        floatArrayOf(.35f,.32f,.30f,0f,20.4f,.30f,.36f,.31f,0f,20.4f,.31f,.30f,.33f,0f,20.4f,0f,0f,0f,1f,0f),
        floatArrayOf(.20f,-.04f,-.025f,0f,96.9f,-.04f,1.42f,.02f,0f,96.9f,-.025f,-.03f,.08f,0f,96.9f,0f,0f,0f,1f,0f)
    ).map{it?.let{a->ColorFilter.colorMatrix(ColorMatrix(a))}}
    @Composable fun Studio(){
        var selected by remember{mutableIntStateOf(1)}
        var help by remember{mutableStateOf(false)}
        var held by remember{mutableStateOf(false)}
        val haptic=LocalHapticFeedback.current
        val photo by produceState<ImageBitmap?>(null){value=withContext(Dispatchers.Default){dusk()}}
        val accent=Color(0xffffae72);val muted=Color(0xffa4a5a8);val bg=Color(0xff111214)
        LaunchedEffect(mode){if(mode>0)selected=mode}
        fun choose(i:Int){if(i!=selected && !busy){selected=i;haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)}}
        MaterialTheme(colorScheme=darkColorScheme(primary=accent,onPrimary=bg,surface=bg,onSurface=Color(0xfff8f6f1))){
          Surface(Modifier.fillMaxSize()){
            BoxWithConstraints(Modifier.safeDrawingPadding().padding(horizontal=24.dp)){
              val wide=maxWidth>790.dp && maxHeight>=480.dp
              val short=maxHeight<570.dp
              val shape=RoundedCornerShape(14.dp)
              val panel:@Composable ()->Unit={
                Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(if(short)3.dp else 7.dp)){
                  for(i in 1..5){
                    val active=i==selected
                    val fill by animateColorAsState(if(active)Color(0xff303033) else bg,label="selection")
                    Row(Modifier.fillMaxWidth().height(if(short)55.dp else 66.dp).clip(shape).background(fill).clickable{choose(i)}.padding(horizontal=10.dp),verticalAlignment=Alignment.CenterVertically){
                      Box(Modifier.size(66.dp,43.dp).clip(RoundedCornerShape(7.dp)).background(Color.DarkGray)){
                        photo?.let{Image(it,null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,colorFilter=filters[i])}
                      }
                      Column(Modifier.padding(start=14.dp).weight(1f)){
                        Text(names[i],fontSize=16.sp,fontWeight=FontWeight.SemiBold,color=if(active)accent else Color.White)
                        Text(desc[i],fontSize=12.sp,color=muted,maxLines=1)
                      }
                      if(mode==i)Text("生效中",color=accent,fontSize=12.sp)
                      else if(active)Text("●",color=accent)
                    }
                  }
                  Spacer(Modifier.height(3.dp))
                  Row(verticalAlignment=Alignment.CenterVertically){
                    if(mode>1){TextButton({applyMode(1)},enabled=!busy){Text("恢复原色")}; Spacer(Modifier.width(8.dp))}
                    Button({if(api==null)connect(true) else applyMode(selected)},Modifier.weight(1f).height(50.dp),enabled=!busy && (mode!=selected || api==null),shape=shape){
                      Text(when{busy->"正在核对…";api==null->"连接 Shizuku";mode==selected->"已应用"+names[mode];selected==1->"恢复原色";else->"应用"+names[selected]},fontWeight=FontWeight.Bold,fontSize=16.sp)
                    }
                  }
                  if(mode==0 || msg.contains("失败"))Text(msg,color=accent,fontSize=13.sp,modifier=Modifier.clickable{help=true})
                }
              }
              val art:@Composable (Modifier)->Unit={mod->
                Box(mod.clip(RoundedCornerShape(22.dp)).background(Color(0xff242529)).pointerInput(selected,busy){
                    var dist=0f
                    detectHorizontalDragGestures(onDragStart={dist=0f},onDragEnd={if(kotlin.math.abs(dist)>40.dp.toPx())choose((selected+if(dist<0)1 else -1).coerceIn(1,5))}){_,dx->dist+=dx}
                }.pointerInput(selected,mode){detectTapGestures(onPress={held=true;try{tryAwaitRelease()}finally{held=false}})}){
                   photo?.let{Image(it,"暮色山湖对照图",Modifier.fillMaxSize(),contentScale=ContentScale.Crop,colorFilter=if(held || selected==mode)null else filters[selected])}
                   Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x33000000),.54f to Color.Transparent,1f to Color(0xcc07090c))))
                   Text(if(held)"当前屏幕" else if(mode==selected)"全局生效" else "模拟预览",Modifier.padding(20.dp).background(Color(0x77000000),RoundedCornerShape(7.dp)).padding(10.dp,5.dp),color=Color.White,fontSize=13.sp)
                   Column(Modifier.align(Alignment.BottomStart).padding(24.dp)){
                     Text(if(held)names[mode].ifEmpty{"当前画面"} else names[selected],fontSize=34.sp,fontWeight=FontWeight.Bold,color=Color.White)
                     Text(if(mode>1 && mode!=selected)"预览叠加当前滤镜，应用后将替换" else "左右滑动切换  ·  按住查看当前画面",color=Color(0xffd3d4d6),fontSize=13.sp)
                   }
                }
              }
              Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
                Row(Modifier.fillMaxWidth().height(if(short)58.dp else 78.dp),verticalAlignment=Alignment.CenterVertically){
                  Canvas(Modifier.size(28.dp)){for(i in 0..2)drawLine(accent,Offset(size.width*.26f*i,size.height*.8f),Offset(size.width*(.4f+.26f*i),size.height*.2f),size.width*.13f)}
                  Text("LEGION",Modifier.padding(start=10.dp),fontWeight=FontWeight.Black,letterSpacing=2.sp,fontSize=18.sp)
                  Text("游戏滤镜",Modifier.padding(start=14.dp).weight(1f),color=muted,fontSize=15.sp)
                  TextButton({help=true}){Text(if(mode>0)"●  Shizuku 已连接" else "连接与帮助",color=if(mode>0)Color(0xff9ad8bc) else accent)}
                }
                if(wide)Row(horizontalArrangement=Arrangement.spacedBy(24.dp)){
                   art(Modifier.weight(1f).height((this@BoxWithConstraints.maxHeight-102.dp).coerceAtLeast(400.dp)))
                   Box(Modifier.width((this@BoxWithConstraints.maxWidth*.36f).coerceIn(305.dp,430.dp))){panel()}
                }else{
                   art(Modifier.fillMaxWidth().height((this@BoxWithConstraints.maxHeight-535.dp).coerceIn(200.dp,520.dp)))
                   Spacer(Modifier.height(14.dp));panel()
                }
                Spacer(Modifier.height(24.dp))
              }
            }
          }
          if(help)AlertDialog(onDismissRequest={help=false},title={Text("显示与连接")},text={Text(msg+"\n\n选择滤镜后点应用，全屏生效。切到游戏时保留应用后台运行。结束后点恢复原色，退出时也会尝试恢复。\n\n山景仅供对照，实际效果以屏幕为准。\n\nY700  ·  ZUI 18.5     /     2.0")},confirmButton={TextButton({help=false;if(api==null)connect(true) else applyMode(0)}){Text(if(api==null)"连接授权" else "重新检测")}},dismissButton={TextButton({help=false}){Text("关闭")}})
        }
    }
}
