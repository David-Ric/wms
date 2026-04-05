package b4a.Wms;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.B4AClass;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.debug.*;

public class dbexplorersp extends B4AClass.ImplB4AClass implements BA.SubDelegator{
    private static java.util.HashMap<String, java.lang.reflect.Method> htSubs;
    private void innerInitialize(BA _ba) throws Exception {
        if (ba == null) {
            ba = new BA(_ba, this, htSubs, "b4a.Wms.dbexplorersp");
            if (htSubs == null) {
                ba.loadHtSubs(this.getClass());
                htSubs = ba.htSubs;
            }
            
        }
        if (BA.isShellModeRuntimeCheck(ba)) 
			   this.getClass().getMethod("_class_globals", b4a.Wms.dbexplorersp.class).invoke(this, new Object[] {null});
        else
            ba.raiseEvent2(null, true, "class_globals", false);
    }

 public anywheresoftware.b4a.keywords.Common __c = null;
public String _vsql = "";
public String _vtab = "";
public b4a.Wms.httpjob _job = null;
public String _str = "";
public String _vjsessionid = "";
public String _srvport = "";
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
public String  _atualizarops() throws Exception{
 //BA.debugLineNum = 107;BA.debugLine="Public Sub atualizarOps";
 //BA.debugLineNum = 109;BA.debugLine="vTab = \"tbOps\"";
_vtab = "tbOps";
 //BA.debugLineNum = 110;BA.debugLine="vSql = \" Select SEQ.IDIPROC \"";
_vsql = " Select SEQ.IDIPROC ";
 //BA.debugLineNum = 111;BA.debugLine="vSql = vSql & \" , PA.CODPRODPA \"";
_vsql = _vsql+" , PA.CODPRODPA ";
 //BA.debugLineNum = 112;BA.debugLine="vSql = vSql & \" , PRO.DESCRPROD As PRODUTO \"";
_vsql = _vsql+" , PRO.DESCRPROD As PRODUTO ";
 //BA.debugLineNum = 113;BA.debugLine="vSql = vSql & \" , PA.QTDPRODUZIR As QTD_APRODUZ \"";
_vsql = _vsql+" , PA.QTDPRODUZIR As QTD_APRODUZ ";
 //BA.debugLineNum = 114;BA.debugLine="vSql = vSql & \" , PA.NROLOTE \"";
_vsql = _vsql+" , PA.NROLOTE ";
 //BA.debugLineNum = 115;BA.debugLine="vSql = vSql & \" , ISNULL((Select SUM(QTDAPONTADA)";
_vsql = _vsql+" , ISNULL((Select SUM(QTDAPONTADA) from TPRAPA   ";
 //BA.debugLineNum = 116;BA.debugLine="vSql = vSql & \" WHERE NUAPO  IN (Select NUAPO fro";
_vsql = _vsql+" WHERE NUAPO  IN (Select NUAPO from TPRAPO  ";
 //BA.debugLineNum = 117;BA.debugLine="vSql = vSql & \" 						WHERE IDIATV  IN (Select ID";
_vsql = _vsql+" 						WHERE IDIATV  IN (Select IDIATV from TPRIATV WHERE IDIPROC  = SEQ.IDIPROC))),0) As QTD_PRODUZ ";
 //BA.debugLineNum = 118;BA.debugLine="vSql = vSql & \" , (Case when CONCLUIDO ='N' THEN";
_vsql = _vsql+" , (Case when CONCLUIDO ='N' THEN 'Não' else 'Sim' END)  AS CONCLUIDA  ";
 //BA.debugLineNum = 119;BA.debugLine="vSql = vSql & \" from AD_SEQPRO SEQ \"";
_vsql = _vsql+" from AD_SEQPRO SEQ ";
 //BA.debugLineNum = 120;BA.debugLine="vSql = vSql & \" join TPRIPA PA ON PA.IDIPROC = SE";
_vsql = _vsql+" join TPRIPA PA ON PA.IDIPROC = SEQ.IDIPROC ";
 //BA.debugLineNum = 121;BA.debugLine="vSql = vSql & \" join TGFPRO pro on pro.CODPROD =";
_vsql = _vsql+" join TGFPRO pro on pro.CODPROD = PA.CODPRODPA  ";
 //BA.debugLineNum = 122;BA.debugLine="vSql = vSql & \" where SEQ.DATA >='2022-07-07'  \"";
_vsql = _vsql+" where SEQ.DATA >='2022-07-07'  ";
 //BA.debugLineNum = 124;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 125;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(__c.Chr((int) (34)))+"serviceName"+BA.ObjectToString(__c.Chr((int) (34)))+":"+BA.ObjectToString(__c.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(__c.Chr((int) (34)))+","+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 126;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(__c.Chr((int) (34)))+"requestBody"+BA.ObjectToString(__c.Chr((int) (34)))+": {"+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 127;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(__c.Chr((int) (34)))+"sql"+BA.ObjectToString(__c.Chr((int) (34)))+": "+BA.ObjectToString(__c.Chr((int) (34)))+_vsql+BA.ObjectToString(__c.Chr((int) (34)))+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 128;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 129;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(__c.Chr((int) (13)));
 //BA.debugLineNum = 131;BA.debugLine="job.Initialize(vTab, Me)";
_job._initialize /*String*/ (ba,_vtab,this);
 //BA.debugLineNum = 132;BA.debugLine="job.PostString(Main.gSankhya.ServiceUrl(\"DbExplor";
_job._poststring /*String*/ (_main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",__c.False),_str);
 //BA.debugLineNum = 133;BA.debugLine="job.GetRequest.SetContentType(\"application/json\")";
_job._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json");
 //BA.debugLineNum = 134;BA.debugLine="job.GetRequest.SetHeader(\"Content-Type\", \"applica";
_job._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 135;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(job)";
_main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_job);
 //BA.debugLineNum = 137;BA.debugLine="End Sub";
return "";
}
public String  _class_globals() throws Exception{
 //BA.debugLineNum = 1;BA.debugLine="Sub Class_Globals";
 //BA.debugLineNum = 2;BA.debugLine="Public vSql As String";
_vsql = "";
 //BA.debugLineNum = 3;BA.debugLine="Public vTab As String";
_vtab = "";
 //BA.debugLineNum = 4;BA.debugLine="Dim job As HttpJob";
_job = new b4a.Wms.httpjob();
 //BA.debugLineNum = 5;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 7;BA.debugLine="Dim Vjsessionid As String";
_vjsessionid = "";
 //BA.debugLineNum = 8;BA.debugLine="Dim SrvPort As String";
_srvport = "";
 //BA.debugLineNum = 10;BA.debugLine="End Sub";
return "";
}
public String  _initialize(anywheresoftware.b4a.BA _ba) throws Exception{
innerInitialize(_ba);
 //BA.debugLineNum = 13;BA.debugLine="Public Sub Initialize";
 //BA.debugLineNum = 15;BA.debugLine="End Sub";
return "";
}
public String  _jobdone(b4a.Wms.httpjob _job2) throws Exception{
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.Map _jsessionid = null;
int _i = 0;
String _statusmessage = "";
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
 //BA.debugLineNum = 22;BA.debugLine="Sub JobDone(job2 As HttpJob)";
 //BA.debugLineNum = 24;BA.debugLine="If job2.Success = True Then";
if (_job2._success /*boolean*/ ==__c.True) { 
 //BA.debugLineNum = 26;BA.debugLine="Select job2.JobName";
switch (BA.switchObjectToInt(_job2._jobname /*String*/ ,"jobLogin","tbOps")) {
case 0: {
 //BA.debugLineNum = 30;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 31;BA.debugLine="JSON.Initialize(job2.GetString)";
_json.Initialize(_job2._getstring /*String*/ ());
 //BA.debugLineNum = 33;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 34;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 35;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 36;BA.debugLine="If status = 1 Then";
if ((_status).equals(BA.NumberToString(1))) { 
 //BA.debugLineNum = 37;BA.debugLine="Dim responseBody As Map = root.Get(\"responseB";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 38;BA.debugLine="Dim jsessionid As Map = responseBody.Get(\"jse";
_jsessionid = new anywheresoftware.b4a.objects.collections.Map();
_jsessionid = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_responsebody.Get((Object)("jsessionid"))));
 //BA.debugLineNum = 39;BA.debugLine="For i = 0 To jsessionid.Size -1";
{
final int step12 = 1;
final int limit12 = (int) (_jsessionid.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit12 ;_i = _i + step12 ) {
 //BA.debugLineNum = 40;BA.debugLine="Vjsessionid = jsessionid.GetValueAt(i)";
_vjsessionid = BA.ObjectToString(_jsessionid.GetValueAt(_i));
 //BA.debugLineNum = 41;BA.debugLine="atualizarOps";
_atualizarops();
 }
};
 }else {
 //BA.debugLineNum = 45;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 46;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 47;BA.debugLine="Log(statusMessage)";
__c.LogImpl("019595289",_statusmessage,0);
 };
 break; }
case 1: {
 //BA.debugLineNum = 53;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 54;BA.debugLine="JSON.Initialize(job2.GetString)";
_json.Initialize(_job2._getstring /*String*/ ());
 //BA.debugLineNum = 56;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 57;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 58;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 59;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 60;BA.debugLine="If status = 1 Then";
if ((_status).equals(BA.NumberToString(1))) { 
 //BA.debugLineNum = 61;BA.debugLine="Dim responseBody As Map = root.Get(\"responseB";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 62;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 64;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 67;BA.debugLine="For i = 0 To rows.Size -1";
{
final int step32 = 1;
final int limit32 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit32 ;_i = _i + step32 ) {
 //BA.debugLineNum = 68;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 69;BA.debugLine="Log(elementData.Get(0)) ' CODPROD";
__c.LogImpl("019595311",BA.ObjectToString(_elementdata.Get((int) (0))),0);
 //BA.debugLineNum = 70;BA.debugLine="Log(elementData.Get(1)) ' DESCRI";
__c.LogImpl("019595312",BA.ObjectToString(_elementdata.Get((int) (1))),0);
 }
};
 //BA.debugLineNum = 77;BA.debugLine="ProgressDialogHide()";
__c.ProgressDialogHide();
 //BA.debugLineNum = 79;BA.debugLine="ProgressDialogShow2(\"Atualizando Produtos. Ag";
__c.ProgressDialogShow2(getActivityBA(),BA.ObjectToCharSequence("Atualizando Produtos. Aguarde!!!"),__c.False);
 }else {
 //BA.debugLineNum = 83;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 84;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 85;BA.debugLine="ProgressDialogHide()";
__c.ProgressDialogHide();
 };
 break; }
}
;
 }else {
 //BA.debugLineNum = 92;BA.debugLine="ProgressDialogHide()";
__c.ProgressDialogHide();
 //BA.debugLineNum = 93;BA.debugLine="Log(\"Error: \" & job2.ErrorMessage)";
__c.LogImpl("019595335","Error: "+_job2._errormessage /*String*/ ,0);
 //BA.debugLineNum = 94;BA.debugLine="ToastMessageShow(\"Error: \" & job2.ErrorMessage,";
__c.ToastMessageShow(BA.ObjectToCharSequence("Error: "+_job2._errormessage /*String*/ ),__c.True);
 };
 //BA.debugLineNum = 97;BA.debugLine="End Sub";
return "";
}
public String  _login() throws Exception{
 //BA.debugLineNum = 17;BA.debugLine="Public Sub Login()";
 //BA.debugLineNum = 18;BA.debugLine="atualizarOps";
_atualizarops();
 //BA.debugLineNum = 20;BA.debugLine="End Sub";
return "";
}
public String  _logout() throws Exception{
 //BA.debugLineNum = 99;BA.debugLine="Public Sub Logout";
 //BA.debugLineNum = 101;BA.debugLine="Vjsessionid = \"\"";
_vjsessionid = "";
 //BA.debugLineNum = 103;BA.debugLine="End Sub";
return "";
}
public Object callSub(String sub, Object sender, Object[] args) throws Exception {
BA.senderHolder.set(sender);
if (BA.fastSubCompare(sub, "JOBDONE"))
	return _jobdone((b4a.Wms.httpjob) args[0]);
return BA.SubDelegator.SubNotFound;
}
}
