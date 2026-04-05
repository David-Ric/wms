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

public class modconfentrada extends Activity implements B4AActivity{
	public static modconfentrada mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modconfentrada");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modconfentrada).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modconfentrada");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modconfentrada", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modconfentrada) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modconfentrada) Resume **");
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
		return modconfentrada.class;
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
            BA.LogInfo("** Activity (modconfentrada) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modconfentrada) Pause event (activity is not paused). **");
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
            modconfentrada mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modconfentrada) Resume **");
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
public static b4a.Wms.modconfentrada._meutpconfent _tbsep = null;
public static int _gnunota = 0;
public static int _gnurec = 0;
public static int _gnuconf = 0;
public static String _gend = "";
public static String _status = "";
public b4a.Wms.sankhya _san = null;
public b4a.Wms.funcao _fun = null;
public b4a.Wms.customlistview _clv3 = null;
public anywheresoftware.b4a.objects.HorizontalScrollViewWrapper _hsv = null;
public anywheresoftware.b4a.objects.SpinnerWrapper _spn1 = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btn1 = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edt1 = null;
public anywheresoftware.b4a.objects.collections.List _listaoriginal = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl2 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl3 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl4 = null;
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modsepaitem _modsepaitem = null;
public b4a.Wms.modconferencia _modconferencia = null;
public b4a.Wms.modconfproduto _modconfproduto = null;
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
public static class _meutpconfent{
public boolean IsInitialized;
public String[] NURECEBIMENTO;
public String[] NUCONFERENCIA;
public String[] NUNOTA;
public String[] DTRECEBIMENTO;
public String[] CODENDDOCA;
public String[] DESCREND;
public String[] SITUACAO;
public String[] STATUSCONF;
public String[] DESCR_SITUACAO;
public String[] CODUSU;
public void Initialize() {
IsInitialized = true;
NURECEBIMENTO = new String[(int) (99)];
java.util.Arrays.fill(NURECEBIMENTO,"");
NUCONFERENCIA = new String[(int) (99)];
java.util.Arrays.fill(NUCONFERENCIA,"");
NUNOTA = new String[(int) (99)];
java.util.Arrays.fill(NUNOTA,"");
DTRECEBIMENTO = new String[(int) (99)];
java.util.Arrays.fill(DTRECEBIMENTO,"");
CODENDDOCA = new String[(int) (99)];
java.util.Arrays.fill(CODENDDOCA,"");
DESCREND = new String[(int) (99)];
java.util.Arrays.fill(DESCREND,"");
SITUACAO = new String[(int) (99)];
java.util.Arrays.fill(SITUACAO,"");
STATUSCONF = new String[(int) (99)];
java.util.Arrays.fill(STATUSCONF,"");
DESCR_SITUACAO = new String[(int) (99)];
java.util.Arrays.fill(DESCR_SITUACAO,"");
CODUSU = new String[(int) (99)];
java.util.Arrays.fill(CODUSU,"");
}
@Override
		public String toString() {
			return BA.TypeToString(this, false);
		}}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 40;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 42;BA.debugLine="Activity.LoadLayout(\"actvConfEntrada\")";
mostCurrent._activity.LoadLayout("actvConfEntrada",mostCurrent.activityBA);
 //BA.debugLineNum = 44;BA.debugLine="San.Initialize";
mostCurrent._san._initialize /*String*/ (processBA);
 //BA.debugLineNum = 45;BA.debugLine="Fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 48;BA.debugLine="hsv.Panel.Width = 100%x";
mostCurrent._hsv.getPanel().setWidth(anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 49;BA.debugLine="hsv.Panel.Height = 100%y ' Muito importante defin";
mostCurrent._hsv.getPanel().setHeight(anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 51;BA.debugLine="clv3.Initialize(Me, \"clv3\")";
mostCurrent._clv3._initialize /*String*/ (mostCurrent.activityBA,modconfentrada.getObject(),"clv3");
 //BA.debugLineNum = 52;BA.debugLine="hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%";
mostCurrent._hsv.getPanel().AddView((android.view.View)(mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (0),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (90),mostCurrent.activityBA));
 //BA.debugLineNum = 54;BA.debugLine="spn1.Add(\"Pesquisar\")";
mostCurrent._spn1.Add("Pesquisar");
 //BA.debugLineNum = 57;BA.debugLine="btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal p";
mostCurrent._btn1.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 59;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 //BA.debugLineNum = 61;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 36;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 38;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 32;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 34;BA.debugLine="End Sub";
return "";
}
public static void  _atualizaexpedi() throws Exception{
ResumableSub_atualizaExpedi rsub = new ResumableSub_atualizaExpedi(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaExpedi extends BA.ResumableSub {
public ResumableSub_atualizaExpedi(b4a.Wms.modconfentrada parent) {
this.parent = parent;
}
b4a.Wms.modconfentrada parent;
String _str = "";
String _vsql = "";
boolean _ok = false;
b4a.Wms.httpjob _jexp = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _maxindex = 0;
int _i = 0;
String _statusmessage = "";
int step62;
int limit62;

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
 //BA.debugLineNum = 64;BA.debugLine="clv3.Clear";
parent.mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 65;BA.debugLine="ProgressDialogShow2(\"Carregando dados, aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando dados, aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 66;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 68;BA.debugLine="If Main.codusu = 3  Then";
if (true) break;

case 1:
//if
this.state = 14;
if ((parent.mostCurrent._main._codusu /*String*/ ).equals(BA.NumberToString(3))) { 
this.state = 3;
}else {
this.state = 9;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 69;BA.debugLine="vSql = \"Select NURECEBIMENTO, isnull(NUCONFERENC";
_vsql = "Select NURECEBIMENTO, isnull(NUCONFERENCIA,0) NUCONFERENCIA, REC.NUNOTA, DTRECEBIMENTO, CODENDDOCA, EN1.DESCREND, SITUACAO, STATUSCONF, SIT.DESCR_SITUACAO, REC.CODUSU"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 70;BA.debugLine="vSql = vSql & \"from TGWREC REC\"&Chr(13)";
_vsql = _vsql+"from TGWREC REC"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 71;BA.debugLine="vSql = vSql & \"left join TGWEND EN1 ON EN1.CODEN";
_vsql = _vsql+"left join TGWEND EN1 ON EN1.CODEND = REC.CODENDDOCA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 72;BA.debugLine="vSql = vSql & \"left join VGWRECSITUACAO SIT ON S";
_vsql = _vsql+"left join VGWRECSITUACAO SIT ON SIT.NUNOTA = REC.NUNOTA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 73;BA.debugLine="vSql = vSql & \"where SITUACAO <= 4\"&Chr(13)";
_vsql = _vsql+"where SITUACAO <= 4"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 74;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
if (true) break;

case 4:
//if
this.state = 7;
if ((parent.mostCurrent._edt1.getText().toLowerCase()).equals("") == false) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 75;BA.debugLine="vSql = vSql & \"AND REC.NUNOTA = \"&edt1.Text.ToL";
_vsql = _vsql+"AND REC.NUNOTA = "+parent.mostCurrent._edt1.getText().toLowerCase()+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 7:
//C
this.state = 14;
;
 if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 78;BA.debugLine="vSql = \"Select NURECEBIMENTO, isnull(NUCONFERENC";
_vsql = "Select NURECEBIMENTO, isnull(NUCONFERENCIA,0) NUCONFERENCIA, REC.NUNOTA, DTRECEBIMENTO, CODENDDOCA, EN1.DESCREND, SITUACAO, STATUSCONF, SIT.DESCR_SITUACAO, REC.CODUSU"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 79;BA.debugLine="vSql = vSql & \"from TGWREC REC\"&Chr(13)";
_vsql = _vsql+"from TGWREC REC"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 80;BA.debugLine="vSql = vSql & \"left join TGWEND EN1 ON EN1.CODEN";
_vsql = _vsql+"left join TGWEND EN1 ON EN1.CODEND = REC.CODENDDOCA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 81;BA.debugLine="vSql = vSql & \"left join VGWRECSITUACAO SIT ON S";
_vsql = _vsql+"left join VGWRECSITUACAO SIT ON SIT.NUNOTA = REC.NUNOTA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 82;BA.debugLine="vSql = vSql & \"where SITUACAO <= 4\"&Chr(13)";
_vsql = _vsql+"where SITUACAO <= 4"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 83;BA.debugLine="vSql = vSql & \" and  REC.CODUSU = \"&Main.codusu";
_vsql = _vsql+" and  REC.CODUSU = "+parent.mostCurrent._main._codusu /*String*/ +BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 84;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
if (true) break;

case 10:
//if
this.state = 13;
if ((parent.mostCurrent._edt1.getText().toLowerCase()).equals("") == false) { 
this.state = 12;
}if (true) break;

case 12:
//C
this.state = 13;
 //BA.debugLineNum = 85;BA.debugLine="vSql = vSql & \"AND WMS.NUNOTA = \"&edt1.Text.ToL";
_vsql = _vsql+"AND WMS.NUNOTA = "+parent.mostCurrent._edt1.getText().toLowerCase()+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 13:
//C
this.state = 14;
;
 if (true) break;

case 14:
//C
this.state = 15;
;
 //BA.debugLineNum = 90;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 91;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 92;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 93;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 94;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 95;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 97;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 53;
return;
case 53:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 98;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 99;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 100;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 101;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 104;BA.debugLine="Dim jExp As HttpJob";
_jexp = new b4a.Wms.httpjob();
 //BA.debugLineNum = 105;BA.debugLine="jExp.Initialize(\"\" , Me)";
_jexp._initialize /*String*/ (processBA,"",modconfentrada.getObject());
 //BA.debugLineNum = 106;BA.debugLine="jExp.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jexp._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 107;BA.debugLine="jExp.GetRequest.SetContentType(\"application/json;";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 108;BA.debugLine="jExp.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 109;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jExp)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jexp);
 //BA.debugLineNum = 111;BA.debugLine="Wait For (jExp) JobDone(jExp As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jexp));
this.state = 54;
return;
case 54:
//C
this.state = 19;
_jexp = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 113;BA.debugLine="If jExp.Success Then";
if (true) break;

case 19:
//if
this.state = 52;
if (_jexp._success /*boolean*/ ) { 
this.state = 21;
}else {
this.state = 45;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 114;BA.debugLine="Try";
if (true) break;

case 22:
//try
this.state = 43;
this.catchState = 42;
this.state = 24;
if (true) break;

case 24:
//C
this.state = 25;
this.catchState = 42;
 //BA.debugLineNum = 116;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 117;BA.debugLine="JSON.Initialize(jExp.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jexp._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 119;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 120;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 121;BA.debugLine="Dim Status As String";
parent._status = "";
 //BA.debugLineNum = 122;BA.debugLine="Status = root.Get(\"status\")";
parent._status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 123;BA.debugLine="If Status = 1 Then";
if (true) break;

case 25:
//if
this.state = 40;
if ((parent._status).equals(BA.NumberToString(1))) { 
this.state = 27;
}else {
this.state = 39;
}if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 124;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 125;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 126;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 128;BA.debugLine="listaOriginal.Initialize";
parent.mostCurrent._listaoriginal.Initialize();
 //BA.debugLineNum = 129;BA.debugLine="listaOriginal = rows";
parent.mostCurrent._listaoriginal = _rows;
 //BA.debugLineNum = 131;BA.debugLine="If rows.Size = 0 Then";
if (true) break;

case 28:
//if
this.state = 37;
if (_rows.getSize()==0) { 
this.state = 30;
}else {
this.state = 32;
}if (true) break;

case 30:
//C
this.state = 37;
 //BA.debugLineNum = 132;BA.debugLine="Msgbox(\"Não foi vinculado Pedido a este usuár";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi vinculado Pedido a este usuário!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 if (true) break;

case 32:
//C
this.state = 33;
 //BA.debugLineNum = 137;BA.debugLine="tbSep.Initialize";
parent._tbsep.Initialize();
 //BA.debugLineNum = 138;BA.debugLine="Dim maxIndex As Int = Min(rows.Size - 1, tbSe";
_maxindex = (int) (anywheresoftware.b4a.keywords.Common.Min(_rows.getSize()-1,parent._tbsep.NUNOTA /*String[]*/ .length-1));
 //BA.debugLineNum = 139;BA.debugLine="For i = 0 To maxIndex";
if (true) break;

case 33:
//for
this.state = 36;
step62 = 1;
limit62 = _maxindex;
_i = (int) (0) ;
this.state = 55;
if (true) break;

case 55:
//C
this.state = 36;
if ((step62 > 0 && _i <= limit62) || (step62 < 0 && _i >= limit62)) this.state = 35;
if (true) break;

case 56:
//C
this.state = 55;
_i = ((int)(0 + _i + step62)) ;
if (true) break;

case 35:
//C
this.state = 56;
 //BA.debugLineNum = 140;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 142;BA.debugLine="tbSep.NURECEBIMENTO(i)	= elementData.Get(0)";
parent._tbsep.NURECEBIMENTO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 143;BA.debugLine="tbSep.NUCONFERENCIA(i)	= elementData.Get(1)";
parent._tbsep.NUCONFERENCIA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 144;BA.debugLine="tbSep.NUNOTA(i)  		= elementData.Get(2)";
parent._tbsep.NUNOTA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (2)));
 //BA.debugLineNum = 145;BA.debugLine="tbSep.DTRECEBIMENTO(i)  = elementData.Get(3)";
parent._tbsep.DTRECEBIMENTO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (3)));
 //BA.debugLineNum = 146;BA.debugLine="tbSep.CODENDDOCA(i)  	= elementData.Get(4)";
parent._tbsep.CODENDDOCA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (4)));
 //BA.debugLineNum = 147;BA.debugLine="tbSep.DESCREND(i)    	= elementData.Get(5)";
parent._tbsep.DESCREND /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (5)));
 //BA.debugLineNum = 148;BA.debugLine="tbSep.SITUACAO(i)     	= elementData.Get(6)";
parent._tbsep.SITUACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (6)));
 //BA.debugLineNum = 149;BA.debugLine="tbSep.STATUSCONF(i)		= elementData.Get(7)";
parent._tbsep.STATUSCONF /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (7)));
 //BA.debugLineNum = 150;BA.debugLine="tbSep.DESCR_SITUACAO(i)	= elementData.Get(8)";
parent._tbsep.DESCR_SITUACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (8)));
 //BA.debugLineNum = 151;BA.debugLine="tbSep.CODUSU(i)			= elementData.Get(9)";
parent._tbsep.CODUSU /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (9)));
 //BA.debugLineNum = 153;BA.debugLine="clv3.Add(CreateListItem( _";
parent.mostCurrent._clv3._add /*String*/ (_createlistitem("N. Recebimento: "+BA.ObjectToString(_elementdata.Get((int) (0))),"Status: "+BA.ObjectToString(_elementdata.Get((int) (8))),"Nu. Único: "+BA.ObjectToString(_elementdata.Get((int) (2))),"Endereço: "+BA.ObjectToString(_elementdata.Get((int) (5))),parent.mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_elementdata.Get((int) (0)));
 if (true) break;
if (true) break;

case 36:
//C
this.state = 37;
;
 if (true) break;

case 37:
//C
this.state = 40;
;
 //BA.debugLineNum = 166;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 167;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 39:
//C
this.state = 40;
 //BA.debugLineNum = 170;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 171;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 172;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 173;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 174;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 40:
//C
this.state = 43;
;
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 179;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 180;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 181;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("020512886",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 182;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 43:
//C
this.state = 52;
this.catchState = 0;
;
 if (true) break;

case 45:
//C
this.state = 46;
 //BA.debugLineNum = 185;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 187;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 188;BA.debugLine="If jExp.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 46:
//if
this.state = 51;
if (_jexp._errormessage /*String*/ .contains("timeout")) { 
this.state = 48;
}else {
this.state = 50;
}if (true) break;

case 48:
//C
this.state = 51;
 //BA.debugLineNum = 189;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 50:
//C
this.state = 51;
 //BA.debugLineNum = 191;BA.debugLine="Msgbox(\"Erro na conexão: \" & jExp.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jexp._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 51:
//C
this.state = 52;
;
 //BA.debugLineNum = 193;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 52:
//C
this.state = -1;
;
 //BA.debugLineNum = 197;BA.debugLine="End Sub";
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
public static void  _jobdone(b4a.Wms.httpjob _jexp) throws Exception{
}
public static String  _clv3_itemclick(int _index,Object _value) throws Exception{
String[] _opcao = null;
anywheresoftware.b4a.objects.collections.List _r = null;
com.maximus.id.id _x = null;
int _m = 0;
 //BA.debugLineNum = 250;BA.debugLine="Sub clv3_ItemClick(Index As Int, Value As Object)";
 //BA.debugLineNum = 251;BA.debugLine="If Index < 0 Or Index > tbSep.NUNOTA.Length - 1 T";
if (_index<0 || _index>_tbsep.NUNOTA /*String[]*/ .length-1) { 
if (true) return "";};
 //BA.debugLineNum = 253;BA.debugLine="Status  = tbSep.DESCR_SITUACAO(Index)";
_status = _tbsep.DESCR_SITUACAO /*String[]*/ [_index];
 //BA.debugLineNum = 254;BA.debugLine="GEnd 	= tbSep.DESCREND(Index)";
_gend = _tbsep.DESCREND /*String[]*/ [_index];
 //BA.debugLineNum = 255;BA.debugLine="GNunota = tbSep.NUNOTA(Index)";
_gnunota = (int)(Double.parseDouble(_tbsep.NUNOTA /*String[]*/ [_index]));
 //BA.debugLineNum = 256;BA.debugLine="GNuConf = tbSep.NUCONFERENCIA(Index)";
_gnuconf = (int)(Double.parseDouble(_tbsep.NUCONFERENCIA /*String[]*/ [_index]));
 //BA.debugLineNum = 257;BA.debugLine="GNuRec  = tbSep.NURECEBIMENTO(Index)";
_gnurec = (int)(Double.parseDouble(_tbsep.NURECEBIMENTO /*String[]*/ [_index]));
 //BA.debugLineNum = 263;BA.debugLine="Dim Opcao() As String";
_opcao = new String[(int) (0)];
java.util.Arrays.fill(_opcao,"");
 //BA.debugLineNum = 265;BA.debugLine="Opcao = Array As String(\"Iniciar Conferência\",\"Co";
_opcao = new String[]{"Iniciar Conferência","Conferência","Atualizar Lista"};
 //BA.debugLineNum = 267;BA.debugLine="Dim r As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 268;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 269;BA.debugLine="r.AddAll(Opcao)";
_r.AddAll(anywheresoftware.b4a.keywords.Common.ArrayToList(_opcao));
 //BA.debugLineNum = 271;BA.debugLine="Dim x As id";
_x = new com.maximus.id.id();
 //BA.debugLineNum = 272;BA.debugLine="Dim m As Int";
_m = 0;
 //BA.debugLineNum = 274;BA.debugLine="m = x.InputList1(r,\"SELECIONE UMA OPÇÃO\")";
_m = _x.InputList1(_r,"SELECIONE UMA OPÇÃO",mostCurrent.activityBA);
 //BA.debugLineNum = 277;BA.debugLine="If m = 0 And Status.Trim = \"Aguardando conferênci";
if (_m==0 && (_status.trim()).equals("Aguardando conferência")) { 
 //BA.debugLineNum = 279;BA.debugLine="IniFinConf(1)";
_inifinconf((int) (1));
 };
 //BA.debugLineNum = 282;BA.debugLine="If m = 1 And (Status.Trim = \"Em processo de confe";
if (_m==1 && ((_status.trim()).equals("Em processo de conferência") || (_status.trim()).equals("Conferencia com divergencia"))) { 
 //BA.debugLineNum = 283;BA.debugLine="StartActivity(modConfEntrProduto)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconfentrproduto.getObject()));
 };
 //BA.debugLineNum = 286;BA.debugLine="If m = 2 Then";
if (_m==2) { 
 //BA.debugLineNum = 287;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 };
 //BA.debugLineNum = 291;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createlistitem(String _text,String _text1,String _text2,String _text3,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 199;BA.debugLine="Sub CreateListItem(Text As String,Text1 As String,";
 //BA.debugLineNum = 201;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 202;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 203;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 205;BA.debugLine="lbl.Initialize(\"\")";
mostCurrent._lbl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 206;BA.debugLine="lbl2.Initialize(\"\")";
mostCurrent._lbl2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 207;BA.debugLine="lbl3.Initialize(\"\")";
mostCurrent._lbl3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 208;BA.debugLine="lbl4.Initialize(\"\")";
mostCurrent._lbl4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 210;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
mostCurrent._lbl.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 211;BA.debugLine="lbl.Text = Text";
mostCurrent._lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 212;BA.debugLine="lbl.TextSize = 16";
mostCurrent._lbl.setTextSize((float) (16));
 //BA.debugLineNum = 213;BA.debugLine="lbl.TextColor = Colors.Black";
mostCurrent._lbl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 216;BA.debugLine="lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl2.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 217;BA.debugLine="lbl2.Text = Text1";
mostCurrent._lbl2.setText(BA.ObjectToCharSequence(_text1));
 //BA.debugLineNum = 218;BA.debugLine="lbl2.TextSize = 16";
mostCurrent._lbl2.setTextSize((float) (16));
 //BA.debugLineNum = 219;BA.debugLine="lbl2.TextColor = Colors.Black";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 220;BA.debugLine="If Text1 = \"Aguardando conferencia\" Then";
if ((_text1).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 221;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 223;BA.debugLine="If Text1 = \"Status: Em processo de conferência\" T";
if ((_text1).equals("Status: Em processo de conferência")) { 
 //BA.debugLineNum = 224;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 226;BA.debugLine="If Text1 = \"Conferencia com divergencia\" Then";
if ((_text1).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 227;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 231;BA.debugLine="lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl3.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 232;BA.debugLine="lbl3.Text = Text2";
mostCurrent._lbl3.setText(BA.ObjectToCharSequence(_text2));
 //BA.debugLineNum = 233;BA.debugLine="lbl3.TextSize = 16";
mostCurrent._lbl3.setTextSize((float) (16));
 //BA.debugLineNum = 234;BA.debugLine="lbl3.TextColor = Colors.Black";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 236;BA.debugLine="lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl4.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 237;BA.debugLine="lbl4.Text = Text3";
mostCurrent._lbl4.setText(BA.ObjectToCharSequence(_text3));
 //BA.debugLineNum = 238;BA.debugLine="lbl4.TextSize = 16";
mostCurrent._lbl4.setTextSize((float) (16));
 //BA.debugLineNum = 239;BA.debugLine="lbl4.TextColor = Colors.Black";
mostCurrent._lbl4.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 242;BA.debugLine="p.AddView(lbl, 10dip, -25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 243;BA.debugLine="p.AddView(lbl2, 100dip, 00dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl2.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 244;BA.debugLine="p.AddView(lbl3, 10dip, 25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl3.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 245;BA.debugLine="p.AddView(lbl4, 150dip, 25dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl4.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (150)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 247;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 248;BA.debugLine="End Sub";
return null;
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 16;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 19;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 20;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 22;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 23;BA.debugLine="Private hsv As HorizontalScrollView";
mostCurrent._hsv = new anywheresoftware.b4a.objects.HorizontalScrollViewWrapper();
 //BA.debugLineNum = 24;BA.debugLine="Private spn1 As Spinner";
mostCurrent._spn1 = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 25;BA.debugLine="Private btn1 As Button";
mostCurrent._btn1 = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Private edt1 As EditText";
mostCurrent._edt1 = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Dim listaOriginal As List";
mostCurrent._listaoriginal = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 28;BA.debugLine="Dim lbl,lbl2,lbl3,lbl4 As Label";
mostCurrent._lbl = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl2 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl3 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 30;BA.debugLine="End Sub";
return "";
}
public static void  _inifinconf(int _vnum) throws Exception{
ResumableSub_IniFinConf rsub = new ResumableSub_IniFinConf(null,_vnum);
rsub.resume(processBA, null);
}
public static class ResumableSub_IniFinConf extends BA.ResumableSub {
public ResumableSub_IniFinConf(b4a.Wms.modconfentrada parent,int _vnum) {
this.parent = parent;
this._vnum = _vnum;
}
b4a.Wms.modconfentrada parent;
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
 //BA.debugLineNum = 295;BA.debugLine="ProgressDialogShow2(\"Processando Conferência... A";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Processando Conferência... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 296;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 297;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 298;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 299;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"Re";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Recebimento"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 300;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 302;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 303;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 304;BA.debugLine="Str = Str & \"				<AD_INICONFAPP>\" & vNum & \"</AD_";
_str = _str+"				<AD_INICONFAPP>"+BA.NumberToString(_vnum)+"</AD_INICONFAPP>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 305;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 306;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 307;BA.debugLine="Str = Str & \"				<NURECEBIMENTO>\"& GNuRec	& \"</NU";
_str = _str+"				<NURECEBIMENTO>"+BA.NumberToString(parent._gnurec)+"</NURECEBIMENTO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 308;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 309;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 311;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 312;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 313;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 314;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 317;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 318;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 319;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 320;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 322;BA.debugLine="Dim jIFin As HttpJob";
_jifin = new b4a.Wms.httpjob();
 //BA.debugLineNum = 323;BA.debugLine="jIFin.Initialize(\"jobProPedItem\", Me)";
_jifin._initialize /*String*/ (processBA,"jobProPedItem",modconfentrada.getObject());
 //BA.debugLineNum = 324;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 29;
return;
case 29:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 325;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 326;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 327;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 328;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 330;BA.debugLine="jIFin.PostString(strJob, Str)";
_jifin._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 331;BA.debugLine="jIFin.GetRequest.SetContentType(\"text/xml;charset";
_jifin._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 332;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIFin)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jifin);
 //BA.debugLineNum = 334;BA.debugLine="Wait For (jIFin) JobDone(jIFin As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jifin));
this.state = 30;
return;
case 30:
//C
this.state = 5;
_jifin = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 336;BA.debugLine="If jIFin.Success Then";
if (true) break;

case 5:
//if
this.state = 28;
if (_jifin._success /*boolean*/ ) { 
this.state = 7;
}else {
this.state = 27;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 337;BA.debugLine="Try";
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
 //BA.debugLineNum = 340;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 341;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 343;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 344;BA.debugLine="root = xml.Parse(jIFin.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jifin._getstring /*String*/ ());
 //BA.debugLineNum = 345;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 346;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 347;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 348;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 349;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 350;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 352;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 11:
//if
this.state = 22;
if ((_stat).equals("1")) { 
this.state = 13;
}else {
this.state = 21;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 356;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 357;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 360;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 361;BA.debugLine="Try";
if (true) break;

case 14:
//try
this.state = 19;
this.catchState = 18;
this.state = 16;
if (true) break;

case 16:
//C
this.state = 19;
this.catchState = 18;
 //BA.debugLineNum = 363;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbICC \")";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbICC ");
 //BA.debugLineNum = 364;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 18:
//C
this.state = 19;
this.catchState = 24;
 //BA.debugLineNum = 366;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("020709449",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 367;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Me";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 19:
//C
this.state = 22;
this.catchState = 24;
;
 //BA.debugLineNum = 369;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 371;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 373;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 374;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 375;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessag";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(parent.mostCurrent._fun._decodebase64 /*String*/ (BA.ObjectToString(_resp.Get((Object)("statusMessage"))))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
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
 //BA.debugLineNum = 379;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 380;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 381;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 25:
//C
this.state = 28;
this.catchState = 0;
;
 if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 384;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 385;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 386;BA.debugLine="Msgbox(\"Erro na conexão: \" & jIFin.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jifin._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 28:
//C
this.state = -1;
;
 //BA.debugLineNum = 388;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 391;BA.debugLine="End Sub";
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
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 9;BA.debugLine="Type meuTpConfEnt (NURECEBIMENTO(99) As String, N";
;
 //BA.debugLineNum = 10;BA.debugLine="Dim tbSep As meuTpConfEnt";
_tbsep = new b4a.Wms.modconfentrada._meutpconfent();
 //BA.debugLineNum = 11;BA.debugLine="Dim GNunota,GNuRec,GNuConf As Int";
_gnunota = 0;
_gnurec = 0;
_gnuconf = 0;
 //BA.debugLineNum = 12;BA.debugLine="Dim GEnd,Status As String";
_gend = "";
_status = "";
 //BA.debugLineNum = 14;BA.debugLine="End Sub";
return "";
}
}
