package b4a.Wms;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.B4AClass;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.debug.*;

public class sankhya extends B4AClass.ImplB4AClass implements BA.SubDelegator{
    private static java.util.HashMap<String, java.lang.reflect.Method> htSubs;
    private void innerInitialize(BA _ba) throws Exception {
        if (ba == null) {
            ba = new BA(_ba, this, htSubs, "b4a.Wms.sankhya");
            if (htSubs == null) {
                ba.loadHtSubs(this.getClass());
                htSubs = ba.htSubs;
            }
            
        }
        if (BA.isShellModeRuntimeCheck(ba)) 
			   this.getClass().getMethod("_class_globals", b4a.Wms.sankhya.class).invoke(this, new Object[] {null});
        else
            ba.raiseEvent2(null, true, "class_globals", false);
    }

 public anywheresoftware.b4a.keywords.Common __c = null;
public String _vsql = "";
public String _vtab = "";
public String _lastlogininfo = "";
public String _lastlogincreds = "";
public String _str = "";
public String _vjsessionid = "";
public String _srvport = "";
public String _vrot = "";
public Object _vobj = null;
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.StringUtils _stringutils1 = null;
public String _fixedxtoken = "";
public String _fixedclientid = "";
public String _fixedclientsecret = "";
public String _gatewaybaseurl = "";
public String _currbasehost = "";
public String _curraccesspin = "";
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
public String  _applyauthheaders(b4a.Wms.httpjob _job) throws Exception{
 //BA.debugLineNum = 277;BA.debugLine="Public Sub ApplyAuthHeaders(job As HttpJob)";
 //BA.debugLineNum = 278;BA.debugLine="job.GetRequest.SetHeader(\"Authorization\", Main.Sa";
_job._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Authorization",_main._sankhyatokentype /*String*/ +" "+_main._sankhyaaccesstoken /*String*/ );
 //BA.debugLineNum = 279;BA.debugLine="job.GetRequest.SetHeader(\"X-Token\", Main.SankhyaX";
_job._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("X-Token",_main._sankhyaxtoken /*String*/ );
 //BA.debugLineNum = 280;BA.debugLine="End Sub";
return "";
}
public String  _class_globals() throws Exception{
 //BA.debugLineNum = 1;BA.debugLine="Sub Class_Globals";
 //BA.debugLineNum = 2;BA.debugLine="Public vSql As String";
_vsql = "";
 //BA.debugLineNum = 3;BA.debugLine="Public vTab As String";
_vtab = "";
 //BA.debugLineNum = 4;BA.debugLine="Public LastLoginInfo As String";
_lastlogininfo = "";
 //BA.debugLineNum = 5;BA.debugLine="Public LastLoginCreds As String";
_lastlogincreds = "";
 //BA.debugLineNum = 6;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 7;BA.debugLine="Dim Vjsessionid As String";
_vjsessionid = "";
 //BA.debugLineNum = 8;BA.debugLine="Dim SrvPort As String";
_srvport = "";
 //BA.debugLineNum = 9;BA.debugLine="Dim vRot As String";
_vrot = "";
 //BA.debugLineNum = 10;BA.debugLine="Dim vObj As Object";
_vobj = new Object();
 //BA.debugLineNum = 11;BA.debugLine="Dim fun As funcao";
_fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 12;BA.debugLine="Dim StringUtils1 As StringUtils";
_stringutils1 = new anywheresoftware.b4a.objects.StringUtils();
 //BA.debugLineNum = 13;BA.debugLine="Private Const FixedXToken As String = \"\"";
_fixedxtoken = "";
 //BA.debugLineNum = 14;BA.debugLine="Private Const FixedClientId As String = \"\"";
_fixedclientid = "";
 //BA.debugLineNum = 15;BA.debugLine="Private Const FixedClientSecret As String = \"\"";
_fixedclientsecret = "";
 //BA.debugLineNum = 16;BA.debugLine="Private Const GatewayBaseUrl As String = \"https:/";
_gatewaybaseurl = "https://api.sankhya.com.br/gateway/v1";
 //BA.debugLineNum = 17;BA.debugLine="Dim CurrBaseHost As String";
_currbasehost = "";
 //BA.debugLineNum = 18;BA.debugLine="Dim CurrAccessPin As String";
_curraccesspin = "";
 //BA.debugLineNum = 19;BA.debugLine="End Sub";
return "";
}
public anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _ensureaccesstoken() throws Exception{
ResumableSub_EnsureAccessToken rsub = new ResumableSub_EnsureAccessToken(this);
rsub.resume(ba, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_EnsureAccessToken extends BA.ResumableSub {
public ResumableSub_EnsureAccessToken(b4a.Wms.sankhya parent) {
this.parent = parent;
}
b4a.Wms.sankhya parent;
long _msleft = 0L;
String _body = "";
b4a.Wms.httpjob _j = null;
String _rawresp = "";
String _resp1line = "";
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
long _expiresin = 0L;
Object _ex = null;
String _s = "";
String _s2 = "";

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
{
parent.__c.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 179;BA.debugLine="LoadAuthConfigIfEmpty";
parent._loadauthconfigifempty();
 //BA.debugLineNum = 180;BA.debugLine="If Main.SankhyaAccessToken <> \"\" And DateTime.Now";
if (true) break;

case 1:
//if
this.state = 4;
if ((parent._main._sankhyaaccesstoken /*String*/ ).equals("") == false && parent.__c.DateTime.getNow()<(parent._main._sankhyatokenexpiresat /*long*/ -60000)) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 181;BA.debugLine="Dim msLeft As Long = Main.SankhyaTokenExpiresAt";
_msleft = (long) (parent._main._sankhyatokenexpiresat /*long*/ -parent.__c.DateTime.getNow());
 //BA.debugLineNum = 182;BA.debugLine="LastLoginInfo = \"status=1; token_ok; ms_left=\" &";
parent._lastlogininfo = "status=1; token_ok; ms_left="+BA.NumberToString(_msleft);
 //BA.debugLineNum = 183;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=*";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 184;BA.debugLine="Return True";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.True));return;};
 if (true) break;
;
 //BA.debugLineNum = 187;BA.debugLine="If Main.SankhyaXToken.Trim = \"\" Or Main.SankhyaCl";

case 4:
//if
this.state = 7;
if ((parent._main._sankhyaxtoken /*String*/ .trim()).equals("") || (parent._main._sankhyaclientid /*String*/ .trim()).equals("") || (parent._main._sankhyaclientsecret /*String*/ .trim()).equals("")) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 188;BA.debugLine="Main.SankhyaAccessToken = \"\"";
parent._main._sankhyaaccesstoken /*String*/  = "";
 //BA.debugLineNum = 189;BA.debugLine="Main.SankhyaTokenType = \"\"";
parent._main._sankhyatokentype /*String*/  = "";
 //BA.debugLineNum = 190;BA.debugLine="Main.SankhyaTokenExpiresAt = 0";
parent._main._sankhyatokenexpiresat /*long*/  = (long) (0);
 //BA.debugLineNum = 191;BA.debugLine="LastLoginInfo = \"status=0; credenciais_vazias\"";
parent._lastlogininfo = "status=0; credenciais_vazias";
 //BA.debugLineNum = 192;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=*";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 193;BA.debugLine="Return False";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.False));return;};
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 196;BA.debugLine="Dim body As String";
_body = "";
 //BA.debugLineNum = 197;BA.debugLine="body = \"client_id=\" & UrlEncode(Main.SankhyaClien";
_body = "client_id="+parent._urlencode(parent._main._sankhyaclientid /*String*/ )+"&client_secret="+parent._urlencode(parent._main._sankhyaclientsecret /*String*/ )+"&grant_type=client_credentials";
 //BA.debugLineNum = 199;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 200;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (ba,"",parent);
 //BA.debugLineNum = 201;BA.debugLine="j.PostString(GetBaseHost & \"/authenticate\", body)";
_j._poststring /*String*/ (parent._getbasehost()+"/authenticate",_body);
 //BA.debugLineNum = 202;BA.debugLine="j.GetRequest.SetContentType(\"application/x-www-fo";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/x-www-form-urlencoded");
 //BA.debugLineNum = 203;BA.debugLine="j.GetRequest.SetHeader(\"Content-Type\", \"applicati";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/x-www-form-urlencoded");
 //BA.debugLineNum = 204;BA.debugLine="j.GetRequest.SetHeader(\"X-Token\", Main.SankhyaXTo";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("X-Token",parent._main._sankhyaxtoken /*String*/ );
 //BA.debugLineNum = 206;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
parent.__c.WaitFor("jobdone", ba, this, (Object)(_j));
this.state = 50;
return;
case 50:
//C
this.state = 8;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 208;BA.debugLine="Dim rawResp As String = \"\"";
_rawresp = "";
 //BA.debugLineNum = 209;BA.debugLine="Try";
if (true) break;

case 8:
//try
this.state = 13;
this.catchState = 12;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 13;
this.catchState = 12;
 //BA.debugLineNum = 210;BA.debugLine="rawResp = j.GetString";
_rawresp = _j._getstring /*String*/ ();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 214;BA.debugLine="Dim resp1Line As String = rawResp.Replace(CRLF, \"";
_resp1line = _rawresp.replace(parent.__c.CRLF," ").replace(BA.ObjectToString(parent.__c.Chr((int) (10)))," ").replace(BA.ObjectToString(parent.__c.Chr((int) (13)))," ");
 //BA.debugLineNum = 215;BA.debugLine="If resp1Line.Length > 800 Then resp1Line = resp1L";
if (true) break;

case 14:
//if
this.state = 19;
if (_resp1line.length()>800) { 
this.state = 16;
;}if (true) break;

case 16:
//C
this.state = 19;
_resp1line = _resp1line.substring((int) (0),(int) (800))+"...";
if (true) break;

case 19:
//C
this.state = 20;
;
 //BA.debugLineNum = 217;BA.debugLine="If j.Success = False Then";
if (true) break;

case 20:
//if
this.state = 23;
if (_j._success /*boolean*/ ==parent.__c.False) { 
this.state = 22;
}if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 218;BA.debugLine="Main.SankhyaAccessToken = \"\"";
parent._main._sankhyaaccesstoken /*String*/  = "";
 //BA.debugLineNum = 219;BA.debugLine="Main.SankhyaTokenType = \"\"";
parent._main._sankhyatokentype /*String*/  = "";
 //BA.debugLineNum = 220;BA.debugLine="Main.SankhyaTokenExpiresAt = 0";
parent._main._sankhyatokenexpiresat /*long*/  = (long) (0);
 //BA.debugLineNum = 221;BA.debugLine="LastLoginInfo = \"status=0; erro_http=\" & j.Error";
parent._lastlogininfo = "status=0; erro_http="+_j._errormessage /*String*/ +"; resp="+_resp1line;
 //BA.debugLineNum = 222;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=*";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 223;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 224;BA.debugLine="Return False";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.False));return;};
 if (true) break;

case 23:
//C
this.state = 24;
;
 //BA.debugLineNum = 227;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 228;BA.debugLine="Try";
if (true) break;

case 24:
//try
this.state = 29;
this.catchState = 28;
this.state = 26;
if (true) break;

case 26:
//C
this.state = 29;
this.catchState = 28;
 //BA.debugLineNum = 229;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 230;BA.debugLine="JSON.Initialize(rawResp)";
_json.Initialize(_rawresp);
 //BA.debugLineNum = 231;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 if (true) break;

case 28:
//C
this.state = 29;
this.catchState = 0;
 //BA.debugLineNum = 233;BA.debugLine="Main.SankhyaAccessToken = \"\"";
parent._main._sankhyaaccesstoken /*String*/  = "";
 //BA.debugLineNum = 234;BA.debugLine="Main.SankhyaTokenType = \"\"";
parent._main._sankhyatokentype /*String*/  = "";
 //BA.debugLineNum = 235;BA.debugLine="Main.SankhyaTokenExpiresAt = 0";
parent._main._sankhyatokenexpiresat /*long*/  = (long) (0);
 //BA.debugLineNum = 236;BA.debugLine="LastLoginInfo = \"status=0; json_invalido; resp=\"";
parent._lastlogininfo = "status=0; json_invalido; resp="+_resp1line;
 //BA.debugLineNum = 237;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=*";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 238;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 239;BA.debugLine="Return False";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.False));return;};
 if (true) break;
if (true) break;

case 29:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 241;BA.debugLine="Main.SankhyaAccessToken = root.Get(\"access_token\"";
parent._main._sankhyaaccesstoken /*String*/  = BA.ObjectToString(_root.Get((Object)("access_token")));
 //BA.debugLineNum = 242;BA.debugLine="If Main.SankhyaAccessToken = \"\" Then";
if (true) break;

case 30:
//if
this.state = 33;
if ((parent._main._sankhyaaccesstoken /*String*/ ).equals("")) { 
this.state = 32;
}if (true) break;

case 32:
//C
this.state = 33;
 //BA.debugLineNum = 243;BA.debugLine="Main.SankhyaTokenType = \"\"";
parent._main._sankhyatokentype /*String*/  = "";
 //BA.debugLineNum = 244;BA.debugLine="Main.SankhyaTokenExpiresAt = 0";
parent._main._sankhyatokenexpiresat /*long*/  = (long) (0);
 //BA.debugLineNum = 245;BA.debugLine="LastLoginInfo = \"status=0; sem_access_token; res";
parent._lastlogininfo = "status=0; sem_access_token; resp="+_resp1line;
 //BA.debugLineNum = 246;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=*";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 247;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 248;BA.debugLine="Return False";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.False));return;};
 if (true) break;

case 33:
//C
this.state = 34;
;
 //BA.debugLineNum = 250;BA.debugLine="Main.SankhyaTokenType = root.GetDefault(\"token_ty";
parent._main._sankhyatokentype /*String*/  = BA.ObjectToString(_root.GetDefault((Object)("token_type"),(Object)("Bearer")));
 //BA.debugLineNum = 251;BA.debugLine="Dim expiresIn As Long = 900";
_expiresin = (long) (900);
 //BA.debugLineNum = 252;BA.debugLine="Try";
if (true) break;

case 34:
//try
this.state = 49;
this.catchState = 48;
this.state = 36;
if (true) break;

case 36:
//C
this.state = 37;
this.catchState = 48;
 //BA.debugLineNum = 253;BA.debugLine="Dim ex As Object = root.Get(\"expires_in\")";
_ex = _root.Get((Object)("expires_in"));
 //BA.debugLineNum = 254;BA.debugLine="If ex <> Null Then";
if (true) break;

case 37:
//if
this.state = 46;
if (_ex!= null) { 
this.state = 39;
}if (true) break;

case 39:
//C
this.state = 40;
 //BA.debugLineNum = 255;BA.debugLine="Dim s As String = ex";
_s = BA.ObjectToString(_ex);
 //BA.debugLineNum = 256;BA.debugLine="Dim s2 As String = Regex.Replace(\"[^\\d]\", s, \"\"";
_s2 = parent.__c.Regex.Replace("[^\\d]",_s,"");
 //BA.debugLineNum = 257;BA.debugLine="If s2 <> \"\" Then expiresIn = s2";
if (true) break;

case 40:
//if
this.state = 45;
if ((_s2).equals("") == false) { 
this.state = 42;
;}if (true) break;

case 42:
//C
this.state = 45;
_expiresin = (long)(Double.parseDouble(_s2));
if (true) break;

case 45:
//C
this.state = 46;
;
 if (true) break;

case 46:
//C
this.state = 49;
;
 if (true) break;

case 48:
//C
this.state = 49;
this.catchState = 0;
 if (true) break;
if (true) break;

case 49:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 261;BA.debugLine="Main.SankhyaTokenExpiresAt = DateTime.Now + (expi";
parent._main._sankhyatokenexpiresat /*long*/  = (long) (parent.__c.DateTime.getNow()+(_expiresin*1000));
 //BA.debugLineNum = 262;BA.debugLine="LastLoginInfo = \"status=1; token_ok; token_type=\"";
parent._lastlogininfo = "status=1; token_ok; token_type="+parent._main._sankhyatokentype /*String*/ +"; expires_in="+BA.NumberToString(_expiresin);
 //BA.debugLineNum = 263;BA.debugLine="LastLoginCreds = \"client_id=***; client_secret=**";
parent._lastlogincreds = "client_id=***; client_secret=***; x_token=***";
 //BA.debugLineNum = 264;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 265;BA.debugLine="Return True";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent.__c.True));return;};
 //BA.debugLineNum = 266;BA.debugLine="End Sub";
if (true) break;
}} 
       catch (Exception e0) {
			
if (catchState == 0)
    throw e0;
else {
    state = catchState;
ba.setLastException(e0);}
            }
        }
    }
}
public void  _jobdone(b4a.Wms.httpjob _j) throws Exception{
}
public String  _getbasehost() throws Exception{
String _b = "";
 //BA.debugLineNum = 307;BA.debugLine="Private Sub GetBaseHost As String";
 //BA.debugLineNum = 308;BA.debugLine="Dim b As String = CurrBaseHost";
_b = _currbasehost;
 //BA.debugLineNum = 309;BA.debugLine="If b = \"\" Then b = \"https://api.sankhya.com.br\"";
if ((_b).equals("")) { 
_b = "https://api.sankhya.com.br";};
 //BA.debugLineNum = 310;BA.debugLine="Return NormalizeBaseHost(b)";
if (true) return _normalizebasehost(_b);
 //BA.debugLineNum = 311;BA.debugLine="End Sub";
return "";
}
public String  _getconfigaccesspin() throws Exception{
 //BA.debugLineNum = 299;BA.debugLine="Public Sub GetConfigAccessPin As String";
 //BA.debugLineNum = 300;BA.debugLine="LoadAuthConfigIfEmpty";
_loadauthconfigifempty();
 //BA.debugLineNum = 301;BA.debugLine="If CurrAccessPin = \"\" Then";
if ((_curraccesspin).equals("")) { 
 //BA.debugLineNum = 302;BA.debugLine="Return \"\"";
if (true) return "";
 };
 //BA.debugLineNum = 304;BA.debugLine="Return CurrAccessPin";
if (true) return _curraccesspin;
 //BA.debugLineNum = 305;BA.debugLine="End Sub";
return "";
}
public void  _getsessionactv(String _nome,String _interno,String _actv) throws Exception{
ResumableSub_getSessionActv rsub = new ResumableSub_getSessionActv(this,_nome,_interno,_actv);
rsub.resume(ba, null);
}
public static class ResumableSub_getSessionActv extends BA.ResumableSub {
public ResumableSub_getSessionActv(b4a.Wms.sankhya parent,String _nome,String _interno,String _actv) {
this.parent = parent;
this._nome = _nome;
this._interno = _interno;
this._actv = _actv;
}
b4a.Wms.sankhya parent;
String _nome;
String _interno;
String _actv;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 359;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 8;
return;
case 8:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 360;BA.debugLine="ProgressDialogHide()";
parent.__c.ProgressDialogHide();
 //BA.debugLineNum = 361;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==parent.__c.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 362;BA.debugLine="ToastMessageShow(\"Erro autenticação Sankhya\", Tr";
parent.__c.ToastMessageShow(BA.ObjectToCharSequence("Erro autenticação Sankhya"),parent.__c.True);
 //BA.debugLineNum = 363;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 365;BA.debugLine="If actv.Length() > 0 Then";

case 4:
//if
this.state = 7;
if (_actv.length()>0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 366;BA.debugLine="StartActivity(actv)";
parent.__c.StartActivity(ba,(Object)(_actv));
 if (true) break;

case 7:
//C
this.state = -1;
;
 //BA.debugLineNum = 368;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public void  _complete(boolean _ok) throws Exception{
}
public void  _getsessioncall(String _nome,String _interno,String _obj,String _rot) throws Exception{
ResumableSub_getSessionCall rsub = new ResumableSub_getSessionCall(this,_nome,_interno,_obj,_rot);
rsub.resume(ba, null);
}
public static class ResumableSub_getSessionCall extends BA.ResumableSub {
public ResumableSub_getSessionCall(b4a.Wms.sankhya parent,String _nome,String _interno,String _obj,String _rot) {
this.parent = parent;
this._nome = _nome;
this._interno = _interno;
this._obj = _obj;
this._rot = _rot;
}
b4a.Wms.sankhya parent;
String _nome;
String _interno;
String _obj;
String _rot;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 371;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 5;
return;
case 5:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 372;BA.debugLine="ProgressDialogHide()";
parent.__c.ProgressDialogHide();
 //BA.debugLineNum = 373;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==parent.__c.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 374;BA.debugLine="ToastMessageShow(\"Erro autenticação Sankhya\", Tr";
parent.__c.ToastMessageShow(BA.ObjectToCharSequence("Erro autenticação Sankhya"),parent.__c.True);
 //BA.debugLineNum = 375;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = -1;
;
 //BA.debugLineNum = 377;BA.debugLine="CallSub(Obj, Rot)";
parent.__c.CallSubNew(ba,(Object)(_obj),_rot);
 //BA.debugLineNum = 380;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public String  _initialize(anywheresoftware.b4a.BA _ba) throws Exception{
innerInitialize(_ba);
 //BA.debugLineNum = 324;BA.debugLine="Public Sub Initialize()";
 //BA.debugLineNum = 325;BA.debugLine="fun.Initialize";
_fun._initialize /*String*/ (ba);
 //BA.debugLineNum = 326;BA.debugLine="End Sub";
return "";
}
public String  _loadauthconfigifempty() throws Exception{
String _inifile = "";
String _template = "";
String _basemode = "";
String _xprod = "";
String _idprod = "";
String _secprod = "";
String _xhomo = "";
String _idhomo = "";
String _sechomo = "";
String _raw = "";
String[] _lines = null;
String _ln = "";
String _l = "";
int _p = 0;
String _k = "";
String _v = "";
String _rawassets = "";
String _x2 = "";
String _id2 = "";
String _sec2 = "";
String _xh2 = "";
String _idh2 = "";
String _sech2 = "";
String _base2 = "";
String _mode2 = "";
String _pin2 = "";
String[] _lines2 = null;
String _ln2 = "";
String _l2 = "";
int _p2 = 0;
String _k2 = "";
String _v2 = "";
boolean _okprod = false;
boolean _okhomo = false;
 //BA.debugLineNum = 35;BA.debugLine="Private Sub LoadAuthConfigIfEmpty";
 //BA.debugLineNum = 36;BA.debugLine="If Main.SankhyaXToken <> \"\" And Main.SankhyaClien";
if ((_main._sankhyaxtoken /*String*/ ).equals("") == false && (_main._sankhyaclientid /*String*/ ).equals("") == false && (_main._sankhyaclientsecret /*String*/ ).equals("") == false) { 
if (true) return "";};
 //BA.debugLineNum = 37;BA.debugLine="If FixedXToken <> \"\" And FixedClientId <> \"\" And";
if ((_fixedxtoken).equals("") == false && (_fixedclientid).equals("") == false && (_fixedclientsecret).equals("") == false) { 
 //BA.debugLineNum = 38;BA.debugLine="Main.SankhyaXToken = FixedXToken";
_main._sankhyaxtoken /*String*/  = _fixedxtoken;
 //BA.debugLineNum = 39;BA.debugLine="Main.SankhyaClientId = FixedClientId";
_main._sankhyaclientid /*String*/  = _fixedclientid;
 //BA.debugLineNum = 40;BA.debugLine="Main.SankhyaClientSecret = FixedClientSecret";
_main._sankhyaclientsecret /*String*/  = _fixedclientsecret;
 //BA.debugLineNum = 41;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 44;BA.debugLine="Try";
try { //BA.debugLineNum = 45;BA.debugLine="Dim iniFile As String = \"conexao.ini\"";
_inifile = "conexao.ini";
 //BA.debugLineNum = 46;BA.debugLine="If File.Exists(File.DirInternal, iniFile) = Fals";
if (__c.File.Exists(__c.File.getDirInternal(),_inifile)==__c.False) { 
 //BA.debugLineNum = 47;BA.debugLine="If File.Exists(File.DirAssets, iniFile) Then";
if (__c.File.Exists(__c.File.getDirAssets(),_inifile)) { 
 //BA.debugLineNum = 48;BA.debugLine="File.Copy(File.DirAssets, iniFile, File.DirInt";
__c.File.Copy(__c.File.getDirAssets(),_inifile,__c.File.getDirInternal(),_inifile);
 }else {
 //BA.debugLineNum = 50;BA.debugLine="Dim template As String = _ 					\"APIBASEURL=ht";
_template = "APIBASEURL=https://api.sankhya.com.br"+__c.CRLF+"XTOKEN="+__c.CRLF+"CLIENTID="+__c.CRLF+"CLIENTSECRET="+__c.CRLF+"XTOKENHOMO="+__c.CRLF+"CLIENTIDHOMO="+__c.CRLF+"CLIENTSECRETHOMO="+__c.CRLF+"BASE=1"+__c.CRLF+"ACESS_CONFIG="+__c.CRLF;
 //BA.debugLineNum = 60;BA.debugLine="File.WriteString(File.DirInternal, iniFile, te";
__c.File.WriteString(__c.File.getDirInternal(),_inifile,_template);
 };
 };
 //BA.debugLineNum = 63;BA.debugLine="If File.Exists(File.DirInternal, iniFile) Then";
if (__c.File.Exists(__c.File.getDirInternal(),_inifile)) { 
 //BA.debugLineNum = 64;BA.debugLine="Dim baseMode As String = \"1\"";
_basemode = "1";
 //BA.debugLineNum = 65;BA.debugLine="Dim xProd As String = \"\"";
_xprod = "";
 //BA.debugLineNum = 66;BA.debugLine="Dim idProd As String = \"\"";
_idprod = "";
 //BA.debugLineNum = 67;BA.debugLine="Dim secProd As String = \"\"";
_secprod = "";
 //BA.debugLineNum = 68;BA.debugLine="Dim xHomo As String = \"\"";
_xhomo = "";
 //BA.debugLineNum = 69;BA.debugLine="Dim idHomo As String = \"\"";
_idhomo = "";
 //BA.debugLineNum = 70;BA.debugLine="Dim secHomo As String = \"\"";
_sechomo = "";
 //BA.debugLineNum = 71;BA.debugLine="Dim raw As String = File.ReadString(File.DirInt";
_raw = __c.File.ReadString(__c.File.getDirInternal(),_inifile);
 //BA.debugLineNum = 72;BA.debugLine="Dim lines() As String = Regex.Split(\"[\\r\\n]+\",";
_lines = __c.Regex.Split("[\\r\\n]+",_raw);
 //BA.debugLineNum = 73;BA.debugLine="For Each ln As String In lines";
{
final String[] group28 = _lines;
final int groupLen28 = group28.length
;int index28 = 0;
;
for (; index28 < groupLen28;index28++){
_ln = group28[index28];
 //BA.debugLineNum = 74;BA.debugLine="Dim l As String = ln.Trim";
_l = _ln.trim();
 //BA.debugLineNum = 75;BA.debugLine="If l.Length = 0 Then Continue";
if (_l.length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 76;BA.debugLine="If l.StartsWith(\"#\") Or l.StartsWith(\";\") Then";
if (_l.startsWith("#") || _l.startsWith(";")) { 
if (true) continue;};
 //BA.debugLineNum = 77;BA.debugLine="Dim p As Int = l.IndexOf(\"=\")";
_p = _l.indexOf("=");
 //BA.debugLineNum = 78;BA.debugLine="If p <= 0 Then Continue";
if (_p<=0) { 
if (true) continue;};
 //BA.debugLineNum = 79;BA.debugLine="Dim k As String = l.SubString2(0, p).Trim.ToUp";
_k = _l.substring((int) (0),_p).trim().toUpperCase();
 //BA.debugLineNum = 80;BA.debugLine="Dim v As String = l.SubString(p + 1).Trim";
_v = _l.substring((int) (_p+1)).trim();
 //BA.debugLineNum = 81;BA.debugLine="v = v.Replace(\"\\:\", \":\").Replace(\"\\=\", \"=\")";
_v = _v.replace("\\:",":").replace("\\=","=");
 //BA.debugLineNum = 82;BA.debugLine="Select k";
switch (BA.switchObjectToInt(_k,"APIBASEURL","BASE","XTOKEN","CLIENTID","CLIENTSECRET","XTOKENHOMO","CLIENTIDHOMO","CLIENTSECRETHOMO","ACESS_CONFIG")) {
case 0: {
 //BA.debugLineNum = 84;BA.debugLine="CurrBaseHost = v";
_currbasehost = _v;
 break; }
case 1: {
 //BA.debugLineNum = 86;BA.debugLine="baseMode = v";
_basemode = _v;
 break; }
case 2: {
 //BA.debugLineNum = 88;BA.debugLine="xProd = v";
_xprod = _v;
 break; }
case 3: {
 //BA.debugLineNum = 90;BA.debugLine="idProd = v";
_idprod = _v;
 break; }
case 4: {
 //BA.debugLineNum = 92;BA.debugLine="secProd = v";
_secprod = _v;
 break; }
case 5: {
 //BA.debugLineNum = 94;BA.debugLine="xHomo = v";
_xhomo = _v;
 break; }
case 6: {
 //BA.debugLineNum = 96;BA.debugLine="idHomo = v";
_idhomo = _v;
 break; }
case 7: {
 //BA.debugLineNum = 98;BA.debugLine="secHomo = v";
_sechomo = _v;
 break; }
case 8: {
 //BA.debugLineNum = 100;BA.debugLine="CurrAccessPin = v";
_curraccesspin = _v;
 break; }
}
;
 }
};
 //BA.debugLineNum = 104;BA.debugLine="If baseMode.Trim = \"2\" And xHomo <> \"\" And idHo";
if ((_basemode.trim()).equals("2") && (_xhomo).equals("") == false && (_idhomo).equals("") == false && (_sechomo).equals("") == false) { 
 //BA.debugLineNum = 105;BA.debugLine="Main.SankhyaXToken = xHomo";
_main._sankhyaxtoken /*String*/  = _xhomo;
 //BA.debugLineNum = 106;BA.debugLine="Main.SankhyaClientId = idHomo";
_main._sankhyaclientid /*String*/  = _idhomo;
 //BA.debugLineNum = 107;BA.debugLine="Main.SankhyaClientSecret = secHomo";
_main._sankhyaclientsecret /*String*/  = _sechomo;
 }else {
 //BA.debugLineNum = 109;BA.debugLine="Main.SankhyaXToken = xProd";
_main._sankhyaxtoken /*String*/  = _xprod;
 //BA.debugLineNum = 110;BA.debugLine="Main.SankhyaClientId = idProd";
_main._sankhyaclientid /*String*/  = _idprod;
 //BA.debugLineNum = 111;BA.debugLine="Main.SankhyaClientSecret = secProd";
_main._sankhyaclientsecret /*String*/  = _secprod;
 };
 //BA.debugLineNum = 114;BA.debugLine="If (Main.SankhyaXToken = \"\" Or Main.SankhyaClie";
if (((_main._sankhyaxtoken /*String*/ ).equals("") || (_main._sankhyaclientid /*String*/ ).equals("") || (_main._sankhyaclientsecret /*String*/ ).equals("")) && __c.File.Exists(__c.File.getDirAssets(),_inifile)) { 
 //BA.debugLineNum = 115;BA.debugLine="Dim rawAssets As String = File.ReadString(File";
_rawassets = __c.File.ReadString(__c.File.getDirAssets(),_inifile);
 //BA.debugLineNum = 116;BA.debugLine="Dim x2 As String = \"\"";
_x2 = "";
 //BA.debugLineNum = 117;BA.debugLine="Dim id2 As String = \"\"";
_id2 = "";
 //BA.debugLineNum = 118;BA.debugLine="Dim sec2 As String = \"\"";
_sec2 = "";
 //BA.debugLineNum = 119;BA.debugLine="Dim xH2 As String = \"\"";
_xh2 = "";
 //BA.debugLineNum = 120;BA.debugLine="Dim idH2 As String = \"\"";
_idh2 = "";
 //BA.debugLineNum = 121;BA.debugLine="Dim secH2 As String = \"\"";
_sech2 = "";
 //BA.debugLineNum = 122;BA.debugLine="Dim base2 As String = \"\"";
_base2 = "";
 //BA.debugLineNum = 123;BA.debugLine="Dim mode2 As String = \"1\"";
_mode2 = "1";
 //BA.debugLineNum = 124;BA.debugLine="Dim pin2 As String = \"\"";
_pin2 = "";
 //BA.debugLineNum = 125;BA.debugLine="Dim lines2() As String = Regex.Split(\"[\\r\\n]+\"";
_lines2 = __c.Regex.Split("[\\r\\n]+",_rawassets);
 //BA.debugLineNum = 126;BA.debugLine="For Each ln2 As String In lines2";
{
final String[] group79 = _lines2;
final int groupLen79 = group79.length
;int index79 = 0;
;
for (; index79 < groupLen79;index79++){
_ln2 = group79[index79];
 //BA.debugLineNum = 127;BA.debugLine="Dim l2 As String = ln2.Trim";
_l2 = _ln2.trim();
 //BA.debugLineNum = 128;BA.debugLine="If l2.Length = 0 Then Continue";
if (_l2.length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 129;BA.debugLine="If l2.StartsWith(\"#\") Or l2.StartsWith(\";\") T";
if (_l2.startsWith("#") || _l2.startsWith(";")) { 
if (true) continue;};
 //BA.debugLineNum = 130;BA.debugLine="Dim p2 As Int = l2.IndexOf(\"=\")";
_p2 = _l2.indexOf("=");
 //BA.debugLineNum = 131;BA.debugLine="If p2 <= 0 Then Continue";
if (_p2<=0) { 
if (true) continue;};
 //BA.debugLineNum = 132;BA.debugLine="Dim k2 As String = l2.SubString2(0, p2).Trim.";
_k2 = _l2.substring((int) (0),_p2).trim().toUpperCase();
 //BA.debugLineNum = 133;BA.debugLine="Dim v2 As String = l2.SubString(p2 + 1).Trim";
_v2 = _l2.substring((int) (_p2+1)).trim();
 //BA.debugLineNum = 134;BA.debugLine="v2 = v2.Replace(\"\\:\", \":\").Replace(\"\\=\", \"=\")";
_v2 = _v2.replace("\\:",":").replace("\\=","=");
 //BA.debugLineNum = 135;BA.debugLine="Select k2";
switch (BA.switchObjectToInt(_k2,"APIBASEURL","BASE","XTOKEN","CLIENTID","CLIENTSECRET","XTOKENHOMO","CLIENTIDHOMO","CLIENTSECRETHOMO","ACESS_CONFIG")) {
case 0: {
 //BA.debugLineNum = 137;BA.debugLine="base2 = v2";
_base2 = _v2;
 break; }
case 1: {
 //BA.debugLineNum = 139;BA.debugLine="mode2 = v2";
_mode2 = _v2;
 break; }
case 2: {
 //BA.debugLineNum = 141;BA.debugLine="x2 = v2";
_x2 = _v2;
 break; }
case 3: {
 //BA.debugLineNum = 143;BA.debugLine="id2 = v2";
_id2 = _v2;
 break; }
case 4: {
 //BA.debugLineNum = 145;BA.debugLine="sec2 = v2";
_sec2 = _v2;
 break; }
case 5: {
 //BA.debugLineNum = 147;BA.debugLine="xH2 = v2";
_xh2 = _v2;
 break; }
case 6: {
 //BA.debugLineNum = 149;BA.debugLine="idH2 = v2";
_idh2 = _v2;
 break; }
case 7: {
 //BA.debugLineNum = 151;BA.debugLine="secH2 = v2";
_sech2 = _v2;
 break; }
case 8: {
 //BA.debugLineNum = 153;BA.debugLine="pin2 = v2";
_pin2 = _v2;
 break; }
}
;
 }
};
 //BA.debugLineNum = 156;BA.debugLine="Dim okProd As Boolean = (x2 <> \"\" And id2 <> \"";
_okprod = ((_x2).equals("") == false && (_id2).equals("") == false && (_sec2).equals("") == false);
 //BA.debugLineNum = 157;BA.debugLine="Dim okHomo As Boolean = (xH2 <> \"\" And idH2 <>";
_okhomo = ((_xh2).equals("") == false && (_idh2).equals("") == false && (_sech2).equals("") == false);
 //BA.debugLineNum = 158;BA.debugLine="If okProd Or okHomo Then";
if (_okprod || _okhomo) { 
 //BA.debugLineNum = 159;BA.debugLine="File.WriteString(File.DirInternal, iniFile, r";
__c.File.WriteString(__c.File.getDirInternal(),_inifile,_rawassets);
 //BA.debugLineNum = 160;BA.debugLine="CurrBaseHost = base2";
_currbasehost = _base2;
 //BA.debugLineNum = 161;BA.debugLine="CurrAccessPin = pin2";
_curraccesspin = _pin2;
 //BA.debugLineNum = 162;BA.debugLine="If mode2.Trim = \"2\" And okHomo Then";
if ((_mode2.trim()).equals("2") && _okhomo) { 
 //BA.debugLineNum = 163;BA.debugLine="Main.SankhyaXToken = xH2";
_main._sankhyaxtoken /*String*/  = _xh2;
 //BA.debugLineNum = 164;BA.debugLine="Main.SankhyaClientId = idH2";
_main._sankhyaclientid /*String*/  = _idh2;
 //BA.debugLineNum = 165;BA.debugLine="Main.SankhyaClientSecret = secH2";
_main._sankhyaclientsecret /*String*/  = _sech2;
 }else {
 //BA.debugLineNum = 167;BA.debugLine="Main.SankhyaXToken = x2";
_main._sankhyaxtoken /*String*/  = _x2;
 //BA.debugLineNum = 168;BA.debugLine="Main.SankhyaClientId = id2";
_main._sankhyaclientid /*String*/  = _id2;
 //BA.debugLineNum = 169;BA.debugLine="Main.SankhyaClientSecret = sec2";
_main._sankhyaclientsecret /*String*/  = _sec2;
 };
 };
 };
 };
 } 
       catch (Exception e128) {
			ba.setLastException(e128); };
 //BA.debugLineNum = 176;BA.debugLine="End Sub";
return "";
}
public void  _login(String _objeto,String _rotina) throws Exception{
ResumableSub_Login rsub = new ResumableSub_Login(this,_objeto,_rotina);
rsub.resume(ba, null);
}
public static class ResumableSub_Login extends BA.ResumableSub {
public ResumableSub_Login(b4a.Wms.sankhya parent,String _objeto,String _rotina) {
this.parent = parent;
this._objeto = _objeto;
this._rotina = _rotina;
}
b4a.Wms.sankhya parent;
String _objeto;
String _rotina;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 329;BA.debugLine="vRot = Rotina";
parent._vrot = _rotina;
 //BA.debugLineNum = 330;BA.debugLine="vObj = Objeto";
parent._vobj = (Object)(_objeto);
 //BA.debugLineNum = 332;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 5;
return;
case 5:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 333;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==parent.__c.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 334;BA.debugLine="ToastMessageShow(\"Erro autenticação Sankhya\", Tr";
parent.__c.ToastMessageShow(BA.ObjectToCharSequence("Erro autenticação Sankhya"),parent.__c.True);
 //BA.debugLineNum = 335;BA.debugLine="ProgressDialogHide()";
parent.__c.ProgressDialogHide();
 //BA.debugLineNum = 336;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = -1;
;
 //BA.debugLineNum = 339;BA.debugLine="CallSub(vObj, vRot)";
parent.__c.CallSubNew(ba,parent._vobj,parent._vrot);
 //BA.debugLineNum = 340;BA.debugLine="ProgressDialogHide()";
parent.__c.ProgressDialogHide();
 //BA.debugLineNum = 341;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public void  _loginxml() throws Exception{
ResumableSub_LoginXML rsub = new ResumableSub_LoginXML(this);
rsub.resume(ba, null);
}
public static class ResumableSub_LoginXML extends BA.ResumableSub {
public ResumableSub_LoginXML(b4a.Wms.sankhya parent) {
this.parent = parent;
}
b4a.Wms.sankhya parent;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 350;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 7;
return;
case 7:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 351;BA.debugLine="If ok Then";
if (true) break;

case 1:
//if
this.state = 6;
if (_ok) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 352;BA.debugLine="LastLoginInfo = \"status=1; token_ok\"";
parent._lastlogininfo = "status=1; token_ok";
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 354;BA.debugLine="LastLoginInfo = \"status=0; token_erro\"";
parent._lastlogininfo = "status=0; token_erro";
 if (true) break;

case 6:
//C
this.state = -1;
;
 //BA.debugLineNum = 356;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loginxmlrs() throws Exception{
ResumableSub_LoginXMLRS rsub = new ResumableSub_LoginXMLRS(this);
rsub.resume(ba, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoginXMLRS extends BA.ResumableSub {
public ResumableSub_LoginXMLRS(b4a.Wms.sankhya parent) {
this.parent = parent;
}
b4a.Wms.sankhya parent;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
{
parent.__c.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 283;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 7;
return;
case 7:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 284;BA.debugLine="If ok Then";
if (true) break;

case 1:
//if
this.state = 6;
if (_ok) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 285;BA.debugLine="LastLoginInfo = \"status=1; token_ok\"";
parent._lastlogininfo = "status=1; token_ok";
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 287;BA.debugLine="LastLoginInfo = \"status=0; token_erro\"";
parent._lastlogininfo = "status=0; token_erro";
 if (true) break;

case 6:
//C
this.state = -1;
;
 //BA.debugLineNum = 289;BA.debugLine="Return LastLoginInfo";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent._lastlogininfo));return;};
 //BA.debugLineNum = 290;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loginxmlrsuser(String _nome,String _interno) throws Exception{
ResumableSub_LoginXMLRSUser rsub = new ResumableSub_LoginXMLRSUser(this,_nome,_interno);
rsub.resume(ba, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoginXMLRSUser extends BA.ResumableSub {
public ResumableSub_LoginXMLRSUser(b4a.Wms.sankhya parent,String _nome,String _interno) {
this.parent = parent;
this._nome = _nome;
this._interno = _interno;
}
b4a.Wms.sankhya parent;
String _nome;
String _interno;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
{
parent.__c.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 314;BA.debugLine="Wait For (EnsureAccessToken) Complete (ok As Bool";
parent.__c.WaitFor("complete", ba, this, parent._ensureaccesstoken());
this.state = 7;
return;
case 7:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 315;BA.debugLine="If ok Then";
if (true) break;

case 1:
//if
this.state = 6;
if (_ok) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 316;BA.debugLine="LastLoginInfo = \"status=1; usuario=\" & nome & \";";
parent._lastlogininfo = "status=1; usuario="+_nome+"; token_ok";
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 318;BA.debugLine="LastLoginInfo = \"status=0; usuario=\" & nome & \";";
parent._lastlogininfo = "status=0; usuario="+_nome+"; token_erro";
 if (true) break;

case 6:
//C
this.state = -1;
;
 //BA.debugLineNum = 320;BA.debugLine="LastLoginCreds = \"usuario=\" & nome & \"; senha=***";
parent._lastlogincreds = "usuario="+_nome+"; senha=***";
 //BA.debugLineNum = 321;BA.debugLine="Return LastLoginInfo";
if (true) {
parent.__c.ReturnFromResumableSub(this,(Object)(parent._lastlogininfo));return;};
 //BA.debugLineNum = 322;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public String  _logout() throws Exception{
 //BA.debugLineNum = 343;BA.debugLine="Public Sub Logout";
 //BA.debugLineNum = 344;BA.debugLine="Main.SankhyaAccessToken = \"\"";
_main._sankhyaaccesstoken /*String*/  = "";
 //BA.debugLineNum = 345;BA.debugLine="Main.SankhyaTokenType = \"\"";
_main._sankhyatokentype /*String*/  = "";
 //BA.debugLineNum = 346;BA.debugLine="Main.SankhyaTokenExpiresAt = 0";
_main._sankhyatokenexpiresat /*long*/  = (long) (0);
 //BA.debugLineNum = 347;BA.debugLine="End Sub";
return "";
}
public String  _normalizebasehost(String _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 292;BA.debugLine="Private Sub NormalizeBaseHost(v As String) As Stri";
 //BA.debugLineNum = 293;BA.debugLine="If v = Null Then Return \"https://api.sankhya.com.";
if (_v== null) { 
if (true) return "https://api.sankhya.com.br";};
 //BA.debugLineNum = 294;BA.debugLine="Dim s As String = v.Trim";
_s = _v.trim();
 //BA.debugLineNum = 295;BA.debugLine="If s.EndsWith(\"/\") Then s = s.SubString2(0, s.Len";
if (_s.endsWith("/")) { 
_s = _s.substring((int) (0),(int) (_s.length()-1));};
 //BA.debugLineNum = 296;BA.debugLine="Return s";
if (true) return _s;
 //BA.debugLineNum = 297;BA.debugLine="End Sub";
return "";
}
public String  _serviceurl(String _servicename,boolean _outputtypejson) throws Exception{
String _host = "";
String _url = "";
 //BA.debugLineNum = 21;BA.debugLine="Public Sub ServiceUrl(serviceName As String, outpu";
 //BA.debugLineNum = 22;BA.debugLine="Dim host As String = GetBaseHost";
_host = _getbasehost();
 //BA.debugLineNum = 23;BA.debugLine="Dim url As String = host & \"/gateway/v1/mge/servi";
_url = _host+"/gateway/v1/mge/service.sbr?serviceName="+_servicename;
 //BA.debugLineNum = 24;BA.debugLine="If outputTypeJson Then url = url & \"&outputType=j";
if (_outputtypejson) { 
_url = _url+"&outputType=json";};
 //BA.debugLineNum = 25;BA.debugLine="Return url";
if (true) return _url;
 //BA.debugLineNum = 26;BA.debugLine="End Sub";
return "";
}
public String  _serviceurlmodule(String _module,String _servicename,boolean _outputtypejson) throws Exception{
String _host = "";
String _url = "";
 //BA.debugLineNum = 28;BA.debugLine="Public Sub ServiceUrlModule(module As String, serv";
 //BA.debugLineNum = 29;BA.debugLine="Dim host As String = GetBaseHost";
_host = _getbasehost();
 //BA.debugLineNum = 30;BA.debugLine="Dim url As String = host & \"/gateway/v1/\" & modul";
_url = _host+"/gateway/v1/"+_module+"/service.sbr?serviceName="+_servicename;
 //BA.debugLineNum = 31;BA.debugLine="If outputTypeJson Then url = url & \"&outputType=j";
if (_outputtypejson) { 
_url = _url+"&outputType=json";};
 //BA.debugLineNum = 32;BA.debugLine="Return url";
if (true) return _url;
 //BA.debugLineNum = 33;BA.debugLine="End Sub";
return "";
}
public String  _urlencode(String _v) throws Exception{
 //BA.debugLineNum = 268;BA.debugLine="Private Sub UrlEncode(v As String) As String";
 //BA.debugLineNum = 269;BA.debugLine="If v = Null Then Return \"\"";
if (_v== null) { 
if (true) return "";};
 //BA.debugLineNum = 270;BA.debugLine="Try";
try { //BA.debugLineNum = 271;BA.debugLine="Return StringUtils1.EncodeUrl(v, \"UTF8\")";
if (true) return _stringutils1.EncodeUrl(_v,"UTF8");
 } 
       catch (Exception e5) {
			ba.setLastException(e5); //BA.debugLineNum = 273;BA.debugLine="Return v";
if (true) return _v;
 };
 //BA.debugLineNum = 275;BA.debugLine="End Sub";
return "";
}
public Object callSub(String sub, Object sender, Object[] args) throws Exception {
BA.senderHolder.set(sender);
return BA.SubDelegator.SubNotFound;
}
}
