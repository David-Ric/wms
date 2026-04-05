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

public class modconferencia extends Activity implements B4AActivity{
	public static modconferencia mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modconferencia");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modconferencia).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modconferencia");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modconferencia", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modconferencia) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modconferencia) Resume **");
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
		return modconferencia.class;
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
            BA.LogInfo("** Activity (modconferencia) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modconferencia) Pause event (activity is not paused). **");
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
            modconferencia mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modconferencia) Resume **");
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
public static b4a.Wms.modconferencia._meutypesep _tbsep = null;
public static int _gnunota = 0;
public static int _gnusep = 0;
public static int _gnuconf = 0;
public static String _gend = "";
public static String _status = "";
public static boolean _atualista = false;
public b4a.Wms.sankhya _san = null;
public b4a.Wms.customlistview _clv3 = null;
public anywheresoftware.b4a.objects.HorizontalScrollViewWrapper _hsv = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edt1 = null;
public anywheresoftware.b4a.objects.SpinnerWrapper _spn1 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl2 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl3 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbl4 = null;
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.collections.List _listaoriginal = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btn1 = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnok = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlptin = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtcx = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtfrac = null;
public static boolean _infvol = false;
public b4a.Wms.customlistview _clvnew = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlscan = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtqr = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnscanok = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnscanconcluir = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnscanfinalizar = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbltitulo = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblversao = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnlistavoltar = null;
public static String _todaystr = "";
public anywheresoftware.b4a.objects.Timer _tmrautook = null;
public static long _lastinputat = 0L;
public anywheresoftware.b4a.objects.collections.Map _currentitem = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlchoiceoverlay = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlchoice = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlcam = null;
public qrcodereaderviewwrapper.qrCodeReaderViewWrapper _camscan = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btncamcancelar = null;
public anywheresoftware.b4a.objects.RuntimePermissions _rp = null;
public static String _confscanmode = "";
public anywheresoftware.b4a.objects.collections.Map _expectedqtybyprod = null;
public anywheresoftware.b4a.objects.collections.Map _scannedqtybyprod = null;
public static String _expectednunota = "";
public anywheresoftware.b4a.objects.EditTextWrapper _edtqtdscan = null;
public static String _pendingnunotasc = "";
public static String _pendingcodprodsc = "";
public static boolean _pendinghasscan = false;
public anywheresoftware.b4a.objects.PanelWrapper _pnlitensoverlay = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlitens = null;
public b4a.Wms.customlistview _clvitens = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnitensfechar = null;
public static String _activepedorig = "";
public anywheresoftware.b4a.objects.LabelWrapper _lblscancodtitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscancodvalue = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanquanttitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanquantvalue = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanbipadatitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanbipadavalue = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanpcttitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblscanpctvalue = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnscanvoltar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnscancancelar = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnldoneoverlay = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnldone = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbldone = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btndonevoltar = null;
public static boolean _scanbusy = false;
public static String _lastresolveerrormsg = "";
public static String _doneaction = "";
public static boolean _confcacheready = false;
public static boolean _confisactive = false;
public b4a.Wms.main _main = null;
public b4a.Wms.modmenu _modmenu = null;
public b4a.Wms.starter _starter = null;
public b4a.Wms.modinventarioprod _modinventarioprod = null;
public b4a.Wms.modsepaitem _modsepaitem = null;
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
public static class _meutypesep{
public boolean IsInitialized;
public String[] NUNOTA;
public String[] DESCR_SITUACAO;
public String[] CLIENTEORI;
public String[] ORDEMCARGA;
public String[] NUCONFERENCIA;
public String[] CODUSUCONF;
public String[] DEST;
public String[] NUSEPARACAO;
public String[] QTDVOL;
public String[] CAIXA;
public void Initialize() {
IsInitialized = true;
NUNOTA = new String[(int) (99)];
java.util.Arrays.fill(NUNOTA,"");
DESCR_SITUACAO = new String[(int) (99)];
java.util.Arrays.fill(DESCR_SITUACAO,"");
CLIENTEORI = new String[(int) (99)];
java.util.Arrays.fill(CLIENTEORI,"");
ORDEMCARGA = new String[(int) (99)];
java.util.Arrays.fill(ORDEMCARGA,"");
NUCONFERENCIA = new String[(int) (99)];
java.util.Arrays.fill(NUCONFERENCIA,"");
CODUSUCONF = new String[(int) (99)];
java.util.Arrays.fill(CODUSUCONF,"");
DEST = new String[(int) (99)];
java.util.Arrays.fill(DEST,"");
NUSEPARACAO = new String[(int) (99)];
java.util.Arrays.fill(NUSEPARACAO,"");
QTDVOL = new String[(int) (99)];
java.util.Arrays.fill(QTDVOL,"");
CAIXA = new String[(int) (99)];
java.util.Arrays.fill(CAIXA,"");
}
@Override
		public String toString() {
			return BA.TypeToString(this, false);
		}}
public static String  _activity_create(boolean _firsttime) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _header = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdvoltartop = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdinputqr = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdinputqtd = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdconcluir = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdfinal = null;
int _infotop = 0;
int _gap = 0;
int _colw = 0;
int _x1 = 0;
int _x2 = 0;
int _x3 = 0;
int _x4 = 0;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdvoltar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdscancancelar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcamcancelar = null;
 //BA.debugLineNum = 119;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 120;BA.debugLine="Activity.Color = Colors.White";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 122;BA.debugLine="Dim header As Panel";
_header = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 123;BA.debugLine="header.Initialize(\"\")";
_header.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 124;BA.debugLine="header.Color = Colors.RGB(42, 83, 161)";
_header.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 125;BA.debugLine="Activity.AddView(header, 0, 0, Activity.Width, 70";
mostCurrent._activity.AddView((android.view.View)(_header.getObject()),(int) (0),(int) (0),mostCurrent._activity.getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));
 //BA.debugLineNum = 127;BA.debugLine="lblTitulo.Initialize(\"\")";
mostCurrent._lbltitulo.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 128;BA.debugLine="lblTitulo.Text = \"CONFERÊNCIAS\"";
mostCurrent._lbltitulo.setText(BA.ObjectToCharSequence("CONFERÊNCIAS"));
 //BA.debugLineNum = 129;BA.debugLine="lblTitulo.TextColor = Colors.White";
mostCurrent._lbltitulo.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 130;BA.debugLine="lblTitulo.TextSize = 22";
mostCurrent._lbltitulo.setTextSize((float) (22));
 //BA.debugLineNum = 131;BA.debugLine="lblTitulo.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lbltitulo.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 132;BA.debugLine="lblTitulo.Gravity = Gravity.LEFT + Gravity.CENTER";
mostCurrent._lbltitulo.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 133;BA.debugLine="header.AddView(lblTitulo, 12dip, 8dip, Activity.W";
_header.AddView((android.view.View)(mostCurrent._lbltitulo.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),(int) (mostCurrent._activity.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (34)));
 //BA.debugLineNum = 135;BA.debugLine="lblVersao.Initialize(\"\")";
mostCurrent._lblversao.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 136;BA.debugLine="lblVersao.Text = \"v-\" & Application.VersionName";
mostCurrent._lblversao.setText(BA.ObjectToCharSequence("v-"+anywheresoftware.b4a.keywords.Common.Application.getVersionName()));
 //BA.debugLineNum = 137;BA.debugLine="lblVersao.TextColor = Colors.White";
mostCurrent._lblversao.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 138;BA.debugLine="lblVersao.TextSize = 12";
mostCurrent._lblversao.setTextSize((float) (12));
 //BA.debugLineNum = 139;BA.debugLine="lblVersao.Gravity = Gravity.RIGHT + Gravity.CENTE";
mostCurrent._lblversao.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.RIGHT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 140;BA.debugLine="header.AddView(lblVersao, 12dip, 40dip, Activity.";
_header.AddView((android.view.View)(mostCurrent._lblversao.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)),(int) (mostCurrent._activity.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (22)));
 //BA.debugLineNum = 142;BA.debugLine="btnListaVoltar.Initialize(\"btnListaVoltar\")";
mostCurrent._btnlistavoltar.Initialize(mostCurrent.activityBA,"btnListaVoltar");
 //BA.debugLineNum = 143;BA.debugLine="btnListaVoltar.Text = \"Voltar\"";
mostCurrent._btnlistavoltar.setText(BA.ObjectToCharSequence("Voltar"));
 //BA.debugLineNum = 144;BA.debugLine="btnListaVoltar.TextColor = Colors.White";
mostCurrent._btnlistavoltar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 145;BA.debugLine="Dim cdVoltarTop As ColorDrawable";
_cdvoltartop = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 146;BA.debugLine="cdVoltarTop.Initialize2(Colors.Transparent, 8dip,";
_cdvoltartop.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.Transparent,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 147;BA.debugLine="btnListaVoltar.Background = cdVoltarTop";
mostCurrent._btnlistavoltar.setBackground((android.graphics.drawable.Drawable)(_cdvoltartop.getObject()));
 //BA.debugLineNum = 148;BA.debugLine="header.AddView(btnListaVoltar, Activity.Width - 9";
_header.AddView((android.view.View)(mostCurrent._btnlistavoltar.getObject()),(int) (mostCurrent._activity.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (16)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (82)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 150;BA.debugLine="clvNew.Initialize(Me, \"clvNew\")";
mostCurrent._clvnew._initialize /*String*/ (mostCurrent.activityBA,modconferencia.getObject(),"clvNew");
 //BA.debugLineNum = 151;BA.debugLine="Activity.AddView(clvNew.AsView, 0, 70dip, 100%x,";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._clvnew._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))));
 //BA.debugLineNum = 153;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy");
 //BA.debugLineNum = 154;BA.debugLine="todayStr = DateTime.Date(DateTime.Now)";
mostCurrent._todaystr = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 156;BA.debugLine="pnlScan.Initialize(\"pnlScan\")";
mostCurrent._pnlscan.Initialize(mostCurrent.activityBA,"pnlScan");
 //BA.debugLineNum = 157;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 158;BA.debugLine="cd.Initialize2(Colors.ARGB(200, 255, 255, 255), 1";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (200),(int) (255),(int) (255),(int) (255)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 159;BA.debugLine="pnlScan.Background = cd";
mostCurrent._pnlscan.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 160;BA.debugLine="pnlScan.Visible = False";
mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 161;BA.debugLine="Activity.AddView(pnlScan, 12dip, 110dip, 100%x -";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlscan.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (290)));
 //BA.debugLineNum = 163;BA.debugLine="edtQr.Initialize(\"edtQr\")";
mostCurrent._edtqr.Initialize(mostCurrent.activityBA,"edtQr");
 //BA.debugLineNum = 164;BA.debugLine="edtQr.Hint = \"Código / QR\"";
mostCurrent._edtqr.setHint("Código / QR");
 //BA.debugLineNum = 165;BA.debugLine="edtQr.SingleLine = True";
mostCurrent._edtqr.setSingleLine(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 166;BA.debugLine="Dim cdInputQr As ColorDrawable";
_cdinputqr = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 167;BA.debugLine="cdInputQr.Initialize2(Colors.White, 8dip, 1dip, C";
_cdinputqr.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 168;BA.debugLine="edtQr.Background = cdInputQr";
mostCurrent._edtqr.setBackground((android.graphics.drawable.Drawable)(_cdinputqr.getObject()));
 //BA.debugLineNum = 169;BA.debugLine="edtQr.TextColor = Colors.Black";
mostCurrent._edtqr.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 170;BA.debugLine="edtQr.HintColor = Colors.RGB(160, 160, 160)";
mostCurrent._edtqr.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 171;BA.debugLine="edtQr.TextSize = 18";
mostCurrent._edtqr.setTextSize((float) (18));
 //BA.debugLineNum = 172;BA.debugLine="pnlScan.AddView(edtQr, 12dip, 12dip, pnlScan.Widt";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._edtqr.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 174;BA.debugLine="edtQtdScan.Initialize(\"edtQtdScan\")";
mostCurrent._edtqtdscan.Initialize(mostCurrent.activityBA,"edtQtdScan");
 //BA.debugLineNum = 175;BA.debugLine="edtQtdScan.Hint = \"Quantidade\"";
mostCurrent._edtqtdscan.setHint("Quantidade");
 //BA.debugLineNum = 176;BA.debugLine="edtQtdScan.SingleLine = True";
mostCurrent._edtqtdscan.setSingleLine(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 177;BA.debugLine="Dim cdInputQtd As ColorDrawable";
_cdinputqtd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 178;BA.debugLine="cdInputQtd.Initialize2(Colors.White, 8dip, 1dip,";
_cdinputqtd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 179;BA.debugLine="edtQtdScan.Background = cdInputQtd";
mostCurrent._edtqtdscan.setBackground((android.graphics.drawable.Drawable)(_cdinputqtd.getObject()));
 //BA.debugLineNum = 180;BA.debugLine="edtQtdScan.TextColor = Colors.Black";
mostCurrent._edtqtdscan.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 181;BA.debugLine="edtQtdScan.HintColor = Colors.RGB(160, 160, 160)";
mostCurrent._edtqtdscan.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 182;BA.debugLine="edtQtdScan.TextSize = 18";
mostCurrent._edtqtdscan.setTextSize((float) (18));
 //BA.debugLineNum = 183;BA.debugLine="pnlScan.AddView(edtQtdScan, 12dip, 62dip, pnlScan";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._edtqtdscan.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (62)),(int) (mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 184;BA.debugLine="edtQtdScan.Visible = False";
mostCurrent._edtqtdscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 186;BA.debugLine="btnScanOk.Initialize(\"btnScanOk\")";
mostCurrent._btnscanok.Initialize(mostCurrent.activityBA,"btnScanOk");
 //BA.debugLineNum = 187;BA.debugLine="btnScanOk.Text = \"OK\"";
mostCurrent._btnscanok.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 188;BA.debugLine="btnScanOk.Visible = False";
mostCurrent._btnscanok.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 189;BA.debugLine="pnlScan.AddView(btnScanOk, pnlScan.Width - 92dip,";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._btnscanok.getObject()),(int) (mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 191;BA.debugLine="btnScanConcluir.Initialize(\"btnScanConcluir\")";
mostCurrent._btnscanconcluir.Initialize(mostCurrent.activityBA,"btnScanConcluir");
 //BA.debugLineNum = 192;BA.debugLine="btnScanConcluir.Text = \"Enviar\"";
mostCurrent._btnscanconcluir.setText(BA.ObjectToCharSequence("Enviar"));
 //BA.debugLineNum = 193;BA.debugLine="btnScanConcluir.TextColor = Colors.White";
mostCurrent._btnscanconcluir.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 194;BA.debugLine="Dim cdConcluir As ColorDrawable";
_cdconcluir = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 195;BA.debugLine="cdConcluir.Initialize2(Colors.RGB(42, 83, 161), 1";
_cdconcluir.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 196;BA.debugLine="btnScanConcluir.Background = cdConcluir";
mostCurrent._btnscanconcluir.setBackground((android.graphics.drawable.Drawable)(_cdconcluir.getObject()));
 //BA.debugLineNum = 197;BA.debugLine="btnScanConcluir.Visible = False";
mostCurrent._btnscanconcluir.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 198;BA.debugLine="pnlScan.AddView(btnScanConcluir, pnlScan.Width -";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._btnscanconcluir.getObject()),(int) (mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (62)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 200;BA.debugLine="btnScanFinalizar.Initialize(\"btnScanFinalizar\")";
mostCurrent._btnscanfinalizar.Initialize(mostCurrent.activityBA,"btnScanFinalizar");
 //BA.debugLineNum = 201;BA.debugLine="btnScanFinalizar.Text = \"Concluir Conferência\"";
mostCurrent._btnscanfinalizar.setText(BA.ObjectToCharSequence("Concluir Conferência"));
 //BA.debugLineNum = 202;BA.debugLine="btnScanFinalizar.TextColor = Colors.White";
mostCurrent._btnscanfinalizar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 203;BA.debugLine="Dim cdFinal As ColorDrawable";
_cdfinal = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 204;BA.debugLine="cdFinal.Initialize2(Colors.RGB(0, 150, 0), 10dip,";
_cdfinal.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)));
 //BA.debugLineNum = 205;BA.debugLine="btnScanFinalizar.Background = cdFinal";
mostCurrent._btnscanfinalizar.setBackground((android.graphics.drawable.Drawable)(_cdfinal.getObject()));
 //BA.debugLineNum = 206;BA.debugLine="btnScanFinalizar.Visible = True";
mostCurrent._btnscanfinalizar.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 207;BA.debugLine="pnlScan.AddView(btnScanFinalizar, 12dip, pnlScan.";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._btnscanfinalizar.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (mostCurrent._pnlscan.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (108))),(int) (mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 209;BA.debugLine="Dim infoTop As Int = 112dip";
_infotop = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (112));
 //BA.debugLineNum = 210;BA.debugLine="Dim gap As Int = 10dip";
_gap = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 211;BA.debugLine="Dim colW As Int = (pnlScan.Width - 24dip - gap *";
_colw = (int) ((mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))-_gap*3)/(double)4);
 //BA.debugLineNum = 212;BA.debugLine="Dim x1 As Int = 12dip";
_x1 = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 213;BA.debugLine="Dim x2 As Int = x1 + colW + gap";
_x2 = (int) (_x1+_colw+_gap);
 //BA.debugLineNum = 214;BA.debugLine="Dim x3 As Int = x2 + colW + gap";
_x3 = (int) (_x2+_colw+_gap);
 //BA.debugLineNum = 215;BA.debugLine="Dim x4 As Int = x3 + colW + gap";
_x4 = (int) (_x3+_colw+_gap);
 //BA.debugLineNum = 217;BA.debugLine="lblScanCodTitle.Initialize(\"\")";
mostCurrent._lblscancodtitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 218;BA.debugLine="lblScanCodTitle.Text = \"COD. PROD\"";
mostCurrent._lblscancodtitle.setText(BA.ObjectToCharSequence("COD. PROD"));
 //BA.debugLineNum = 219;BA.debugLine="lblScanCodTitle.TextColor = Colors.Black";
mostCurrent._lblscancodtitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 220;BA.debugLine="lblScanCodTitle.TextSize = 12";
mostCurrent._lblscancodtitle.setTextSize((float) (12));
 //BA.debugLineNum = 221;BA.debugLine="pnlScan.AddView(lblScanCodTitle, x1, infoTop, col";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscancodtitle.getObject()),_x1,_infotop,_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 223;BA.debugLine="lblScanCodValue.Initialize(\"\")";
mostCurrent._lblscancodvalue.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 224;BA.debugLine="lblScanCodValue.TextColor = Colors.RGB(0, 100, 18";
mostCurrent._lblscancodvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 225;BA.debugLine="lblScanCodValue.TextSize = 16";
mostCurrent._lblscancodvalue.setTextSize((float) (16));
 //BA.debugLineNum = 226;BA.debugLine="lblScanCodValue.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lblscancodvalue.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 227;BA.debugLine="pnlScan.AddView(lblScanCodValue, x1, infoTop + 18";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscancodvalue.getObject()),_x1,(int) (_infotop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 229;BA.debugLine="lblScanQuantTitle.Initialize(\"\")";
mostCurrent._lblscanquanttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 230;BA.debugLine="lblScanQuantTitle.Text = \"QUANT.\"";
mostCurrent._lblscanquanttitle.setText(BA.ObjectToCharSequence("QUANT."));
 //BA.debugLineNum = 231;BA.debugLine="lblScanQuantTitle.TextColor = Colors.Black";
mostCurrent._lblscanquanttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 232;BA.debugLine="lblScanQuantTitle.TextSize = 12";
mostCurrent._lblscanquanttitle.setTextSize((float) (12));
 //BA.debugLineNum = 233;BA.debugLine="pnlScan.AddView(lblScanQuantTitle, x2, infoTop, c";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanquanttitle.getObject()),_x2,_infotop,_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 235;BA.debugLine="lblScanQuantValue.Initialize(\"\")";
mostCurrent._lblscanquantvalue.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 236;BA.debugLine="lblScanQuantValue.TextColor = Colors.RGB(0, 100,";
mostCurrent._lblscanquantvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 237;BA.debugLine="lblScanQuantValue.TextSize = 16";
mostCurrent._lblscanquantvalue.setTextSize((float) (16));
 //BA.debugLineNum = 238;BA.debugLine="lblScanQuantValue.Typeface = Typeface.DEFAULT_BOL";
mostCurrent._lblscanquantvalue.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 239;BA.debugLine="pnlScan.AddView(lblScanQuantValue, x2, infoTop +";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanquantvalue.getObject()),_x2,(int) (_infotop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 241;BA.debugLine="lblScanBipadaTitle.Initialize(\"\")";
mostCurrent._lblscanbipadatitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 242;BA.debugLine="lblScanBipadaTitle.Text = \"QTD. BIPADA\"";
mostCurrent._lblscanbipadatitle.setText(BA.ObjectToCharSequence("QTD. BIPADA"));
 //BA.debugLineNum = 243;BA.debugLine="lblScanBipadaTitle.TextColor = Colors.Black";
mostCurrent._lblscanbipadatitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 244;BA.debugLine="lblScanBipadaTitle.TextSize = 12";
mostCurrent._lblscanbipadatitle.setTextSize((float) (12));
 //BA.debugLineNum = 245;BA.debugLine="pnlScan.AddView(lblScanBipadaTitle, x3, infoTop,";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanbipadatitle.getObject()),_x3,_infotop,_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 247;BA.debugLine="lblScanBipadaValue.Initialize(\"\")";
mostCurrent._lblscanbipadavalue.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 248;BA.debugLine="lblScanBipadaValue.TextColor = Colors.RGB(0, 100,";
mostCurrent._lblscanbipadavalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 249;BA.debugLine="lblScanBipadaValue.TextSize = 16";
mostCurrent._lblscanbipadavalue.setTextSize((float) (16));
 //BA.debugLineNum = 250;BA.debugLine="lblScanBipadaValue.Typeface = Typeface.DEFAULT_BO";
mostCurrent._lblscanbipadavalue.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 251;BA.debugLine="pnlScan.AddView(lblScanBipadaValue, x3, infoTop +";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanbipadavalue.getObject()),_x3,(int) (_infotop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 253;BA.debugLine="lblScanPctTitle.Initialize(\"\")";
mostCurrent._lblscanpcttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 254;BA.debugLine="lblScanPctTitle.Text = \"%\"";
mostCurrent._lblscanpcttitle.setText(BA.ObjectToCharSequence("%"));
 //BA.debugLineNum = 255;BA.debugLine="lblScanPctTitle.TextColor = Colors.Black";
mostCurrent._lblscanpcttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 256;BA.debugLine="lblScanPctTitle.TextSize = 12";
mostCurrent._lblscanpcttitle.setTextSize((float) (12));
 //BA.debugLineNum = 257;BA.debugLine="pnlScan.AddView(lblScanPctTitle, x4, infoTop, col";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanpcttitle.getObject()),_x4,_infotop,_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 259;BA.debugLine="lblScanPctValue.Initialize(\"\")";
mostCurrent._lblscanpctvalue.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 260;BA.debugLine="lblScanPctValue.TextColor = Colors.RGB(0, 100, 18";
mostCurrent._lblscanpctvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 261;BA.debugLine="lblScanPctValue.TextSize = 16";
mostCurrent._lblscanpctvalue.setTextSize((float) (16));
 //BA.debugLineNum = 262;BA.debugLine="lblScanPctValue.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lblscanpctvalue.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 263;BA.debugLine="pnlScan.AddView(lblScanPctValue, x4, infoTop + 18";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._lblscanpctvalue.getObject()),_x4,(int) (_infotop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 265;BA.debugLine="btnScanVoltar.Initialize(\"btnScanVoltar\")";
mostCurrent._btnscanvoltar.Initialize(mostCurrent.activityBA,"btnScanVoltar");
 //BA.debugLineNum = 266;BA.debugLine="btnScanVoltar.Text = \"Voltar\"";
mostCurrent._btnscanvoltar.setText(BA.ObjectToCharSequence("Voltar"));
 //BA.debugLineNum = 267;BA.debugLine="btnScanVoltar.TextColor = Colors.White";
mostCurrent._btnscanvoltar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 268;BA.debugLine="Dim cdVoltar As ColorDrawable";
_cdvoltar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 269;BA.debugLine="cdVoltar.Initialize2(Colors.RGB(120, 120, 120), 1";
_cdvoltar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)));
 //BA.debugLineNum = 270;BA.debugLine="btnScanVoltar.Background = cdVoltar";
mostCurrent._btnscanvoltar.setBackground((android.graphics.drawable.Drawable)(_cdvoltar.getObject()));
 //BA.debugLineNum = 271;BA.debugLine="pnlScan.AddView(btnScanVoltar, 12dip, pnlScan.Hei";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._btnscanvoltar.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (mostCurrent._pnlscan.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56))),(int) ((mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)))/(double)2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 273;BA.debugLine="btnScanCancelar.Initialize(\"btnScanCancelar\")";
mostCurrent._btnscancancelar.Initialize(mostCurrent.activityBA,"btnScanCancelar");
 //BA.debugLineNum = 274;BA.debugLine="btnScanCancelar.Text = \"Cancelar\"";
mostCurrent._btnscancancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 275;BA.debugLine="btnScanCancelar.TextColor = Colors.White";
mostCurrent._btnscancancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 276;BA.debugLine="Dim cdScanCancelar As ColorDrawable";
_cdscancancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 277;BA.debugLine="cdScanCancelar.Initialize2(Colors.RGB(200, 0, 0),";
_cdscancancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)));
 //BA.debugLineNum = 278;BA.debugLine="btnScanCancelar.Background = cdScanCancelar";
mostCurrent._btnscancancelar.setBackground((android.graphics.drawable.Drawable)(_cdscancancelar.getObject()));
 //BA.debugLineNum = 279;BA.debugLine="pnlScan.AddView(btnScanCancelar, 18dip + (pnlScan";
mostCurrent._pnlscan.AddView((android.view.View)(mostCurrent._btnscancancelar.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))+(mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)))/(double)2),(int) (mostCurrent._pnlscan.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56))),(int) ((mostCurrent._pnlscan.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)))/(double)2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 281;BA.debugLine="edtQr.Text = \"\"";
mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 282;BA.debugLine="edtQr.RequestFocus";
mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 284;BA.debugLine="tmrAutoOk.Initialize(\"tmrAutoOk\", 200)";
mostCurrent._tmrautook.Initialize(processBA,"tmrAutoOk",(long) (200));
 //BA.debugLineNum = 285;BA.debugLine="tmrAutoOk.Enabled = False";
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 287;BA.debugLine="activePedOrig = \"\"";
mostCurrent._activepedorig = "";
 //BA.debugLineNum = 289;BA.debugLine="pnlCam.Initialize(\"pnlCam\")";
mostCurrent._pnlcam.Initialize(mostCurrent.activityBA,"pnlCam");
 //BA.debugLineNum = 290;BA.debugLine="pnlCam.Color = Colors.Black";
mostCurrent._pnlcam.setColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 291;BA.debugLine="pnlCam.Visible = False";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 292;BA.debugLine="Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlcam.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 294;BA.debugLine="camScan.Initialize(\"camScan\")";
mostCurrent._camscan.Initialize(processBA,"camScan");
 //BA.debugLineNum = 295;BA.debugLine="pnlCam.AddView(camScan, 0, 0, Activity.Width, Act";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._camscan.getObject()),(int) (0),(int) (0),mostCurrent._activity.getWidth(),(int) (mostCurrent._activity.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))));
 //BA.debugLineNum = 297;BA.debugLine="btnCamCancelar.Initialize(\"btnCamCancelar\")";
mostCurrent._btncamcancelar.Initialize(mostCurrent.activityBA,"btnCamCancelar");
 //BA.debugLineNum = 298;BA.debugLine="btnCamCancelar.Text = \"Cancelar\"";
mostCurrent._btncamcancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 299;BA.debugLine="btnCamCancelar.TextColor = Colors.White";
mostCurrent._btncamcancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 300;BA.debugLine="Dim cdCamCancelar As ColorDrawable";
_cdcamcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 301;BA.debugLine="cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161)";
_cdcamcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 302;BA.debugLine="btnCamCancelar.Background = cdCamCancelar";
mostCurrent._btncamcancelar.setBackground((android.graphics.drawable.Drawable)(_cdcamcancelar.getObject()));
 //BA.debugLineNum = 303;BA.debugLine="pnlCam.AddView(btnCamCancelar, 0, Activity.Height";
mostCurrent._pnlcam.AddView((android.view.View)(mostCurrent._btncamcancelar.getObject()),(int) (0),(int) (mostCurrent._activity.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70))),mostCurrent._activity.getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));
 //BA.debugLineNum = 305;BA.debugLine="LoadPedidos";
_loadpedidos();
 //BA.debugLineNum = 306;BA.debugLine="End Sub";
return "";
}
public static boolean  _activity_keypress(int _keycode) throws Exception{
String _qtdtxt = "";
 //BA.debugLineNum = 957;BA.debugLine="Sub Activity_KeyPress (KeyCode As Int) As Boolean";
 //BA.debugLineNum = 958;BA.debugLine="If pnlScan.IsInitialized And pnlScan.Visible And";
if (mostCurrent._pnlscan.IsInitialized() && mostCurrent._pnlscan.getVisible() && _keycode==anywheresoftware.b4a.keywords.Common.KeyCodes.KEYCODE_ENTER) { 
 //BA.debugLineNum = 959;BA.debugLine="If confScanMode = \"CEGA\" Then";
if ((mostCurrent._confscanmode).equals("CEGA")) { 
 //BA.debugLineNum = 960;BA.debugLine="Dim qtdTxt As String = \"\"";
_qtdtxt = "";
 //BA.debugLineNum = 961;BA.debugLine="If edtQtdScan.IsInitialized And edtQtdScan.Visi";
if (mostCurrent._edtqtdscan.IsInitialized() && mostCurrent._edtqtdscan.getVisible()) { 
_qtdtxt = mostCurrent._edtqtdscan.getText().trim();};
 //BA.debugLineNum = 962;BA.debugLine="If qtdTxt.Length > 0 Then";
if (_qtdtxt.length()>0) { 
 //BA.debugLineNum = 963;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 }else {
 //BA.debugLineNum = 965;BA.debugLine="CallSubDelayed(Me, \"CegaPrefillFromQr\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"CegaPrefillFromQr");
 };
 //BA.debugLineNum = 967;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 //BA.debugLineNum = 969;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 970;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 //BA.debugLineNum = 972;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 973;BA.debugLine="End Sub";
return false;
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 106;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 107;BA.debugLine="confIsActive = False";
_confisactive = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 108;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 109;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
String _m = "";
 //BA.debugLineNum = 93;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 94;BA.debugLine="confIsActive = True";
_confisactive = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 95;BA.debugLine="If lastResolveErrorMsg <> \"\" Then";
if ((mostCurrent._lastresolveerrormsg).equals("") == false) { 
 //BA.debugLineNum = 96;BA.debugLine="Dim m As String = lastResolveErrorMsg";
_m = mostCurrent._lastresolveerrormsg;
 //BA.debugLineNum = 97;BA.debugLine="lastResolveErrorMsg = \"\"";
mostCurrent._lastresolveerrormsg = "";
 //BA.debugLineNum = 98;BA.debugLine="Msgbox(m, \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(_m),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 };
 //BA.debugLineNum = 100;BA.debugLine="If atuaLista Then";
if (_atualista) { 
 //BA.debugLineNum = 101;BA.debugLine="LoadPedidos";
_loadpedidos();
 //BA.debugLineNum = 102;BA.debugLine="atuaLista = False";
_atualista = anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 104;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _applycegascancode(String _code) throws Exception{
ResumableSub_ApplyCegaScanCode rsub = new ResumableSub_ApplyCegaScanCode(null,_code);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ApplyCegaScanCode extends BA.ResumableSub {
public ResumableSub_ApplyCegaScanCode(b4a.Wms.modconferencia parent,String _code) {
this.parent = parent;
this._code = _code;
}
b4a.Wms.modconferencia parent;
String _code;
anywheresoftware.b4a.objects.collections.Map _parsed = null;
String _codprodsc = "";
String _pedorig = "";
double _expcache = 0;
double _exp = 0;
double _expected = 0;
double _scanned = 0;
double _remaining = 0;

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
 //BA.debugLineNum = 1706;BA.debugLine="Dim parsed As Map = ParseProdQty(code)";
_parsed = new anywheresoftware.b4a.objects.collections.Map();
_parsed = _parseprodqty(_code);
 //BA.debugLineNum = 1707;BA.debugLine="Dim codprodSc As String = NormalizeNum(parsed.Get";
_codprodsc = _normalizenum(_parsed.GetDefault((Object)("CODPROD"),(Object)("")));
 //BA.debugLineNum = 1708;BA.debugLine="If codprodSc = \"\" And IsNumber(code) Then codprod";
if (true) break;

case 1:
//if
this.state = 6;
if ((_codprodsc).equals("") && anywheresoftware.b4a.keywords.Common.IsNumber(_code)) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
_codprodsc = _normalizenum((Object)(_code));
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1709;BA.debugLine="If codprodSc = \"\" Then";
if (true) break;

case 7:
//if
this.state = 10;
if ((_codprodsc).equals("")) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 1710;BA.debugLine="ToastMessageShow(\"Leitura inválida. Esperado: CO";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Leitura inválida. Esperado: CODPRODQQUANT (ex: 12045677Q12)"),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1711;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1712;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1713;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;
;
 //BA.debugLineNum = 1716;BA.debugLine="If currentItem.IsInitialized = False Then Return";

case 10:
//if
this.state = 15;
if (parent.mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 12;
;}if (true) break;

case 12:
//C
this.state = 15;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 1717;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"PE";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 1718;BA.debugLine="If pedorig = \"\" Then";
if (true) break;

case 16:
//if
this.state = 19;
if ((_pedorig).equals("")) { 
this.state = 18;
}if (true) break;

case 18:
//C
this.state = 19;
 //BA.debugLineNum = 1719;BA.debugLine="ToastMessageShow(\"Pedido sem PEDORIG.\", True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Pedido sem PEDORIG."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1720;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1721;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;
;
 //BA.debugLineNum = 1723;BA.debugLine="If activePedOrig <> pedorig Then";

case 19:
//if
this.state = 42;
if ((parent.mostCurrent._activepedorig).equals(_pedorig) == false) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 1724;BA.debugLine="If DbLoadPedido(pedorig) = False Then";
if (true) break;

case 22:
//if
this.state = 41;
if (_dbloadpedido(_pedorig)==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 24;
}if (true) break;

case 24:
//C
this.state = 25;
 //BA.debugLineNum = 1725;BA.debugLine="activePedOrig = pedorig";
parent.mostCurrent._activepedorig = _pedorig;
 //BA.debugLineNum = 1726;BA.debugLine="If expectedQtyByProd.IsInitialized Then expecte";
if (true) break;

case 25:
//if
this.state = 32;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()) { 
this.state = 27;
;}
else {
this.state = 29;
;}if (true) break;

case 27:
//C
this.state = 32;
parent.mostCurrent._expectedqtybyprod.Clear();
if (true) break;

case 29:
//C
this.state = 32;
parent.mostCurrent._expectedqtybyprod.Initialize();
if (true) break;

case 32:
//C
this.state = 33;
;
 //BA.debugLineNum = 1727;BA.debugLine="If scannedQtyByProd.IsInitialized Then scannedQ";
if (true) break;

case 33:
//if
this.state = 40;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()) { 
this.state = 35;
;}
else {
this.state = 37;
;}if (true) break;

case 35:
//C
this.state = 40;
parent.mostCurrent._scannedqtybyprod.Clear();
if (true) break;

case 37:
//C
this.state = 40;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 40:
//C
this.state = 41;
;
 if (true) break;

case 41:
//C
this.state = 42;
;
 if (true) break;
;
 //BA.debugLineNum = 1730;BA.debugLine="If expectedQtyByProd.IsInitialized = False Then e";

case 42:
//if
this.state = 47;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 44;
;}if (true) break;

case 44:
//C
this.state = 47;
parent.mostCurrent._expectedqtybyprod.Initialize();
if (true) break;

case 47:
//C
this.state = 48;
;
 //BA.debugLineNum = 1731;BA.debugLine="If scannedQtyByProd.IsInitialized = False Then sc";
if (true) break;

case 48:
//if
this.state = 53;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 50;
;}if (true) break;

case 50:
//C
this.state = 53;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 53:
//C
this.state = 54;
;
 //BA.debugLineNum = 1733;BA.debugLine="If expectedQtyByProd.ContainsKey(codprodSc) = Fal";
if (true) break;

case 54:
//if
this.state = 76;
if (parent.mostCurrent._expectedqtybyprod.ContainsKey((Object)(_codprodsc))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 56;
}if (true) break;

case 56:
//C
this.state = 57;
 //BA.debugLineNum = 1734;BA.debugLine="Dim expCache As Double = DbGetExpectedQty(pedori";
_expcache = _dbgetexpectedqty(_pedorig,_codprodsc);
 //BA.debugLineNum = 1735;BA.debugLine="If expCache > 0 Then";
if (true) break;

case 57:
//if
this.state = 75;
if (_expcache>0) { 
this.state = 59;
}else {
this.state = 61;
}if (true) break;

case 59:
//C
this.state = 75;
 //BA.debugLineNum = 1736;BA.debugLine="expectedQtyByProd.Put(codprodSc, expCache)";
parent.mostCurrent._expectedqtybyprod.Put((Object)(_codprodsc),(Object)(_expcache));
 //BA.debugLineNum = 1737;BA.debugLine="scannedQtyByProd.Put(codprodSc, DbGetScannedQty";
parent.mostCurrent._scannedqtybyprod.Put((Object)(_codprodsc),(Object)(_dbgetscannedqty(_pedorig,_codprodsc)));
 if (true) break;

case 61:
//C
this.state = 62;
 //BA.debugLineNum = 1739;BA.debugLine="Wait For (ResolveExpectedQtyByPedOrigCodProd(pe";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveexpectedqtybypedorigcodprod(_pedorig,_codprodsc));
this.state = 83;
return;
case 83:
//C
this.state = 62;
_exp = (Double) result[0];
;
 //BA.debugLineNum = 1740;BA.debugLine="If exp < 0 Then";
if (true) break;

case 62:
//if
this.state = 65;
if (_exp<0) { 
this.state = 64;
}if (true) break;

case 64:
//C
this.state = 65;
 //BA.debugLineNum = 1741;BA.debugLine="Msgbox(\"Erro ao consultar itens no Sankhya: \"";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao consultar itens no Sankhya: "+parent.mostCurrent._lastresolveerrormsg),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 1742;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1743;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;
;
 //BA.debugLineNum = 1745;BA.debugLine="If exp = 0 Then";

case 65:
//if
this.state = 68;
if (_exp==0) { 
this.state = 67;
}if (true) break;

case 67:
//C
this.state = 68;
 //BA.debugLineNum = 1746;BA.debugLine="ToastMessageShow(\"O produto \" & codprodSc & \"";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("O produto "+_codprodsc+" não pertence a esse pedido."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1747;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1748;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1749;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 68:
//C
this.state = 69;
;
 //BA.debugLineNum = 1751;BA.debugLine="expectedQtyByProd.Put(codprodSc, exp)";
parent.mostCurrent._expectedqtybyprod.Put((Object)(_codprodsc),(Object)(_exp));
 //BA.debugLineNum = 1752;BA.debugLine="If scannedQtyByProd.ContainsKey(codprodSc) = Fa";
if (true) break;

case 69:
//if
this.state = 74;
if (parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_codprodsc))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 71;
;}if (true) break;

case 71:
//C
this.state = 74;
parent.mostCurrent._scannedqtybyprod.Put((Object)(_codprodsc),(Object)(0.0));
if (true) break;

case 74:
//C
this.state = 75;
;
 //BA.debugLineNum = 1753;BA.debugLine="DbUpsertExpected(pedorig, codprodSc, exp)";
_dbupsertexpected(_pedorig,_codprodsc,_exp);
 if (true) break;

case 75:
//C
this.state = 76;
;
 if (true) break;

case 76:
//C
this.state = 77;
;
 //BA.debugLineNum = 1757;BA.debugLine="Dim expected As Double = ToDouble(expectedQtyByPr";
_expected = _todouble(parent.mostCurrent._expectedqtybyprod.Get((Object)(_codprodsc)));
 //BA.debugLineNum = 1758;BA.debugLine="Dim scanned As Double = 0";
_scanned = 0;
 //BA.debugLineNum = 1759;BA.debugLine="If scannedQtyByProd.IsInitialized And scannedQtyB";
if (true) break;

case 77:
//if
this.state = 82;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized() && parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_codprodsc))) { 
this.state = 79;
;}if (true) break;

case 79:
//C
this.state = 82;
_scanned = _todouble(parent.mostCurrent._scannedqtybyprod.Get((Object)(_codprodsc)));
if (true) break;

case 82:
//C
this.state = -1;
;
 //BA.debugLineNum = 1760;BA.debugLine="Dim remaining As Double = expected - scanned";
_remaining = _expected-_scanned;
 //BA.debugLineNum = 1761;BA.debugLine="edtQtdScan.Text = \"\"";
parent.mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1762;BA.debugLine="UpdateScanInfo(codprodSc)";
_updatescaninfo(_codprodsc);
 //BA.debugLineNum = 1763;BA.debugLine="edtQtdScan.RequestFocus";
parent.mostCurrent._edtqtdscan.RequestFocus();
 //BA.debugLineNum = 1764;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 1765;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _complete(double _exp) throws Exception{
}
public static void  _atualizaexpedi() throws Exception{
ResumableSub_atualizaExpedi rsub = new ResumableSub_atualizaExpedi(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaExpedi extends BA.ResumableSub {
public ResumableSub_atualizaExpedi(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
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
int step61;
int limit61;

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
 //BA.debugLineNum = 2123;BA.debugLine="clv3.Clear";
parent.mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 2124;BA.debugLine="ProgressDialogShow2(\"Carregando dados, aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando dados, aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2125;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 2127;BA.debugLine="If Main.codusu = 3  Then";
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
 //BA.debugLineNum = 2128;BA.debugLine="vSql = \"Select \" & _ 			  \"WMS.NUNOTA, \" & _";
_vsql = "Select "+"WMS.NUNOTA, "+"WMS.CODPROD, "+"WMS.DESCRPROD, "+"WMS.QTDDEST, "+"ISNULL(VO2.CODVOL, 'UN') as UN_BASE, "+"WMS.DESCR_SITUACAO, "+"ISNULL(WMS.CLIENTEORI,'Sem pedido com referen.') as CLIE, "+"WMS.ORDEMCARGA, "+"WMS.NUCONFERENCIA, "+"WMS.CODUSUCONF, "+"WMS.DEST, "+"WMS.NUSEPARACAO, "+"WMS.PEDORIG, "+"WMS.CodClie, "+"CAB.QTDVOL, "+"CAIXA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2145;BA.debugLine="vSql = vSql & \"FROM AD_EXPEDIWMS WMS\"&Chr(13)";
_vsql = _vsql+"FROM AD_EXPEDIWMS WMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2146;BA.debugLine="vSql = vSql & \"join TGFCAB CAB ON CAB.NUNOTA = W";
_vsql = _vsql+"join TGFCAB CAB ON CAB.NUNOTA = WMS.NUNOTA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2147;BA.debugLine="vSql = vSql & \"LEFT JOIN TGFVOA VO2 ON VO2.CODPR";
_vsql = _vsql+"LEFT JOIN TGFVOA VO2 ON VO2.CODPROD = WMS.CODPROD AND VO2.OPCAOSEP = 'S' AND VO2.CODVOL <> 'CX'"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2148;BA.debugLine="vSql = vSql & \"WHERE WMS.DESCR_SITUACAO <> 'Conc";
_vsql = _vsql+"WHERE WMS.DESCR_SITUACAO <> 'Concluido' "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2149;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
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
 //BA.debugLineNum = 2150;BA.debugLine="vSql = vSql & \"AND WMS.NUNOTA = \"&edt1.Text.ToL";
_vsql = _vsql+"AND WMS.NUNOTA = "+parent.mostCurrent._edt1.getText().toLowerCase()+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;

case 7:
//C
this.state = 14;
;
 if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 2153;BA.debugLine="vSql = \"Select \" & _ 			  \"WMS.NUNOTA, \" & _";
_vsql = "Select "+"WMS.NUNOTA, "+"WMS.CODPROD, "+"WMS.DESCRPROD, "+"WMS.QTDDEST, "+"ISNULL(VO2.CODVOL, 'UN') as UN_BASE, "+"WMS.DESCR_SITUACAO, "+"ISNULL(WMS.CLIENTEORI,'Sem pedido com referen.') as CLIE, "+"WMS.ORDEMCARGA, "+"WMS.NUCONFERENCIA, "+"WMS.CODUSUCONF, "+"WMS.DEST, "+"WMS.NUSEPARACAO, "+"WMS.PEDORIG, "+"WMS.CodClie, "+"CAB.QTDVOL, "+"CAIXA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2170;BA.debugLine="vSql = vSql & \"FROM AD_EXPEDIWMS WMS\"&Chr(13)";
_vsql = _vsql+"FROM AD_EXPEDIWMS WMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2171;BA.debugLine="vSql = vSql & \"join TGFCAB CAB ON CAB.NUNOTA = W";
_vsql = _vsql+"join TGFCAB CAB ON CAB.NUNOTA = WMS.NUNOTA"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2172;BA.debugLine="vSql = vSql & \"LEFT JOIN TGFVOA VO2 ON VO2.CODPR";
_vsql = _vsql+"LEFT JOIN TGFVOA VO2 ON VO2.CODPROD = WMS.CODPROD AND VO2.OPCAOSEP = 'S' AND VO2.CODVOL <> 'CX'"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2173;BA.debugLine="vSql = vSql & \"WHERE CODUSUCONF = \"&Main.codusu";
_vsql = _vsql+"WHERE CODUSUCONF = "+parent.mostCurrent._main._codusu /*String*/ +"  And WMS.DESCR_SITUACAO <> 'Concluido' "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2174;BA.debugLine="If edt1.Text.ToLowerCase <> \"\" Then";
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
 //BA.debugLineNum = 2175;BA.debugLine="vSql = vSql & \"AND WMS.NUNOTA = \"&edt1.Text.ToL";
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
 //BA.debugLineNum = 2180;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2181;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2182;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2183;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2184;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2185;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2187;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 53;
return;
case 53:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 2188;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 2189;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2190;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 2191;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 2194;BA.debugLine="Dim jExp As HttpJob";
_jexp = new b4a.Wms.httpjob();
 //BA.debugLineNum = 2195;BA.debugLine="jExp.Initialize(\"\" , Me)";
_jexp._initialize /*String*/ (processBA,"",modconferencia.getObject());
 //BA.debugLineNum = 2196;BA.debugLine="jExp.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jexp._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 2197;BA.debugLine="jExp.GetRequest.SetContentType(\"application/json;";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 2198;BA.debugLine="jExp.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jexp._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 2199;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jExp)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jexp);
 //BA.debugLineNum = 2201;BA.debugLine="Wait For (jExp) JobDone(jExp As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jexp));
this.state = 54;
return;
case 54:
//C
this.state = 19;
_jexp = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 2203;BA.debugLine="If jExp.Success Then";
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
 //BA.debugLineNum = 2204;BA.debugLine="Try";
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
 //BA.debugLineNum = 2206;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 2207;BA.debugLine="JSON.Initialize(jExp.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jexp._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 2209;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2210;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 2211;BA.debugLine="Dim Status As String";
parent._status = "";
 //BA.debugLineNum = 2212;BA.debugLine="Status = root.Get(\"status\")";
parent._status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 2213;BA.debugLine="If Status = 1 Then";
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
 //BA.debugLineNum = 2214;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBo";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 2215;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 2216;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2218;BA.debugLine="listaOriginal.Initialize";
parent.mostCurrent._listaoriginal.Initialize();
 //BA.debugLineNum = 2219;BA.debugLine="listaOriginal = rows";
parent.mostCurrent._listaoriginal = _rows;
 //BA.debugLineNum = 2221;BA.debugLine="If rows.Size = 0 Then";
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
 //BA.debugLineNum = 2222;BA.debugLine="Msgbox(\"Não foi vinculado Pedido a este usuár";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi vinculado Pedido a este usuário!!!"),BA.ObjectToCharSequence("Aviso"),mostCurrent.activityBA);
 if (true) break;

case 32:
//C
this.state = 33;
 //BA.debugLineNum = 2227;BA.debugLine="tbSep.Initialize";
parent._tbsep.Initialize();
 //BA.debugLineNum = 2228;BA.debugLine="Dim maxIndex As Int = Min(rows.Size - 1, tbSe";
_maxindex = (int) (anywheresoftware.b4a.keywords.Common.Min(_rows.getSize()-1,parent._tbsep.NUNOTA /*String[]*/ .length-1));
 //BA.debugLineNum = 2229;BA.debugLine="For i = 0 To maxIndex";
if (true) break;

case 33:
//for
this.state = 36;
step61 = 1;
limit61 = _maxindex;
_i = (int) (0) ;
this.state = 55;
if (true) break;

case 55:
//C
this.state = 36;
if ((step61 > 0 && _i <= limit61) || (step61 < 0 && _i >= limit61)) this.state = 35;
if (true) break;

case 56:
//C
this.state = 55;
_i = ((int)(0 + _i + step61)) ;
if (true) break;

case 35:
//C
this.state = 56;
 //BA.debugLineNum = 2230;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 2232;BA.debugLine="tbSep.NUNOTA(i)  		= elementData.Get(0)";
parent._tbsep.NUNOTA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 2233;BA.debugLine="tbSep.DESCR_SITUACAO(i) = elementData.Get(5)";
parent._tbsep.DESCR_SITUACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (5)));
 //BA.debugLineNum = 2234;BA.debugLine="tbSep.CLIENTEORI(i)  	= elementData.Get(6)";
parent._tbsep.CLIENTEORI /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (6)));
 //BA.debugLineNum = 2235;BA.debugLine="tbSep.ORDEMCARGA(i)  	= elementData.Get(7)";
parent._tbsep.ORDEMCARGA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (7)));
 //BA.debugLineNum = 2236;BA.debugLine="tbSep.NUCONFERENCIA(i)  = elementData.Get(8)";
parent._tbsep.NUCONFERENCIA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (8)));
 //BA.debugLineNum = 2237;BA.debugLine="tbSep.CODUSUCONF(i)     = elementData.Get(9)";
parent._tbsep.CODUSUCONF /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (9)));
 //BA.debugLineNum = 2238;BA.debugLine="tbSep.DEST(i)     		= elementData.Get(10)";
parent._tbsep.DEST /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (10)));
 //BA.debugLineNum = 2239;BA.debugLine="tbSep.NUSEPARACAO(i)	= elementData.Get(11)";
parent._tbsep.NUSEPARACAO /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (11)));
 //BA.debugLineNum = 2240;BA.debugLine="tbSep.QTDVOL(i)			= elementData.Get(14)";
parent._tbsep.QTDVOL /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (14)));
 //BA.debugLineNum = 2241;BA.debugLine="tbSep.CAIXA(i)			= elementData.Get(15)";
parent._tbsep.CAIXA /*String[]*/ [_i] = BA.ObjectToString(_elementdata.Get((int) (15)));
 //BA.debugLineNum = 2243;BA.debugLine="clv3.Add(CreateListItem( _";
parent.mostCurrent._clv3._add /*String*/ (_createlistitem(BA.ObjectToString(_elementdata.Get((int) (6))),BA.ObjectToString(_elementdata.Get((int) (5))),"Pedido: "+BA.ObjectToString(_elementdata.Get((int) (0)))+" - Prod: "+BA.ObjectToString(_elementdata.Get((int) (1))),"Dest: "+BA.ObjectToString(_elementdata.Get((int) (10)))+" | Qtde: "+BA.ObjectToString(_elementdata.Get((int) (3)))+" "+BA.ObjectToString(_elementdata.Get((int) (4))),parent.mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_elementdata.Get((int) (0)));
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
 //BA.debugLineNum = 2256;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2257;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 39:
//C
this.state = 40;
 //BA.debugLineNum = 2260;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2261;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 2262;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 2263;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 2264;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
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
 //BA.debugLineNum = 2269;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2270;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 //BA.debugLineNum = 2271;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("015401109",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 2272;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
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
 //BA.debugLineNum = 2275;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2277;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2278;BA.debugLine="If jExp.ErrorMessage.Contains(\"timeout\") Then";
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
 //BA.debugLineNum = 2279;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 50:
//C
this.state = 51;
 //BA.debugLineNum = 2281;BA.debugLine="Msgbox(\"Erro na conexão: \" & jExp.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jexp._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 51:
//C
this.state = 52;
;
 //BA.debugLineNum = 2283;BA.debugLine="jExp.Release";
_jexp._release /*String*/ ();
 if (true) break;

case 52:
//C
this.state = -1;
;
 //BA.debugLineNum = 2287;BA.debugLine="End Sub";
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
public static void  _jobdone(b4a.Wms.httpjob _jexp) throws Exception{
}
public static String  _btn1_click() throws Exception{
 //BA.debugLineNum = 2461;BA.debugLine="Sub btn1_Click";
 //BA.debugLineNum = 2479;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 //BA.debugLineNum = 2480;BA.debugLine="End Sub";
return "";
}
public static String  _btncamcancelar_click() throws Exception{
 //BA.debugLineNum = 929;BA.debugLine="Sub btnCamCancelar_Click";
 //BA.debugLineNum = 930;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 931;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 932;BA.debugLine="End Sub";
return "";
}
public static String  _btncancelar_click() throws Exception{
 //BA.debugLineNum = 925;BA.debugLine="Sub btnCancelar_Click";
 //BA.debugLineNum = 926;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 927;BA.debugLine="End Sub";
return "";
}
public static void  _btncega_click() throws Exception{
ResumableSub_btnCega_Click rsub = new ResumableSub_btnCega_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnCega_Click extends BA.ResumableSub {
public ResumableSub_btnCega_Click(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _pedorig = "";
String _cliente = "";
boolean _periodok = false;
long _cod = 0L;
long _codfound = 0L;
anywheresoftware.b4a.objects.collections.Map _lfins = null;
anywheresoftware.b4a.objects.collections.Map _rins = null;
anywheresoftware.b4a.objects.collections.Map _rini2 = null;
anywheresoftware.b4a.objects.collections.Map _res = null;
anywheresoftware.b4a.objects.collections.Map _rini = null;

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
 //BA.debugLineNum = 762;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 763;BA.debugLine="confScanMode = \"CEGA\"";
parent.mostCurrent._confscanmode = "CEGA";
 //BA.debugLineNum = 764;BA.debugLine="edtQtdScan.Visible = True";
parent.mostCurrent._edtqtdscan.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 765;BA.debugLine="If btnScanConcluir.IsInitialized Then btnScanConc";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._btnscanconcluir.IsInitialized()) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
parent.mostCurrent._btnscanconcluir.setVisible(anywheresoftware.b4a.keywords.Common.True);
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 766;BA.debugLine="Dim pedorig As String = \"\"";
_pedorig = "";
 //BA.debugLineNum = 767;BA.debugLine="Dim cliente As String = \"\"";
_cliente = "";
 //BA.debugLineNum = 768;BA.debugLine="If currentItem.IsInitialized Then";
if (true) break;

case 7:
//if
this.state = 10;
if (parent.mostCurrent._currentitem.IsInitialized()) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 769;BA.debugLine="pedorig = (\"\" & currentItem.Get(\"PEDORIG\")).Trim";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 770;BA.debugLine="cliente = (\"\" & currentItem.Get(\"CLIENTE\")).Trim";
_cliente = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("CLIENTE")))).trim();
 if (true) break;
;
 //BA.debugLineNum = 772;BA.debugLine="If pedorig = \"\" Then";

case 10:
//if
this.state = 13;
if ((_pedorig).equals("")) { 
this.state = 12;
}if (true) break;

case 12:
//C
this.state = 13;
 //BA.debugLineNum = 773;BA.debugLine="SafeMsg(\"Pedido sem PEDORIG.\", \"Wms\")";
_safemsg("Pedido sem PEDORIG.","Wms");
 //BA.debugLineNum = 774;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 775;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 13:
//C
this.state = 14;
;
 //BA.debugLineNum = 777;BA.debugLine="ProgressDialogShow2(\"Validando aprovação...\", Fal";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Validando aprovação..."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 778;BA.debugLine="Wait For (IsPeriodoAprovacaoAtivoNow) Complete (p";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _isperiodoaprovacaoativonow());
this.state = 52;
return;
case 52:
//C
this.state = 14;
_periodok = (Boolean) result[0];
;
 //BA.debugLineNum = 779;BA.debugLine="If periodOk Then";
if (true) break;

case 14:
//if
this.state = 28;
if (_periodok) { 
this.state = 16;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 780;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 781;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 782;BA.debugLine="Wait For (ResolveConfCodByPed(\"PEDIORIG\", pedori";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped("PEDIORIG",_pedorig));
this.state = 53;
return;
case 53:
//C
this.state = 17;
_codfound = (Long) result[0];
;
 //BA.debugLineNum = 783;BA.debugLine="cod = codFound";
_cod = _codfound;
 //BA.debugLineNum = 784;BA.debugLine="If cod <= 0 Then";
if (true) break;

case 17:
//if
this.state = 24;
if (_cod<=0) { 
this.state = 19;
}if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 785;BA.debugLine="Wait For (ResolveNextConfCod) Complete (cod As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolvenextconfcod());
this.state = 54;
return;
case 54:
//C
this.state = 20;
_cod = (Long) result[0];
;
 //BA.debugLineNum = 786;BA.debugLine="If cod > 0 Then";
if (true) break;

case 20:
//if
this.state = 23;
if (_cod>0) { 
this.state = 22;
}if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 787;BA.debugLine="Dim lfIns As Map";
_lfins = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 788;BA.debugLine="lfIns.Initialize";
_lfins.Initialize();
 //BA.debugLineNum = 789;BA.debugLine="lfIns.Put(\"PEDIORIG\", pedorig)";
_lfins.Put((Object)("PEDIORIG"),(Object)(_pedorig));
 //BA.debugLineNum = 790;BA.debugLine="lfIns.Put(\"CLIENTE\", (\"\" & currentItem.GetDefa";
_lfins.Put((Object)("CLIENTE"),(Object)((""+BA.ObjectToString(parent.mostCurrent._currentitem.GetDefault((Object)("CLIENTE"),(Object)("")))).trim()));
 //BA.debugLineNum = 791;BA.debugLine="lfIns.Put(\"SITUACAO\", \"Em Conferencia\")";
_lfins.Put((Object)("SITUACAO"),(Object)("Em Conferencia"));
 //BA.debugLineNum = 792;BA.debugLine="lfIns.Put(\"APROVCONF\", \"1\")";
_lfins.Put((Object)("APROVCONF"),(Object)("1"));
 //BA.debugLineNum = 793;BA.debugLine="lfIns.Put(\"NOMECONF\", GetNomeConf)";
_lfins.Put((Object)("NOMECONF"),(Object)(_getnomeconf()));
 //BA.debugLineNum = 794;BA.debugLine="Wait For (SaveAdConfWms(cod, lfIns)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lfins));
this.state = 55;
return;
case 55:
//C
this.state = 23;
_rins = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 if (true) break;

case 23:
//C
this.state = 24;
;
 if (true) break;
;
 //BA.debugLineNum = 797;BA.debugLine="If cod > 0 Then";

case 24:
//if
this.state = 27;
if (_cod>0) { 
this.state = 26;
}if (true) break;

case 26:
//C
this.state = 27;
 //BA.debugLineNum = 798;BA.debugLine="Wait For (UpdateAdConfWmsIniCon(cod)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _updateadconfwmsinicon(_cod));
this.state = 56;
return;
case 56:
//C
this.state = 27;
_rini2 = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 if (true) break;

case 27:
//C
this.state = 28;
;
 //BA.debugLineNum = 800;BA.debugLine="StartConfScan";
_startconfscan();
 //BA.debugLineNum = 801;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 28:
//C
this.state = 29;
;
 //BA.debugLineNum = 803;BA.debugLine="Wait For (EnsureConfAprovacaoCega(pedorig, client";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _ensureconfaprovacaocega(_pedorig,_cliente));
this.state = 57;
return;
case 57:
//C
this.state = 29;
_res = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 804;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 805;BA.debugLine="If res.IsInitialized = False Or res.GetDefault(\"O";
if (true) break;

case 29:
//if
this.state = 32;
if (_res.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_res.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 31;
}if (true) break;

case 31:
//C
this.state = 32;
 //BA.debugLineNum = 806;BA.debugLine="SafeMsg(\"Erro ao solicitar/verificar aprovação:";
_safemsg("Erro ao solicitar/verificar aprovação: "+BA.ObjectToString(_res.GetDefault((Object)("MSG"),(Object)(""))),"Wms");
 //BA.debugLineNum = 807;BA.debugLine="confScanMode = \"\"";
parent.mostCurrent._confscanmode = "";
 //BA.debugLineNum = 808;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 809;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 811;BA.debugLine="If res.GetDefault(\"APROVADO\", False) = False Then";

case 32:
//if
this.state = 35;
if ((_res.GetDefault((Object)("APROVADO"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 34;
}if (true) break;

case 34:
//C
this.state = 35;
 //BA.debugLineNum = 812;BA.debugLine="SafeMsg(\"Aguardando Aprovação para Conferência.\"";
_safemsg("Aguardando Aprovação para Conferência.","Wms");
 //BA.debugLineNum = 813;BA.debugLine="confScanMode = \"\"";
parent.mostCurrent._confscanmode = "";
 //BA.debugLineNum = 814;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 815;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 35:
//C
this.state = 36;
;
 //BA.debugLineNum = 817;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 818;BA.debugLine="Try";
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
 //BA.debugLineNum = 819;BA.debugLine="cod = res.GetDefault(\"COD\", 0)";
_cod = BA.ObjectToLongNumber(_res.GetDefault((Object)("COD"),(Object)(0)));
 if (true) break;

case 40:
//C
this.state = 41;
this.catchState = 0;
 //BA.debugLineNum = 821;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;
;
 //BA.debugLineNum = 823;BA.debugLine="If cod <= 0 Then";

case 41:
//if
this.state = 44;
this.catchState = 0;
if (_cod<=0) { 
this.state = 43;
}if (true) break;

case 43:
//C
this.state = 44;
 //BA.debugLineNum = 824;BA.debugLine="Wait For (ResolveConfCodByPed(\"PEDIORIG\", pedori";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped("PEDIORIG",_pedorig));
this.state = 58;
return;
case 58:
//C
this.state = 44;
_codfound = (Long) result[0];
;
 //BA.debugLineNum = 825;BA.debugLine="cod = codFound";
_cod = _codfound;
 if (true) break;
;
 //BA.debugLineNum = 827;BA.debugLine="If cod > 0 Then";

case 44:
//if
this.state = 51;
if (_cod>0) { 
this.state = 46;
}if (true) break;

case 46:
//C
this.state = 47;
 //BA.debugLineNum = 828;BA.debugLine="Wait For (UpdateAdConfWmsIniCon(cod)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _updateadconfwmsinicon(_cod));
this.state = 59;
return;
case 59:
//C
this.state = 47;
_rini = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 829;BA.debugLine="If rIni.IsInitialized = False Or rIni.GetDefault";
if (true) break;

case 47:
//if
this.state = 50;
if (_rini.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_rini.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 49;
}if (true) break;

case 49:
//C
this.state = 50;
 //BA.debugLineNum = 830;BA.debugLine="SafeMsg(\"Falha ao atualizar AD_CONFWMS (DHINICO";
_safemsg("Falha ao atualizar AD_CONFWMS (DHINICON): "+BA.ObjectToString(_rini.GetDefault((Object)("MSG"),(Object)(""))),"Wms");
 if (true) break;

case 50:
//C
this.state = 51;
;
 if (true) break;

case 51:
//C
this.state = -1;
;
 //BA.debugLineNum = 833;BA.debugLine="StartConfScan";
_startconfscan();
 //BA.debugLineNum = 834;BA.debugLine="End Sub";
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
public static String  _btndonevoltar_click() throws Exception{
 //BA.debugLineNum = 1452;BA.debugLine="Sub btnDoneVoltar_Click";
 //BA.debugLineNum = 1453;BA.debugLine="HideDoneModal";
_hidedonemodal();
 //BA.debugLineNum = 1454;BA.debugLine="If doneAction = \"CONF\" Then";
if ((mostCurrent._doneaction).equals("CONF")) { 
 //BA.debugLineNum = 1455;BA.debugLine="If tmrAutoOk.IsInitialized Then tmrAutoOk.Enable";
if (mostCurrent._tmrautook.IsInitialized()) { 
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 1456;BA.debugLine="If expectedQtyByProd.IsInitialized Then expected";
if (mostCurrent._expectedqtybyprod.IsInitialized()) { 
mostCurrent._expectedqtybyprod.Clear();};
 //BA.debugLineNum = 1457;BA.debugLine="If scannedQtyByProd.IsInitialized Then scannedQt";
if (mostCurrent._scannedqtybyprod.IsInitialized()) { 
mostCurrent._scannedqtybyprod.Clear();};
 //BA.debugLineNum = 1458;BA.debugLine="activePedOrig = \"\"";
mostCurrent._activepedorig = "";
 //BA.debugLineNum = 1459;BA.debugLine="expectedNunota = \"\"";
mostCurrent._expectednunota = "";
 //BA.debugLineNum = 1460;BA.debugLine="pendingHasScan = False";
_pendinghasscan = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1461;BA.debugLine="pendingNunotaSc = \"\"";
mostCurrent._pendingnunotasc = "";
 //BA.debugLineNum = 1462;BA.debugLine="pendingCodprodSc = \"\"";
mostCurrent._pendingcodprodsc = "";
 //BA.debugLineNum = 1463;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fa";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 1464;BA.debugLine="HideItensPanel";
_hideitenspanel();
 //BA.debugLineNum = 1465;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 1466;BA.debugLine="If pnlScan.IsInitialized Then pnlScan.Visible =";
if (mostCurrent._pnlscan.IsInitialized()) { 
mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 1467;BA.debugLine="UpdateScanInfo(\"\")";
_updatescaninfo("");
 //BA.debugLineNum = 1468;BA.debugLine="CallSubDelayed(Me, \"LoadPedidos\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"LoadPedidos");
 }else {
 //BA.debugLineNum = 1470;BA.debugLine="If pnlScan.IsInitialized And pnlScan.Visible The";
if (mostCurrent._pnlscan.IsInitialized() && mostCurrent._pnlscan.getVisible()) { 
mostCurrent._edtqr.RequestFocus();};
 };
 //BA.debugLineNum = 1472;BA.debugLine="doneAction = \"\"";
mostCurrent._doneaction = "";
 //BA.debugLineNum = 1473;BA.debugLine="End Sub";
return "";
}
public static String  _btnitens_click() throws Exception{
 //BA.debugLineNum = 852;BA.debugLine="Sub btnItens_Click";
 //BA.debugLineNum = 853;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 854;BA.debugLine="End Sub";
return "";
}
public static String  _btnitensfechar_click() throws Exception{
 //BA.debugLineNum = 1480;BA.debugLine="Sub btnItensFechar_Click";
 //BA.debugLineNum = 1481;BA.debugLine="HideItensPanel";
_hideitenspanel();
 //BA.debugLineNum = 1482;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 1483;BA.debugLine="End Sub";
return "";
}
public static String  _btnlistavoltar_click() throws Exception{
 //BA.debugLineNum = 308;BA.debugLine="Sub btnListaVoltar_Click";
 //BA.debugLineNum = 309;BA.debugLine="Activity.Finish";
mostCurrent._activity.Finish();
 //BA.debugLineNum = 310;BA.debugLine="End Sub";
return "";
}
public static String  _btnok_click() throws Exception{
int _vqtd = 0;
 //BA.debugLineNum = 2673;BA.debugLine="Sub btnOk_Click";
 //BA.debugLineNum = 2674;BA.debugLine="pnlPtin.Visible = False";
mostCurrent._pnlptin.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2675;BA.debugLine="Dim vQtd As Int";
_vqtd = 0;
 //BA.debugLineNum = 2676;BA.debugLine="vQtd = edtFrac.Text+edtCx.Text";
_vqtd = (int) ((double)(Double.parseDouble(mostCurrent._edtfrac.getText()))+(double)(Double.parseDouble(mostCurrent._edtcx.getText())));
 //BA.debugLineNum = 2677;BA.debugLine="envQtdVol(vQtd)";
_envqtdvol(_vqtd);
 //BA.debugLineNum = 2678;BA.debugLine="End Sub";
return "";
}
public static void  _btnscancancelar_click() throws Exception{
ResumableSub_btnScanCancelar_Click rsub = new ResumableSub_btnScanCancelar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnScanCancelar_Click extends BA.ResumableSub {
public ResumableSub_btnScanCancelar_Click(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _pedorig = "";
long _cod = 0L;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _ru = null;
anywheresoftware.b4a.objects.collections.List _keys = null;
String _k = "";
int _i = 0;
anywheresoftware.b4a.BA.IterableList group20;
int index20;
int groupLen20;
int step23;
int limit23;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 889;BA.debugLine="If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._tmrautook.IsInitialized()) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
parent.mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 890;BA.debugLine="Dim pedorig As String = \"\"";
_pedorig = "";
 //BA.debugLineNum = 891;BA.debugLine="If currentItem.IsInitialized Then pedorig = (\"\" &";
if (true) break;

case 7:
//if
this.state = 12;
if (parent.mostCurrent._currentitem.IsInitialized()) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 892;BA.debugLine="If pedorig <> \"\" Then DbResetScanned(pedorig)";
if (true) break;

case 13:
//if
this.state = 18;
if ((_pedorig).equals("") == false) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
_dbresetscanned(_pedorig);
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 893;BA.debugLine="If pedorig <> \"\" Then";
if (true) break;

case 19:
//if
this.state = 26;
if ((_pedorig).equals("") == false) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 894;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 895;BA.debugLine="Wait For (ResolveConfCodByPed(\"PEDIORIG\", pedori";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped("PEDIORIG",_pedorig));
this.state = 43;
return;
case 43:
//C
this.state = 22;
_cod = (Long) result[0];
;
 //BA.debugLineNum = 896;BA.debugLine="If cod > 0 Then";
if (true) break;

case 22:
//if
this.state = 25;
if (_cod>0) { 
this.state = 24;
}if (true) break;

case 24:
//C
this.state = 25;
 //BA.debugLineNum = 897;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 898;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 899;BA.debugLine="lf.Put(\"SITUACAO\", \"Aguardando Aprovação\")";
_lf.Put((Object)("SITUACAO"),(Object)("Aguardando Aprovação"));
 //BA.debugLineNum = 900;BA.debugLine="lf.Put(\"APROVCONF\", \"0\")";
_lf.Put((Object)("APROVCONF"),(Object)("0"));
 //BA.debugLineNum = 901;BA.debugLine="Wait For (SaveAdConfWms(cod, lf)) Complete (rU";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lf));
this.state = 44;
return;
case 44:
//C
this.state = 25;
_ru = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 if (true) break;

case 25:
//C
this.state = 26;
;
 if (true) break;
;
 //BA.debugLineNum = 904;BA.debugLine="If expectedQtyByProd.IsInitialized Then expectedQ";

case 26:
//if
this.state = 31;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()) { 
this.state = 28;
;}if (true) break;

case 28:
//C
this.state = 31;
parent.mostCurrent._expectedqtybyprod.Clear();
if (true) break;

case 31:
//C
this.state = 32;
;
 //BA.debugLineNum = 905;BA.debugLine="If scannedQtyByProd.IsInitialized Then";
if (true) break;

case 32:
//if
this.state = 42;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()) { 
this.state = 34;
}if (true) break;

case 34:
//C
this.state = 35;
 //BA.debugLineNum = 906;BA.debugLine="Dim keys As List";
_keys = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 907;BA.debugLine="keys.Initialize";
_keys.Initialize();
 //BA.debugLineNum = 908;BA.debugLine="For Each k As String In scannedQtyByProd.Keys";
if (true) break;

case 35:
//for
this.state = 38;
group20 = parent.mostCurrent._scannedqtybyprod.Keys();
index20 = 0;
groupLen20 = group20.getSize();
this.state = 45;
if (true) break;

case 45:
//C
this.state = 38;
if (index20 < groupLen20) {
this.state = 37;
_k = BA.ObjectToString(group20.Get(index20));}
if (true) break;

case 46:
//C
this.state = 45;
index20++;
if (true) break;

case 37:
//C
this.state = 46;
 //BA.debugLineNum = 909;BA.debugLine="keys.Add(k)";
_keys.Add((Object)(_k));
 if (true) break;
if (true) break;
;
 //BA.debugLineNum = 911;BA.debugLine="For i = 0 To keys.Size - 1";

case 38:
//for
this.state = 41;
step23 = 1;
limit23 = (int) (_keys.getSize()-1);
_i = (int) (0) ;
this.state = 47;
if (true) break;

case 47:
//C
this.state = 41;
if ((step23 > 0 && _i <= limit23) || (step23 < 0 && _i >= limit23)) this.state = 40;
if (true) break;

case 48:
//C
this.state = 47;
_i = ((int)(0 + _i + step23)) ;
if (true) break;

case 40:
//C
this.state = 48;
 //BA.debugLineNum = 912;BA.debugLine="scannedQtyByProd.Put(keys.Get(i), 0.0)";
parent.mostCurrent._scannedqtybyprod.Put(_keys.Get(_i),(Object)(0.0));
 if (true) break;
if (true) break;

case 41:
//C
this.state = 42;
;
 if (true) break;

case 42:
//C
this.state = -1;
;
 //BA.debugLineNum = 915;BA.debugLine="activePedOrig = \"\"";
parent.mostCurrent._activepedorig = "";
 //BA.debugLineNum = 916;BA.debugLine="expectedNunota = \"\"";
parent.mostCurrent._expectednunota = "";
 //BA.debugLineNum = 917;BA.debugLine="pendingHasScan = False";
parent._pendinghasscan = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 918;BA.debugLine="pendingNunotaSc = \"\"";
parent.mostCurrent._pendingnunotasc = "";
 //BA.debugLineNum = 919;BA.debugLine="pendingCodprodSc = \"\"";
parent.mostCurrent._pendingcodprodsc = "";
 //BA.debugLineNum = 920;BA.debugLine="pnlScan.Visible = False";
parent.mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 921;BA.debugLine="HideItensPanel";
_hideitenspanel();
 //BA.debugLineNum = 922;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 923;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _btnscanconcluir_click() throws Exception{
 //BA.debugLineNum = 987;BA.debugLine="Sub btnScanConcluir_Click";
 //BA.debugLineNum = 988;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 989;BA.debugLine="End Sub";
return "";
}
public static void  _btnscanfinalizar_click() throws Exception{
ResumableSub_btnScanFinalizar_Click rsub = new ResumableSub_btnScanFinalizar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnScanFinalizar_Click extends BA.ResumableSub {
public ResumableSub_btnScanFinalizar_Click(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
boolean _ok = false;
String _pedorig = "";
long _cod = 0L;
long _codfound = 0L;
anywheresoftware.b4a.objects.collections.Map _rfim = null;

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
 //BA.debugLineNum = 992;BA.debugLine="If currentItem.IsInitialized = False Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 993;BA.debugLine="If scanBusy Then Return";
if (true) break;

case 7:
//if
this.state = 12;
if (parent._scanbusy) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) return ;
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 994;BA.debugLine="scanBusy = True";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 995;BA.debugLine="Try";
if (true) break;

case 13:
//try
this.state = 37;
this.catchState = 36;
this.state = 15;
if (true) break;

case 15:
//C
this.state = 16;
this.catchState = 36;
 //BA.debugLineNum = 996;BA.debugLine="ProgressDialogShow2(\"Verificando dados do pedido";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Verificando dados do pedido..."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 997;BA.debugLine="Wait For (VerifyConferenceComplete) Complete (ok";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _verifyconferencecomplete());
this.state = 38;
return;
case 38:
//C
this.state = 16;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 998;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 999;BA.debugLine="If ok Then";
if (true) break;

case 16:
//if
this.state = 34;
if (_ok) { 
this.state = 18;
}else {
this.state = 33;
}if (true) break;

case 18:
//C
this.state = 19;
 //BA.debugLineNum = 1000;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 1001;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 1002;BA.debugLine="If pedorig <> \"\" Then";
if (true) break;

case 19:
//if
this.state = 22;
if ((_pedorig).equals("") == false) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 1003;BA.debugLine="Wait For (ResolveConfCodByPed(\"PEDIORIG\", pedo";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped("PEDIORIG",_pedorig));
this.state = 39;
return;
case 39:
//C
this.state = 22;
_codfound = (Long) result[0];
;
 //BA.debugLineNum = 1004;BA.debugLine="cod = codFound";
_cod = _codfound;
 if (true) break;
;
 //BA.debugLineNum = 1006;BA.debugLine="If cod > 0 Then";

case 22:
//if
this.state = 31;
if (_cod>0) { 
this.state = 24;
}else {
this.state = 30;
}if (true) break;

case 24:
//C
this.state = 25;
 //BA.debugLineNum = 1007;BA.debugLine="Wait For (UpdateAdConfWmsFimCon(cod)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _updateadconfwmsfimcon(_cod));
this.state = 40;
return;
case 40:
//C
this.state = 25;
_rfim = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1008;BA.debugLine="If rFim.IsInitialized = False Or rFim.GetDefau";
if (true) break;

case 25:
//if
this.state = 28;
if (_rfim.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_rfim.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 27;
}if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 1009;BA.debugLine="SafeMsg(\"Conferência concluída, mas falhou ao";
_safemsg("Conferência concluída, mas falhou ao atualizar AD_CONFWMS: "+BA.ObjectToString(_rfim.GetDefault((Object)("MSG"),(Object)(""))),"Wms");
 if (true) break;

case 28:
//C
this.state = 31;
;
 if (true) break;

case 30:
//C
this.state = 31;
 //BA.debugLineNum = 1012;BA.debugLine="SafeMsg(\"Conferência concluída, mas não foi po";
_safemsg("Conferência concluída, mas não foi possível localizar o registro em AD_CONFWMS.","Wms");
 if (true) break;

case 31:
//C
this.state = 34;
;
 //BA.debugLineNum = 1014;BA.debugLine="ShowMessageModal(\"CONFERÊNCIA CONCLUÍDA COM SUC";
_showmessagemodal("CONFERÊNCIA CONCLUÍDA COM SUCESSO!",anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)),"CONF");
 if (true) break;

case 33:
//C
this.state = 34;
 //BA.debugLineNum = 1016;BA.debugLine="ShowMessageModal(\"Ainda existem itens pendentes";
_showmessagemodal("Ainda existem itens pendentes.",anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)),"ITEM");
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
 //BA.debugLineNum = 1019;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1020;BA.debugLine="Msgbox(\"Erro: \" & LastException.Message, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 37:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1022;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1023;BA.debugLine="End Sub";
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
public static void  _btnscanok_click() throws Exception{
ResumableSub_btnScanOk_Click rsub = new ResumableSub_btnScanOk_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnScanOk_Click extends BA.ResumableSub {
public ResumableSub_btnScanOk_Click(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _code = "";
anywheresoftware.b4a.objects.collections.Map _parsed = null;
String _codprodsc = "";
double _quantfromcode = 0;
boolean _parsedok = false;
double _quantsc = 0;
String _qtdtxt = "";
String _pedorig = "";
double _expcache = 0;
double _exp = 0;
double _expected = 0;
double _scanned = 0;
double _remaining = 0;
double _addqty = 0;
double _newscanned = 0;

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
 //BA.debugLineNum = 1026;BA.debugLine="If currentItem.IsInitialized = False Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 1027;BA.debugLine="If scanBusy Then Return";
if (true) break;

case 7:
//if
this.state = 12;
if (parent._scanbusy) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) return ;
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1028;BA.debugLine="scanBusy = True";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 1029;BA.debugLine="If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled";
if (true) break;

case 13:
//if
this.state = 18;
if (parent.mostCurrent._tmrautook.IsInitialized()) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
parent.mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1030;BA.debugLine="Try";
if (true) break;

case 19:
//try
this.state = 151;
this.catchState = 150;
this.state = 21;
if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 150;
 //BA.debugLineNum = 1031;BA.debugLine="Dim code As String = edtQr.Text.Trim";
_code = parent.mostCurrent._edtqr.getText().trim();
 //BA.debugLineNum = 1032;BA.debugLine="If code.Length = 0 Then";
if (true) break;

case 22:
//if
this.state = 25;
if (_code.length()==0) { 
this.state = 24;
}if (true) break;

case 24:
//C
this.state = 25;
 //BA.debugLineNum = 1033;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1034;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 1036;BA.debugLine="Dim parsed As Map = ParseProdQty(code)";
_parsed = new anywheresoftware.b4a.objects.collections.Map();
_parsed = _parseprodqty(_code);
 //BA.debugLineNum = 1037;BA.debugLine="Dim codprodSc As String = NormalizeNum(parsed.Ge";
_codprodsc = _normalizenum(_parsed.GetDefault((Object)("CODPROD"),(Object)("")));
 //BA.debugLineNum = 1038;BA.debugLine="Dim quantFromCode As Double = parsed.GetDefault(";
_quantfromcode = (double)(BA.ObjectToNumber(_parsed.GetDefault((Object)("QUANT"),(Object)(0.0))));
 //BA.debugLineNum = 1039;BA.debugLine="Dim parsedOk As Boolean = (codprodSc <> \"\")";
_parsedok = ((_codprodsc).equals("") == false);
 //BA.debugLineNum = 1040;BA.debugLine="If parsedOk = False Then";
if (true) break;

case 26:
//if
this.state = 35;
if (_parsedok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 28;
}if (true) break;

case 28:
//C
this.state = 29;
 //BA.debugLineNum = 1041;BA.debugLine="If IsNumber(code) Then";
if (true) break;

case 29:
//if
this.state = 34;
if (anywheresoftware.b4a.keywords.Common.IsNumber(_code)) { 
this.state = 31;
}else {
this.state = 33;
}if (true) break;

case 31:
//C
this.state = 34;
 //BA.debugLineNum = 1042;BA.debugLine="codprodSc = NormalizeNum(code)";
_codprodsc = _normalizenum((Object)(_code));
 //BA.debugLineNum = 1043;BA.debugLine="quantFromCode = 0";
_quantfromcode = 0;
 if (true) break;

case 33:
//C
this.state = 34;
 //BA.debugLineNum = 1045;BA.debugLine="ToastMessageShow(\"Leitura inválida. Esperado:";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Leitura inválida. Esperado: CODPRODQQUANT (ex: 12045677Q12)"),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1046;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1047;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1048;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1049;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 34:
//C
this.state = 35;
;
 if (true) break;

case 35:
//C
this.state = 36;
;
 //BA.debugLineNum = 1053;BA.debugLine="Dim quantSc As Double";
_quantsc = 0;
 //BA.debugLineNum = 1054;BA.debugLine="If confScanMode = \"CEGA\" Then";
if (true) break;

case 36:
//if
this.state = 58;
if ((parent.mostCurrent._confscanmode).equals("CEGA")) { 
this.state = 38;
}else {
this.state = 51;
}if (true) break;

case 38:
//C
this.state = 39;
 //BA.debugLineNum = 1055;BA.debugLine="Dim qtdTxt As String = edtQtdScan.Text.Trim.Rep";
_qtdtxt = parent.mostCurrent._edtqtdscan.getText().trim().replace(",",".");
 //BA.debugLineNum = 1056;BA.debugLine="If qtdTxt.Length = 0 Then";
if (true) break;

case 39:
//if
this.state = 42;
if (_qtdtxt.length()==0) { 
this.state = 41;
}if (true) break;

case 41:
//C
this.state = 42;
 //BA.debugLineNum = 1057;BA.debugLine="ApplyCegaScanCode(code)";
_applycegascancode(_code);
 //BA.debugLineNum = 1058;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1059;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 1061;BA.debugLine="If IsNumber(qtdTxt) = False Then";

case 42:
//if
this.state = 45;
if (anywheresoftware.b4a.keywords.Common.IsNumber(_qtdtxt)==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 44;
}if (true) break;

case 44:
//C
this.state = 45;
 //BA.debugLineNum = 1062;BA.debugLine="ToastMessageShow(\"Quantidade inválida.\", False";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Quantidade inválida."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1063;BA.debugLine="edtQtdScan.RequestFocus";
parent.mostCurrent._edtqtdscan.RequestFocus();
 //BA.debugLineNum = 1064;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1065;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 45:
//C
this.state = 46;
;
 //BA.debugLineNum = 1067;BA.debugLine="quantSc = qtdTxt";
_quantsc = (double)(Double.parseDouble(_qtdtxt));
 //BA.debugLineNum = 1068;BA.debugLine="If quantSc <= 0 Then";
if (true) break;

case 46:
//if
this.state = 49;
if (_quantsc<=0) { 
this.state = 48;
}if (true) break;

case 48:
//C
this.state = 49;
 //BA.debugLineNum = 1069;BA.debugLine="ToastMessageShow(\"Quantidade inválida.\", False";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Quantidade inválida."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1070;BA.debugLine="edtQtdScan.RequestFocus";
parent.mostCurrent._edtqtdscan.RequestFocus();
 //BA.debugLineNum = 1071;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1072;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 49:
//C
this.state = 58;
;
 if (true) break;

case 51:
//C
this.state = 52;
 //BA.debugLineNum = 1075;BA.debugLine="If quantFromCode > 0 Then";
if (true) break;

case 52:
//if
this.state = 57;
if (_quantfromcode>0) { 
this.state = 54;
}else {
this.state = 56;
}if (true) break;

case 54:
//C
this.state = 57;
 //BA.debugLineNum = 1076;BA.debugLine="quantSc = quantFromCode";
_quantsc = _quantfromcode;
 if (true) break;

case 56:
//C
this.state = 57;
 //BA.debugLineNum = 1078;BA.debugLine="quantSc = 1";
_quantsc = 1;
 if (true) break;

case 57:
//C
this.state = 58;
;
 if (true) break;

case 58:
//C
this.state = 59;
;
 //BA.debugLineNum = 1082;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"P";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 1083;BA.debugLine="If pedorig = \"\" Then";
if (true) break;

case 59:
//if
this.state = 62;
if ((_pedorig).equals("")) { 
this.state = 61;
}if (true) break;

case 61:
//C
this.state = 62;
 //BA.debugLineNum = 1084;BA.debugLine="ToastMessageShow(\"Pedido sem PEDORIG.\", True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Pedido sem PEDORIG."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1085;BA.debugLine="pnlScan.Visible = False";
parent.mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1086;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 1087;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1088;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 1090;BA.debugLine="If activePedOrig <> pedorig Then";

case 62:
//if
this.state = 85;
if ((parent.mostCurrent._activepedorig).equals(_pedorig) == false) { 
this.state = 64;
}if (true) break;

case 64:
//C
this.state = 65;
 //BA.debugLineNum = 1091;BA.debugLine="If DbLoadPedido(pedorig) = False Then";
if (true) break;

case 65:
//if
this.state = 84;
if (_dbloadpedido(_pedorig)==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 67;
}if (true) break;

case 67:
//C
this.state = 68;
 //BA.debugLineNum = 1092;BA.debugLine="activePedOrig = pedorig";
parent.mostCurrent._activepedorig = _pedorig;
 //BA.debugLineNum = 1093;BA.debugLine="If expectedQtyByProd.IsInitialized Then expect";
if (true) break;

case 68:
//if
this.state = 75;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()) { 
this.state = 70;
;}
else {
this.state = 72;
;}if (true) break;

case 70:
//C
this.state = 75;
parent.mostCurrent._expectedqtybyprod.Clear();
if (true) break;

case 72:
//C
this.state = 75;
parent.mostCurrent._expectedqtybyprod.Initialize();
if (true) break;

case 75:
//C
this.state = 76;
;
 //BA.debugLineNum = 1094;BA.debugLine="If scannedQtyByProd.IsInitialized Then scanned";
if (true) break;

case 76:
//if
this.state = 83;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()) { 
this.state = 78;
;}
else {
this.state = 80;
;}if (true) break;

case 78:
//C
this.state = 83;
parent.mostCurrent._scannedqtybyprod.Clear();
if (true) break;

case 80:
//C
this.state = 83;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 83:
//C
this.state = 84;
;
 if (true) break;

case 84:
//C
this.state = 85;
;
 if (true) break;
;
 //BA.debugLineNum = 1097;BA.debugLine="If expectedQtyByProd.IsInitialized = False Then";

case 85:
//if
this.state = 90;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 87;
;}if (true) break;

case 87:
//C
this.state = 90;
parent.mostCurrent._expectedqtybyprod.Initialize();
if (true) break;

case 90:
//C
this.state = 91;
;
 //BA.debugLineNum = 1098;BA.debugLine="If scannedQtyByProd.IsInitialized = False Then s";
if (true) break;

case 91:
//if
this.state = 96;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 93;
;}if (true) break;

case 93:
//C
this.state = 96;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 96:
//C
this.state = 97;
;
 //BA.debugLineNum = 1100;BA.debugLine="If expectedQtyByProd.ContainsKey(codprodSc) = Fa";
if (true) break;

case 97:
//if
this.state = 125;
if (parent.mostCurrent._expectedqtybyprod.ContainsKey((Object)(_codprodsc))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 99;
}if (true) break;

case 99:
//C
this.state = 100;
 //BA.debugLineNum = 1101;BA.debugLine="Dim expCache As Double = DbGetExpectedQty(pedor";
_expcache = _dbgetexpectedqty(_pedorig,_codprodsc);
 //BA.debugLineNum = 1102;BA.debugLine="If expCache > 0 Then";
if (true) break;

case 100:
//if
this.state = 124;
if (_expcache>0) { 
this.state = 102;
}else {
this.state = 104;
}if (true) break;

case 102:
//C
this.state = 124;
 //BA.debugLineNum = 1103;BA.debugLine="expectedQtyByProd.Put(codprodSc, expCache)";
parent.mostCurrent._expectedqtybyprod.Put((Object)(_codprodsc),(Object)(_expcache));
 //BA.debugLineNum = 1104;BA.debugLine="scannedQtyByProd.Put(codprodSc, DbGetScannedQt";
parent.mostCurrent._scannedqtybyprod.Put((Object)(_codprodsc),(Object)(_dbgetscannedqty(_pedorig,_codprodsc)));
 if (true) break;

case 104:
//C
this.state = 105;
 //BA.debugLineNum = 1106;BA.debugLine="Wait For (ResolveExpectedQtyByPedOrigCodProd(p";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveexpectedqtybypedorigcodprod(_pedorig,_codprodsc));
this.state = 152;
return;
case 152:
//C
this.state = 105;
_exp = (Double) result[0];
;
 //BA.debugLineNum = 1107;BA.debugLine="If exp < 0 Then";
if (true) break;

case 105:
//if
this.state = 108;
if (_exp<0) { 
this.state = 107;
}if (true) break;

case 107:
//C
this.state = 108;
 //BA.debugLineNum = 1108;BA.debugLine="Msgbox(\"Erro ao consultar itens no Sankhya: \"";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao consultar itens no Sankhya: "+parent.mostCurrent._lastresolveerrormsg),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 1109;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1110;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1111;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 1113;BA.debugLine="If exp = 0 Then";

case 108:
//if
this.state = 117;
if (_exp==0) { 
this.state = 110;
}if (true) break;

case 110:
//C
this.state = 111;
 //BA.debugLineNum = 1114;BA.debugLine="ToastMessageShow(\"O produto \" & codprodSc & \"";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("O produto "+_codprodsc+" não pertence a esse pedido. 12045677Q12"),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1115;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1116;BA.debugLine="edtQtdScan.Text = \"\"";
parent.mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1117;BA.debugLine="If confScanMode = \"CEGA\" Then";
if (true) break;

case 111:
//if
this.state = 116;
if ((parent.mostCurrent._confscanmode).equals("CEGA")) { 
this.state = 113;
}else {
this.state = 115;
}if (true) break;

case 113:
//C
this.state = 116;
 //BA.debugLineNum = 1118;BA.debugLine="edtQtdScan.RequestFocus";
parent.mostCurrent._edtqtdscan.RequestFocus();
 if (true) break;

case 115:
//C
this.state = 116;
 //BA.debugLineNum = 1120;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 if (true) break;

case 116:
//C
this.state = 117;
;
 //BA.debugLineNum = 1122;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1123;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 117:
//C
this.state = 118;
;
 //BA.debugLineNum = 1125;BA.debugLine="expectedQtyByProd.Put(codprodSc, exp)";
parent.mostCurrent._expectedqtybyprod.Put((Object)(_codprodsc),(Object)(_exp));
 //BA.debugLineNum = 1126;BA.debugLine="If scannedQtyByProd.ContainsKey(codprodSc) = F";
if (true) break;

case 118:
//if
this.state = 123;
if (parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_codprodsc))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 120;
;}if (true) break;

case 120:
//C
this.state = 123;
parent.mostCurrent._scannedqtybyprod.Put((Object)(_codprodsc),(Object)(0.0));
if (true) break;

case 123:
//C
this.state = 124;
;
 //BA.debugLineNum = 1127;BA.debugLine="DbUpsertExpected(pedorig, codprodSc, exp)";
_dbupsertexpected(_pedorig,_codprodsc,_exp);
 if (true) break;

case 124:
//C
this.state = 125;
;
 if (true) break;

case 125:
//C
this.state = 126;
;
 //BA.debugLineNum = 1131;BA.debugLine="Dim expected As Double = ToDouble(expectedQtyByP";
_expected = _todouble(parent.mostCurrent._expectedqtybyprod.Get((Object)(_codprodsc)));
 //BA.debugLineNum = 1132;BA.debugLine="Dim scanned As Double = 0";
_scanned = 0;
 //BA.debugLineNum = 1133;BA.debugLine="If scannedQtyByProd.IsInitialized And scannedQty";
if (true) break;

case 126:
//if
this.state = 131;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized() && parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_codprodsc))) { 
this.state = 128;
;}if (true) break;

case 128:
//C
this.state = 131;
_scanned = _todouble(parent.mostCurrent._scannedqtybyprod.Get((Object)(_codprodsc)));
if (true) break;

case 131:
//C
this.state = 132;
;
 //BA.debugLineNum = 1134;BA.debugLine="Dim remaining As Double = expected - scanned";
_remaining = _expected-_scanned;
 //BA.debugLineNum = 1135;BA.debugLine="If remaining <= 0 Then";
if (true) break;

case 132:
//if
this.state = 135;
if (_remaining<=0) { 
this.state = 134;
}if (true) break;

case 134:
//C
this.state = 135;
 //BA.debugLineNum = 1136;BA.debugLine="ShowMessageModal(\"PRODUTO \" & codprodSc & \" JÁ";
_showmessagemodal("PRODUTO "+_codprodsc+" JÁ ESTÁ NO TOTAL.",anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)),"ITEM");
 //BA.debugLineNum = 1137;BA.debugLine="UpdateScanInfo(codprodSc)";
_updatescaninfo(_codprodsc);
 //BA.debugLineNum = 1138;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1139;BA.debugLine="edtQtdScan.Text = \"\"";
parent.mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1140;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 1141;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1142;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 1145;BA.debugLine="If quantSc > remaining + 0.000001 Then";

case 135:
//if
this.state = 144;
if (_quantsc>_remaining+0.000001) { 
this.state = 137;
}if (true) break;

case 137:
//C
this.state = 138;
 //BA.debugLineNum = 1146;BA.debugLine="ShowMessageModal(\"QUANTIDADE MAIOR QUE O NECESS";
_showmessagemodal("QUANTIDADE MAIOR QUE O NECESSÁRIO."+anywheresoftware.b4a.keywords.Common.CRLF+"RESTANTE: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_remaining,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)),"ITEM");
 //BA.debugLineNum = 1147;BA.debugLine="If confScanMode = \"CEGA\" Then";
if (true) break;

case 138:
//if
this.state = 143;
if ((parent.mostCurrent._confscanmode).equals("CEGA")) { 
this.state = 140;
}else {
this.state = 142;
}if (true) break;

case 140:
//C
this.state = 143;
 //BA.debugLineNum = 1148;BA.debugLine="edtQtdScan.RequestFocus";
parent.mostCurrent._edtqtdscan.RequestFocus();
 if (true) break;

case 142:
//C
this.state = 143;
 //BA.debugLineNum = 1150;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1151;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 if (true) break;

case 143:
//C
this.state = 144;
;
 //BA.debugLineNum = 1153;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1154;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 144:
//C
this.state = 145;
;
 //BA.debugLineNum = 1157;BA.debugLine="Dim addQty As Double = quantSc";
_addqty = _quantsc;
 //BA.debugLineNum = 1158;BA.debugLine="Dim newScanned As Double = scanned + addQty";
_newscanned = _scanned+_addqty;
 //BA.debugLineNum = 1159;BA.debugLine="scannedQtyByProd.Put(codprodSc, newScanned)";
parent.mostCurrent._scannedqtybyprod.Put((Object)(_codprodsc),(Object)(_newscanned));
 //BA.debugLineNum = 1160;BA.debugLine="DbSetScanned(pedorig, codprodSc, newScanned)";
_dbsetscanned(_pedorig,_codprodsc,_newscanned);
 //BA.debugLineNum = 1161;BA.debugLine="UpdateScanInfo(codprodSc)";
_updatescaninfo(_codprodsc);
 //BA.debugLineNum = 1163;BA.debugLine="If newScanned + 0.000001 >= expected Then";
if (true) break;

case 145:
//if
this.state = 148;
if (_newscanned+0.000001>=_expected) { 
this.state = 147;
}if (true) break;

case 147:
//C
this.state = 148;
 //BA.debugLineNum = 1164;BA.debugLine="ShowMessageModal(\"PRODUTO \" & codprodSc & \" ATI";
_showmessagemodal("PRODUTO "+_codprodsc+" ATINGIU O TOTAL.",anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)),"ITEM");
 if (true) break;

case 148:
//C
this.state = 151;
;
 //BA.debugLineNum = 1167;BA.debugLine="pendingHasScan = False";
parent._pendinghasscan = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1168;BA.debugLine="pendingNunotaSc = \"\"";
parent.mostCurrent._pendingnunotasc = "";
 //BA.debugLineNum = 1169;BA.debugLine="pendingCodprodSc = \"\"";
parent.mostCurrent._pendingcodprodsc = "";
 //BA.debugLineNum = 1170;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1171;BA.debugLine="edtQtdScan.Text = \"\"";
parent.mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1173;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 if (true) break;

case 150:
//C
this.state = 151;
this.catchState = 0;
 //BA.debugLineNum = 1175;BA.debugLine="Msgbox(\"Erro: \" & LastException.Message, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 151:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1177;BA.debugLine="scanBusy = False";
parent._scanbusy = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1178;BA.debugLine="End Sub";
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
public static String  _btnscanvoltar_click() throws Exception{
 //BA.debugLineNum = 882;BA.debugLine="Sub btnScanVoltar_Click";
 //BA.debugLineNum = 883;BA.debugLine="If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled";
if (mostCurrent._tmrautook.IsInitialized()) { 
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 884;BA.debugLine="pnlScan.Visible = False";
mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 885;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 886;BA.debugLine="End Sub";
return "";
}
public static String  _btnuma_click() throws Exception{
 //BA.debugLineNum = 753;BA.debugLine="Sub btnUma_Click";
 //BA.debugLineNum = 754;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 755;BA.debugLine="confScanMode = \"UMA\"";
mostCurrent._confscanmode = "UMA";
 //BA.debugLineNum = 756;BA.debugLine="edtQtdScan.Visible = False";
mostCurrent._edtqtdscan.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 757;BA.debugLine="If btnScanConcluir.IsInitialized Then btnScanConc";
if (mostCurrent._btnscanconcluir.IsInitialized()) { 
mostCurrent._btnscanconcluir.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 758;BA.debugLine="StartConfScan";
_startconfscan();
 //BA.debugLineNum = 759;BA.debugLine="End Sub";
return "";
}
public static String  _camscan_result_found(String _retval) throws Exception{
String _code = "";
 //BA.debugLineNum = 934;BA.debugLine="Sub camScan_result_found(retval As String)";
 //BA.debugLineNum = 935;BA.debugLine="HideCamScanner";
_hidecamscanner();
 //BA.debugLineNum = 936;BA.debugLine="If retval = Null Then";
if (_retval== null) { 
 //BA.debugLineNum = 937;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 938;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 940;BA.debugLine="Dim code As String = retval.Trim";
_code = _retval.trim();
 //BA.debugLineNum = 941;BA.debugLine="If code.Length = 0 Then";
if (_code.length()==0) { 
 //BA.debugLineNum = 942;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 943;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 945;BA.debugLine="If confScanMode = \"CEGA\" Then";
if ((mostCurrent._confscanmode).equals("CEGA")) { 
 //BA.debugLineNum = 946;BA.debugLine="pnlScan.Visible = True";
mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 947;BA.debugLine="pnlScan.BringToFront";
mostCurrent._pnlscan.BringToFront();
 //BA.debugLineNum = 948;BA.debugLine="edtQr.Text = code";
mostCurrent._edtqr.setText(BA.ObjectToCharSequence(_code));
 //BA.debugLineNum = 949;BA.debugLine="edtQtdScan.Text = \"\"";
mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 950;BA.debugLine="CallSubDelayed(Me, \"CegaPrefillFromQr\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"CegaPrefillFromQr");
 //BA.debugLineNum = 951;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 953;BA.debugLine="edtQr.Text = code";
mostCurrent._edtqr.setText(BA.ObjectToCharSequence(_code));
 //BA.debugLineNum = 954;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 955;BA.debugLine="End Sub";
return "";
}
public static String  _cegaprefillfromqr() throws Exception{
String _code = "";
 //BA.debugLineNum = 1696;BA.debugLine="Sub CegaPrefillFromQr";
 //BA.debugLineNum = 1697;BA.debugLine="If confScanMode <> \"CEGA\" Then Return";
if ((mostCurrent._confscanmode).equals("CEGA") == false) { 
if (true) return "";};
 //BA.debugLineNum = 1698;BA.debugLine="If pnlScan.IsInitialized = False Or pnlScan.Visib";
if (mostCurrent._pnlscan.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || mostCurrent._pnlscan.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 1699;BA.debugLine="Dim code As String = edtQr.Text.Trim";
_code = mostCurrent._edtqr.getText().trim();
 //BA.debugLineNum = 1700;BA.debugLine="If code.Length = 0 Then Return";
if (_code.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 1701;BA.debugLine="edtQtdScan.Text = \"\"";
mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1702;BA.debugLine="ApplyCegaScanCode(code)";
_applycegascancode(_code);
 //BA.debugLineNum = 1703;BA.debugLine="End Sub";
return "";
}
public static String  _closechoicemodal() throws Exception{
 //BA.debugLineNum = 719;BA.debugLine="Private Sub CloseChoiceModal";
 //BA.debugLineNum = 720;BA.debugLine="If pnlChoice.IsInitialized Then pnlChoice.Visible";
if (mostCurrent._pnlchoice.IsInitialized()) { 
mostCurrent._pnlchoice.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 721;BA.debugLine="If pnlChoiceOverlay.IsInitialized Then pnlChoiceO";
if (mostCurrent._pnlchoiceoverlay.IsInitialized()) { 
mostCurrent._pnlchoiceoverlay.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 722;BA.debugLine="End Sub";
return "";
}
public static String  _clv3_itemclick(int _index,Object _value) throws Exception{
String[] _opcao = null;
anywheresoftware.b4a.objects.collections.List _r = null;
com.maximus.id.id _x = null;
int _m = 0;
int _vcx = 0;
 //BA.debugLineNum = 2370;BA.debugLine="Sub clv3_ItemClick(Index As Int, Value As Object)";
 //BA.debugLineNum = 2371;BA.debugLine="If Index < 0 Or Index > tbSep.NUNOTA.Length - 1 T";
if (_index<0 || _index>_tbsep.NUNOTA /*String[]*/ .length-1) { 
if (true) return "";};
 //BA.debugLineNum = 2373;BA.debugLine="Status  = tbSep.DESCR_SITUACAO(Index)";
_status = _tbsep.DESCR_SITUACAO /*String[]*/ [_index];
 //BA.debugLineNum = 2374;BA.debugLine="GEnd 	= tbSep.DEST(Index)";
_gend = _tbsep.DEST /*String[]*/ [_index];
 //BA.debugLineNum = 2375;BA.debugLine="GNunota = tbSep.NUNOTA(Index)";
_gnunota = (int)(Double.parseDouble(_tbsep.NUNOTA /*String[]*/ [_index]));
 //BA.debugLineNum = 2376;BA.debugLine="GNuconf = tbSep.NUCONFERENCIA(Index)";
_gnuconf = (int)(Double.parseDouble(_tbsep.NUCONFERENCIA /*String[]*/ [_index]));
 //BA.debugLineNum = 2377;BA.debugLine="GNuSep  = tbSep.NUSEPARACAO(Index)";
_gnusep = (int)(Double.parseDouble(_tbsep.NUSEPARACAO /*String[]*/ [_index]));
 //BA.debugLineNum = 2383;BA.debugLine="Dim Opcao() As String";
_opcao = new String[(int) (0)];
java.util.Arrays.fill(_opcao,"");
 //BA.debugLineNum = 2385;BA.debugLine="Opcao = Array As String(\"Iniciar Conferência\",\"";
_opcao = new String[]{"Iniciar Conferência","Conferência","Enviar para Doca","Ver itens","Informar Volumes","Atualizar Lista"};
 //BA.debugLineNum = 2387;BA.debugLine="Dim r As List";
_r = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2388;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 2389;BA.debugLine="r.AddAll(Opcao)";
_r.AddAll(anywheresoftware.b4a.keywords.Common.ArrayToList(_opcao));
 //BA.debugLineNum = 2391;BA.debugLine="Dim x As id";
_x = new com.maximus.id.id();
 //BA.debugLineNum = 2392;BA.debugLine="Dim m As Int";
_m = 0;
 //BA.debugLineNum = 2394;BA.debugLine="m = x.InputList1(r,\"SELECIONE UMA OPÇÃO\")";
_m = _x.InputList1(_r,"SELECIONE UMA OPÇÃO",mostCurrent.activityBA);
 //BA.debugLineNum = 2397;BA.debugLine="If m = 0 And Status.Trim = \"Aguardando conferen";
if (_m==0 && (_status.trim()).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 2399;BA.debugLine="IniFinConf(1)";
_inifinconf((int) (1));
 };
 //BA.debugLineNum = 2402;BA.debugLine="If m = 1 And (Status.Trim = \"Em processo de con";
if (_m==1 && ((_status.trim()).equals("Em processo de conferencia") || (_status.trim()).equals("Conferencia com divergencia"))) { 
 //BA.debugLineNum = 2403;BA.debugLine="StartActivity(modConfProduto)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconfproduto.getObject()));
 };
 //BA.debugLineNum = 2406;BA.debugLine="If m = 2 And Status.Trim = \"Separação Concluida";
if (_m==2 && (_status.trim()).equals("Separação Concluida")) { 
 //BA.debugLineNum = 2407;BA.debugLine="If InfVol = False Then";
if (_infvol==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 2408;BA.debugLine="Msgbox(\"Envio para a doca não permitida. Info";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Envio para a doca não permitida. Informar volume(s)"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 2409;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 2411;BA.debugLine="IniFinConf(3)";
_inifinconf((int) (3));
 };
 //BA.debugLineNum = 2415;BA.debugLine="If m = 3 And Status.Trim = \"Em processo de conf";
if (_m==3 && (_status.trim()).equals("Em processo de conferencia")) { 
 //BA.debugLineNum = 2416;BA.debugLine="StartActivity(modConfItem)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconfitem.getObject()));
 };
 //BA.debugLineNum = 2419;BA.debugLine="If m = 3 And Status.Trim =\"Conferencia com dive";
if (_m==3 && (_status.trim()).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 2420;BA.debugLine="StartActivity(modConfItem)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconfitem.getObject()));
 };
 //BA.debugLineNum = 2424;BA.debugLine="If m = 4 Then";
if (_m==4) { 
 //BA.debugLineNum = 2441;BA.debugLine="Dim vCx As Int = tbSep.CAIXA(Index)";
_vcx = (int)(Double.parseDouble(_tbsep.CAIXA /*String[]*/ [_index]));
 //BA.debugLineNum = 2442;BA.debugLine="edtCx.Text = vCx";
mostCurrent._edtcx.setText(BA.ObjectToCharSequence(_vcx));
 //BA.debugLineNum = 2443;BA.debugLine="edtFrac.Text = 0";
mostCurrent._edtfrac.setText(BA.ObjectToCharSequence(0));
 //BA.debugLineNum = 2444;BA.debugLine="pnlPtin.Visible = True";
mostCurrent._pnlptin.setVisible(anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 2450;BA.debugLine="If m = 5 Then";
if (_m==5) { 
 //BA.debugLineNum = 2451;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 };
 //BA.debugLineNum = 2459;BA.debugLine="End Sub";
return "";
}
public static String  _clvnew_itemclick(int _index,Object _value) throws Exception{
anywheresoftware.b4a.objects.collections.Map _tag = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
anywheresoftware.b4a.objects.ButtonWrapper _btnuma = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cduma = null;
anywheresoftware.b4a.objects.ButtonWrapper _btncega = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcega = null;
anywheresoftware.b4a.objects.ButtonWrapper _btncancelar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcancelar = null;
 //BA.debugLineNum = 627;BA.debugLine="Sub clvNew_ItemClick (Index As Int, Value As Objec";
 //BA.debugLineNum = 628;BA.debugLine="Dim tag As Map = Value";
_tag = new anywheresoftware.b4a.objects.collections.Map();
_tag = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_value));
 //BA.debugLineNum = 629;BA.debugLine="currentItem = tag";
mostCurrent._currentitem = _tag;
 //BA.debugLineNum = 630;BA.debugLine="GNunota = 0";
_gnunota = (int) (0);
 //BA.debugLineNum = 631;BA.debugLine="expectedNunota = \"\"";
mostCurrent._expectednunota = "";
 //BA.debugLineNum = 632;BA.debugLine="CallSubDelayed(Me, \"PrefetchPedidoCache\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"PrefetchPedidoCache");
 //BA.debugLineNum = 633;BA.debugLine="If pnlChoiceOverlay.IsInitialized = False Then";
if (mostCurrent._pnlchoiceoverlay.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 634;BA.debugLine="pnlChoiceOverlay.Initialize(\"pnlChoiceOverlay\")";
mostCurrent._pnlchoiceoverlay.Initialize(mostCurrent.activityBA,"pnlChoiceOverlay");
 //BA.debugLineNum = 635;BA.debugLine="pnlChoiceOverlay.Color = Colors.ARGB(120, 0, 0,";
mostCurrent._pnlchoiceoverlay.setColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (120),(int) (0),(int) (0),(int) (0)));
 //BA.debugLineNum = 636;BA.debugLine="pnlChoiceOverlay.Enabled = True";
mostCurrent._pnlchoiceoverlay.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 637;BA.debugLine="Activity.AddView(pnlChoiceOverlay, 0, 0, 100%x,";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlchoiceoverlay.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 };
 //BA.debugLineNum = 639;BA.debugLine="pnlChoiceOverlay.Visible = True";
mostCurrent._pnlchoiceoverlay.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 640;BA.debugLine="pnlChoiceOverlay.BringToFront";
mostCurrent._pnlchoiceoverlay.BringToFront();
 //BA.debugLineNum = 642;BA.debugLine="If pnlChoice.IsInitialized = False Then";
if (mostCurrent._pnlchoice.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 643;BA.debugLine="pnlChoice.Initialize(\"\")";
mostCurrent._pnlchoice.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 644;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 645;BA.debugLine="cd.Initialize2(Colors.White, 12dip, 2dip, Colors";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 646;BA.debugLine="pnlChoice.Background = cd";
mostCurrent._pnlchoice.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 647;BA.debugLine="Activity.AddView(pnlChoice, 12dip, 80dip, 100%x";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlchoice.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (214)));
 //BA.debugLineNum = 649;BA.debugLine="Dim btnUma As Button";
_btnuma = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 650;BA.debugLine="btnUma.Initialize(\"btnUma\")";
_btnuma.Initialize(mostCurrent.activityBA,"btnUma");
 //BA.debugLineNum = 651;BA.debugLine="btnUma.Text = \"Bipagem um à um\"";
_btnuma.setText(BA.ObjectToCharSequence("Bipagem um à um"));
 //BA.debugLineNum = 652;BA.debugLine="btnUma.TextColor = Colors.White";
_btnuma.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 653;BA.debugLine="Dim cdUma As ColorDrawable";
_cduma = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 654;BA.debugLine="cdUma.Initialize2(Colors.RGB(42, 83, 161), 10dip";
_cduma.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 655;BA.debugLine="btnUma.Background = cdUma";
_btnuma.setBackground((android.graphics.drawable.Drawable)(_cduma.getObject()));
 //BA.debugLineNum = 656;BA.debugLine="pnlChoice.AddView(btnUma, 12dip, 12dip, pnlChoic";
mostCurrent._pnlchoice.AddView((android.view.View)(_btnuma.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (mostCurrent._pnlchoice.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 658;BA.debugLine="Dim btnCega As Button";
_btncega = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 659;BA.debugLine="btnCega.Initialize(\"btnCega\")";
_btncega.Initialize(mostCurrent.activityBA,"btnCega");
 //BA.debugLineNum = 660;BA.debugLine="btnCega.Text = \"Conferência cega\"";
_btncega.setText(BA.ObjectToCharSequence("Conferência cega"));
 //BA.debugLineNum = 661;BA.debugLine="btnCega.TextColor = Colors.White";
_btncega.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 662;BA.debugLine="Dim cdCega As ColorDrawable";
_cdcega = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 663;BA.debugLine="cdCega.Initialize2(Colors.RGB(42, 83, 161), 10di";
_cdcega.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 664;BA.debugLine="btnCega.Background = cdCega";
_btncega.setBackground((android.graphics.drawable.Drawable)(_cdcega.getObject()));
 //BA.debugLineNum = 665;BA.debugLine="pnlChoice.AddView(btnCega, 12dip, 68dip, pnlChoi";
mostCurrent._pnlchoice.AddView((android.view.View)(_btncega.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (68)),(int) (mostCurrent._pnlchoice.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 667;BA.debugLine="Dim btnCancelar As Button";
_btncancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 668;BA.debugLine="btnCancelar.Initialize(\"btnCancelar\")";
_btncancelar.Initialize(mostCurrent.activityBA,"btnCancelar");
 //BA.debugLineNum = 669;BA.debugLine="btnCancelar.Text = \"Cancelar\"";
_btncancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 670;BA.debugLine="btnCancelar.TextColor = Colors.White";
_btncancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 671;BA.debugLine="Dim cdCancelar As ColorDrawable";
_cdcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 672;BA.debugLine="cdCancelar.Initialize2(Colors.RGB(120, 120, 120)";
_cdcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)));
 //BA.debugLineNum = 673;BA.debugLine="btnCancelar.Background = cdCancelar";
_btncancelar.setBackground((android.graphics.drawable.Drawable)(_cdcancelar.getObject()));
 //BA.debugLineNum = 674;BA.debugLine="pnlChoice.AddView(btnCancelar, 12dip, 124dip, pn";
mostCurrent._pnlchoice.AddView((android.view.View)(_btncancelar.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (124)),(int) (mostCurrent._pnlchoice.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 };
 //BA.debugLineNum = 676;BA.debugLine="pnlChoice.Visible = True";
mostCurrent._pnlchoice.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 677;BA.debugLine="pnlChoice.BringToFront";
mostCurrent._pnlchoice.BringToFront();
 //BA.debugLineNum = 678;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createitem(String _pedorig,String _nunota,String _pedsepara,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
int _xleft = 0;
anywheresoftware.b4a.objects.LabelWrapper _lefttitle = null;
anywheresoftware.b4a.objects.LabelWrapper _leftvalue = null;
anywheresoftware.b4a.objects.PanelWrapper _sep = null;
 //BA.debugLineNum = 597;BA.debugLine="Sub CreateItem(pedorig As String, nunota As String";
 //BA.debugLineNum = 598;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 599;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 600;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 601;BA.debugLine="Dim xLeft As Int = 12dip";
_xleft = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 603;BA.debugLine="Dim leftTitle As Label";
_lefttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 604;BA.debugLine="leftTitle.Initialize(\"\")";
_lefttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 605;BA.debugLine="leftTitle.Text = \"PED. ORIGEM\"";
_lefttitle.setText(BA.ObjectToCharSequence("PED. ORIGEM"));
 //BA.debugLineNum = 606;BA.debugLine="leftTitle.TextColor = Colors.Black";
_lefttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 607;BA.debugLine="leftTitle.TextSize = 14";
_lefttitle.setTextSize((float) (14));
 //BA.debugLineNum = 608;BA.debugLine="leftTitle.Gravity = Gravity.CENTER_HORIZONTAL + G";
_lefttitle.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_HORIZONTAL+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 609;BA.debugLine="p.AddView(leftTitle, xLeft, 6dip, Width - 24dip,";
_p.AddView((android.view.View)(_lefttitle.getObject()),_xleft,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)));
 //BA.debugLineNum = 611;BA.debugLine="Dim leftValue As Label";
_leftvalue = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 612;BA.debugLine="leftValue.Initialize(\"\")";
_leftvalue.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 613;BA.debugLine="leftValue.Text = pedorig";
_leftvalue.setText(BA.ObjectToCharSequence(_pedorig));
 //BA.debugLineNum = 614;BA.debugLine="leftValue.TextColor = Colors.RGB(0, 100, 180)";
_leftvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 615;BA.debugLine="leftValue.TextSize = 22";
_leftvalue.setTextSize((float) (22));
 //BA.debugLineNum = 616;BA.debugLine="leftValue.Typeface = Typeface.DEFAULT_BOLD";
_leftvalue.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 617;BA.debugLine="leftValue.Gravity = Gravity.CENTER_HORIZONTAL + G";
_leftvalue.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_HORIZONTAL+anywheresoftware.b4a.keywords.Common.Gravity.BOTTOM));
 //BA.debugLineNum = 618;BA.debugLine="p.AddView(leftValue, xLeft, 26dip, Width - 24dip,";
_p.AddView((android.view.View)(_leftvalue.getObject()),_xleft,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32))));
 //BA.debugLineNum = 620;BA.debugLine="Dim sep As Panel";
_sep = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 621;BA.debugLine="sep.Initialize(\"\")";
_sep.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 622;BA.debugLine="sep.Color = Colors.RGB(42, 83, 161)";
_sep.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 623;BA.debugLine="p.AddView(sep, 12dip, Height - 2dip, Width - 24di";
_p.AddView((android.view.View)(_sep.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2))),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)));
 //BA.debugLineNum = 624;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 625;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createitensrow(String _codprod,double _expected,double _scanned,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
boolean _isdone = false;
int _colorbipada = 0;
int _colw = 0;
anywheresoftware.b4a.objects.LabelWrapper _t1 = null;
anywheresoftware.b4a.objects.LabelWrapper _v1 = null;
anywheresoftware.b4a.objects.LabelWrapper _t2 = null;
anywheresoftware.b4a.objects.LabelWrapper _v2 = null;
anywheresoftware.b4a.objects.LabelWrapper _t3 = null;
anywheresoftware.b4a.objects.LabelWrapper _v3 = null;
anywheresoftware.b4a.objects.LabelWrapper _t4 = null;
double _pct = 0;
int _colorpct = 0;
anywheresoftware.b4a.objects.LabelWrapper _v4 = null;
anywheresoftware.b4a.objects.PanelWrapper _sep = null;
 //BA.debugLineNum = 410;BA.debugLine="Private Sub CreateItensRow(codprod As String, expe";
 //BA.debugLineNum = 411;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 412;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 413;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 415;BA.debugLine="Dim isDone As Boolean = (scanned + 0.000001 >= ex";
_isdone = (_scanned+0.000001>=_expected);
 //BA.debugLineNum = 416;BA.debugLine="Dim colorBipada As Int";
_colorbipada = 0;
 //BA.debugLineNum = 417;BA.debugLine="If isDone Then";
if (_isdone) { 
 //BA.debugLineNum = 418;BA.debugLine="colorBipada = Colors.RGB(0, 100, 180)";
_colorbipada = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180));
 }else {
 //BA.debugLineNum = 420;BA.debugLine="colorBipada = Colors.RGB(200, 0, 0)";
_colorbipada = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0));
 };
 //BA.debugLineNum = 423;BA.debugLine="Dim colW As Int = (Width - 24dip) / 4";
_colw = (int) ((_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)))/(double)4);
 //BA.debugLineNum = 425;BA.debugLine="Dim t1 As Label";
_t1 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 426;BA.debugLine="t1.Initialize(\"\")";
_t1.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 427;BA.debugLine="t1.Text = \"COD. PROD\"";
_t1.setText(BA.ObjectToCharSequence("COD. PROD"));
 //BA.debugLineNum = 428;BA.debugLine="t1.TextColor = Colors.Black";
_t1.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 429;BA.debugLine="t1.TextSize = 12";
_t1.setTextSize((float) (12));
 //BA.debugLineNum = 430;BA.debugLine="t1.Gravity = Gravity.LEFT + Gravity.TOP";
_t1.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 431;BA.debugLine="p.AddView(t1, 12dip, 8dip, colW, 18dip)";
_p.AddView((android.view.View)(_t1.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 433;BA.debugLine="Dim v1 As Label";
_v1 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 434;BA.debugLine="v1.Initialize(\"\")";
_v1.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 435;BA.debugLine="v1.Text = codprod";
_v1.setText(BA.ObjectToCharSequence(_codprod));
 //BA.debugLineNum = 436;BA.debugLine="v1.TextColor = Colors.RGB(0, 100, 180)";
_v1.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 437;BA.debugLine="v1.TextSize = 16";
_v1.setTextSize((float) (16));
 //BA.debugLineNum = 438;BA.debugLine="v1.Typeface = Typeface.DEFAULT_BOLD";
_v1.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 439;BA.debugLine="v1.Gravity = Gravity.LEFT + Gravity.TOP";
_v1.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 440;BA.debugLine="p.AddView(v1, 12dip, 28dip, colW, 24dip)";
_p.AddView((android.view.View)(_v1.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 442;BA.debugLine="Dim t2 As Label";
_t2 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 443;BA.debugLine="t2.Initialize(\"\")";
_t2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 444;BA.debugLine="t2.Text = \"QUANT.\"";
_t2.setText(BA.ObjectToCharSequence("QUANT."));
 //BA.debugLineNum = 445;BA.debugLine="t2.TextColor = Colors.Black";
_t2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 446;BA.debugLine="t2.TextSize = 12";
_t2.setTextSize((float) (12));
 //BA.debugLineNum = 447;BA.debugLine="t2.Gravity = Gravity.LEFT + Gravity.TOP";
_t2.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 448;BA.debugLine="p.AddView(t2, 12dip + colW, 8dip, colW, 18dip)";
_p.AddView((android.view.View)(_t2.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 450;BA.debugLine="Dim v2 As Label";
_v2 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 451;BA.debugLine="v2.Initialize(\"\")";
_v2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 452;BA.debugLine="v2.Text = NumberFormat2(expected, 1, 2, 2, False)";
_v2.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_expected,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 453;BA.debugLine="v2.TextColor = Colors.RGB(0, 100, 180)";
_v2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 454;BA.debugLine="v2.TextSize = 16";
_v2.setTextSize((float) (16));
 //BA.debugLineNum = 455;BA.debugLine="v2.Typeface = Typeface.DEFAULT_BOLD";
_v2.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 456;BA.debugLine="v2.Gravity = Gravity.LEFT + Gravity.TOP";
_v2.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 457;BA.debugLine="p.AddView(v2, 12dip + colW, 28dip, colW, 24dip)";
_p.AddView((android.view.View)(_v2.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 459;BA.debugLine="Dim t3 As Label";
_t3 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 460;BA.debugLine="t3.Initialize(\"\")";
_t3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 461;BA.debugLine="t3.Text = \"QTD. BIPADA\"";
_t3.setText(BA.ObjectToCharSequence("QTD. BIPADA"));
 //BA.debugLineNum = 462;BA.debugLine="t3.TextColor = Colors.Black";
_t3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 463;BA.debugLine="t3.TextSize = 12";
_t3.setTextSize((float) (12));
 //BA.debugLineNum = 464;BA.debugLine="t3.Gravity = Gravity.LEFT + Gravity.TOP";
_t3.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 465;BA.debugLine="p.AddView(t3, 12dip + colW * 2, 8dip, colW, 18dip";
_p.AddView((android.view.View)(_t3.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw*2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 467;BA.debugLine="Dim v3 As Label";
_v3 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 468;BA.debugLine="v3.Initialize(\"\")";
_v3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 469;BA.debugLine="v3.Text = NumberFormat2(scanned, 1, 2, 2, False)";
_v3.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_scanned,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 470;BA.debugLine="v3.TextColor = colorBipada";
_v3.setTextColor(_colorbipada);
 //BA.debugLineNum = 471;BA.debugLine="v3.TextSize = 16";
_v3.setTextSize((float) (16));
 //BA.debugLineNum = 472;BA.debugLine="v3.Typeface = Typeface.DEFAULT_BOLD";
_v3.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 473;BA.debugLine="v3.Gravity = Gravity.LEFT + Gravity.TOP";
_v3.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 474;BA.debugLine="p.AddView(v3, 12dip + colW * 2, 28dip, colW, 24di";
_p.AddView((android.view.View)(_v3.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw*2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 476;BA.debugLine="Dim t4 As Label";
_t4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 477;BA.debugLine="t4.Initialize(\"\")";
_t4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 478;BA.debugLine="t4.Text = \"%\"";
_t4.setText(BA.ObjectToCharSequence("%"));
 //BA.debugLineNum = 479;BA.debugLine="t4.TextColor = Colors.Black";
_t4.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 480;BA.debugLine="t4.TextSize = 12";
_t4.setTextSize((float) (12));
 //BA.debugLineNum = 481;BA.debugLine="t4.Gravity = Gravity.LEFT + Gravity.TOP";
_t4.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 482;BA.debugLine="p.AddView(t4, 12dip + colW * 3, 8dip, colW, 18dip";
_p.AddView((android.view.View)(_t4.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw*3),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 484;BA.debugLine="Dim pct As Double = 0";
_pct = 0;
 //BA.debugLineNum = 485;BA.debugLine="If expected > 0 Then pct = (scanned / expected) *";
if (_expected>0) { 
_pct = (_scanned/(double)_expected)*100;};
 //BA.debugLineNum = 486;BA.debugLine="Dim colorPct As Int";
_colorpct = 0;
 //BA.debugLineNum = 487;BA.debugLine="If pct + 0.000001 >= 100 Then";
if (_pct+0.000001>=100) { 
 //BA.debugLineNum = 488;BA.debugLine="colorPct = Colors.RGB(0, 150, 0)";
_colorpct = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0));
 }else {
 //BA.debugLineNum = 490;BA.debugLine="colorPct = Colors.RGB(200, 0, 0)";
_colorpct = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0));
 };
 //BA.debugLineNum = 492;BA.debugLine="Dim v4 As Label";
_v4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 493;BA.debugLine="v4.Initialize(\"\")";
_v4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 494;BA.debugLine="v4.Text = NumberFormat2(pct, 1, 0, 0, False) & \"%";
_v4.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_pct,(int) (1),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.False)+"%"));
 //BA.debugLineNum = 495;BA.debugLine="v4.TextColor = colorPct";
_v4.setTextColor(_colorpct);
 //BA.debugLineNum = 496;BA.debugLine="v4.TextSize = 16";
_v4.setTextSize((float) (16));
 //BA.debugLineNum = 497;BA.debugLine="v4.Typeface = Typeface.DEFAULT_BOLD";
_v4.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 498;BA.debugLine="v4.Gravity = Gravity.LEFT + Gravity.TOP";
_v4.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.TOP));
 //BA.debugLineNum = 499;BA.debugLine="p.AddView(v4, 12dip + colW * 3, 28dip, colW, 24di";
_p.AddView((android.view.View)(_v4.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))+_colw*3),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)),_colw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 501;BA.debugLine="Dim sep As Panel";
_sep = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 502;BA.debugLine="sep.Initialize(\"\")";
_sep.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 503;BA.debugLine="sep.Color = Colors.RGB(220, 220, 220)";
_sep.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 504;BA.debugLine="p.AddView(sep, 12dip, Height - 2dip, Width - 24di";
_p.AddView((android.view.View)(_sep.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2))),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)));
 //BA.debugLineNum = 505;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 506;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createlistitem(String _text,String _text1,String _text2,String _text3,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 2319;BA.debugLine="Sub CreateListItem(Text As String,Text1 As String,";
 //BA.debugLineNum = 2321;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2322;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2323;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 2325;BA.debugLine="lbl.Initialize(\"\")";
mostCurrent._lbl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2326;BA.debugLine="lbl2.Initialize(\"\")";
mostCurrent._lbl2.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2327;BA.debugLine="lbl3.Initialize(\"\")";
mostCurrent._lbl3.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2328;BA.debugLine="lbl4.Initialize(\"\")";
mostCurrent._lbl4.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2330;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
mostCurrent._lbl.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 2331;BA.debugLine="lbl.Text = Text";
mostCurrent._lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 2332;BA.debugLine="lbl.TextSize = 14";
mostCurrent._lbl.setTextSize((float) (14));
 //BA.debugLineNum = 2333;BA.debugLine="lbl.TextColor = Colors.Black";
mostCurrent._lbl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 2336;BA.debugLine="lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl2.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 2337;BA.debugLine="lbl2.Text = Text1";
mostCurrent._lbl2.setText(BA.ObjectToCharSequence(_text1));
 //BA.debugLineNum = 2338;BA.debugLine="lbl2.TextSize = 14";
mostCurrent._lbl2.setTextSize((float) (14));
 //BA.debugLineNum = 2339;BA.debugLine="lbl2.TextColor = Colors.Black";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 2340;BA.debugLine="If Text1 = \"Aguardando conferencia\" Then";
if ((_text1).equals("Aguardando conferencia")) { 
 //BA.debugLineNum = 2341;BA.debugLine="lbl2.TextColor = Colors.Blue";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Blue);
 };
 //BA.debugLineNum = 2343;BA.debugLine="If Text1 = \"Em processo de conferencia\" Then";
if ((_text1).equals("Em processo de conferencia")) { 
 //BA.debugLineNum = 2344;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 2346;BA.debugLine="If Text1 = \"Conferencia com divergencia\" Then";
if ((_text1).equals("Conferencia com divergencia")) { 
 //BA.debugLineNum = 2347;BA.debugLine="lbl2.TextColor = Colors.Red";
mostCurrent._lbl2.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 };
 //BA.debugLineNum = 2351;BA.debugLine="lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl3.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 2352;BA.debugLine="lbl3.Text = Text2";
mostCurrent._lbl3.setText(BA.ObjectToCharSequence(_text2));
 //BA.debugLineNum = 2353;BA.debugLine="lbl3.TextSize = 14";
mostCurrent._lbl3.setTextSize((float) (14));
 //BA.debugLineNum = 2354;BA.debugLine="lbl3.TextColor = Colors.Black";
mostCurrent._lbl3.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 2356;BA.debugLine="lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gr";
mostCurrent._lbl4.setGravity(anywheresoftware.b4a.keywords.Common.Bit.Or(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL,anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 2357;BA.debugLine="lbl4.Text = Text3";
mostCurrent._lbl4.setText(BA.ObjectToCharSequence(_text3));
 //BA.debugLineNum = 2358;BA.debugLine="lbl4.TextSize = 14";
mostCurrent._lbl4.setTextSize((float) (14));
 //BA.debugLineNum = 2359;BA.debugLine="lbl4.TextColor = Colors.Black";
mostCurrent._lbl4.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 2362;BA.debugLine="p.AddView(lbl, 10dip, -25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 2363;BA.debugLine="p.AddView(lbl2, 100dip, 00dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl2.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (00)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 2364;BA.debugLine="p.AddView(lbl3, 10dip, 25dip, 600dip, Height - 4d";
_p.AddView((android.view.View)(mostCurrent._lbl3.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 2365;BA.debugLine="p.AddView(lbl4, 150dip, 25dip, 600dip, Height - 4";
_p.AddView((android.view.View)(mostCurrent._lbl4.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (150)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (600)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4))));
 //BA.debugLineNum = 2367;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 2368;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createpedidoitem(String _codprod,String _descrprod,double _qtd,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
int _innerw = 0;
int _leftw = 0;
int _rightw = 0;
int _midw = 0;
anywheresoftware.b4a.objects.LabelWrapper _lblcod = null;
anywheresoftware.b4a.objects.LabelWrapper _lbldesc = null;
anywheresoftware.b4a.objects.LabelWrapper _lblqtd = null;
anywheresoftware.b4a.objects.PanelWrapper _sep = null;
 //BA.debugLineNum = 550;BA.debugLine="Private Sub CreatePedidoItem(codprod As String, de";
 //BA.debugLineNum = 551;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 552;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 553;BA.debugLine="p.Color = Colors.RGB(248, 248, 248)";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (248),(int) (248),(int) (248)));
 //BA.debugLineNum = 554;BA.debugLine="Dim innerW As Int = Width - 24dip";
_innerw = (int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 555;BA.debugLine="Dim leftW As Int = 110dip";
_leftw = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110));
 //BA.debugLineNum = 556;BA.debugLine="Dim rightW As Int = 90dip";
_rightw = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (90));
 //BA.debugLineNum = 557;BA.debugLine="Dim midW As Int = innerW - leftW - rightW - 12dip";
_midw = (int) (_innerw-_leftw-_rightw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)));
 //BA.debugLineNum = 558;BA.debugLine="If midW < 80dip Then midW = 80dip";
if (_midw<anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))) { 
_midw = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80));};
 //BA.debugLineNum = 560;BA.debugLine="Dim lblCod As Label";
_lblcod = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 561;BA.debugLine="lblCod.Initialize(\"\")";
_lblcod.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 562;BA.debugLine="lblCod.Text = codprod";
_lblcod.setText(BA.ObjectToCharSequence(_codprod));
 //BA.debugLineNum = 563;BA.debugLine="lblCod.TextColor = Colors.RGB(0, 100, 180)";
_lblcod.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 //BA.debugLineNum = 564;BA.debugLine="lblCod.TextSize = 16";
_lblcod.setTextSize((float) (16));
 //BA.debugLineNum = 565;BA.debugLine="lblCod.Typeface = Typeface.DEFAULT_BOLD";
_lblcod.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 566;BA.debugLine="lblCod.Gravity = Gravity.LEFT + Gravity.CENTER_VE";
_lblcod.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 567;BA.debugLine="p.AddView(lblCod, 18dip, 0, leftW, Height)";
_p.AddView((android.view.View)(_lblcod.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)),(int) (0),_leftw,_height);
 //BA.debugLineNum = 569;BA.debugLine="Dim lblDesc As Label";
_lbldesc = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 570;BA.debugLine="lblDesc.Initialize(\"\")";
_lbldesc.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 571;BA.debugLine="lblDesc.Text = descrprod";
_lbldesc.setText(BA.ObjectToCharSequence(_descrprod));
 //BA.debugLineNum = 572;BA.debugLine="lblDesc.TextColor = Colors.Black";
_lbldesc.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 573;BA.debugLine="lblDesc.TextSize = 13";
_lbldesc.setTextSize((float) (13));
 //BA.debugLineNum = 574;BA.debugLine="lblDesc.Gravity = Gravity.LEFT + Gravity.CENTER_V";
_lbldesc.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 575;BA.debugLine="p.AddView(lblDesc, 18dip + leftW, 0, midW, Height";
_p.AddView((android.view.View)(_lbldesc.getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18))+_leftw),(int) (0),_midw,_height);
 //BA.debugLineNum = 577;BA.debugLine="Dim lblQtd As Label";
_lblqtd = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 578;BA.debugLine="lblQtd.Initialize(\"\")";
_lblqtd.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 579;BA.debugLine="If qtd > 0 Then";
if (_qtd>0) { 
 //BA.debugLineNum = 580;BA.debugLine="lblQtd.Text = NumberFormat2(qtd, 1, 0, 2, False)";
_lblqtd.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_qtd,(int) (1),(int) (0),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 }else {
 //BA.debugLineNum = 582;BA.debugLine="lblQtd.Text = \"\"";
_lblqtd.setText(BA.ObjectToCharSequence(""));
 };
 //BA.debugLineNum = 584;BA.debugLine="lblQtd.TextColor = Colors.Black";
_lblqtd.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 585;BA.debugLine="lblQtd.TextSize = 15";
_lblqtd.setTextSize((float) (15));
 //BA.debugLineNum = 586;BA.debugLine="lblQtd.Typeface = Typeface.DEFAULT_BOLD";
_lblqtd.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 587;BA.debugLine="lblQtd.Gravity = Gravity.RIGHT + Gravity.CENTER_V";
_lblqtd.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.RIGHT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 588;BA.debugLine="p.AddView(lblQtd, Width - 12dip - rightW, 0, righ";
_p.AddView((android.view.View)(_lblqtd.getObject()),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))-_rightw),(int) (0),_rightw,_height);
 //BA.debugLineNum = 590;BA.debugLine="Dim sep As Panel";
_sep = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 591;BA.debugLine="sep.Initialize(\"\")";
_sep.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 592;BA.debugLine="sep.Color = Colors.RGB(230, 230, 230)";
_sep.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (230),(int) (230),(int) (230)));
 //BA.debugLineNum = 593;BA.debugLine="p.AddView(sep, 12dip, Height - 1dip, Width - 24di";
_p.AddView((android.view.View)(_sep.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1))),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)));
 //BA.debugLineNum = 594;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 595;BA.debugLine="End Sub";
return null;
}
public static double  _dbgetexpectedqty(String _pedorig,String _codprod) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _c = null;
double _v = 0;
 //BA.debugLineNum = 1296;BA.debugLine="Private Sub DbGetExpectedQty(pedorig As String, co";
 //BA.debugLineNum = 1297;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1298;BA.debugLine="Try";
try { //BA.debugLineNum = 1299;BA.debugLine="Dim c As Cursor = Main.SQL1.ExecQuery2(\"SELECT Q";
_c = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_c = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery2("SELECT QTDE FROM tbConfItemCache WHERE PEDORIG=? AND CODPROD=?",new String[]{_pedorig,_codprod})));
 //BA.debugLineNum = 1300;BA.debugLine="If c.RowCount = 0 Then";
if (_c.getRowCount()==0) { 
 //BA.debugLineNum = 1301;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1302;BA.debugLine="Return 0.0";
if (true) return 0.0;
 };
 //BA.debugLineNum = 1304;BA.debugLine="c.Position = 0";
_c.setPosition((int) (0));
 //BA.debugLineNum = 1305;BA.debugLine="Dim v As Double = ToDouble(c.GetDouble(\"QTDE\"))";
_v = _todouble((Object)(_c.GetDouble("QTDE")));
 //BA.debugLineNum = 1306;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1307;BA.debugLine="Return v";
if (true) return _v;
 } 
       catch (Exception e13) {
			processBA.setLastException(e13); //BA.debugLineNum = 1309;BA.debugLine="Return 0.0";
if (true) return 0.0;
 };
 //BA.debugLineNum = 1311;BA.debugLine="End Sub";
return 0;
}
public static double  _dbgetscannedqty(String _pedorig,String _codprod) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _c = null;
double _v = 0;
 //BA.debugLineNum = 1313;BA.debugLine="Private Sub DbGetScannedQty(pedorig As String, cod";
 //BA.debugLineNum = 1314;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1315;BA.debugLine="Try";
try { //BA.debugLineNum = 1316;BA.debugLine="Dim c As Cursor = Main.SQL1.ExecQuery2(\"SELECT Q";
_c = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_c = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery2("SELECT QTDBIP FROM tbConfItemCache WHERE PEDORIG=? AND CODPROD=?",new String[]{_pedorig,_codprod})));
 //BA.debugLineNum = 1317;BA.debugLine="If c.RowCount = 0 Then";
if (_c.getRowCount()==0) { 
 //BA.debugLineNum = 1318;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1319;BA.debugLine="Return 0.0";
if (true) return 0.0;
 };
 //BA.debugLineNum = 1321;BA.debugLine="c.Position = 0";
_c.setPosition((int) (0));
 //BA.debugLineNum = 1322;BA.debugLine="Dim v As Double = ToDouble(c.GetDouble(\"QTDBIP\")";
_v = _todouble((Object)(_c.GetDouble("QTDBIP")));
 //BA.debugLineNum = 1323;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1324;BA.debugLine="Return v";
if (true) return _v;
 } 
       catch (Exception e13) {
			processBA.setLastException(e13); //BA.debugLineNum = 1326;BA.debugLine="Return 0.0";
if (true) return 0.0;
 };
 //BA.debugLineNum = 1328;BA.debugLine="End Sub";
return 0;
}
public static boolean  _dbloadpedido(String _pedorig) throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _c = null;
int _i = 0;
String _cod = "";
 //BA.debugLineNum = 1271;BA.debugLine="Private Sub DbLoadPedido(pedorig As String) As Boo";
 //BA.debugLineNum = 1272;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1273;BA.debugLine="Try";
try { //BA.debugLineNum = 1274;BA.debugLine="Dim c As Cursor = Main.SQL1.ExecQuery2(\"SELECT C";
_c = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_c = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery2("SELECT CODPROD, QTDE, QTDBIP FROM tbConfItemCache WHERE PEDORIG=? ORDER BY CODPROD",new String[]{_pedorig})));
 //BA.debugLineNum = 1275;BA.debugLine="If c.RowCount = 0 Then";
if (_c.getRowCount()==0) { 
 //BA.debugLineNum = 1276;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1277;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 1279;BA.debugLine="activePedOrig = pedorig";
mostCurrent._activepedorig = _pedorig;
 //BA.debugLineNum = 1280;BA.debugLine="If expectedQtyByProd.IsInitialized Then expected";
if (mostCurrent._expectedqtybyprod.IsInitialized()) { 
mostCurrent._expectedqtybyprod.Clear();}
else {
mostCurrent._expectedqtybyprod.Initialize();};
 //BA.debugLineNum = 1281;BA.debugLine="If scannedQtyByProd.IsInitialized Then scannedQt";
if (mostCurrent._scannedqtybyprod.IsInitialized()) { 
mostCurrent._scannedqtybyprod.Clear();}
else {
mostCurrent._scannedqtybyprod.Initialize();};
 //BA.debugLineNum = 1282;BA.debugLine="For i = 0 To c.RowCount - 1";
{
final int step11 = 1;
final int limit11 = (int) (_c.getRowCount()-1);
_i = (int) (0) ;
for (;_i <= limit11 ;_i = _i + step11 ) {
 //BA.debugLineNum = 1283;BA.debugLine="c.Position = i";
_c.setPosition(_i);
 //BA.debugLineNum = 1284;BA.debugLine="Dim cod As String = NormalizeNum(c.GetString(\"C";
_cod = _normalizenum((Object)(_c.GetString("CODPROD")));
 //BA.debugLineNum = 1285;BA.debugLine="If cod = \"\" Then Continue";
if ((_cod).equals("")) { 
if (true) continue;};
 //BA.debugLineNum = 1286;BA.debugLine="expectedQtyByProd.Put(cod, ToDouble(c.GetDouble";
mostCurrent._expectedqtybyprod.Put((Object)(_cod),(Object)(_todouble((Object)(_c.GetDouble("QTDE")))));
 //BA.debugLineNum = 1287;BA.debugLine="scannedQtyByProd.Put(cod, ToDouble(c.GetDouble(";
mostCurrent._scannedqtybyprod.Put((Object)(_cod),(Object)(_todouble((Object)(_c.GetDouble("QTDBIP")))));
 }
};
 //BA.debugLineNum = 1289;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1290;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 } 
       catch (Exception e21) {
			processBA.setLastException(e21); //BA.debugLineNum = 1292;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 1294;BA.debugLine="End Sub";
return false;
}
public static String  _dbresetscanned(String _pedorig) throws Exception{
 //BA.debugLineNum = 1352;BA.debugLine="Private Sub DbResetScanned(pedorig As String)";
 //BA.debugLineNum = 1353;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1354;BA.debugLine="Try";
try { //BA.debugLineNum = 1355;BA.debugLine="Main.SQL1.ExecNonQuery2(\"UPDATE tbConfItemCache";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("UPDATE tbConfItemCache SET QTDBIP=0 WHERE PEDORIG=?",anywheresoftware.b4a.keywords.Common.ArrayToList(new String[]{_pedorig}));
 } 
       catch (Exception e5) {
			processBA.setLastException(e5); };
 //BA.debugLineNum = 1358;BA.debugLine="End Sub";
return "";
}
public static String  _dbsetscanned(String _pedorig,String _codprod,double _scanned) throws Exception{
double _expected = 0;
 //BA.debugLineNum = 1341;BA.debugLine="Private Sub DbSetScanned(pedorig As String, codpro";
 //BA.debugLineNum = 1342;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1343;BA.debugLine="Dim expected As Double = DbGetExpectedQty(pedorig";
_expected = _dbgetexpectedqty(_pedorig,_codprod);
 //BA.debugLineNum = 1344;BA.debugLine="If expected > 0 And scanned > expected Then scann";
if (_expected>0 && _scanned>_expected) { 
_scanned = _expected;};
 //BA.debugLineNum = 1345;BA.debugLine="Try";
try { //BA.debugLineNum = 1346;BA.debugLine="Main.SQL1.ExecNonQuery2(\"INSERT OR REPLACE INTO";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{(Object)(_pedorig),(Object)(_codprod),(Object)(_expected),(Object)(_scanned)}));
 } 
       catch (Exception e7) {
			processBA.setLastException(e7); };
 //BA.debugLineNum = 1350;BA.debugLine="End Sub";
return "";
}
public static String  _dbupsertexpected(String _pedorig,String _codprod,double _expected) throws Exception{
double _scanned = 0;
 //BA.debugLineNum = 1330;BA.debugLine="Private Sub DbUpsertExpected(pedorig As String, co";
 //BA.debugLineNum = 1331;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1332;BA.debugLine="Dim scanned As Double = DbGetScannedQty(pedorig,";
_scanned = _dbgetscannedqty(_pedorig,_codprod);
 //BA.debugLineNum = 1333;BA.debugLine="If scanned > expected Then scanned = expected";
if (_scanned>_expected) { 
_scanned = _expected;};
 //BA.debugLineNum = 1334;BA.debugLine="Try";
try { //BA.debugLineNum = 1335;BA.debugLine="Main.SQL1.ExecNonQuery2(\"INSERT OR REPLACE INTO";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{(Object)(_pedorig),(Object)(_codprod),(Object)(_expected),(Object)(_scanned)}));
 } 
       catch (Exception e7) {
			processBA.setLastException(e7); };
 //BA.debugLineNum = 1339;BA.debugLine="End Sub";
return "";
}
public static String  _edtqr_enterpressed() throws Exception{
 //BA.debugLineNum = 975;BA.debugLine="Sub edtQr_EnterPressed";
 //BA.debugLineNum = 976;BA.debugLine="If confScanMode = \"CEGA\" Then";
if ((mostCurrent._confscanmode).equals("CEGA")) { 
 //BA.debugLineNum = 977;BA.debugLine="CallSubDelayed(Me, \"CegaPrefillFromQr\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"CegaPrefillFromQr");
 //BA.debugLineNum = 978;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 980;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 981;BA.debugLine="End Sub";
return "";
}
public static String  _edtqr_textchanged(String _old,String _new) throws Exception{
 //BA.debugLineNum = 312;BA.debugLine="Sub edtQr_TextChanged (Old As String, New As Strin";
 //BA.debugLineNum = 313;BA.debugLine="If pnlScan.IsInitialized = False Or pnlScan.Visib";
if (mostCurrent._pnlscan.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || mostCurrent._pnlscan.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 314;BA.debugLine="ScheduleAutoOk";
_scheduleautook();
 //BA.debugLineNum = 315;BA.debugLine="End Sub";
return "";
}
public static String  _edtqtdscan_enterpressed() throws Exception{
 //BA.debugLineNum = 983;BA.debugLine="Sub edtQtdScan_EnterPressed";
 //BA.debugLineNum = 984;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 985;BA.debugLine="End Sub";
return "";
}
public static String  _edtqtdscan_textchanged(String _old,String _new) throws Exception{
 //BA.debugLineNum = 317;BA.debugLine="Sub edtQtdScan_TextChanged (Old As String, New As";
 //BA.debugLineNum = 318;BA.debugLine="If pnlScan.IsInitialized = False Or pnlScan.Visib";
if (mostCurrent._pnlscan.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || mostCurrent._pnlscan.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 319;BA.debugLine="ScheduleAutoOk";
_scheduleautook();
 //BA.debugLineNum = 320;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _ensureconfaprovacaocega(String _pedorig,String _cliente) throws Exception{
ResumableSub_EnsureConfAprovacaoCega rsub = new ResumableSub_EnsureConfAprovacaoCega(null,_pedorig,_cliente);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_EnsureConfAprovacaoCega extends BA.ResumableSub {
public ResumableSub_EnsureConfAprovacaoCega(b4a.Wms.modconferencia parent,String _pedorig,String _cliente) {
this.parent = parent;
this._pedorig = _pedorig;
this._cliente = _cliente;
}
b4a.Wms.modconferencia parent;
String _pedorig;
String _cliente;
anywheresoftware.b4a.objects.collections.Map _out = null;
String _ped = "";
String _cli = "";
String _pedesc = "";
String _pedcol = "";
String _vsqlsel = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
long _nextcod = 0L;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _ri = null;
anywheresoftware.b4a.objects.collections.List _row = null;
long _cod = 0L;
String _aprovraw = "";
String _clidb = "";
String _nomeconfdb = "";
anywheresoftware.b4a.objects.collections.Map _lfu = null;
anywheresoftware.b4a.objects.collections.Map _ru = null;
anywheresoftware.b4a.objects.collections.Map _lfn = null;
anywheresoftware.b4a.objects.collections.Map _rn = null;
String _a = "";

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
 //BA.debugLineNum = 1953;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1954;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1955;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1956;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 1957;BA.debugLine="out.Put(\"APROVADO\", False)";
_out.Put((Object)("APROVADO"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1958;BA.debugLine="out.Put(\"INSERTED\", False)";
_out.Put((Object)("INSERTED"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1959;BA.debugLine="out.Put(\"COD\", 0)";
_out.Put((Object)("COD"),(Object)(0));
 //BA.debugLineNum = 1961;BA.debugLine="Dim ped As String = (\"\" & pedorig).Trim";
_ped = (""+_pedorig).trim();
 //BA.debugLineNum = 1962;BA.debugLine="If ped = \"\" Then";
if (true) break;

case 1:
//if
this.state = 4;
if ((_ped).equals("")) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 1963;BA.debugLine="out.Put(\"MSG\", \"PEDORIG vazio.\")";
_out.Put((Object)("MSG"),(Object)("PEDORIG vazio."));
 //BA.debugLineNum = 1964;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 1966;BA.debugLine="Dim cli As String = (\"\" & cliente).Trim";
_cli = (""+_cliente).trim();
 //BA.debugLineNum = 1967;BA.debugLine="Dim pedEsc As String = ped.Replace(\"'\", \"''\")";
_pedesc = _ped.replace("'","''");
 //BA.debugLineNum = 1969;BA.debugLine="Dim pedCol As String = \"PEDIORIG\"";
_pedcol = "PEDIORIG";
 //BA.debugLineNum = 1970;BA.debugLine="Dim vSqlSel As String = \"SELECT TOP 1 COD, ISNULL";
_vsqlsel = "SELECT TOP 1 COD, ISNULL(APROVCONF, 0) AS APROVCONF, ISNULL(CLIENTE, '') AS CLIENTE, ISNULL(NOMECONF, '') AS NOMECONF "+"FROM AD_CONFWMS WITH (NOLOCK) "+"WHERE LTRIM(RTRIM("+_pedcol+")) = '"+_pedesc+"'";
 //BA.debugLineNum = 1973;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSqlSel)) Complet";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsqlsel));
this.state = 62;
return;
case 62:
//C
this.state = 5;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1974;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 5:
//if
this.state = 8;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 1975;BA.debugLine="out.Put(\"MSG\", \"\" & r.GetDefault(\"MSG\", \"Falha a";
_out.Put((Object)("MSG"),(Object)(""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("Falha ao consultar AD_CONFWMS.")))));
 //BA.debugLineNum = 1976;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 8:
//C
this.state = 9;
;
 //BA.debugLineNum = 1978;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1979;BA.debugLine="If rows.IsInitialized = False Then";
if (true) break;

case 9:
//if
this.state = 12;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 11;
}if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 1980;BA.debugLine="out.Put(\"MSG\", \"Falha ao ler retorno da consulta";
_out.Put((Object)("MSG"),(Object)("Falha ao ler retorno da consulta AD_CONFWMS."));
 //BA.debugLineNum = 1981;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1983;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";

case 12:
//if
this.state = 23;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 14;
}if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 1984;BA.debugLine="Wait For (ResolveNextConfCod) Complete (nextCod";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolvenextconfcod());
this.state = 63;
return;
case 63:
//C
this.state = 15;
_nextcod = (Long) result[0];
;
 //BA.debugLineNum = 1985;BA.debugLine="If nextCod <= 0 Then";
if (true) break;

case 15:
//if
this.state = 18;
if (_nextcod<=0) { 
this.state = 17;
}if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 1986;BA.debugLine="out.Put(\"MSG\", \"Não foi possível obter o próxim";
_out.Put((Object)("MSG"),(Object)("Não foi possível obter o próximo COD."));
 //BA.debugLineNum = 1987;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1989;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1990;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 1991;BA.debugLine="lf.Put(pedCol, ped)";
_lf.Put((Object)(_pedcol),(Object)(_ped));
 //BA.debugLineNum = 1992;BA.debugLine="lf.Put(\"CLIENTE\", cli)";
_lf.Put((Object)("CLIENTE"),(Object)(_cli));
 //BA.debugLineNum = 1993;BA.debugLine="lf.Put(\"SITUACAO\", \"Aguardando Aprovação\")";
_lf.Put((Object)("SITUACAO"),(Object)("Aguardando Aprovação"));
 //BA.debugLineNum = 1994;BA.debugLine="lf.Put(\"APROVCONF\", \"0\")";
_lf.Put((Object)("APROVCONF"),(Object)("0"));
 //BA.debugLineNum = 1995;BA.debugLine="lf.Put(\"NOMECONF\", GetNomeConf)";
_lf.Put((Object)("NOMECONF"),(Object)(_getnomeconf()));
 //BA.debugLineNum = 1996;BA.debugLine="Wait For (SaveAdConfWms(nextCod, lf)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_nextcod,_lf));
this.state = 64;
return;
case 64:
//C
this.state = 19;
_ri = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1997;BA.debugLine="If rI.IsInitialized = False Or rI.GetDefault(\"OK";
if (true) break;

case 19:
//if
this.state = 22;
if (_ri.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_ri.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 1998;BA.debugLine="out.Put(\"MSG\", \"\" & rI.GetDefault(\"MSG\", \"Falha";
_out.Put((Object)("MSG"),(Object)(""+BA.ObjectToString(_ri.GetDefault((Object)("MSG"),(Object)("Falha ao inserir em AD_CONFWMS.")))));
 //BA.debugLineNum = 1999;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 22:
//C
this.state = 23;
;
 //BA.debugLineNum = 2001;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2002;BA.debugLine="out.Put(\"APROVADO\", False)";
_out.Put((Object)("APROVADO"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 2003;BA.debugLine="out.Put(\"INSERTED\", True)";
_out.Put((Object)("INSERTED"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2004;BA.debugLine="out.Put(\"COD\", nextCod)";
_out.Put((Object)("COD"),(Object)(_nextcod));
 //BA.debugLineNum = 2005;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 23:
//C
this.state = 24;
;
 //BA.debugLineNum = 2008;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 2009;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 2010;BA.debugLine="Dim aprovRaw As String = \"\"";
_aprovraw = "";
 //BA.debugLineNum = 2011;BA.debugLine="Dim cliDb As String = \"\"";
_clidb = "";
 //BA.debugLineNum = 2012;BA.debugLine="Dim nomeConfDb As String = \"\"";
_nomeconfdb = "";
 //BA.debugLineNum = 2013;BA.debugLine="If row.IsInitialized Then";
if (true) break;

case 24:
//if
this.state = 54;
if (_row.IsInitialized()) { 
this.state = 26;
}if (true) break;

case 26:
//C
this.state = 27;
 //BA.debugLineNum = 2014;BA.debugLine="If row.Size > 0 Then";
if (true) break;

case 27:
//if
this.state = 36;
if (_row.getSize()>0) { 
this.state = 29;
}if (true) break;

case 29:
//C
this.state = 30;
 //BA.debugLineNum = 2015;BA.debugLine="Try";
if (true) break;

case 30:
//try
this.state = 35;
this.catchState = 34;
this.state = 32;
if (true) break;

case 32:
//C
this.state = 35;
this.catchState = 34;
 //BA.debugLineNum = 2016;BA.debugLine="cod = row.Get(0)";
_cod = BA.ObjectToLongNumber(_row.Get((int) (0)));
 if (true) break;

case 34:
//C
this.state = 35;
this.catchState = 0;
 //BA.debugLineNum = 2018;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;

case 35:
//C
this.state = 36;
this.catchState = 0;
;
 if (true) break;
;
 //BA.debugLineNum = 2021;BA.debugLine="If row.Size > 1 Then aprovRaw = \"\" & row.Get(1)";

case 36:
//if
this.state = 41;
if (_row.getSize()>1) { 
this.state = 38;
;}if (true) break;

case 38:
//C
this.state = 41;
_aprovraw = ""+BA.ObjectToString(_row.Get((int) (1)));
if (true) break;

case 41:
//C
this.state = 42;
;
 //BA.debugLineNum = 2022;BA.debugLine="If row.Size > 2 Then cliDb = (\"\" & row.Get(2)).T";
if (true) break;

case 42:
//if
this.state = 47;
if (_row.getSize()>2) { 
this.state = 44;
;}if (true) break;

case 44:
//C
this.state = 47;
_clidb = (""+BA.ObjectToString(_row.Get((int) (2)))).trim();
if (true) break;

case 47:
//C
this.state = 48;
;
 //BA.debugLineNum = 2023;BA.debugLine="If row.Size > 3 Then nomeConfDb = (\"\" & row.Get(";
if (true) break;

case 48:
//if
this.state = 53;
if (_row.getSize()>3) { 
this.state = 50;
;}if (true) break;

case 50:
//C
this.state = 53;
_nomeconfdb = (""+BA.ObjectToString(_row.Get((int) (3)))).trim();
if (true) break;

case 53:
//C
this.state = 54;
;
 if (true) break;

case 54:
//C
this.state = 55;
;
 //BA.debugLineNum = 2025;BA.debugLine="out.Put(\"COD\", cod)";
_out.Put((Object)("COD"),(Object)(_cod));
 //BA.debugLineNum = 2027;BA.debugLine="If cod > 0 And cliDb = \"\" And cli <> \"\" Then";
if (true) break;

case 55:
//if
this.state = 58;
if (_cod>0 && (_clidb).equals("") && (_cli).equals("") == false) { 
this.state = 57;
}if (true) break;

case 57:
//C
this.state = 58;
 //BA.debugLineNum = 2028;BA.debugLine="Dim lfU As Map";
_lfu = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2029;BA.debugLine="lfU.Initialize";
_lfu.Initialize();
 //BA.debugLineNum = 2030;BA.debugLine="lfU.Put(\"CLIENTE\", cli)";
_lfu.Put((Object)("CLIENTE"),(Object)(_cli));
 //BA.debugLineNum = 2031;BA.debugLine="Wait For (SaveAdConfWms(cod, lfU)) Complete (rU";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lfu));
this.state = 65;
return;
case 65:
//C
this.state = 58;
_ru = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 if (true) break;
;
 //BA.debugLineNum = 2034;BA.debugLine="If cod > 0 And nomeConfDb = \"\" Then";

case 58:
//if
this.state = 61;
if (_cod>0 && (_nomeconfdb).equals("")) { 
this.state = 60;
}if (true) break;

case 60:
//C
this.state = 61;
 //BA.debugLineNum = 2035;BA.debugLine="Dim lfN As Map";
_lfn = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2036;BA.debugLine="lfN.Initialize";
_lfn.Initialize();
 //BA.debugLineNum = 2037;BA.debugLine="lfN.Put(\"NOMECONF\", GetNomeConf)";
_lfn.Put((Object)("NOMECONF"),(Object)(_getnomeconf()));
 //BA.debugLineNum = 2038;BA.debugLine="Wait For (SaveAdConfWms(cod, lfN)) Complete (rN";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lfn));
this.state = 66;
return;
case 66:
//C
this.state = 61;
_rn = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 if (true) break;

case 61:
//C
this.state = -1;
;
 //BA.debugLineNum = 2041;BA.debugLine="Dim a As String = aprovRaw.Trim.ToLowerCase";
_a = _aprovraw.trim().toLowerCase();
 //BA.debugLineNum = 2042;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2043;BA.debugLine="out.Put(\"APROVADO\", (a = \"1\" Or a = \"true\"))";
_out.Put((Object)("APROVADO"),(Object)(((_a).equals("1") || (_a).equals("true"))));
 //BA.debugLineNum = 2044;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 //BA.debugLineNum = 2045;BA.debugLine="End Sub";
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
public static String  _ensureconfcachetables() throws Exception{
 //BA.debugLineNum = 1203;BA.debugLine="Private Sub EnsureConfCacheTables";
 //BA.debugLineNum = 1204;BA.debugLine="If confCacheReady Then Return";
if (_confcacheready) { 
if (true) return "";};
 //BA.debugLineNum = 1205;BA.debugLine="Try";
try { //BA.debugLineNum = 1206;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfPedCache'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 1207;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbConfPedC";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbConfPedCache (PEDORIG TEXT PRIMARY KEY, DTCACHE INTEGER)");
 };
 //BA.debugLineNum = 1209;BA.debugLine="If Main.SQL1.ExecQuerySingleResult(\"SELECT count";
if ((mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfItemCache'")).equals(BA.NumberToString(0))) { 
 //BA.debugLineNum = 1210;BA.debugLine="Main.SQL1.ExecNonQuery(\"CREATE TABLE tbConfItem";
mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("CREATE TABLE tbConfItemCache (PEDORIG TEXT, CODPROD TEXT, QTDE float, QTDBIP float, PRIMARY KEY (PEDORIG, CODPROD))");
 };
 } 
       catch (Exception e10) {
			processBA.setLastException(e10); };
 //BA.debugLineNum = 1214;BA.debugLine="confCacheReady = True";
_confcacheready = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 1215;BA.debugLine="End Sub";
return "";
}
public static String  _ensuredoneui() throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdbtn = null;
 //BA.debugLineNum = 1390;BA.debugLine="Private Sub EnsureDoneUI";
 //BA.debugLineNum = 1391;BA.debugLine="If pnlDoneOverlay.IsInitialized Then Return";
if (mostCurrent._pnldoneoverlay.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 1393;BA.debugLine="pnlDoneOverlay.Initialize(\"pnlDoneOverlay\")";
mostCurrent._pnldoneoverlay.Initialize(mostCurrent.activityBA,"pnlDoneOverlay");
 //BA.debugLineNum = 1394;BA.debugLine="pnlDoneOverlay.Color = Colors.ARGB(120, 0, 0, 0)";
mostCurrent._pnldoneoverlay.setColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (120),(int) (0),(int) (0),(int) (0)));
 //BA.debugLineNum = 1395;BA.debugLine="pnlDoneOverlay.Visible = False";
mostCurrent._pnldoneoverlay.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1396;BA.debugLine="Activity.AddView(pnlDoneOverlay, 0, 0, 100%x, 100";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnldoneoverlay.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 1398;BA.debugLine="pnlDone.Initialize(\"\")";
mostCurrent._pnldone.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1399;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 1400;BA.debugLine="cd.Initialize2(Colors.White, 12dip, 2dip, Colors.";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 1401;BA.debugLine="pnlDone.Background = cd";
mostCurrent._pnldone.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 1402;BA.debugLine="pnlDone.Visible = False";
mostCurrent._pnldone.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1403;BA.debugLine="Activity.AddView(pnlDone, 24dip, 140dip, 100%x -";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnldone.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (140)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (220)));
 //BA.debugLineNum = 1405;BA.debugLine="lblDone.Initialize(\"\")";
mostCurrent._lbldone.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1406;BA.debugLine="lblDone.Text = \"\"";
mostCurrent._lbldone.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1407;BA.debugLine="lblDone.TextColor = Colors.RGB(0, 150, 0)";
mostCurrent._lbldone.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)));
 //BA.debugLineNum = 1408;BA.debugLine="lblDone.TextSize = 22";
mostCurrent._lbldone.setTextSize((float) (22));
 //BA.debugLineNum = 1409;BA.debugLine="lblDone.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lbldone.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1410;BA.debugLine="lblDone.SingleLine = False";
mostCurrent._lbldone.setSingleLine(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1411;BA.debugLine="lblDone.Gravity = Gravity.CENTER";
mostCurrent._lbldone.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 1412;BA.debugLine="pnlDone.AddView(lblDone, 12dip, 24dip, pnlDone.Wi";
mostCurrent._pnldone.AddView((android.view.View)(mostCurrent._lbldone.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)),(int) (mostCurrent._pnldone.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120)));
 //BA.debugLineNum = 1414;BA.debugLine="btnDoneVoltar.Initialize(\"btnDoneVoltar\")";
mostCurrent._btndonevoltar.Initialize(mostCurrent.activityBA,"btnDoneVoltar");
 //BA.debugLineNum = 1415;BA.debugLine="btnDoneVoltar.Text = \"OK\"";
mostCurrent._btndonevoltar.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 1416;BA.debugLine="btnDoneVoltar.TextColor = Colors.White";
mostCurrent._btndonevoltar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 1417;BA.debugLine="Dim cdBtn As ColorDrawable";
_cdbtn = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 1418;BA.debugLine="cdBtn.Initialize2(Colors.RGB(42, 83, 161), 10dip,";
_cdbtn.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 1419;BA.debugLine="btnDoneVoltar.Background = cdBtn";
mostCurrent._btndonevoltar.setBackground((android.graphics.drawable.Drawable)(_cdbtn.getObject()));
 //BA.debugLineNum = 1420;BA.debugLine="pnlDone.AddView(btnDoneVoltar, 12dip, pnlDone.Hei";
mostCurrent._pnldone.AddView((android.view.View)(mostCurrent._btndonevoltar.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (mostCurrent._pnldone.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56))),(int) (mostCurrent._pnldone.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 1421;BA.debugLine="End Sub";
return "";
}
public static String  _ensureitensui() throws Exception{
int _wpanel = 0;
int _hpanel = 0;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdfechar = null;
 //BA.debugLineNum = 344;BA.debugLine="Private Sub EnsureItensUI";
 //BA.debugLineNum = 345;BA.debugLine="If pnlItensOverlay.IsInitialized Then Return";
if (mostCurrent._pnlitensoverlay.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 347;BA.debugLine="pnlItensOverlay.Initialize(\"pnlItensOverlay\")";
mostCurrent._pnlitensoverlay.Initialize(mostCurrent.activityBA,"pnlItensOverlay");
 //BA.debugLineNum = 348;BA.debugLine="pnlItensOverlay.Color = Colors.ARGB(120, 0, 0, 0)";
mostCurrent._pnlitensoverlay.setColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (120),(int) (0),(int) (0),(int) (0)));
 //BA.debugLineNum = 349;BA.debugLine="pnlItensOverlay.Visible = False";
mostCurrent._pnlitensoverlay.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 350;BA.debugLine="Activity.AddView(pnlItensOverlay, 0, 0, 100%x, 10";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlitensoverlay.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 352;BA.debugLine="Dim wPanel As Int = 100%x - 24dip";
_wpanel = (int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 353;BA.debugLine="Dim hPanel As Int = 100%y - 110dip";
_hpanel = (int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110)));
 //BA.debugLineNum = 354;BA.debugLine="pnlItens.Initialize(\"\")";
mostCurrent._pnlitens.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 355;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 356;BA.debugLine="cd.Initialize2(Colors.White, 12dip, 2dip, Colors.";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 357;BA.debugLine="pnlItens.Background = cd";
mostCurrent._pnlitens.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 358;BA.debugLine="pnlItens.Visible = False";
mostCurrent._pnlitens.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 359;BA.debugLine="Activity.AddView(pnlItens, 12dip, 80dip, wPanel,";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlitens.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_wpanel,_hpanel);
 //BA.debugLineNum = 361;BA.debugLine="btnItensFechar.Initialize(\"btnItensFechar\")";
mostCurrent._btnitensfechar.Initialize(mostCurrent.activityBA,"btnItensFechar");
 //BA.debugLineNum = 362;BA.debugLine="btnItensFechar.Text = \"Fechar\"";
mostCurrent._btnitensfechar.setText(BA.ObjectToCharSequence("Fechar"));
 //BA.debugLineNum = 363;BA.debugLine="btnItensFechar.TextColor = Colors.White";
mostCurrent._btnitensfechar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 364;BA.debugLine="Dim cdFechar As ColorDrawable";
_cdfechar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 365;BA.debugLine="cdFechar.Initialize2(Colors.RGB(120, 120, 120), 1";
_cdfechar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)));
 //BA.debugLineNum = 366;BA.debugLine="btnItensFechar.Background = cdFechar";
mostCurrent._btnitensfechar.setBackground((android.graphics.drawable.Drawable)(_cdfechar.getObject()));
 //BA.debugLineNum = 367;BA.debugLine="pnlItens.AddView(btnItensFechar, wPanel - 92dip,";
mostCurrent._pnlitens.AddView((android.view.View)(mostCurrent._btnitensfechar.getObject()),(int) (_wpanel-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 369;BA.debugLine="clvItens.Initialize(Me, \"clvItens\")";
mostCurrent._clvitens._initialize /*String*/ (mostCurrent.activityBA,modconferencia.getObject(),"clvItens");
 //BA.debugLineNum = 370;BA.debugLine="pnlItens.AddView(clvItens.AsView, 0, 68dip, wPane";
mostCurrent._pnlitens.AddView((android.view.View)(mostCurrent._clvitens._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (68)),_wpanel,(int) (_hpanel-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (76))));
 //BA.debugLineNum = 371;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _ensurepedidocache(String _pedorig) throws Exception{
ResumableSub_EnsurePedidoCache rsub = new ResumableSub_EnsurePedidoCache(null,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_EnsurePedidoCache extends BA.ResumableSub {
public ResumableSub_EnsurePedidoCache(b4a.Wms.modconferencia parent,String _pedorig) {
this.parent = parent;
this._pedorig = _pedorig;
}
b4a.Wms.modconferencia parent;
String _pedorig;
boolean _ok = false;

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
 //BA.debugLineNum = 1218;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1219;BA.debugLine="If DbLoadPedido(pedorig) Then Return True";
if (true) break;

case 1:
//if
this.state = 6;
if (_dbloadpedido(_pedorig)) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1220;BA.debugLine="Wait For (FetchAndStorePedidoItens(pedorig)) Comp";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _fetchandstorepedidoitens(_pedorig));
this.state = 13;
return;
case 13:
//C
this.state = 7;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1221;BA.debugLine="If ok Then DbLoadPedido(pedorig)";
if (true) break;

case 7:
//if
this.state = 12;
if (_ok) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_dbloadpedido(_pedorig);
if (true) break;

case 12:
//C
this.state = -1;
;
 //BA.debugLineNum = 1222;BA.debugLine="Return ok";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_ok));return;};
 //BA.debugLineNum = 1223;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _envqtdvol(int _nqtd) throws Exception{
ResumableSub_envQtdVol rsub = new ResumableSub_envQtdVol(null,_nqtd);
rsub.resume(processBA, null);
}
public static class ResumableSub_envQtdVol extends BA.ResumableSub {
public ResumableSub_envQtdVol(b4a.Wms.modconferencia parent,int _nqtd) {
this.parent = parent;
this._nqtd = _nqtd;
}
b4a.Wms.modconferencia parent;
int _nqtd;
String _str = "";
String _strjob = "";
b4a.Wms.httpjob _jqtdv = null;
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
 //BA.debugLineNum = 2584;BA.debugLine="ProgressDialogShow2(\"Enviando Dados... Aguarde!!!";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Enviando Dados... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2586;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 2587;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2588;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2589;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"Se";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Separacao"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2590;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2592;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2593;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2594;BA.debugLine="Str = Str & \"				<AD_QTDVOL>\" & nQtd & \"</AD_QTDV";
_str = _str+"				<AD_QTDVOL>"+BA.NumberToString(_nqtd)+"</AD_QTDVOL>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2595;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2596;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2597;BA.debugLine="Str = Str & \"				<NUSEPARACAO>\"& GNuSep	& \"</NUSE";
_str = _str+"				<NUSEPARACAO>"+BA.NumberToString(parent._gnusep)+"</NUSEPARACAO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2598;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2599;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2601;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2602;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2603;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2604;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2609;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 2610;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2611;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 2612;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 2614;BA.debugLine="Dim jQtdV As HttpJob";
_jqtdv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 2615;BA.debugLine="jQtdV.Initialize(\"jobProPedItem\", Me)";
_jqtdv._initialize /*String*/ (processBA,"jobProPedItem",modconferencia.getObject());
 //BA.debugLineNum = 2616;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 23;
return;
case 23:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 2617;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 2618;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2619;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 2620;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 2622;BA.debugLine="jQtdV.PostString(strJob, Str)";
_jqtdv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 2623;BA.debugLine="jQtdV.GetRequest.SetContentType(\"text/xml;charset";
_jqtdv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 2624;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jQtdV)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jqtdv);
 //BA.debugLineNum = 2626;BA.debugLine="Wait For (jQtdV) JobDone(jQtdV As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jqtdv));
this.state = 24;
return;
case 24:
//C
this.state = 5;
_jqtdv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 2628;BA.debugLine="If jQtdV.Success Then";
if (true) break;

case 5:
//if
this.state = 22;
if (_jqtdv._success /*boolean*/ ) { 
this.state = 7;
}else {
this.state = 21;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 2629;BA.debugLine="Try";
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
 //BA.debugLineNum = 2632;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 2633;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 2635;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2636;BA.debugLine="root = xml.Parse(jQtdV.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jqtdv._getstring /*String*/ ());
 //BA.debugLineNum = 2637;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2638;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 2639;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2640;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 2641;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 2642;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 2644;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 2648;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2649;BA.debugLine="jQtdV.Release";
_jqtdv._release /*String*/ ();
 //BA.debugLineNum = 2650;BA.debugLine="InfVol = True";
parent._infvol = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 2651;BA.debugLine="Msgbox(\"Atualizado o Volume!!!\",\"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Atualizado o Volume!!!"),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 2653;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2654;BA.debugLine="jQtdV.Release";
_jqtdv._release /*String*/ ();
 //BA.debugLineNum = 2655;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessag";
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
 //BA.debugLineNum = 2659;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2660;BA.debugLine="jQtdV.Release";
_jqtdv._release /*String*/ ();
 //BA.debugLineNum = 2661;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 19:
//C
this.state = 22;
this.catchState = 0;
;
 if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 2664;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2665;BA.debugLine="Msgbox(\"Erro na conexão: \" & jQtdV.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jqtdv._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 22:
//C
this.state = -1;
;
 //BA.debugLineNum = 2667;BA.debugLine="jQtdV.Release";
_jqtdv._release /*String*/ ();
 //BA.debugLineNum = 2671;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _executerows(String _vsql) throws Exception{
ResumableSub_ExecuteRows rsub = new ResumableSub_ExecuteRows(null,_vsql);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ExecuteRows extends BA.ResumableSub {
public ResumableSub_ExecuteRows(b4a.Wms.modconferencia parent,String _vsql) {
this.parent = parent;
this._vsql = _vsql;
}
b4a.Wms.modconferencia parent;
String _vsql;
String _str = "";
b4a.Wms.httpjob _j = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;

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
 //BA.debugLineNum = 1582;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 1583;BA.debugLine="Str = \"{\" & Chr(13) & _ 		Chr(34) & \"serviceName\"";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1589;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1590;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (processBA,"",modconferencia.getObject());
 //BA.debugLineNum = 1591;BA.debugLine="j.PostString(Main.gSankhya.ServiceUrl(\"DbExplorer";
_j._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 1592;BA.debugLine="j.GetRequest.SetContentType(\"application/json;cha";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 1593;BA.debugLine="j.GetRequest.SetHeader(\"Content-Type\", \"applicati";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 1594;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(j)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_j);
 //BA.debugLineNum = 1595;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_j));
this.state = 20;
return;
case 20:
//C
this.state = 1;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1596;BA.debugLine="If j.Success = False Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_j._success /*boolean*/ ==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 1597;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1598;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;
;
 //BA.debugLineNum = 1600;BA.debugLine="Try";

case 4:
//try
this.state = 19;
this.catchState = 18;
this.state = 6;
if (true) break;

case 6:
//C
this.state = 7;
this.catchState = 18;
 //BA.debugLineNum = 1601;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 1602;BA.debugLine="JSON.Initialize(j.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_j._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 1603;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 1604;BA.debugLine="Dim Status As String = root.Get(\"status\")";
parent._status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 1605;BA.debugLine="If Status <> 1 Then";
if (true) break;

case 7:
//if
this.state = 10;
if ((parent._status).equals(BA.NumberToString(1)) == false) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 1606;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1607;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 1609;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 1610;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 1611;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1612;BA.debugLine="If rows.IsInitialized = False Then Return Null";
if (true) break;

case 11:
//if
this.state = 16;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 13;
;}if (true) break;

case 13:
//C
this.state = 16;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
if (true) break;

case 16:
//C
this.state = 19;
;
 //BA.debugLineNum = 1613;BA.debugLine="Return rows";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_rows));return;};
 if (true) break;

case 18:
//C
this.state = 19;
this.catchState = 0;
 //BA.debugLineNum = 1615;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1616;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;
if (true) break;

case 19:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1618;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _executerowswithstatus(String _vsql) throws Exception{
ResumableSub_ExecuteRowsWithStatus rsub = new ResumableSub_ExecuteRowsWithStatus(null,_vsql);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ExecuteRowsWithStatus extends BA.ResumableSub {
public ResumableSub_ExecuteRowsWithStatus(b4a.Wms.modconferencia parent,String _vsql) {
this.parent = parent;
this._vsql = _vsql;
}
b4a.Wms.modconferencia parent;
String _vsql;
anywheresoftware.b4a.objects.collections.Map _out = null;
boolean _ok = false;
String _str = "";
b4a.Wms.httpjob _j = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _msg = "";
String _p = "";
anywheresoftware.b4a.objects.collections.Map _responsebody = null;
anywheresoftware.b4a.objects.collections.List _rows = null;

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
 //BA.debugLineNum = 1517;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1518;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1519;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1520;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 1521;BA.debugLine="out.Put(\"ROWS\", Null)";
_out.Put((Object)("ROWS"),anywheresoftware.b4a.keywords.Common.Null);
 //BA.debugLineNum = 1523;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 34;
return;
case 34:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1524;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 1525;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 1526;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 1529;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 1530;BA.debugLine="Str = \"{\" & Chr(13) & _ 		Chr(34) & \"serviceName\"";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1536;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1537;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (processBA,"",modconferencia.getObject());
 //BA.debugLineNum = 1538;BA.debugLine="j.PostString(Main.gSankhya.ServiceUrl(\"DbExplorer";
_j._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 1539;BA.debugLine="j.GetRequest.SetContentType(\"application/json;cha";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 1540;BA.debugLine="j.GetRequest.SetHeader(\"Content-Type\", \"applicati";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 1541;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(j)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_j);
 //BA.debugLineNum = 1542;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_j));
this.state = 35;
return;
case 35:
//C
this.state = 5;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1543;BA.debugLine="If j.Success = False Then";
if (true) break;

case 5:
//if
this.state = 8;
if (_j._success /*boolean*/ ==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 1544;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & j.ErrorMess";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_j._errormessage /*String*/ ));
 //BA.debugLineNum = 1545;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1546;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1548;BA.debugLine="Try";

case 8:
//try
this.state = 33;
this.catchState = 32;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 11;
this.catchState = 32;
 //BA.debugLineNum = 1549;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 1550;BA.debugLine="JSON.Initialize(j.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_j._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 1551;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 1552;BA.debugLine="Dim Status As String = root.Get(\"status\")";
parent._status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 1553;BA.debugLine="If Status <> 1 Then";
if (true) break;

case 11:
//if
this.state = 30;
if ((parent._status).equals(BA.NumberToString(1)) == false) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 1554;BA.debugLine="Dim msg As String = \"\" & root.GetDefault(\"statu";
_msg = ""+BA.ObjectToString(_root.GetDefault((Object)("statusMessage"),(Object)("")));
 //BA.debugLineNum = 1555;BA.debugLine="If msg.Trim.Length = 0 Or msg = \"Erro no retorn";
if (true) break;

case 14:
//if
this.state = 29;
if (_msg.trim().length()==0 || (_msg).equals("Erro no retorno.")) { 
this.state = 16;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 1556;BA.debugLine="If root.ContainsKey(\"error\") Then";
if (true) break;

case 17:
//if
this.state = 28;
if (_root.ContainsKey((Object)("error"))) { 
this.state = 19;
}else {
this.state = 27;
}if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 1557;BA.debugLine="msg = \"\" & root.Get(\"error\")";
_msg = ""+BA.ObjectToString(_root.Get((Object)("error")));
 //BA.debugLineNum = 1558;BA.debugLine="Dim p As String = \"\" & root.GetDefault(\"path\"";
_p = ""+BA.ObjectToString(_root.GetDefault((Object)("path"),(Object)("")));
 //BA.debugLineNum = 1559;BA.debugLine="If p.Trim.Length > 0 Then msg = msg & \" (\" &";
if (true) break;

case 20:
//if
this.state = 25;
if (_p.trim().length()>0) { 
this.state = 22;
;}if (true) break;

case 22:
//C
this.state = 25;
_msg = _msg+" ("+_p+")";
if (true) break;

case 25:
//C
this.state = 28;
;
 if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 1561;BA.debugLine="msg = \"Erro no retorno.\"";
_msg = "Erro no retorno.";
 if (true) break;

case 28:
//C
this.state = 29;
;
 if (true) break;

case 29:
//C
this.state = 30;
;
 //BA.debugLineNum = 1564;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 1565;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1566;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 30:
//C
this.state = 33;
;
 //BA.debugLineNum = 1568;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 1569;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 1570;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1571;BA.debugLine="out.Put(\"ROWS\", rows)";
_out.Put((Object)("ROWS"),(Object)(_rows.getObject()));
 //BA.debugLineNum = 1572;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1573;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 32:
//C
this.state = 33;
this.catchState = 0;
 //BA.debugLineNum = 1575;BA.debugLine="out.Put(\"MSG\", LastException.Message)";
_out.Put((Object)("MSG"),(Object)(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()));
 //BA.debugLineNum = 1576;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1577;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 33:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1579;BA.debugLine="End Sub";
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
public static double  _extractnumber(String _s,String _k) throws Exception{
anywheresoftware.b4a.keywords.Regex.MatcherWrapper _m = null;
anywheresoftware.b4a.keywords.Regex.MatcherWrapper _m2 = null;
 //BA.debugLineNum = 2114;BA.debugLine="Sub ExtractNumber(s As String, k As String) As Dou";
 //BA.debugLineNum = 2115;BA.debugLine="Dim m As Matcher = Regex.Matcher(\"(?i)\\b\" & k & \"";
_m = new anywheresoftware.b4a.keywords.Regex.MatcherWrapper();
_m = anywheresoftware.b4a.keywords.Common.Regex.Matcher("(?i)\\b"+_k+"\\b\\s*[:=]\\s*([0-9]+(\\.[0-9]+)?)",_s);
 //BA.debugLineNum = 2116;BA.debugLine="If m.Find Then Return m.Group(1)";
if (_m.Find()) { 
if (true) return (double)(Double.parseDouble(_m.Group((int) (1))));};
 //BA.debugLineNum = 2117;BA.debugLine="Dim m2 As Matcher = Regex.Matcher(\"([0-9]+(\\.[0-9";
_m2 = new anywheresoftware.b4a.keywords.Regex.MatcherWrapper();
_m2 = anywheresoftware.b4a.keywords.Common.Regex.Matcher("([0-9]+(\\.[0-9]+)?)",_s);
 //BA.debugLineNum = 2118;BA.debugLine="If m2.Find Then Return m2.Group(1)";
if (_m2.Find()) { 
if (true) return (double)(Double.parseDouble(_m2.Group((int) (1))));};
 //BA.debugLineNum = 2119;BA.debugLine="Return 0";
if (true) return 0;
 //BA.debugLineNum = 2120;BA.debugLine="End Sub";
return 0;
}
public static String  _extractvalue(String _s,String _k) throws Exception{
anywheresoftware.b4a.keywords.Regex.MatcherWrapper _m = null;
 //BA.debugLineNum = 2108;BA.debugLine="Sub ExtractValue(s As String, k As String) As Stri";
 //BA.debugLineNum = 2109;BA.debugLine="Dim m As Matcher = Regex.Matcher(\"(?i)\\b\" & k & \"";
_m = new anywheresoftware.b4a.keywords.Regex.MatcherWrapper();
_m = anywheresoftware.b4a.keywords.Common.Regex.Matcher("(?i)\\b"+_k+"\\b\\s*[:=]\\s*([A-Za-z0-9\\-_.]+)",_s);
 //BA.debugLineNum = 2110;BA.debugLine="If m.Find Then Return m.Group(1)";
if (_m.Find()) { 
if (true) return _m.Group((int) (1));};
 //BA.debugLineNum = 2111;BA.debugLine="Return \"\"";
if (true) return "";
 //BA.debugLineNum = 2112;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _fetchandstorepedidoitens(String _pedorig) throws Exception{
ResumableSub_FetchAndStorePedidoItens rsub = new ResumableSub_FetchAndStorePedidoItens(null,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_FetchAndStorePedidoItens extends BA.ResumableSub {
public ResumableSub_FetchAndStorePedidoItens(b4a.Wms.modconferencia parent,String _pedorig) {
this.parent = parent;
this._pedorig = _pedorig;
}
b4a.Wms.modconferencia parent;
String _pedorig;
String _pedesc = "";
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.Map _prevscanned = null;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cprev = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
String _cod = "";
double _exp = 0;
double _sc = 0;
int step12;
int limit12;
int step22;
int limit22;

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
 //BA.debugLineNum = 1226;BA.debugLine="EnsureConfCacheTables";
_ensureconfcachetables();
 //BA.debugLineNum = 1227;BA.debugLine="Dim pedEsc As String = pedorig.Replace(\"'\", \"''\")";
_pedesc = _pedorig.replace("'","''");
 //BA.debugLineNum = 1228;BA.debugLine="Dim vSql As String = \"SELECT CODPROD, SUM(QTDDEST";
_vsql = "SELECT CODPROD, SUM(QTDDEST) AS QTD "+"FROM AD_EXPEDIWMS WITH (NOLOCK) "+"WHERE LTRIM(RTRIM(PEDORIG)) = '"+_pedesc+"' "+"GROUP BY CODPROD";
 //BA.debugLineNum = 1232;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 45;
return;
case 45:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1233;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 1:
//if
this.state = 6;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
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
 //BA.debugLineNum = 1234;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1235;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 7:
//if
this.state = 12;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1237;BA.debugLine="Dim prevScanned As Map";
_prevscanned = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1238;BA.debugLine="prevScanned.Initialize";
_prevscanned.Initialize();
 //BA.debugLineNum = 1239;BA.debugLine="Try";
if (true) break;

case 13:
//try
this.state = 22;
this.catchState = 21;
this.state = 15;
if (true) break;

case 15:
//C
this.state = 16;
this.catchState = 21;
 //BA.debugLineNum = 1240;BA.debugLine="Dim cPrev As Cursor = Main.SQL1.ExecQuery2(\"SELE";
_cprev = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_cprev = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery2("SELECT CODPROD, QTDBIP FROM tbConfItemCache WHERE PEDORIG=?",new String[]{_pedorig})));
 //BA.debugLineNum = 1241;BA.debugLine="For i = 0 To cPrev.RowCount - 1";
if (true) break;

case 16:
//for
this.state = 19;
step12 = 1;
limit12 = (int) (_cprev.getRowCount()-1);
_i = (int) (0) ;
this.state = 46;
if (true) break;

case 46:
//C
this.state = 19;
if ((step12 > 0 && _i <= limit12) || (step12 < 0 && _i >= limit12)) this.state = 18;
if (true) break;

case 47:
//C
this.state = 46;
_i = ((int)(0 + _i + step12)) ;
if (true) break;

case 18:
//C
this.state = 47;
 //BA.debugLineNum = 1242;BA.debugLine="cPrev.Position = i";
_cprev.setPosition(_i);
 //BA.debugLineNum = 1243;BA.debugLine="prevScanned.Put(\"\" & cPrev.GetString(\"CODPROD\")";
_prevscanned.Put((Object)(""+_cprev.GetString("CODPROD")),(Object)(_todouble((Object)(_cprev.GetDouble("QTDBIP")))));
 if (true) break;
if (true) break;

case 19:
//C
this.state = 22;
;
 //BA.debugLineNum = 1245;BA.debugLine="cPrev.Close";
_cprev.Close();
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 if (true) break;
if (true) break;

case 22:
//C
this.state = 23;
this.catchState = 0;
;
 //BA.debugLineNum = 1249;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 1250;BA.debugLine="Try";
if (true) break;

case 23:
//try
this.state = 44;
this.catchState = 43;
this.state = 25;
if (true) break;

case 25:
//C
this.state = 26;
this.catchState = 43;
 //BA.debugLineNum = 1251;BA.debugLine="Main.SQL1.ExecNonQuery2(\"DELETE FROM tbConfItemC";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("DELETE FROM tbConfItemCache WHERE PEDORIG=?",anywheresoftware.b4a.keywords.Common.ArrayToList(new String[]{_pedorig}));
 //BA.debugLineNum = 1252;BA.debugLine="For i = 0 To rows.Size - 1";
if (true) break;

case 26:
//for
this.state = 41;
step22 = 1;
limit22 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 48;
if (true) break;

case 48:
//C
this.state = 41;
if ((step22 > 0 && _i <= limit22) || (step22 < 0 && _i >= limit22)) this.state = 28;
if (true) break;

case 49:
//C
this.state = 48;
_i = ((int)(0 + _i + step22)) ;
if (true) break;

case 28:
//C
this.state = 29;
 //BA.debugLineNum = 1253;BA.debugLine="Dim elementData As List = rows.Get(i)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 1254;BA.debugLine="Dim cod As String = NormalizeNum(elementData.Ge";
_cod = _normalizenum(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 1255;BA.debugLine="Dim exp As Double = ToDouble(elementData.Get(1)";
_exp = _todouble(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 1256;BA.debugLine="If cod = \"\" Then Continue";
if (true) break;

case 29:
//if
this.state = 34;
if ((_cod).equals("")) { 
this.state = 31;
;}if (true) break;

case 31:
//C
this.state = 34;
this.state = 49;
if (true) break;;
if (true) break;

case 34:
//C
this.state = 35;
;
 //BA.debugLineNum = 1257;BA.debugLine="Dim sc As Double = ToDouble(prevScanned.GetDefa";
_sc = _todouble(_prevscanned.GetDefault((Object)(_cod),(Object)(0.0)));
 //BA.debugLineNum = 1258;BA.debugLine="If sc > exp Then sc = exp";
if (true) break;

case 35:
//if
this.state = 40;
if (_sc>_exp) { 
this.state = 37;
;}if (true) break;

case 37:
//C
this.state = 40;
_sc = _exp;
if (true) break;

case 40:
//C
this.state = 49;
;
 //BA.debugLineNum = 1259;BA.debugLine="Main.SQL1.ExecNonQuery2(\"INSERT OR REPLACE INTO";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{(Object)(_pedorig),(Object)(_cod),(Object)(_exp),(Object)(_sc)}));
 if (true) break;
if (true) break;

case 41:
//C
this.state = 44;
;
 //BA.debugLineNum = 1262;BA.debugLine="Main.SQL1.ExecNonQuery2(\"INSERT OR REPLACE INTO";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery2("INSERT OR REPLACE INTO tbConfPedCache (PEDORIG, DTCACHE) VALUES (?,?)",anywheresoftware.b4a.keywords.Common.ArrayToList(new Object[]{(Object)(_pedorig),(Object)(anywheresoftware.b4a.keywords.Common.DateTime.getNow())}));
 //BA.debugLineNum = 1263;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 43:
//C
this.state = 44;
this.catchState = 0;
 if (true) break;
if (true) break;

case 44:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1266;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 1268;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 1269;BA.debugLine="End Sub";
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
public static String  _getnomeconf() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _c = null;
String _cod = "";
String _nome = "";
 //BA.debugLineNum = 1933;BA.debugLine="Private Sub GetNomeConf As String";
 //BA.debugLineNum = 1934;BA.debugLine="If Main.IsMasterLogin Then Return Main.Usuario";
if (mostCurrent._main._ismasterlogin /*boolean*/ ) { 
if (true) return mostCurrent._main._usuario /*String*/ ;};
 //BA.debugLineNum = 1935;BA.debugLine="Try";
try { //BA.debugLineNum = 1936;BA.debugLine="Dim c As Cursor = Main.SQL1.ExecQuery(\"SELECT CO";
_c = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_c = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODUSU, NOMEUSU FROM tbUsuario LIMIT 1")));
 //BA.debugLineNum = 1937;BA.debugLine="If c.RowCount > 0 Then";
if (_c.getRowCount()>0) { 
 //BA.debugLineNum = 1938;BA.debugLine="c.Position = 0";
_c.setPosition((int) (0));
 //BA.debugLineNum = 1939;BA.debugLine="Dim cod As String = (\"\" & c.GetString(\"CODUSU\")";
_cod = (""+_c.GetString("CODUSU")).trim();
 //BA.debugLineNum = 1940;BA.debugLine="Dim nome As String = (\"\" & c.GetString(\"NOMEUSU";
_nome = (""+_c.GetString("NOMEUSU")).trim();
 //BA.debugLineNum = 1941;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1942;BA.debugLine="If cod <> \"\" And nome <> \"\" Then Return cod & \"";
if ((_cod).equals("") == false && (_nome).equals("") == false) { 
if (true) return _cod+" - "+_nome;};
 //BA.debugLineNum = 1943;BA.debugLine="If nome <> \"\" Then Return nome";
if ((_nome).equals("") == false) { 
if (true) return _nome;};
 //BA.debugLineNum = 1944;BA.debugLine="If cod <> \"\" Then Return cod";
if ((_cod).equals("") == false) { 
if (true) return _cod;};
 };
 //BA.debugLineNum = 1946;BA.debugLine="c.Close";
_c.Close();
 } 
       catch (Exception e15) {
			processBA.setLastException(e15); };
 //BA.debugLineNum = 1949;BA.debugLine="Return Main.Usuario";
if (true) return mostCurrent._main._usuario /*String*/ ;
 //BA.debugLineNum = 1950;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 17;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 24;BA.debugLine="Dim San As Sankhya";
mostCurrent._san = new b4a.Wms.sankhya();
 //BA.debugLineNum = 25;BA.debugLine="Dim clv3 As CustomListView";
mostCurrent._clv3 = new b4a.Wms.customlistview();
 //BA.debugLineNum = 26;BA.debugLine="Private hsv As HorizontalScrollView";
mostCurrent._hsv = new anywheresoftware.b4a.objects.HorizontalScrollViewWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private edt1 As EditText";
mostCurrent._edt1 = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Private spn1 As Spinner";
mostCurrent._spn1 = new anywheresoftware.b4a.objects.SpinnerWrapper();
 //BA.debugLineNum = 29;BA.debugLine="Dim lbl,lbl2,lbl3,lbl4 As Label";
mostCurrent._lbl = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl2 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl3 = new anywheresoftware.b4a.objects.LabelWrapper();
mostCurrent._lbl4 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Dim Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 32;BA.debugLine="Dim listaOriginal As List";
mostCurrent._listaoriginal = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 33;BA.debugLine="Private btn1 As Button";
mostCurrent._btn1 = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 34;BA.debugLine="Private btnOk As Button";
mostCurrent._btnok = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 35;BA.debugLine="Private pnlPtin As Panel";
mostCurrent._pnlptin = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 36;BA.debugLine="Private edtCx As EditText";
mostCurrent._edtcx = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private edtFrac As EditText";
mostCurrent._edtfrac = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 38;BA.debugLine="Dim InfVol As Boolean";
_infvol = false;
 //BA.debugLineNum = 40;BA.debugLine="Private clvNew As CustomListView";
mostCurrent._clvnew = new b4a.Wms.customlistview();
 //BA.debugLineNum = 41;BA.debugLine="Private pnlScan As Panel";
mostCurrent._pnlscan = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 42;BA.debugLine="Private edtQr As EditText";
mostCurrent._edtqr = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 43;BA.debugLine="Private btnScanOk As Button";
mostCurrent._btnscanok = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 44;BA.debugLine="Private btnScanConcluir As Button";
mostCurrent._btnscanconcluir = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 45;BA.debugLine="Private btnScanFinalizar As Button";
mostCurrent._btnscanfinalizar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 46;BA.debugLine="Private lblTitulo As Label";
mostCurrent._lbltitulo = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 47;BA.debugLine="Private lblVersao As Label";
mostCurrent._lblversao = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 48;BA.debugLine="Private btnListaVoltar As Button";
mostCurrent._btnlistavoltar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 49;BA.debugLine="Private todayStr As String";
mostCurrent._todaystr = "";
 //BA.debugLineNum = 50;BA.debugLine="Private tmrAutoOk As Timer";
mostCurrent._tmrautook = new anywheresoftware.b4a.objects.Timer();
 //BA.debugLineNum = 51;BA.debugLine="Private lastInputAt As Long";
_lastinputat = 0L;
 //BA.debugLineNum = 52;BA.debugLine="Private currentItem As Map";
mostCurrent._currentitem = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 53;BA.debugLine="Private pnlChoiceOverlay As Panel";
mostCurrent._pnlchoiceoverlay = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 54;BA.debugLine="Private pnlChoice As Panel";
mostCurrent._pnlchoice = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 55;BA.debugLine="Private pnlCam As Panel";
mostCurrent._pnlcam = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 56;BA.debugLine="Private camScan As QRCodeReaderView";
mostCurrent._camscan = new qrcodereaderviewwrapper.qrCodeReaderViewWrapper();
 //BA.debugLineNum = 57;BA.debugLine="Private btnCamCancelar As Button";
mostCurrent._btncamcancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 58;BA.debugLine="Private rp As RuntimePermissions";
mostCurrent._rp = new anywheresoftware.b4a.objects.RuntimePermissions();
 //BA.debugLineNum = 59;BA.debugLine="Private confScanMode As String";
mostCurrent._confscanmode = "";
 //BA.debugLineNum = 60;BA.debugLine="Private expectedQtyByProd As Map";
mostCurrent._expectedqtybyprod = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 61;BA.debugLine="Private scannedQtyByProd As Map";
mostCurrent._scannedqtybyprod = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 62;BA.debugLine="Private expectedNunota As String";
mostCurrent._expectednunota = "";
 //BA.debugLineNum = 63;BA.debugLine="Private edtQtdScan As EditText";
mostCurrent._edtqtdscan = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 64;BA.debugLine="Private pendingNunotaSc As String";
mostCurrent._pendingnunotasc = "";
 //BA.debugLineNum = 65;BA.debugLine="Private pendingCodprodSc As String";
mostCurrent._pendingcodprodsc = "";
 //BA.debugLineNum = 66;BA.debugLine="Private pendingHasScan As Boolean";
_pendinghasscan = false;
 //BA.debugLineNum = 67;BA.debugLine="Private pnlItensOverlay As Panel";
mostCurrent._pnlitensoverlay = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 68;BA.debugLine="Private pnlItens As Panel";
mostCurrent._pnlitens = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 69;BA.debugLine="Private clvItens As CustomListView";
mostCurrent._clvitens = new b4a.Wms.customlistview();
 //BA.debugLineNum = 70;BA.debugLine="Private btnItensFechar As Button";
mostCurrent._btnitensfechar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 71;BA.debugLine="Private activePedOrig As String";
mostCurrent._activepedorig = "";
 //BA.debugLineNum = 72;BA.debugLine="Private lblScanCodTitle As Label";
mostCurrent._lblscancodtitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 73;BA.debugLine="Private lblScanCodValue As Label";
mostCurrent._lblscancodvalue = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 74;BA.debugLine="Private lblScanQuantTitle As Label";
mostCurrent._lblscanquanttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 75;BA.debugLine="Private lblScanQuantValue As Label";
mostCurrent._lblscanquantvalue = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 76;BA.debugLine="Private lblScanBipadaTitle As Label";
mostCurrent._lblscanbipadatitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 77;BA.debugLine="Private lblScanBipadaValue As Label";
mostCurrent._lblscanbipadavalue = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 78;BA.debugLine="Private lblScanPctTitle As Label";
mostCurrent._lblscanpcttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 79;BA.debugLine="Private lblScanPctValue As Label";
mostCurrent._lblscanpctvalue = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 80;BA.debugLine="Private btnScanVoltar As Button";
mostCurrent._btnscanvoltar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 81;BA.debugLine="Private btnScanCancelar As Button";
mostCurrent._btnscancancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 82;BA.debugLine="Private pnlDoneOverlay As Panel";
mostCurrent._pnldoneoverlay = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 83;BA.debugLine="Private pnlDone As Panel";
mostCurrent._pnldone = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 84;BA.debugLine="Private lblDone As Label";
mostCurrent._lbldone = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 85;BA.debugLine="Private btnDoneVoltar As Button";
mostCurrent._btndonevoltar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 86;BA.debugLine="Private scanBusy As Boolean";
_scanbusy = false;
 //BA.debugLineNum = 87;BA.debugLine="Private lastResolveErrorMsg As String";
mostCurrent._lastresolveerrormsg = "";
 //BA.debugLineNum = 88;BA.debugLine="Private doneAction As String";
mostCurrent._doneaction = "";
 //BA.debugLineNum = 89;BA.debugLine="Private confCacheReady As Boolean";
_confcacheready = false;
 //BA.debugLineNum = 90;BA.debugLine="Private confIsActive As Boolean";
_confisactive = false;
 //BA.debugLineNum = 91;BA.debugLine="End Sub";
return "";
}
public static String  _hidecamscanner() throws Exception{
 //BA.debugLineNum = 748;BA.debugLine="Private Sub HideCamScanner";
 //BA.debugLineNum = 749;BA.debugLine="If camScan.IsInitialized Then camScan.stopScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.stopScan();};
 //BA.debugLineNum = 750;BA.debugLine="If pnlCam.IsInitialized Then pnlCam.Visible = Fal";
if (mostCurrent._pnlcam.IsInitialized()) { 
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 751;BA.debugLine="End Sub";
return "";
}
public static String  _hidedonemodal() throws Exception{
 //BA.debugLineNum = 1443;BA.debugLine="Private Sub HideDoneModal";
 //BA.debugLineNum = 1444;BA.debugLine="If pnlDone.IsInitialized Then pnlDone.Visible = F";
if (mostCurrent._pnldone.IsInitialized()) { 
mostCurrent._pnldone.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 1445;BA.debugLine="If pnlDoneOverlay.IsInitialized Then pnlDoneOverl";
if (mostCurrent._pnldoneoverlay.IsInitialized()) { 
mostCurrent._pnldoneoverlay.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 1446;BA.debugLine="End Sub";
return "";
}
public static String  _hideitenspanel() throws Exception{
 //BA.debugLineNum = 384;BA.debugLine="Private Sub HideItensPanel";
 //BA.debugLineNum = 385;BA.debugLine="If pnlItens.IsInitialized Then pnlItens.Visible =";
if (mostCurrent._pnlitens.IsInitialized()) { 
mostCurrent._pnlitens.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 386;BA.debugLine="If pnlItensOverlay.IsInitialized Then pnlItensOve";
if (mostCurrent._pnlitensoverlay.IsInitialized()) { 
mostCurrent._pnlitensoverlay.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 387;BA.debugLine="End Sub";
return "";
}
public static void  _inifinconf(int _vnum) throws Exception{
ResumableSub_IniFinConf rsub = new ResumableSub_IniFinConf(null,_vnum);
rsub.resume(processBA, null);
}
public static class ResumableSub_IniFinConf extends BA.ResumableSub {
public ResumableSub_IniFinConf(b4a.Wms.modconferencia parent,int _vnum) {
this.parent = parent;
this._vnum = _vnum;
}
b4a.Wms.modconferencia parent;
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
 //BA.debugLineNum = 2484;BA.debugLine="ProgressDialogShow2(\"Processando Conferência... A";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Processando Conferência... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2485;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 2486;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"C";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2487;BA.debugLine="Str = Str & \"<requestBody>\"& Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2488;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\"& Chr(34) &\"Se";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"Separacao"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"1659004302409_2"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2489;BA.debugLine="Str = Str & \"		<entity path=\"& Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2491;BA.debugLine="Str = Str & \"		<dataRow>\"& Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2492;BA.debugLine="Str = Str & \"			<localFields>\"& Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2493;BA.debugLine="Str = Str & \"				<AD_INICONFAPP>\" & vNum & \"</AD_";
_str = _str+"				<AD_INICONFAPP>"+BA.NumberToString(_vnum)+"</AD_INICONFAPP>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2494;BA.debugLine="Str = Str & \"			</localFields>\"& Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2495;BA.debugLine="Str = Str & \"			<key>\"& Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2496;BA.debugLine="Str = Str & \"				<NUSEPARACAO>\"& GNuSep	& \"</NUSE";
_str = _str+"				<NUSEPARACAO>"+BA.NumberToString(parent._gnusep)+"</NUSEPARACAO>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2497;BA.debugLine="Str = Str & \"			</key>\"& Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2498;BA.debugLine="Str = Str & \"		</dataRow>\"& Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2500;BA.debugLine="Str = Str & \"		</dataSet>\"& Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2501;BA.debugLine="Str = Str & \"	<clientEventList/>\"& Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2502;BA.debugLine="Str = Str & \"	</requestBody>\"& Chr(13)";
_str = _str+"	</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2503;BA.debugLine="Str = Str & \"</serviceRequest>\"& Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 2506;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 2507;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2508;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 2509;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_Z38";
 //BA.debugLineNum = 2511;BA.debugLine="Dim jIFin As HttpJob";
_jifin = new b4a.Wms.httpjob();
 //BA.debugLineNum = 2512;BA.debugLine="jIFin.Initialize(\"jobProPedItem\", Me)";
_jifin._initialize /*String*/ (processBA,"jobProPedItem",modconferencia.getObject());
 //BA.debugLineNum = 2513;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 29;
return;
case 29:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 2514;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 2515;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2516;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 2517;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 2519;BA.debugLine="jIFin.PostString(strJob, Str)";
_jifin._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 2520;BA.debugLine="jIFin.GetRequest.SetContentType(\"text/xml;charset";
_jifin._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 2521;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jIFin)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jifin);
 //BA.debugLineNum = 2523;BA.debugLine="Wait For (jIFin) JobDone(jIFin As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jifin));
this.state = 30;
return;
case 30:
//C
this.state = 5;
_jifin = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 2525;BA.debugLine="If jIFin.Success Then";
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
 //BA.debugLineNum = 2526;BA.debugLine="Try";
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
 //BA.debugLineNum = 2529;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 2530;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 2532;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2533;BA.debugLine="root = xml.Parse(jIFin.GetString)";
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jifin._getstring /*String*/ ());
 //BA.debugLineNum = 2534;BA.debugLine="Dim resp As Map";
_resp = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2535;BA.debugLine="resp = root.Get(\"serviceResponse\")";
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 2536;BA.debugLine="Dim atri As Map";
_atri = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2537;BA.debugLine="atri = resp.Get(\"Attributes\")";
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 2538;BA.debugLine="Dim stat As String";
_stat = "";
 //BA.debugLineNum = 2539;BA.debugLine="stat = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 2541;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 2545;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2546;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 2549;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 2550;BA.debugLine="Try";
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
 //BA.debugLineNum = 2552;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbICC \")";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbICC ");
 //BA.debugLineNum = 2553;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 18:
//C
this.state = 19;
this.catchState = 24;
 //BA.debugLineNum = 2555;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("015728713",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 2556;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Me";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 19:
//C
this.state = 22;
this.catchState = 24;
;
 //BA.debugLineNum = 2558;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 2560;BA.debugLine="atualizaExpedi";
_atualizaexpedi();
 if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 2562;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2563;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 2564;BA.debugLine="Msgbox(Fun.decodeBase64(resp.Get(\"statusMessag";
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
 //BA.debugLineNum = 2568;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2569;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 2570;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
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
 //BA.debugLineNum = 2573;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 2574;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 2575;BA.debugLine="Msgbox(\"Erro na conexão: \" & jIFin.ErrorMessage,";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_jifin._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 28:
//C
this.state = -1;
;
 //BA.debugLineNum = 2577;BA.debugLine="jIFin.Release";
_jifin._release /*String*/ ();
 //BA.debugLineNum = 2580;BA.debugLine="End Sub";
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
public static boolean  _isalldone() throws Exception{
 //BA.debugLineNum = 1180;BA.debugLine="Private Sub IsAllDone As Boolean";
 //BA.debugLineNum = 1181;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1182;BA.debugLine="End Sub";
return false;
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _isperiodoaprovacaoativonow() throws Exception{
ResumableSub_IsPeriodoAprovacaoAtivoNow rsub = new ResumableSub_IsPeriodoAprovacaoAtivoNow(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_IsPeriodoAprovacaoAtivoNow extends BA.ResumableSub {
public ResumableSub_IsPeriodoAprovacaoAtivoNow(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _row = null;
String _v = "";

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
 //BA.debugLineNum = 837;BA.debugLine="Dim vSql As String = \"SELECT CASE WHEN ISNULL(ATI";
_vsql = "SELECT CASE WHEN ISNULL(ATIVO,0)=1 AND GETDATE() BETWEEN DTINICICO AND DTFIM THEN 1 ELSE 0 END AS OK FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1";
 //BA.debugLineNum = 838;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 839;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 1:
//if
this.state = 6;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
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
 //BA.debugLineNum = 840;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 841;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 7:
//if
this.state = 12;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 842;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 843;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
if (true) break;

case 13:
//if
this.state = 18;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()==0) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 844;BA.debugLine="Try";
if (true) break;

case 19:
//try
this.state = 24;
this.catchState = 23;
this.state = 21;
if (true) break;

case 21:
//C
this.state = 24;
this.catchState = 23;
 //BA.debugLineNum = 845;BA.debugLine="Dim v As String = \"\" & row.Get(0)";
_v = ""+BA.ObjectToString(_row.Get((int) (0)));
 //BA.debugLineNum = 846;BA.debugLine="Return (v = \"1\")";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(((_v).equals("1"))));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 848;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 850;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loadexpecteditensbypedorig(String _pedorig) throws Exception{
ResumableSub_LoadExpectedItensByPedOrig rsub = new ResumableSub_LoadExpectedItensByPedOrig(null,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoadExpectedItensByPedOrig extends BA.ResumableSub {
public ResumableSub_LoadExpectedItensByPedOrig(b4a.Wms.modconferencia parent,String _pedorig) {
this.parent = parent;
this._pedorig = _pedorig;
}
b4a.Wms.modconferencia parent;
String _pedorig;
String _pednorm = "";
String _pedesc = "";
boolean _ok = false;
Object _resexp = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
String _cod = "";
double _qtd = 0;
int step15;
int limit15;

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
 //BA.debugLineNum = 1486;BA.debugLine="Dim pedNorm As String = (\"\" & pedOrig).Trim";
_pednorm = (""+_pedorig).trim();
 //BA.debugLineNum = 1487;BA.debugLine="If pedNorm = \"\" Then Return False";
if (true) break;

case 1:
//if
this.state = 6;
if ((_pednorm).equals("")) { 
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
 //BA.debugLineNum = 1488;BA.debugLine="Dim pedEsc As String = pedNorm.Replace(\"'\", \"''\")";
_pedesc = _pednorm.replace("'","''");
 //BA.debugLineNum = 1489;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 44;
return;
case 44:
//C
this.state = 7;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1490;BA.debugLine="If ok = False Then Return False";
if (true) break;

case 7:
//if
this.state = 12;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1491;BA.debugLine="Wait For (ExecuteRows(\"SELECT CODPROD, SUM(QTDDES";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerows("SELECT CODPROD, SUM(QTDDEST) AS QTD "+"FROM AD_EXPEDIWMS WITH (NOLOCK) "+"WHERE LTRIM(RTRIM(PEDORIG)) = '"+_pedesc+"' "+"GROUP BY CODPROD "+"ORDER BY CODPROD "));
this.state = 45;
return;
case 45:
//C
this.state = 13;
_resexp = (Object) result[0];
;
 //BA.debugLineNum = 1496;BA.debugLine="Dim rows As List = ObjToList(resExp)";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_resexp);
 //BA.debugLineNum = 1497;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 13:
//if
this.state = 18;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1498;BA.debugLine="If expectedQtyByProd.IsInitialized = False Then";
if (true) break;

case 19:
//if
this.state = 24;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 21;
}else {
this.state = 23;
}if (true) break;

case 21:
//C
this.state = 24;
 //BA.debugLineNum = 1499;BA.debugLine="expectedQtyByProd.Initialize";
parent.mostCurrent._expectedqtybyprod.Initialize();
 if (true) break;

case 23:
//C
this.state = 24;
 //BA.debugLineNum = 1501;BA.debugLine="expectedQtyByProd.Clear";
parent.mostCurrent._expectedqtybyprod.Clear();
 if (true) break;
;
 //BA.debugLineNum = 1503;BA.debugLine="If scannedQtyByProd.IsInitialized = False Then sc";

case 24:
//if
this.state = 29;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 26;
;}if (true) break;

case 26:
//C
this.state = 29;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 29:
//C
this.state = 30;
;
 //BA.debugLineNum = 1504;BA.debugLine="For i = 0 To rows.Size - 1";
if (true) break;

case 30:
//for
this.state = 43;
step15 = 1;
limit15 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 46;
if (true) break;

case 46:
//C
this.state = 43;
if ((step15 > 0 && _i <= limit15) || (step15 < 0 && _i >= limit15)) this.state = 32;
if (true) break;

case 47:
//C
this.state = 46;
_i = ((int)(0 + _i + step15)) ;
if (true) break;

case 32:
//C
this.state = 33;
 //BA.debugLineNum = 1505;BA.debugLine="Dim elementData As List = rows.Get(i)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 1506;BA.debugLine="Dim cod As String = NormalizeNum(elementData.Get";
_cod = _normalizenum(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 1507;BA.debugLine="Dim qtd As Double = ToDouble(elementData.Get(1))";
_qtd = _todouble(_elementdata.Get((int) (1)));
 //BA.debugLineNum = 1508;BA.debugLine="If cod <> \"\" Then";
if (true) break;

case 33:
//if
this.state = 42;
if ((_cod).equals("") == false) { 
this.state = 35;
}if (true) break;

case 35:
//C
this.state = 36;
 //BA.debugLineNum = 1509;BA.debugLine="expectedQtyByProd.Put(cod, qtd)";
parent.mostCurrent._expectedqtybyprod.Put((Object)(_cod),(Object)(_qtd));
 //BA.debugLineNum = 1510;BA.debugLine="If scannedQtyByProd.ContainsKey(cod) = False Th";
if (true) break;

case 36:
//if
this.state = 41;
if (parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_cod))==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 38;
;}if (true) break;

case 38:
//C
this.state = 41;
parent.mostCurrent._scannedqtybyprod.Put((Object)(_cod),(Object)(0.0));
if (true) break;

case 41:
//C
this.state = 42;
;
 if (true) break;

case 42:
//C
this.state = 47;
;
 if (true) break;
if (true) break;

case 43:
//C
this.state = -1;
;
 //BA.debugLineNum = 1513;BA.debugLine="Return expectedQtyByProd.Size > 0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._expectedqtybyprod.getSize()>0));return;};
 //BA.debugLineNum = 1514;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _loadpedidos() throws Exception{
ResumableSub_LoadPedidos rsub = new ResumableSub_LoadPedidos(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_LoadPedidos extends BA.ResumableSub {
public ResumableSub_LoadPedidos(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _vsqlpedidos = "";
anywheresoftware.b4a.objects.collections.Map _rped = null;
anywheresoftware.b4a.objects.collections.List _rowspedidos = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
String _pedorig = "";
String _cliente = "";
String _nunota = "";
String _numnota = "";
String _pedsepara = "";
anywheresoftware.b4a.objects.collections.Map _tag = null;
int step18;
int limit18;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 509;BA.debugLine="clvNew.Clear";
parent.mostCurrent._clvnew._clear /*String*/ ();
 //BA.debugLineNum = 510;BA.debugLine="clvNew.AsView.Color = Colors.White";
parent.mostCurrent._clvnew._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 511;BA.debugLine="ProgressDialogShow2(\"Carregando pedidos para conf";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando pedidos para conferência..."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 512;BA.debugLine="Dim vSqlPedidos As String";
_vsqlpedidos = "";
 //BA.debugLineNum = 513;BA.debugLine="vSqlPedidos = \"SELECT TOP 2 A.PEDORIG, ISNULL(A.C";
_vsqlpedidos = "SELECT TOP 2 A.PEDORIG, ISNULL(A.CLIENTE, '') AS CLIENTE "+"FROM AD_ACOMPWMS A WITH (NOLOCK) "+"WHERE A.DTLIBERADO IS NOT NULL "+"AND A.PEDORIG IS NOT NULL "+"ORDER BY A.DTLIBERADO DESC";
 //BA.debugLineNum = 518;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSqlPedidos)) Com";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsqlpedidos));
this.state = 18;
return;
case 18:
//C
this.state = 1;
_rped = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 519;BA.debugLine="If rPed.IsInitialized = False Or rPed.GetDefault(";
if (true) break;

case 1:
//if
this.state = 4;
if (_rped.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_rped.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 520;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 521;BA.debugLine="Msgbox(\"Erro ao carregar pedidos: \" & rPed.GetDe";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao carregar pedidos: "+BA.ObjectToString(_rped.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 522;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 524;BA.debugLine="Dim rowsPedidos As List = ObjToList(rPed.Get(\"ROW";
_rowspedidos = new anywheresoftware.b4a.objects.collections.List();
_rowspedidos = _objtolist(_rped.Get((Object)("ROWS")));
 //BA.debugLineNum = 525;BA.debugLine="If rowsPedidos.IsInitialized = False Or rowsPedid";
if (true) break;

case 5:
//if
this.state = 8;
if (_rowspedidos.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rowspedidos.getSize()==0) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 526;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 527;BA.debugLine="Msgbox(\"Sem pedidos liberados nos últimos 5 dias";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Sem pedidos liberados nos últimos 5 dias."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 528;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 530;BA.debugLine="For i = 0 To rowsPedidos.Size - 1";

case 8:
//for
this.state = 17;
step18 = 1;
limit18 = (int) (_rowspedidos.getSize()-1);
_i = (int) (0) ;
this.state = 19;
if (true) break;

case 19:
//C
this.state = 17;
if ((step18 > 0 && _i <= limit18) || (step18 < 0 && _i >= limit18)) this.state = 10;
if (true) break;

case 20:
//C
this.state = 19;
_i = ((int)(0 + _i + step18)) ;
if (true) break;

case 10:
//C
this.state = 11;
 //BA.debugLineNum = 531;BA.debugLine="Dim elementData As List = rowsPedidos.Get(i)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rowspedidos.Get(_i)));
 //BA.debugLineNum = 532;BA.debugLine="Dim pedorig As String = (\"\" & elementData.Get(0)";
_pedorig = (""+BA.ObjectToString(_elementdata.Get((int) (0)))).trim();
 //BA.debugLineNum = 533;BA.debugLine="Dim cliente As String = \"\"";
_cliente = "";
 //BA.debugLineNum = 534;BA.debugLine="If elementData.IsInitialized And elementData.Siz";
if (true) break;

case 11:
//if
this.state = 16;
if (_elementdata.IsInitialized() && _elementdata.getSize()>1) { 
this.state = 13;
;}if (true) break;

case 13:
//C
this.state = 16;
_cliente = (""+BA.ObjectToString(_elementdata.Get((int) (1)))).trim();
if (true) break;

case 16:
//C
this.state = 20;
;
 //BA.debugLineNum = 535;BA.debugLine="Dim nunota As String = \"\"";
_nunota = "";
 //BA.debugLineNum = 536;BA.debugLine="Dim numnota As String = \"\"";
_numnota = "";
 //BA.debugLineNum = 537;BA.debugLine="Dim pedsepara As String = \"\"";
_pedsepara = "";
 //BA.debugLineNum = 538;BA.debugLine="Dim tag As Map";
_tag = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 539;BA.debugLine="tag.Initialize";
_tag.Initialize();
 //BA.debugLineNum = 540;BA.debugLine="tag.Put(\"NUMNOTA\", numnota)";
_tag.Put((Object)("NUMNOTA"),(Object)(_numnota));
 //BA.debugLineNum = 541;BA.debugLine="tag.Put(\"NUNOTA\", nunota)";
_tag.Put((Object)("NUNOTA"),(Object)(_nunota));
 //BA.debugLineNum = 542;BA.debugLine="tag.Put(\"PEDORIG\", pedorig)";
_tag.Put((Object)("PEDORIG"),(Object)(_pedorig));
 //BA.debugLineNum = 543;BA.debugLine="tag.Put(\"PEDSEPARA\", pedsepara)";
_tag.Put((Object)("PEDSEPARA"),(Object)(_pedsepara));
 //BA.debugLineNum = 544;BA.debugLine="tag.Put(\"CLIENTE\", cliente)";
_tag.Put((Object)("CLIENTE"),(Object)(_cliente));
 //BA.debugLineNum = 545;BA.debugLine="clvNew.Add(CreateItem(pedorig, nunota, pedsepara";
parent.mostCurrent._clvnew._add /*String*/ (_createitem(_pedorig,_nunota,_pedsepara,parent.mostCurrent._clvnew._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)),(Object)(_tag.getObject()));
 if (true) break;
if (true) break;

case 17:
//C
this.state = -1;
;
 //BA.debugLineNum = 547;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 548;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _normalizenum(Object _s) throws Exception{
String _v = "";
 //BA.debugLineNum = 1778;BA.debugLine="Private Sub NormalizeNum(s As Object) As String";
 //BA.debugLineNum = 1779;BA.debugLine="Dim v As String = \"\" & s";
_v = ""+BA.ObjectToString(_s);
 //BA.debugLineNum = 1780;BA.debugLine="v = v.Trim";
_v = _v.trim();
 //BA.debugLineNum = 1781;BA.debugLine="If v.Length = 0 Then Return \"\"";
if (_v.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 1782;BA.debugLine="If v.ToLowerCase = \"null\" Then Return \"\"";
if ((_v.toLowerCase()).equals("null")) { 
if (true) return "";};
 //BA.debugLineNum = 1783;BA.debugLine="Do While v.Length > 1 And v.StartsWith(\"0\")";
while (_v.length()>1 && _v.startsWith("0")) {
 //BA.debugLineNum = 1784;BA.debugLine="v = v.SubString(1)";
_v = _v.substring((int) (1));
 }
;
 //BA.debugLineNum = 1786;BA.debugLine="Return v";
if (true) return _v;
 //BA.debugLineNum = 1787;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _objtolist(Object _o) throws Exception{
anywheresoftware.b4a.objects.collections.List _out = null;
anywheresoftware.b4a.objects.collections.List _lw = null;
 //BA.debugLineNum = 1632;BA.debugLine="Private Sub ObjToList(o As Object) As List";
 //BA.debugLineNum = 1633;BA.debugLine="Dim out As List";
_out = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1634;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1635;BA.debugLine="If o = Null Then Return out";
if (_o== null) { 
if (true) return _out;};
 //BA.debugLineNum = 1636;BA.debugLine="Try";
try { //BA.debugLineNum = 1637;BA.debugLine="Dim lw As List = o";
_lw = new anywheresoftware.b4a.objects.collections.List();
_lw = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o));
 //BA.debugLineNum = 1638;BA.debugLine="If lw.IsInitialized Then Return lw";
if (_lw.IsInitialized()) { 
if (true) return _lw;};
 } 
       catch (Exception e8) {
			processBA.setLastException(e8); };
 //BA.debugLineNum = 1641;BA.debugLine="Try";
try { //BA.debugLineNum = 1642;BA.debugLine="out.Initialize2(o)";
_out.Initialize2((anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o)));
 } 
       catch (Exception e12) {
			processBA.setLastException(e12); };
 //BA.debugLineNum = 1645;BA.debugLine="Return out";
if (true) return _out;
 //BA.debugLineNum = 1646;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _parsenpq(String _s) throws Exception{
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.keywords.Regex.MatcherWrapper _m = null;
 //BA.debugLineNum = 1767;BA.debugLine="Private Sub ParseNPQ(s As String) As Map";
 //BA.debugLineNum = 1768;BA.debugLine="Dim r As Map";
_r = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1769;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 1770;BA.debugLine="Dim m As Matcher = Regex.Matcher(\"(?i)N(\\d+)P(\\d+";
_m = new anywheresoftware.b4a.keywords.Regex.MatcherWrapper();
_m = anywheresoftware.b4a.keywords.Common.Regex.Matcher("(?i)N(\\d+)P(\\d+)Q(\\d+(?:\\.\\d+)?)",_s);
 //BA.debugLineNum = 1771;BA.debugLine="If m.Find = False Then Return r";
if (_m.Find()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return _r;};
 //BA.debugLineNum = 1772;BA.debugLine="r.Put(\"NUNOTA\", m.Group(1))";
_r.Put((Object)("NUNOTA"),(Object)(_m.Group((int) (1))));
 //BA.debugLineNum = 1773;BA.debugLine="r.Put(\"CODPROD\", m.Group(2))";
_r.Put((Object)("CODPROD"),(Object)(_m.Group((int) (2))));
 //BA.debugLineNum = 1774;BA.debugLine="r.Put(\"QUANT\", m.Group(3))";
_r.Put((Object)("QUANT"),(Object)(_m.Group((int) (3))));
 //BA.debugLineNum = 1775;BA.debugLine="Return r";
if (true) return _r;
 //BA.debugLineNum = 1776;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _parseprodqty(String _s) throws Exception{
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.keywords.Regex.MatcherWrapper _m = null;
 //BA.debugLineNum = 1656;BA.debugLine="Private Sub ParseProdQty(s As String) As Map";
 //BA.debugLineNum = 1657;BA.debugLine="Dim r As Map";
_r = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1658;BA.debugLine="r.Initialize";
_r.Initialize();
 //BA.debugLineNum = 1659;BA.debugLine="Dim m As Matcher = Regex.Matcher(\"(?i)(\\d+)Q(\\d+(";
_m = new anywheresoftware.b4a.keywords.Regex.MatcherWrapper();
_m = anywheresoftware.b4a.keywords.Common.Regex.Matcher("(?i)(\\d+)Q(\\d+(?:\\.\\d+)?)",_s);
 //BA.debugLineNum = 1660;BA.debugLine="If m.Find = False Then Return r";
if (_m.Find()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return _r;};
 //BA.debugLineNum = 1661;BA.debugLine="r.Put(\"CODPROD\", m.Group(1))";
_r.Put((Object)("CODPROD"),(Object)(_m.Group((int) (1))));
 //BA.debugLineNum = 1662;BA.debugLine="r.Put(\"QUANT\", ToDouble(m.Group(2)))";
_r.Put((Object)("QUANT"),(Object)(_todouble((Object)(_m.Group((int) (2))))));
 //BA.debugLineNum = 1663;BA.debugLine="Return r";
if (true) return _r;
 //BA.debugLineNum = 1664;BA.debugLine="End Sub";
return null;
}
public static String  _pnlchoiceoverlay_click() throws Exception{
 //BA.debugLineNum = 715;BA.debugLine="Sub pnlChoiceOverlay_Click";
 //BA.debugLineNum = 716;BA.debugLine="CloseChoiceModal";
_closechoicemodal();
 //BA.debugLineNum = 717;BA.debugLine="End Sub";
return "";
}
public static String  _pnldoneoverlay_click() throws Exception{
 //BA.debugLineNum = 1448;BA.debugLine="Sub pnlDoneOverlay_Click";
 //BA.debugLineNum = 1449;BA.debugLine="btnDoneVoltar_Click";
_btndonevoltar_click();
 //BA.debugLineNum = 1450;BA.debugLine="End Sub";
return "";
}
public static String  _pnlitensoverlay_click() throws Exception{
 //BA.debugLineNum = 1475;BA.debugLine="Sub pnlItensOverlay_Click";
 //BA.debugLineNum = 1476;BA.debugLine="HideItensPanel";
_hideitenspanel();
 //BA.debugLineNum = 1477;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 1478;BA.debugLine="End Sub";
return "";
}
public static String  _preencherclv(anywheresoftware.b4a.objects.collections.List _dados) throws Exception{
anywheresoftware.b4a.objects.collections.List _elemento = null;
int _i = 0;
 //BA.debugLineNum = 2289;BA.debugLine="Sub PreencherCLV(dados As List)";
 //BA.debugLineNum = 2291;BA.debugLine="clv3.Clear";
mostCurrent._clv3._clear /*String*/ ();
 //BA.debugLineNum = 2292;BA.debugLine="For Each elemento As List In dados";
_elemento = new anywheresoftware.b4a.objects.collections.List();
{
final anywheresoftware.b4a.BA.IterableList group2 = _dados;
final int groupLen2 = group2.getSize()
;int index2 = 0;
;
for (; index2 < groupLen2;index2++){
_elemento = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(group2.Get(index2)));
 //BA.debugLineNum = 2293;BA.debugLine="clv3.Add(CreateListItem( _             elemento.";
mostCurrent._clv3._add /*String*/ (_createlistitem(BA.ObjectToString(_elemento.Get((int) (2))),BA.ObjectToString(_elemento.Get((int) (1))),"Pedido: "+BA.ObjectToString(_elemento.Get((int) (0))),BA.ObjectToString(_elemento.Get((int) (6))),mostCurrent._clv3._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)),_elemento.Get((int) (0)));
 }
};
 //BA.debugLineNum = 2303;BA.debugLine="tbSep.Initialize";
_tbsep.Initialize();
 //BA.debugLineNum = 2304;BA.debugLine="For i = 0 To elemento.Size -1";
{
final int step6 = 1;
final int limit6 = (int) (_elemento.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 2305;BA.debugLine="tbSep.NUNOTA(i)  		= elemento.Get(0)";
_tbsep.NUNOTA /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (0)));
 //BA.debugLineNum = 2306;BA.debugLine="tbSep.DESCR_SITUACAO(i) = elemento.Get(1)";
_tbsep.DESCR_SITUACAO /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (1)));
 //BA.debugLineNum = 2307;BA.debugLine="tbSep.CLIENTEORI(i)  	= elemento.Get(2)";
_tbsep.CLIENTEORI /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (2)));
 //BA.debugLineNum = 2308;BA.debugLine="tbSep.ORDEMCARGA(i)  	= elemento.Get(3)";
_tbsep.ORDEMCARGA /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (3)));
 //BA.debugLineNum = 2309;BA.debugLine="tbSep.NUCONFERENCIA(i)  = elemento.Get(4)";
_tbsep.NUCONFERENCIA /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (4)));
 //BA.debugLineNum = 2310;BA.debugLine="tbSep.CODUSUCONF(i)     = elemento.Get(5)";
_tbsep.CODUSUCONF /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (5)));
 //BA.debugLineNum = 2311;BA.debugLine="tbSep.DEST(i)     		= elemento.Get(6)";
_tbsep.DEST /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (6)));
 //BA.debugLineNum = 2312;BA.debugLine="tbSep.NUSEPARACAO(i)	= elemento.Get(7)";
_tbsep.NUSEPARACAO /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (7)));
 //BA.debugLineNum = 2313;BA.debugLine="tbSep.QTDVOL(i)			= elemento.Get(10)";
_tbsep.QTDVOL /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (10)));
 //BA.debugLineNum = 2314;BA.debugLine="tbSep.CAIXA(i)			= elemento.Get(11)";
_tbsep.CAIXA /*String[]*/ [_i] = BA.ObjectToString(_elemento.Get((int) (11)));
 }
};
 //BA.debugLineNum = 2317;BA.debugLine="End Sub";
return "";
}
public static void  _prefetchpedidocache() throws Exception{
ResumableSub_PrefetchPedidoCache rsub = new ResumableSub_PrefetchPedidoCache(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_PrefetchPedidoCache extends BA.ResumableSub {
public ResumableSub_PrefetchPedidoCache(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _pedorig = "";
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
 //BA.debugLineNum = 681;BA.debugLine="If currentItem.IsInitialized = False Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 682;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"PE";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 683;BA.debugLine="If pedorig = \"\" Then Return";
if (true) break;

case 7:
//if
this.state = 12;
if ((_pedorig).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) return ;
if (true) break;

case 12:
//C
this.state = -1;
;
 //BA.debugLineNum = 684;BA.debugLine="ProgressDialogShow2(\"Carregando itens do pedido..";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando itens do pedido..."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 685;BA.debugLine="Wait For (EnsurePedidoCache(pedorig)) Complete (o";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _ensurepedidocache(_pedorig));
this.state = 13;
return;
case 13:
//C
this.state = -1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 686;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 687;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static boolean  _prepareexpectedfromcurrentitem() throws Exception{
Object _itemsobj = null;
anywheresoftware.b4a.objects.collections.Map _m = null;
String _k = "";
String _erpnun = "";
 //BA.debugLineNum = 689;BA.debugLine="Private Sub PrepareExpectedFromCurrentItem As Bool";
 //BA.debugLineNum = 690;BA.debugLine="If currentItem.IsInitialized = False Then Return";
if (mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 691;BA.debugLine="Dim itemsObj As Object = currentItem.Get(\"ITEMS\")";
_itemsobj = mostCurrent._currentitem.Get((Object)("ITEMS"));
 //BA.debugLineNum = 692;BA.debugLine="If itemsObj = Null Then Return False";
if (_itemsobj== null) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 693;BA.debugLine="Dim m As Map";
_m = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 694;BA.debugLine="Try";
try { //BA.debugLineNum = 695;BA.debugLine="m = itemsObj";
_m = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_itemsobj));
 } 
       catch (Exception e8) {
			processBA.setLastException(e8); //BA.debugLineNum = 697;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 699;BA.debugLine="If m.IsInitialized = False Or m.Size = 0 Then Ret";
if (_m.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _m.getSize()==0) { 
if (true) return anywheresoftware.b4a.keywords.Common.False;};
 //BA.debugLineNum = 700;BA.debugLine="expectedQtyByProd.Initialize";
mostCurrent._expectedqtybyprod.Initialize();
 //BA.debugLineNum = 701;BA.debugLine="scannedQtyByProd.Initialize";
mostCurrent._scannedqtybyprod.Initialize();
 //BA.debugLineNum = 702;BA.debugLine="For Each k As String In m.Keys";
{
final anywheresoftware.b4a.BA.IterableList group13 = _m.Keys();
final int groupLen13 = group13.getSize()
;int index13 = 0;
;
for (; index13 < groupLen13;index13++){
_k = BA.ObjectToString(group13.Get(index13));
 //BA.debugLineNum = 703;BA.debugLine="expectedQtyByProd.Put(k, ToDouble(m.Get(k)))";
mostCurrent._expectedqtybyprod.Put((Object)(_k),(Object)(_todouble(_m.Get((Object)(_k)))));
 //BA.debugLineNum = 704;BA.debugLine="scannedQtyByProd.Put(k, 0.0)";
mostCurrent._scannedqtybyprod.Put((Object)(_k),(Object)(0.0));
 }
};
 //BA.debugLineNum = 706;BA.debugLine="Dim erpNun As String = NormalizeNum(currentItem.G";
_erpnun = _normalizenum(mostCurrent._currentitem.Get((Object)("NUNOTA_CAB")));
 //BA.debugLineNum = 707;BA.debugLine="If erpNun <> \"\" Then";
if ((_erpnun).equals("") == false) { 
 //BA.debugLineNum = 708;BA.debugLine="expectedNunota = erpNun";
mostCurrent._expectednunota = _erpnun;
 }else {
 //BA.debugLineNum = 710;BA.debugLine="expectedNunota = NormalizeNum(currentItem.Get(\"N";
mostCurrent._expectednunota = _normalizenum(mostCurrent._currentitem.Get((Object)("NUNOTA_WMS")));
 };
 //BA.debugLineNum = 712;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 713;BA.debugLine="End Sub";
return false;
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 9;BA.debugLine="Type meuTypeSep (NUNOTA(99) As String, DESCR_SITU";
;
 //BA.debugLineNum = 10;BA.debugLine="Dim tbSep As meuTypeSep";
_tbsep = new b4a.Wms.modconferencia._meutypesep();
 //BA.debugLineNum = 11;BA.debugLine="Dim GNunota,GNuSep,GNuconf As Int";
_gnunota = 0;
_gnusep = 0;
_gnuconf = 0;
 //BA.debugLineNum = 12;BA.debugLine="Dim GEnd,Status As String";
_gend = "";
_status = "";
 //BA.debugLineNum = 14;BA.debugLine="Dim atuaLista As Boolean = False";
_atualista = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 15;BA.debugLine="End Sub";
return "";
}
public static String  _refreshitenslist() throws Exception{
int _w = 0;
anywheresoftware.b4a.objects.collections.List _keys = null;
String _k = "";
String _cod = "";
double _expected = 0;
double _scanned = 0;
 //BA.debugLineNum = 389;BA.debugLine="Private Sub RefreshItensList";
 //BA.debugLineNum = 390;BA.debugLine="If clvItens.IsInitialized = False Then Return";
if (mostCurrent._clvitens.IsInitialized /*boolean*/ ()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 391;BA.debugLine="If expectedQtyByProd.IsInitialized = False Then R";
if (mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 392;BA.debugLine="clvItens.Clear";
mostCurrent._clvitens._clear /*String*/ ();
 //BA.debugLineNum = 393;BA.debugLine="Dim w As Int = clvItens.AsView.Width";
_w = mostCurrent._clvitens._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth();
 //BA.debugLineNum = 394;BA.debugLine="If w <= 0 And pnlItens.IsInitialized Then w = pnl";
if (_w<=0 && mostCurrent._pnlitens.IsInitialized()) { 
_w = mostCurrent._pnlitens.getWidth();};
 //BA.debugLineNum = 395;BA.debugLine="If w <= 0 Then w = 100%x - 24dip";
if (_w<=0) { 
_w = (int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));};
 //BA.debugLineNum = 396;BA.debugLine="Dim keys As List";
_keys = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 397;BA.debugLine="keys.Initialize";
_keys.Initialize();
 //BA.debugLineNum = 398;BA.debugLine="For Each k As String In expectedQtyByProd.Keys";
{
final anywheresoftware.b4a.BA.IterableList group9 = mostCurrent._expectedqtybyprod.Keys();
final int groupLen9 = group9.getSize()
;int index9 = 0;
;
for (; index9 < groupLen9;index9++){
_k = BA.ObjectToString(group9.Get(index9));
 //BA.debugLineNum = 399;BA.debugLine="keys.Add(k)";
_keys.Add((Object)(_k));
 }
};
 //BA.debugLineNum = 401;BA.debugLine="keys.Sort(True)";
_keys.Sort(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 402;BA.debugLine="For Each cod As String In keys";
{
final anywheresoftware.b4a.BA.IterableList group13 = _keys;
final int groupLen13 = group13.getSize()
;int index13 = 0;
;
for (; index13 < groupLen13;index13++){
_cod = BA.ObjectToString(group13.Get(index13));
 //BA.debugLineNum = 403;BA.debugLine="Dim expected As Double = ToDouble(expectedQtyByP";
_expected = _todouble(mostCurrent._expectedqtybyprod.Get((Object)(_cod)));
 //BA.debugLineNum = 404;BA.debugLine="Dim scanned As Double = 0";
_scanned = 0;
 //BA.debugLineNum = 405;BA.debugLine="If scannedQtyByProd.IsInitialized And scannedQty";
if (mostCurrent._scannedqtybyprod.IsInitialized() && mostCurrent._scannedqtybyprod.ContainsKey((Object)(_cod))) { 
_scanned = _todouble(mostCurrent._scannedqtybyprod.Get((Object)(_cod)));};
 //BA.debugLineNum = 406;BA.debugLine="clvItens.Add(CreateItensRow(cod, expected, scann";
mostCurrent._clvitens._add /*String*/ (_createitensrow(_cod,_expected,_scanned,_w,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (92)),(Object)(_cod));
 }
};
 //BA.debugLineNum = 408;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveconfcodbyped(String _pedcol,String _pedorig) throws Exception{
ResumableSub_ResolveConfCodByPed rsub = new ResumableSub_ResolveConfCodByPed(null,_pedcol,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveConfCodByPed extends BA.ResumableSub {
public ResumableSub_ResolveConfCodByPed(b4a.Wms.modconferencia parent,String _pedcol,String _pedorig) {
this.parent = parent;
this._pedcol = _pedcol;
this._pedorig = _pedorig;
}
b4a.Wms.modconferencia parent;
String _pedcol;
String _pedorig;
long _z0 = 0L;
String _ped = "";
String _pedesc = "";
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _row = null;
long _v = 0L;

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
 //BA.debugLineNum = 1806;BA.debugLine="Dim z0 As Long = 0";
_z0 = (long) (0);
 //BA.debugLineNum = 1807;BA.debugLine="Dim ped As String = (\"\" & pedorig).Trim";
_ped = (""+_pedorig).trim();
 //BA.debugLineNum = 1808;BA.debugLine="If ped = \"\" Then Return z0";
if (true) break;

case 1:
//if
this.state = 6;
if ((_ped).equals("")) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1809;BA.debugLine="Dim pedEsc As String = ped.Replace(\"'\", \"''\")";
_pedesc = _ped.replace("'","''");
 //BA.debugLineNum = 1810;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 COD FROM AD_CO";
_vsql = "SELECT TOP 1 COD FROM AD_CONFWMS WITH (NOLOCK) WHERE LTRIM(RTRIM("+_pedcol+")) = '"+_pedesc+"'";
 //BA.debugLineNum = 1811;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 31;
return;
case 31:
//C
this.state = 7;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1812;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 7:
//if
this.state = 12;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1813;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1814;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 13:
//if
this.state = 18;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1815;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 1816;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
if (true) break;

case 19:
//if
this.state = 24;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()==0) { 
this.state = 21;
;}if (true) break;

case 21:
//C
this.state = 24;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 24:
//C
this.state = 25;
;
 //BA.debugLineNum = 1817;BA.debugLine="Try";
if (true) break;

case 25:
//try
this.state = 30;
this.catchState = 29;
this.state = 27;
if (true) break;

case 27:
//C
this.state = 30;
this.catchState = 29;
 //BA.debugLineNum = 1818;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 1819;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 1820;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 29:
//C
this.state = 30;
this.catchState = 0;
 //BA.debugLineNum = 1822;BA.debugLine="Return z0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
 if (true) break;
if (true) break;

case 30:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1824;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveexpectedqtybypedorigcodprod(String _pedorig,String _codprod) throws Exception{
ResumableSub_ResolveExpectedQtyByPedOrigCodProd rsub = new ResumableSub_ResolveExpectedQtyByPedOrigCodProd(null,_pedorig,_codprod);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveExpectedQtyByPedOrigCodProd extends BA.ResumableSub {
public ResumableSub_ResolveExpectedQtyByPedOrigCodProd(b4a.Wms.modconferencia parent,String _pedorig,String _codprod) {
this.parent = parent;
this._pedorig = _pedorig;
this._codprod = _codprod;
}
b4a.Wms.modconferencia parent;
String _pedorig;
String _codprod;
String _pednorm = "";
String _codnorm = "";
String _pedesc = "";
String _codexpr = "";
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
double _qtd = 0;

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
 //BA.debugLineNum = 1667;BA.debugLine="lastResolveErrorMsg = \"\"";
parent.mostCurrent._lastresolveerrormsg = "";
 //BA.debugLineNum = 1668;BA.debugLine="Dim pedNorm As String = (\"\" & pedOrig).Trim";
_pednorm = (""+_pedorig).trim();
 //BA.debugLineNum = 1669;BA.debugLine="Dim codNorm As String = NormalizeNum(codprod)";
_codnorm = _normalizenum((Object)(_codprod));
 //BA.debugLineNum = 1670;BA.debugLine="If pedNorm = \"\" Or codNorm = \"\" Then Return 0.0";
if (true) break;

case 1:
//if
this.state = 6;
if ((_pednorm).equals("") || (_codnorm).equals("")) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0.0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1671;BA.debugLine="Dim pedEsc As String = pedNorm.Replace(\"'\", \"''\")";
_pedesc = _pednorm.replace("'","''");
 //BA.debugLineNum = 1672;BA.debugLine="Dim codExpr As String";
_codexpr = "";
 //BA.debugLineNum = 1673;BA.debugLine="If IsNumber(codNorm) Then";
if (true) break;

case 7:
//if
this.state = 12;
if (anywheresoftware.b4a.keywords.Common.IsNumber(_codnorm)) { 
this.state = 9;
}else {
this.state = 11;
}if (true) break;

case 9:
//C
this.state = 12;
 //BA.debugLineNum = 1674;BA.debugLine="codExpr = codNorm";
_codexpr = _codnorm;
 if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 1676;BA.debugLine="codExpr = SqlQuote(codNorm)";
_codexpr = _sqlquote(_codnorm);
 if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1678;BA.debugLine="Dim vSql As String = \"SELECT SUM(QTDDEST) AS QTD";
_vsql = "SELECT SUM(QTDDEST) AS QTD "+"FROM AD_EXPEDIWMS WITH (NOLOCK) "+"WHERE LTRIM(RTRIM(PEDORIG)) = '"+_pedesc+"' "+"AND CODPROD = "+_codexpr+" "+"GROUP BY CODPROD";
 //BA.debugLineNum = 1683;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 29;
return;
case 29:
//C
this.state = 13;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1684;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 13:
//if
this.state = 16;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 15;
}if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 1685;BA.debugLine="lastResolveErrorMsg = \"\" & r.GetDefault(\"MSG\", \"";
parent.mostCurrent._lastresolveerrormsg = ""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")));
 //BA.debugLineNum = 1686;BA.debugLine="Return -1.0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(-1.0));return;};
 if (true) break;

case 16:
//C
this.state = 17;
;
 //BA.debugLineNum = 1688;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1689;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 17:
//if
this.state = 22;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 19;
;}if (true) break;

case 19:
//C
this.state = 22;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0.0));return;};
if (true) break;

case 22:
//C
this.state = 23;
;
 //BA.debugLineNum = 1690;BA.debugLine="Dim elementData As List = rows.Get(0)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 1691;BA.debugLine="If elementData.IsInitialized = False Or elementDa";
if (true) break;

case 23:
//if
this.state = 28;
if (_elementdata.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _elementdata.getSize()==0) { 
this.state = 25;
;}if (true) break;

case 25:
//C
this.state = 28;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0.0));return;};
if (true) break;

case 28:
//C
this.state = -1;
;
 //BA.debugLineNum = 1692;BA.debugLine="Dim qtd As Double = ToDouble(elementData.Get(0))";
_qtd = _todouble(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 1693;BA.debugLine="Return qtd";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_qtd));return;};
 //BA.debugLineNum = 1694;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolvenextconfcod() throws Exception{
ResumableSub_ResolveNextConfCod rsub = new ResumableSub_ResolveNextConfCod(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveNextConfCod extends BA.ResumableSub {
public ResumableSub_ResolveNextConfCod(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
long _z0 = 0L;
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _row = null;
long _v = 0L;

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
 //BA.debugLineNum = 1827;BA.debugLine="Dim z0 As Long = 0";
_z0 = (long) (0);
 //BA.debugLineNum = 1828;BA.debugLine="Dim vSql As String = \"SELECT ISNULL(MAX(COD),0) +";
_vsql = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFWMS WITH (NOLOCK)";
 //BA.debugLineNum = 1829;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1830;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 1:
//if
this.state = 6;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1831;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1832;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 7:
//if
this.state = 12;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1833;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 1834;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
if (true) break;

case 13:
//if
this.state = 18;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()==0) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1835;BA.debugLine="Try";
if (true) break;

case 19:
//try
this.state = 24;
this.catchState = 23;
this.state = 21;
if (true) break;

case 21:
//C
this.state = 24;
this.catchState = 23;
 //BA.debugLineNum = 1836;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 1837;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 1838;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 1840;BA.debugLine="Return z0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1842;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolvenunotafromnumnota(String _numnota) throws Exception{
ResumableSub_ResolveNunotaFromNumNota rsub = new ResumableSub_ResolveNunotaFromNumNota(null,_numnota);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveNunotaFromNumNota extends BA.ResumableSub {
public ResumableSub_ResolveNunotaFromNumNota(b4a.Wms.modconferencia parent,String _numnota) {
this.parent = parent;
this._numnota = _numnota;
}
b4a.Wms.modconferencia parent;
String _numnota;
Object _res = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _elementdata = null;
String _v = "";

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
 //BA.debugLineNum = 1621;BA.debugLine="If numNota = \"\" Or IsNumber(numNota) = False Then";
if (true) break;

case 1:
//if
this.state = 6;
if ((_numnota).equals("") || anywheresoftware.b4a.keywords.Common.IsNumber(_numnota)==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(""));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1622;BA.debugLine="Wait For (ExecuteRows(\"SELECT TOP 1 NUNOTA FROM T";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerows("SELECT TOP 1 NUNOTA FROM TGFCAB WHERE NUMNOTA = "+_numnota+" ORDER BY NUNOTA DESC"));
this.state = 25;
return;
case 25:
//C
this.state = 7;
_res = (Object) result[0];
;
 //BA.debugLineNum = 1623;BA.debugLine="If res = Null Then Return \"\"";
if (true) break;

case 7:
//if
this.state = 12;
if (_res== null) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(""));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1624;BA.debugLine="Dim rows As List = ObjToList(res)";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_res);
 //BA.debugLineNum = 1625;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 13:
//if
this.state = 18;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(""));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1626;BA.debugLine="Dim elementData As List = rows.Get(0)";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 1627;BA.debugLine="If elementData.Size = 0 Then Return \"\"";
if (true) break;

case 19:
//if
this.state = 24;
if (_elementdata.getSize()==0) { 
this.state = 21;
;}if (true) break;

case 21:
//C
this.state = 24;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(""));return;};
if (true) break;

case 24:
//C
this.state = -1;
;
 //BA.debugLineNum = 1628;BA.debugLine="Dim v As String = NormalizeNum(elementData.Get(0)";
_v = _normalizenum(_elementdata.Get((int) (0)));
 //BA.debugLineNum = 1629;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 //BA.debugLineNum = 1630;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _safemsg(String _m,String _t) throws Exception{
 //BA.debugLineNum = 111;BA.debugLine="Private Sub SafeMsg(m As String, t As String)";
 //BA.debugLineNum = 112;BA.debugLine="If confIsActive Then";
if (_confisactive) { 
 //BA.debugLineNum = 113;BA.debugLine="Msgbox(m, t)";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(_m),BA.ObjectToCharSequence(_t),mostCurrent.activityBA);
 }else {
 //BA.debugLineNum = 115;BA.debugLine="lastResolveErrorMsg = m";
mostCurrent._lastresolveerrormsg = _m;
 };
 //BA.debugLineNum = 117;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _saveadconfwms(long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) throws Exception{
ResumableSub_SaveAdConfWms rsub = new ResumableSub_SaveAdConfWms(null,_cod,_localfields);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_SaveAdConfWms extends BA.ResumableSub {
public ResumableSub_SaveAdConfWms(b4a.Wms.modconferencia parent,long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) {
this.parent = parent;
this._cod = _cod;
this._localfields = _localfields;
}
b4a.Wms.modconferencia parent;
long _cod;
anywheresoftware.b4a.objects.collections.Map _localfields;
anywheresoftware.b4a.objects.collections.Map _out = null;
String _str = "";
String _k = "";
String _vv = "";
String _strjob = "";
b4a.Wms.httpjob _jenv = null;
boolean _ok = false;
b4a.Wms.xml2map _xml = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _resp = null;
anywheresoftware.b4a.objects.collections.Map _atri = null;
String _stat = "";
Object _msgobj = null;
String _msg = "";
anywheresoftware.b4a.BA.IterableList group20;
int index20;
int groupLen20;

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
 //BA.debugLineNum = 1845;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1846;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1847;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1848;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 1850;BA.debugLine="If cod <= 0 Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_cod<=0) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 1851;BA.debugLine="out.Put(\"MSG\", \"Chave inválida.\")";
_out.Put((Object)("MSG"),(Object)("Chave inválida."));
 //BA.debugLineNum = 1852;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1854;BA.debugLine="If localFields.IsInitialized = False Or localFiel";

case 4:
//if
this.state = 7;
if (_localfields.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _localfields.getSize()==0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 1855;BA.debugLine="out.Put(\"MSG\", \"Sem campos para salvar.\")";
_out.Put((Object)("MSG"),(Object)("Sem campos para salvar."));
 //BA.debugLineNum = 1856;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 1859;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 1860;BA.debugLine="Str = \"<serviceRequest serviceName=\" & Chr(34) &";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1861;BA.debugLine="Str = Str & \"<requestBody>\" & Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1862;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\" & Chr(34) & \"";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"AD_CONFWMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow())+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1863;BA.debugLine="Str = Str & \"		<entity path=\" & Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1864;BA.debugLine="Str = Str & \"		<dataRow>\" & Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1865;BA.debugLine="Str = Str & \"			<localFields>\" & Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1866;BA.debugLine="For Each k As String In localFields.Keys";
if (true) break;

case 8:
//for
this.state = 11;
group20 = _localfields.Keys();
index20 = 0;
groupLen20 = group20.getSize();
this.state = 44;
if (true) break;

case 44:
//C
this.state = 11;
if (index20 < groupLen20) {
this.state = 10;
_k = BA.ObjectToString(group20.Get(index20));}
if (true) break;

case 45:
//C
this.state = 44;
index20++;
if (true) break;

case 10:
//C
this.state = 45;
 //BA.debugLineNum = 1867;BA.debugLine="Dim vv As String = \"\" & localFields.Get(k)";
_vv = ""+BA.ObjectToString(_localfields.Get((Object)(_k)));
 //BA.debugLineNum = 1868;BA.debugLine="Str = Str & \"				<\" & k & \">\" & XmlEscape(vv) &";
_str = _str+"				<"+_k+">"+_xmlescape(_vv)+"</"+_k+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 11:
//C
this.state = 12;
;
 //BA.debugLineNum = 1870;BA.debugLine="Str = Str & \"			</localFields>\" & Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1871;BA.debugLine="Str = Str & \"			<key>\" & Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1872;BA.debugLine="Str = Str & \"				<COD>\" & cod & \"</COD>\" & Chr(13";
_str = _str+"				<COD>"+BA.NumberToString(_cod)+"</COD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1873;BA.debugLine="Str = Str & \"			</key>\" & Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1874;BA.debugLine="Str = Str & \"		</dataRow>\" & Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1875;BA.debugLine="Str = Str & \"		</dataSet>\" & Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1876;BA.debugLine="Str = Str & \"	<clientEventList/>\" & Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1877;BA.debugLine="Str = Str & \"</requestBody>\" & Chr(13)";
_str = _str+"</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1878;BA.debugLine="Str = Str & \"</serviceRequest>\" & Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1880;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 1881;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1882;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 1883;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_CONFWMS";
 //BA.debugLineNum = 1885;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1886;BA.debugLine="jEnv.Initialize(\"\", Me)";
_jenv._initialize /*String*/ (processBA,"",modconferencia.getObject());
 //BA.debugLineNum = 1887;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 46;
return;
case 46:
//C
this.state = 12;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1888;BA.debugLine="If ok = False Then";
if (true) break;

case 12:
//if
this.state = 15;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 14;
}if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 1889;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 1890;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 1892;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 1893;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 1894;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 1896;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 47;
return;
case 47:
//C
this.state = 16;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1897;BA.debugLine="If jEnv.Success = False Then";
if (true) break;

case 16:
//if
this.state = 19;
if (_jenv._success /*boolean*/ ==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 18;
}if (true) break;

case 18:
//C
this.state = 19;
 //BA.debugLineNum = 1898;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & jEnv.ErrorM";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_jenv._errormessage /*String*/ ));
 //BA.debugLineNum = 1899;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1900;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1902;BA.debugLine="Try";

case 19:
//try
this.state = 43;
this.catchState = 42;
this.state = 21;
if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 42;
 //BA.debugLineNum = 1903;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 1904;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 1905;BA.debugLine="Dim root As Map = xml.Parse(jEnv.GetString)";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 1906;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 1907;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 1908;BA.debugLine="Dim stat As String = \"\" & atri.Get(\"status\")";
_stat = ""+BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 1909;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 22:
//if
this.state = 25;
if ((_stat).equals("1")) { 
this.state = 24;
}if (true) break;

case 24:
//C
this.state = 25;
 //BA.debugLineNum = 1910;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1911;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1912;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 1914;BA.debugLine="Dim msgObj As Object = resp.Get(\"statusMessage\")";
_msgobj = _resp.Get((Object)("statusMessage"));
 //BA.debugLineNum = 1915;BA.debugLine="Dim msg As String = \"\" & msgObj";
_msg = ""+BA.ObjectToString(_msgobj);
 //BA.debugLineNum = 1916;BA.debugLine="If msg.Length > 0 Then";
if (true) break;

case 26:
//if
this.state = 35;
if (_msg.length()>0) { 
this.state = 28;
}if (true) break;

case 28:
//C
this.state = 29;
 //BA.debugLineNum = 1917;BA.debugLine="Try";
if (true) break;

case 29:
//try
this.state = 34;
this.catchState = 33;
this.state = 31;
if (true) break;

case 31:
//C
this.state = 34;
this.catchState = 33;
 //BA.debugLineNum = 1918;BA.debugLine="msg = Fun.decodeBase64(msg)";
_msg = parent.mostCurrent._fun._decodebase64 /*String*/ (_msg);
 if (true) break;

case 33:
//C
this.state = 34;
this.catchState = 42;
 if (true) break;
if (true) break;

case 34:
//C
this.state = 35;
this.catchState = 42;
;
 if (true) break;
;
 //BA.debugLineNum = 1922;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha no save";

case 35:
//if
this.state = 40;
if (_msg.trim().length()==0) { 
this.state = 37;
;}if (true) break;

case 37:
//C
this.state = 40;
_msg = "Falha no saveRecord.";
if (true) break;

case 40:
//C
this.state = 43;
;
 //BA.debugLineNum = 1923;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 1924;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1925;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 1927;BA.debugLine="out.Put(\"MSG\", \"Erro ao interpretar resposta.\")";
_out.Put((Object)("MSG"),(Object)("Erro ao interpretar resposta."));
 //BA.debugLineNum = 1928;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1929;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 43:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1931;BA.debugLine="End Sub";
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
public static String  _scheduleautook() throws Exception{
 //BA.debugLineNum = 322;BA.debugLine="Private Sub ScheduleAutoOk";
 //BA.debugLineNum = 323;BA.debugLine="If confScanMode = \"CEGA\" Then Return";
if ((mostCurrent._confscanmode).equals("CEGA")) { 
if (true) return "";};
 //BA.debugLineNum = 324;BA.debugLine="lastInputAt = DateTime.Now";
_lastinputat = anywheresoftware.b4a.keywords.Common.DateTime.getNow();
 //BA.debugLineNum = 325;BA.debugLine="If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled";
if (mostCurrent._tmrautook.IsInitialized()) { 
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.True);};
 //BA.debugLineNum = 326;BA.debugLine="End Sub";
return "";
}
public static String  _showcamscanner() throws Exception{
 //BA.debugLineNum = 735;BA.debugLine="Private Sub ShowCamScanner";
 //BA.debugLineNum = 736;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 737;BA.debugLine="pnlCam.Visible = True";
mostCurrent._pnlcam.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 738;BA.debugLine="pnlCam.BringToFront";
mostCurrent._pnlcam.BringToFront();
 //BA.debugLineNum = 739;BA.debugLine="CallSubDelayed(Me, \"StartCamScan\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"StartCamScan");
 //BA.debugLineNum = 740;BA.debugLine="End Sub";
return "";
}
public static String  _showchoicemodal() throws Exception{
 //BA.debugLineNum = 724;BA.debugLine="Private Sub ShowChoiceModal";
 //BA.debugLineNum = 725;BA.debugLine="If pnlChoiceOverlay.IsInitialized Then";
if (mostCurrent._pnlchoiceoverlay.IsInitialized()) { 
 //BA.debugLineNum = 726;BA.debugLine="pnlChoiceOverlay.Visible = True";
mostCurrent._pnlchoiceoverlay.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 727;BA.debugLine="pnlChoiceOverlay.BringToFront";
mostCurrent._pnlchoiceoverlay.BringToFront();
 };
 //BA.debugLineNum = 729;BA.debugLine="If pnlChoice.IsInitialized Then";
if (mostCurrent._pnlchoice.IsInitialized()) { 
 //BA.debugLineNum = 730;BA.debugLine="pnlChoice.Visible = True";
mostCurrent._pnlchoice.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 731;BA.debugLine="pnlChoice.BringToFront";
mostCurrent._pnlchoice.BringToFront();
 };
 //BA.debugLineNum = 733;BA.debugLine="End Sub";
return "";
}
public static String  _showdonemodal() throws Exception{
 //BA.debugLineNum = 1434;BA.debugLine="Private Sub ShowDoneModal";
 //BA.debugLineNum = 1435;BA.debugLine="EnsureDoneUI";
_ensuredoneui();
 //BA.debugLineNum = 1436;BA.debugLine="pnlDoneOverlay.Visible = True";
mostCurrent._pnldoneoverlay.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1437;BA.debugLine="pnlDoneOverlay.BringToFront";
mostCurrent._pnldoneoverlay.BringToFront();
 //BA.debugLineNum = 1438;BA.debugLine="pnlDone.Visible = True";
mostCurrent._pnldone.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1439;BA.debugLine="pnlDone.BringToFront";
mostCurrent._pnldone.BringToFront();
 //BA.debugLineNum = 1440;BA.debugLine="btnDoneVoltar.BringToFront";
mostCurrent._btndonevoltar.BringToFront();
 //BA.debugLineNum = 1441;BA.debugLine="End Sub";
return "";
}
public static String  _showitenspanel() throws Exception{
 //BA.debugLineNum = 373;BA.debugLine="Private Sub ShowItensPanel";
 //BA.debugLineNum = 374;BA.debugLine="EnsureItensUI";
_ensureitensui();
 //BA.debugLineNum = 375;BA.debugLine="pnlItensOverlay.Visible = True";
mostCurrent._pnlitensoverlay.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 376;BA.debugLine="pnlItensOverlay.BringToFront";
mostCurrent._pnlitensoverlay.BringToFront();
 //BA.debugLineNum = 377;BA.debugLine="pnlItens.Visible = True";
mostCurrent._pnlitens.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 378;BA.debugLine="pnlItens.BringToFront";
mostCurrent._pnlitens.BringToFront();
 //BA.debugLineNum = 379;BA.debugLine="clvItens.AsView.BringToFront";
mostCurrent._clvitens._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().BringToFront();
 //BA.debugLineNum = 380;BA.debugLine="btnItensFechar.BringToFront";
mostCurrent._btnitensfechar.BringToFront();
 //BA.debugLineNum = 381;BA.debugLine="CallSubDelayed(Me, \"RefreshItensList\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modconferencia.getObject(),"RefreshItensList");
 //BA.debugLineNum = 382;BA.debugLine="End Sub";
return "";
}
public static String  _showmessagemodal(String _msg,int _color,String _action) throws Exception{
 //BA.debugLineNum = 1423;BA.debugLine="Private Sub ShowMessageModal(msg As String, color";
 //BA.debugLineNum = 1424;BA.debugLine="EnsureDoneUI";
_ensuredoneui();
 //BA.debugLineNum = 1425;BA.debugLine="doneAction = action";
mostCurrent._doneaction = _action;
 //BA.debugLineNum = 1426;BA.debugLine="lblDone.Text = msg";
mostCurrent._lbldone.setText(BA.ObjectToCharSequence(_msg));
 //BA.debugLineNum = 1427;BA.debugLine="lblDone.TextColor = color";
mostCurrent._lbldone.setTextColor(_color);
 //BA.debugLineNum = 1428;BA.debugLine="lblDone.TextSize = 22";
mostCurrent._lbldone.setTextSize((float) (22));
 //BA.debugLineNum = 1429;BA.debugLine="btnDoneVoltar.Text = \"OK\"";
mostCurrent._btndonevoltar.setText(BA.ObjectToCharSequence("OK"));
 //BA.debugLineNum = 1430;BA.debugLine="If pnlDone.IsInitialized Then pnlDone.Top = 70dip";
if (mostCurrent._pnldone.IsInitialized()) { 
mostCurrent._pnldone.setTop(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70)));};
 //BA.debugLineNum = 1431;BA.debugLine="ShowDoneModal";
_showdonemodal();
 //BA.debugLineNum = 1432;BA.debugLine="End Sub";
return "";
}
public static String  _sqlquote(String _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 1789;BA.debugLine="Private Sub SqlQuote(v As String) As String";
 //BA.debugLineNum = 1790;BA.debugLine="Dim s As String = \"\" & v";
_s = ""+_v;
 //BA.debugLineNum = 1791;BA.debugLine="s = s.Replace(\"'\", \"''\")";
_s = _s.replace("'","''");
 //BA.debugLineNum = 1792;BA.debugLine="Return \"'\" & s & \"'\"";
if (true) return "'"+_s+"'";
 //BA.debugLineNum = 1793;BA.debugLine="End Sub";
return "";
}
public static String  _startcamscan() throws Exception{
 //BA.debugLineNum = 742;BA.debugLine="Private Sub StartCamScan";
 //BA.debugLineNum = 743;BA.debugLine="If pnlCam.IsInitialized = False Then Return";
if (mostCurrent._pnlcam.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 744;BA.debugLine="If pnlCam.Visible = False Then Return";
if (mostCurrent._pnlcam.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 745;BA.debugLine="If camScan.IsInitialized Then camScan.startScan";
if (mostCurrent._camscan.IsInitialized()) { 
mostCurrent._camscan.startScan();};
 //BA.debugLineNum = 746;BA.debugLine="End Sub";
return "";
}
public static void  _startconfscan() throws Exception{
ResumableSub_StartConfScan rsub = new ResumableSub_StartConfScan(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_StartConfScan extends BA.ResumableSub {
public ResumableSub_StartConfScan(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _pedorig = "";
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
 //BA.debugLineNum = 857;BA.debugLine="pendingHasScan = False";
parent._pendinghasscan = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 858;BA.debugLine="pendingNunotaSc = \"\"";
parent.mostCurrent._pendingnunotasc = "";
 //BA.debugLineNum = 859;BA.debugLine="pendingCodprodSc = \"\"";
parent.mostCurrent._pendingcodprodsc = "";
 //BA.debugLineNum = 860;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"PE";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 861;BA.debugLine="If pedorig = \"\" Then";
if (true) break;

case 1:
//if
this.state = 4;
if ((_pedorig).equals("")) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 862;BA.debugLine="ToastMessageShow(\"Pedido sem PEDORIG.\", True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Pedido sem PEDORIG."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 863;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 864;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 866;BA.debugLine="ProgressDialogShow2(\"Carregando itens do pedido..";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Carregando itens do pedido..."),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 867;BA.debugLine="Wait For (EnsurePedidoCache(pedorig)) Complete (o";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _ensurepedidocache(_pedorig));
this.state = 9;
return;
case 9:
//C
this.state = 5;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 868;BA.debugLine="ProgressDialogHide";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 869;BA.debugLine="If ok = False Then";
if (true) break;

case 5:
//if
this.state = 8;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 870;BA.debugLine="ToastMessageShow(\"Não foi possível carregar os i";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Não foi possível carregar os itens do pedido."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 871;BA.debugLine="ShowChoiceModal";
_showchoicemodal();
 //BA.debugLineNum = 872;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 8:
//C
this.state = -1;
;
 //BA.debugLineNum = 874;BA.debugLine="pnlScan.Visible = True";
parent.mostCurrent._pnlscan.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 875;BA.debugLine="pnlScan.BringToFront";
parent.mostCurrent._pnlscan.BringToFront();
 //BA.debugLineNum = 876;BA.debugLine="edtQr.Text = \"\"";
parent.mostCurrent._edtqr.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 877;BA.debugLine="edtQtdScan.Text = \"\"";
parent.mostCurrent._edtqtdscan.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 878;BA.debugLine="edtQr.RequestFocus";
parent.mostCurrent._edtqr.RequestFocus();
 //BA.debugLineNum = 879;BA.debugLine="UpdateScanInfo(\"\")";
_updatescaninfo("");
 //BA.debugLineNum = 880;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _tmrautook_tick() throws Exception{
String _code = "";
 //BA.debugLineNum = 328;BA.debugLine="Sub tmrAutoOk_Tick";
 //BA.debugLineNum = 329;BA.debugLine="If pnlScan.IsInitialized = False Or pnlScan.Visib";
if (mostCurrent._pnlscan.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || mostCurrent._pnlscan.getVisible()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 330;BA.debugLine="tmrAutoOk.Enabled = False";
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 331;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 333;BA.debugLine="If confScanMode = \"CEGA\" Then";
if ((mostCurrent._confscanmode).equals("CEGA")) { 
 //BA.debugLineNum = 334;BA.debugLine="tmrAutoOk.Enabled = False";
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 335;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 337;BA.debugLine="If DateTime.Now - lastInputAt < 180 Then Return";
if (anywheresoftware.b4a.keywords.Common.DateTime.getNow()-_lastinputat<180) { 
if (true) return "";};
 //BA.debugLineNum = 338;BA.debugLine="tmrAutoOk.Enabled = False";
mostCurrent._tmrautook.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 339;BA.debugLine="Dim code As String = edtQr.Text.Trim";
_code = mostCurrent._edtqr.getText().trim();
 //BA.debugLineNum = 340;BA.debugLine="If code.Length = 0 Then Return";
if (_code.length()==0) { 
if (true) return "";};
 //BA.debugLineNum = 341;BA.debugLine="btnScanOk_Click";
_btnscanok_click();
 //BA.debugLineNum = 342;BA.debugLine="End Sub";
return "";
}
public static double  _todouble(Object _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 1648;BA.debugLine="Private Sub ToDouble(v As Object) As Double";
 //BA.debugLineNum = 1649;BA.debugLine="Dim s As String = \"\" & v";
_s = ""+BA.ObjectToString(_v);
 //BA.debugLineNum = 1650;BA.debugLine="s = s.Trim.Replace(\",\", \".\")";
_s = _s.trim().replace(",",".");
 //BA.debugLineNum = 1651;BA.debugLine="If s.Length = 0 Or s.ToLowerCase = \"null\" Then Re";
if (_s.length()==0 || (_s.toLowerCase()).equals("null")) { 
if (true) return 0;};
 //BA.debugLineNum = 1652;BA.debugLine="If IsNumber(s) = False Then Return 0";
if (anywheresoftware.b4a.keywords.Common.IsNumber(_s)==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return 0;};
 //BA.debugLineNum = 1653;BA.debugLine="Return s";
if (true) return (double)(Double.parseDouble(_s));
 //BA.debugLineNum = 1654;BA.debugLine="End Sub";
return 0;
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _updateadconfwmsfimcon(long _cod) throws Exception{
ResumableSub_UpdateAdConfWmsFimCon rsub = new ResumableSub_UpdateAdConfWmsFimCon(null,_cod);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_UpdateAdConfWmsFimCon extends BA.ResumableSub {
public ResumableSub_UpdateAdConfWmsFimCon(b4a.Wms.modconferencia parent,long _cod) {
this.parent = parent;
this._cod = _cod;
}
b4a.Wms.modconferencia parent;
long _cod;
anywheresoftware.b4a.objects.collections.Map _out = null;
String _dt = "";
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _r = null;
String _msg = "";
String _u = "";
anywheresoftware.b4a.objects.collections.Map _lf2 = null;
anywheresoftware.b4a.objects.collections.Map _r2 = null;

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
 //BA.debugLineNum = 2071;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2072;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 2073;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 2074;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 2075;BA.debugLine="If cod <= 0 Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_cod<=0) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 2076;BA.debugLine="out.Put(\"MSG\", \"COD inválido.\")";
_out.Put((Object)("MSG"),(Object)("COD inválido."));
 //BA.debugLineNum = 2077;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 2079;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy hh:mm:ss\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy hh:mm:ss");
 //BA.debugLineNum = 2080;BA.debugLine="Dim dt As String = DateTime.Date(DateTime.Now)";
_dt = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 2081;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2082;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 2083;BA.debugLine="lf.Put(\"SITUACAO\", \"Concluido\")";
_lf.Put((Object)("SITUACAO"),(Object)("Concluido"));
 //BA.debugLineNum = 2084;BA.debugLine="lf.Put(\"DHFINCON\", dt)";
_lf.Put((Object)("DHFINCON"),(Object)(_dt));
 //BA.debugLineNum = 2085;BA.debugLine="Wait For (SaveAdConfWms(cod, lf)) Complete (r As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lf));
this.state = 22;
return;
case 22:
//C
this.state = 5;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 2086;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 5:
//if
this.state = 8;
if (_r.IsInitialized() && (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.True))) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 2087;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2088;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 8:
//C
this.state = 9;
;
 //BA.debugLineNum = 2090;BA.debugLine="Dim msg As String = \"\" & r.GetDefault(\"MSG\", \"\")";
_msg = ""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")));
 //BA.debugLineNum = 2091;BA.debugLine="Dim u As String = msg.ToUpperCase";
_u = _msg.toUpperCase();
 //BA.debugLineNum = 2092;BA.debugLine="If u.Contains(\"DHFINCON\") And (u.Contains(\"INVALI";
if (true) break;

case 9:
//if
this.state = 16;
if (_u.contains("DHFINCON") && (_u.contains("INVALID") || _u.contains("NOME DE COLUNA") || _u.contains("COLUMN"))) { 
this.state = 11;
}if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 2093;BA.debugLine="Dim lf2 As Map";
_lf2 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2094;BA.debugLine="lf2.Initialize";
_lf2.Initialize();
 //BA.debugLineNum = 2095;BA.debugLine="lf2.Put(\"SITUACAO\", \"Concluido\")";
_lf2.Put((Object)("SITUACAO"),(Object)("Concluido"));
 //BA.debugLineNum = 2096;BA.debugLine="Wait For (SaveAdConfWms(cod, lf2)) Complete (r2";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lf2));
this.state = 23;
return;
case 23:
//C
this.state = 12;
_r2 = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 2097;BA.debugLine="If r2.IsInitialized And r2.GetDefault(\"OK\", Fals";
if (true) break;

case 12:
//if
this.state = 15;
if (_r2.IsInitialized() && (_r2.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.True))) { 
this.state = 14;
}if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 2098;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2099;BA.debugLine="out.Put(\"MSG\", \"DHFINCON não existe/indisponíve";
_out.Put((Object)("MSG"),(Object)("DHFINCON não existe/indisponível, atualizado somente SITUACAO."));
 //BA.debugLineNum = 2100;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 if (true) break;
;
 //BA.debugLineNum = 2103;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha ao salva";

case 16:
//if
this.state = 21;
if (_msg.trim().length()==0) { 
this.state = 18;
;}if (true) break;

case 18:
//C
this.state = 21;
_msg = "Falha ao salvar DHFINCON/SITUACAO.";
if (true) break;

case 21:
//C
this.state = -1;
;
 //BA.debugLineNum = 2104;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 2105;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 //BA.debugLineNum = 2106;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _updateadconfwmsinicon(long _cod) throws Exception{
ResumableSub_UpdateAdConfWmsIniCon rsub = new ResumableSub_UpdateAdConfWmsIniCon(null,_cod);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_UpdateAdConfWmsIniCon extends BA.ResumableSub {
public ResumableSub_UpdateAdConfWmsIniCon(b4a.Wms.modconferencia parent,long _cod) {
this.parent = parent;
this._cod = _cod;
}
b4a.Wms.modconferencia parent;
long _cod;
anywheresoftware.b4a.objects.collections.Map _out = null;
String _dt = "";
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _r = null;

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
 //BA.debugLineNum = 2048;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2049;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 2050;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 2051;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 2052;BA.debugLine="If cod <= 0 Then";
if (true) break;

case 1:
//if
this.state = 4;
if (_cod<=0) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 2053;BA.debugLine="out.Put(\"MSG\", \"COD inválido.\")";
_out.Put((Object)("MSG"),(Object)("COD inválido."));
 //BA.debugLineNum = 2054;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 2056;BA.debugLine="DateTime.DateFormat = \"dd/MM/yyyy hh:mm:ss\"";
anywheresoftware.b4a.keywords.Common.DateTime.setDateFormat("dd/MM/yyyy hh:mm:ss");
 //BA.debugLineNum = 2057;BA.debugLine="Dim dt As String = DateTime.Date(DateTime.Now)";
_dt = anywheresoftware.b4a.keywords.Common.DateTime.Date(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 2058;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2059;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 2060;BA.debugLine="lf.Put(\"DHINICON\", dt)";
_lf.Put((Object)("DHINICON"),(Object)(_dt));
 //BA.debugLineNum = 2061;BA.debugLine="Wait For (SaveAdConfWms(cod, lf)) Complete (r As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_cod,_lf));
this.state = 9;
return;
case 9:
//C
this.state = 5;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 2062;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 5:
//if
this.state = 8;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 7;
}if (true) break;

case 7:
//C
this.state = 8;
 //BA.debugLineNum = 2063;BA.debugLine="out.Put(\"MSG\", \"\" & r.GetDefault(\"MSG\", \"Falha a";
_out.Put((Object)("MSG"),(Object)(""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("Falha ao salvar DHINICON.")))));
 //BA.debugLineNum = 2064;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 8:
//C
this.state = -1;
;
 //BA.debugLineNum = 2066;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 2067;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 //BA.debugLineNum = 2068;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _updatescaninfo(String _codprod) throws Exception{
double _expected = 0;
double _scanned = 0;
double _pct = 0;
 //BA.debugLineNum = 1360;BA.debugLine="Private Sub UpdateScanInfo(codprod As String)";
 //BA.debugLineNum = 1361;BA.debugLine="If codprod = \"\" Or expectedQtyByProd.IsInitialize";
if ((_codprod).equals("") || mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || mostCurrent._expectedqtybyprod.ContainsKey((Object)(_codprod))==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 1362;BA.debugLine="lblScanCodValue.Text = \"\"";
mostCurrent._lblscancodvalue.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1363;BA.debugLine="lblScanQuantValue.Text = \"\"";
mostCurrent._lblscanquantvalue.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1364;BA.debugLine="lblScanBipadaValue.Text = \"\"";
mostCurrent._lblscanbipadavalue.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1365;BA.debugLine="lblScanPctValue.Text = \"\"";
mostCurrent._lblscanpctvalue.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1366;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 1368;BA.debugLine="Dim expected As Double = ToDouble(expectedQtyByPr";
_expected = _todouble(mostCurrent._expectedqtybyprod.Get((Object)(_codprod)));
 //BA.debugLineNum = 1369;BA.debugLine="Dim scanned As Double = 0";
_scanned = 0;
 //BA.debugLineNum = 1370;BA.debugLine="If scannedQtyByProd.IsInitialized And scannedQtyB";
if (mostCurrent._scannedqtybyprod.IsInitialized() && mostCurrent._scannedqtybyprod.ContainsKey((Object)(_codprod))) { 
_scanned = _todouble(mostCurrent._scannedqtybyprod.Get((Object)(_codprod)));};
 //BA.debugLineNum = 1371;BA.debugLine="Dim pct As Double = 0";
_pct = 0;
 //BA.debugLineNum = 1372;BA.debugLine="If expected > 0 Then pct = (scanned / expected) *";
if (_expected>0) { 
_pct = (_scanned/(double)_expected)*100;};
 //BA.debugLineNum = 1374;BA.debugLine="lblScanCodValue.Text = codprod";
mostCurrent._lblscancodvalue.setText(BA.ObjectToCharSequence(_codprod));
 //BA.debugLineNum = 1375;BA.debugLine="lblScanQuantValue.Text = NumberFormat2(expected,";
mostCurrent._lblscanquantvalue.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_expected,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 1376;BA.debugLine="lblScanBipadaValue.Text = NumberFormat2(scanned,";
mostCurrent._lblscanbipadavalue.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_scanned,(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 1377;BA.debugLine="If scanned + 0.000001 < expected Then";
if (_scanned+0.000001<_expected) { 
 //BA.debugLineNum = 1378;BA.debugLine="lblScanBipadaValue.TextColor = Colors.RGB(200, 0";
mostCurrent._lblscanbipadavalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)));
 }else {
 //BA.debugLineNum = 1380;BA.debugLine="lblScanBipadaValue.TextColor = Colors.RGB(0, 100";
mostCurrent._lblscanbipadavalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (100),(int) (180)));
 };
 //BA.debugLineNum = 1382;BA.debugLine="lblScanPctValue.Text = NumberFormat2(pct, 1, 1, 1";
mostCurrent._lblscanpctvalue.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_pct,(int) (1),(int) (1),(int) (1),anywheresoftware.b4a.keywords.Common.False)+"%"));
 //BA.debugLineNum = 1383;BA.debugLine="If pct + 0.000001 >= 100 Then";
if (_pct+0.000001>=100) { 
 //BA.debugLineNum = 1384;BA.debugLine="lblScanPctValue.TextColor = Colors.RGB(0, 150, 0";
mostCurrent._lblscanpctvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (150),(int) (0)));
 }else {
 //BA.debugLineNum = 1386;BA.debugLine="lblScanPctValue.TextColor = Colors.RGB(200, 0, 0";
mostCurrent._lblscanpctvalue.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (0),(int) (0)));
 };
 //BA.debugLineNum = 1388;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _verifyconferencecomplete() throws Exception{
ResumableSub_VerifyConferenceComplete rsub = new ResumableSub_VerifyConferenceComplete(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_VerifyConferenceComplete extends BA.ResumableSub {
public ResumableSub_VerifyConferenceComplete(b4a.Wms.modconferencia parent) {
this.parent = parent;
}
b4a.Wms.modconferencia parent;
String _pedorig = "";
String _cod = "";
double _exp = 0;
double _sc = 0;
anywheresoftware.b4a.BA.IterableList group9;
int index9;
int groupLen9;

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
 //BA.debugLineNum = 1185;BA.debugLine="If currentItem.IsInitialized = False Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._currentitem.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 1186;BA.debugLine="Dim pedorig As String = (\"\" & currentItem.Get(\"PE";
_pedorig = (""+BA.ObjectToString(parent.mostCurrent._currentitem.Get((Object)("PEDORIG")))).trim();
 //BA.debugLineNum = 1187;BA.debugLine="If pedorig = \"\" Then Return False";
if (true) break;

case 7:
//if
this.state = 12;
if ((_pedorig).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1188;BA.debugLine="If activePedOrig <> pedorig Or expectedQtyByProd.";
if (true) break;

case 13:
//if
this.state = 22;
if ((parent.mostCurrent._activepedorig).equals(_pedorig) == false || parent.mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || parent.mostCurrent._expectedqtybyprod.getSize()==0) { 
this.state = 15;
}if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 1189;BA.debugLine="If DbLoadPedido(pedorig) = False Then Return Fal";
if (true) break;

case 16:
//if
this.state = 21;
if (_dbloadpedido(_pedorig)==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 18;
;}if (true) break;

case 18:
//C
this.state = 21;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 21:
//C
this.state = 22;
;
 if (true) break;
;
 //BA.debugLineNum = 1191;BA.debugLine="If expectedQtyByProd.IsInitialized = False Or exp";

case 22:
//if
this.state = 27;
if (parent.mostCurrent._expectedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || parent.mostCurrent._expectedqtybyprod.getSize()==0) { 
this.state = 24;
;}if (true) break;

case 24:
//C
this.state = 27;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 27:
//C
this.state = 28;
;
 //BA.debugLineNum = 1192;BA.debugLine="If scannedQtyByProd.IsInitialized = False Then sc";
if (true) break;

case 28:
//if
this.state = 33;
if (parent.mostCurrent._scannedqtybyprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 30;
;}if (true) break;

case 30:
//C
this.state = 33;
parent.mostCurrent._scannedqtybyprod.Initialize();
if (true) break;

case 33:
//C
this.state = 34;
;
 //BA.debugLineNum = 1194;BA.debugLine="For Each cod As String In expectedQtyByProd.Keys";
if (true) break;

case 34:
//for
this.state = 49;
group9 = parent.mostCurrent._expectedqtybyprod.Keys();
index9 = 0;
groupLen9 = group9.getSize();
this.state = 50;
if (true) break;

case 50:
//C
this.state = 49;
if (index9 < groupLen9) {
this.state = 36;
_cod = BA.ObjectToString(group9.Get(index9));}
if (true) break;

case 51:
//C
this.state = 50;
index9++;
if (true) break;

case 36:
//C
this.state = 37;
 //BA.debugLineNum = 1195;BA.debugLine="Dim exp As Double = ToDouble(expectedQtyByProd.G";
_exp = _todouble(parent.mostCurrent._expectedqtybyprod.Get((Object)(_cod)));
 //BA.debugLineNum = 1196;BA.debugLine="Dim sc As Double = 0";
_sc = 0;
 //BA.debugLineNum = 1197;BA.debugLine="If scannedQtyByProd.ContainsKey(cod) Then sc = T";
if (true) break;

case 37:
//if
this.state = 42;
if (parent.mostCurrent._scannedqtybyprod.ContainsKey((Object)(_cod))) { 
this.state = 39;
;}if (true) break;

case 39:
//C
this.state = 42;
_sc = _todouble(parent.mostCurrent._scannedqtybyprod.Get((Object)(_cod)));
if (true) break;

case 42:
//C
this.state = 43;
;
 //BA.debugLineNum = 1198;BA.debugLine="If sc + 0.000001 < exp Then Return False";
if (true) break;

case 43:
//if
this.state = 48;
if (_sc+0.000001<_exp) { 
this.state = 45;
;}if (true) break;

case 45:
//C
this.state = 48;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 48:
//C
this.state = 51;
;
 if (true) break;
if (true) break;

case 49:
//C
this.state = -1;
;
 //BA.debugLineNum = 1200;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 1201;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _xmlescape(String _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 1795;BA.debugLine="Private Sub XmlEscape(v As String) As String";
 //BA.debugLineNum = 1796;BA.debugLine="Dim s As String = \"\" & v";
_s = ""+_v;
 //BA.debugLineNum = 1797;BA.debugLine="s = s.Replace(\"&\", \"&amp;\")";
_s = _s.replace("&","&amp;");
 //BA.debugLineNum = 1798;BA.debugLine="s = s.Replace(\"<\", \"&lt;\")";
_s = _s.replace("<","&lt;");
 //BA.debugLineNum = 1799;BA.debugLine="s = s.Replace(\">\", \"&gt;\")";
_s = _s.replace(">","&gt;");
 //BA.debugLineNum = 1800;BA.debugLine="s = s.Replace(Chr(34), \"&quot;\")";
_s = _s.replace(BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34))),"&quot;");
 //BA.debugLineNum = 1801;BA.debugLine="s = s.Replace(\"'\", \"&apos;\")";
_s = _s.replace("'","&apos;");
 //BA.debugLineNum = 1802;BA.debugLine="Return s";
if (true) return _s;
 //BA.debugLineNum = 1803;BA.debugLine="End Sub";
return "";
}
}
