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

public class modseparacao extends Activity implements B4AActivity{
	public static modseparacao mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modseparacao");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modseparacao).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modseparacao");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modseparacao", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modseparacao) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modseparacao) Resume **");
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
		return modseparacao.class;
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
            BA.LogInfo("** Activity (modseparacao) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modseparacao) Pause event (activity is not paused). **");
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
            modseparacao mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modseparacao) Resume **");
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
public static b4a.Wms.modseparacao._meutpsep _tbsep = null;
public static int _gnunota = 0;
public static int _gnusep = 0;
public static int _gnutare = 0;
public static String _gend = "";
public static String _gnuconf = "";
public static String _gsepitem = "";
public static String _status = "";
public static boolean _atualista = false;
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
public b4a.Wms.httputils2service _httputils2service = null;

public static void initializeProcessGlobals() {
             try {
                Class.forName(BA.applicationContext.getPackageName() + ".main").getMethod("initializeProcessGlobals").invoke(null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
}
public static class _meutpsep{
public boolean IsInitialized;
public String[] NUNOTA;
public String[] DESCR_SITUACAO;
public String[] CLIENTEORI;
public String[] NUSEPARACAO;
public String[] NUTAREFA;
public String[] NumeroUnico;
public void Initialize() {
IsInitialized = true;
NUNOTA = new String[(int) (99)];
java.util.Arrays.fill(NUNOTA,"");
DESCR_SITUACAO = new String[(int) (99)];
java.util.Arrays.fill(DESCR_SITUACAO,"");
CLIENTEORI = new String[(int) (99)];
java.util.Arrays.fill(CLIENTEORI,"");
NUSEPARACAO = new String[(int) (99)];
java.util.Arrays.fill(NUSEPARACAO,"");
NUTAREFA = new String[(int) (99)];
java.util.Arrays.fill(NUTAREFA,"");
NumeroUnico = new String[(int) (99)];
java.util.Arrays.fill(NumeroUnico,"");
}
@Override
		public String toString() {
			return BA.TypeToString(this, false);
		}}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 44;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 46;BA.debugLine="Activity.LoadLayout(\"actvSeparacao\")";
mostCurrent._activity.LoadLayout("actvSeparacao",mostCurrent.activityBA);
 //BA.debugLineNum = 48;BA.debugLine="San.Initialize";
mostCurrent._san._initialize /*String*/ (processBA);
 //BA.debugLineNum = 49;BA.debugLine="Fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 52;BA.debugLine="hsv.Panel.Width = 100%x";
mostCurrent._hsv.getPanel().setWidth(anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 53;BA.debugLine="hsv.Panel.Height = 100%y ' Muito importante defin";
mostCurrent._hsv.getPanel().setHeight(anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 55;BA.debugLine="clv3.Initialize(Me, \"clv3\")";
mostCurrent._clv3._initialize /*String*/ (mostCurrent.activityBA,modseparacao.getObject(),"clv3");
 //BA.debugLineNum = 56;BA.debugLine="hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%";
mostCurrent._hsv.getPanel().AddView((android.view.View)(mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (0),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (90),mostCurrent.activityBA));
 //BA.debugLineNum = 58;BA.debugLine="spn1.Add(\"Pesquisar\")";
mostCurrent._spn1.Add("Pesquisar");
 //BA.debugLineNum = 61;BA.debugLine="btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal p";
mostCurrent._btn1.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 63;BA.debugLine="atualizaLista";
_atualizalista();
 //BA.debugLineNum = 65;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 40;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 42;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 36;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 38;BA.debugLine="End Sub";
return "";
}
public static void  _atualizalista() throws Exception{
ResumableSub_atualizaLista rsub = new ResumableSub_atualizaLista(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaLista extends BA.ResumableSub {
public ResumableSub_atualizaLista(b4a.Wms.modseparacao parent) {
this.parent = parent;
}
b4a.Wms.modseparacao parent;
String _str = "";
String _vsql = "";
int _codususql = 0;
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
int step63;
int limit63;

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
 //BA.debugLineNum = 68;BA.debugLine="clv3.Clear";
parent.mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 69;BA.debugLine="ProgressDialogShow2(\"Carregando dados, aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando dados, aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 70;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 72;BA.debugLine="If Main.codusu = 3  Then";
if (true) break;

case 1:
//if
this.state = 24;
if ((parent.mostCurrent._main._codusu /*String*/ ).equals(BA.NumberToString(3))) { 
this.state = 3;
}else {
this.state = 9;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 73;BA.debugLine="vSql = \"Select SEP.NUNOTA, SEP.DES_SITUACAO, par";
_vsql = "Select SEP.NUNOTA, SEP.DES_SITUACAO, par.RAZAOSOCIAL, SEP.NUSEPARACAO, SEP.NUTAREFA, Sep.NumeroUnico "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 74;BA.debugLine="vSql = vSql & \"FROM AD_VAPP_SEP_WMS SEP \"&Chr(13";
_vsql = _vsql+"FROM AD_VAPP_SEP_WMS SEP "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 75;BA.debugLine="vSql = vSql & \"LEFT JOIN TGFPAR PAR ON PAR.CODPA";
_vsql = _vsql+"LEFT JOIN TGFPAR PAR ON PAR.CODPARC = SEP.CodClie "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 76;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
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
 //BA.debugLineNum = 77;BA.debugLine="vSql = vSql & \"WHERE SEP.NUNOTA = \"&edt1.Text.T";
_vsql = _vsql+"WHERE SEP.NUNOTA = "+parent.mostCurrent._edt1.getText().toLowerCase()+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 7:
//C
this.state = 24;
;
 if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 81;BA.debugLine="Dim codUsuSql As Int = 0";
_codususql = (int) (0);
 //BA.debugLineNum = 82;BA.debugLine="If IsNumber(Main.codusu) Then codUsuSql = Main.c";
if (true) break;

case 10:
//if
this.state = 15;
if (anywheresoftware.b4a.keywords.Common.IsNumber(parent.mostCurrent._main._codusu /*String*/ )) { 
this.state = 12;
;}if (true) break;

case 12:
//C
this.state = 15;
_codususql = (int)(Double.parseDouble(parent.mostCurrent._main._codusu /*String*/ ));
if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 83;BA.debugLine="If codUsuSql <= 0 Then";
if (true) break;

case 16:
//if
this.state = 19;
if (_codususql<=0) { 
this.state = 18;
}if (true) break;

case 18:
//C
this.state = 19;
 //BA.debugLineNum = 84;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 85;BA.debugLine="Msgbox(\"Usuário não identificado. Faça login no";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Usuário não identificado. Faça login novamente."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 86;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 19:
//C
this.state = 20;
;
 //BA.debugLineNum = 88;BA.debugLine="vSql = \"Select SEP.NUNOTA, SEP.DES_SITUACAO, par";
_vsql = "Select SEP.NUNOTA, SEP.DES_SITUACAO, par.RAZAOSOCIAL, SEP.NUSEPARACAO, SEP.NUTAREFA, Sep.NumeroUnico "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 89;BA.debugLine="vSql = vSql & \"FROM AD_VAPP_SEP_WMS SEP \"&Chr(13";
_vsql = _vsql+"FROM AD_VAPP_SEP_WMS SEP "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 90;BA.debugLine="vSql = vSql & \"LEFT JOIN TGFPAR PAR ON PAR.CODPA";
_vsql = _vsql+"LEFT JOIN TGFPAR PAR ON PAR.CODPARC = SEP.CodClie "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 91;BA.debugLine="vSql = vSql & \"WHERE SEP.NUTAREFA IN (Select NUT";
_vsql = _vsql+"WHERE SEP.NUTAREFA IN (Select NUTAREFA FROM TGWUXT WHERE CODUSUEXEC = "+BA.NumberToString(_codususql)+" And SITTAREFA = 'A') "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 92;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
if (true) break;

case 20:
//if
this.state = 23;
if ((parent.mostCurrent._edt1.getText().toLowerCase()).equals("") == false) { 
this.state = 22;
}if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 93;BA.debugLine="vSql = vSql & \"AND SEP.NUNOTA = \"&edt1.Text.ToL";
_vsql = _vsql+"AND SEP.NUNOTA = "+parent.mostCurrent._edt1.getText().toLowerCase()+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 23:
//C
this.state = 24;
;
 if (true) break;

case 24:
//C
this.state = 25;
;
 //BA.debugLineNum = 98;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 99;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 100;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 101;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 102;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 103;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 105;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 63;
return;
case 63:
//C
this.state = 25;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 106;BA.debugLine="If ok = False Then";
if (true) break;

case 25:
//if
this.state = 28;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 27;
}if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 107;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 108;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 109;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 28:
//C
this.state = 29;
;
 //BA.debugLineNum = 112;BA.debugLine="Dim jExp As HttpJob";
_jexp = new b4a.Wms.httpjob();
 //BA.debugLineNum = 113;BA.debugLine="jExp.Initialize(\"\" , Me)";
_jexp._initialize /*String*/ (processBA,"",modseparacao.getObject());
 //BA.debugLineNum = 114;BA.debugLine="jExp.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jexp._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 115;BA.debugLine="jExp.GetRequest.SetContentType(\"application/json;";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 116;BA.debugLine="jExp.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 117;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jExp)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jexp);
 //BA.debugLineNum = 119;BA.debugLine="Wait For (jExp) JobDone(jExp As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jexp));
this.state = 64;
return;
case 64:
//C
this.state = 29;
_jexp = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 121;BA.debugLine="If jExp.Success Then";
if (true) break;

case 29:
//if
this.state = 62;
if (_jexp._success /*boolean*/ ) { 
this.state = 31;
}else {
this.state = 55;
}if (true) break;

case 31:
//C
this.state = 32;
 //BA.debugLineNum = 122;BA.debugLine="Try";
if (true) break;

case 32:
//try
this.state = 53;
this.catchState = 52;
this.state = 34;
if (true) break;

case 34:
//C
this.state = 35;
this.catchState = 52;
 //BA.debugLineNum = 124;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 125;BA.debugLine="JSON.Initialize(jExp.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jexp._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 127;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 128;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 129;BA.debugLine="Dim Status As String";
parent._status = "";
 //BA.debugLineNum = 130;BA.debugLine="Status = root.Get(\"status\")";
parent._status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 131;BA.debugLine="If Status = 1 Then";
if (true) break;

case 35:
//if
this.state = 50;
if ((parent._status).equals(BA.NumberToString(1))) { 
this.state = 37;
}else {
this.state = 49;
}if (true) break;

case 37:
//C
this.state = 38;
 //BA.debugLineNum = 132;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 133;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 134;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 139;BA.debugLine="If rows.Size = 0 Then";
if (true) break;

case 38:
//if
this.state = 47;
if (_rows.getSize()==0) { 
this.state = 40;
}else {
this.state = 42;
}if (true) break;

case 40:
//C
this.state = 47;
 //BA.debugLineNum = 140;BA.debugLine="Msgbox(\"Não foi vinculado Pedido a este usuár";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi vinculado Pedido a este usuário!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 if (true) break;

case 42:
//C
this.state = 43;
 //BA.debugLineNum = 145;BA.debugLine="tbSep.Initialize";
parent._tbsep.Initialize();
 //BA.debugLineNum = 146;BA.debugLine="Dim maxIndex As Int = Min(rows.Size - 1, tbSe";
_maxindex = (int) (anywheresoftware.b4a.keywords.Common.Min(_rows.getSize()-1,parent._tbsep.NUNOTA /*String[]*/ .length-1));
 //BA.debugLineNum = 147;BA.debugLine="For i = 0 To maxIndex";
if (true) break;

case 43:
//for
this.state = 46;
step63 = 1;
limit63 = _maxindex;
_i = (int) (0) ;
this.state = 65;
if (true) break;

case 65:
//C
this.state = 46;
if ((step63 > 0 && _i <= limit63) || (step63 < 0 && _i >= limit63)) this.state = 45;
if (true) break;

case 66:
//C
this.state = 65;
_i = ((int)(0 + _i + step63)) ;
if (true) break;

case 45:
//C
this.state = 66;
 //BA.debugLineNum = 148;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 150;BA.debugLine="tbSep.NUNOTA(i)  		= elementData.Get(0)";
parent._tbsep.NUNOTA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 151;BA.debugLine="tbSep.DESCR_SITUACAO(i) = elementData.Get(1)";
parent._tbsep.DESCR_SITUACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 152;BA.debugLine="tbSep.CLIENTEORI(i)  	= elementData.Get(2)";
parent._tbsep.CLIENTEORI /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (2)));
 //BA.debugLineNum = 153;BA.debugLine="tbSep.NUSEPARACAO(i)	= elementData.Get(3)";
parent._tbsep.NUSEPARACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (3)));
 //BA.debugLineNum = 154;BA.debugLine="tbSep.NUTAREFA(i)	    = elementData.Get(4)";
parent._tbsep.NUTAREFA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (4)));
 //BA.debugLineNum = 155;BA.debugLine="tbSep.NumeroUnico(i)    = elementData.Get(5)";
parent._tbsep.NumeroUnico /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (5)));
 //BA.debugLineNum = 157;BA.debugLine="clv3.Add(CreateListItem( _";
parent.mostCurrent._clv3._add /*String*/ (_createlistitem("Cliente: "+BA.ObjectToString(_elementdata.Get((int) (2))),"Status: "+BA.ObjectToString(_elementdata.Get((int) (1))),"Pedido CD: "+BA.ObjectToString(_elementdata.Get((int) (0))),"   Pedico Cliente: "+BA.ObjectToString(_elementdata.Get((int) (5))),parent.mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_elementdata.Get((int) (0)));
 if (true) break;
if (true) break;

case 46:
//C
this.state = 47;
;
 if (true) break;

case 47:
//C
this.state = 50;
;
 //BA.debugLineNum = 170;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 171;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 49:
//C
this.state = 50;
 //BA.debugLineNum = 174;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 175;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 176;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 177;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 178;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 50:
//C
this.state = 53;
;
 if (true) break;

case 52:
//C
this.state = 53;
this.catchState = 0;
 //BA.debugLineNum = 183;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 184;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 185;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("024707190",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 186;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 53:
//C
this.state = 62;
this.catchState = 0;
;
 if (true) break;

case 55:
//C
this.state = 56;
 //BA.debugLineNum = 189;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 191;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 192;BA.debugLine="If jExp.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 56:
//if
this.state = 61;
if (_jexp._errormessage /*String*/ .contains("timeout")) { 
this.state = 58;
}else {
this.state = 60;
}if (true) break;

case 58:
//C
this.state = 61;
 //BA.debugLineNum = 193;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 60:
//C
this.state = 61;
 //BA.debugLineNum = 195;BA.debugLine="Msgbox(\"Erro na conexão: \" & jExp.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jexp._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 61:
//C
this.state = 62;
;
 //BA.debugLineNum = 197;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 62:
//C
this.state = -1;
;
 //BA.debugLineNum = 201;BA.debugLine="End Sub";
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
 //BA.debugLineNum = 254;BA.debugLine="Sub clv3_ItemClick(Index As Int, Value As Object)";
 //BA.debugLineNum = 255;BA.debugLine="If Index < 0 Or Index > tbSep.NUNOTA.Length - 1 T";
if (_index<0 || _index>_tbsep.NUNOTA /*String[]*/ .length-1) { 
if (true) return "";};
 //BA.debugLineNum = 256;BA.debugLine="Status  = tbSep.DESCR_SITUACAO(Index)";
_status = _tbsep.DESCR_SITUACAO /*String[]*/ [_index];
 //BA.debugLineNum = 257;BA.debugLine="GNunota = tbSep.NUNOTA(Index)";
_gnunota = (int)(Double.parseDouble(_tbsep.NUNOTA /*String[]*/ [_index]));
 //BA.debugLineNum = 258;BA.debugLine="GNuSep  = tbSep.NUSEPARACAO(Index)";
_gnusep = (int)(Double.parseDouble(_tbsep.NUSEPARACAO /*String[]*/ [_index]));
 //BA.debugLineNum = 259;BA.debugLine="GNuTare = tbSep.NUTAREFA(Index)";
_gnutare = (int)(Double.parseDouble(_tbsep.NUTAREFA /*String[]*/ [_index]));
 //BA.debugLineNum = 260;BA.debugLine="GSepItem = \"\"";
_gsepitem = "";
 //BA.debugLineNum = 262;BA.debugLine="Dim Opcao() As String";
_opcao = new String[(int) (0)];
java.util.Arrays.fill(_opcao,"");
 //BA.debugLineNum = 264;BA.debugLine="Opcao = Array As String(\"Separação\",\"Atualizar Li";
_opcao = new String[]{"Separação","Atualizar Lista","Separação por Itens"};
 //BA.debugLineNum = 266;BA.debugLine="Dim r As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 267;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 268;BA.debugLine="r.AddAll(Opcao)";
_r.AddAll(anywheresoftware.b4a.keywords.Common.ArrayToList(_opcao));
 //BA.debugLineNum = 270;BA.debugLine="Dim x As id";
_x = new com.maximus.id.id();
 //BA.debugLineNum = 271;BA.debugLine="Dim m As Int";
_m = 0;
 //BA.debugLineNum = 273;BA.debugLine="m = x.InputList1(r,\"SELECIONE UMA OPÇÃO\")";
_m = _x.InputList1(_r,"SELECIONE UMA OPÇÃO",mostCurrent.activityBA);
 //BA.debugLineNum = 281;BA.debugLine="If m = 0 And Status.Trim = \"Enviado para separaca";
if (_m==0 && (_status.trim()).equals("Enviado para separacao")) { 
 //BA.debugLineNum = 282;BA.debugLine="GSepItem = 0";
_gsepitem = BA.NumberToString(0);
 //BA.debugLineNum = 283;BA.debugLine="StartActivity(modSepaItem)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modsepaitem.getObject()));
 };
 //BA.debugLineNum = 286;BA.debugLine="If m = 1 Then";
if (_m==1) { 
 //BA.debugLineNum = 287;BA.debugLine="atualizaLista";
_atualizalista();
 };
 //BA.debugLineNum = 290;BA.debugLine="If m = 2 Then";
if (_m==2) { 
 //BA.debugLineNum = 291;BA.debugLine="GSepItem = 1";
_gsepitem = BA.NumberToString(1);
 //BA.debugLineNum = 292;BA.debugLine="StartActivity(modSepaItem)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modsepaitem.getObject()));
 };
 //BA.debugLineNum = 295;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createlistitem(String _text,String _text1,String _text2,String _text3,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 203;BA.debugLine="Sub CreateListItem(Text As String,Text1 As String,";
 //BA.debugLineNum = 205;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 206;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 207;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 209;BA.debugLine="lbl.Initialize(\"\")";
mostCurrent._lbl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 210;BA.debugLine="lbl2.Initialize(\"\")";
mostCurrent._lbl2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 211;BA.debugLine="lbl3.Initialize(\"\")";
mostCurrent._lbl3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 212;BA.debugLine="lbl4.Initialize(\"\")";
mostCurrent._lbl4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 214;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
mostCurrent._lbl.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 215;BA.debugLine="lbl.Text = Text";
mostCurrent._lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 216;BA.debugLine="lbl.TextSize = 14";
mostCurrent._lbl.setTextSize((float) (14));
 //BA.debugLineNum = 217;BA.debugLine="lbl.TextColor = Colors.Black";
mostCurrent._lbl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 220;BA.debugLine="lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl2.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 221;BA.debugLine="lbl2.Text = Text1";
mostCurrent._lbl2.setText(BA.ObjectToCharSequence(_text1));
 //BA.debugLineNum = 222;BA.debugLine="lbl2.TextSize = 14";
mostCurrent._lbl2.setTextSize((float) (14));
 //BA.debugLineNum = 223;BA.debugLine="lbl2.TextColor = Colors.Black";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 224;BA.debugLine="If Text1 = \"Aguardando conferencia\" Then";
if ((_text1).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 225;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 227;BA.debugLine="If Text1 = \"Em processo de conferencia\" Then";
if ((_text1).equals("Em processo de conferencia")) { 
 //BA.debugLineNum = 228;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 230;BA.debugLine="If Text1 = \"Conferencia com divergencia\" Then";
if ((_text1).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 231;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 235;BA.debugLine="lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl3.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 236;BA.debugLine="lbl3.Text = Text2";
mostCurrent._lbl3.setText(BA.ObjectToCharSequence(_text2));
 //BA.debugLineNum = 237;BA.debugLine="lbl3.TextSize = 14";
mostCurrent._lbl3.setTextSize((float) (14));
 //BA.debugLineNum = 238;BA.debugLine="lbl3.TextColor = Colors.Black";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 240;BA.debugLine="lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl4.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 241;BA.debugLine="lbl4.Text = Text3";
mostCurrent._lbl4.setText(BA.ObjectToCharSequence(_text3));
 //BA.debugLineNum = 242;BA.debugLine="lbl4.TextSize = 14";
mostCurrent._lbl4.setTextSize((float) (14));
 //BA.debugLineNum = 243;BA.debugLine="lbl4.TextColor = Colors.Black";
mostCurrent._lbl4.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 246;BA.debugLine="p.AddView(lbl, 10dip, -25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 247;BA.debugLine="p.AddView(lbl2, 100dip, 00dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl2.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 248;BA.debugLine="p.AddView(lbl3, 10dip, 25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl3.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 249;BA.debugLine="p.AddView(lbl4, 150dip, 25dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl4.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (150)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 251;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 252;BA.debugLine="End Sub";
return null;
}
public static String  _enviarcheck() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _cur = null;
 //BA.debugLineNum = 297;BA.debugLine="Sub EnviarCheck";
 //BA.debugLineNum = 299;BA.debugLine="Dim cur As Cursor";
_cur = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 300;BA.debugLine="cur = Main.SQL1.ExecQuery(\"SELECT NUTAREFA, CODPR";
_cur = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,ORDEM FROM tbITT where NUTAREFA = "+BA.NumberToString(_gnutare)+" and QTD_SEP=0 ")));
 //BA.debugLineNum = 301;BA.debugLine="cur.Position = 0";
_cur.setPosition((int) (0));
 //BA.debugLineNum = 302;BA.debugLine="If cur.RowCount > 0 Then";
if (_cur.getRowCount()>0) { 
 //BA.debugLineNum = 303;BA.debugLine="Msgbox(\"Tem produto pendente de separar!!! \"&cur";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Tem produto pendente de separar!!! "+_cur.GetString("CODPROD")+" "+_cur.GetString("PRODUTO")),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 //BA.debugLineNum = 304;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 306;BA.debugLine="cur.Close";
_cur.Close();
 //BA.debugLineNum = 309;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 21;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 24;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 25;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 27;BA.debugLine="Private hsv As HorizontalScrollView";
mostCurrent._hsv = new anywheresoftware.b4a.objects.HorizontalScrollViewWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 29;BA.debugLine="Private spn1 As Spinner";
mostCurrent._spn1 = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 30;BA.debugLine="Private btn1 As Button";
mostCurrent._btn1 = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Dim lbl,lbl2,lbl3,lbl4 As Label";
mostCurrent._lbl = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl2 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl3 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 32;BA.debugLine="Private edt1 As EditText";
mostCurrent._edt1 = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 34;BA.debugLine="End Sub";
return "";
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 10;BA.debugLine="Type meuTpSep (NUNOTA(99) As String, DESCR_SITUAC";
;
 //BA.debugLineNum = 11;BA.debugLine="Dim tbSep As meuTpSep";
_tbsep = new b4a.Wms.modseparacao._meutpsep();
 //BA.debugLineNum = 12;BA.debugLine="Dim GNunota,GNuSep,GNuTare As Int";
_gnunota = 0;
_gnusep = 0;
_gnutare = 0;
 //BA.debugLineNum = 13;BA.debugLine="Dim GEnd As String";
_gend = "";
 //BA.debugLineNum = 14;BA.debugLine="Dim GNuconf,GSepItem As String";
_gnuconf = "";
_gsepitem = "";
 //BA.debugLineNum = 15;BA.debugLine="Dim Status As String";
_status = "";
 //BA.debugLineNum = 17;BA.debugLine="Dim atuaLista As Boolean = False";
_atualista = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 19;BA.debugLine="End Sub";
return "";
}
}
