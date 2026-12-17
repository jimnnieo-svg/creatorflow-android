package com.jimin.creatorflow.ocr

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.min

class CropPreviewView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null): View(context,attrs) {
    private var bitmap: Bitmap?=null
    private val imageRect=RectF();private val chosen=RectF();private val selection=RectF(0f,0f,1f,1f)
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private var corner=0
    fun submit(value: Bitmap?) { bitmap?.takeIf { it!==value }?.recycle();bitmap=value;selection.set(0f,0f,1f,1f);invalidate() }
    fun normalizedCrop()=floatArrayOf(selection.left,selection.top,selection.right,selection.bottom)
    fun centerCrop() { selection.set(.1f,.1f,.9f,.9f);invalidate() }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas);val b=bitmap?:return
        val scale=min(width.toFloat()/b.width,height.toFloat()/b.height)
        val w=b.width*scale;val h=b.height*scale;imageRect.set((width-w)/2,(height-h)/2,(width+w)/2,(height+h)/2)
        paint.color=Color.WHITE;paint.style=Paint.Style.FILL;canvas.drawBitmap(b,null,imageRect,paint)
        chosen.set(imageRect.left+selection.left*w,imageRect.top+selection.top*h,imageRect.left+selection.right*w,imageRect.top+selection.bottom*h)
        paint.color=0x88000000.toInt()
        canvas.drawRect(imageRect.left,imageRect.top,imageRect.right,chosen.top,paint)
        canvas.drawRect(imageRect.left,chosen.bottom,imageRect.right,imageRect.bottom,paint)
        canvas.drawRect(imageRect.left,chosen.top,chosen.left,chosen.bottom,paint)
        canvas.drawRect(chosen.right,chosen.top,imageRect.right,chosen.bottom,paint)
        paint.color=Color.WHITE;paint.style=Paint.Style.STROKE;paint.strokeWidth=2*resources.displayMetrics.density;canvas.drawRect(chosen,paint)
        paint.style=Paint.Style.FILL
        val radius=6*resources.displayMetrics.density
        canvas.drawCircle(chosen.left,chosen.top,radius,paint);canvas.drawCircle(chosen.right,chosen.top,radius,paint)
        canvas.drawCircle(chosen.left,chosen.bottom,radius,paint);canvas.drawCircle(chosen.right,chosen.bottom,radius,paint)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if(!isEnabled||bitmap==null||imageRect.width()<=0)return false
        val x=((event.x-imageRect.left)/imageRect.width()).coerceIn(0f,1f)
        val y=((event.y-imageRect.top)/imageRect.height()).coerceIn(0f,1f)
        when(event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { if(!imageRect.contains(event.x,event.y))return false
                corner=(if(x>(selection.left+selection.right)/2)1 else 0)+(if(y>(selection.top+selection.bottom)/2)2 else 0)
                parent.requestDisallowInterceptTouchEvent(true);return true
            }
            MotionEvent.ACTION_MOVE -> {
                if(corner%2==0)selection.left=x.coerceAtMost(selection.right-.05f) else selection.right=x.coerceAtLeast(selection.left+.05f)
                if(corner<2)selection.top=y.coerceAtMost(selection.bottom-.05f) else selection.bottom=y.coerceAtLeast(selection.top+.05f)
                invalidate();return true
            }
            MotionEvent.ACTION_UP -> { parent.requestDisallowInterceptTouchEvent(false);performClick();return true }
            MotionEvent.ACTION_CANCEL -> { parent.requestDisallowInterceptTouchEvent(false);return true }
        };return true
    }
    override fun performClick(): Boolean { super.performClick();return true }
    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info);info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }
    override fun performAccessibilityAction(action: Int, arguments: android.os.Bundle?): Boolean {
        if(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) { centerCrop();return true }
        if(action==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) { selection.set(0f,0f,1f,1f);invalidate();return true }
        return super.performAccessibilityAction(action,arguments)
    }
}
