package b4a.Wms.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_actvsepaproduto{

public static void LS_general(anywheresoftware.b4a.BA ba, android.view.View parent, anywheresoftware.b4a.keywords.LayoutValues lv, java.util.Map props,
java.util.Map<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) throws Exception {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
views.get("painel1").vw.setLeft((int)((0d / 100 * width)));
views.get("painel1").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("painel1").vw.setTop((int)((0d / 100 * height)));
views.get("painel1").vw.setHeight((int)((100d / 100 * height) - ((0d / 100 * height))));
views.get("lblinfo").vw.setLeft((int)((3d / 100 * width)));
views.get("lblinfo").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
views.get("lblinfo").vw.setTop((int)((0d / 100 * height)));
views.get("lblinfo").vw.setHeight((int)((5d / 100 * height) - ((0d / 100 * height))));
views.get("lblproduto").vw.setLeft((int)((3d / 100 * width)));
views.get("lblproduto").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
views.get("lblproduto").vw.setTop((int)((5d / 100 * height)));
views.get("lblproduto").vw.setHeight((int)((10d / 100 * height) - ((5d / 100 * height))));
views.get("lbllote").vw.setLeft((int)((3d / 100 * width)));
views.get("lbllote").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
views.get("lbllote").vw.setTop((int)((10d / 100 * height)));
views.get("lbllote").vw.setHeight((int)((15d / 100 * height) - ((10d / 100 * height))));
views.get("lblqtd").vw.setLeft((int)((3d / 100 * width)));
views.get("lblqtd").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
views.get("lblqtd").vw.setTop((int)((15d / 100 * height)));
views.get("lblqtd").vw.setHeight((int)((20d / 100 * height) - ((15d / 100 * height))));
//BA.debugLineNum = 18;BA.debugLine="Label2.SetLeftAndRight(3%x,50%x)"[actvSepaProduto/General script]
views.get("label2").vw.setLeft((int)((3d / 100 * width)));
views.get("label2").vw.setWidth((int)((50d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 19;BA.debugLine="Label2.SetTopAndBottom(30%y,35%y)"[actvSepaProduto/General script]
views.get("label2").vw.setTop((int)((30d / 100 * height)));
views.get("label2").vw.setHeight((int)((35d / 100 * height) - ((30d / 100 * height))));
//BA.debugLineNum = 20;BA.debugLine="lblEndereco.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("lblendereco").vw.setLeft((int)((3d / 100 * width)));
views.get("lblendereco").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 21;BA.debugLine="lblEndereco.SetTopAndBottom(20%y,25%y)"[actvSepaProduto/General script]
views.get("lblendereco").vw.setTop((int)((20d / 100 * height)));
views.get("lblendereco").vw.setHeight((int)((25d / 100 * height) - ((20d / 100 * height))));
//BA.debugLineNum = 23;BA.debugLine="edtEndereco.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("edtendereco").vw.setLeft((int)((3d / 100 * width)));
views.get("edtendereco").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 24;BA.debugLine="edtEndereco.SetTopAndBottom(30%y,40%y)"[actvSepaProduto/General script]
views.get("edtendereco").vw.setTop((int)((30d / 100 * height)));
views.get("edtendereco").vw.setHeight((int)((40d / 100 * height) - ((30d / 100 * height))));
//BA.debugLineNum = 26;BA.debugLine="Label3.SetLeftAndRight(3%x,50%x)"[actvSepaProduto/General script]
views.get("label3").vw.setLeft((int)((3d / 100 * width)));
views.get("label3").vw.setWidth((int)((50d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 27;BA.debugLine="Label3.SetTopAndBottom(43%y,48%y)"[actvSepaProduto/General script]
views.get("label3").vw.setTop((int)((43d / 100 * height)));
views.get("label3").vw.setHeight((int)((48d / 100 * height) - ((43d / 100 * height))));
//BA.debugLineNum = 28;BA.debugLine="edtProduto.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("edtproduto").vw.setLeft((int)((3d / 100 * width)));
views.get("edtproduto").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 29;BA.debugLine="edtProduto.SetTopAndBottom(43%y,53%y)"[actvSepaProduto/General script]
views.get("edtproduto").vw.setTop((int)((43d / 100 * height)));
views.get("edtproduto").vw.setHeight((int)((53d / 100 * height) - ((43d / 100 * height))));
//BA.debugLineNum = 31;BA.debugLine="Label1.SetLeftAndRight(3%x,35%x)"[actvSepaProduto/General script]
views.get("label1").vw.setLeft((int)((3d / 100 * width)));
views.get("label1").vw.setWidth((int)((35d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 32;BA.debugLine="Label1.SetTopAndBottom(53%y,57%y)"[actvSepaProduto/General script]
views.get("label1").vw.setTop((int)((53d / 100 * height)));
views.get("label1").vw.setHeight((int)((57d / 100 * height) - ((53d / 100 * height))));
//BA.debugLineNum = 33;BA.debugLine="lblResult.SetLeftAndRight(35%x,97%x)"[actvSepaProduto/General script]
views.get("lblresult").vw.setLeft((int)((35d / 100 * width)));
views.get("lblresult").vw.setWidth((int)((97d / 100 * width) - ((35d / 100 * width))));
//BA.debugLineNum = 34;BA.debugLine="lblResult.SetTopAndBottom(53%y,57%y)"[actvSepaProduto/General script]
views.get("lblresult").vw.setTop((int)((53d / 100 * height)));
views.get("lblresult").vw.setHeight((int)((57d / 100 * height) - ((53d / 100 * height))));
//BA.debugLineNum = 36;BA.debugLine="btnContinuar.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("btncontinuar").vw.setLeft((int)((3d / 100 * width)));
views.get("btncontinuar").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 37;BA.debugLine="btnContinuar.SetTopAndBottom(60%y,70%y)"[actvSepaProduto/General script]
views.get("btncontinuar").vw.setTop((int)((60d / 100 * height)));
views.get("btncontinuar").vw.setHeight((int)((70d / 100 * height) - ((60d / 100 * height))));
//BA.debugLineNum = 39;BA.debugLine="btnEnviar.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("btnenviar").vw.setLeft((int)((3d / 100 * width)));
views.get("btnenviar").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 40;BA.debugLine="btnEnviar.SetTopAndBottom(71%y,81%y)"[actvSepaProduto/General script]
views.get("btnenviar").vw.setTop((int)((71d / 100 * height)));
views.get("btnenviar").vw.setHeight((int)((81d / 100 * height) - ((71d / 100 * height))));
//BA.debugLineNum = 42;BA.debugLine="btnCancelar.SetLeftAndRight(3%x,97%x)"[actvSepaProduto/General script]
views.get("btncancelar").vw.setLeft((int)((3d / 100 * width)));
views.get("btncancelar").vw.setWidth((int)((97d / 100 * width) - ((3d / 100 * width))));
//BA.debugLineNum = 43;BA.debugLine="btnCancelar.SetTopAndBottom(82%y,92%y)"[actvSepaProduto/General script]
views.get("btncancelar").vw.setTop((int)((82d / 100 * height)));
views.get("btncancelar").vw.setHeight((int)((92d / 100 * height) - ((82d / 100 * height))));

}
}