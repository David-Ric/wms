package b4a.Wms;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.B4AClass;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.debug.*;

public class funcao extends B4AClass.ImplB4AClass implements BA.SubDelegator{
    private static java.util.HashMap<String, java.lang.reflect.Method> htSubs;
    private void innerInitialize(BA _ba) throws Exception {
        if (ba == null) {
            ba = new BA(_ba, this, htSubs, "b4a.Wms.funcao");
            if (htSubs == null) {
                ba.loadHtSubs(this.getClass());
                htSubs = ba.htSubs;
            }
            
        }
        if (BA.isShellModeRuntimeCheck(ba)) 
			   this.getClass().getMethod("_class_globals", b4a.Wms.funcao.class).invoke(this, new Object[] {null});
        else
            ba.raiseEvent2(null, true, "class_globals", false);
    }

 public anywheresoftware.b4a.keywords.Common __c = null;
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modsepaitem _modsepaitem = null;
public b4a.Wms.modconferencia _modconferencia = null;
public b4a.Wms.modconfproduto _modconfproduto = null;
public b4a.Wms.modconfentrada _modconfentrada = null;
public b4a.Wms.modconfentrproduto _modconfentrproduto = null;
public b4a.Wms.modconfitem _modconfitem = null;
public b4a.Wms.modsepaproduto _modsepaproduto = null;
public b4a.Wms.modseparacao _modseparacao = null;
public b4a.Wms.httputils2service _httputils2service = null;
public String  _class_globals() throws Exception{
 //BA.debugLineNum = 1;BA.debugLine="Sub Class_Globals";
 //BA.debugLineNum = 3;BA.debugLine="End Sub";
return "";
}
public String  _decodebase64(String _str) throws Exception{
anywheresoftware.b4a.objects.StringUtils _su = null;
anywheresoftware.b4a.agraham.byteconverter.ByteConverter _bico = null;
byte[] _byt = null;
String _out = "";
 //BA.debugLineNum = 35;BA.debugLine="Sub decodeBase64(str As String) As String";
 //BA.debugLineNum = 36;BA.debugLine="Dim su As StringUtils";
_su = new anywheresoftware.b4a.objects.StringUtils();
 //BA.debugLineNum = 37;BA.debugLine="Dim bico As ByteConverter";
_bico = new anywheresoftware.b4a.agraham.byteconverter.ByteConverter();
 //BA.debugLineNum = 38;BA.debugLine="Dim byt() As Byte = su.DecodeBase64(str)";
_byt = _su.DecodeBase64(_str);
 //BA.debugLineNum = 39;BA.debugLine="Dim out As String = bico.StringFromBytes(byt,\"ISO";
_out = _bico.StringFromBytes(_byt,"ISO-8859-1");
 //BA.debugLineNum = 40;BA.debugLine="Return out";
if (true) return _out;
 //BA.debugLineNum = 41;BA.debugLine="End Sub";
return "";
}
public String  _encodebase64(String _str) throws Exception{
anywheresoftware.b4a.objects.StringUtils _su = null;
anywheresoftware.b4a.agraham.byteconverter.ByteConverter _bc = null;
byte[] _byt = null;
String _out = "";
 //BA.debugLineNum = 27;BA.debugLine="Sub encodeBase64(str As String) As String";
 //BA.debugLineNum = 28;BA.debugLine="Dim su As StringUtils";
_su = new anywheresoftware.b4a.objects.StringUtils();
 //BA.debugLineNum = 29;BA.debugLine="Dim bc As ByteConverter";
_bc = new anywheresoftware.b4a.agraham.byteconverter.ByteConverter();
 //BA.debugLineNum = 30;BA.debugLine="Dim byt() As Byte = bc.StringToBytes(str, \"UTF-8\"";
_byt = _bc.StringToBytes(_str,"UTF-8");
 //BA.debugLineNum = 31;BA.debugLine="Dim out As String = su.EncodeBase64(byt)";
_out = _su.EncodeBase64(_byt);
 //BA.debugLineNum = 32;BA.debugLine="Return out";
if (true) return _out;
 //BA.debugLineNum = 33;BA.debugLine="End Sub";
return "";
}
public String  _initialize(anywheresoftware.b4a.BA _ba) throws Exception{
innerInitialize(_ba);
 //BA.debugLineNum = 6;BA.debugLine="Public Sub Initialize";
 //BA.debugLineNum = 8;BA.debugLine="End Sub";
return "";
}
public String  _replicate(String _vchar,int _qtd) throws Exception{
String _totspace = "";
int _i = 0;
 //BA.debugLineNum = 19;BA.debugLine="Sub Replicate(vChar As String, Qtd As Int)";
 //BA.debugLineNum = 20;BA.debugLine="Private TotSpace As String";
_totspace = "";
 //BA.debugLineNum = 21;BA.debugLine="For i = 1 To Qtd";
{
final int step2 = 1;
final int limit2 = _qtd;
_i = (int) (1) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 22;BA.debugLine="TotSpace = TotSpace & vChar";
_totspace = _totspace+_vchar;
 }
};
 //BA.debugLineNum = 24;BA.debugLine="Return TotSpace";
if (true) return _totspace;
 //BA.debugLineNum = 25;BA.debugLine="End Sub";
return "";
}
public String  _space(int _length) throws Exception{
anywheresoftware.b4a.keywords.StringBuilderWrapper _sb = null;
int _i = 0;
 //BA.debugLineNum = 10;BA.debugLine="Sub Space(Length As Int) As String";
 //BA.debugLineNum = 11;BA.debugLine="Dim sb As StringBuilder";
_sb = new anywheresoftware.b4a.keywords.StringBuilderWrapper();
 //BA.debugLineNum = 12;BA.debugLine="sb.Initialize";
_sb.Initialize();
 //BA.debugLineNum = 13;BA.debugLine="For i = 1 To Length";
{
final int step3 = 1;
final int limit3 = _length;
_i = (int) (1) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 14;BA.debugLine="sb.Append(\" \")";
_sb.Append(" ");
 }
};
 //BA.debugLineNum = 16;BA.debugLine="Return sb.ToString";
if (true) return _sb.ToString();
 //BA.debugLineNum = 17;BA.debugLine="End Sub";
return "";
}
public Object callSub(String sub, Object sender, Object[] args) throws Exception {
BA.senderHolder.set(sender);
return BA.SubDelegator.SubNotFound;
}
}
