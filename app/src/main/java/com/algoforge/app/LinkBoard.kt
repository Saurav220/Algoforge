package com.algoforge.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
internal fun LinkBoard(values: List<Int>, frame: LinkFrame) {
    val focus = frame.move
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceContainerLowest,RoundedCornerShape(12.dp))
            .padding(horizontal=8.dp,vertical=14.dp),
        horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(12.dp)
    ) {
        if (frame.next.isEmpty()) Label("EMPTY LIST   /   None",colors.onSurfaceVariant)
        else BoxWithConstraints(Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val minimum = with(density) { 39.sp.toDp() }
            val gap = 16.dp
            val end = with(density) { 36.sp.toDp() }
            val capacity = ((maxWidth-end)/(minimum+gap)).toInt().coerceIn(1,5)
            val rows = frame.rows(capacity)
            val width = ((maxWidth-end)/rows.maxOf { it.size }-gap).coerceIn(minimum,minimum*1.4f)
            val join = if (rows.size==2 && frame.next[rows.first().last()]==null)
                rows.first().indexOf(frame.next[rows.last().last()]) else -1
            Column(Modifier.fillMaxWidth(),
                horizontalAlignment=Alignment.CenterHorizontally) {
                rows.forEachIndexed { i,row ->
                    val pointsUp = i==1 && join>=0
                    if (pointsUp) {
                        SharedLink(rows.first().size,join,row.size,width,gap,end)
                    } else if (i>0) Spacer(Modifier.height(12.dp))
                    val destination = frame.next[row.last()]
                    val loop = row.indexOf(destination)
                    val accent = if (focus?.name=="${nodeName(row.last())}.next") colors.primary else colors.secondary
                    Column {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            for (id in row) {
                                val name = nodeName(id)
                                val target = frame.next[id]
                                val changed = focus?.name=="$name.next"
                                val active = id in frame.pointers.values
                                val color = when {
                                    changed || id==focus?.target -> colors.primary
                                    active -> colors.secondary
                                    else -> colors.onSurfaceVariant
                                }
                                val value = if (id==DUMMY) "•" else values[id].toString()
                                val info = if (id==DUMMY) "dummy" else "value $value"
                                Surface(
                                    modifier=Modifier.width(width).clearAndSetSemantics {
                                        contentDescription = "Node $name, $info, next ${nodeName(target)}"
                                    },
                                    color=if (changed || active) color.copy(alpha=.13f) else colors.surfaceContainerHigh,
                                    border=BorderStroke(1.dp,color.copy(alpha=if (active || changed) .85f else .35f)),
                                    shape=RoundedCornerShape(10.dp)
                                ) {
                                    Column(Modifier.padding(vertical=5.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                        Text(name,fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=11.sp,
                                            lineHeight=14.sp,color=color)
                                        Text(value,fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=17.sp,
                                            lineHeight=22.sp,color=colors.onSurface)
                                    }
                                }
                                if (id!=row.last() || loop<0 && !pointsUp) {
                                    LinkArrow(if (changed) colors.primary else colors.secondary,gap)
                                }
                            }
                            if (pointsUp) Spacer(Modifier.width(gap+end))
                            else if (loop<0) {
                                Box(Modifier.width(end),contentAlignment=Alignment.Center) {
                                    Text(nodeName(destination),fontFamily=mono,fontSize=12.sp,
                                        fontWeight=FontWeight.SemiBold,
                                        color=if (destination==null) colors.onSurfaceVariant else accent)
                                }
                            } else Spacer(Modifier.width(gap))
                        }
                        if (loop>=0) LoopArrow(loop,row.size,width,gap,accent)
                    }
                }
            }
        }
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp,Alignment.CenterHorizontally),
            verticalArrangement=Arrangement.spacedBy(6.dp)) {
            frame.pointers.forEach { (key,id) ->
                StatusPill("$key → ${nodeName(id)}",if (key==focus?.name) colors.primary else colors.secondary)
            }
        }
    }
}

@Composable
private fun SharedLink(topSize: Int, target: Int, bottomSize: Int, width: Dp, gap: Dp, end: Dp) {
    val tint = colors.secondary
    Canvas(Modifier.fillMaxWidth().height(30.dp)) {
        // Both rows are centered and include a terminal label after the last gap.
        fun nodeCenter(count: Int, index: Int) =
            (size.width-((width+gap)*count+end).toPx())/2 + ((width+gap)*index+width/2).toPx()
        val from = nodeCenter(bottomSize,bottomSize-1)
        val to = nodeCenter(topSize,target)
        val dy = size.height/2
        val arrow = Path().apply {
            moveTo(from,size.height)
            cubicTo(from,dy,to,dy,to,2.dp.toPx())
            moveTo(to-4.dp.toPx(),7.dp.toPx())
            lineTo(to,2.dp.toPx())
            lineTo(to+4.dp.toPx(),7.dp.toPx())
        }
        drawPath(arrow,tint,style=Stroke(width=2.dp.toPx(),cap=StrokeCap.Round))
    }
}

@Composable
private fun LinkArrow(color: Color, gap: Dp) {
    Canvas(Modifier.size(gap,14.dp)) {
        val y = center.y
        val x = size.width-2.dp.toPx()
        val stroke = 1.6.dp.toPx()
        drawLine(color,Offset(2.dp.toPx(),y),Offset(x,y),stroke,StrokeCap.Round)
        for (d in listOf(-1,1)) {
            drawLine(color,Offset(x,y),Offset(x-3.dp.toPx(),y+d*3.dp.toPx()),stroke,StrokeCap.Round)
        }
    }
}

@Composable
private fun LoopArrow(index: Int, length: Int, width: Dp, gap: Dp, color: Color) {
    // Return along the underside of the chain, including a single-node self-loop.
    Canvas(Modifier.width((width+gap)*length).height(22.dp)) {
        val x = ((width+gap)*index+width/2).toPx()
        val end = size.width-3.dp.toPx()
        val bend = 6.dp.toPx()
        val y = size.height-4.dp.toPx()
        val start = -18.dp.toPx()
        val arrow = Path().apply {
            moveTo(size.width-gap.toPx(),start)
            lineTo(end-bend,start)
            quadraticTo(end,start,end,start+bend)
            lineTo(end,y-bend)
            quadraticTo(end,y,end-bend,y)
            lineTo(x+bend,y)
            quadraticTo(x,y,x,y-bend)
            lineTo(x,2.dp.toPx())
            moveTo(x-4.dp.toPx(),7.dp.toPx())
            lineTo(x,2.dp.toPx())
            lineTo(x+4.dp.toPx(),7.dp.toPx())
        }
        drawPath(arrow,color,style=Stroke(width=2.dp.toPx(),cap=StrokeCap.Round))
    }
}
