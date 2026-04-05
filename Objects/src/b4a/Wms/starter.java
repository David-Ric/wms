package b4a.Wms;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.objects.ServiceHelper;
import anywheresoftware.b4a.debug.*;

public class starter extends android.app.Service{
	public static class starter_BR extends android.content.BroadcastReceiver {

		@Override
		public void onReceive(android.content.Context context, android.content.Intent intent) {
            BA.LogInfo("** Receiver (starter) OnReceive **");
			android.content.Intent in = new android.content.Intent(context, starter.class);
			if (intent != null)
				in.putExtra("b4a_internal_intent", intent);
            ServiceHelper.StarterHelper.startServiceFromReceiver (context, in, true, BA.class);
		}

	}
    static starter mostCurrent;
	public static BA processBA;
    private ServiceHelper _service;
    public static Class<?> getObject() {
		return starter.class;
	}
	@Override
	public void onCreate() {
        super.onCreate();
        mostCurrent = this;
        if (processBA == null) {
		    processBA = new BA(this, null, null, "b4a.Wms", "b4a.Wms.starter");
            if (BA.isShellModeRuntimeCheck(processBA)) {
                processBA.raiseEvent2(null, true, "SHELL", false);
		    }
            try {
                Class.forName(BA.applicationContext.getPackageName() + ".main").getMethod("initializeProcessGlobals").invoke(null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            processBA.loadHtSubs(this.getClass());
            ServiceHelper.init();
        }
        _service = new ServiceHelper(this);
        processBA.service = this;
        
        if (BA.isShellModeRuntimeCheck(processBA)) {
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.starter", processBA, _service, anywheresoftware.b4a.keywords.Common.Density);
		}
        if (!true && ServiceHelper.StarterHelper.startFromServiceCreate(processBA, false) == false) {
				
		}
		else {
            processBA.setActivityPaused(false);
            BA.LogInfo("*** Service (starter) Create ***");
            processBA.raiseEvent(null, "service_create");
        }
        processBA.runHook("oncreate", this, null);
        if (true) {
			if (ServiceHelper.StarterHelper.runWaitForLayouts() == false) {
                BA.LogInfo("stopping spontaneous created service");
                stopSelf();
            }
		}
    }
		@Override
	public void onStart(android.content.Intent intent, int startId) {
		onStartCommand(intent, 0, 0);
    }
    @Override
    public int onStartCommand(final android.content.Intent intent, int flags, int startId) {
    	if (ServiceHelper.StarterHelper.onStartCommand(processBA, new Runnable() {
            public void run() {
                handleStart(intent);
            }}))
			;
		else {
			ServiceHelper.StarterHelper.addWaitForLayout (new Runnable() {
				public void run() {
                    processBA.setActivityPaused(false);
                    BA.LogInfo("** Service (starter) Create **");
                    processBA.raiseEvent(null, "service_create");
					handleStart(intent);
                    ServiceHelper.StarterHelper.removeWaitForLayout();
				}
			});
		}
        processBA.runHook("onstartcommand", this, new Object[] {intent, flags, startId});
		return android.app.Service.START_NOT_STICKY;
    }
    public void onTaskRemoved(android.content.Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        if (true)
            processBA.raiseEvent(null, "service_taskremoved");
            
    }
    private void handleStart(android.content.Intent intent) {
    	BA.LogInfo("** Service (starter) Start **");
    	java.lang.reflect.Method startEvent = processBA.htSubs.get("service_start");
    	if (startEvent != null) {
    		if (startEvent.getParameterTypes().length > 0) {
    			anywheresoftware.b4a.objects.IntentWrapper iw = ServiceHelper.StarterHelper.handleStartIntent(intent, _service, processBA);
    			processBA.raiseEvent(null, "service_start", iw);
    		}
    		else {
    			processBA.raiseEvent(null, "service_start");
    		}
    	}
    }

	public void onTimeout(int startId) {
        BA.LogInfo("** Service (starter) Timeout **");
        anywheresoftware.b4a.objects.collections.Map params = new anywheresoftware.b4a.objects.collections.Map();
        params.Initialize();
        params.Put("StartId", startId);
        processBA.raiseEvent(null, "service_timeout", params);
            
    }
	@Override
	public void onDestroy() {
        super.onDestroy();
        if (true) {
            BA.LogInfo("** Service (starter) Destroy (ignored)**");
        }
        else {
            BA.LogInfo("** Service (starter) Destroy **");
		    processBA.raiseEvent(null, "service_destroy");
            processBA.service = null;
		    mostCurrent = null;
		    processBA.setActivityPaused(true);
            processBA.runHook("ondestroy", this, null);
        }
	}

@Override
	public android.os.IBinder onBind(android.content.Intent intent) {
		return null;
	}public anywheresoftware.b4a.keywords.Common __c = null;
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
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
public static boolean  _application_error(anywheresoftware.b4a.objects.B4AException _error,String _stacktrace) throws Exception{
 //BA.debugLineNum = 128;BA.debugLine="Sub Application_Error (Error As Exception, StackTr";
 //BA.debugLineNum = 129;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 130;BA.debugLine="End Sub";
return false;
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 10;BA.debugLine="End Sub";
return "";
}
public static String  _service_create() throws Exception{
 //BA.debugLineNum = 12;BA.debugLine="Sub Service_Create";
 //BA.debugLineNum = 15;BA.debugLine="Main.SQL1.Initialize(File.DirInternal, \"dbWmsV24.";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .Initialize(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"dbWmsV24.db",anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 16;BA.debugLine="If Main.gSankhya.IsInitialized = False Then Main.";
if (mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ .IsInitialized /*boolean*/ ()==anywheresoftware.b4a.keywords.Common.False) { 
mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._initialize /*String*/ (processBA);};
 //BA.debugLineNum = 17;BA.debugLine="End Sub";
return "";
}
public static String  _service_destroy() throws Exception{
 //BA.debugLineNum = 132;BA.debugLine="Sub Service_Destroy";
 //BA.debugLineNum = 134;BA.debugLine="End Sub";
return "";
}
public static String  _service_start(anywheresoftware.b4a.objects.IntentWrapper _startingintent) throws Exception{
int _cntnew = 0;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cnew = null;
String _newx = "";
String _newid = "";
String _newsec = "";
anywheresoftware.b4a.sql.SQL.CursorWrapper _cold = null;
String _oldsrv = "";
String _oldusu = "";
String _oldpwd = "";
 //BA.debugLineNum = 19;BA.debugLine="Sub Service_Start (StartingIntent As Intent)";
 //BA.debugLineNum = 23;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConexao'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 24;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbConexao (";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbConexao (Servidor Text, Usuario TEXT, Senha TEXT, tpSetor TEXT)");
 //BA.debugLineNum = 25;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 26;BA.debugLine="Try";
try { //BA.debugLineNum = 27;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbConexao V";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbConexao VALUES('grupoalyne.nuvemdatacom.com.br:8274/mge','separar','a0ctv$me9','0')");
 //BA.debugLineNum = 28;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e8) {
			processBA.setLastException(e8); //BA.debugLineNum = 30;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("07012363",anywheresoftware.b4a.keywords.Common.LastException(processBA).getMessage(),0);
 };
 //BA.debugLineNum = 32;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 };
 //BA.debugLineNum = 35;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='conexao_token'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 36;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE conexao_tok";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE conexao_token (XToken Text, ClientId TEXT, ClientSecret TEXT)");
 //BA.debugLineNum = 37;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 38;BA.debugLine="Try";
try { //BA.debugLineNum = 39;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO conexao_tok";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO conexao_token VALUES('','', '')");
 //BA.debugLineNum = 40;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e19) {
			processBA.setLastException(e19); //BA.debugLineNum = 42;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("07012375",anywheresoftware.b4a.keywords.Common.LastException(processBA).getMessage(),0);
 };
 //BA.debugLineNum = 44;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 };
 //BA.debugLineNum = 47;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 48;BA.debugLine="Try";
try { //BA.debugLineNum = 49;BA.debugLine="Dim cntNew As Int = Main.SQL1.ExecQuerySingleRes";
_cntnew = (int)(Double.parseDouble(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT COUNT(*) FROM conexao_token")));
 //BA.debugLineNum = 50;BA.debugLine="If cntNew = 0 Then Main.SQL1.ExecNonQuery(\"INSER";
if (_cntnew==0) { 
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO conexao_token VALUES('','', '')");};
 //BA.debugLineNum = 52;BA.debugLine="Dim cNew As Cursor = Main.SQL1.ExecQuery(\"SELECT";
_cnew = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cnew = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT * FROM conexao_token")));
 //BA.debugLineNum = 53;BA.debugLine="cNew.Position = 0";
_cnew.setPosition((int) (0));
 //BA.debugLineNum = 54;BA.debugLine="Dim newX As String = cNew.GetString(\"XToken\")";
_newx = _cnew.GetString("XToken");
 //BA.debugLineNum = 55;BA.debugLine="Dim newId As String = cNew.GetString(\"ClientId\")";
_newid = _cnew.GetString("ClientId");
 //BA.debugLineNum = 56;BA.debugLine="Dim newSec As String = cNew.GetString(\"ClientSec";
_newsec = _cnew.GetString("ClientSecret");
 //BA.debugLineNum = 57;BA.debugLine="cNew.Close";
_cnew.Close();
 //BA.debugLineNum = 59;BA.debugLine="If newX.Trim = \"\" And newId.Trim = \"\" And newSec";
if ((_newx.trim()).equals("") && (_newid.trim()).equals("") && (_newsec.trim()).equals("")) { 
 //BA.debugLineNum = 60;BA.debugLine="Dim cOld As Cursor = Main.SQL1.ExecQuery(\"SELEC";
_cold = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cold = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT * FROM tbConexao")));
 //BA.debugLineNum = 61;BA.debugLine="cOld.Position = 0";
_cold.setPosition((int) (0));
 //BA.debugLineNum = 62;BA.debugLine="Dim oldSrv As String = cOld.GetString(\"Servidor";
_oldsrv = _cold.GetString("Servidor");
 //BA.debugLineNum = 63;BA.debugLine="Dim oldUsu As String = cOld.GetString(\"Usuario\"";
_oldusu = _cold.GetString("Usuario");
 //BA.debugLineNum = 64;BA.debugLine="Dim oldPwd As String = cOld.GetString(\"Senha\")";
_oldpwd = _cold.GetString("Senha");
 //BA.debugLineNum = 65;BA.debugLine="cOld.Close";
_cold.Close();
 //BA.debugLineNum = 67;BA.debugLine="If oldSrv.Trim <> \"\" Or oldUsu.Trim <> \"\" Or ol";
if ((_oldsrv.trim()).equals("") == false || (_oldusu.trim()).equals("") == false || (_oldpwd.trim()).equals("") == false) { 
 //BA.debugLineNum = 68;BA.debugLine="Main.SQL1.ExecNonQuery2(\"UPDATE conexao_token";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("UPDATE conexao_token SET XToken=?, ClientId=?, ClientSecret=?",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{(Object)(_oldsrv),(Object)(_oldusu),(Object)(_oldpwd)}));
 };
 };
 //BA.debugLineNum = 72;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e46) {
			processBA.setLastException(e46); //BA.debugLineNum = 74;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("07012407",anywheresoftware.b4a.keywords.Common.LastException(processBA).getMessage(),0);
 };
 //BA.debugLineNum = 76;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 81;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbUsuario'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 82;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbUsuario (";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbUsuario (CODFUNC Text, NOMEUSU TEXT, INTERNO TEXT, CODUSU TEXT)");
 };
 //BA.debugLineNum = 88;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbCodbarra'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 89;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbCodbarra";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbCodbarra (CODPROD Text, CODBARRA TEXT, CODVOL TEXT, QUANTIDADE TEXT)");
 };
 //BA.debugLineNum = 96;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbITT'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 97;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbITT (NUTA";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbITT (NUTAREFA int, SEQUENCIA int, CODPROD int, PRODUTO text, CONTROLE text, CODEND int, DESC_ENDERECO text, QTD int, CODVOL text, QTD_SEG int, CODVOL2 text, ENDERECO text, ORDEM int, QTD_SEP int, DHINI text, DHFIN text, NURECEBIMENTO int  )");
 };
 //BA.debugLineNum = 104;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbICC'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 105;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbICC (NUCO";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbICC (NUCONFERENCIA Text, SEQUENCIA int, CODUSU TEXT, CODBARRA TEXT, CONTROLE TEXT, QUANTIDADE float, CODPROD TEXT, ENVIADO TEXT)");
 };
 //BA.debugLineNum = 108;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfWms'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 109;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbConfWms (";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbConfWms (NUNOTA int, CODPROD int, QUANTIDADE float, DTH text, APROVADOR int, TIPO_BIPAGEM text, CONFERENTE int, ENVIADO text)");
 };
 //BA.debugLineNum = 115;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count(";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbINV'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 116;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbINV (NUTA";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbINV (NUTAR Text, SEQ int, EMP INT, CODLOC TEXT, CODPROD TEXT, CODPARC TEXT, CODEND TEXT, CODVOL TEXT, CODUSU INT, IDPALETE TEXT, DT TEXT, ESTOQUE INT, QTD_CONT INT, LOTE TEXT, DESCPROD TEXT, DESCREND TEXT )");
 };
 //BA.debugLineNum = 121;BA.debugLine="End Sub";
return "";
}
public static String  _service_taskremoved() throws Exception{
 //BA.debugLineNum = 123;BA.debugLine="Sub Service_TaskRemoved";
 //BA.debugLineNum = 125;BA.debugLine="End Sub";
return "";
}
}
