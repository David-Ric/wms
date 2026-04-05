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

public class modsepaitem extends Activity implements B4AActivity{
	public static modsepaitem mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modsepaitem");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modsepaitem).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modsepaitem");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modsepaitem", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modsepaitem) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modsepaitem) Resume **");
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
		return modsepaitem.class;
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
            BA.LogInfo("** Activity (modsepaitem) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modsepaitem) Pause event (activity is not paused). **");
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
            modsepaitem mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modsepaitem) Resume **");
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
public static b4a.Wms.modsepaitem._meutpsepitem _tbtpitem = null;
public static int _gnutare = 0;
public static int _gnuseq = 0;
public static int _gordem = 0;
public static int _gtotseq = 0;
public b4a.Wms.sankhya _san = null;
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.HorizontalScrollViewWrapper _hsv = null;
public b4a.Wms.customlistview _clv3 = null;
public anywheresoftware.b4a.objects.SpinnerWrapper _spn1 = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btn1 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl2 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl3 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl4 = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edt1 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblproduto = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbllote = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblqtd = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblendereco = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncancelar = null;
public anywheresoftware.b4a.objects.PanelWrapper _painel1 = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtendereco = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtproduto = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblinforma = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncontinuar = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblresult = null;
public static int _vqtdsep = 0;
public static String _vendereco = "";
public static String _venddestino = "";
public static String _venddestcod = "";
public static String _vdtini = "";
public static String _vdtfin = "";
public anywheresoftware.b4a.objects.IME _ime = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnenviar = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlcam = null;
public qrcodereaderviewwrapper.qrCodeReaderViewWrapper _camscan = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncamcancelar = null;
public anywheresoftware.b4a.objects.RuntimePermissions _rp = null;
public static String _scantarget = "";
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modconferencia _modconferencia = null;
public b4a.Wms.modconfproduto _modconfproduto = null;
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
public static class _meutpsepitem{
public boolean IsInitialized;
public String[] NUTAREFA;
public String[] SEQUENCIA;
public String[] CODPROD;
public String[] PRODUTO;
public String[] CONTROLE;
public String[] CODEND;
public String[] ENDERECO;
public float[] QTDORIG;
public float[] QTD_SEG;
public void Initialize() {
IsInitialized = true;
NUTAREFA = new String[(int) (999)];
java.util.Arrays.fill(NUTAREFA,"");
SEQUENCIA = new String[(int) (999)];
java.util.Arrays.fill(SEQUENCIA,"");
CODPROD = new String[(int) (999)];
java.util.Arrays.fill(CODPROD,"");
PRODUTO = new String[(int) (999)];
java.util.Arrays.fill(PRODUTO,"");
CONTROLE = new String[(int) (999)];
java.util.Arrays.fill(CONTROLE,"");
CODEND = new String[(int) (999)];
java.util.Arrays.fill(CODEND,"");
ENDERECO = new String[(int) (999)];
java.util.Arrays.fill(ENDERECO,"");
QTDORIG = new float[(int) (999)];
;
QTD_SEG = new float[(int) (999)];
;
}
@Override
		public String toString() {
			return BA.TypeToString(this, false);
		}}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 54;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 56;BA.debugLine="Activity.LoadLayout(\"actvSepaItem\")";
mostCurrent._activity.LoadLayout("actvSepaItem",mostCurrent.activityBA);
 //BA.debugLineNum = 58;BA.debugLine="IME.Initialize(\"IME\")";
mostCurrent._ime.Initialize("IME");
 //BA.debugLineNum = 59;BA.debugLine="San.Initialize";
mostCurrent._san._initialize /*String*/ (processBA);
 //BA.debugLineNum = 60;BA.debugLine="Fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 63;BA.debugLine="hsv.Panel.Width = 100%x";
mostCurrent._hsv.getPanel().setWidth(anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 64;BA.debugLine="hsv.Panel.Height = 100%y ' Muito importante defin";
mostCurrent._hsv.getPanel().setHeight(anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 66;BA.debugLine="clv3.Initialize(Me, \"clv3\")";
mostCurrent._clv3._initialize /*String*/ (mostCurrent.activityBA,modsepaitem.getObject(),"clv3");
 //BA.debugLineNum = 67;BA.debugLine="hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%";
mostCurrent._hsv.getPanel().AddView((android.view.View)(mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (0),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (90),mostCurrent.activityBA));
 //BA.debugLineNum = 69;BA.debugLine="spn1.Add(\"Pesquisar\")";
mostCurrent._spn1.Add("Pesquisar");
 //BA.debugLineNum = 71;BA.debugLine="btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal p";
mostCurrent._btn1.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 73;BA.debugLine="Main.SQL1.BeginTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 74;BA.debugLine="Try";
try { //BA.debugLineNum = 75;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbITT \")";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbITT ");
 //BA.debugLineNum = 76;BA.debugLine="Main.SQL1.TransactionSuccessful";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 } 
       catch (Exception e16) {
			processBA.setLastException(e16); //BA.debugLineNum = 78;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("07995416",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 79;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Messa";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 81;BA.debugLine="Main.SQL1.EndTransaction";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 88;BA.debugLine="AtuaCodBarra(modSeparacao.GNunota)";
_atuacodbarra(BA.NumberToString(mostCurrent._modseparacao._gnunota /*int*/ ));
 //BA.debugLineNum = 90;BA.debugLine="ConfiguraEditTextModerno(edtEndereco)";
_configuraedittextmoderno(mostCurrent._edtendereco);
 //BA.debugLineNum = 91;BA.debugLine="ConfiguraEditTextModerno(edtProduto)";
_configuraedittextmoderno(mostCurrent._edtproduto);
 //BA.debugLineNum = 93;BA.debugLine="InitCamScanner";
_initcamscanner();
 //BA.debugLineNum = 95;BA.debugLine="GTotSeq = 0";
_gtotseq = (int) (0);
 //BA.debugLineNum = 96;BA.debugLine="edtEndereco.RequestFocus";
mostCurrent._edtendereco.RequestFocus();
 //BA.debugLineNum = 97;BA.debugLine="End Sub";
return "";
}
public static boolean  _activity_keypress(int _keycode) throws Exception{
 //BA.debugLineNum = 690;BA.debugLine="Sub Activity_KeyPress (KeyCode As Int) As Boolean";
 //BA.debugLineNum = 691;BA.debugLine="If KeyCode = KeyCodes.KEYCODE_BACK Then";
if (_keycode==anywheresoftware.b4a.keywords.Common.KeyCodes.KEYCODE_BACK) { 
 //BA.debugLineNum = 693;BA.debugLine="If Painel1.Visible = True Then";
if (mostCurrent._painel1.getVisible()==anywheresoftware.b4a.keywords.Common.True) { 
 //BA.debugLineNum = 698;BA.debugLine="Return True    ' <- bloqueia a ação padrão do b";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 };
 //BA.debugLineNum = 701;BA.debugLine="Return False   ' permite o comportamento normal d";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 702;BA.debugLine="End Sub";
return false;
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 602;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 603;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 604;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 605;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 598;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 600;BA.debugLine="End Sub";
return "";
}
public static void  _atuacodbarra(String _vnunota) throws Exception{
ResumableSub_AtuaCodBarra rsub = new ResumableSub_AtuaCodBarra(null,_vnunota);
rsub.resume(processBA, null);
}
public static class ResumableSub_AtuaCodBarra extends BA.ResumableSub {
public ResumableSub_AtuaCodBarra(b4a.Wms.modsepaitem parent,String _vnunota) {
this.parent = parent;
this._vnunota = _vnunota;
}
b4a.Wms.modsepaitem parent;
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
 //BA.debugLineNum = 101;BA.debugLine="ProgressDialogShow2(\"Atualizando Cód. Barras. Agu";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando Cód. Barras. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 102;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 105;BA.debugLine="vSql = \" Select CODPROD,CODBARRA,CODVOL,QUANTIDAD";
_vsql = " Select CODPROD,CODBARRA,CODVOL,QUANTIDADE "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 106;BA.debugLine="vSql = vSql & \" from VFXEAN \"&Chr(13)";
_vsql = _vsql+" from VFXEAN "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 107;BA.debugLine="vSql = vSql & \" where TABELA<> 'TGFEST' AND \"&Chr";
_vsql = _vsql+" where TABELA<> 'TGFEST' AND "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 108;BA.debugLine="vSql = vSql & \" CODPROD IN (\"&Chr(13)";
_vsql = _vsql+" CODPROD IN ("+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 109;BA.debugLine="vSql = vSql & \"				Select CODPROD \"&Chr(13)";
_vsql = _vsql+"				Select CODPROD "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 110;BA.debugLine="vSql = vSql & \"				FROM TGWITT \"&Chr(13)";
_vsql = _vsql+"				FROM TGWITT "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 111;BA.debugLine="vSql = vSql & \"				WHERE NUTAREFA = (Select NUTAR";
_vsql = _vsql+"				WHERE NUTAREFA = (Select NUTAREFA from TGWSEP WHERE nunota = "+_vnunota+" and NUSEPARACAO = "+BA.NumberToString(parent.mostCurrent._modseparacao._gnusep /*int*/ )+" ) "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 112;BA.debugLine="vSql = vSql & \"				GROUP BY CODPROD\"&Chr(13)";
_vsql = _vsql+"				GROUP BY CODPROD"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 113;BA.debugLine="vSql = vSql & \"				)\"&Chr(13)";
_vsql = _vsql+"				)"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 114;BA.debugLine="vSql = vSql & \" GROUP BY CODPROD,CODBARRA,CODVOL,";
_vsql = _vsql+" GROUP BY CODPROD,CODBARRA,CODVOL,QUANTIDADE"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 117;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 118;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 119;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 120;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 121;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 122;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 124;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 125;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 126;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 127;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 128;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 131;BA.debugLine="Dim jAtua As HttpJob";
_jatua = new b4a.Wms.httpjob();
 //BA.debugLineNum = 132;BA.debugLine="jAtua.Initialize(\"\" , Me)";
_jatua._initialize /*String*/ (processBA,"",modsepaitem.getObject());
 //BA.debugLineNum = 133;BA.debugLine="jAtua.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jatua._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 134;BA.debugLine="jAtua.GetRequest.SetContentType(\"application/json";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 135;BA.debugLine="jAtua.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jatua._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 136;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jAtua)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jatua);
 //BA.debugLineNum = 138;BA.debugLine="Wait For (jAtua) JobDone(jAtua As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jatua));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jatua = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 140;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 141;BA.debugLine="JSON.Initialize(jAtua.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jatua._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 143;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 144;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 145;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 146;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 147;BA.debugLine="If status = 1 Then";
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
 //BA.debugLineNum = 148;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 149;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 150;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 152;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 153;BA.debugLine="Try";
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
 //BA.debugLineNum = 154;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbCodbarra ");
 //BA.debugLineNum = 155;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 157;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("08060986",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 158;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 160;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 162;BA.debugLine="For i = 0 To rows.Size -1";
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
 //BA.debugLineNum = 163;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 165;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 166;BA.debugLine="Try";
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
 //BA.debugLineNum = 167;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbCodbarra";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbCodbarra VALUES('"+BA.ObjectToString(_elementdata.Get((int) (0)))+"','"+BA.ObjectToString(_elementdata.Get((int) (1)))+"','"+BA.ObjectToString(_elementdata.Get((int) (2)))+"','"+BA.ObjectToString(_elementdata.Get((int) (3)))+"' )");
 //BA.debugLineNum = 168;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 172;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("08061001",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 173;BA.debugLine="Msgbox(\"Error: \" & LastException.Message, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 175;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 179;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 180;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 181;BA.debugLine="atualizaDados";
_atualizadados();
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 185;BA.debugLine="jAtua.Release";
_jatua._release /*String*/ ();
 //BA.debugLineNum = 186;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 187;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 188;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 189;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 194;BA.debugLine="End Sub";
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
public static void  _atualizadados() throws Exception{
ResumableSub_atualizaDados rsub = new ResumableSub_atualizaDados(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaDados extends BA.ResumableSub {
public ResumableSub_atualizaDados(b4a.Wms.modsepaitem parent) {
this.parent = parent;
}
b4a.Wms.modsepaitem parent;
String _str = "";
String _vsql = "";
boolean _ok = false;
b4a.Wms.httpjob _jexp = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _i = 0;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
String _statusmessage = "";
int step57;
int limit57;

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
 //BA.debugLineNum = 210;BA.debugLine="ProgressDialogShow2(\"Carregando dados, aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando dados, aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 211;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 212;BA.debugLine="clv3.Clear";
parent.mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 214;BA.debugLine="If Main.codusu = 3  Then";
if (true) break;

case 1:
//if
this.state = 6;
if ((parent.mostCurrent._main._codusu /*String*/ ).equals(BA.NumberToString(3))) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 215;BA.debugLine="vSql = \" Select NUTAREFA, SEQUENCIA, CODPROD, PR";
_vsql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 216;BA.debugLine="vSql = vSql & \"FROM AD_VAPP_SEP_WMS_ITT\"&Chr(13)";
_vsql = _vsql+"FROM AD_VAPP_SEP_WMS_ITT"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 217;BA.debugLine="vSql = vSql & \"WHERE NUTAREFA = \" & modSeparacao";
_vsql = _vsql+"WHERE NUTAREFA = "+BA.NumberToString(parent.mostCurrent._modseparacao._gnutare /*int*/ )+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 218;BA.debugLine="vSql = vSql & \"ORDER BY ORDEM\"&Chr(13)";
_vsql = _vsql+"ORDER BY ORDEM"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 224;BA.debugLine="vSql = \" Select NUTAREFA, SEQUENCIA, CODPROD, PR";
_vsql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 225;BA.debugLine="vSql = vSql & \"FROM AD_VAPP_SEP_WMS_ITT\"&Chr(13)";
_vsql = _vsql+"FROM AD_VAPP_SEP_WMS_ITT"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 226;BA.debugLine="vSql = vSql & \"WHERE CODENDORIGEM IN (Select COD";
_vsql = _vsql+"WHERE CODENDORIGEM IN (Select CODENDINI FROM TGWEAS where CODAREASEP IN (Select CODAREASEP FROM TGWUAS where CODUSUSEP = "+parent.mostCurrent._main._codusu /*String*/ +"))"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 227;BA.debugLine="vSql = vSql & \"And NUTAREFA = \" & modSeparacao.G";
_vsql = _vsql+"And NUTAREFA = "+BA.NumberToString(parent.mostCurrent._modseparacao._gnutare /*int*/ )+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 228;BA.debugLine="vSql = vSql & \"ORDER BY ORDEM\"&Chr(13)";
_vsql = _vsql+"ORDER BY ORDEM"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
;
 //BA.debugLineNum = 232;BA.debugLine="If modSeparacao.GSepItem = 1 Then";

case 6:
//if
this.state = 9;
if ((parent.mostCurrent._modseparacao._gsepitem /*String*/ ).equals(BA.NumberToString(1))) { 
this.state = 8;
}if (true) break;

case 8:
//C
this.state = 9;
 //BA.debugLineNum = 233;BA.debugLine="vSql = \" Select NUTAREFA, SEQUENCIA, CODPROD, PR";
_vsql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 234;BA.debugLine="vSql = vSql & \"FROM AD_VAPP_SEP_WMS_ITT\"&Chr(13)";
_vsql = _vsql+"FROM AD_VAPP_SEP_WMS_ITT"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 235;BA.debugLine="vSql = vSql & \"WHERE CODUSUEXEC = \" & Main.codus";
_vsql = _vsql+"WHERE CODUSUEXEC = "+parent.mostCurrent._main._codusu /*String*/ +BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 236;BA.debugLine="vSql = vSql & \"ORDER BY ORDEM\"&Chr(13)";
_vsql = _vsql+"ORDER BY ORDEM"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 9:
//C
this.state = 10;
;
 //BA.debugLineNum = 240;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 241;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 242;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 243;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 244;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 245;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 247;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 66;
return;
case 66:
//C
this.state = 10;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 248;BA.debugLine="If ok = False Then";
if (true) break;

case 10:
//if
this.state = 13;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 12;
}if (true) break;

case 12:
//C
this.state = 13;
 //BA.debugLineNum = 249;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 250;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 251;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 13:
//C
this.state = 14;
;
 //BA.debugLineNum = 254;BA.debugLine="Dim jExp As HttpJob";
_jexp = new b4a.Wms.httpjob();
 //BA.debugLineNum = 255;BA.debugLine="jExp.Initialize(\"\" , Me)";
_jexp._initialize /*String*/ (processBA,"",modsepaitem.getObject());
 //BA.debugLineNum = 256;BA.debugLine="jExp.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jexp._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 257;BA.debugLine="jExp.GetRequest.SetContentType(\"application/json;";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 258;BA.debugLine="jExp.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 259;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jExp)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jexp);
 //BA.debugLineNum = 261;BA.debugLine="Wait For (jExp) JobDone(jExp As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jexp));
this.state = 67;
return;
case 67:
//C
this.state = 14;
_jexp = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 263;BA.debugLine="If jExp.Success Then";
if (true) break;

case 14:
//if
this.state = 65;
if (_jexp._success /*boolean*/ ) { 
this.state = 16;
}else {
this.state = 58;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 264;BA.debugLine="Try";
if (true) break;

case 17:
//try
this.state = 56;
this.catchState = 55;
this.state = 19;
if (true) break;

case 19:
//C
this.state = 20;
this.catchState = 55;
 //BA.debugLineNum = 266;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 267;BA.debugLine="JSON.Initialize(jExp.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jexp._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 269;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 270;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 271;BA.debugLine="Dim Status As String";
_status = "";
 //BA.debugLineNum = 272;BA.debugLine="Status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 273;BA.debugLine="If Status = 1 Then";
if (true) break;

case 20:
//if
this.state = 53;
if ((_status).equals(BA.NumberToString(1))) { 
this.state = 22;
}else {
this.state = 52;
}if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 274;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 275;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 276;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 281;BA.debugLine="If rows.Size = 0 Then";
if (true) break;

case 23:
//if
this.state = 50;
if (_rows.getSize()==0) { 
this.state = 25;
}else {
this.state = 27;
}if (true) break;

case 25:
//C
this.state = 50;
 //BA.debugLineNum = 282;BA.debugLine="Msgbox(\"Não foi vinculado Pedido a este usuár";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi vinculado Pedido a este usuário!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 287;BA.debugLine="tbTpItem.Initialize";
parent._tbtpitem.Initialize();
 //BA.debugLineNum = 288;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 28:
//for
this.state = 49;
step57 = 1;
limit57 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 68;
if (true) break;

case 68:
//C
this.state = 49;
if ((step57 > 0 && _i <= limit57) || (step57 < 0 && _i >= limit57)) this.state = 30;
if (true) break;

case 69:
//C
this.state = 68;
_i = ((int)(0 + _i + step57)) ;
if (true) break;

case 30:
//C
this.state = 31;
 //BA.debugLineNum = 289;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 291;BA.debugLine="vEndDestino = elementData.Get(13) ' endereco";
parent.mostCurrent._venddestino = BA.ObjectToString(_elementdata.Get((int) (13)));
 //BA.debugLineNum = 292;BA.debugLine="vEndDestCod = elementData.Get(14) ' endereco";
parent.mostCurrent._venddestcod = BA.ObjectToString(_elementdata.Get((int) (14)));
 //BA.debugLineNum = 295;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 296;BA.debugLine="Try";
if (true) break;

case 31:
//try
this.state = 48;
this.catchState = 47;
this.state = 33;
if (true) break;

case 33:
//C
this.state = 34;
this.catchState = 47;
 //BA.debugLineNum = 297;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 298;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA,";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA,QTD_SEP FROM tbITT where NUTAREFA = "+BA.NumberToString(parent.mostCurrent._modseparacao._gnutare /*int*/ )+" and SEQUENCIA = "+BA.ObjectToString(_elementdata.Get((int) (1)))+" and CODPROD = "+BA.ObjectToString(_elementdata.Get((int) (2))))));
 //BA.debugLineNum = 299;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 302;BA.debugLine="If cur.RowCount = 0 Then";
if (true) break;

case 34:
//if
this.state = 39;
if (_cur.getRowCount()==0) { 
this.state = 36;
}else {
this.state = 38;
}if (true) break;

case 36:
//C
this.state = 39;
 //BA.debugLineNum = 303;BA.debugLine="Main.SQL1.ExecNonQuery2(\"INSERT INTO tbITT";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("INSERT INTO tbITT "+"(NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD, CODVOL, QTD_SEG, CODVOL2, ENDERECO, ORDEM, DHFIN, QTD_SEP) "+"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{_elementdata.Get((int) (0)),_elementdata.Get((int) (1)),_elementdata.Get((int) (2)),_elementdata.Get((int) (3)),_elementdata.Get((int) (4)),_elementdata.Get((int) (5)),_elementdata.Get((int) (6)),_elementdata.Get((int) (7)),_elementdata.Get((int) (8)),_elementdata.Get((int) (9)),_elementdata.Get((int) (10)),_elementdata.Get((int) (11)),_elementdata.Get((int) (12)),_elementdata.Get((int) (15)),(Object)(0)}));
 if (true) break;

case 38:
//C
this.state = 39;
 //BA.debugLineNum = 325;BA.debugLine="Main.SQL1.ExecNonQuery2(\"UPDATE tbITT SET";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("UPDATE tbITT SET "+"NUTAREFA = ?, SEQUENCIA = ?, PRODUTO = ?, CONTROLE = ?, DESC_ENDERECO = ?, QTD = ?, CODVOL = ?, QTD_SEG = ?, CODVOL2 = ?, ENDERECO = ?, ORDEM = ?, DHFIN = ? "+"WHERE NUTAREFA = ? AND SEQUENCIA = ?",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{_elementdata.Get((int) (0)),_elementdata.Get((int) (1)),_elementdata.Get((int) (3)),_elementdata.Get((int) (4)),_elementdata.Get((int) (6)),_elementdata.Get((int) (7)),_elementdata.Get((int) (8)),_elementdata.Get((int) (9)),_elementdata.Get((int) (10)),_elementdata.Get((int) (11)),_elementdata.Get((int) (12)),_elementdata.Get((int) (15))}));
 if (true) break;

case 39:
//C
this.state = 40;
;
 //BA.debugLineNum = 343;BA.debugLine="Log(elementData.Get(15))";
anywheresoftware.b4a.keywords.Common.LogImpl("08192135",BA.ObjectToString(_elementdata.Get((int) (15))),0);
 //BA.debugLineNum = 344;BA.debugLine="If elementData.Get(15) = Null Or elementDat";
if (true) break;

case 40:
//if
this.state = 45;
if (_elementdata.Get((int) (15))== null || (_elementdata.Get((int) (15))).equals((Object)(""))) { 
this.state = 42;
}else {
this.state = 44;
}if (true) break;

case 42:
//C
this.state = 45;
 //BA.debugLineNum = 345;BA.debugLine="Main.SQL1.ExecNonQuery2(\"UPDATE tbITT SET";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("UPDATE tbITT SET QTD_SEP = 0"+" WHERE NUTAREFA = ? AND SEQUENCIA = ?",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{_elementdata.Get((int) (0)),_elementdata.Get((int) (1))}));
 if (true) break;

case 44:
//C
this.state = 45;
 //BA.debugLineNum = 351;BA.debugLine="Main.SQL1.ExecNonQuery2(\"UPDATE tbITT SET";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("UPDATE tbITT SET QTD_SEP = (case when QTD = 0 then QTD_SEG else QTD end)"+" WHERE NUTAREFA = ? AND SEQUENCIA = ?",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{_elementdata.Get((int) (0)),_elementdata.Get((int) (1))}));
 if (true) break;

case 45:
//C
this.state = 48;
;
 //BA.debugLineNum = 358;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 //BA.debugLineNum = 359;BA.debugLine="cur.Close";
_cur.Close();
 if (true) break;

case 47:
//C
this.state = 48;
this.catchState = 55;
 //BA.debugLineNum = 362;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("08192154",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 363;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 48:
//C
this.state = 69;
this.catchState = 55;
;
 //BA.debugLineNum = 365;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 49:
//C
this.state = 50;
;
 if (true) break;

case 50:
//C
this.state = 53;
;
 //BA.debugLineNum = 381;BA.debugLine="atualizaLista";
_atualizalista();
 //BA.debugLineNum = 383;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 384;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 52:
//C
this.state = 53;
 //BA.debugLineNum = 387;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 388;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 389;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 390;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 391;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 53:
//C
this.state = 56;
;
 if (true) break;

case 55:
//C
this.state = 56;
this.catchState = 0;
 //BA.debugLineNum = 396;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 397;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 398;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("08192190",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 399;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 56:
//C
this.state = 65;
this.catchState = 0;
;
 if (true) break;

case 58:
//C
this.state = 59;
 //BA.debugLineNum = 402;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 404;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 405;BA.debugLine="If jExp.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 59:
//if
this.state = 64;
if (_jexp._errormessage /*String*/ .contains("timeout")) { 
this.state = 61;
}else {
this.state = 63;
}if (true) break;

case 61:
//C
this.state = 64;
 //BA.debugLineNum = 406;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 63:
//C
this.state = 64;
 //BA.debugLineNum = 408;BA.debugLine="Msgbox(\"Erro na conexão: \" & jExp.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jexp._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 64:
//C
this.state = 65;
;
 //BA.debugLineNum = 410;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 65:
//C
this.state = -1;
;
 //BA.debugLineNum = 413;BA.debugLine="End Sub";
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
public static String  _atualizalista() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
int _i = 0;
 //BA.debugLineNum = 575;BA.debugLine="Sub atualizaLista";
 //BA.debugLineNum = 576;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 577;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, CODVOL, QTD_SEG, CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO  FROM tbITT where NUTAREFA = "+BA.NumberToString(mostCurrent._modseparacao._gnutare /*int*/ )+" order by ORDEM")));
 //BA.debugLineNum = 578;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 580;BA.debugLine="clv3.Clear";
mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 581;BA.debugLine="For i = 0 To cur.RowCount - 1";
{
final int step5 = 1;
final int limit5 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 582;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 583;BA.debugLine="vQtdSep = cur.GetString(\"QTD_SEP\")";
_vqtdsep = (int)(Double.parseDouble(_cur.GetString("QTD_SEP")));
 //BA.debugLineNum = 584;BA.debugLine="Log(vQtdSep)";
anywheresoftware.b4a.keywords.Common.LogImpl("08519689",BA.NumberToString(_vqtdsep),0);
 //BA.debugLineNum = 585;BA.debugLine="Log(cur.GetString(\"QTD\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("08519690",_cur.GetString("QTD"),0);
 //BA.debugLineNum = 588;BA.debugLine="clv3.Add(CreateListItem( _ 		            						c";
mostCurrent._clv3._add /*String*/ (_createlistitem(_cur.GetString("CODPROD")+"-"+_cur.GetString("PRODUTO"),"Lote: "+_cur.GetString("CONTROLE"),"Qtd: "+_cur.GetString("QTD")+" "+_cur.GetString("CODVOL")+" ou "+_cur.GetString("QTD_SEG")+" "+_cur.GetString("CODVOL2"),"   Endereço: "+_cur.GetString("DESC_ENDERECO"),mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),(Object)(_cur.GetString("SEQUENCIA")));
 }
};
 //BA.debugLineNum = 596;BA.debugLine="End Sub";
return "";
}
public static String  _btncamcancelar_click() throws Exception{
 //BA.debugLineNum = 654;BA.debugLine="Sub btnCamCancelar_Click";
 //BA.debugLineNum = 655;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 656;BA.debugLine="End Sub";
return "";
}
public static String  _btncancelar_click() throws Exception{
 //BA.debugLineNum = 681;BA.debugLine="Sub btnCancelar_Click";
 //BA.debugLineNum = 684;BA.debugLine="GNuSeq = GNuSeq + 1";
_gnuseq = (int) (_gnuseq+1);
 //BA.debugLineNum = 685;BA.debugLine="lblResult.Text=\"\"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 687;BA.debugLine="pulaIten";
_pulaiten();
 //BA.debugLineNum = 688;BA.debugLine="End Sub";
return "";
}
public static void  _btncontinuar_click() throws Exception{
ResumableSub_btnContinuar_Click rsub = new ResumableSub_btnContinuar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnContinuar_Click extends BA.ResumableSub {
public ResumableSub_btnContinuar_Click(b4a.Wms.modsepaitem parent) {
this.parent = parent;
}
b4a.Wms.modsepaitem parent;
anywheresoftware.b4a.sql.SQL.CursorWrapper _curpro = null;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cursep = null;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
String _vcodbar = "";
String _vcodprod = "";
float _vqtddig = 0f;
float _vqtdsal = 0f;
float _vqtdcodbarra = 0f;
String _vcontrole = "";
int _vseq = 0;
String _str = "";
String _strjob = "";
b4a.Wms.httpjob _jenv = null;
boolean _ok = false;
b4a.Wms.xml2map _xml = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _resp = null;
anywheresoftware.b4a.objects.collections.Map _atri = null;
String _stat = "";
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
 //BA.debugLineNum = 705;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy hh:mm:ss\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy hh:mm:ss");
 //BA.debugLineNum = 706;BA.debugLine="vDtFin = DateTime.Date(DateTime.Now)";
parent.mostCurrent._vdtfin = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 708;BA.debugLine="Dim CurPro As Cursor";
_curpro = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 709;BA.debugLine="Dim CurSep,Cur As Cursor";
_cursep = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 711;BA.debugLine="Dim vCodBar As String";
_vcodbar = "";
 //BA.debugLineNum = 712;BA.debugLine="Dim vCodProd As String";
_vcodprod = "";
 //BA.debugLineNum = 713;BA.debugLine="Dim vQtdDig,vQtdSal,vQtdCodBarra As Float";
_vqtddig = 0f;
_vqtdsal = 0f;
_vqtdcodbarra = 0f;
 //BA.debugLineNum = 714;BA.debugLine="Dim vControle As String";
_vcontrole = "";
 //BA.debugLineNum = 715;BA.debugLine="Dim vSeq As Int";
_vseq = 0;
 //BA.debugLineNum = 717;BA.debugLine="vCodBar = edtProduto.Text.Trim";
_vcodbar = parent.mostCurrent._edtproduto.getText().trim();
 //BA.debugLineNum = 718;BA.debugLine="vControle = edtEndereco.Text.Trim";
_vcontrole = parent.mostCurrent._edtendereco.getText().trim();
 //BA.debugLineNum = 722;BA.debugLine="If vEndereco <> edtEndereco.Text.Trim Then";
if (true) break;

case 1:
//if
this.state = 4;
if ((parent.mostCurrent._vendereco).equals(parent.mostCurrent._edtendereco.getText().trim()) == false) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 723;BA.debugLine="Msgbox(\"O endereco \"&edtEndereco.Text&\" não é va";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O endereco "+parent.mostCurrent._edtendereco.getText()+" não é valido. "),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 724;BA.debugLine="lblResult.Text = \"O endereco \"&edtEndereco.Text&";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("O endereco "+parent.mostCurrent._edtendereco.getText()+" não é valido. "));
 //BA.debugLineNum = 725;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 726;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 730;BA.debugLine="CurPro = Main.SQL1.ExecQuery(\"SELECT CODPROD, QUA";
_curpro = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODPROD, QUANTIDADE FROM tbCodbarra WHERE CODBARRA = '"+_vcodbar+"'")));
 //BA.debugLineNum = 731;BA.debugLine="CurPro.Position = 0";
_curpro.setPosition((int) (0));
 //BA.debugLineNum = 732;BA.debugLine="If CurPro.RowCount = 0 Then";
if (true) break;

case 5:
//if
this.state = 8;
if (_curpro.getRowCount()==0) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 733;BA.debugLine="Msgbox(\"O produto \"&vCodBar&\" não pertence ao pe";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O produto "+_vcodbar+" não pertence ao pedido/nota. "),BA.ObjectToCharSequence("Atenção!"),mostCurrent.activityBA);
 //BA.debugLineNum = 734;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 735;BA.debugLine="lblResult.Text = \"O \"&vCodBar&\" não pertence ao";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence("O "+_vcodbar+" não pertence ao pedido. "));
 //BA.debugLineNum = 736;BA.debugLine="lblResult.TextColor = Colors.Red";
parent.mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 737;BA.debugLine="edtProduto.Text=\"\"";
parent.mostCurrent._edtproduto.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 738;BA.debugLine="edtEndereco.Text=\"\"";
parent.mostCurrent._edtendereco.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 740;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 8:
//C
this.state = 9;
;
 //BA.debugLineNum = 742;BA.debugLine="vCodProd = CurPro.GetString(\"CODPROD\")";
_vcodprod = _curpro.GetString("CODPROD");
 //BA.debugLineNum = 743;BA.debugLine="vQtdCodBarra = CurPro.GetString(\"QUANTIDADE\")";
_vqtdcodbarra = (float)(Double.parseDouble(_curpro.GetString("QUANTIDADE")));
 //BA.debugLineNum = 744;BA.debugLine="CurPro.Close";
_curpro.Close();
 //BA.debugLineNum = 748;BA.debugLine="Cur = Main.SQL1.ExecQuery(\"SELECT SEQUENCIA FROM";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT SEQUENCIA FROM tbITT WHERE ENDERECO = '"+parent.mostCurrent._vendereco+"' and CODPROD= "+_vcodprod)));
 //BA.debugLineNum = 749;BA.debugLine="Cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 750;BA.debugLine="If Cur.RowCount > 0 Then";
if (true) break;

case 9:
//if
this.state = 12;
if (_cur.getRowCount()>0) { 
this.state = 11;
}if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 751;BA.debugLine="GNuSeq = Cur.GetString(\"SEQUENCIA\")";
parent._gnuseq = (int)(Double.parseDouble(_cur.GetString("SEQUENCIA")));
 if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 753;BA.debugLine="Cur.Close";
_cur.Close();
 //BA.debugLineNum = 756;BA.debugLine="ProgressDialogShow2(\"Enviando Dados... Aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Enviando Dados... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 758;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 759;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 760;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 761;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"It";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"ItemTarefa"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 762;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 763;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) &\"Produto\"";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Produto"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><field name="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DESCRPROD"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 769;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 770;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 771;BA.debugLine="Str = Str & \"				<SITUACAO>F</SITUACAO>\"& Chr(13";
_str = _str+"				<SITUACAO>F</SITUACAO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 772;BA.debugLine="Str = Str & \"				<CODUSUEXEC>\"& Main.codusu &\"</";
_str = _str+"				<CODUSUEXEC>"+parent.mostCurrent._main._codusu /*String*/ +"</CODUSUEXEC>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 773;BA.debugLine="Str = Str & \"				<DHINICIALEXEC>\"& vDtIni &\"</DH";
_str = _str+"				<DHINICIALEXEC>"+parent.mostCurrent._vdtini+"</DHINICIALEXEC>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 774;BA.debugLine="Str = Str & \"				<DHFINALEXEC>\"& vDtFin &\"</DHFI";
_str = _str+"				<DHFINALEXEC>"+parent.mostCurrent._vdtfin+"</DHFINALEXEC>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 775;BA.debugLine="Str = Str & \"				<AD_APPWMS>1</AD_APPWMS>\"& Chr(";
_str = _str+"				<AD_APPWMS>1</AD_APPWMS>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 776;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 777;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 778;BA.debugLine="Str = Str & \"				<NUTAREFA>\" & GNuTare	& \"</NUTA";
_str = _str+"				<NUTAREFA>"+BA.NumberToString(parent._gnutare)+"</NUTAREFA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 779;BA.debugLine="Str = Str & \"				<SEQUENCIA>\"& GNuSeq 	& \"</SEQU";
_str = _str+"				<SEQUENCIA>"+BA.NumberToString(parent._gnuseq)+"</SEQUENCIA>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 780;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 781;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 785;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 786;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 787;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 788;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 793;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 794;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 795;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 796;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 798;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 799;BA.debugLine="jEnv.Initialize(\"jobProPedItem\", Me)";
_jenv._initialize /*String*/ (processBA,"jobProPedItem",modsepaitem.getObject());
 //BA.debugLineNum = 800;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 47;
return;
case 47:
//C
this.state = 13;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 801;BA.debugLine="If ok = False Then";
if (true) break;

case 13:
//if
this.state = 16;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 15;
}if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 802;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 803;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 804;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 16:
//C
this.state = 17;
;
 //BA.debugLineNum = 806;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 807;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 808;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 810;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 48;
return;
case 48:
//C
this.state = 17;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 812;BA.debugLine="If jEnv.Success Then";
if (true) break;

case 17:
//if
this.state = 46;
if (_jenv._success /*boolean*/ ) { 
this.state = 19;
}else {
this.state = 39;
}if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 813;BA.debugLine="Try";
if (true) break;

case 20:
//try
this.state = 37;
this.catchState = 36;
this.state = 22;
if (true) break;

case 22:
//C
this.state = 23;
this.catchState = 36;
 //BA.debugLineNum = 818;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 819;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 821;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 822;BA.debugLine="root = xml.Parse(jEnv.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 823;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 824;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 825;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 826;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 827;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 828;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 830;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 23:
//if
this.state = 34;
if ((_stat).equals("1")) { 
this.state = 25;
}else {
this.state = 33;
}if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 831;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 833;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 834;BA.debugLine="Try";
if (true) break;

case 26:
//try
this.state = 31;
this.catchState = 30;
this.state = 28;
if (true) break;

case 28:
//C
this.state = 31;
this.catchState = 30;
 //BA.debugLineNum = 838;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 839;BA.debugLine="vSql = \"update tbITT set QTD_SEP = (case when";
_vsql = "update tbITT set QTD_SEP = (case when QTD = 0 then QTD_SEG else QTD end) ";
 //BA.debugLineNum = 840;BA.debugLine="vSql = vSql & \" , DHINI = '\" & vDtIni & \"'\"";
_vsql = _vsql+" , DHINI = '"+parent.mostCurrent._vdtini+"'";
 //BA.debugLineNum = 841;BA.debugLine="vSql = vSql & \" , DHFIN = '\" & vDtFin & \"'\"";
_vsql = _vsql+" , DHFIN = '"+parent.mostCurrent._vdtfin+"'";
 //BA.debugLineNum = 842;BA.debugLine="vSql = vSql & \" where ENDERECO = \"&vEndereco";
_vsql = _vsql+" where ENDERECO = "+parent.mostCurrent._vendereco;
 //BA.debugLineNum = 843;BA.debugLine="vSql = vSql & \"    and CODPROD = \"&vCodProd";
_vsql = _vsql+"    and CODPROD = "+_vcodprod;
 //BA.debugLineNum = 846;BA.debugLine="Main.SQL1.ExecNonQuery(vSql)";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery(_vsql);
 //BA.debugLineNum = 847;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 //BA.debugLineNum = 852;BA.debugLine="edtProduto.Text=\"\"";
parent.mostCurrent._edtproduto.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 853;BA.debugLine="edtEndereco.Text=\"\"";
parent.mostCurrent._edtendereco.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 854;BA.debugLine="lblResult.Text=\"\"";
parent.mostCurrent._lblresult.setText(BA.ObjectToCharSequence(""));
 if (true) break;

case 30:
//C
this.state = 31;
this.catchState = 36;
 //BA.debugLineNum = 861;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("09437341",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 862;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Me";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 31:
//C
this.state = 34;
this.catchState = 36;
;
 //BA.debugLineNum = 864;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 866;BA.debugLine="GNuSeq = GNuSeq+1";
parent._gnuseq = (int) (parent._gnuseq+1);
 //BA.debugLineNum = 867;BA.debugLine="pulaIten";
_pulaiten();
 if (true) break;

case 33:
//C
this.state = 34;
 //BA.debugLineNum = 871;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 873;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessag";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(parent.mostCurrent._fun._decodebase64 /*String*/ (BA.ObjectToString(_resp.Get((Object)("statusMessage"))))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 34:
//C
this.state = 37;
;
 if (true) break;

case 36:
//C
this.state = 37;
this.catchState = 0;
 //BA.debugLineNum = 877;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 878;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 879;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("09437359",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 880;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 37:
//C
this.state = 46;
this.catchState = 0;
;
 if (true) break;

case 39:
//C
this.state = 40;
 //BA.debugLineNum = 883;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 885;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 886;BA.debugLine="If jEnv.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 40:
//if
this.state = 45;
if (_jenv._errormessage /*String*/ .contains("timeout")) { 
this.state = 42;
}else {
this.state = 44;
}if (true) break;

case 42:
//C
this.state = 45;
 //BA.debugLineNum = 887;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 44:
//C
this.state = 45;
 //BA.debugLineNum = 889;BA.debugLine="Msgbox(\"Erro na conexão: \" & jEnv.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jenv._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 45:
//C
this.state = 46;
;
 //BA.debugLineNum = 891;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 if (true) break;

case 46:
//C
this.state = -1;
;
 //BA.debugLineNum = 893;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 894;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 897;BA.debugLine="End Sub";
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
public static String  _btnenviar_click() throws Exception{
anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper _bmp = null;
anywheresoftware.b4a.agraham.dialogs.InputDialog _id = null;
String _ret = "";
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
int _i = 0;
 //BA.debugLineNum = 909;BA.debugLine="Sub btnEnviar_Click";
 //BA.debugLineNum = 910;BA.debugLine="Dim bmp As Bitmap";
_bmp = new anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper();
 //BA.debugLineNum = 911;BA.debugLine="bmp.InitializeSample(File.DirAssets, \"logo.png\",4";
_bmp.InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logo.png",(int) (48),(int) (48));
 //BA.debugLineNum = 912;BA.debugLine="Dim Id As InputDialog";
_id = new anywheresoftware.b4a.agraham.dialogs.InputDialog();
 //BA.debugLineNum = 913;BA.debugLine="Id.InputType = Id.INPUT_TYPE_NUMBERS";
_id.setInputType(_id.INPUT_TYPE_NUMBERS);
 //BA.debugLineNum = 914;BA.debugLine="Id.Input = \"\"";
_id.setInput("");
 //BA.debugLineNum = 915;BA.debugLine="Id.Hint  = \"Digite o Endereço Destino\"";
_id.setHint("Digite o Endereço Destino");
 //BA.debugLineNum = 917;BA.debugLine="Id.HintColor = Colors.ARGB(196, 255, 140, 0)";
_id.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (196),(int) (255),(int) (140),(int) (0)));
 //BA.debugLineNum = 918;BA.debugLine="ret = DialogResponse.CANCEL";
_ret = BA.NumberToString(anywheresoftware.b4a.keywords.Common.DialogResponse.CANCEL);
 //BA.debugLineNum = 919;BA.debugLine="ret = Id.Show(\"Digite o Endereço\", \"Leve para o e";
_ret = BA.NumberToString(_id.Show("Digite o Endereço","Leve para o endreço: "+mostCurrent._venddestcod,"Ok","","",mostCurrent.activityBA,(android.graphics.Bitmap)(_bmp.getObject())));
 //BA.debugLineNum = 920;BA.debugLine="If Id.Input = vEndDestCod Then";
if ((_id.getInput()).equals(mostCurrent._venddestcod)) { 
 //BA.debugLineNum = 922;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 923;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODP";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD,CODVOL, QTD_SEG, CODVOL2, SEQUENCIA, PRODUTO, ENDERECO, QTD_SEP, DESC_ENDERECO, ORDEM, DHINI, DHFIN  FROM tbITT where QTD_SEP<>0  order by ORDEM")));
 //BA.debugLineNum = 924;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 925;BA.debugLine="For i = 0 To cur.RowCount - 1";
{
final int step14 = 1;
final int limit14 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
for (;_i <= limit14 ;_i = _i + step14 ) {
 //BA.debugLineNum = 926;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 928;BA.debugLine="Log(\"*** pula item\")";
anywheresoftware.b4a.keywords.Common.LogImpl("09633811","*** pula item",0);
 //BA.debugLineNum = 929;BA.debugLine="Log(cur.GetString(\"CODPROD\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("09633812",_cur.GetString("CODPROD"),0);
 //BA.debugLineNum = 930;BA.debugLine="Log(cur.GetString(\"QTD_SEP\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("09633813",_cur.GetString("QTD_SEP"),0);
 //BA.debugLineNum = 931;BA.debugLine="Log(cur.GetString(\"DHINI\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("09633814",_cur.GetString("DHINI"),0);
 //BA.debugLineNum = 932;BA.debugLine="Log(cur.GetString(\"DHFIN\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("09633815",_cur.GetString("DHFIN"),0);
 }
};
 };
 //BA.debugLineNum = 949;BA.debugLine="End Sub";
return "";
}
public static String  _camscan_result_found(String _retval) throws Exception{
String _v = "";
 //BA.debugLineNum = 658;BA.debugLine="Sub camScan_result_found(retval As String)";
 //BA.debugLineNum = 659;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 660;BA.debugLine="If retval = Null Then Return";
if (_retval== null) { 
if (true) return "";};
 //BA.debugLineNum = 661;BA.debugLine="Dim v As String = retval.Trim";
_v = _retval.trim();
 //BA.debugLineNum = 662;BA.debugLine="If v.Length = 0 Then Return";
if (_v.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 663;BA.debugLine="Select scanTarget";
switch (BA.switchObjectToInt(mostCurrent._scantarget,"PROD","END")) {
case 0: {
 //BA.debugLineNum = 665;BA.debugLine="edtProduto.Text = v";
mostCurrent._edtproduto.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 666;BA.debugLine="edtEndereco.RequestFocus";
mostCurrent._edtendereco.RequestFocus();
 break; }
case 1: {
 //BA.debugLineNum = 668;BA.debugLine="edtEndereco.Text = v";
mostCurrent._edtendereco.setText(BA.ObjectToCharSequence(_v));
 //BA.debugLineNum = 669;BA.debugLine="edtProduto.RequestFocus";
mostCurrent._edtproduto.RequestFocus();
 break; }
}
;
 //BA.debugLineNum = 671;BA.debugLine="End Sub";
return "";
}
public static String  _carregaiten(int _seq) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
int _i = 0;
 //BA.debugLineNum = 499;BA.debugLine="Sub carregaIten(Seq As Int)";
 //BA.debugLineNum = 501;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy hh:mm:ss\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy hh:mm:ss");
 //BA.debugLineNum = 502;BA.debugLine="vDtIni = DateTime.Date(DateTime.Now)";
mostCurrent._vdtini = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 504;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 505;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, CODVOL, QTD_SEG, CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO,ORDEM  FROM tbITT where QTD_SEP=0 and NUTAREFA = "+BA.NumberToString(_gnutare)+" and SEQUENCIA = "+BA.NumberToString(_seq)+" order by ORDEM")));
 //BA.debugLineNum = 506;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 507;BA.debugLine="If cur.RowCount = 0 Then";
if (_cur.getRowCount()==0) { 
 //BA.debugLineNum = 508;BA.debugLine="atualizaLista";
_atualizalista();
 //BA.debugLineNum = 509;BA.debugLine="Msgbox(\"A separação já foi concluida ou Itens já";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("A separação já foi concluida ou Itens já foi separado!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 //BA.debugLineNum = 510;BA.debugLine="Painel1.Visible = False";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 511;BA.debugLine="btn1.Visible = True";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 513;BA.debugLine="For i = 0 To cur.RowCount - 1";
{
final int step12 = 1;
final int limit12 = (int) (_cur.getRowCount()-1);
_i = (int) (0) ;
for (;_i <= limit12 ;_i = _i + step12 ) {
 //BA.debugLineNum = 514;BA.debugLine="cur.Position = i";
_cur.setPosition(_i);
 //BA.debugLineNum = 517;BA.debugLine="Painel1.Visible = True";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 518;BA.debugLine="btn1.Visible = False";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 520;BA.debugLine="lblInforma.Text  = \"Separação - Pegue o produto.";
mostCurrent._lblinforma.setText(BA.ObjectToCharSequence("Separação - Pegue o produto."));
 //BA.debugLineNum = 521;BA.debugLine="lblProduto.Text  = \"Prod: \" & cur.GetString(\"COD";
mostCurrent._lblproduto.setText(BA.ObjectToCharSequence("Prod: "+_cur.GetString("CODPROD")+"-"+_cur.GetString("PRODUTO")));
 //BA.debugLineNum = 522;BA.debugLine="lblLote.Text 	 = \"Lote: \" & cur.GetString(\"CONTR";
mostCurrent._lbllote.setText(BA.ObjectToCharSequence("Lote: "+_cur.GetString("CONTROLE")));
 //BA.debugLineNum = 523;BA.debugLine="lblQtd.Text 	 = \"Qtd: \" & cur.GetString(\"QTD\")&\"";
mostCurrent._lblqtd.setText(BA.ObjectToCharSequence("Qtd: "+_cur.GetString("QTD")+" "+_cur.GetString("CODVOL")+" ou "+_cur.GetString("QTD_SEG")+" "+_cur.GetString("CODVOL2")));
 //BA.debugLineNum = 524;BA.debugLine="lblEndereco.Text = \"End.: \" & cur.GetString(\"DES";
mostCurrent._lblendereco.setText(BA.ObjectToCharSequence("End.: "+_cur.GetString("DESC_ENDERECO")));
 //BA.debugLineNum = 526;BA.debugLine="vEndereco = cur.GetString(\"ENDERECO\")";
mostCurrent._vendereco = _cur.GetString("ENDERECO");
 //BA.debugLineNum = 527;BA.debugLine="vQtdSep   = cur.GetString(\"QTD_SEP\")";
_vqtdsep = (int)(Double.parseDouble(_cur.GetString("QTD_SEP")));
 //BA.debugLineNum = 528;BA.debugLine="GOrdem	  = cur.GetString(\"ORDEM\")";
_gordem = (int)(Double.parseDouble(_cur.GetString("ORDEM")));
 }
};
 //BA.debugLineNum = 533;BA.debugLine="End Sub";
return "";
}
public static String  _clv3_itemclick(int _index,Object _value) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
String _vordem = "";
 //BA.debugLineNum = 471;BA.debugLine="Sub clv3_ItemClick(Index As Int, Value As Object)";
 //BA.debugLineNum = 473;BA.debugLine="GNuTare = modSeparacao.GNuTare";
_gnutare = mostCurrent._modseparacao._gnutare /*int*/ ;
 //BA.debugLineNum = 474;BA.debugLine="GNuSeq  = Value";
_gnuseq = (int)(BA.ObjectToNumber(_value));
 //BA.debugLineNum = 477;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 478;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,QTD_SEP,ORDEM FROM tbITT where NUTAREFA = "+BA.NumberToString(_gnutare)+" and SEQUENCIA="+BA.NumberToString(_gnuseq))));
 //BA.debugLineNum = 479;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 480;BA.debugLine="GTotSeq = cur.RowCount";
_gtotseq = _cur.getRowCount();
 //BA.debugLineNum = 481;BA.debugLine="Dim vOrdem As String";
_vordem = "";
 //BA.debugLineNum = 482;BA.debugLine="vOrdem = cur.GetString(\"ORDEM\")";
_vordem = _cur.GetString("ORDEM");
 //BA.debugLineNum = 483;BA.debugLine="Log(cur.GetString(\"CODPROD\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("08323084",_cur.GetString("CODPROD"),0);
 //BA.debugLineNum = 484;BA.debugLine="Log(cur.GetString(\"QTD_SEP\"))";
anywheresoftware.b4a.keywords.Common.LogImpl("08323085",_cur.GetString("QTD_SEP"),0);
 //BA.debugLineNum = 485;BA.debugLine="cur.Close";
_cur.Close();
 //BA.debugLineNum = 487;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,ORDEM FROM tbITT where NUTAREFA = "+BA.NumberToString(_gnutare)+" and QTD_SEP=0 and  ORDEM < "+_vordem+" order by ORDEM")));
 //BA.debugLineNum = 488;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 489;BA.debugLine="If cur.RowCount > 0 Then";
if (_cur.getRowCount()>0) { 
 //BA.debugLineNum = 490;BA.debugLine="Msgbox(\"Tem produto anterior para separar!!! \"&c";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Tem produto anterior para separar!!! "+_cur.GetString("CODPROD")+" "+_cur.GetString("PRODUTO")),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 //BA.debugLineNum = 491;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 493;BA.debugLine="cur.Close";
_cur.Close();
 //BA.debugLineNum = 495;BA.debugLine="carregaIten(GNuSeq)";
_carregaiten(_gnuseq);
 //BA.debugLineNum = 497;BA.debugLine="End Sub";
return "";
}
public static String  _configuraedittextmoderno(anywheresoftware.b4a.objects.EditTextWrapper _et) throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
 //BA.debugLineNum = 196;BA.debugLine="Sub ConfiguraEditTextModerno(et As EditText)";
 //BA.debugLineNum = 198;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 199;BA.debugLine="cd.Initialize2(Colors.White, 2dip,3dip, Colors.RG";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (3)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 200;BA.debugLine="et.Background = cd";
_et.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 203;BA.debugLine="et.TextColor = Colors.Black";
_et.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 204;BA.debugLine="et.HintColor = Colors.RGB(160, 160, 160) ' cinza";
_et.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 205;BA.debugLine="et.TextSize = 16";
_et.setTextSize((float) (16));
 //BA.debugLineNum = 206;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createlistitem(String _text,String _text1,String _text2,String _text3,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 415;BA.debugLine="Sub CreateListItem(Text As String,Text1 As String,";
 //BA.debugLineNum = 417;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 418;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 419;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 421;BA.debugLine="lbl.Initialize(\"\")";
mostCurrent._lbl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 422;BA.debugLine="lbl2.Initialize(\"\")";
mostCurrent._lbl2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 423;BA.debugLine="lbl3.Initialize(\"\")";
mostCurrent._lbl3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 424;BA.debugLine="lbl4.Initialize(\"\")";
mostCurrent._lbl4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 426;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
mostCurrent._lbl.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 427;BA.debugLine="lbl.Text = Text";
mostCurrent._lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 428;BA.debugLine="lbl.TextSize = 14";
mostCurrent._lbl.setTextSize((float) (14));
 //BA.debugLineNum = 429;BA.debugLine="lbl.TextColor = Colors.Black";
mostCurrent._lbl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 432;BA.debugLine="lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl2.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 433;BA.debugLine="lbl2.Text = Text1";
mostCurrent._lbl2.setText(BA.ObjectToCharSequence(_text1));
 //BA.debugLineNum = 434;BA.debugLine="lbl2.TextSize = 14";
mostCurrent._lbl2.setTextSize((float) (14));
 //BA.debugLineNum = 435;BA.debugLine="lbl2.TextColor = Colors.Black";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 436;BA.debugLine="If Text1 = \"Aguardando conferencia\" Then";
if ((_text1).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 437;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 439;BA.debugLine="If Text1 = \"Em processo de conferencia\" Then";
if ((_text1).equals("Em processo de conferencia")) { 
 //BA.debugLineNum = 440;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 442;BA.debugLine="If Text1 = \"Conferencia com divergencia\" Then";
if ((_text1).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 443;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 447;BA.debugLine="lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl3.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 448;BA.debugLine="lbl3.Text = Text2";
mostCurrent._lbl3.setText(BA.ObjectToCharSequence(_text2));
 //BA.debugLineNum = 449;BA.debugLine="lbl3.TextSize = 14";
mostCurrent._lbl3.setTextSize((float) (14));
 //BA.debugLineNum = 450;BA.debugLine="lbl3.TextColor = Colors.Black";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 452;BA.debugLine="lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl4.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 453;BA.debugLine="lbl4.Text = Text3";
mostCurrent._lbl4.setText(BA.ObjectToCharSequence(_text3));
 //BA.debugLineNum = 454;BA.debugLine="lbl4.TextSize = 14";
mostCurrent._lbl4.setTextSize((float) (14));
 //BA.debugLineNum = 455;BA.debugLine="lbl4.TextColor = Colors.Black";
mostCurrent._lbl4.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 457;BA.debugLine="If vQtdSep > 0 Then";
if (_vqtdsep>0) { 
 //BA.debugLineNum = 458;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 //BA.debugLineNum = 459;BA.debugLine="lbl3.TextColor = Colors.Blue";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 463;BA.debugLine="p.AddView(lbl, 10dip, -30dip, 445dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (445)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 464;BA.debugLine="p.AddView(lbl2, 25dip, 00dip, 450dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl2.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (450)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 465;BA.debugLine="p.AddView(lbl3, 150dip, 00dip, 450dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl3.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (150)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (450)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 466;BA.debugLine="p.AddView(lbl4, 00dip, 30dip, 450dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl4.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (450)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 468;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 469;BA.debugLine="End Sub";
return null;
}
public static String  _edtendereco_enterpressed() throws Exception{
 //BA.debugLineNum = 900;BA.debugLine="Sub edtEndereco_EnterPressed";
 //BA.debugLineNum = 901;BA.debugLine="edtProduto.RequestFocus  ' Troca o foco para o pr";
mostCurrent._edtproduto.RequestFocus();
 //BA.debugLineNum = 902;BA.debugLine="End Sub";
return "";
}
public static String  _edtendereco_longclick() throws Exception{
 //BA.debugLineNum = 677;BA.debugLine="Sub edtEndereco_LongClick";
 //BA.debugLineNum = 678;BA.debugLine="RequestCamAndShow(\"END\")";
_requestcamandshow("END");
 //BA.debugLineNum = 679;BA.debugLine="End Sub";
return "";
}
public static String  _edtproduto_enterpressed() throws Exception{
 //BA.debugLineNum = 904;BA.debugLine="Sub edtProduto_EnterPressed";
 //BA.debugLineNum = 906;BA.debugLine="btnContinuar_Click";
_btncontinuar_click();
 //BA.debugLineNum = 907;BA.debugLine="End Sub";
return "";
}
public static String  _edtproduto_longclick() throws Exception{
 //BA.debugLineNum = 673;BA.debugLine="Sub edtProduto_LongClick";
 //BA.debugLineNum = 674;BA.debugLine="RequestCamAndShow(\"PROD\")";
_requestcamandshow("PROD");
 //BA.debugLineNum = 675;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 16;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 19;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 20;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 22;BA.debugLine="Private hsv As HorizontalScrollView";
mostCurrent._hsv = new anywheresoftware.b4a.objects.HorizontalScrollViewWrapper();
 //BA.debugLineNum = 23;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 24;BA.debugLine="Private spn1 As Spinner";
mostCurrent._spn1 = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 25;BA.debugLine="Private btn1 As Button";
mostCurrent._btn1 = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Dim lbl,lbl2,lbl3,lbl4 As Label";
mostCurrent._lbl = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl2 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl3 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private edt1 As EditText";
mostCurrent._edt1 = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 30;BA.debugLine="Private lblProduto As Label";
mostCurrent._lblproduto = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Private lblLote As Label";
mostCurrent._lbllote = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 32;BA.debugLine="Private lblQtd As Label";
mostCurrent._lblqtd = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 33;BA.debugLine="Private lblEndereco As Label";
mostCurrent._lblendereco = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 34;BA.debugLine="Private btnCancelar As Button";
mostCurrent._btncancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 35;BA.debugLine="Private Painel1 As Panel";
mostCurrent._painel1 = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 36;BA.debugLine="Private edtEndereco As EditText";
mostCurrent._edtendereco = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private edtProduto As EditText";
mostCurrent._edtproduto = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 38;BA.debugLine="Private lblInforma As Label";
mostCurrent._lblinforma = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 39;BA.debugLine="Private btnContinuar As Button";
mostCurrent._btncontinuar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 40;BA.debugLine="Private lblResult As Label";
mostCurrent._lblresult = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 42;BA.debugLine="Private vQtdSep As Int";
_vqtdsep = 0;
 //BA.debugLineNum = 43;BA.debugLine="Private vEndereco, vEndDestino, vEndDestCod As St";
mostCurrent._vendereco = "";
mostCurrent._venddestino = "";
mostCurrent._venddestcod = "";
 //BA.debugLineNum = 44;BA.debugLine="Private vDtIni, vDtFin As String";
mostCurrent._vdtini = "";
mostCurrent._vdtfin = "";
 //BA.debugLineNum = 45;BA.debugLine="Dim IME As IME";
mostCurrent._ime = new anywheresoftware.b4a.objects.IME();
 //BA.debugLineNum = 46;BA.debugLine="Private btnEnviar As Button";
mostCurrent._btnenviar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 47;BA.debugLine="Private pnlCam As Panel";
mostCurrent._pnlcam = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 48;BA.debugLine="Private camScan As QRCodeReaderView";
mostCurrent._camscan = new qrcodereaderviewwrapper.qrCodeReaderViewWrapper();
 //BA.debugLineNum = 49;BA.debugLine="Private btnCamCancelar As Button";
mostCurrent._btncamcancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 50;BA.debugLine="Private rp As RuntimePermissions";
mostCurrent._rp = new anywheresoftware.b4a.objects.RuntimePermissions();
 //BA.debugLineNum = 51;BA.debugLine="Private scanTarget As String";
mostCurrent._scantarget = "";
 //BA.debugLineNum = 52;BA.debugLine="End Sub";
return "";
}
public static String  _hidecamscanner() throws Exception{
 //BA.debugLineNum = 649;BA.debugLine="Private Sub HideCamScanner";
 //BA.debugLineNum = 650;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 651;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 652;BA.debugLine="End Sub";
return "";
}
public static String  _initcamscanner() throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcamcancelar = null;
 //BA.debugLineNum = 607;BA.debugLine="Private Sub InitCamScanner";
 //BA.debugLineNum = 608;BA.debugLine="pnlCam.Initialize(\"pnlCam\")";
mostCurrent._pnlcam.Initialize(mostCurrent.activityBA,"pnlCam");
 //BA.debugLineNum = 609;BA.debugLine="pnlCam.Color = Colors.Black";
mostCurrent._pnlcam.setColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 610;BA.debugLine="pnlCam.Visible = False";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 611;BA.debugLine="Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlcam.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 613;BA.debugLine="camScan.Initialize(\"camScan\")";
mostCurrent._camscan.Initialize(processBA,"camScan");
 //BA.debugLineNum = 614;BA.debugLine="pnlCam.AddView(camScan, 0, 0, 100%x, 100%y - 70di";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._camscan.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))));
 //BA.debugLineNum = 616;BA.debugLine="btnCamCancelar.Initialize(\"btnCamCancelar\")";
mostCurrent._btncamcancelar.Initialize(mostCurrent.activityBA,"btnCamCancelar");
 //BA.debugLineNum = 617;BA.debugLine="btnCamCancelar.Text = \"Cancelar\"";
mostCurrent._btncamcancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 618;BA.debugLine="btnCamCancelar.TextColor = Colors.White";
mostCurrent._btncamcancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 619;BA.debugLine="Dim cdCamCancelar As ColorDrawable";
_cdcamcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 620;BA.debugLine="cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161)";
_cdcamcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 621;BA.debugLine="btnCamCancelar.Background = cdCamCancelar";
mostCurrent._btncamcancelar.setBackground((android.graphics.drawable.Drawable)(_cdcamcancelar.getObject()));
 //BA.debugLineNum = 622;BA.debugLine="pnlCam.AddView(btnCamCancelar, 0, 100%y - 70dip,";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._btncamcancelar.getObject()),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));
 //BA.debugLineNum = 623;BA.debugLine="End Sub";
return "";
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 10;BA.debugLine="Type meuTpSepItem (NUTAREFA(999) As String, SEQUE";
;
 //BA.debugLineNum = 11;BA.debugLine="Dim tbTpItem As meuTpSepItem";
_tbtpitem = new b4a.Wms.modsepaitem._meutpsepitem();
 //BA.debugLineNum = 12;BA.debugLine="Dim GNuTare,GNuSeq,GOrdem,GTotSeq As Int";
_gnutare = 0;
_gnuseq = 0;
_gordem = 0;
_gtotseq = 0;
 //BA.debugLineNum = 14;BA.debugLine="End Sub";
return "";
}
public static String  _pulaiten() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
 //BA.debugLineNum = 535;BA.debugLine="Sub pulaIten";
 //BA.debugLineNum = 537;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy hh:mm:ss\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy hh:mm:ss");
 //BA.debugLineNum = 538;BA.debugLine="vDtIni = DateTime.Date(DateTime.Now)";
mostCurrent._vdtini = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 540;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 541;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD,CODVOL,QTD_SEG,CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO,ORDEM  FROM tbITT where QTD_SEP=0 and ORDEM > "+BA.NumberToString(_gordem)+" and NUTAREFA = "+BA.NumberToString(mostCurrent._modseparacao._gnutare /*int*/ )+" order by ORDEM")));
 //BA.debugLineNum = 542;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 543;BA.debugLine="If cur.RowCount = 0 Then";
if (_cur.getRowCount()==0) { 
 //BA.debugLineNum = 544;BA.debugLine="Msgbox(\"Itens já foi separado!!!\",\"Aviso\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Itens já foi separado!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 //BA.debugLineNum = 545;BA.debugLine="Painel1.Visible = False";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 546;BA.debugLine="btn1.Visible = True";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 547;BA.debugLine="atualizaLista";
_atualizalista();
 }else {
 //BA.debugLineNum = 549;BA.debugLine="Painel1.Visible = True";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 550;BA.debugLine="btn1.Visible = False";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 552;BA.debugLine="lblInforma.Text  = \"Separação - Pegue o produto";
mostCurrent._lblinforma.setText(BA.ObjectToCharSequence("Separação - Pegue o produto abaixo."));
 //BA.debugLineNum = 553;BA.debugLine="lblProduto.Text  = \"Prod: \" & cur.GetString(\"COD";
mostCurrent._lblproduto.setText(BA.ObjectToCharSequence("Prod: "+_cur.GetString("CODPROD")+"-"+_cur.GetString("PRODUTO")));
 //BA.debugLineNum = 554;BA.debugLine="lblLote.Text 	 = \"Lote: \" & cur.GetString(\"CONTR";
mostCurrent._lbllote.setText(BA.ObjectToCharSequence("Lote: "+_cur.GetString("CONTROLE")));
 //BA.debugLineNum = 555;BA.debugLine="lblQtd.Text 	 = \"Qtd: \" & cur.GetString(\"QTD\")&\"";
mostCurrent._lblqtd.setText(BA.ObjectToCharSequence("Qtd: "+_cur.GetString("QTD")+" "+_cur.GetString("CODVOL")+" ou "+_cur.GetString("QTD_SEG")+" "+_cur.GetString("CODVOL2")));
 //BA.debugLineNum = 556;BA.debugLine="lblEndereco.Text = \"Endereço: \" & cur.GetString(";
mostCurrent._lblendereco.setText(BA.ObjectToCharSequence("Endereço: "+_cur.GetString("DESC_ENDERECO")));
 //BA.debugLineNum = 558;BA.debugLine="vEndereco = cur.GetString(\"ENDERECO\")";
mostCurrent._vendereco = _cur.GetString("ENDERECO");
 //BA.debugLineNum = 559;BA.debugLine="vQtdSep = cur.GetString(\"QTD_SEP\")";
_vqtdsep = (int)(Double.parseDouble(_cur.GetString("QTD_SEP")));
 //BA.debugLineNum = 560;BA.debugLine="GOrdem	= cur.GetString(\"ORDEM\")";
_gordem = (int)(Double.parseDouble(_cur.GetString("ORDEM")));
 };
 //BA.debugLineNum = 573;BA.debugLine="End Sub";
return "";
}
public static void  _requestcamandshow(String _target) throws Exception{
ResumableSub_RequestCamAndShow rsub = new ResumableSub_RequestCamAndShow(null,_target);
rsub.resume(processBA, null);
}
public static class ResumableSub_RequestCamAndShow extends BA.ResumableSub {
public ResumableSub_RequestCamAndShow(b4a.Wms.modsepaitem parent,String _target) {
this.parent = parent;
this._target = _target;
}
b4a.Wms.modsepaitem parent;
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
 //BA.debugLineNum = 626;BA.debugLine="scanTarget = target";
parent.mostCurrent._scantarget = _target;
 //BA.debugLineNum = 627;BA.debugLine="rp.CheckAndRequest(rp.PERMISSION_CAMERA)";
parent.mostCurrent._rp.CheckAndRequest(processBA,parent.mostCurrent._rp.PERMISSION_CAMERA);
 //BA.debugLineNum = 628;BA.debugLine="Wait For Activity_PermissionResult (Permission As";
anywheresoftware.b4a.keywords.Common.WaitFor("activity_permissionresult", processBA, this, null);
this.state = 5;
return;
case 5:
//C
this.state = 1;
_permission = (String) result[0];
_result = (Boolean) result[1];
;
 //BA.debugLineNum = 629;BA.debugLine="If Result = False Then";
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
 //BA.debugLineNum = 630;BA.debugLine="Msgbox(\"Permissão de câmera negada.\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Permissão de câmera negada."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 631;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = -1;
;
 //BA.debugLineNum = 633;BA.debugLine="ShowCamScanner";
_showcamscanner();
 //BA.debugLineNum = 634;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _activity_permissionresult(String _permission,boolean _result) throws Exception{
}
public static String  _showcamscanner() throws Exception{
 //BA.debugLineNum = 636;BA.debugLine="Private Sub ShowCamScanner";
 //BA.debugLineNum = 637;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 638;BA.debugLine="pnlCam.Visible = True";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 639;BA.debugLine="pnlCam.BringToFront";
mostCurrent._pnlcam.BringToFront();
 //BA.debugLineNum = 640;BA.debugLine="CallSubDelayed(Me, \"StartCamScan\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modsepaitem.getObject(),"StartCamScan");
 //BA.debugLineNum = 641;BA.debugLine="End Sub";
return "";
}
public static String  _startcamscan() throws Exception{
 //BA.debugLineNum = 643;BA.debugLine="Private Sub StartCamScan";
 //BA.debugLineNum = 644;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 645;BA.debugLine="If pnlCam.Visible = False Then Return";
if (mostCurrent._pnlcam.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 646;BA.debugLine="If camScan.IsInitialized Then camScan.startScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.startScan();};
 //BA.debugLineNum = 647;BA.debugLine="End Sub";
return "";
}
}
