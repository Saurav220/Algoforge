package com.algoforge.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

val display=FontFamily(Font(R.font.plusjakartasans))
val mono=FontFamily(Font(R.font.jetbrainsmono))
val ink=Color(0xff0d1117)
val dark=darkColorScheme(background=ink,surface=Color(0xff181f29),surfaceVariant=Color(0xff263040),
    primary=Color(0xffff994f),secondary=Color(0xff50dfed),tertiary=Color(0xff55dda8),
    onSurface=Color(0xfff3f5fa),onSurfaceVariant=Color(0xffa7b6c8),onBackground=Color.White)
val light=lightColorScheme(background=Color(0xfff6f5f1),surface=Color.White,surfaceVariant=Color(0xffe5e9ee),
    primary=Color(0xffa24105),secondary=Color(0xff006c7b),tertiary=Color(0xff006343),
    onSurface=ink,onBackground=ink,onSurfaceVariant=Color(0xff465363))
val colors @Composable get()=MaterialTheme.colorScheme
val rounded=RoundedCornerShape(22.dp)

@Composable fun Heading(s:String,size:Int=28) {
    Text(s,color=colors.onSurface,fontFamily=display,fontSize=size.sp,lineHeight=(size+7).sp,fontWeight=FontWeight.Bold)
}
@Composable fun Body(s:String,color:Color=colors.onSurfaceVariant) {
    Text(s,color=color,fontSize=16.sp,lineHeight=24.sp,fontFamily=display)
}
@Composable fun Label(s:String,color:Color=colors.secondary) {
    Text(s,fontFamily=mono,fontWeight=FontWeight.Medium,color=color,fontSize=12.sp,letterSpacing=0.6.sp)
}
@Composable fun Action(s:String,action:()->Unit) {
    Button(onClick=action,modifier=Modifier.fillMaxWidth().heightIn(min=54.dp),shape=RoundedCornerShape(16.dp),
        colors=ButtonDefaults.buttonColors(containerColor=colors.primary,contentColor=if(colors.primary.luminance()>.3f) ink else Color.White)) {
        Text(s,fontFamily=display,fontWeight=FontWeight.Bold,fontSize=16.sp)
    }
}
@Composable fun Panel(mod:Modifier=Modifier,content:@Composable ColumnScope.()->Unit) {
    Column(mod.fillMaxWidth().clip(rounded).background(colors.surface).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp),content=content)
}
@Composable fun Bot(size:Int=62) {
    Image(painterResource(R.drawable.byte_bot),null,Modifier.size(size.dp))
}
@Composable fun Code(s:String) {
    Text(s,color=Color(0xff91eff3),fontFamily=mono,fontSize=15.sp,lineHeight=23.sp,
        modifier=Modifier.fillMaxWidth().background(Color(0xff0a1019),RoundedCornerShape(12.dp)).padding(14.dp))
}
@Composable fun Cells(values:List<Int>,selected:Int=-1,left:Int=-1,right:Int=-1,choose:((Int)->Unit)?=null) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        values.forEachIndexed { i,v ->
            val accent=when(i) { left->colors.primary;right->colors.tertiary;else->colors.secondary }
            val active=i==selected||i==left||i==right
            val bg by animateColorAsState(if(active) accent else colors.surfaceVariant)
            Column(Modifier.weight(1f).then(if(choose==null) Modifier else Modifier.clickable{ choose(v) }),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                if(left>=0) Label(when(i){left->"L";right->"R";else->" "},accent)
                Box(Modifier.fillMaxWidth().heightIn(min=54.dp).background(bg,RoundedCornerShape(12.dp)),
                    contentAlignment=Alignment.Center) {
                    Text("$v",fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=19.sp,
                        color=if(active) (if(bg.luminance()>.3f) ink else Color.White)
                        else if(left>=0 && i !in left..right) colors.onSurfaceVariant.copy(alpha=.55f) else colors.onSurface)
                }
                Label("$i",if(active) accent else colors.onSurfaceVariant)
            }
        }
    }
}
