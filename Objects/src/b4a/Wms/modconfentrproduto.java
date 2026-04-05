package b4a.Wms;


import anywheresoftware.b4a.B4AMenuItem;
import android.app.Activity;
import android.os.Bundle;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.B4AActivity;
import anywheresoftware.b4a.ObjectWrapper;
import anywheresoftware.b4a.objects.ActivityWrapper;
import java.lang.reflect.InvocationTargetException;
import anywheresoftware.b4a.B4AUncaughtException;
import anywheresoftware.b4a.debug.*;
import java.lang.ref.WeakReference;

public class modconfentrproduto extends Activity implements B4AActivity{
	public static modconfentrproduto mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = false;
	public static final boolean includeTitle = false;
    public static WeakReference<Activity> previousOne;
    public static boolean dontPause;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modconfentrproduto");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modconfentrproduto).");
				p.finish();
			}
		}
        processBA.setActivityPaused(true);
        processBA.runHook("oncreate", this, null);
		if (!includeTitle) {
        	this.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        }
        if (fullScreen) {
        	getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,   
        			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
		
        processBA.sharedProcessBA.activityBA = null;
		layout = new BALayout(this);
		setContentView(layout);
		afterFirstLayout = false;
        WaitForLayout wl = new WaitForLayout();
        if (anywheresoftware.b4a.objects.ServiceHelper.StarterHelper.startFromActivity(this, processBA, wl, false))
		    BA.handler.postDelayed(wl, 5);

	}
	static class WaitForLayout implements Runnable {
		public void run() {
			if (afterFirstLayout)
				return;
			if (mostCurrent == null)
				return;
            
			if (mostCurrent.layout.getWidth() == 0) {
				BA.handler.postDelayed(this, 5);
				return;
			}
			mostCurrent.layout.getLayoutParams().height = mostCurrent.layout.getHeight();
			mostCurrent.layout.getLayoutParams().width = mostCurrent.layout.getWidth();
			afterFirstLayout = true;
			mostCurrent.afterFirstLayout();
		}
	}
	private void afterFirstLayout() {
        if (this != mostCurrent)
			return;
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modconfentrproduto");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modconfentrproduto", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modconfentrproduto) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modconfentrproduto) Resume **");
        processBA.raiseEvent(null, "activity_resume");
        if (android.os.Build.VERSION.SDK_INT >= 11) {
			try {
				android.app.Activity.class.getMethod("invalidateOptionsMenu").invoke(this,(Object[]) null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
	public void addMenuItem(B4AMenuItem item) {
		if (menuItems == null)
			menuItems = new java.util.ArrayList<B4AMenuItem>();
		menuItems.add(item);
	}
	@Override
	public boolean onCreateOptionsMenu(android.view.Menu menu) {
		super.onCreateOptionsMenu(menu);
        try {
            if (processBA.subExists("activity_actionbarhomeclick")) {
                Class.forName("android.app.ActionBar").getMethod("setHomeButtonEnabled", boolean.class).invoke(
                    getClass().getMethod("getActionBar").invoke(this), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (processBA.runHook("oncreateoptionsmenu", this, new Object[] {menu}))
            return true;
		if (menuItems == null)
			return false;
		for (B4AMenuItem bmi : menuItems) {
			android.view.MenuItem mi = menu.add(bmi.title);
			if (bmi.drawable != null)
				mi.setIcon(bmi.drawable);
            if (android.os.Build.VERSION.SDK_INT >= 11) {
				try {
                    if (bmi.addToBar) {
				        android.view.MenuItem.class.getMethod("setShowAsAction", int.class).invoke(mi, 1);
                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			mi.setOnMenuItemClickListener(new B4AMenuItemsClickListener(bmi.eventName.toLowerCase(BA.cul)));
		}
        
		return true;
	}   
 @Override
 public boolean onOptionsItemSelected(android.view.MenuItem item) {
    if (item.getItemId() == 16908332) {
        processBA.raiseEvent(null, "activity_actionbarhomeclick");
        return true;
    }
    else
        return super.onOptionsItemSelected(item); 
}
@Override
 public boolean onPrepareOptionsMenu(android.view.Menu menu) {
    super.onPrepareOptionsMenu(menu);
    processBA.runHook("onprepareoptionsmenu", this, new Object[] {menu});
    return true;
    
 }
 protected void onStart() {
    super.onStart();
    processBA.runHook("onstart", this, null);
}
 protected void onStop() {
    super.onStop();
    processBA.runHook("onstop", this, null);
}
    public void onWindowFocusChanged(boolean hasFocus) {
       super.onWindowFocusChanged(hasFocus);
       if (processBA.subExists("activity_windowfocuschanged"))
           processBA.raiseEvent2(null, true, "activity_windowfocuschanged", false, hasFocus);
    }
	private class B4AMenuItemsClickListener implements android.view.MenuItem.OnMenuItemClickListener {
		private final String eventName;
		public B4AMenuItemsClickListener(String eventName) {
			this.eventName = eventName;
		}
		public boolean onMenuItemClick(android.view.MenuItem item) {
			processBA.raiseEventFromUI(item.getTitle(), eventName + "_click");
			return true;
		}
	}
    public static Class<?> getObject() {
		return modconfentrproduto.class;
	}
    private Boolean onKeySubExist = null;
    private Boolean onKeyUpSubExist = null;
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeydown", this, new Object[] {keyCode, event}))
            return true;
		if (onKeySubExist == null)
			onKeySubExist = processBA.subExists("activity_keypress");
		if (onKeySubExist) {
			if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK &&
					android.os.Build.VERSION.SDK_INT >= 18) {
				HandleKeyDelayed hk = new HandleKeyDelayed();
				hk.kc = keyCode;
				BA.handler.post(hk);
				return true;
			}
			else {
				boolean res = new HandleKeyDelayed().runDirectly(keyCode);
				if (res)
					return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	private class HandleKeyDelayed implements Runnable {
		int kc;
		public void run() {
			runDirectly(kc);
		}
		public boolean runDirectly(int keyCode) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keypress", false, keyCode);
			if (res == null || res == true) {
                return true;
            }
            else if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK) {
				finish();
				return true;
			}
            return false;
		}
		
	}
    @Override
	public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeyup", this, new Object[] {keyCode, event}))
            return true;
		if (onKeyUpSubExist == null)
			onKeyUpSubExist = processBA.subExists("activity_keyup");
		if (onKeyUpSubExist) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keyup", false, keyCode);
			if (res == null || res == true)
				return true;
		}
		return super.onKeyUp(keyCode, event);
	}
	@Override
	public void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
		this.setIntent(intent);
        processBA.runHook("onnewintent", this, new Object[] {intent});
	}
    @Override 
	public void onPause() {
		super.onPause();
        if (_activity == null)
            return;
        if (this != mostCurrent)
			return;
		anywheresoftware.b4a.Msgbox.dismiss(true);
        if (!dontPause)
            BA.LogInfo("** Activity (modconfentrproduto) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modconfentrproduto) Pause event (activity is not paused). **");
        if (mostCurrent != null)
            processBA.raiseEvent2(_activity, true, "activity_pause", false, activityBA.activity.isFinishing());		
        if (!dontPause) {
            processBA.setActivityPaused(true);
            mostCurrent = null;
        }

        if (!activityBA.activity.isFinishing())
			previousOne = new WeakReference<Activity>(this);
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        processBA.runHook("onpause", this, null);
	}

	@Override
	public void onDestroy() {
        super.onDestroy();
		previousOne = null;
        processBA.runHook("ondestroy", this, null);
	}
    @Override 
	public void onResume() {
		super.onResume();
        mostCurrent = this;
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (activityBA != null) { //will be null during activity create (which waits for AfterLayout).
        	ResumeMessage rm = new ResumeMessage(mostCurrent);
        	BA.handler.post(rm);
        }
        processBA.runHook("onresume", this, null);
	}
    private static class ResumeMessage implements Runnable {
    	private final WeakReference<Activity> activity;
    	public ResumeMessage(Activity activity) {
    		this.activity = new WeakReference<Activity>(activity);
    	}
		public void run() {
            modconfentrproduto mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modconfentrproduto) Resume **");
            if (mc != mostCurrent)
                return;
		    processBA.raiseEvent(mc._activity, "activity_resume", (Object[])null);
		}
    }
	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	      android.content.Intent data) {
		processBA.onActivityResult(requestCode, resultCode, data);
        processBA.runHook("onactivityresult", this, new Object[] {requestCode, resultCode});
	}
	private static void initializeGlobals() {
		processBA.raiseEvent2(null, true, "globals", false, (Object[])null);
	}
    public void onRequestPermissionsResult(int requestCode,
        String permissions[], int[] grantResults) {
        for (int i = 0;i < permissions.length;i++) {
            Object[] o = new Object[] {permissions[i], grantResults[i] == 0};
            processBA.raiseEventFromDifferentThread(null,null, 0, "activity_permissionresult", true, o);
        }
            
    }

public anywheresoftware.b4a.keywords.Common __c = null;
public b4a.Wms.sankhya _san = null;
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblpedido = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblconferente = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblendereco = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtqtd = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtprod = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtlote = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncontinuar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnenviar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncancelar = null;
public anywheresoftware.b4a.objects.IME _ime = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblresult = null;
public anywheresoftware.b4a.objects.Timer _tmrleitura = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlcam = null;
public qrcodereaderviewwrapper.qrCodeReaderViewWrapper _camscan = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncamcancelar = null;
public anywheresoftware.b4a.objects.RuntimePermissions _rp = null;
public static String _scantarget = "";
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modsepaitem _modsepaitem = null;
public b4a.Wms.modconferencia _modconferencia = null;
public b4a.Wms.modconfproduto _modconfproduto = null;
public b4a.Wms.modconfentrada _modconfentrada = null;
public b4a.Wms.modconfitem _modconfitem = null;
public b4a.Wms.modsepaproduto _modsepaproduto = null;
public b4a.Wms.modseparacao _modseparacao = null;
public b4a.Wms.httputils2service _httputils2service = null;

public static void initializeProcessGlobals() {
             try {
                Class.forName(BA.applicationContext.getPackageName() + ".main").getMethod("initializeProcessGlobals").invoke(null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 51;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 54;BA.debugLine="Activity.LoadLayout(\"actvConfProduto\")";
mostCurrent._activity.LoadLayout("actvConfProduto",mostCurrent.activityBA);
 //BA.debugLineNum = 56;BA.debugLine="Fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 58;BA.debugLine="lblPedido.Text = \"Nota: \" & modConfEntrada.GNunot";
mostCurrent._lblpedido.setText(BA.ObjectToCharSequence("Nota: "+BA.NumberToString(mostCurrent._modconfentrada._gnunota /*int*/ )));
 //BA.debugLineNum = 59;BA.debugLine="lblConferente.Text = \"Conferente: \" & Main.Usuari";
mostCurrent._lblconferente.setText(BA.ObjectToCharSequence("Conferente: "+mostCurrent._main._usuario /*String*/ ));
 //BA.debugLineNum = 60;BA.debugLine="lblEndereco.Text = \"Endereço: \" & modConfEntrada.";
mostCurrent._lblendereco.setText(BA.ObjectToCharSequence("Endereço: "+mostCurrent._modconfentrada._gend /*String*/ ));
 //BA.debugLineNum = 62;BA.debugLine="ConfiguraEditTextModerno(edtQtd)";
_configuraedittextmoderno(mostCurrent._edtqtd);
 //BA.debugLineNum = 63;BA.debugLine="ConfiguraEditTextModerno(edtProd)";
_configuraedittextmoderno(mostCurrent._edtprod);
 //BA.debugLineNum = 64;BA.debugLine="ConfiguraEditTextModerno(edtLote)";
_configuraedittextmoderno(mostCurrent._edtlote);
 //BA.debugLineNum = 66;BA.debugLine="If modConferencia.Status = \"Conferencia com diver";
if ((mostCurrent._modconferencia._status /*String*/ ).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 67;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 68;BA.debugLine="Try";
try { //BA.debugLineNum = 70;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbICC \")";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbICC ");
 //BA.debugLineNum = 71;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e15) {
			processBA.setLastException(e15); //BA.debugLineNum = 73;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("021037078",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 74;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 76;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 };
 //BA.debugLineNum = 79;BA.debugLine="AtuaCodBarra(modConfEntrada.GNunota)";
_atuacodbarra(BA.NumberToString(mostCurrent._modconfentrada._gnunota /*int*/ ));
 //BA.debugLineNum = 81;BA.debugLine="If modConferencia.GNuconf = 0 Then";
if (mostCurrent._modconferencia._gnuconf /*int*/ ==0) { 
 };
 //BA.debugLineNum = 86;BA.debugLine="IME.Initialize(\"IME\")";
mostCurrent._ime.Initialize("IME");
 //BA.debugLineNum = 87;BA.debugLine="IME.AddHandleActionEvent(edtProd) ' edtTexto é o";
mostCurrent._ime.AddHandleActionEvent((android.widget.EditText)(mostCurrent._edtprod.getObject()),mostCurrent.activityBA);
 //BA.debugLineNum = 88;BA.debugLine="IME.AddHandleActionEvent(edtLote) ' edtTexto é o";
mostCurrent._ime.AddHandleActionEvent((android.widget.EditText)(mostCurrent._edtlote.getObject()),mostCurrent.activityBA);
 //BA.debugLineNum = 89;BA.debugLine="tmrLeitura.Initialize(\"tmrLeitura\", 200)";
mostCurrent._tmrleitura.Initialize(processBA,"tmrLeitura",(long) (200));
 //BA.debugLineNum = 91;BA.debugLine="InitCamScanner";
_initcamscanner();
 //BA.debugLineNum = 93;BA.debugLine="edtProd.RequestFocus";
mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 94;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 46;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 47;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 48;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 49;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 42;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 44;BA.debugLine="End Sub";
return "";
}
public static void  _atuacodbarra(String _vnunota) throws Exception{
ResumableSub_AtuaCodBarra rsub = new ResumableSub_AtuaCodBarra(null,_vnunota);
rsub.resume(processBA, null);
}
public static class ResumableSub_AtuaCodBarra extends BA.ResumableSub {
public ResumableSub_AtuaCodBarra(b4a.Wms.modconfentrproduto parent,String _vnunota) {
this.parent = parent;
this._vnunota = _vnunota;
}
b4a.Wms.modconfentrproduto parent;
String _vnunota;
String _str = "";
String _vsql = "";
boolean _ok = false;
b4a.Wms.httpjob _jatua = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _i = 0;
String _statusmessage = "";
int step48;
int limit48;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 184;BA.debugLine="ProgressDialogShow2(\"Atualizando Cód. Barras. Agu";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando Cód. Barras. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 185;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 188;BA.debugLine="vSql = \" Select CODPROD,CODBARRA,CODVOL,QUANTIDAD";
_vsql = " Select CODPROD,CODBARRA,CODVOL,QUANTIDADE "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 189;BA.debugLine="vSql = vSql & \" from VFXEAN \"&Chr(13)";
_vsql = _vsql+" from VFXEAN "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 190;BA.debugLine="vSql = vSql & \" where TABELA<> 'TGFEST' AND \"&Chr";
_vsql = _vsql+" where TABELA<> 'TGFEST' AND "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 191;BA.debugLine="vSql = vSql & \" CODPROD IN (\"&Chr(13)";
_vsql = _vsql+" CODPROD IN ("+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 192;BA.debugLine="vSql = vSql & \"				select CODPROD from TGFITE WHE";
_vsql = _vsql+"				select CODPROD from TGFITE WHERE NUNOTA = (select NUNOTA from TGWREC WHERE NURECEBIMENTO = "+BA.NumberToString(parent.mostCurrent._modconfentrada._gnurec /*int*/ )+") "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 193;BA.debugLine="vSql = vSql & \"				)\"&Chr(13)";
_vsql = _vsql+"				)"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 194;BA.debugLine="vSql = vSql & \" GROUP BY CODPROD,CODBARRA,CODVOL,";
_vsql = _vsql+" GROUP BY CODPROD,CODBARRA,CODVOL,QUANTIDADE"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 197;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 198;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 199;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 200;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 201;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 202;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 204;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 205;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 206;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 207;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 208;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 211;BA.debugLine="Dim jAtua As HttpJob";
_jatua = new b4a.Wms.httpjob();
 //BA.debugLineNum = 212;BA.debugLine="jAtua.Initialize(\"\" , Me)";
_jatua._initialize /*String*/ (processBA,"",modconfentrproduto.getObject());
 //BA.debugLineNum = 213;BA.debugLine="jAtua.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jatua._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 214;BA.debugLine="jAtua.GetRequest.SetContentType(\"application/json";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 215;BA.debugLine="jAtua.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 216;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jAtua)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jatua);
 //BA.debugLineNum = 218;BA.debugLine="Wait For (jAtua) JobDone(jAtua As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jatua));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jatua = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 220;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 221;BA.debugLine="JSON.Initialize(jAtua.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jatua._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 223;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 224;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 225;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 226;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 227;BA.debugLine="If status = 1 Then";
if (true) break;

case 5:
//if
this.state = 26;
if ((_status).equals(BA.NumberToString(1))) { 
this.state = 7;
}else {
this.state = 25;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 228;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 229;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 230;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 232;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 233;BA.debugLine="Try";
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
 //BA.debugLineNum = 234;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbCodbarra ");
 //BA.debugLineNum = 235;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 237;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("021758007",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 238;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 240;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 242;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 23;
step48 = 1;
limit48 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 23;
if ((step48 > 0 && _i <= limit48) || (step48 < 0 && _i >= limit48)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step48)) ;
if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 243;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 245;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 246;BA.debugLine="Try";
if (true) break;

case 17:
//try
this.state = 22;
this.catchState = 21;
this.state = 19;
if (true) break;

case 19:
//C
this.state = 22;
this.catchState = 21;
 //BA.debugLineNum = 247;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbCodbarra VALUES('"+BA.ObjectToString(_elementdata.Get((int) (0)))+"','"+BA.ObjectToString(_elementdata.Get((int) (1)))+"','"+BA.ObjectToString(_elementdata.Get((int) (2)))+"','"+BA.ObjectToString(_elementdata.Get((int) (3)))+"' )");
 //BA.debugLineNum = 248;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 252;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("021758022",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 253;BA.debugLine="Msgbox(\"Error: \" & LastException.Message, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 255;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 259;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 260;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 261;BA.debugLine="AtuaItensRec(vNunota)";
_atuaitensrec(_vnunota);
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 265;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 266;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 267;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 268;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 269;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 274;BA.debugLine="End Sub";
if (true) break;
}} 
       catch (Exception e0) {
			
if (catchState == 0)
    throw e0;
else {
    state = catchState;
processBA.setLastException(e0);}
            }
        }
    }
}
public static void  _complete(boolean _ok) throws Exception{
}
public static void  _jobdone(b4a.Wms.httpjob _jatua) throws Exception{
}
public static void  _atuaitensrec(String _vnunota) throws Exception{
ResumableSub_AtuaItensRec rsub = new ResumableSub_AtuaItensRec(null,_vnunota);
rsub.resume(processBA, null);
}
public static class ResumableSub_AtuaItensRec extends BA.ResumableSub {
public ResumableSub_AtuaItensRec(b4a.Wms.modconfentrproduto parent,String _vnunota) {
this.parent = parent;
this._vnunota = _vnunota;
}
b4a.Wms.modconfentrproduto parent;
String _vnunota;
String _str = "";
String _vsql = "";
boolean _ok = false;
b4a.Wms.httpjob _jiten = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _i = 0;
String _statusmessage = "";
int step46;
int limit46;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 293;BA.debugLine="ProgressDialogShow2(\"Atualizando Itens Nota. Agua";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando Itens Nota. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 294;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 296;BA.debugLine="vSql = \" Select REC.NURECEBIMENTO, ITE.CODPROD, R";
_vsql = " Select REC.NURECEBIMENTO, ITE.CODPROD, RTRIM(ITE.CONTROLE) AS CONTROLE, ITE.QTDNEG "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 297;BA.debugLine="vSql = vSql & \" FROM TGWREC REC \"&Chr(13)";
_vsql = _vsql+" FROM TGWREC REC "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 298;BA.debugLine="vSql = vSql & \" JOIN TGFITE ITE ON ITE.NUNOTA = R";
_vsql = _vsql+" JOIN TGFITE ITE ON ITE.NUNOTA = REC.NUNOTA "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 299;BA.debugLine="vSql = vSql & \" WHERE REC.NURECEBIMENTO = \"& modC";
_vsql = _vsql+" WHERE REC.NURECEBIMENTO = "+BA.NumberToString(parent.mostCurrent._modconfentrada._gnurec /*int*/ )+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 300;BA.debugLine="vSql = vSql & \" ORDER BY 2 \"&Chr(13)";
_vsql = _vsql+" ORDER BY 2 "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 302;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 303;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 304;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 305;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 306;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 307;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 309;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 310;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 311;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 312;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 313;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 316;BA.debugLine="Dim jIten As HttpJob";
_jiten = new b4a.Wms.httpjob();
 //BA.debugLineNum = 317;BA.debugLine="jIten.Initialize(\"\" , Me)";
_jiten._initialize /*String*/ (processBA,"",modconfentrproduto.getObject());
 //BA.debugLineNum = 318;BA.debugLine="jIten.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jiten._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 319;BA.debugLine="jIten.GetRequest.SetContentType(\"application/json";
_jiten._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 320;BA.debugLine="jIten.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jiten._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 321;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIten)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jiten);
 //BA.debugLineNum = 323;BA.debugLine="Wait For (jIten) JobDone(jIten As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jiten));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jiten = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 325;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 326;BA.debugLine="JSON.Initialize(jIten.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jiten._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 328;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 329;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 330;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 331;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 332;BA.debugLine="If status = 1 Then";
if (true) break;

case 5:
//if
this.state = 26;
if ((_status).equals(BA.NumberToString(1))) { 
this.state = 7;
}else {
this.state = 25;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 333;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 334;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 335;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 337;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 338;BA.debugLine="Try";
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
 //BA.debugLineNum = 339;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbITT \")";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbITT ");
 //BA.debugLineNum = 340;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 342;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("021954610",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 343;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 345;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 347;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 23;
step46 = 1;
limit46 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 23;
if ((step46 > 0 && _i <= limit46) || (step46 < 0 && _i >= limit46)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step46)) ;
if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 348;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 352;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 353;BA.debugLine="Try";
if (true) break;

case 17:
//try
this.state = 22;
this.catchState = 21;
this.state = 19;
if (true) break;

case 19:
//C
this.state = 22;
this.catchState = 21;
 //BA.debugLineNum = 355;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbITT (NUR";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbITT (NURECEBIMENTO,CODPROD,CONTROLE,QTD) VALUES("+BA.ObjectToString(_elementdata.Get((int) (0)))+","+BA.ObjectToString(_elementdata.Get((int) (1)))+",'"+BA.ObjectToString(_elementdata.Get((int) (2)))+"',"+BA.ObjectToString(_elementdata.Get((int) (3)))+" )");
 //BA.debugLineNum = 356;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 360;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("021954628",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 361;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mes";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 363;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 367;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 368;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 370;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 371;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 //BA.debugLineNum = 372;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 373;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 374;BA.debugLine="ToastMessageShow(\"Error: \" & statusMessage, True";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+_statusmessage),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 377;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 //BA.debugLineNum = 378;BA.debugLine="End Sub";
if (true) break;
}} 
       catch (Exception e0) {
			
if (catchState == 0)
    throw e0;
else {
    state = catchState;
processBA.setLastException(e0);}
            }
        }
    }
}
public static String  _btncamcancelar_click() throws Exception{
 //BA.debugLineNum = 143;BA.debugLine="Sub btnCamCancelar_Click";
 //BA.debugLineNum = 144;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 145;BA.debugLine="End Sub";
return "";
}
public static String  _btncancelar_click() throws Exception{
 //BA.debugLineNum = 380;BA.debugLine="Sub btnCancelar_Click";
 //BA.debugLineNum = 381;BA.debugLine="Activity.Finish";
mostCurrent._activity.Finish();
 //BA.debugLineNum = 382;BA.debugLine="End Sub";
return "";
}
public static String  _btncontinuar_click() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _curpro = null;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cursep = null;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
String _vcodbar = "";
String _vcodprod = "";
float _vqtdsep = 0f;
float _vqtddig = 0f;
float _vqtdsal = 0f;
float _vqtdcodbarra = 0f;
String _vcontrole = "";
int _vseq = 0;
String _vsql = "";
 //BA.debugLineNum = 384;BA.debugLine="Sub btnContinuar_Click";
 //BA.debugLineNum = 385;BA.debugLine="Dim CurPro As Cursor";
_curpro = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 386;BA.debugLine="Dim CurSep,Cur As Cursor";
_cursep = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 389;BA.debugLine="Dim vCodBar As String";
_vcodbar = "";
 //BA.debugLineNum = 390;BA.debugLine="Dim vCodProd As String";
_vcodprod = "";
 //BA.debugLineNum = 391;BA.debugLine="Dim vQtdSep,vQtdDig,vQtdSal,vQtdCodBarra As Float";
_vqtdsep = 0f;
_vqtddig = 0f;
_vqtdsal = 0f;
_vqtdcodbarra = 0f;
 //BA.debugLineNum = 392;BA.debugLine="Dim vControle As String";
_vcontrole = "";
 //BA.debugLineNum = 393;BA.debugLine="Dim vSeq As Int";
_vseq = 0;
 //BA.debugLineNum = 395;BA.debugLine="vCodBar = edtProd.Text.Trim";
_vcodbar = mostCurrent._edtprod.getText().trim();
 //BA.debugLineNum = 396;BA.debugLine="vControle = edtLote.Text.Trim";
_vcontrole = mostCurrent._edtlote.getText().trim();
 //BA.debugLineNum = 397;BA.debugLine="vQtdDig = edtQtd.Text.Trim";
_vqtddig = (float)(Double.parseDouble(mostCurrent._edtqtd.getText().trim()));
 //BA.debugLineNum = 399;BA.debugLine="CurPro = Main.SQL1.ExecQuery(\"SELECT CODPROD, QUA";
_curpro = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODPROD, QUANTIDADE FROM tbCodbarra WHERE CODBARRA = '"+_vcodbar+"' ")));
 //BA.debugLineNum = 400;BA.debugLine="CurPro.Position = 0";
_curpro.setPosition((int) (0));
 //BA.debugLineNum = 401;BA.debugLine="If CurPro.RowCount = 0 Then";
if (_curpro.getRowCount()==0) { 
 //BA.debugLineNum = 402;BA.debugLine="Msgbox(\"O produto \"&vCodBar&\" não pertence ao pe";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O produto "+_vcodbar+" não pertence ao pedido/nota. "),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 403;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 404;BA.debugLine="lblResult.Text = \"ERRO\"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 405;BA.debugLine="lblResult.TextColor = Colors.Red";
mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 406;BA.debugLine="edtQtd.Text = 1";
mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 407;BA.debugLine="edtProd.Text=\"\"";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 408;BA.debugLine="edtLote.Text=\"\"";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 409;BA.debugLine="edtProd.RequestFocus";
mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 411;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 413;BA.debugLine="vCodProd = CurPro.GetString(\"CODPROD\")";
_vcodprod = _curpro.GetString("CODPROD");
 //BA.debugLineNum = 414;BA.debugLine="vQtdCodBarra = CurPro.GetString(\"QUANTIDADE\")";
_vqtdcodbarra = (float)(Double.parseDouble(_curpro.GetString("QUANTIDADE")));
 //BA.debugLineNum = 415;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 418;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT SEQUENCIA FR";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT SEQUENCIA FROM tbICC order by SEQUENCIA desc LIMIT 1")));
 //BA.debugLineNum = 419;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 420;BA.debugLine="If CurSep.RowCount > 0 Then";
if (_cursep.getRowCount()>0) { 
 //BA.debugLineNum = 422;BA.debugLine="vSeq = CurSep.GetInt(\"SEQUENCIA\") + 1";
_vseq = (int) (_cursep.GetInt("SEQUENCIA")+1);
 }else {
 //BA.debugLineNum = 424;BA.debugLine="vSeq = 1";
_vseq = (int) (1);
 };
 //BA.debugLineNum = 426;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 430;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT sum(QTD) as";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT sum(QTD) as QTD FROM tbITT WHERE CODPROD="+_vcodprod+" and CONTROLE ='"+_vcontrole+"'")));
 //BA.debugLineNum = 431;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 432;BA.debugLine="If CurSep.RowCount = 0 Then";
if (_cursep.getRowCount()==0) { 
 //BA.debugLineNum = 433;BA.debugLine="Msgbox(\"Não houve separação do produto: \" & vCod";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não houve separação do produto: "+_vcodbar+" com lote: "+_vcontrole.toUpperCase()),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 434;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 435;BA.debugLine="lblResult.Text = \"ERRO\"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 436;BA.debugLine="lblResult.TextColor = Colors.Red";
mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 438;BA.debugLine="edtQtd.Text = 1";
mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 439;BA.debugLine="edtProd.Text=\"\"";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 440;BA.debugLine="edtLote.Text=\"\"";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 441;BA.debugLine="edtProd.RequestFocus";
mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 443;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 445;BA.debugLine="vQtdSep = CurSep.GetString(\"QTD\")";
_vqtdsep = (float)(Double.parseDouble(_cursep.GetString("QTD")));
 //BA.debugLineNum = 446;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 450;BA.debugLine="Cur = Main.SQL1.ExecQuery(\"SELECT QUANTIDADE as q";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT QUANTIDADE as qtd  FROM tbICC WHERE CODPROD='"+_vcodprod+"' and CONTROLE ='"+_vcontrole+"' ")));
 //BA.debugLineNum = 452;BA.debugLine="Cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 453;BA.debugLine="If Cur.RowCount > 0 Then";
if (_cur.getRowCount()>0) { 
 //BA.debugLineNum = 454;BA.debugLine="vQtdSal = Cur.GetInt(\"qtd\")";
_vqtdsal = (float) (_cur.GetInt("qtd"));
 };
 //BA.debugLineNum = 463;BA.debugLine="vQtdDig = (vQtdCodBarra*vQtdDig)";
_vqtddig = (float) ((_vqtdcodbarra*_vqtddig));
 //BA.debugLineNum = 464;BA.debugLine="Log(\"Qtd Código Barras: \"&(vQtdDig))";
anywheresoftware.b4a.keywords.Common.LogImpl("022085712","Qtd Código Barras: "+BA.NumberToString((_vqtddig)),0);
 //BA.debugLineNum = 481;BA.debugLine="If Cur.RowCount = 0 Then";
if (_cur.getRowCount()==0) { 
 //BA.debugLineNum = 482;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 483;BA.debugLine="Try";
try { //BA.debugLineNum = 484;BA.debugLine="vQtdDig = vQtdSal + vQtdDig";
_vqtddig = (float) (_vqtdsal+_vqtddig);
 //BA.debugLineNum = 485;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbICC VALUE";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbICC VALUES('"+BA.NumberToString(mostCurrent._modconfentrada._gnuconf /*int*/ )+"',"+BA.NumberToString(_vseq)+",'"+mostCurrent._main._codusu /*String*/ +"','"+_vcodbar+"','"+_vcontrole+"',"+BA.NumberToString(_vqtddig)+","+_vcodprod+",'N' )");
 //BA.debugLineNum = 486;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e64) {
			processBA.setLastException(e64); //BA.debugLineNum = 488;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("022085736",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 489;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 491;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 }else {
 //BA.debugLineNum = 493;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 494;BA.debugLine="Try";
try { //BA.debugLineNum = 495;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 496;BA.debugLine="vSql = \"update tbICC set QUANTIDADE = \"& (vQtdD";
_vsql = "update tbICC set QUANTIDADE = "+BA.NumberToString((_vqtddig+_vqtdsal));
 //BA.debugLineNum = 497;BA.debugLine="vSql = vSql & \" , ENVIADO='N' \"";
_vsql = _vsql+" , ENVIADO='N' ";
 //BA.debugLineNum = 498;BA.debugLine="vSql = vSql & \" where CODBARRA = \"&vCodBar";
_vsql = _vsql+" where CODBARRA = "+_vcodbar;
 //BA.debugLineNum = 499;BA.debugLine="vSql = vSql & \" and CONTROLE = '\"&vControle.ToU";
_vsql = _vsql+" and CONTROLE = '"+_vcontrole.toUpperCase()+"'";
 //BA.debugLineNum = 501;BA.debugLine="Main.SQL1.ExecNonQuery(vSql)";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery(_vsql);
 //BA.debugLineNum = 502;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e79) {
			processBA.setLastException(e79); //BA.debugLineNum = 505;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("022085753",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 506;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 508;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 };
 //BA.debugLineNum = 510;BA.debugLine="Cur.Close";
_cur.Close();
 //BA.debugLineNum = 515;BA.debugLine="If (vQtdDig+vQtdSal) > vQtdSep Then";
if ((_vqtddig+_vqtdsal)>_vqtdsep) { 
 //BA.debugLineNum = 516;BA.debugLine="lblResult.Text = \"ERRO \"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO "));
 //BA.debugLineNum = 517;BA.debugLine="lblResult.TextColor = Colors.Red";
mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 }else {
 //BA.debugLineNum = 519;BA.debugLine="lblResult.Text = \"OK\"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 520;BA.debugLine="lblResult.TextColor = Colors.Green";
mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Green);
 };
 //BA.debugLineNum = 524;BA.debugLine="edtQtd.Text = 1";
mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 525;BA.debugLine="edtProd.Text=\"\"";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 526;BA.debugLine="edtLote.Text=\"\"";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 527;BA.debugLine="edtProd.RequestFocus";
mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 529;BA.debugLine="End Sub";
return "";
}
public static void  _btnenviar_click() throws Exception{
ResumableSub_btnEnviar_Click rsub = new ResumableSub_btnEnviar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnEnviar_Click extends BA.ResumableSub {
public ResumableSub_btnEnviar_Click(b4a.Wms.modconfentrproduto parent) {
this.parent = parent;
}
b4a.Wms.modconfentrproduto parent;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
int _i = 0;
int _vcodprod = 0;
String _vcontrole = "";
float _vqtdsep = 0f;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cursep = null;
float _vqtdcon = 0f;
String _str = "";
String _strjob = "";
b4a.Wms.httpjob _jenv = null;
boolean _ok = false;
b4a.Wms.xml2map _xml = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _resp = null;
anywheresoftware.b4a.objects.collections.Map _atri = null;
String _stat = "";
int step4;
int limit4;
int step25;
int limit25;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 533;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 534;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUCONFERENCIA,";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUCONFERENCIA, SEQUENCIA, CODUSU, CODBARRA, CONTROLE, QUANTIDADE, CODPROD FROM tbICC where ENVIADO<>'S' ")));
 //BA.debugLineNum = 535;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 536;BA.debugLine="For i = 0 To cur.RowCount - 1";
if (true) break;

case 1:
//for
this.state = 8;
step4 = 1;
limit4 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
this.state = 52;
if (true) break;

case 52:
//C
this.state = 8;
if ((step4 > 0 && _i <= limit4) || (step4 < 0 && _i >= limit4)) this.state = 3;
if (true) break;

case 53:
//C
this.state = 52;
_i = ((int)(0 + _i + step4)) ;
if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 537;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 539;BA.debugLine="Dim vCodProd As Int = cur.GetString(\"CODPROD\")";
_vcodprod = (int)(Double.parseDouble(_cur.GetString("CODPROD")));
 //BA.debugLineNum = 540;BA.debugLine="Dim vControle As String = cur.GetString(\"CONTROL";
_vcontrole = _cur.GetString("CONTROLE");
 //BA.debugLineNum = 541;BA.debugLine="Dim vQtdSep As Float = cur.GetString(\"QUANTIDADE";
_vqtdsep = (float)(Double.parseDouble(_cur.GetString("QUANTIDADE")));
 //BA.debugLineNum = 543;BA.debugLine="Dim CurSep As Cursor";
_cursep = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 544;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT QTD FROM tb";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD='"+BA.NumberToString(_vcodprod)+"' and CONTROLE ='"+_vcontrole.toUpperCase()+"' ")));
 //BA.debugLineNum = 545;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 546;BA.debugLine="If CurSep.RowCount > 0 Then";
if (true) break;

case 4:
//if
this.state = 7;
if (_cursep.getRowCount()>0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 547;BA.debugLine="Dim vQtdCon As Float = CurSep.GetString(\"QTD\")";
_vqtdcon = (float)(Double.parseDouble(_cursep.GetString("QTD")));
 if (true) break;

case 7:
//C
this.state = 53;
;
 //BA.debugLineNum = 553;BA.debugLine="CurSep.Close";
_cursep.Close();
 if (true) break;
if (true) break;
;
 //BA.debugLineNum = 557;BA.debugLine="If 	cur.RowCount > 0 Then";

case 8:
//if
this.state = 51;
if (_cur.getRowCount()>0) { 
this.state = 10;
}else {
this.state = 50;
}if (true) break;

case 10:
//C
this.state = 11;
 //BA.debugLineNum = 559;BA.debugLine="ProgressDialogShow2(\"Enviando Dados... Aguarde!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Enviando Dados... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 561;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 562;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 563;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 564;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"I";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"ItemConferencia"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 565;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 566;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) &\"Produto";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Produto"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><field name="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DESCRPROD"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 569;BA.debugLine="For i = 0 To cur.RowCount - 1";
if (true) break;

case 11:
//for
this.state = 14;
step25 = 1;
limit25 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
this.state = 54;
if (true) break;

case 54:
//C
this.state = 14;
if ((step25 > 0 && _i <= limit25) || (step25 < 0 && _i >= limit25)) this.state = 13;
if (true) break;

case 55:
//C
this.state = 54;
_i = ((int)(0 + _i + step25)) ;
if (true) break;

case 13:
//C
this.state = 55;
 //BA.debugLineNum = 570;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 572;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 573;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 574;BA.debugLine="Str = Str & \"				<QTDECONF>\" & cur.GetString(\"Q";
_str = _str+"				<QTDECONF>"+_cur.GetString("QUANTIDADE")+"</QTDECONF>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 575;BA.debugLine="Str = Str & \"				<RECONTAGEM>N</RECONTAGEM>\"& C";
_str = _str+"				<RECONTAGEM>N</RECONTAGEM>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 576;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 577;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 578;BA.debugLine="Str = Str & \"				<NUCONFERENCIA>\"& cur.GetStrin";
_str = _str+"				<NUCONFERENCIA>"+_cur.GetString("NUCONFERENCIA")+"</NUCONFERENCIA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 579;BA.debugLine="Str = Str & \"				<SEQUENCIA>\" 	& cur.GetString(";
_str = _str+"				<SEQUENCIA>"+_cur.GetString("SEQUENCIA")+"</SEQUENCIA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 580;BA.debugLine="Str = Str & \"				<CODUSU>\" 		& cur.GetString(\"C";
_str = _str+"				<CODUSU>"+_cur.GetString("CODUSU")+"</CODUSU>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 581;BA.debugLine="Str = Str & \"				<CODBARRA>\"		& cur.GetString(\"";
_str = _str+"				<CODBARRA>"+_cur.GetString("CODBARRA")+"</CODBARRA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 582;BA.debugLine="Str = Str & \"				<CONTROLE>\"		& cur.GetString(\"";
_str = _str+"				<CONTROLE>"+_cur.GetString("CONTROLE")+"</CONTROLE>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 583;BA.debugLine="Str = Str & \"				<CODPROD>\"		& cur.GetString(\"C";
_str = _str+"				<CODPROD>"+_cur.GetString("CODPROD")+"</CODPROD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 584;BA.debugLine="Str = Str & \"				<TIPOVOLUME>N</TIPOVOLUME>\"& C";
_str = _str+"				<TIPOVOLUME>N</TIPOVOLUME>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 585;BA.debugLine="Str = Str & \"				<CODVOLUME>0</CODVOLUME>\"& Chr";
_str = _str+"				<CODVOLUME>0</CODVOLUME>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 586;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 587;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 14:
//C
this.state = 15;
;
 //BA.debugLineNum = 591;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 592;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 593;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 594;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 599;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 600;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePr";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 601;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 602;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.me";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 604;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 605;BA.debugLine="jEnv.Initialize(\"jobProPedItem\", Me)";
_jenv._initialize /*String*/ (processBA,"jobProPedItem",modconfentrproduto.getObject());
 //BA.debugLineNum = 606;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Compl";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 56;
return;
case 56:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 607;BA.debugLine="If ok = False Then";
if (true) break;

case 15:
//if
this.state = 18;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 17;
}if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 608;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 609;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifiqu";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 610;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 612;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 613;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 614;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 616;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 57;
return;
case 57:
//C
this.state = 19;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 618;BA.debugLine="If jEnv.Success Then";
if (true) break;

case 19:
//if
this.state = 48;
if (_jenv._success /*boolean*/ ) { 
this.state = 21;
}else {
this.state = 41;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 619;BA.debugLine="Try";
if (true) break;

case 22:
//try
this.state = 39;
this.catchState = 38;
this.state = 24;
if (true) break;

case 24:
//C
this.state = 25;
this.catchState = 38;
 //BA.debugLineNum = 624;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 625;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 627;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 628;BA.debugLine="root = xml.Parse(jEnv.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 629;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 630;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 631;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 632;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 633;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 634;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 636;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 25:
//if
this.state = 36;
if ((_stat).equals("1")) { 
this.state = 27;
}else {
this.state = 35;
}if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 637;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 639;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 640;BA.debugLine="Try";
if (true) break;

case 28:
//try
this.state = 33;
this.catchState = 32;
this.state = 30;
if (true) break;

case 30:
//C
this.state = 33;
this.catchState = 32;
 //BA.debugLineNum = 642;BA.debugLine="Main.SQL1.ExecNonQuery(\"update tbICC set ENV";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("update tbICC set ENVIADO = 'S' where ENVIADO<>'S' ");
 //BA.debugLineNum = 643;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 32:
//C
this.state = 33;
this.catchState = 38;
 //BA.debugLineNum = 645;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("022151282",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 646;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.M";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 33:
//C
this.state = 36;
this.catchState = 38;
;
 //BA.debugLineNum = 648;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 651;BA.debugLine="IniFinConf(2) '**-- fechamento";
_inifinconf((int) (2));
 if (true) break;

case 35:
//C
this.state = 36;
 //BA.debugLineNum = 654;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 656;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessa";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(parent.mostCurrent._fun._decodebase64 /*String*/ (BA.ObjectToString(_resp.Get((Object)("statusMessage"))))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 36:
//C
this.state = 39;
;
 if (true) break;

case 38:
//C
this.state = 39;
this.catchState = 0;
 //BA.debugLineNum = 660;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 661;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 662;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("022151299",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 663;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 39:
//C
this.state = 48;
this.catchState = 0;
;
 if (true) break;

case 41:
//C
this.state = 42;
 //BA.debugLineNum = 666;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 668;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 669;BA.debugLine="If jEnv.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 42:
//if
this.state = 47;
if (_jenv._errormessage /*String*/ .contains("timeout")) { 
this.state = 44;
}else {
this.state = 46;
}if (true) break;

case 44:
//C
this.state = 47;
 //BA.debugLineNum = 670;BA.debugLine="Msgbox(\"O servidor demorou muito para responde";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 46:
//C
this.state = 47;
 //BA.debugLineNum = 672;BA.debugLine="Msgbox(\"Erro na conexão: \" & jEnv.ErrorMessage";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jenv._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 47:
//C
this.state = 48;
;
 //BA.debugLineNum = 674;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 if (true) break;

case 48:
//C
this.state = 51;
;
 //BA.debugLineNum = 676;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 if (true) break;

case 50:
//C
this.state = 51;
 //BA.debugLineNum = 679;BA.debugLine="Msgbox(\"Não tem registro.\" ,\"Infor.\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não tem registro."),BA.ObjectToCharSequence("Infor."),mostCurrent.activityBA);
 //BA.debugLineNum = 680;BA.debugLine="IniFinConf(2)";
_inifinconf((int) (2));
 if (true) break;

case 51:
//C
this.state = -1;
;
 //BA.debugLineNum = 684;BA.debugLine="End Sub";
if (true) break;
}} 
       catch (Exception e0) {
			
if (catchState == 0)
    throw e0;
else {
    state = catchState;
processBA.setLastException(e0);}
            }
        }
    }
}
public static String  _camscan_result_found(String _retval) throws Exception{
String _v = "";
 //BA.debugLineNum = 147;BA.debugLine="Sub camScan_result_found(retval As String)";
 //BA.debugLineNum = 148;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 149;BA.debugLine="If retval = Null Then Return";
if (_retval== null) { 
if (true) return "";};
 //BA.debugLineNum = 150;BA.debugLine="Dim v As String = retval.Trim";
_v = _retval.trim();
 //BA.debugLineNum = 151;BA.debugLine="If v.Length = 0 Then Return";
if (_v.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 152;BA.debugLine="Select scanTarget";
switch (BA.switchObjectToInt(mostCurrent._scantarget,"PROD","LOTE")) {
case 0: {
 //BA.debugLineNum = 154;BA.debugLine="edtProd.Text = v";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 155;BA.debugLine="edtQtd.RequestFocus";
mostCurrent._edtqtd.RequestFocus();
 break; }
case 1: {
 //BA.debugLineNum = 157;BA.debugLine="edtLote.Text = v";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 158;BA.debugLine="edtQtd.RequestFocus";
mostCurrent._edtqtd.RequestFocus();
 break; }
}
;
 //BA.debugLineNum = 160;BA.debugLine="End Sub";
return "";
}
public static String  _configuraedittextmoderno(anywheresoftware.b4a.objects.EditTextWrapper _et) throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
 //BA.debugLineNum = 170;BA.debugLine="Sub ConfiguraEditTextModerno(et As EditText)";
 //BA.debugLineNum = 172;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 173;BA.debugLine="cd.Initialize2(Colors.White, 2dip,3dip, Colors.RG";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (3)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 174;BA.debugLine="et.Background = cd";
_et.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 177;BA.debugLine="et.TextColor = Colors.Black";
_et.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 178;BA.debugLine="et.HintColor = Colors.RGB(160, 160, 160) ' cinza";
_et.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 179;BA.debugLine="et.TextSize = 16";
_et.setTextSize((float) (16));
 //BA.debugLineNum = 180;BA.debugLine="End Sub";
return "";
}
public static String  _edtlote_action() throws Exception{
 //BA.debugLineNum = 792;BA.debugLine="Sub edtLote_Action";
 //BA.debugLineNum = 793;BA.debugLine="btnContinuar_Click";
_btncontinuar_click();
 //BA.debugLineNum = 795;BA.debugLine="End Sub";
return "";
}
public static String  _edtlote_enterpressed() throws Exception{
 //BA.debugLineNum = 786;BA.debugLine="Sub edtLote_EnterPressed";
 //BA.debugLineNum = 789;BA.debugLine="btnContinuar_Click";
_btncontinuar_click();
 //BA.debugLineNum = 790;BA.debugLine="End Sub";
return "";
}
public static String  _edtlote_longclick() throws Exception{
 //BA.debugLineNum = 166;BA.debugLine="Sub edtLote_LongClick";
 //BA.debugLineNum = 167;BA.debugLine="RequestCamAndShow(\"LOTE\")";
_requestcamandshow("LOTE");
 //BA.debugLineNum = 168;BA.debugLine="End Sub";
return "";
}
public static String  _edtprod_enterpressed() throws Exception{
 //BA.debugLineNum = 781;BA.debugLine="Sub edtProd_EnterPressed";
 //BA.debugLineNum = 783;BA.debugLine="edtLote.RequestFocus";
mostCurrent._edtlote.RequestFocus();
 //BA.debugLineNum = 784;BA.debugLine="End Sub";
return "";
}
public static String  _edtprod_longclick() throws Exception{
 //BA.debugLineNum = 162;BA.debugLine="Sub edtProd_LongClick";
 //BA.debugLineNum = 163;BA.debugLine="RequestCamAndShow(\"PROD\")";
_requestcamandshow("PROD");
 //BA.debugLineNum = 164;BA.debugLine="End Sub";
return "";
}
public static String  _edtprod_textchanged(String _old,String _new) throws Exception{
 //BA.debugLineNum = 276;BA.debugLine="Sub edtProd_TextChanged (Old As String, New As Str";
 //BA.debugLineNum = 279;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 12;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 15;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 16;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 18;BA.debugLine="Private lblPedido As Label";
mostCurrent._lblpedido = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 19;BA.debugLine="Private lblConferente As Label";
mostCurrent._lblconferente = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 20;BA.debugLine="Private lblEndereco As Label";
mostCurrent._lblendereco = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 22;BA.debugLine="Private edtQtd As EditText";
mostCurrent._edtqtd = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 23;BA.debugLine="Private edtProd As EditText";
mostCurrent._edtprod = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 24;BA.debugLine="Private edtLote As EditText";
mostCurrent._edtlote = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Private btnContinuar As Button";
mostCurrent._btncontinuar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private btnEnviar As Button";
mostCurrent._btnenviar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Private btnCancelar As Button";
mostCurrent._btncancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 30;BA.debugLine="Dim IME As IME";
mostCurrent._ime = new anywheresoftware.b4a.objects.IME();
 //BA.debugLineNum = 31;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 32;BA.debugLine="Private lblResult As Label";
mostCurrent._lblresult = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 33;BA.debugLine="Dim tmrLeitura As Timer";
mostCurrent._tmrleitura = new anywheresoftware.b4a.objects.Timer();
 //BA.debugLineNum = 34;BA.debugLine="Private pnlCam As Panel";
mostCurrent._pnlcam = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 35;BA.debugLine="Private camScan As QRCodeReaderView";
mostCurrent._camscan = new qrcodereaderviewwrapper.qrCodeReaderViewWrapper();
 //BA.debugLineNum = 36;BA.debugLine="Private btnCamCancelar As Button";
mostCurrent._btncamcancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private rp As RuntimePermissions";
mostCurrent._rp = new anywheresoftware.b4a.objects.RuntimePermissions();
 //BA.debugLineNum = 38;BA.debugLine="Private scanTarget As String";
mostCurrent._scantarget = "";
 //BA.debugLineNum = 40;BA.debugLine="End Sub";
return "";
}
public static String  _hidecamscanner() throws Exception{
 //BA.debugLineNum = 138;BA.debugLine="Private Sub HideCamScanner";
 //BA.debugLineNum = 139;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 140;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 141;BA.debugLine="End Sub";
return "";
}
public static void  _inifinconf(int _vnum) throws Exception{
ResumableSub_IniFinConf rsub = new ResumableSub_IniFinConf(null,_vnum);
rsub.resume(processBA, null);
}
public static class ResumableSub_IniFinConf extends BA.ResumableSub {
public ResumableSub_IniFinConf(b4a.Wms.modconfentrproduto parent,int _vnum) {
this.parent = parent;
this._vnum = _vnum;
}
b4a.Wms.modconfentrproduto parent;
int _vnum;
String _str = "";
String _strjob = "";
b4a.Wms.httpjob _jifin = null;
boolean _ok = false;
b4a.Wms.xml2map _xml = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _resp = null;
anywheresoftware.b4a.objects.collections.Map _atri = null;
String _stat = "";

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 688;BA.debugLine="ProgressDialogShow2(\"Processando Conferência... A";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Processando Conferência... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 689;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 690;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 691;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 692;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"Re";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Recebimento"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 693;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 695;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 696;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 697;BA.debugLine="Str = Str & \"				<AD_INICONFAPP>\" & vNum & \"</AD_";
_str = _str+"				<AD_INICONFAPP>"+BA.NumberToString(_vnum)+"</AD_INICONFAPP>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 698;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 699;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 700;BA.debugLine="Str = Str & \"				<NURECEBIMENTO>\"& modConfEntrada";
_str = _str+"				<NURECEBIMENTO>"+BA.NumberToString(parent.mostCurrent._modconfentrada._gnurec /*int*/ )+"</NURECEBIMENTO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 701;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 702;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 704;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 705;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 706;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 707;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 710;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 711;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 712;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 713;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 715;BA.debugLine="Dim jIFin As HttpJob";
_jifin = new b4a.Wms.httpjob();
 //BA.debugLineNum = 716;BA.debugLine="jIFin.Initialize(\"jobProPedItem\", Me)";
_jifin._initialize /*String*/ (processBA,"jobProPedItem",modconfentrproduto.getObject());
 //BA.debugLineNum = 717;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 29;
return;
case 29:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 718;BA.debugLine="If ok = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 719;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 720;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 721;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 723;BA.debugLine="jIFin.PostString(strJob, Str)";
_jifin._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 724;BA.debugLine="jIFin.GetRequest.SetContentType(\"text/xml;charset";
_jifin._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 725;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIFin)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jifin);
 //BA.debugLineNum = 727;BA.debugLine="Wait For (jIFin) JobDone(jIFin As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jifin));
this.state = 30;
return;
case 30:
//C
this.state = 5;
_jifin = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 729;BA.debugLine="If jIFin.Success Then";
if (true) break;

case 5:
//if
this.state = 28;
if (_jifin._success /*boolean*/ ) { 
this.state = 7;
}else {
this.state = 21;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 730;BA.debugLine="Try";
if (true) break;

case 8:
//try
this.state = 19;
this.catchState = 18;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 11;
this.catchState = 18;
 //BA.debugLineNum = 733;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 734;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 736;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 737;BA.debugLine="root = xml.Parse(jIFin.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jifin._getstring /*String*/ ());
 //BA.debugLineNum = 738;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 739;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 740;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 741;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 742;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 743;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 745;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 11:
//if
this.state = 16;
if ((_stat).equals("1")) { 
this.state = 13;
}else {
this.state = 15;
}if (true) break;

case 13:
//C
this.state = 16;
 //BA.debugLineNum = 749;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 751;BA.debugLine="Msgbox(\"Enviado com Sucesso!\",\"Atenção!\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Enviado com Sucesso!"),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 752;BA.debugLine="modConferencia.atuaLista = True";
parent.mostCurrent._modconferencia._atualista /*boolean*/  = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 753;BA.debugLine="Activity.Finish";
parent.mostCurrent._activity.Finish();
 if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 756;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 758;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessag";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(parent.mostCurrent._fun._decodebase64 /*String*/ (BA.ObjectToString(_resp.Get((Object)("statusMessage"))))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 16:
//C
this.state = 19;
;
 if (true) break;

case 18:
//C
this.state = 19;
this.catchState = 0;
 //BA.debugLineNum = 762;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 764;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\"& jIFin.E";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"+_jifin._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 19:
//C
this.state = 28;
this.catchState = 0;
;
 if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 767;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 768;BA.debugLine="If jIFin.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 22:
//if
this.state = 27;
if (_jifin._errormessage /*String*/ .contains("timeout")) { 
this.state = 24;
}else {
this.state = 26;
}if (true) break;

case 24:
//C
this.state = 27;
 //BA.debugLineNum = 769;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = 27;
 //BA.debugLineNum = 771;BA.debugLine="Msgbox(\"Erro na conexão: \" & jIFin.ErrorMessage";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jifin._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 27:
//C
this.state = 28;
;
 if (true) break;

case 28:
//C
this.state = -1;
;
 //BA.debugLineNum = 776;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 779;BA.debugLine="End Sub";
if (true) break;
}} 
       catch (Exception e0) {
			
if (catchState == 0)
    throw e0;
else {
    state = catchState;
processBA.setLastException(e0);}
            }
        }
    }
}
public static String  _initcamscanner() throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcamcancelar = null;
 //BA.debugLineNum = 96;BA.debugLine="Private Sub InitCamScanner";
 //BA.debugLineNum = 97;BA.debugLine="pnlCam.Initialize(\"pnlCam\")";
mostCurrent._pnlcam.Initialize(mostCurrent.activityBA,"pnlCam");
 //BA.debugLineNum = 98;BA.debugLine="pnlCam.Color = Colors.Black";
mostCurrent._pnlcam.setColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 99;BA.debugLine="pnlCam.Visible = False";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 100;BA.debugLine="Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlcam.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 102;BA.debugLine="camScan.Initialize(\"camScan\")";
mostCurrent._camscan.Initialize(processBA,"camScan");
 //BA.debugLineNum = 103;BA.debugLine="pnlCam.AddView(camScan, 0, 0, 100%x, 100%y - 70di";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._camscan.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))));
 //BA.debugLineNum = 105;BA.debugLine="btnCamCancelar.Initialize(\"btnCamCancelar\")";
mostCurrent._btncamcancelar.Initialize(mostCurrent.activityBA,"btnCamCancelar");
 //BA.debugLineNum = 106;BA.debugLine="btnCamCancelar.Text = \"Cancelar\"";
mostCurrent._btncamcancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 107;BA.debugLine="btnCamCancelar.TextColor = Colors.White";
mostCurrent._btncamcancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 108;BA.debugLine="Dim cdCamCancelar As ColorDrawable";
_cdcamcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 109;BA.debugLine="cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161)";
_cdcamcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 110;BA.debugLine="btnCamCancelar.Background = cdCamCancelar";
mostCurrent._btncamcancelar.setBackground((android.graphics.drawable.Drawable)(_cdcamcancelar.getObject()));
 //BA.debugLineNum = 111;BA.debugLine="pnlCam.AddView(btnCamCancelar, 0, 100%y - 70dip,";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._btncamcancelar.getObject()),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));
 //BA.debugLineNum = 112;BA.debugLine="End Sub";
return "";
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 10;BA.debugLine="End Sub";
return "";
}
public static void  _requestcamandshow(String _target) throws Exception{
ResumableSub_RequestCamAndShow rsub = new ResumableSub_RequestCamAndShow(null,_target);
rsub.resume(processBA, null);
}
public static class ResumableSub_RequestCamAndShow extends BA.ResumableSub {
public ResumableSub_RequestCamAndShow(b4a.Wms.modconfentrproduto parent,String _target) {
this.parent = parent;
this._target = _target;
}
b4a.Wms.modconfentrproduto parent;
String _target;
String _permission = "";
boolean _result = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 115;BA.debugLine="scanTarget = target";
parent.mostCurrent._scantarget = _target;
 //BA.debugLineNum = 116;BA.debugLine="rp.CheckAndRequest(rp.PERMISSION_CAMERA)";
parent.mostCurrent._rp.CheckAndRequest(processBA,parent.mostCurrent._rp.PERMISSION_CAMERA);
 //BA.debugLineNum = 117;BA.debugLine="Wait For Activity_PermissionResult (Permission As";
anywheresoftware.b4a.keywords.Common.WaitFor("activity_permissionresult", processBA, this, null);
this.state = 5;
return;
case 5:
//C
this.state = 1;
_permission = (String) result[0];
_result = (Boolean) result[1];
;
 //BA.debugLineNum = 118;BA.debugLine="If Result = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_result==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 119;BA.debugLine="Msgbox(\"Permissão de câmera negada.\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Permissão de câmera negada."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 120;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = -1;
;
 //BA.debugLineNum = 122;BA.debugLine="ShowCamScanner";
_showcamscanner();
 //BA.debugLineNum = 123;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _activity_permissionresult(String _permission,boolean _result) throws Exception{
}
public static String  _showcamscanner() throws Exception{
 //BA.debugLineNum = 125;BA.debugLine="Private Sub ShowCamScanner";
 //BA.debugLineNum = 126;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 127;BA.debugLine="pnlCam.Visible = True";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 128;BA.debugLine="pnlCam.BringToFront";
mostCurrent._pnlcam.BringToFront();
 //BA.debugLineNum = 129;BA.debugLine="CallSubDelayed(Me, \"StartCamScan\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconfentrproduto.getObject(),"StartCamScan");
 //BA.debugLineNum = 130;BA.debugLine="End Sub";
return "";
}
public static String  _startcamscan() throws Exception{
 //BA.debugLineNum = 132;BA.debugLine="Private Sub StartCamScan";
 //BA.debugLineNum = 133;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 134;BA.debugLine="If pnlCam.Visible = False Then Return";
if (mostCurrent._pnlcam.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 135;BA.debugLine="If camScan.IsInitialized Then camScan.startScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.startScan();};
 //BA.debugLineNum = 136;BA.debugLine="End Sub";
return "";
}
public static String  _tmrleitura_tick() throws Exception{
String _codigo = "";
 //BA.debugLineNum = 281;BA.debugLine="Sub tmrLeitura_Tick";
 //BA.debugLineNum = 282;BA.debugLine="tmrLeitura.Enabled = False";
mostCurrent._tmrleitura.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 283;BA.debugLine="Dim codigo As String = edtProd.Text.Trim";
_codigo = mostCurrent._edtprod.getText().trim();
 //BA.debugLineNum = 284;BA.debugLine="If codigo.Length < 8 Then";
if (_codigo.length()<8) { 
 //BA.debugLineNum = 285;BA.debugLine="ToastMessageShow(\"Leitura inválida, use o leitor";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Leitura inválida, use o leitor!"),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 286;BA.debugLine="edtProd.Text = \"\"";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 }else {
 //BA.debugLineNum = 288;BA.debugLine="edtLote.RequestFocus";
mostCurrent._edtlote.RequestFocus();
 };
 //BA.debugLineNum = 290;BA.debugLine="End Sub";
return "";
}
}
