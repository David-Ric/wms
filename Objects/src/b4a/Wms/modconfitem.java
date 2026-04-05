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

public class modconfitem extends Activity implements B4AActivity{
	public static modconfitem mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modconfitem");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modconfitem).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modconfitem");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modconfitem", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modconfitem) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modconfitem) Resume **");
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
		return modconfitem.class;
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
            BA.LogInfo("** Activity (modconfitem) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modconfitem) Pause event (activity is not paused). **");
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
            modconfitem mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modconfitem) Resume **");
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
public static b4a.Wms.modconfitem._meutypeconf _tbconf = null;
public b4a.Wms.customlistview _clv3 = null;
public b4a.Wms.sankhya _san = null;
public anywheresoftware.b4a.objects.HorizontalScrollViewWrapper _hsv = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edt1 = null;
public anywheresoftware.b4a.objects.SpinnerWrapper _spn1 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl2 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl3 = null;
public anywheresoftware.b4a.objects.collections.List _listaoriginal = null;
public anywheresoftware.b4a.objects.PanelWrapper _painel1 = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncanc = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnsalvar = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblcodproduto = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblproduto = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtqtd = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtprod = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtlote = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btn1 = null;
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modsepaitem _modsepaitem = null;
public b4a.Wms.modconferencia _modconferencia = null;
public b4a.Wms.modconfproduto _modconfproduto = null;
public b4a.Wms.modconfentrada _modconfentrada = null;
public b4a.Wms.modconfentrproduto _modconfentrproduto = null;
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
public static class _meutypeconf{
public boolean IsInitialized;
public String[] CODEMP;
public String[] NUNOTA;
public String[] CODPROD;
public String[] DESCR;
public String[] CONTROLE;
public String[] DEST;
public String[] NUCONFERENCIA;
public int[] QTDDEST;
public String[] STATCONF;
public void Initialize() {
IsInitialized = true;
CODEMP = new String[(int) (999)];
java.util.Arrays.fill(CODEMP,"");
NUNOTA = new String[(int) (999)];
java.util.Arrays.fill(NUNOTA,"");
CODPROD = new String[(int) (999)];
java.util.Arrays.fill(CODPROD,"");
DESCR = new String[(int) (999)];
java.util.Arrays.fill(DESCR,"");
CONTROLE = new String[(int) (999)];
java.util.Arrays.fill(CONTROLE,"");
DEST = new String[(int) (999)];
java.util.Arrays.fill(DEST,"");
NUCONFERENCIA = new String[(int) (999)];
java.util.Arrays.fill(NUCONFERENCIA,"");
QTDDEST = new int[(int) (999)];
;
STATCONF = new String[(int) (999)];
java.util.Arrays.fill(STATCONF,"");
}
@Override
		public String toString() {
			return BA.TypeToString(this, false);
		}}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 42;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 44;BA.debugLine="Activity.LoadLayout(\"actvexpeitem\")";
mostCurrent._activity.LoadLayout("actvexpeitem",mostCurrent.activityBA);
 //BA.debugLineNum = 46;BA.debugLine="San.Initialize";
mostCurrent._san._initialize /*String*/ (processBA);
 //BA.debugLineNum = 48;BA.debugLine="hsv.Panel.Width = 100%x";
mostCurrent._hsv.getPanel().setWidth(anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 49;BA.debugLine="hsv.Panel.Height = 100%y ' Muito importante defin";
mostCurrent._hsv.getPanel().setHeight(anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 51;BA.debugLine="clv3.Initialize(Me, \"clv3\")";
mostCurrent._clv3._initialize /*String*/ (mostCurrent.activityBA,modconfitem.getObject(),"clv3");
 //BA.debugLineNum = 52;BA.debugLine="hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%";
mostCurrent._hsv.getPanel().AddView((android.view.View)(mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (0),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (90),mostCurrent.activityBA));
 //BA.debugLineNum = 54;BA.debugLine="spn1.Add(\"Pesquisar\")";
mostCurrent._spn1.Add("Pesquisar");
 //BA.debugLineNum = 56;BA.debugLine="ConfiguraEditTextModerno(edtProd)";
_configuraedittextmoderno(mostCurrent._edtprod);
 //BA.debugLineNum = 57;BA.debugLine="ConfiguraEditTextModerno(edtQtd)";
_configuraedittextmoderno(mostCurrent._edtqtd);
 //BA.debugLineNum = 58;BA.debugLine="ConfiguraEditTextModerno(edtLote)";
_configuraedittextmoderno(mostCurrent._edtlote);
 //BA.debugLineNum = 60;BA.debugLine="btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal p";
mostCurrent._btn1.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 61;BA.debugLine="btnCanc.Color = Colors.RGB(42, 83, 161) ' Cor tea";
mostCurrent._btncanc.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 62;BA.debugLine="btnSalvar.Color = Colors.RGB(42, 83, 161) ' Cor t";
mostCurrent._btnsalvar.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 65;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 //BA.debugLineNum = 66;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 289;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 291;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 272;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 274;BA.debugLine="End Sub";
return "";
}
public static void  _atualizaexpedi() throws Exception{
ResumableSub_atualizaExpedi rsub = new ResumableSub_atualizaExpedi(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaExpedi extends BA.ResumableSub {
public ResumableSub_atualizaExpedi(b4a.Wms.modconfitem parent) {
this.parent = parent;
}
b4a.Wms.modconfitem parent;
String _str = "";
String _vsql = "";
boolean _ok = false;
b4a.Wms.httpjob _jaexp = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
int _i = 0;
String _statusmessage = "";
int step44;
int limit44;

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
 //BA.debugLineNum = 70;BA.debugLine="ProgressDialogShow2(\"Carregando dados, aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando dados, aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 71;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 73;BA.debugLine="vSql = \"Select CODEMP, NUNOTA, CODPROD, DESCRPROD";
_vsql = "Select CODEMP, NUNOTA, CODPROD, DESCRPROD, CONTROLE, DEST, NUCONFERENCIA,QTDDEST,STATCONF "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 74;BA.debugLine="vSql = vSql & \"FROM AD_EXPEDIWMS \"&Chr(13)";
_vsql = _vsql+"FROM AD_EXPEDIWMS "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 75;BA.debugLine="vSql = vSql & \"WHERE DESCR_SITUACAO <> 'Concluido";
_vsql = _vsql+"WHERE DESCR_SITUACAO <> 'Concluido'  "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 76;BA.debugLine="vSql = vSql & \"And NUNOTA = \"&modConferencia.GNun";
_vsql = _vsql+"And NUNOTA = "+BA.NumberToString(parent.mostCurrent._modconferencia._gnunota /*int*/ )+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 77;BA.debugLine="vSql = vSql & \"GROUP BY CODEMP, NUNOTA, CODPROD,";
_vsql = _vsql+"GROUP BY CODEMP, NUNOTA, CODPROD, DESCRPROD, CONTROLE, DEST, NUCONFERENCIA,QTDDEST,STATCONF"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 78;BA.debugLine="vSql = vSql & \"order by STATCONF desc,CODPROD \"&C";
_vsql = _vsql+"order by STATCONF desc,CODPROD "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 80;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 81;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 82;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 83;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 84;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 85;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 87;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 88;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 89;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 90;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 91;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 94;BA.debugLine="Dim jAExp As HttpJob";
_jaexp = new b4a.Wms.httpjob();
 //BA.debugLineNum = 95;BA.debugLine="jAExp.Initialize(\"\" , Me)";
_jaexp._initialize /*String*/ (processBA,"",modconfitem.getObject());
 //BA.debugLineNum = 96;BA.debugLine="jAExp.PostString(Main.gSankhya.ServiceUrl(\"DbExpl";
_jaexp._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 97;BA.debugLine="jAExp.GetRequest.SetContentType(\"application/json";
_jaexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 98;BA.debugLine="jAExp.GetRequest.SetHeader(\"Content-Type\", \"appli";
_jaexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 99;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jAExp)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jaexp);
 //BA.debugLineNum = 101;BA.debugLine="Wait For (jAExp) JobDone(jAExp As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jaexp));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jaexp = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 103;BA.debugLine="If jAExp.Success Then";
if (true) break;

case 5:
//if
this.state = 26;
if (_jaexp._success /*boolean*/ ) { 
this.state = 7;
}else {
this.state = 25;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 104;BA.debugLine="Try";
if (true) break;

case 8:
//try
this.state = 23;
this.catchState = 22;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 11;
this.catchState = 22;
 //BA.debugLineNum = 106;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 107;BA.debugLine="JSON.Initialize(jAExp.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jaexp._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 109;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 110;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 111;BA.debugLine="Dim status As String";
_status = "";
 //BA.debugLineNum = 112;BA.debugLine="status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 113;BA.debugLine="If status = 1 Then";
if (true) break;

case 11:
//if
this.state = 20;
if ((_status).equals(BA.NumberToString(1))) { 
this.state = 13;
}else {
this.state = 19;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 114;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 115;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 116;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 118;BA.debugLine="listaOriginal.Initialize";
parent.mostCurrent._listaoriginal.Initialize();
 //BA.debugLineNum = 119;BA.debugLine="listaOriginal = rows";
parent.mostCurrent._listaoriginal = _rows;
 //BA.debugLineNum = 120;BA.debugLine="PreencherCLV(rows)";
_preencherclv(_rows);
 //BA.debugLineNum = 123;BA.debugLine="tbConf.Initialize";
parent._tbconf.Initialize();
 //BA.debugLineNum = 124;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 17;
step44 = 1;
limit44 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 17;
if ((step44 > 0 && _i <= limit44) || (step44 < 0 && _i >= limit44)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step44)) ;
if (true) break;

case 16:
//C
this.state = 30;
 //BA.debugLineNum = 125;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 127;BA.debugLine="tbConf.CODEMP(i)  		= elementData.Get(0)";
parent._tbconf.CODEMP /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 128;BA.debugLine="tbConf.NUNOTA(i)  		= elementData.Get(1)";
parent._tbconf.NUNOTA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 129;BA.debugLine="tbConf.CODPROD(i)  		= elementData.Get(2)";
parent._tbconf.CODPROD /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (2)));
 //BA.debugLineNum = 130;BA.debugLine="tbConf.DESCR(i) 		= elementData.Get(3)";
parent._tbconf.DESCR /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (3)));
 //BA.debugLineNum = 131;BA.debugLine="tbConf.CONTROLE(i)  	= elementData.Get(4)";
parent._tbconf.CONTROLE /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (4)));
 //BA.debugLineNum = 132;BA.debugLine="tbConf.DEST(i)  		= elementData.Get(5)";
parent._tbconf.DEST /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (5)));
 //BA.debugLineNum = 133;BA.debugLine="tbConf.NUCONFERENCIA(i) = elementData.Get(6)";
parent._tbconf.NUCONFERENCIA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (6)));
 //BA.debugLineNum = 134;BA.debugLine="tbConf.QTDDEST(i) 		= elementData.Get(7)";
parent._tbconf.QTDDEST /*int[]*/ [_i] = (int)(BA.ObjectToNumber(_elementdata.Get((int) (7))));
 //BA.debugLineNum = 135;BA.debugLine="tbConf.STATCONF(i) 		= elementData.Get(8)";
parent._tbconf.STATCONF /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (8)));
 if (true) break;
if (true) break;

case 17:
//C
this.state = 20;
;
 //BA.debugLineNum = 139;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 140;BA.debugLine="jAExp.Release";
_jaexp._release /*String*/ ();
 if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 142;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 143;BA.debugLine="jAExp.Release";
_jaexp._release /*String*/ ();
 //BA.debugLineNum = 144;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 145;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 146;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 20:
//C
this.state = 23;
;
 if (true) break;

case 22:
//C
this.state = 23;
this.catchState = 0;
 //BA.debugLineNum = 151;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 152;BA.debugLine="jAExp.Release";
_jaexp._release /*String*/ ();
 //BA.debugLineNum = 153;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("022675541",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 154;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
this.catchState = 0;
;
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 157;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 158;BA.debugLine="jAExp.Release";
_jaexp._release /*String*/ ();
 //BA.debugLineNum = 159;BA.debugLine="Msgbox(\"Erro na conexão: \" & jAExp.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jaexp._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 161;BA.debugLine="jAExp.Release";
_jaexp._release /*String*/ ();
 //BA.debugLineNum = 163;BA.debugLine="End Sub";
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
public static void  _jobdone(b4a.Wms.httpjob _jaexp) throws Exception{
}
public static String  _btn1_click() throws Exception{
String _termo = "";
anywheresoftware.b4a.objects.collections.List _listafiltrada = null;
anywheresoftware.b4a.objects.collections.List _item = null;
String _produto = "";
String _codigo = "";
 //BA.debugLineNum = 293;BA.debugLine="Sub btn1_Click";
 //BA.debugLineNum = 294;BA.debugLine="Dim termo As String = edt1.Text.ToLowerCase";
_termo = mostCurrent._edt1.getText().toLowerCase();
 //BA.debugLineNum = 295;BA.debugLine="Dim listaFiltrada As List";
_listafiltrada = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 296;BA.debugLine="listaFiltrada.Initialize";
_listafiltrada.Initialize();
 //BA.debugLineNum = 298;BA.debugLine="For Each item As List In listaOriginal";
_item = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group4 = mostCurrent._listaoriginal;
final int groupLen4 = group4.getSize()
;int index4 = 0;
;
for (; index4 < groupLen4;index4++){
_item = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group4.Get(index4)));
 //BA.debugLineNum = 299;BA.debugLine="Dim produto As String = item.Get(3)";
_produto = BA.ObjectToString(_item.Get((int) (3)));
 //BA.debugLineNum = 300;BA.debugLine="Dim codigo As String = item.Get(2)";
_codigo = BA.ObjectToString(_item.Get((int) (2)));
 //BA.debugLineNum = 302;BA.debugLine="If produto.ToLowerCase.Contains(termo) Or _";
if (_produto.toLowerCase().contains(_termo) || _codigo.toLowerCase().contains(_termo)) { 
 //BA.debugLineNum = 304;BA.debugLine="listaFiltrada.Add(item)";
_listafiltrada.Add((Object)(_item.getObject()));
 };
 }
};
 //BA.debugLineNum = 308;BA.debugLine="PreencherCLV(listaFiltrada)";
_preencherclv(_listafiltrada);
 //BA.debugLineNum = 309;BA.debugLine="End Sub";
return "";
}
public static String  _btncanc_click() throws Exception{
 //BA.debugLineNum = 311;BA.debugLine="Sub btnCanc_Click";
 //BA.debugLineNum = 312;BA.debugLine="Painel1.Visible = False";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 313;BA.debugLine="btn1.Visible = True";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 314;BA.debugLine="End Sub";
return "";
}
public static String  _btnsalvar_click() throws Exception{
 //BA.debugLineNum = 316;BA.debugLine="Sub btnSalvar_Click";
 //BA.debugLineNum = 317;BA.debugLine="Painel1.Visible = False";
mostCurrent._painel1.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 318;BA.debugLine="btn1.Visible = True";
mostCurrent._btn1.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 323;BA.debugLine="End Sub";
return "";
}
public static String  _clv3_itemclick(int _index,Object _value) throws Exception{
String[] _opcao = null;
anywheresoftware.b4a.objects.collections.List _r = null;
com.maximus.id.id _x = null;
int _m = 0;
 //BA.debugLineNum = 229;BA.debugLine="Sub clv3_ItemClick(Index As Int, Value As Object)";
 //BA.debugLineNum = 230;BA.debugLine="lblCodProduto.Text = tbConf.CODPROD(Index)";
mostCurrent._lblcodproduto.setText(BA.ObjectToCharSequence(_tbconf.CODPROD /*String[]*/ [_index]));
 //BA.debugLineNum = 231;BA.debugLine="lblProduto.Text = tbConf.DESCR(Index)";
mostCurrent._lblproduto.setText(BA.ObjectToCharSequence(_tbconf.DESCR /*String[]*/ [_index]));
 //BA.debugLineNum = 234;BA.debugLine="Dim Opcao() As String";
_opcao = new String[(int) (0)];
java.util.Arrays.fill(_opcao,"");
 //BA.debugLineNum = 236;BA.debugLine="Opcao = Array As String(\"Informar Conferência\")";
_opcao = new String[]{"Informar Conferência"};
 //BA.debugLineNum = 238;BA.debugLine="Dim r As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 239;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 240;BA.debugLine="r.AddAll(Opcao)";
_r.AddAll(anywheresoftware.b4a.keywords.Common.ArrayToList(_opcao));
 //BA.debugLineNum = 242;BA.debugLine="Dim x As id";
_x = new com.maximus.id.id();
 //BA.debugLineNum = 243;BA.debugLine="Dim m As Int";
_m = 0;
 //BA.debugLineNum = 245;BA.debugLine="m = x.InputList1(r,\"SELECIONE UMA OPÇÃO\")";
_m = _x.InputList1(_r,"SELECIONE UMA OPÇÃO",mostCurrent.activityBA);
 //BA.debugLineNum = 248;BA.debugLine="If m = 0 Then";
if (_m==0) { 
 //BA.debugLineNum = 249;BA.debugLine="StartActivity(modConfProduto)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconfproduto.getObject()));
 };
 //BA.debugLineNum = 270;BA.debugLine="End Sub";
return "";
}
public static String  _configuraedittextmoderno(anywheresoftware.b4a.objects.EditTextWrapper _et) throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
 //BA.debugLineNum = 276;BA.debugLine="Sub ConfiguraEditTextModerno(et As EditText)";
 //BA.debugLineNum = 278;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 279;BA.debugLine="cd.Initialize2(Colors.White, 2dip,3dip, Colors.RG";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (3)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 280;BA.debugLine="et.Background = cd";
_et.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 283;BA.debugLine="et.TextColor = Colors.Black";
_et.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 284;BA.debugLine="et.HintColor = Colors.RGB(160, 160, 160) ' cinza";
_et.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 285;BA.debugLine="et.TextSize = 16";
_et.setTextSize((float) (16));
 //BA.debugLineNum = 287;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createlistitem(String _text,String _text1,String _text2,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 180;BA.debugLine="Sub CreateListItem(Text As String,Text1 As String,";
 //BA.debugLineNum = 182;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 183;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 184;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 186;BA.debugLine="lbl.Initialize(\"\")";
mostCurrent._lbl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 187;BA.debugLine="lbl2.Initialize(\"\")";
mostCurrent._lbl2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 188;BA.debugLine="lbl3.Initialize(\"\")";
mostCurrent._lbl3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 190;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
mostCurrent._lbl.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 191;BA.debugLine="lbl.Text = Text";
mostCurrent._lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 192;BA.debugLine="lbl.TextSize = 14";
mostCurrent._lbl.setTextSize((float) (14));
 //BA.debugLineNum = 193;BA.debugLine="lbl.TextColor = Colors.Black";
mostCurrent._lbl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 196;BA.debugLine="lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl2.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 197;BA.debugLine="lbl2.Text = Text1";
mostCurrent._lbl2.setText(BA.ObjectToCharSequence(_text1));
 //BA.debugLineNum = 198;BA.debugLine="lbl2.TextSize = 12";
mostCurrent._lbl2.setTextSize((float) (12));
 //BA.debugLineNum = 199;BA.debugLine="lbl2.TextColor = Colors.Black";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 201;BA.debugLine="If Text1 = \"Aguardando conferencia\" Then";
if ((_text1).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 202;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 204;BA.debugLine="If Text1 = \"Conferencia validada\" Then";
if ((_text1).equals("Conferencia validada")) { 
 //BA.debugLineNum = 205;BA.debugLine="lbl2.TextColor = Colors.Green";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Green);
 };
 //BA.debugLineNum = 209;BA.debugLine="lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl3.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 210;BA.debugLine="lbl3.Text = Text2";
mostCurrent._lbl3.setText(BA.ObjectToCharSequence(_text2));
 //BA.debugLineNum = 211;BA.debugLine="lbl3.TextSize = 12";
mostCurrent._lbl3.setTextSize((float) (12));
 //BA.debugLineNum = 212;BA.debugLine="lbl3.TextColor = Colors.Black";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 214;BA.debugLine="If Text2 = \"Falta Conferir\" Then";
if ((_text2).equals("Falta Conferir")) { 
 //BA.debugLineNum = 215;BA.debugLine="lbl3.TextColor = Colors.Red";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 217;BA.debugLine="If Text2 = \"Conferido OK\" Then";
if ((_text2).equals("Conferido OK")) { 
 //BA.debugLineNum = 218;BA.debugLine="lbl3.TextColor = Colors.Green";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Green);
 };
 //BA.debugLineNum = 222;BA.debugLine="p.AddView(lbl, 10dip, -20dip, 300dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (300)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 223;BA.debugLine="p.AddView(lbl2, 10dip, 10dip, 300dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl2.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (300)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 224;BA.debugLine="p.AddView(lbl3, 10dip, 30dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl3.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 226;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 227;BA.debugLine="End Sub";
return null;
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 14;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 18;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 19;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 21;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 22;BA.debugLine="Private hsv As HorizontalScrollView";
mostCurrent._hsv = new anywheresoftware.b4a.objects.HorizontalScrollViewWrapper();
 //BA.debugLineNum = 23;BA.debugLine="Private edt1 As EditText";
mostCurrent._edt1 = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 24;BA.debugLine="Private spn1 As Spinner";
mostCurrent._spn1 = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 25;BA.debugLine="Dim lbl,lbl2,lbl3 As Label";
mostCurrent._lbl = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl2 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl3 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Dim listaOriginal As List";
mostCurrent._listaoriginal = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 29;BA.debugLine="Private Painel1 As Panel";
mostCurrent._painel1 = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 30;BA.debugLine="Private btnCanc As Button";
mostCurrent._btncanc = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Private btnSalvar As Button";
mostCurrent._btnsalvar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 32;BA.debugLine="Private lblCodProduto As Label";
mostCurrent._lblcodproduto = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 33;BA.debugLine="Private lblProduto As Label";
mostCurrent._lblproduto = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 34;BA.debugLine="Private edtQtd As EditText";
mostCurrent._edtqtd = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 35;BA.debugLine="Private edtProd As EditText";
mostCurrent._edtprod = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 36;BA.debugLine="Private edtLote As EditText";
mostCurrent._edtlote = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private btn1 As Button";
mostCurrent._btn1 = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 40;BA.debugLine="End Sub";
return "";
}
public static String  _preencherclv(anywheresoftware.b4a.objects.collections.List _dados) throws Exception{
anywheresoftware.b4a.objects.collections.List _elemento = null;
 //BA.debugLineNum = 165;BA.debugLine="Sub PreencherCLV(dados As List)";
 //BA.debugLineNum = 168;BA.debugLine="clv3.Clear";
mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 169;BA.debugLine="For Each elemento As List In dados";
_elemento = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group2 = _dados;
final int groupLen2 = group2.getSize()
;int index2 = 0;
;
for (; index2 < groupLen2;index2++){
_elemento = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group2.Get(index2)));
 //BA.debugLineNum = 170;BA.debugLine="clv3.Add(CreateListItem( _             elemento.";
mostCurrent._clv3._add /*String*/ (_createlistitem(BA.ObjectToString(_elemento.Get((int) (2)))+" - "+BA.ObjectToString(_elemento.Get((int) (3))),BA.ObjectToString(_elemento.Get((int) (5))),BA.ObjectToString(_elemento.Get((int) (8))),mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_elemento.Get((int) (0)));
 }
};
 //BA.debugLineNum = 178;BA.debugLine="End Sub";
return "";
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 9;BA.debugLine="Type meuTypeConf (CODEMP(999) As String, NUNOTA(9";
;
 //BA.debugLineNum = 10;BA.debugLine="Dim tbConf As meuTypeConf";
_tbconf = new b4a.Wms.modconfitem._meutypeconf();
 //BA.debugLineNum = 12;BA.debugLine="End Sub";
return "";
}
}
