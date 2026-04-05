package b4a.Wms.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_actvexpedicao{

public static void LS_general(anywheresoftware.b4a.BA ba, android.view.View parent, anywheresoftware.b4a.keywords.LayoutValues lv, java.util.Map props,
java.util.Map<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) throws Exception {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
views.get("spn1").vw.setLeft((int)((0d / 100 * width)));
views.get("spn1").vw.setWidth((int)((35d / 100 * width) - ((0d / 100 * width))));
views.get("spn1").vw.setTop((int)((0d / 100 * height)));
views.get("spn1").vw.setHeight((int)((10d / 100 * height) - ((0d / 100 * height))));
views.get("hsv").vw.setLeft((int)((0d / 100 * width)));
views.get("hsv").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("hsv").vw.setTop((int)((10d / 100 * height)));
views.get("hsv").vw.setHeight((int)((100d / 100 * height) - ((10d / 100 * height))));
views.get("edt1").vw.setLeft((int)((35d / 100 * width)));
views.get("edt1").vw.setWidth((int)((85d / 100 * width) - ((35d / 100 * width))));
views.get("edt1").vw.setTop((int)((0d / 100 * height)));
views.get("edt1").vw.setHeight((int)((10d / 100 * height) - ((0d / 100 * height))));
views.get("btn1").vw.setLeft((int)((85d / 100 * width)));
views.get("btn1").vw.setWidth((int)((100d / 100 * width) - ((85d / 100 * width))));
//BA.debugLineNum = 21;BA.debugLine="btn1.SetTopAndBottom(0%y,10%y)"[actvexpedicao/General script]
views.get("btn1").vw.setTop((int)((0d / 100 * height)));
views.get("btn1").vw.setHeight((int)((10d / 100 * height) - ((0d / 100 * height))));

}
}