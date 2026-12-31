package dev.legion.filter
import android.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.*
import kotlin.random.Random

fun dusk():androidx.compose.ui.graphics.ImageBitmap {
 val b=Bitmap.createBitmap(1600,1280,Bitmap.Config.ARGB_8888)
 val c=Canvas(b)
 val p=Paint(3)
 val rng=Random(154)
 fun col(hex:String){p.shader=null;p.color=Color.parseColor("#"+hex)}
 fun fade(y:Float,h:Float,vararg colors:String){p.shader=LinearGradient(0f,y,0f,h,colors.map{Color.parseColor("#"+it)}.toIntArray(),null,Shader.TileMode.CLAMP)}
 fun path(vararg a:Float){
    val t=Path();t.moveTo(a[0],a[1]);for(i in 2 until a.size step 2)t.lineTo(a[i],a[i+1]);c.drawPath(t,p)
 }
 fade(0f,770f,"213F58","728AA0","F49874","FFD894")
 c.drawRect(0f,0f,1600f,800f,p)
 col("FFF1BF");c.drawCircle(1010f,477f,156f,p)
 repeat(85){
    val x=rng.nextFloat()*1700-100;val y=170+rng.nextFloat()*407
    col("28FFE2B7");path(x,y,x+250*rng.nextFloat(),y-5,x+48,y+5,x-80,y+4)
 }
 fun ridge(a:List<Int>,color:String,rough:Double):FloatArray{
    val v=FloatArray(1601)
    for(i in a.indices)v[i*1600/(a.size-1)]=a[i].toFloat()
    fun split(l:Int,r:Int){
        if(r-l<2)return
        val m=(l+r)/2
        v[m]=(v[l]+v[r])/2+((rng.nextDouble()-.5)*rough*(r-l).powD()).toFloat()
        split(l,m);split(m,r)
    }
    for(i in 1 until a.size)split((i-1)*1600/(a.size-1),i*1600/(a.size-1))
    col(color)
    val t=Path();t.moveTo(0f,1300f);for(i in v.indices)t.lineTo(i.toFloat(),v[i]);t.lineTo(1600f,1300f);c.drawPath(t,p)
    return v
 }
 ridge(listOf(460,570,490,615,556,645,535,470,320),"B27676",1.5)
 val mt=ridge(listOf(530,440,288,510,625,694,612,490,410),"554D68",1.75)
 for(i in 256..685 step 4){
    val x=i.toFloat();val y=mt[i]
    col(if(mt[i+4]>y)"F4AB89" else "AD777D")
    val h=rng.nextFloat()*min(220f,790f-x)
    path(x,y,x+6,mt[i+4],x+h*.8f,y+h,x+10,y+30)
 }
 ridge(listOf(410,540,604,694,725,735,650,580,470),"354459",1.35)
 ridge(listOf(585,640,715,750,778,771,740,650,560),"193647",.85)
 fade(780f,1280f,"EEA07F","5D7481","183348","10212C")
 c.drawRect(0f,780f,1600f,1280f,p)
 repeat(3300){
    val y=780+rng.nextFloat()*500;val x=rng.nextFloat()*1600
    col(if(abs(x-1010)<rng.nextFloat()*155)"B6FFCF91" else if(rng.nextBoolean())"42425361" else "41FFCFA7")
    c.drawRect(x,y,x+rng.nextFloat()*55,y+rng.nextFloat()*3,p)
 }
 for(i in 0..6){
    val x=655f+i*32;val y=393f+sin(i*1.2f)*22-i*10;val s=10+rng.nextFloat()*10
    col("273243");path(x-s,y-6,x,y,x+s,y-10,x+3,y,x,y+5)
 }
 val shore=ridge(listOf(792,836,919,1012,1120,1068,952,855,729),"0C1D26",.65)
 fun pine(x:Float,y:Float,h:Float){
    col("091921");c.drawRect(x-h*.01f,y-h,x+h*.01f,y+8,p)
    for(j in 1..22){
        val w=h*j*.008f*(.5f+rng.nextFloat()*.55f);val z=y-h+j*h*.04f
        path(x,z-h*.09f,x+w,z+h*.05f,x,z,x-w,z+h*.06f)
    }
 }
 repeat(390){val x=rng.nextInt(1600);pine(x.toFloat(),shore[x],(25+rng.nextFloat()*290)*(abs(x-800)/800f).pow(1.6f))}
 pine(175f,878f,390f);pine(1380f,890f,435f)
 val pixels=IntArray(1600*1280);b.getPixels(pixels,0,1600,0,0,1600,1280)
 for(i in pixels.indices){
   val z=pixels[i];val n=rng.nextInt(-6,7)
   pixels[i]=Color.rgb((Color.red(z)+n).coerceIn(0,255),(Color.green(z)+n).coerceIn(0,255),(Color.blue(z)+n).coerceIn(0,255))
 }
 b.setPixels(pixels,0,1600,0,0,1600,1280)
 return b.asImageBitmap()
}
private fun Int.powD()=toDouble().pow(.70)
