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

public class modconfproduto extends Activity implements B4AActivity{
	public static modconfproduto mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = true;
	public static final boolean includeTitle = false;
    public static WeakReference<Activity> previousOne;
    public static boolean dontPause;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modconfproduto");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modconfproduto).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modconfproduto");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modconfproduto", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modconfproduto) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modconfproduto) Resume **");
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
		return modconfproduto.class;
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
            BA.LogInfo("** Activity (modconfproduto) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modconfproduto) Pause event (activity is not paused). **");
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
            modconfproduto mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modconfproduto) Resume **");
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
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblresult = null;
public static String _etiquetamodo = "";
public static int _etiquetaaprovador = 0;
public static int _etiquetanunota = 0;
public static boolean _etiquetaconcluida = false;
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
public b4a.Wms.modconfentrada _modconfentrada = null;
public b4a.Wms.modconfentrproduto _modconfentrproduto = null;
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
 //BA.debugLineNum = 44;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 46;BA.debugLine="Activity.LoadLayout(\"actvConfProduto\")";
mostCurrent._activity.LoadLayout("actvConfProduto",mostCurrent.activityBA);
 //BA.debugLineNum = 48;BA.debugLine="fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 49;BA.debugLine="EtiquetaModo = \"\"";
mostCurrent._etiquetamodo = "";
 //BA.debugLineNum = 50;BA.debugLine="EtiquetaAprovador = 0";
_etiquetaaprovador = (int) (0);
 //BA.debugLineNum = 51;BA.debugLine="EtiquetaNunota = 0";
_etiquetanunota = (int) (0);
 //BA.debugLineNum = 52;BA.debugLine="EtiquetaConcluida = False";
_etiquetaconcluida = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 54;BA.debugLine="lblPedido.Text = \"Pedido: \" & modConferencia.GNun";
mostCurrent._lblpedido.setText(BA.ObjectToCharSequence("Pedido: "+BA.NumberToString(mostCurrent._modconferencia._gnunota /*int*/ )));
 //BA.debugLineNum = 55;BA.debugLine="lblConferente.Text = \"Conferente: \" & Main.Usuari";
mostCurrent._lblconferente.setText(BA.ObjectToCharSequence("Conferente: "+mostCurrent._main._usuario /*String*/ ));
 //BA.debugLineNum = 56;BA.debugLine="lblEndereco.Text = \"End: \" & modConferencia.GEnd";
mostCurrent._lblendereco.setText(BA.ObjectToCharSequence("End: "+mostCurrent._modconferencia._gend /*String*/ ));
 //BA.debugLineNum = 58;BA.debugLine="ConfiguraEditTextModerno(edtQtd)";
_configuraedittextmoderno(mostCurrent._edtqtd);
 //BA.debugLineNum = 59;BA.debugLine="ConfiguraEditTextModerno(edtProd)";
_configuraedittextmoderno(mostCurrent._edtprod);
 //BA.debugLineNum = 60;BA.debugLine="ConfiguraEditTextModerno(edtLote)";
_configuraedittextmoderno(mostCurrent._edtlote);
 //BA.debugLineNum = 62;BA.debugLine="If modConferencia.Status = \"Conferencia com diver";
if ((mostCurrent._modconferencia._status /*String*/ ).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 63;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 64;BA.debugLine="Try";
try { //BA.debugLineNum = 66;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbICC \")";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbICC ");
 //BA.debugLineNum = 67;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e19) {
			processBA.setLastException(e19); //BA.debugLineNum = 69;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("016056345",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 70;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 72;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 };
 //BA.debugLineNum = 75;BA.debugLine="AtuaCodBarra(modConferencia.GNunota)";
_atuacodbarra(BA.NumberToString(mostCurrent._modconferencia._gnunota /*int*/ ));
 //BA.debugLineNum = 77;BA.debugLine="If modConferencia.GNuconf = 0 Then";
if (mostCurrent._modconferencia._gnuconf /*int*/ ==0) { 
 //BA.debugLineNum = 78;BA.debugLine="IniFinConf(1) '-- param 1 iniciar";
_inifinconf((int) (1));
 };
 //BA.debugLineNum = 82;BA.debugLine="IME.Initialize(\"IME\")";
mostCurrent._ime.Initialize("IME");
 //BA.debugLineNum = 83;BA.debugLine="IME.AddHandleActionEvent(edtLote) ' edtTexto é o";
mostCurrent._ime.AddHandleActionEvent((android.widget.EditText)(mostCurrent._edtlote.getObject()),mostCurrent.activityBA);
 //BA.debugLineNum = 84;BA.debugLine="IME.AddHandleActionEvent(edtProd) ' edtTexto é o";
mostCurrent._ime.AddHandleActionEvent((android.widget.EditText)(mostCurrent._edtprod.getObject()),mostCurrent.activityBA);
 //BA.debugLineNum = 86;BA.debugLine="InitCamScanner";
_initcamscanner();
 //BA.debugLineNum = 88;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 189;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 190;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 191;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 192;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 185;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 187;BA.debugLine="End Sub";
return "";
}
public static void  _atuacodbarra(String _vnunota) throws Exception{
ResumableSub_AtuaCodBarra rsub = new ResumableSub_AtuaCodBarra(null,_vnunota);
rsub.resume(processBA, null);
}
public static class ResumableSub_AtuaCodBarra extends BA.ResumableSub {
public ResumableSub_AtuaCodBarra(b4a.Wms.modconfproduto parent,String _vnunota) {
this.parent = parent;
this._vnunota = _vnunota;
}
b4a.Wms.modconfproduto parent;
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
int step51;
int limit51;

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
 //BA.debugLineNum = 282;BA.debugLine="ProgressDialogShow2(\"Atualizando Cód. Barras. Agu";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando Cód. Barras. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 283;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 286;BA.debugLine="vSql = \" Select CODPROD,CODBARRA,CODVOL,QUANTIDAD";
_vsql = " Select CODPROD,CODBARRA,CODVOL,QUANTIDADE "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 287;BA.debugLine="vSql = vSql & \" from VFXEAN \"&Chr(13)";
_vsql = _vsql+" from VFXEAN "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 288;BA.debugLine="vSql = vSql & \" where TABELA<> 'TGFEST' AND \"&Chr";
_vsql = _vsql+" where TABELA<> 'TGFEST' AND "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 289;BA.debugLine="vSql = vSql & \" CODPROD IN (\"&Chr(13)";
_vsql = _vsql+" CODPROD IN ("+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 290;BA.debugLine="vSql = vSql & \"				Select CODPROD \"&Chr(13)";
_vsql = _vsql+"				Select CODPROD "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 291;BA.debugLine="vSql = vSql & \"				FROM TGWITT \"&Chr(13)";
_vsql = _vsql+"				FROM TGWITT "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 292;BA.debugLine="vSql = vSql & \"				WHERE NUTAREFA = (Select NUTAR";
_vsql = _vsql+"				WHERE NUTAREFA = (Select NUTAREFA from TGWSEP WHERE nunota = "+_vnunota+" and NUSEPARACAO = "+BA.NumberToString(parent.mostCurrent._modconferencia._gnusep /*int*/ )+" ) "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 293;BA.debugLine="vSql = vSql & \"				GROUP BY CODPROD\"&Chr(13)";
_vsql = _vsql+"				GROUP BY CODPROD"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 294;BA.debugLine="vSql = vSql & \"				)\"&Chr(13)";
_vsql = _vsql+"				)"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 295;BA.debugLine="vSql = vSql & \" GROUP BY CODPROD,CODBARRA,CODVOL,";
_vsql = _vsql+" GROUP BY CODPROD,CODBARRA,CODVOL,QUANTIDADE"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 298;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 299;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 300;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 301;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 302;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 303;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 305;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 306;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 307;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 308;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 309;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 312;BA.debugLine="Dim jAtua As HttpJob";
_jatua = new b4a.Wms.httpjob();
 //BA.debugLineNum = 313;BA.debugLine="jAtua.Initialize(\"\" , Me)";
_jatua._initialize /*String*/ (processBA,"",modconfproduto.getObject());
 //BA.debugLineNum = 314;BA.debugLine="jAtua.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jatua._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 315;BA.debugLine="jAtua.GetRequest.SetContentType(\"application/json";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 316;BA.debugLine="jAtua.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 317;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jAtua)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jatua);
 //BA.debugLineNum = 319;BA.debugLine="Wait For (jAtua) JobDone(jAtua As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jatua));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jatua = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 321;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 322;BA.debugLine="JSON.Initialize(jAtua.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jatua._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 324;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 325;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 326;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 327;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 328;BA.debugLine="If status = 1 Then";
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
 //BA.debugLineNum = 329;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 330;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 331;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 333;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 334;BA.debugLine="Try";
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
 //BA.debugLineNum = 335;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbCodbarra ");
 //BA.debugLineNum = 336;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 338;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("016973882",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 339;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 341;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 343;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 23;
step51 = 1;
limit51 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 23;
if ((step51 > 0 && _i <= limit51) || (step51 < 0 && _i >= limit51)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step51)) ;
if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 344;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 346;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 347;BA.debugLine="Try";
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
 //BA.debugLineNum = 348;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbCodbarra VALUES('"+BA.ObjectToString(_elementdata.Get((int) (0)))+"','"+BA.ObjectToString(_elementdata.Get((int) (1)))+"','"+BA.ObjectToString(_elementdata.Get((int) (2)))+"','"+BA.ObjectToString(_elementdata.Get((int) (3)))+"' )");
 //BA.debugLineNum = 349;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 353;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("016973897",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 354;BA.debugLine="Msgbox(\"Error: \" & LastException.Message, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 356;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 360;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 361;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 362;BA.debugLine="AtuaItensSep(vNunota)";
_atuaitenssep(_vnunota);
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 366;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 367;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 368;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 369;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 370;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 375;BA.debugLine="End Sub";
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
public static void  _atuaitenssep(String _vnunota) throws Exception{
ResumableSub_AtuaItensSep rsub = new ResumableSub_AtuaItensSep(null,_vnunota);
rsub.resume(processBA, null);
}
public static class ResumableSub_AtuaItensSep extends BA.ResumableSub {
public ResumableSub_AtuaItensSep(b4a.Wms.modconfproduto parent,String _vnunota) {
this.parent = parent;
this._vnunota = _vnunota;
}
b4a.Wms.modconfproduto parent;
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
int step47;
int limit47;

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
 //BA.debugLineNum = 378;BA.debugLine="ProgressDialogShow2(\"Atualizando Itens Nota. Agua";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando Itens Nota. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 379;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 381;BA.debugLine="vSql = \" Select NUTAREFA,CODPROD,RTRIM(CONTROLE)";
_vsql = " Select NUTAREFA,CODPROD,RTRIM(CONTROLE) AS CONTROLE, SUM(QTDDEST) As QTD "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 382;BA.debugLine="vSql = vSql & \" FROM TGWITT  \"&Chr(13)";
_vsql = _vsql+" FROM TGWITT  "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 383;BA.debugLine="vSql = vSql & \" WHERE NUTAREFA = (Select top 1 NU";
_vsql = _vsql+" WHERE NUTAREFA = (Select top 1 NUTAREFA FROM TGWSEP WHERE NUNOTA = "+_vnunota+" and NUSEPARACAO = "+BA.NumberToString(parent.mostCurrent._modconferencia._gnusep /*int*/ )+") "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 384;BA.debugLine="vSql = vSql & \" And SITUACAO = 'F' \"&Chr(13)";
_vsql = _vsql+" And SITUACAO = 'F' "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 385;BA.debugLine="vSql = vSql & \" group by NUTAREFA,CODPROD,CONTROL";
_vsql = _vsql+" group by NUTAREFA,CODPROD,CONTROLE "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 386;BA.debugLine="vSql = vSql & \" ORDER BY 2 \"&Chr(13)";
_vsql = _vsql+" ORDER BY 2 "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 389;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 390;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 391;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 392;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 393;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 394;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 396;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 397;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 398;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 399;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 400;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 403;BA.debugLine="Dim jIten As HttpJob";
_jiten = new b4a.Wms.httpjob();
 //BA.debugLineNum = 404;BA.debugLine="jIten.Initialize(\"\" , Me)";
_jiten._initialize /*String*/ (processBA,"",modconfproduto.getObject());
 //BA.debugLineNum = 405;BA.debugLine="jIten.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jiten._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 406;BA.debugLine="jIten.GetRequest.SetContentType(\"application/json";
_jiten._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 407;BA.debugLine="jIten.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jiten._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 408;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIten)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jiten);
 //BA.debugLineNum = 410;BA.debugLine="Wait For (jIten) JobDone(jIten As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jiten));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jiten = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 412;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 413;BA.debugLine="JSON.Initialize(jIten.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jiten._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 415;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 416;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 417;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 418;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 419;BA.debugLine="If status = 1 Then";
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
 //BA.debugLineNum = 420;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 421;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 422;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 424;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 425;BA.debugLine="Try";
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
 //BA.debugLineNum = 426;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbITT \")";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbITT ");
 //BA.debugLineNum = 427;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 429;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("017039412",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 430;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 432;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 434;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 23;
step47 = 1;
limit47 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 23;
if ((step47 > 0 && _i <= limit47) || (step47 < 0 && _i >= limit47)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step47)) ;
if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 435;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 437;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 438;BA.debugLine="Try";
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
 //BA.debugLineNum = 441;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbITT (NUT";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbITT (NUTAREFA,CODPROD,CONTROLE,QTD )  VALUES('"+BA.ObjectToString(_elementdata.Get((int) (0)))+"','"+BA.ObjectToString(_elementdata.Get((int) (1)))+"','"+BA.ObjectToString(_elementdata.Get((int) (2)))+"','"+BA.ObjectToString(_elementdata.Get((int) (3)))+"' )");
 //BA.debugLineNum = 442;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 446;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("017039429",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 447;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mes";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 449;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 453;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 454;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 456;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 457;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 //BA.debugLineNum = 458;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 459;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 460;BA.debugLine="ToastMessageShow(\"Error: \" & statusMessage, True";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+_statusmessage),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 463;BA.debugLine="jIten.Release";
_jiten._release /*String*/ ();
 //BA.debugLineNum = 464;BA.debugLine="End Sub";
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
public static String  _atualizarresumoetiqueta(int _nunota) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
int _concluidos = 0;
int _i = 0;
int _codprod = 0;
float _qtdreq = 0f;
float _qtdcon = 0f;
int _total = 0;
int _faltam = 0;
 //BA.debugLineNum = 830;BA.debugLine="Private Sub AtualizarResumoEtiqueta(nunota As Int)";
 //BA.debugLineNum = 831;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 832;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT CODPROD, SUM(QT";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODPROD, SUM(QTD) AS QTDREQ FROM tbITT GROUP BY CODPROD")));
 //BA.debugLineNum = 833;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 835;BA.debugLine="Dim concluidos As Int = 0";
_concluidos = (int) (0);
 //BA.debugLineNum = 836;BA.debugLine="For i = 0 To cur.RowCount - 1";
{
final int step5 = 1;
final int limit5 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 837;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 838;BA.debugLine="Dim codprod As Int = cur.GetInt(\"CODPROD\")";
_codprod = _cur.GetInt("CODPROD");
 //BA.debugLineNum = 839;BA.debugLine="Dim qtdReq As Float = cur.GetString(\"QTDREQ\")";
_qtdreq = (float)(Double.parseDouble(_cur.GetString("QTDREQ")));
 //BA.debugLineNum = 840;BA.debugLine="Dim qtdCon As Float = Main.SQL1.ExecQuerySingleR";
_qtdcon = (float)(Double.parseDouble(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = "+BA.NumberToString(_nunota)+" AND CODPROD = "+BA.NumberToString(_codprod))));
 //BA.debugLineNum = 841;BA.debugLine="If qtdCon >= qtdReq Then concluidos = concluidos";
if (_qtdcon>=_qtdreq) { 
_concluidos = (int) (_concluidos+1);};
 }
};
 //BA.debugLineNum = 844;BA.debugLine="Dim total As Int = cur.RowCount";
_total = _cur.getRowCount();
 //BA.debugLineNum = 845;BA.debugLine="cur.Close";
_cur.Close();
 //BA.debugLineNum = 847;BA.debugLine="Dim faltam As Int = total - concluidos";
_faltam = (int) (_total-_concluidos);
 //BA.debugLineNum = 848;BA.debugLine="If faltam <= 0 Then";
if (_faltam<=0) { 
 //BA.debugLineNum = 849;BA.debugLine="EtiquetaConcluida = True";
_etiquetaconcluida = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 850;BA.debugLine="Msgbox(\"Conferência concluída!\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Conferência concluída!"),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 }else {
 //BA.debugLineNum = 852;BA.debugLine="ToastMessageShow(\"Faltam \" & faltam & \" produto(";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Faltam "+BA.NumberToString(_faltam)+" produto(s) para concluir."),anywheresoftware.b4a.keywords.Common.False);
 };
 //BA.debugLineNum = 854;BA.debugLine="End Sub";
return "";
}
public static String  _btncamcancelar_click() throws Exception{
 //BA.debugLineNum = 241;BA.debugLine="Sub btnCamCancelar_Click";
 //BA.debugLineNum = 242;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 243;BA.debugLine="End Sub";
return "";
}
public static String  _btncancelar_click() throws Exception{
 //BA.debugLineNum = 1183;BA.debugLine="Sub btnCancelar_Click";
 //BA.debugLineNum = 1184;BA.debugLine="Activity.Finish";
mostCurrent._activity.Finish();
 //BA.debugLineNum = 1185;BA.debugLine="End Sub";
return "";
}
public static void  _btncontinuar_click() throws Exception{
ResumableSub_btnContinuar_Click rsub = new ResumableSub_btnContinuar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnContinuar_Click extends BA.ResumableSub {
public ResumableSub_btnContinuar_Click(b4a.Wms.modconfproduto parent) {
this.parent = parent;
}
b4a.Wms.modconfproduto parent;
String _raw = "";
boolean _handled = false;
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
 //BA.debugLineNum = 881;BA.debugLine="Dim raw As String = edtProd.Text.Trim";
_raw = parent.mostCurrent._edtprod.getText().trim();
 //BA.debugLineNum = 882;BA.debugLine="Wait For (HandleEtiquetaScan(raw)) Complete (hand";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _handleetiquetascan(_raw));
this.state = 49;
return;
case 49:
//C
this.state = 1;
_handled = (Boolean) result[0];
;
 //BA.debugLineNum = 883;BA.debugLine="If handled Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (_handled) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) return ;
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 885;BA.debugLine="Dim CurPro As Cursor";
_curpro = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 886;BA.debugLine="Dim CurSep,Cur As Cursor";
_cursep = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 889;BA.debugLine="Dim vCodBar As String";
_vcodbar = "";
 //BA.debugLineNum = 890;BA.debugLine="Dim vCodProd As String";
_vcodprod = "";
 //BA.debugLineNum = 891;BA.debugLine="Dim vQtdSep,vQtdDig,vQtdSal,vQtdCodBarra As Float";
_vqtdsep = 0f;
_vqtddig = 0f;
_vqtdsal = 0f;
_vqtdcodbarra = 0f;
 //BA.debugLineNum = 892;BA.debugLine="Dim vControle As String";
_vcontrole = "";
 //BA.debugLineNum = 893;BA.debugLine="Dim vSeq As Int";
_vseq = 0;
 //BA.debugLineNum = 895;BA.debugLine="vCodBar = raw";
_vcodbar = _raw;
 //BA.debugLineNum = 896;BA.debugLine="vControle = edtLote.Text.Trim";
_vcontrole = parent.mostCurrent._edtlote.getText().trim();
 //BA.debugLineNum = 897;BA.debugLine="vQtdDig = edtQtd.Text.Trim";
_vqtddig = (float)(Double.parseDouble(parent.mostCurrent._edtqtd.getText().trim()));
 //BA.debugLineNum = 899;BA.debugLine="CurPro = Main.SQL1.ExecQuery(\"SELECT CODPROD, QUA";
_curpro = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODPROD, QUANTIDADE FROM tbCodbarra WHERE CODBARRA = '"+_vcodbar+"' ")));
 //BA.debugLineNum = 900;BA.debugLine="CurPro.Position = 0";
_curpro.setPosition((int) (0));
 //BA.debugLineNum = 901;BA.debugLine="If CurPro.RowCount = 0 Then";
if (true) break;

case 7:
//if
this.state = 10;
if (_curpro.getRowCount()==0) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 902;BA.debugLine="Msgbox(\"O produto \"&vCodBar&\" não pertence ao pe";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O produto "+_vcodbar+" não pertence ao pedido/nota. "),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 903;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 904;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 905;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 906;BA.debugLine="edtQtd.Text = 1";
parent.mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 907;BA.debugLine="edtProd.Text=\"\"";
parent.mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 908;BA.debugLine="edtLote.Text=\"\"";
parent.mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 909;BA.debugLine="edtProd.RequestFocus";
parent.mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 911;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 913;BA.debugLine="vCodProd = CurPro.GetString(\"CODPROD\")";
_vcodprod = _curpro.GetString("CODPROD");
 //BA.debugLineNum = 914;BA.debugLine="vQtdCodBarra = CurPro.GetString(\"QUANTIDADE\")";
_vqtdcodbarra = (float)(Double.parseDouble(_curpro.GetString("QUANTIDADE")));
 //BA.debugLineNum = 915;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 918;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT SEQUENCIA FR";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT SEQUENCIA FROM tbICC order by SEQUENCIA desc LIMIT 1")));
 //BA.debugLineNum = 919;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 920;BA.debugLine="If CurSep.RowCount > 0 Then";
if (true) break;

case 11:
//if
this.state = 16;
if (_cursep.getRowCount()>0) { 
this.state = 13;
}else {
this.state = 15;
}if (true) break;

case 13:
//C
this.state = 16;
 //BA.debugLineNum = 922;BA.debugLine="vSeq = CurSep.GetInt(\"SEQUENCIA\") + 1";
_vseq = (int) (_cursep.GetInt("SEQUENCIA")+1);
 if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 924;BA.debugLine="vSeq = 1";
_vseq = (int) (1);
 if (true) break;

case 16:
//C
this.state = 17;
;
 //BA.debugLineNum = 926;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 929;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT QTD FROM tbI";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD='"+_vcodprod+"' and CONTROLE ='"+_vcontrole.toUpperCase()+"' ")));
 //BA.debugLineNum = 930;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 931;BA.debugLine="If CurSep.RowCount = 0 Then";
if (true) break;

case 17:
//if
this.state = 20;
if (_cursep.getRowCount()==0) { 
this.state = 19;
}if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 932;BA.debugLine="Msgbox(\"Não houve separação do produto: \" & vCod";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não houve separação do produto: "+_vcodbar+" com lote: "+_vcontrole.toUpperCase()),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 933;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 934;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 935;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 937;BA.debugLine="edtQtd.Text = 1";
parent.mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 938;BA.debugLine="edtProd.Text=\"\"";
parent.mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 939;BA.debugLine="edtLote.Text=\"\"";
parent.mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 940;BA.debugLine="edtProd.RequestFocus";
parent.mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 942;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 20:
//C
this.state = 21;
;
 //BA.debugLineNum = 944;BA.debugLine="vQtdSep = CurSep.GetString(\"QTD\")";
_vqtdsep = (float)(Double.parseDouble(_cursep.GetString("QTD")));
 //BA.debugLineNum = 945;BA.debugLine="CurSep.Close";
_cursep.Close();
 //BA.debugLineNum = 949;BA.debugLine="Cur = Main.SQL1.ExecQuery(\"SELECT NUCONFERENCIA,S";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUCONFERENCIA,SEQUENCIA,CODUSU,CODBARRA,CONTROLE,QUANTIDADE,CODPROD  FROM tbICC WHERE CODPROD='"+_vcodprod+"' and CONTROLE ='"+_vcontrole.toUpperCase()+"' ")));
 //BA.debugLineNum = 950;BA.debugLine="Cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 951;BA.debugLine="If Cur.RowCount > 0 Then";
if (true) break;

case 21:
//if
this.state = 24;
if (_cur.getRowCount()>0) { 
this.state = 23;
}if (true) break;

case 23:
//C
this.state = 24;
 //BA.debugLineNum = 952;BA.debugLine="vQtdSal = Cur.GetString(\"QUANTIDADE\")";
_vqtdsal = (float)(Double.parseDouble(_cur.GetString("QUANTIDADE")));
 if (true) break;

case 24:
//C
this.state = 25;
;
 //BA.debugLineNum = 961;BA.debugLine="vQtdDig = (vQtdCodBarra*vQtdDig)";
_vqtddig = (float) ((_vqtdcodbarra*_vqtddig));
 //BA.debugLineNum = 962;BA.debugLine="Log(\"Qtd Código Barras: \"&(vQtdDig))";
anywheresoftware.b4a.keywords.Common.LogImpl("017760338","Qtd Código Barras: "+BA.NumberToString((_vqtddig)),0);
 //BA.debugLineNum = 979;BA.debugLine="If Cur.RowCount = 0 Then";
if (true) break;

case 25:
//if
this.state = 42;
if (_cur.getRowCount()==0) { 
this.state = 27;
}else {
this.state = 35;
}if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 980;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 981;BA.debugLine="Try";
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
 //BA.debugLineNum = 982;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbICC VALUE";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbICC VALUES('"+BA.NumberToString(parent.mostCurrent._modconferencia._gnuconf /*int*/ )+"',"+BA.NumberToString(_vseq)+",'"+parent.mostCurrent._main._codusu /*String*/ +"','"+_vcodbar+"','"+_vcontrole+"',"+BA.NumberToString(_vqtddig)+","+_vcodprod+",'N' )");
 //BA.debugLineNum = 983;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 32:
//C
this.state = 33;
this.catchState = 0;
 //BA.debugLineNum = 985;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("017760361",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 986;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 33:
//C
this.state = 42;
this.catchState = 0;
;
 //BA.debugLineNum = 988;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;

case 35:
//C
this.state = 36;
 //BA.debugLineNum = 990;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 991;BA.debugLine="Try";
if (true) break;

case 36:
//try
this.state = 41;
this.catchState = 40;
this.state = 38;
if (true) break;

case 38:
//C
this.state = 41;
this.catchState = 40;
 //BA.debugLineNum = 992;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 993;BA.debugLine="vSql = \"update tbICC set QUANTIDADE = \"& (vQtdD";
_vsql = "update tbICC set QUANTIDADE = "+BA.NumberToString((_vqtddig+_vqtdsal));
 //BA.debugLineNum = 994;BA.debugLine="vSql = vSql & \" , ENVIADO='N' \"";
_vsql = _vsql+" , ENVIADO='N' ";
 //BA.debugLineNum = 995;BA.debugLine="vSql = vSql & \" where CODBARRA = \"&vCodBar";
_vsql = _vsql+" where CODBARRA = "+_vcodbar;
 //BA.debugLineNum = 996;BA.debugLine="vSql = vSql & \" and CONTROLE = '\"&vControle.ToU";
_vsql = _vsql+" and CONTROLE = '"+_vcontrole.toUpperCase()+"'";
 //BA.debugLineNum = 998;BA.debugLine="Main.SQL1.ExecNonQuery(vSql)";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery(_vsql);
 //BA.debugLineNum = 999;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 40:
//C
this.state = 41;
this.catchState = 0;
 //BA.debugLineNum = 1002;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("017760378",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 1003;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 41:
//C
this.state = 42;
this.catchState = 0;
;
 //BA.debugLineNum = 1005;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;

case 42:
//C
this.state = 43;
;
 //BA.debugLineNum = 1007;BA.debugLine="Cur.Close";
_cur.Close();
 //BA.debugLineNum = 1012;BA.debugLine="If (vQtdDig+vQtdSal) > vQtdSep Then";
if (true) break;

case 43:
//if
this.state = 48;
if ((_vqtddig+_vqtdsal)>_vqtdsep) { 
this.state = 45;
}else {
this.state = 47;
}if (true) break;

case 45:
//C
this.state = 48;
 //BA.debugLineNum = 1013;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 1014;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 if (true) break;

case 47:
//C
this.state = 48;
 //BA.debugLineNum = 1016;BA.debugLine="lblResult.Text = \"OK\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 1017;BA.debugLine="lblResult.TextColor = Colors.Green";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Green);
 if (true) break;

case 48:
//C
this.state = -1;
;
 //BA.debugLineNum = 1021;BA.debugLine="edtQtd.Text = 1";
parent.mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 1022;BA.debugLine="edtProd.Text=\"\"";
parent.mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1023;BA.debugLine="edtLote.Text=\"\"";
parent.mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1024;BA.debugLine="edtProd.RequestFocus";
parent.mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 1026;BA.debugLine="End Sub";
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
public static void  _btnenviar_click() throws Exception{
ResumableSub_btnEnviar_Click rsub = new ResumableSub_btnEnviar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnEnviar_Click extends BA.ResumableSub {
public ResumableSub_btnEnviar_Click(b4a.Wms.modconfproduto parent) {
this.parent = parent;
}
b4a.Wms.modconfproduto parent;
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
 //BA.debugLineNum = 1030;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 1031;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUCONFERENCIA, S";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUCONFERENCIA, SEQUENCIA, CODUSU, CODBARRA, CONTROLE, QUANTIDADE, CODPROD FROM tbICC where ENVIADO<>'S' ")));
 //BA.debugLineNum = 1032;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 1033;BA.debugLine="For i = 0 To cur.RowCount - 1";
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
 //BA.debugLineNum = 1034;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 1036;BA.debugLine="Dim vCodProd As Int = cur.GetString(\"CODPROD\")";
_vcodprod = (int)(Double.parseDouble(_cur.GetString("CODPROD")));
 //BA.debugLineNum = 1037;BA.debugLine="Dim vControle As String = cur.GetString(\"CONTROL";
_vcontrole = _cur.GetString("CONTROLE");
 //BA.debugLineNum = 1038;BA.debugLine="Dim vQtdSep As Float = cur.GetString(\"QUANTIDADE";
_vqtdsep = (float)(Double.parseDouble(_cur.GetString("QUANTIDADE")));
 //BA.debugLineNum = 1040;BA.debugLine="Dim CurSep As Cursor";
_cursep = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 1041;BA.debugLine="CurSep = Main.SQL1.ExecQuery(\"SELECT QTD FROM tb";
_cursep = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD='"+BA.NumberToString(_vcodprod)+"' and CONTROLE ='"+_vcontrole.toUpperCase()+"' ")));
 //BA.debugLineNum = 1042;BA.debugLine="CurSep.Position = 0";
_cursep.setPosition((int) (0));
 //BA.debugLineNum = 1043;BA.debugLine="If CurSep.RowCount > 0 Then";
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
 //BA.debugLineNum = 1044;BA.debugLine="Dim vQtdCon As Float = CurSep.GetString(\"QTD\")";
_vqtdcon = (float)(Double.parseDouble(_cursep.GetString("QTD")));
 if (true) break;

case 7:
//C
this.state = 53;
;
 //BA.debugLineNum = 1050;BA.debugLine="CurSep.Close";
_cursep.Close();
 if (true) break;
if (true) break;
;
 //BA.debugLineNum = 1054;BA.debugLine="If 	cur.RowCount > 0 Then";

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
 //BA.debugLineNum = 1056;BA.debugLine="ProgressDialogShow2(\"Enviando Dados... Aguarde!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Enviando Dados... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1058;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 1059;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1060;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1061;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"I";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"ItemConferencia"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1062;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1063;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) &\"Produto";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Produto"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><field name="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DESCRPROD"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1066;BA.debugLine="For i = 0 To cur.RowCount - 1";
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
 //BA.debugLineNum = 1067;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 1069;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1070;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1071;BA.debugLine="Str = Str & \"				<QTDECONF>\" & cur.GetString(\"QU";
_str = _str+"				<QTDECONF>"+_cur.GetString("QUANTIDADE")+"</QTDECONF>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1072;BA.debugLine="Str = Str & \"				<RECONTAGEM>N</RECONTAGEM>\"& Ch";
_str = _str+"				<RECONTAGEM>N</RECONTAGEM>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1073;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1074;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1075;BA.debugLine="Str = Str & \"				<NUCONFERENCIA>\"& cur.GetString";
_str = _str+"				<NUCONFERENCIA>"+_cur.GetString("NUCONFERENCIA")+"</NUCONFERENCIA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1076;BA.debugLine="Str = Str & \"				<SEQUENCIA>\" 	& cur.GetString(\"";
_str = _str+"				<SEQUENCIA>"+_cur.GetString("SEQUENCIA")+"</SEQUENCIA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1077;BA.debugLine="Str = Str & \"				<CODUSU>\" 		& cur.GetString(\"CO";
_str = _str+"				<CODUSU>"+_cur.GetString("CODUSU")+"</CODUSU>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1078;BA.debugLine="Str = Str & \"				<CODBARRA>\"		& cur.GetString(\"C";
_str = _str+"				<CODBARRA>"+_cur.GetString("CODBARRA")+"</CODBARRA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1079;BA.debugLine="Str = Str & \"				<CONTROLE>\"		& cur.GetString(\"C";
_str = _str+"				<CONTROLE>"+_cur.GetString("CONTROLE")+"</CONTROLE>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1080;BA.debugLine="Str = Str & \"				<CODPROD>\"		& cur.GetString(\"CO";
_str = _str+"				<CODPROD>"+_cur.GetString("CODPROD")+"</CODPROD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1081;BA.debugLine="Str = Str & \"				<TIPOVOLUME>N</TIPOVOLUME>\"& Ch";
_str = _str+"				<TIPOVOLUME>N</TIPOVOLUME>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1082;BA.debugLine="Str = Str & \"				<CODVOLUME>0</CODVOLUME>\"& Chr(";
_str = _str+"				<CODVOLUME>0</CODVOLUME>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1083;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1084;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 14:
//C
this.state = 15;
;
 //BA.debugLineNum = 1088;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1089;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1090;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1091;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1096;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 1097;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1098;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 1099;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 1101;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1102;BA.debugLine="jEnv.Initialize(\"jobProPedItem\", Me)";
_jenv._initialize /*String*/ (processBA,"jobProPedItem",modconfproduto.getObject());
 //BA.debugLineNum = 1103;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 56;
return;
case 56:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1104;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 1105;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1106;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 1107;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1109;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 1110;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 1111;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 1113;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 57;
return;
case 57:
//C
this.state = 19;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1115;BA.debugLine="If jEnv.Success Then";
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
 //BA.debugLineNum = 1116;BA.debugLine="Try";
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
 //BA.debugLineNum = 1121;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 1122;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 1124;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1125;BA.debugLine="root = xml.Parse(jEnv.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 1126;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1127;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 1128;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1129;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 1130;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 1131;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 1133;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 1134;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1136;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 1137;BA.debugLine="Try";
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
 //BA.debugLineNum = 1139;BA.debugLine="Main.SQL1.ExecNonQuery(\"update tbICC set ENVIA";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("update tbICC set ENVIADO = 'S' where ENVIADO<>'S' ");
 //BA.debugLineNum = 1140;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 32:
//C
this.state = 33;
this.catchState = 38;
 //BA.debugLineNum = 1142;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("017825906",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 1143;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mes";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 33:
//C
this.state = 36;
this.catchState = 38;
;
 //BA.debugLineNum = 1145;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 1148;BA.debugLine="IniFinConf(2) '**-- fechamento";
_inifinconf((int) (2));
 if (true) break;

case 35:
//C
this.state = 36;
 //BA.debugLineNum = 1151;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1153;BA.debugLine="Msgbox(fun.decodeBase64(resp.Get(\"statusMessage";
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
 //BA.debugLineNum = 1157;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1158;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1159;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("017825923",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 1160;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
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
 //BA.debugLineNum = 1163;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1165;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1166;BA.debugLine="If jEnv.ErrorMessage.Contains(\"timeout\") Then";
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
 //BA.debugLineNum = 1167;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 46:
//C
this.state = 47;
 //BA.debugLineNum = 1169;BA.debugLine="Msgbox(\"Erro na conexão: \" & jEnv.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jenv._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 47:
//C
this.state = 48;
;
 //BA.debugLineNum = 1171;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 if (true) break;

case 48:
//C
this.state = 51;
;
 //BA.debugLineNum = 1173;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 if (true) break;

case 50:
//C
this.state = 51;
 //BA.debugLineNum = 1176;BA.debugLine="Msgbox(\"Não tem registro.\" ,\"Infor.\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não tem registro."),BA.ObjectToCharSequence("Infor."),mostCurrent.activityBA);
 //BA.debugLineNum = 1177;BA.debugLine="IniFinConf(2)";
_inifinconf((int) (2));
 if (true) break;

case 51:
//C
this.state = -1;
;
 //BA.debugLineNum = 1181;BA.debugLine="End Sub";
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
 //BA.debugLineNum = 245;BA.debugLine="Sub camScan_result_found(retval As String)";
 //BA.debugLineNum = 246;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 247;BA.debugLine="If retval = Null Then Return";
if (_retval== null) { 
if (true) return "";};
 //BA.debugLineNum = 248;BA.debugLine="Dim v As String = retval.Trim";
_v = _retval.trim();
 //BA.debugLineNum = 249;BA.debugLine="If v.Length = 0 Then Return";
if (_v.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 250;BA.debugLine="Select scanTarget";
switch (BA.switchObjectToInt(mostCurrent._scantarget,"PROD","LOTE")) {
case 0: {
 //BA.debugLineNum = 252;BA.debugLine="edtProd.Text = v";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 253;BA.debugLine="edtQtd.RequestFocus";
mostCurrent._edtqtd.RequestFocus();
 break; }
case 1: {
 //BA.debugLineNum = 255;BA.debugLine="edtLote.Text = v";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 256;BA.debugLine="edtQtd.RequestFocus";
mostCurrent._edtqtd.RequestFocus();
 break; }
}
;
 //BA.debugLineNum = 258;BA.debugLine="End Sub";
return "";
}
public static String  _configuraedittextmoderno(anywheresoftware.b4a.objects.EditTextWrapper _et) throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
 //BA.debugLineNum = 268;BA.debugLine="Sub ConfiguraEditTextModerno(et As EditText)";
 //BA.debugLineNum = 270;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 271;BA.debugLine="cd.Initialize2(Colors.White, 2dip,3dip, Colors.RG";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (3)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 272;BA.debugLine="et.Background = cd";
_et.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 275;BA.debugLine="et.TextColor = Colors.Black";
_et.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 276;BA.debugLine="et.HintColor = Colors.RGB(160, 160, 160) ' cinza";
_et.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 277;BA.debugLine="et.TextSize = 16";
_et.setTextSize((float) (16));
 //BA.debugLineNum = 278;BA.debugLine="End Sub";
return "";
}
public static String  _edtlote_action() throws Exception{
 //BA.debugLineNum = 1187;BA.debugLine="Sub edtLote_Action";
 //BA.debugLineNum = 1188;BA.debugLine="btnContinuar_Click";
_btncontinuar_click();
 //BA.debugLineNum = 1190;BA.debugLine="End Sub";
return "";
}
public static String  _edtlote_longclick() throws Exception{
 //BA.debugLineNum = 264;BA.debugLine="Sub edtLote_LongClick";
 //BA.debugLineNum = 265;BA.debugLine="RequestCamAndShow(\"LOTE\")";
_requestcamandshow("LOTE");
 //BA.debugLineNum = 266;BA.debugLine="End Sub";
return "";
}
public static String  _edtprod_enterpressed() throws Exception{
 //BA.debugLineNum = 1192;BA.debugLine="Sub edtProd_EnterPressed";
 //BA.debugLineNum = 1194;BA.debugLine="edtLote.RequestFocus";
mostCurrent._edtlote.RequestFocus();
 //BA.debugLineNum = 1195;BA.debugLine="End Sub";
return "";
}
public static String  _edtprod_longclick() throws Exception{
 //BA.debugLineNum = 260;BA.debugLine="Sub edtProd_LongClick";
 //BA.debugLineNum = 261;BA.debugLine="RequestCamAndShow(\"PROD\")";
_requestcamandshow("PROD");
 //BA.debugLineNum = 262;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _enviarbipagemservidor(int _nunota,int _codprod,float _qtd,int _aprovador,String _tipo) throws Exception{
ResumableSub_EnviarBipagemServidor rsub = new ResumableSub_EnviarBipagemServidor(null,_nunota,_codprod,_qtd,_aprovador,_tipo);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_EnviarBipagemServidor extends BA.ResumableSub {
public ResumableSub_EnviarBipagemServidor(b4a.Wms.modconfproduto parent,int _nunota,int _codprod,float _qtd,int _aprovador,String _tipo) {
this.parent = parent;
this._nunota = _nunota;
this._codprod = _codprod;
this._qtd = _qtd;
this._aprovador = _aprovador;
this._tipo = _tipo;
}
b4a.Wms.modconfproduto parent;
int _nunota;
int _codprod;
float _qtd;
int _aprovador;
String _tipo;
String _vaprov = "";
String _vsql = "";
String _str = "";
b4a.Wms.httpjob _jins = null;
boolean _oktok = false;
boolean _ok = false;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
int _status = 0;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
{
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 782;BA.debugLine="Dim vAprov As String";
_vaprov = "";
 //BA.debugLineNum = 783;BA.debugLine="If aprovador > 0 Then";
if (true) break;

case 1:
//if
this.state = 6;
if (_aprovador>0) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 784;BA.debugLine="vAprov = aprovador";
_vaprov = BA.NumberToString(_aprovador);
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 786;BA.debugLine="vAprov = \"NULL\"";
_vaprov = "NULL";
 if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 789;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 790;BA.debugLine="vSql = \"INSERT INTO AD_TGWCONFWMS (NUNOTA, CODPRO";
_vsql = "INSERT INTO AD_TGWCONFWMS (NUNOTA, CODPROD, QUANT, DT_CONFERENCIA, APROVADOR, TIPO_BIPAGEM, CONFERENTE) VALUES ("+BA.NumberToString(_nunota)+","+BA.NumberToString(_codprod)+","+BA.NumberToString(_qtd)+", GETDATE(), "+_vaprov+", '"+_sqlescape(_tipo)+"', "+parent.mostCurrent._main._codusu /*String*/ +")";
 //BA.debugLineNum = 792;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 793;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 794;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) & \"";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 795;BA.debugLine="Str = Str & \"	\" & Chr(34) & \"requestBody\" & Chr(3";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 796;BA.debugLine="Str = Str & \"			\" & Chr(34) & \"sql\" & Chr(34) & \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 797;BA.debugLine="Str = Str & \"		}\" & Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 798;BA.debugLine="Str = Str & \"}\" & Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 800;BA.debugLine="Dim jIns As HttpJob";
_jins = new b4a.Wms.httpjob();
 //BA.debugLineNum = 801;BA.debugLine="jIns.Initialize(\"\" , Me)";
_jins._initialize /*String*/ (processBA,"",modconfproduto.getObject());
 //BA.debugLineNum = 802;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 7;
_oktok = (Boolean) result[0];
;
 //BA.debugLineNum = 803;BA.debugLine="If okTok = False Then";
if (true) break;

case 7:
//if
this.state = 10;
if (_oktok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 804;BA.debugLine="jIns.Release";
_jins._release /*String*/ ();
 //BA.debugLineNum = 805;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 807;BA.debugLine="jIns.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jins._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 808;BA.debugLine="jIns.GetRequest.SetContentType(\"application/json;";
_jins._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 809;BA.debugLine="jIns.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jins._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 810;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIns)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jins);
 //BA.debugLineNum = 812;BA.debugLine="Wait For (jIns) JobDone(jIns As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jins));
this.state = 28;
return;
case 28:
//C
this.state = 11;
_jins = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 814;BA.debugLine="Dim ok As Boolean = False";
_ok = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 815;BA.debugLine="If jIns.Success Then";
if (true) break;

case 11:
//if
this.state = 26;
if (_jins._success /*boolean*/ ) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 816;BA.debugLine="Try";
if (true) break;

case 14:
//try
this.state = 25;
this.catchState = 24;
this.state = 16;
if (true) break;

case 16:
//C
this.state = 17;
this.catchState = 24;
 //BA.debugLineNum = 817;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 818;BA.debugLine="JSON.Initialize(jIns.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jins._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 819;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 820;BA.debugLine="Dim status As Int = root.Get(\"status\")";
_status = (int)(BA.ObjectToNumber(_root.Get((Object)("status"))));
 //BA.debugLineNum = 821;BA.debugLine="If status = 1 Then ok = True";
if (true) break;

case 17:
//if
this.state = 22;
if (_status==1) { 
this.state = 19;
;}if (true) break;

case 19:
//C
this.state = 22;
_ok = anywheresoftware.b4a.keywords.Common.True;
if (true) break;

case 22:
//C
this.state = 25;
;
 if (true) break;

case 24:
//C
this.state = 25;
this.catchState = 0;
 if (true) break;
if (true) break;

case 25:
//C
this.state = 26;
this.catchState = 0;
;
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 826;BA.debugLine="jIns.Release";
_jins._release /*String*/ ();
 //BA.debugLineNum = 827;BA.debugLine="Return ok";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_ok));return;};
 //BA.debugLineNum = 828;BA.debugLine="End Sub";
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
public static String  _globals() throws Exception{
 //BA.debugLineNum = 13;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 17;BA.debugLine="Private lblPedido As Label";
mostCurrent._lblpedido = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 18;BA.debugLine="Private lblConferente As Label";
mostCurrent._lblconferente = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 19;BA.debugLine="Private lblEndereco As Label";
mostCurrent._lblendereco = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 21;BA.debugLine="Private edtQtd As EditText";
mostCurrent._edtqtd = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 22;BA.debugLine="Private edtProd As EditText";
mostCurrent._edtprod = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 23;BA.debugLine="Private edtLote As EditText";
mostCurrent._edtlote = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 25;BA.debugLine="Private btnContinuar As Button";
mostCurrent._btncontinuar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Private btnEnviar As Button";
mostCurrent._btnenviar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private btnCancelar As Button";
mostCurrent._btncancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Dim IME As IME";
mostCurrent._ime = new anywheresoftware.b4a.objects.IME();
 //BA.debugLineNum = 29;BA.debugLine="Dim fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 30;BA.debugLine="Private lblResult As Label";
mostCurrent._lblresult = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 32;BA.debugLine="Dim EtiquetaModo As String";
mostCurrent._etiquetamodo = "";
 //BA.debugLineNum = 33;BA.debugLine="Dim EtiquetaAprovador As Int";
_etiquetaaprovador = 0;
 //BA.debugLineNum = 34;BA.debugLine="Dim EtiquetaNunota As Int";
_etiquetanunota = 0;
 //BA.debugLineNum = 35;BA.debugLine="Dim EtiquetaConcluida As Boolean";
_etiquetaconcluida = false;
 //BA.debugLineNum = 36;BA.debugLine="Private pnlCam As Panel";
mostCurrent._pnlcam = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private camScan As QRCodeReaderView";
mostCurrent._camscan = new qrcodereaderviewwrapper.qrCodeReaderViewWrapper();
 //BA.debugLineNum = 38;BA.debugLine="Private btnCamCancelar As Button";
mostCurrent._btncamcancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 39;BA.debugLine="Private rp As RuntimePermissions";
mostCurrent._rp = new anywheresoftware.b4a.objects.RuntimePermissions();
 //BA.debugLineNum = 40;BA.debugLine="Private scanTarget As String";
mostCurrent._scantarget = "";
 //BA.debugLineNum = 42;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _handleetiquetascan(String _raw) throws Exception{
ResumableSub_HandleEtiquetaScan rsub = new ResumableSub_HandleEtiquetaScan(null,_raw);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_HandleEtiquetaScan extends BA.ResumableSub {
public ResumableSub_HandleEtiquetaScan(b4a.Wms.modconfproduto parent,String _raw) {
this.parent = parent;
this._raw = _raw;
}
b4a.Wms.modconfproduto parent;
String _raw;
anywheresoftware.b4a.objects.collections.Map _parsed = null;
int _nunota = 0;
anywheresoftware.b4a.objects.collections.List _itens = null;
String _modo = "";
anywheresoftware.b4a.objects.collections.Map _aprovres = null;
boolean _ok = false;
int _aprovador = 0;
int _r = 0;
String _tipo = "";
anywheresoftware.b4a.objects.collections.Map _it = null;
int _codprod = 0;
float _qtd = 0f;
float _qtdm = 0f;
boolean _continua = false;
anywheresoftware.b4a.BA.IterableList group49;
int index49;
int groupLen49;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
{
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 467;BA.debugLine="If raw = \"\" Then Return False";
if (true) break;

case 1:
//if
this.state = 6;
if ((_raw).equals("")) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 468;BA.debugLine="If EtiquetaConcluida Then";
if (true) break;

case 7:
//if
this.state = 10;
if (parent._etiquetaconcluida) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 469;BA.debugLine="Msgbox(\"Conferência concluída. Não é permitido b";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Conferência concluída. Não é permitido bipar novos itens."),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 470;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 473;BA.debugLine="Dim parsed As Map = ParseEtiquetaPayload(raw)";
_parsed = new anywheresoftware.b4a.objects.collections.Map();
_parsed = _parseetiquetapayload(_raw);
 //BA.debugLineNum = 474;BA.debugLine="If parsed.IsInitialized = False Then Return False";
if (true) break;

case 11:
//if
this.state = 16;
if (_parsed.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 13;
;}if (true) break;

case 13:
//C
this.state = 16;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 16:
//C
this.state = 17;
;
 //BA.debugLineNum = 475;BA.debugLine="If parsed.ContainsKey(\"NUNOTA\") = False Or parsed";
if (true) break;

case 17:
//if
this.state = 22;
if (_parsed.ContainsKey((Object)("NUNOTA"))==anywheresoftware.b4a.keywords.Common.False || _parsed.ContainsKey((Object)("ITENS"))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 19;
;}if (true) break;

case 19:
//C
this.state = 22;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 22:
//C
this.state = 23;
;
 //BA.debugLineNum = 477;BA.debugLine="Dim nunota As Int = parsed.Get(\"NUNOTA\")";
_nunota = (int)(BA.ObjectToNumber(_parsed.Get((Object)("NUNOTA"))));
 //BA.debugLineNum = 478;BA.debugLine="Dim itens As List = parsed.Get(\"ITENS\")";
_itens = new anywheresoftware.b4a.objects.collections.List();
_itens = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_parsed.Get((Object)("ITENS"))));
 //BA.debugLineNum = 479;BA.debugLine="If nunota = 0 Or itens.IsInitialized = False Or i";
if (true) break;

case 23:
//if
this.state = 28;
if (_nunota==0 || _itens.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _itens.getSize()==0) { 
this.state = 25;
;}if (true) break;

case 25:
//C
this.state = 28;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 28:
//C
this.state = 29;
;
 //BA.debugLineNum = 481;BA.debugLine="If nunota <> modConferencia.GNunota Then";
if (true) break;

case 29:
//if
this.state = 32;
if (_nunota!=parent.mostCurrent._modconferencia._gnunota /*int*/ ) { 
this.state = 31;
}if (true) break;

case 31:
//C
this.state = 32;
 //BA.debugLineNum = 482;BA.debugLine="Msgbox(\"Etiqueta do pedido \" & nunota & \" não co";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Etiqueta do pedido "+BA.NumberToString(_nunota)+" não corresponde ao pedido selecionado ("+BA.NumberToString(parent.mostCurrent._modconferencia._gnunota /*int*/ )+")."),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 483;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 if (true) break;

case 32:
//C
this.state = 33;
;
 //BA.debugLineNum = 486;BA.debugLine="EtiquetaNunota = nunota";
parent._etiquetanunota = _nunota;
 //BA.debugLineNum = 488;BA.debugLine="If EtiquetaModo = \"\" Then";
if (true) break;

case 33:
//if
this.state = 53;
if ((parent.mostCurrent._etiquetamodo).equals("")) { 
this.state = 35;
}if (true) break;

case 35:
//C
this.state = 36;
 //BA.debugLineNum = 489;BA.debugLine="Dim modo As String = SelecionarModoEtiqueta";
_modo = _selecionarmodoetiqueta();
 //BA.debugLineNum = 490;BA.debugLine="If modo = \"\" Then";
if (true) break;

case 36:
//if
this.state = 39;
if ((_modo).equals("")) { 
this.state = 38;
}if (true) break;

case 38:
//C
this.state = 39;
 //BA.debugLineNum = 491;BA.debugLine="ResetEtiquetaFlow";
_resetetiquetaflow();
 //BA.debugLineNum = 492;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 if (true) break;
;
 //BA.debugLineNum = 495;BA.debugLine="If modo = \"BIPAGEM MISTA\" Then";

case 39:
//if
this.state = 52;
if ((_modo).equals("BIPAGEM MISTA")) { 
this.state = 41;
}if (true) break;

case 41:
//C
this.state = 42;
 //BA.debugLineNum = 496;BA.debugLine="Wait For (VerificarAprovacaoEtiquetaMista(nunot";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _verificaraprovacaoetiquetamista(_nunota));
this.state = 81;
return;
case 81:
//C
this.state = 42;
_aprovres = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 497;BA.debugLine="Dim ok As Boolean = aprovRes.Get(\"OK\")";
_ok = BA.ObjectToBoolean(_aprovres.Get((Object)("OK")));
 //BA.debugLineNum = 498;BA.debugLine="Dim aprovador As Int = aprovRes.Get(\"APROVADOR\"";
_aprovador = (int)(BA.ObjectToNumber(_aprovres.Get((Object)("APROVADOR"))));
 //BA.debugLineNum = 499;BA.debugLine="If ok = False Then";
if (true) break;

case 42:
//if
this.state = 51;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 44;
}if (true) break;

case 44:
//C
this.state = 45;
 //BA.debugLineNum = 500;BA.debugLine="Dim r As Int = Msgbox2(\"APROVAÇÃO PENDENTE!\",";
_r = anywheresoftware.b4a.keywords.Common.Msgbox2(BA.ObjectToCharSequence("APROVAÇÃO PENDENTE!"),BA.ObjectToCharSequence("Wms"),"Tentar Novamente","","Sair",(android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.Null),mostCurrent.activityBA);
 //BA.debugLineNum = 501;BA.debugLine="If r = DialogResponse.POSITIVE Then";
if (true) break;

case 45:
//if
this.state = 50;
if (_r==anywheresoftware.b4a.keywords.Common.DialogResponse.POSITIVE) { 
this.state = 47;
}else {
this.state = 49;
}if (true) break;

case 47:
//C
this.state = 50;
 //BA.debugLineNum = 502;BA.debugLine="EtiquetaModo = \"\"";
parent.mostCurrent._etiquetamodo = "";
 //BA.debugLineNum = 503;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 if (true) break;

case 49:
//C
this.state = 50;
 //BA.debugLineNum = 505;BA.debugLine="ResetEtiquetaFlow";
_resetetiquetaflow();
 //BA.debugLineNum = 506;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 if (true) break;

case 50:
//C
this.state = 51;
;
 if (true) break;

case 51:
//C
this.state = 52;
;
 //BA.debugLineNum = 509;BA.debugLine="EtiquetaAprovador = aprovador";
parent._etiquetaaprovador = _aprovador;
 if (true) break;

case 52:
//C
this.state = 53;
;
 //BA.debugLineNum = 512;BA.debugLine="EtiquetaModo = modo";
parent.mostCurrent._etiquetamodo = _modo;
 if (true) break;

case 53:
//C
this.state = 54;
;
 //BA.debugLineNum = 515;BA.debugLine="Dim tipo As String";
_tipo = "";
 //BA.debugLineNum = 516;BA.debugLine="If itens.Size > 1 Then";
if (true) break;

case 54:
//if
this.state = 61;
if (_itens.getSize()>1) { 
this.state = 56;
}else if((parent.mostCurrent._etiquetamodo).equals("BIPAGEM UM A UM")) { 
this.state = 58;
}else {
this.state = 60;
}if (true) break;

case 56:
//C
this.state = 61;
 //BA.debugLineNum = 517;BA.debugLine="tipo = \"PALETE\"";
_tipo = "PALETE";
 if (true) break;

case 58:
//C
this.state = 61;
 //BA.debugLineNum = 519;BA.debugLine="tipo = \"UMA A UM\"";
_tipo = "UMA A UM";
 if (true) break;

case 60:
//C
this.state = 61;
 //BA.debugLineNum = 521;BA.debugLine="tipo = EtiquetaModo";
_tipo = parent.mostCurrent._etiquetamodo;
 if (true) break;
;
 //BA.debugLineNum = 524;BA.debugLine="For Each it As Map In itens";

case 61:
//for
this.state = 80;
_it = new anywheresoftware.b4a.objects.collections.Map();
group49 = _itens;
index49 = 0;
groupLen49 = group49.getSize();
this.state = 82;
if (true) break;

case 82:
//C
this.state = 80;
if (index49 < groupLen49) {
this.state = 63;
_it = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(group49.Get(index49)));}
if (true) break;

case 83:
//C
this.state = 82;
index49++;
if (true) break;

case 63:
//C
this.state = 64;
 //BA.debugLineNum = 525;BA.debugLine="Dim codprod As Int = it.Get(\"CODPROD\")";
_codprod = (int)(BA.ObjectToNumber(_it.Get((Object)("CODPROD"))));
 //BA.debugLineNum = 526;BA.debugLine="Dim qtd As Float = it.Get(\"QTD\")";
_qtd = (float)(BA.ObjectToNumber(_it.Get((Object)("QTD"))));
 //BA.debugLineNum = 528;BA.debugLine="If EtiquetaModo = \"BIPAGEM MISTA\" Then";
if (true) break;

case 64:
//if
this.state = 73;
if ((parent.mostCurrent._etiquetamodo).equals("BIPAGEM MISTA")) { 
this.state = 66;
}if (true) break;

case 66:
//C
this.state = 67;
 //BA.debugLineNum = 529;BA.debugLine="Dim qtdM As Float = SolicitarQuantidadeMista(co";
_qtdm = _solicitarquantidademista(_codprod);
 //BA.debugLineNum = 530;BA.debugLine="If qtdM <= 0 Then Return True";
if (true) break;

case 67:
//if
this.state = 72;
if (_qtdm<=0) { 
this.state = 69;
;}if (true) break;

case 69:
//C
this.state = 72;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 72:
//C
this.state = 73;
;
 //BA.debugLineNum = 531;BA.debugLine="qtd = qtdM";
_qtd = _qtdm;
 if (true) break;

case 73:
//C
this.state = 74;
;
 //BA.debugLineNum = 534;BA.debugLine="Wait For (ProcessarItemEtiqueta(nunota, codprod,";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _processaritemetiqueta(_nunota,_codprod,_qtd,_tipo));
this.state = 84;
return;
case 84:
//C
this.state = 74;
_continua = (Boolean) result[0];
;
 //BA.debugLineNum = 535;BA.debugLine="If continua = False Then Return True";
if (true) break;

case 74:
//if
this.state = 79;
if (_continua==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 76;
;}if (true) break;

case 76:
//C
this.state = 79;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 79:
//C
this.state = 83;
;
 if (true) break;
if (true) break;

case 80:
//C
this.state = -1;
;
 //BA.debugLineNum = 538;BA.debugLine="AtualizarResumoEtiqueta(nunota)";
_atualizarresumoetiqueta(_nunota);
 //BA.debugLineNum = 540;BA.debugLine="edtQtd.Text = 1";
parent.mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 541;BA.debugLine="edtProd.Text = \"\"";
parent.mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 542;BA.debugLine="edtLote.Text = \"\"";
parent.mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 543;BA.debugLine="edtProd.RequestFocus";
parent.mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 545;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 546;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _hidecamscanner() throws Exception{
 //BA.debugLineNum = 236;BA.debugLine="Private Sub HideCamScanner";
 //BA.debugLineNum = 237;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 238;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 239;BA.debugLine="End Sub";
return "";
}
public static void  _inifinconf(int _vnum) throws Exception{
ResumableSub_IniFinConf rsub = new ResumableSub_IniFinConf(null,_vnum);
rsub.resume(processBA, null);
}
public static class ResumableSub_IniFinConf extends BA.ResumableSub {
public ResumableSub_IniFinConf(b4a.Wms.modconfproduto parent,int _vnum) {
this.parent = parent;
this._vnum = _vnum;
}
b4a.Wms.modconfproduto parent;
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
 //BA.debugLineNum = 92;BA.debugLine="ProgressDialogShow2(\"Processando Conferência... A";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Processando Conferência... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 93;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 94;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 95;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 96;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"Se";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Separacao"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 97;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 99;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 100;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 101;BA.debugLine="Str = Str & \"				<AD_INICONFAPP>\" & vNum & \"</AD_";
_str = _str+"				<AD_INICONFAPP>"+BA.NumberToString(_vnum)+"</AD_INICONFAPP>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 102;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 103;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 104;BA.debugLine="Str = Str & \"				<NUSEPARACAO>\"& modConferencia.G";
_str = _str+"				<NUSEPARACAO>"+BA.NumberToString(parent.mostCurrent._modconferencia._gnusep /*int*/ )+"</NUSEPARACAO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 105;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 106;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 108;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 109;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 110;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 111;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 114;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 115;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 116;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 117;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 119;BA.debugLine="Dim jIFin As HttpJob";
_jifin = new b4a.Wms.httpjob();
 //BA.debugLineNum = 120;BA.debugLine="jIFin.Initialize(\"jobProPedItem\", Me)";
_jifin._initialize /*String*/ (processBA,"jobProPedItem",modconfproduto.getObject());
 //BA.debugLineNum = 121;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 29;
return;
case 29:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 122;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 123;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 124;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 125;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 127;BA.debugLine="jIFin.PostString(strJob, Str)";
_jifin._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 128;BA.debugLine="jIFin.GetRequest.SetContentType(\"text/xml;charset";
_jifin._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 129;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIFin)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jifin);
 //BA.debugLineNum = 131;BA.debugLine="Wait For (jIFin) JobDone(jIFin As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jifin));
this.state = 30;
return;
case 30:
//C
this.state = 5;
_jifin = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 133;BA.debugLine="If jIFin.Success Then";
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
 //BA.debugLineNum = 134;BA.debugLine="Try";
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
 //BA.debugLineNum = 137;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 138;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 140;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 141;BA.debugLine="root = xml.Parse(jIFin.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jifin._getstring /*String*/ ());
 //BA.debugLineNum = 142;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 143;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 144;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 145;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 146;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 147;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 149;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 153;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 155;BA.debugLine="Msgbox(\"Enviado com Sucesso!\",\"Atenção!\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Enviado com Sucesso!"),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 156;BA.debugLine="modConferencia.atuaLista = True";
parent.mostCurrent._modconferencia._atualista /*boolean*/  = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 157;BA.debugLine="Activity.Finish";
parent.mostCurrent._activity.Finish();
 if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 160;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 162;BA.debugLine="Msgbox(fun.decodeBase64(resp.Get(\"statusMessag";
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
 //BA.debugLineNum = 166;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 168;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\"& jIFin.E";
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
 //BA.debugLineNum = 171;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 172;BA.debugLine="If jIFin.ErrorMessage.Contains(\"timeout\") Then";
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
 //BA.debugLineNum = 173;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = 27;
 //BA.debugLineNum = 175;BA.debugLine="Msgbox(\"Erro na conexão: \" & jIFin.ErrorMessage";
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
 //BA.debugLineNum = 180;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 183;BA.debugLine="End Sub";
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
 //BA.debugLineNum = 194;BA.debugLine="Private Sub InitCamScanner";
 //BA.debugLineNum = 195;BA.debugLine="pnlCam.Initialize(\"pnlCam\")";
mostCurrent._pnlcam.Initialize(mostCurrent.activityBA,"pnlCam");
 //BA.debugLineNum = 196;BA.debugLine="pnlCam.Color = Colors.Black";
mostCurrent._pnlcam.setColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 197;BA.debugLine="pnlCam.Visible = False";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 198;BA.debugLine="Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlcam.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 200;BA.debugLine="camScan.Initialize(\"camScan\")";
mostCurrent._camscan.Initialize(processBA,"camScan");
 //BA.debugLineNum = 201;BA.debugLine="pnlCam.AddView(camScan, 0, 0, 100%x, 100%y - 70di";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._camscan.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))));
 //BA.debugLineNum = 203;BA.debugLine="btnCamCancelar.Initialize(\"btnCamCancelar\")";
mostCurrent._btncamcancelar.Initialize(mostCurrent.activityBA,"btnCamCancelar");
 //BA.debugLineNum = 204;BA.debugLine="btnCamCancelar.Text = \"Cancelar\"";
mostCurrent._btncamcancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 205;BA.debugLine="btnCamCancelar.TextColor = Colors.White";
mostCurrent._btncamcancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 206;BA.debugLine="Dim cdCamCancelar As ColorDrawable";
_cdcamcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 207;BA.debugLine="cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161)";
_cdcamcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 208;BA.debugLine="btnCamCancelar.Background = cdCamCancelar";
mostCurrent._btncamcancelar.setBackground((android.graphics.drawable.Drawable)(_cdcamcancelar.getObject()));
 //BA.debugLineNum = 209;BA.debugLine="pnlCam.AddView(btnCamCancelar, 0, 100%y - 70dip,";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._btncamcancelar.getObject()),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));
 //BA.debugLineNum = 210;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.Map  _parseetiquetapayload(String _raw) throws Exception{
anywheresoftware.b4a.objects.collections.Map _res = null;
anywheresoftware.b4a.objects.collections.List _itens = null;
int _nunota = 0;
String _up = "";
String _normalized = "";
String[] _parts = null;
int _codprodsingle = 0;
float _qtdsingle = 0f;
String _itensraw = "";
int _i = 0;
String _p = "";
String[] _kv = null;
String _k = "";
String _v = "";
String[] _itensparts = null;
int _j = 0;
String _ip = "";
String[] _pq = null;
anywheresoftware.b4a.objects.collections.Map _it = null;
String[] _t = null;
 //BA.debugLineNum = 576;BA.debugLine="Private Sub ParseEtiquetaPayload(raw As String) As";
 //BA.debugLineNum = 577;BA.debugLine="Dim res As Map";
_res = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 579;BA.debugLine="Dim itens As List";
_itens = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 580;BA.debugLine="itens.Initialize";
_itens.Initialize();
 //BA.debugLineNum = 582;BA.debugLine="Dim nunota As Int = 0";
_nunota = (int) (0);
 //BA.debugLineNum = 584;BA.debugLine="Dim up As String = raw.ToUpperCase";
_up = _raw.toUpperCase();
 //BA.debugLineNum = 586;BA.debugLine="If up.Contains(\"NUNOTA=\") Or up.Contains(\"CODPROD";
if (_up.contains("NUNOTA=") || _up.contains("CODPROD=")) { 
 //BA.debugLineNum = 587;BA.debugLine="Dim normalized As String = raw";
_normalized = _raw;
 //BA.debugLineNum = 588;BA.debugLine="If up.Contains(\"ITENS=\") = False Then";
if (_up.contains("ITENS=")==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 589;BA.debugLine="normalized = normalized.Replace(\"|\", \";\")";
_normalized = _normalized.replace("|",";");
 };
 //BA.debugLineNum = 591;BA.debugLine="Dim parts() As String = Regex.Split(\";\", normali";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split(";",_normalized);
 //BA.debugLineNum = 592;BA.debugLine="Dim codprodSingle As Int = 0";
_codprodsingle = (int) (0);
 //BA.debugLineNum = 593;BA.debugLine="Dim qtdSingle As Float = 0";
_qtdsingle = (float) (0);
 //BA.debugLineNum = 594;BA.debugLine="Dim itensRaw As String = \"\"";
_itensraw = "";
 //BA.debugLineNum = 596;BA.debugLine="For i = 0 To parts.Length - 1";
{
final int step15 = 1;
final int limit15 = (int) (_parts.length-1);
_i = (int) (0) ;
for (;_i <= limit15 ;_i = _i + step15 ) {
 //BA.debugLineNum = 597;BA.debugLine="Dim p As String = parts(i).Trim";
_p = _parts[_i].trim();
 //BA.debugLineNum = 598;BA.debugLine="If p = \"\" Then Continue";
if ((_p).equals("")) { 
if (true) continue;};
 //BA.debugLineNum = 599;BA.debugLine="Dim kv() As String = Regex.Split(\"=\", p)";
_kv = anywheresoftware.b4a.keywords.Common.Regex.Split("=",_p);
 //BA.debugLineNum = 600;BA.debugLine="If kv.Length < 2 Then Continue";
if (_kv.length<2) { 
if (true) continue;};
 //BA.debugLineNum = 601;BA.debugLine="Dim k As String = kv(0).Trim.ToUpperCase";
_k = _kv[(int) (0)].trim().toUpperCase();
 //BA.debugLineNum = 602;BA.debugLine="Dim v As String = kv(1).Trim";
_v = _kv[(int) (1)].trim();
 //BA.debugLineNum = 604;BA.debugLine="If k = \"NUNOTA\" And IsNumber(v) Then nunota = v";
if ((_k).equals("NUNOTA") && anywheresoftware.b4a.keywords.Common.IsNumber(_v)) { 
_nunota = (int)(Double.parseDouble(_v));};
 //BA.debugLineNum = 605;BA.debugLine="If k = \"CODPROD\" And IsNumber(v) Then codprodSi";
if ((_k).equals("CODPROD") && anywheresoftware.b4a.keywords.Common.IsNumber(_v)) { 
_codprodsingle = (int)(Double.parseDouble(_v));};
 //BA.debugLineNum = 606;BA.debugLine="If (k = \"QTD\" Or k = \"QUANT\" Or k = \"QUANTIDADE";
if (((_k).equals("QTD") || (_k).equals("QUANT") || (_k).equals("QUANTIDADE")) && anywheresoftware.b4a.keywords.Common.IsNumber(_v)) { 
_qtdsingle = (float)(Double.parseDouble(_v));};
 //BA.debugLineNum = 607;BA.debugLine="If k = \"ITENS\" Then itensRaw = v";
if ((_k).equals("ITENS")) { 
_itensraw = _v;};
 }
};
 //BA.debugLineNum = 610;BA.debugLine="If itensRaw <> \"\" Then";
if ((_itensraw).equals("") == false) { 
 //BA.debugLineNum = 611;BA.debugLine="Dim itensParts() As String = Regex.Split(\"\\\\|\",";
_itensparts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\\\|",_itensraw);
 //BA.debugLineNum = 612;BA.debugLine="For j = 0 To itensParts.Length - 1";
{
final int step29 = 1;
final int limit29 = (int) (_itensparts.length-1);
_j = (int) (0) ;
for (;_j <= limit29 ;_j = _j + step29 ) {
 //BA.debugLineNum = 613;BA.debugLine="Dim ip As String = itensParts(j).Trim";
_ip = _itensparts[_j].trim();
 //BA.debugLineNum = 614;BA.debugLine="If ip = \"\" Then Continue";
if ((_ip).equals("")) { 
if (true) continue;};
 //BA.debugLineNum = 615;BA.debugLine="Dim pq() As String = Regex.Split(\"[,:]\", ip)";
_pq = anywheresoftware.b4a.keywords.Common.Regex.Split("[,:]",_ip);
 //BA.debugLineNum = 616;BA.debugLine="If pq.Length < 2 Then Continue";
if (_pq.length<2) { 
if (true) continue;};
 //BA.debugLineNum = 617;BA.debugLine="If IsNumber(pq(0).Trim) = False Or IsNumber(pq";
if (anywheresoftware.b4a.keywords.Common.IsNumber(_pq[(int) (0)].trim())==anywheresoftware.b4a.keywords.Common.False || anywheresoftware.b4a.keywords.Common.IsNumber(_pq[(int) (1)].trim())==anywheresoftware.b4a.keywords.Common.False) { 
if (true) continue;};
 //BA.debugLineNum = 618;BA.debugLine="Dim it As Map";
_it = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 619;BA.debugLine="it.Initialize";
_it.Initialize();
 //BA.debugLineNum = 620;BA.debugLine="it.Put(\"CODPROD\", pq(0).Trim)";
_it.Put((Object)("CODPROD"),(Object)(_pq[(int) (0)].trim()));
 //BA.debugLineNum = 621;BA.debugLine="it.Put(\"QTD\", pq(1).Trim)";
_it.Put((Object)("QTD"),(Object)(_pq[(int) (1)].trim()));
 //BA.debugLineNum = 622;BA.debugLine="itens.Add(it)";
_itens.Add((Object)(_it.getObject()));
 }
};
 }else if(_nunota>0 && _codprodsingle>0 && _qtdsingle>0) { 
 //BA.debugLineNum = 625;BA.debugLine="Dim it As Map";
_it = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 626;BA.debugLine="it.Initialize";
_it.Initialize();
 //BA.debugLineNum = 627;BA.debugLine="it.Put(\"CODPROD\", codprodSingle)";
_it.Put((Object)("CODPROD"),(Object)(_codprodsingle));
 //BA.debugLineNum = 628;BA.debugLine="it.Put(\"QTD\", qtdSingle)";
_it.Put((Object)("QTD"),(Object)(_qtdsingle));
 //BA.debugLineNum = 629;BA.debugLine="itens.Add(it)";
_itens.Add((Object)(_it.getObject()));
 };
 //BA.debugLineNum = 632;BA.debugLine="If nunota > 0 And itens.Size > 0 Then";
if (_nunota>0 && _itens.getSize()>0) { 
 //BA.debugLineNum = 633;BA.debugLine="res.Initialize";
_res.Initialize();
 //BA.debugLineNum = 634;BA.debugLine="res.Put(\"NUNOTA\", nunota)";
_res.Put((Object)("NUNOTA"),(Object)(_nunota));
 //BA.debugLineNum = 635;BA.debugLine="res.Put(\"ITENS\", itens)";
_res.Put((Object)("ITENS"),(Object)(_itens.getObject()));
 //BA.debugLineNum = 636;BA.debugLine="Return res";
if (true) return _res;
 };
 //BA.debugLineNum = 638;BA.debugLine="Return res";
if (true) return _res;
 };
 //BA.debugLineNum = 641;BA.debugLine="If raw.Contains(\"|\") Then";
if (_raw.contains("|")) { 
 //BA.debugLineNum = 642;BA.debugLine="Dim t() As String = Regex.Split(\"\\\\|\", raw)";
_t = anywheresoftware.b4a.keywords.Common.Regex.Split("\\\\|",_raw);
 //BA.debugLineNum = 643;BA.debugLine="If t.Length >= 3 And IsNumber(t(0).Trim) And IsN";
if (_t.length>=3 && anywheresoftware.b4a.keywords.Common.IsNumber(_t[(int) (0)].trim()) && anywheresoftware.b4a.keywords.Common.IsNumber(_t[(int) (1)].trim()) && anywheresoftware.b4a.keywords.Common.IsNumber(_t[(int) (2)].trim())) { 
 //BA.debugLineNum = 644;BA.debugLine="nunota = t(0).Trim";
_nunota = (int)(Double.parseDouble(_t[(int) (0)].trim()));
 //BA.debugLineNum = 645;BA.debugLine="Dim it As Map";
_it = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 646;BA.debugLine="it.Initialize";
_it.Initialize();
 //BA.debugLineNum = 647;BA.debugLine="it.Put(\"CODPROD\", t(1).Trim)";
_it.Put((Object)("CODPROD"),(Object)(_t[(int) (1)].trim()));
 //BA.debugLineNum = 648;BA.debugLine="it.Put(\"QTD\", t(2).Trim)";
_it.Put((Object)("QTD"),(Object)(_t[(int) (2)].trim()));
 //BA.debugLineNum = 649;BA.debugLine="itens.Add(it)";
_itens.Add((Object)(_it.getObject()));
 //BA.debugLineNum = 650;BA.debugLine="res.Initialize";
_res.Initialize();
 //BA.debugLineNum = 651;BA.debugLine="res.Put(\"NUNOTA\", nunota)";
_res.Put((Object)("NUNOTA"),(Object)(_nunota));
 //BA.debugLineNum = 652;BA.debugLine="res.Put(\"ITENS\", itens)";
_res.Put((Object)("ITENS"),(Object)(_itens.getObject()));
 //BA.debugLineNum = 653;BA.debugLine="Return res";
if (true) return _res;
 };
 };
 //BA.debugLineNum = 656;BA.debugLine="Return res";
if (true) return _res;
 //BA.debugLineNum = 657;BA.debugLine="End Sub";
return null;
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 11;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _processaritemetiqueta(int _nunota,int _codprod,float _qtd,String _tipo) throws Exception{
ResumableSub_ProcessarItemEtiqueta rsub = new ResumableSub_ProcessarItemEtiqueta(null,_nunota,_codprod,_qtd,_tipo);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ProcessarItemEtiqueta extends BA.ResumableSub {
public ResumableSub_ProcessarItemEtiqueta(b4a.Wms.modconfproduto parent,int _nunota,int _codprod,float _qtd,String _tipo) {
this.parent = parent;
this._nunota = _nunota;
this._codprod = _codprod;
this._qtd = _qtd;
this._tipo = _tipo;
}
b4a.Wms.modconfproduto parent;
int _nunota;
int _codprod;
float _qtd;
String _tipo;
float _qtdreq = 0f;
float _qtdcon = 0f;
String _dth = "";
int _aprovador = 0;
boolean _enviado = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
{
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 719;BA.debugLine="If codprod <= 0 Or qtd <= 0 Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_codprod<=0 || _qtd<=0) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 720;BA.debugLine="Msgbox(\"Etiqueta inválida (produto ou quantidade";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Etiqueta inválida (produto ou quantidade)."),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 721;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 724;BA.debugLine="Dim qtdReq As Float = Main.SQL1.ExecQuerySingleRe";
_qtdreq = (float)(Double.parseDouble(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT IFNULL(SUM(QTD),0) FROM tbITT WHERE CODPROD = "+BA.NumberToString(_codprod))));
 //BA.debugLineNum = 725;BA.debugLine="If qtdReq <= 0 Then";
if (true) break;

case 5:
//if
this.state = 8;
if (_qtdreq<=0) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 726;BA.debugLine="Msgbox(\"O produto \" & codprod & \" não pertence a";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O produto "+BA.NumberToString(_codprod)+" não pertence ao pedido."),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 727;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 728;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 729;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 8:
//C
this.state = 9;
;
 //BA.debugLineNum = 732;BA.debugLine="Dim qtdCon As Float = Main.SQL1.ExecQuerySingleRe";
_qtdcon = (float)(Double.parseDouble(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = "+BA.NumberToString(_nunota)+" AND CODPROD = "+BA.NumberToString(_codprod))));
 //BA.debugLineNum = 733;BA.debugLine="If qtdCon >= qtdReq Then";
if (true) break;

case 9:
//if
this.state = 12;
if (_qtdcon>=_qtdreq) { 
this.state = 11;
}if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 734;BA.debugLine="Msgbox(\"Conferência para este produto já finaliz";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Conferência para este produto já finalizada!"),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 735;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 736;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 737;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;
;
 //BA.debugLineNum = 740;BA.debugLine="If (qtdCon + qtd) > qtdReq Then";

case 12:
//if
this.state = 15;
if ((_qtdcon+_qtd)>_qtdreq) { 
this.state = 14;
}if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 741;BA.debugLine="Msgbox(\"Quantidade excede o previsto. Previsto:";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Quantidade excede o previsto. Previsto: "+BA.NumberToString(_qtdreq)+" / Já conferido: "+BA.NumberToString(_qtdcon)),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 742;BA.debugLine="lblResult.Text = \"ERRO\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("ERRO"));
 //BA.debugLineNum = 743;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 744;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 747;BA.debugLine="Dim dth As String = DateTime.Now";
_dth = BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 748;BA.debugLine="Dim aprovador As Int = 0";
_aprovador = (int) (0);
 //BA.debugLineNum = 749;BA.debugLine="If EtiquetaModo = \"BIPAGEM MISTA\" Then aprovador";
if (true) break;

case 16:
//if
this.state = 21;
if ((parent.mostCurrent._etiquetamodo).equals("BIPAGEM MISTA")) { 
this.state = 18;
;}if (true) break;

case 18:
//C
this.state = 21;
_aprovador = parent._etiquetaaprovador;
if (true) break;

case 21:
//C
this.state = 22;
;
 //BA.debugLineNum = 751;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 752;BA.debugLine="Try";
if (true) break;

case 22:
//try
this.state = 27;
this.catchState = 26;
this.state = 24;
if (true) break;

case 24:
//C
this.state = 27;
this.catchState = 26;
 //BA.debugLineNum = 753;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbConfWms VA";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbConfWms VALUES("+BA.NumberToString(_nunota)+","+BA.NumberToString(_codprod)+","+BA.NumberToString(_qtd)+",'"+_dth+"',"+BA.NumberToString(_aprovador)+",'"+_sqlescape(_tipo)+"',"+parent.mostCurrent._main._codusu /*String*/ +",'N')");
 //BA.debugLineNum = 754;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 26:
//C
this.state = 27;
this.catchState = 0;
 if (true) break;
if (true) break;

case 27:
//C
this.state = 28;
this.catchState = 0;
;
 //BA.debugLineNum = 757;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 759;BA.debugLine="Wait For (EnviarBipagemServidor(nunota, codprod,";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _enviarbipagemservidor(_nunota,_codprod,_qtd,_aprovador,_tipo));
this.state = 42;
return;
case 42:
//C
this.state = 28;
_enviado = (Boolean) result[0];
;
 //BA.debugLineNum = 760;BA.debugLine="If enviado Then";
if (true) break;

case 28:
//if
this.state = 37;
if (_enviado) { 
this.state = 30;
}if (true) break;

case 30:
//C
this.state = 31;
 //BA.debugLineNum = 761;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 762;BA.debugLine="Try";
if (true) break;

case 31:
//try
this.state = 36;
this.catchState = 35;
this.state = 33;
if (true) break;

case 33:
//C
this.state = 36;
this.catchState = 35;
 //BA.debugLineNum = 763;BA.debugLine="Main.SQL1.ExecNonQuery(\"UPDATE tbConfWms SET EN";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("UPDATE tbConfWms SET ENVIADO = 'S' WHERE NUNOTA = "+BA.NumberToString(_nunota)+" AND CODPROD = "+BA.NumberToString(_codprod)+" AND DTH = '"+_dth+"'");
 //BA.debugLineNum = 764;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 35:
//C
this.state = 36;
this.catchState = 0;
 if (true) break;
if (true) break;

case 36:
//C
this.state = 37;
this.catchState = 0;
;
 //BA.debugLineNum = 767;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;

case 37:
//C
this.state = 38;
;
 //BA.debugLineNum = 770;BA.debugLine="qtdCon = Main.SQL1.ExecQuerySingleResult(\"SELECT";
_qtdcon = (float)(Double.parseDouble(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = "+BA.NumberToString(_nunota)+" AND CODPROD = "+BA.NumberToString(_codprod))));
 //BA.debugLineNum = 771;BA.debugLine="If qtdCon >= qtdReq Then";
if (true) break;

case 38:
//if
this.state = 41;
if (_qtdcon>=_qtdreq) { 
this.state = 40;
}if (true) break;

case 40:
//C
this.state = 41;
 //BA.debugLineNum = 772;BA.debugLine="Msgbox(\"Conferência concluída para o produto \" &";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Conferência concluída para o produto "+BA.NumberToString(_codprod)+"."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 41:
//C
this.state = -1;
;
 //BA.debugLineNum = 775;BA.debugLine="lblResult.Text = \"OK\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 776;BA.debugLine="lblResult.TextColor = Colors.Green";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Green);
 //BA.debugLineNum = 778;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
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
public static void  _requestcamandshow(String _target) throws Exception{
ResumableSub_RequestCamAndShow rsub = new ResumableSub_RequestCamAndShow(null,_target);
rsub.resume(processBA, null);
}
public static class ResumableSub_RequestCamAndShow extends BA.ResumableSub {
public ResumableSub_RequestCamAndShow(b4a.Wms.modconfproduto parent,String _target) {
this.parent = parent;
this._target = _target;
}
b4a.Wms.modconfproduto parent;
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
 //BA.debugLineNum = 213;BA.debugLine="scanTarget = target";
parent.mostCurrent._scantarget = _target;
 //BA.debugLineNum = 214;BA.debugLine="rp.CheckAndRequest(rp.PERMISSION_CAMERA)";
parent.mostCurrent._rp.CheckAndRequest(processBA,parent.mostCurrent._rp.PERMISSION_CAMERA);
 //BA.debugLineNum = 215;BA.debugLine="Wait For Activity_PermissionResult (Permission As";
anywheresoftware.b4a.keywords.Common.WaitFor("activity_permissionresult", processBA, this, null);
this.state = 5;
return;
case 5:
//C
this.state = 1;
_permission = (String) result[0];
_result = (Boolean) result[1];
;
 //BA.debugLineNum = 216;BA.debugLine="If Result = False Then";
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
 //BA.debugLineNum = 217;BA.debugLine="Msgbox(\"Permissão de câmera negada.\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Permissão de câmera negada."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 218;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = -1;
;
 //BA.debugLineNum = 220;BA.debugLine="ShowCamScanner";
_showcamscanner();
 //BA.debugLineNum = 221;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _activity_permissionresult(String _permission,boolean _result) throws Exception{
}
public static String  _resetetiquetaflow() throws Exception{
 //BA.debugLineNum = 856;BA.debugLine="Private Sub ResetEtiquetaFlow";
 //BA.debugLineNum = 857;BA.debugLine="EtiquetaModo = \"\"";
mostCurrent._etiquetamodo = "";
 //BA.debugLineNum = 858;BA.debugLine="EtiquetaAprovador = 0";
_etiquetaaprovador = (int) (0);
 //BA.debugLineNum = 859;BA.debugLine="EtiquetaNunota = 0";
_etiquetanunota = (int) (0);
 //BA.debugLineNum = 860;BA.debugLine="EtiquetaConcluida = False";
_etiquetaconcluida = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 861;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 862;BA.debugLine="Try";
try { //BA.debugLineNum = 863;BA.debugLine="Main.SQL1.ExecNonQuery(\"DELETE FROM tbConfWms WH";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("DELETE FROM tbConfWms WHERE NUNOTA = "+BA.NumberToString(mostCurrent._modconferencia._gnunota /*int*/ ));
 //BA.debugLineNum = 864;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e10) {
			processBA.setLastException(e10); };
 //BA.debugLineNum = 867;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 869;BA.debugLine="edtQtd.Text = 1";
mostCurrent._edtqtd.setText(BA.ObjectToCharSequence(1));
 //BA.debugLineNum = 870;BA.debugLine="edtProd.Text = \"\"";
mostCurrent._edtprod.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 871;BA.debugLine="edtLote.Text = \"\"";
mostCurrent._edtlote.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 872;BA.debugLine="edtProd.RequestFocus";
mostCurrent._edtprod.RequestFocus();
 //BA.debugLineNum = 873;BA.debugLine="End Sub";
return "";
}
public static String  _selecionarmodoetiqueta() throws Exception{
String[] _opcao = null;
anywheresoftware.b4a.objects.collections.List _r = null;
com.maximus.id.id _x = null;
int _m = 0;
 //BA.debugLineNum = 548;BA.debugLine="Private Sub SelecionarModoEtiqueta As String";
 //BA.debugLineNum = 549;BA.debugLine="Dim Opcao() As String";
_opcao = new String[(int) (0)];
java.util.Arrays.fill(_opcao,"");
 //BA.debugLineNum = 550;BA.debugLine="Opcao = Array As String(\"Bipagem um a um\", \"Bipag";
_opcao = new String[]{"Bipagem um a um","Bipagem Mista"};
 //BA.debugLineNum = 552;BA.debugLine="Dim r As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 553;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 554;BA.debugLine="r.AddAll(Opcao)";
_r.AddAll(anywheresoftware.b4a.keywords.Common.ArrayToList(_opcao));
 //BA.debugLineNum = 556;BA.debugLine="Dim x As id";
_x = new com.maximus.id.id();
 //BA.debugLineNum = 557;BA.debugLine="Dim m As Int";
_m = 0;
 //BA.debugLineNum = 558;BA.debugLine="m = x.InputList1(r, \"SELECIONE O TIPO DE BIPAGEM\"";
_m = _x.InputList1(_r,"SELECIONE O TIPO DE BIPAGEM",mostCurrent.activityBA);
 //BA.debugLineNum = 560;BA.debugLine="If m = 0 Then Return \"BIPAGEM UM A UM\"";
if (_m==0) { 
if (true) return "BIPAGEM UM A UM";};
 //BA.debugLineNum = 561;BA.debugLine="If m = 1 Then Return \"BIPAGEM MISTA\"";
if (_m==1) { 
if (true) return "BIPAGEM MISTA";};
 //BA.debugLineNum = 562;BA.debugLine="Return \"\"";
if (true) return "";
 //BA.debugLineNum = 563;BA.debugLine="End Sub";
return "";
}
public static String  _showcamscanner() throws Exception{
 //BA.debugLineNum = 223;BA.debugLine="Private Sub ShowCamScanner";
 //BA.debugLineNum = 224;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 225;BA.debugLine="pnlCam.Visible = True";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 226;BA.debugLine="pnlCam.BringToFront";
mostCurrent._pnlcam.BringToFront();
 //BA.debugLineNum = 227;BA.debugLine="CallSubDelayed(Me, \"StartCamScan\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconfproduto.getObject(),"StartCamScan");
 //BA.debugLineNum = 228;BA.debugLine="End Sub";
return "";
}
public static float  _solicitarquantidademista(int _codprod) throws Exception{
anywheresoftware.b4a.agraham.dialogs.InputDialog _id = null;
int _ret = 0;
 //BA.debugLineNum = 565;BA.debugLine="Private Sub SolicitarQuantidadeMista(codprod As In";
 //BA.debugLineNum = 566;BA.debugLine="Dim Id As InputDialog";
_id = new anywheresoftware.b4a.agraham.dialogs.InputDialog();
 //BA.debugLineNum = 567;BA.debugLine="Id.InputType = Id.INPUT_TYPE_NUMBERS";
_id.setInputType(_id.INPUT_TYPE_NUMBERS);
 //BA.debugLineNum = 568;BA.debugLine="Id.Hint = \"Quantidade\"";
_id.setHint("Quantidade");
 //BA.debugLineNum = 569;BA.debugLine="Dim ret As Int";
_ret = 0;
 //BA.debugLineNum = 570;BA.debugLine="ret = Id.Show(\"Digite a quantidade para o produto";
_ret = _id.Show("Digite a quantidade para o produto "+BA.NumberToString(_codprod),"Conferência Mista","OK","","Cancelar",mostCurrent.activityBA,(android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.Null));
 //BA.debugLineNum = 571;BA.debugLine="If ret <> DialogResponse.POSITIVE Then Return 0";
if (_ret!=anywheresoftware.b4a.keywords.Common.DialogResponse.POSITIVE) { 
if (true) return (float) (0);};
 //BA.debugLineNum = 572;BA.debugLine="If IsNumber(Id.Input) = False Then Return 0";
if (anywheresoftware.b4a.keywords.Common.IsNumber(_id.getInput())==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return (float) (0);};
 //BA.debugLineNum = 573;BA.debugLine="Return Id.Input";
if (true) return (float)(Double.parseDouble(_id.getInput()));
 //BA.debugLineNum = 574;BA.debugLine="End Sub";
return 0f;
}
public static String  _sqlescape(String _v) throws Exception{
 //BA.debugLineNum = 875;BA.debugLine="Private Sub SqlEscape(v As String) As String";
 //BA.debugLineNum = 876;BA.debugLine="If v = Null Then Return \"\"";
if (_v== null) { 
if (true) return "";};
 //BA.debugLineNum = 877;BA.debugLine="Return v.Replace(\"'\", \"''\")";
if (true) return _v.replace("'","''");
 //BA.debugLineNum = 878;BA.debugLine="End Sub";
return "";
}
public static String  _startcamscan() throws Exception{
 //BA.debugLineNum = 230;BA.debugLine="Private Sub StartCamScan";
 //BA.debugLineNum = 231;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 232;BA.debugLine="If pnlCam.Visible = False Then Return";
if (mostCurrent._pnlcam.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 233;BA.debugLine="If camScan.IsInitialized Then camScan.startScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.startScan();};
 //BA.debugLineNum = 234;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _verificaraprovacaoetiquetamista(int _nunota) throws Exception{
ResumableSub_VerificarAprovacaoEtiquetaMista rsub = new ResumableSub_VerificarAprovacaoEtiquetaMista(null,_nunota);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_VerificarAprovacaoEtiquetaMista extends BA.ResumableSub {
public ResumableSub_VerificarAprovacaoEtiquetaMista(b4a.Wms.modconfproduto parent,int _nunota) {
this.parent = parent;
this._nunota = _nunota;
}
b4a.Wms.modconfproduto parent;
int _nunota;
anywheresoftware.b4a.objects.collections.Map _res = null;
String _vsql = "";
String _str = "";
b4a.Wms.httpjob _japrov = null;
boolean _ok = false;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
int _status = 0;
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _aprovador = 0;
String _flag = "";

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
try {

        switch (state) {
            case -1:
{
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,null);return;}
case 0:
//C
this.state = 1;
 //BA.debugLineNum = 660;BA.debugLine="Dim res As Map";
_res = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 661;BA.debugLine="res.Initialize";
_res.Initialize();
 //BA.debugLineNum = 662;BA.debugLine="res.Put(\"OK\", False)";
_res.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 663;BA.debugLine="res.Put(\"APROVADOR\", 0)";
_res.Put((Object)("APROVADOR"),(Object)(0));
 //BA.debugLineNum = 665;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 666;BA.debugLine="vSql = \"SELECT TOP 1 CODUSU, CONFERENCIA_MISTA FR";
_vsql = "SELECT TOP 1 CODUSU, CONFERENCIA_MISTA FROM AD_TGWAPROVCONF WHERE NUNOTA = "+BA.NumberToString(_nunota)+" ORDER BY DT_APONTAMENTO DESC";
 //BA.debugLineNum = 668;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 669;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 670;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) & \"";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 671;BA.debugLine="Str = Str & \"	\" & Chr(34) & \"requestBody\" & Chr(3";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 672;BA.debugLine="Str = Str & \"			\" & Chr(34) & \"sql\" & Chr(34) & \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 673;BA.debugLine="Str = Str & \"		}\" & Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 674;BA.debugLine="Str = Str & \"}\" & Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 676;BA.debugLine="Dim jAprov As HttpJob";
_japrov = new b4a.Wms.httpjob();
 //BA.debugLineNum = 677;BA.debugLine="jAprov.Initialize(\"\" , Me)";
_japrov._initialize /*String*/ (processBA,"",modconfproduto.getObject());
 //BA.debugLineNum = 678;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 679;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 680;BA.debugLine="jAprov.Release";
_japrov._release /*String*/ ();
 //BA.debugLineNum = 681;BA.debugLine="Return res";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_res));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 683;BA.debugLine="jAprov.PostString(Main.gSankhya.ServiceUrl(\"DbExp";
_japrov._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 684;BA.debugLine="jAprov.GetRequest.SetContentType(\"application/jso";
_japrov._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 685;BA.debugLine="jAprov.GetRequest.SetHeader(\"Content-Type\", \"appl";
_japrov._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 686;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jAprov)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_japrov);
 //BA.debugLineNum = 688;BA.debugLine="Wait For (jAprov) JobDone(jAprov As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_japrov));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_japrov = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 690;BA.debugLine="If jAprov.Success Then";
if (true) break;

case 5:
//if
this.state = 26;
if (_japrov._success /*boolean*/ ) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 691;BA.debugLine="Try";
if (true) break;

case 8:
//try
this.state = 25;
this.catchState = 24;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 11;
this.catchState = 24;
 //BA.debugLineNum = 692;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 693;BA.debugLine="JSON.Initialize(jAprov.GetString2(\"ISO-8859-1\")";
_json.Initialize(_japrov._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 694;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 695;BA.debugLine="Dim status As Int = root.Get(\"status\")";
_status = (int)(BA.ObjectToNumber(_root.Get((Object)("status"))));
 //BA.debugLineNum = 696;BA.debugLine="If status = 1 Then";
if (true) break;

case 11:
//if
this.state = 22;
if (_status==1) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 697;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 698;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 699;BA.debugLine="If rows.Size > 0 Then";
if (true) break;

case 14:
//if
this.state = 21;
if (_rows.getSize()>0) { 
this.state = 16;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 700;BA.debugLine="Dim elementData As List = rows.Get(0)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 701;BA.debugLine="Dim aprovador As Int = elementData.Get(0)";
_aprovador = (int)(BA.ObjectToNumber(_elementdata.Get((int) (0))));
 //BA.debugLineNum = 702;BA.debugLine="Dim flag As String = \"\" & elementData.Get(1)";
_flag = ""+BA.ObjectToString(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 703;BA.debugLine="flag = flag.Trim.ToUpperCase";
_flag = _flag.trim().toUpperCase();
 //BA.debugLineNum = 704;BA.debugLine="If flag = \"TRUE\" Or flag = \"S\" Or flag = \"1\"";
if (true) break;

case 17:
//if
this.state = 20;
if ((_flag).equals("TRUE") || (_flag).equals("S") || (_flag).equals("1")) { 
this.state = 19;
}if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 705;BA.debugLine="res.Put(\"OK\", True)";
_res.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 706;BA.debugLine="res.Put(\"APROVADOR\", aprovador)";
_res.Put((Object)("APROVADOR"),(Object)(_aprovador));
 if (true) break;

case 20:
//C
this.state = 21;
;
 if (true) break;

case 21:
//C
this.state = 22;
;
 if (true) break;

case 22:
//C
this.state = 25;
;
 if (true) break;

case 24:
//C
this.state = 25;
this.catchState = 0;
 if (true) break;
if (true) break;

case 25:
//C
this.state = 26;
this.catchState = 0;
;
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 714;BA.debugLine="jAprov.Release";
_japrov._release /*String*/ ();
 //BA.debugLineNum = 715;BA.debugLine="Return res";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_res));return;};
 //BA.debugLineNum = 716;BA.debugLine="End Sub";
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
}
