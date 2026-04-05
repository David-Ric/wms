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

public class modmenu extends Activity implements B4AActivity{
	public static modmenu mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.modmenu");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (modmenu).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.modmenu");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.modmenu", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (modmenu) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (modmenu) Resume **");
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
		return modmenu.class;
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
            BA.LogInfo("** Activity (modmenu) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (modmenu) Pause event (activity is not paused). **");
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
            modmenu mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (modmenu) Resume **");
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
public anywheresoftware.b4a.objects.LabelWrapper _lblversao = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbltitulo = null;
public anywheresoftware.b4a.objects.ImageViewWrapper _imglogo = null;
public anywheresoftware.b4a.objects.PanelWrapper _btnsair = null;
public anywheresoftware.b4a.objects.PanelWrapper _btnconferencia = null;
public anywheresoftware.b4a.objects.PanelWrapper _btnseparacao = null;
public anywheresoftware.b4a.objects.PanelWrapper _btnaprovacoes = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlaprov = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblaprovheader = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovvoltar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovrealizadas = null;
public anywheresoftware.b4a.objects.LabelWrapper _btncfgmain = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlperiod = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtdtini = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtdtfim = null;
public anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper _chkativo = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovadores = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnperiodsalvar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnperiodcancelar = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlaprovadores = null;
public b4a.Wms.customlistview _clvaprovadores = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovadoresvoltar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovadoresnovo = null;
public anywheresoftware.b4a.objects.EditTextWrapper _edtaprovadornome = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnaprovadoressalvar = null;
public static String _aprovnomecol = "";
public b4a.Wms.customlistview _clvaprov = null;
public static String _confkeycol = "";
public b4a.Wms.funcao _fun = null;
public static boolean _aprovshowapproved = false;
public b4a.Wms.main _main = null;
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

public static void initializeProcessGlobals() {
             try {
                Class.forName(BA.applicationContext.getPackageName() + ".main").getMethod("initializeProcessGlobals").invoke(null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
}
public static String  _activity_create(boolean _firsttime) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _overlay = null;
int _margin = 0;
int _headerh = 0;
int _topcards = 0;
int _gap = 0;
int _cardh = 0;
int _cardw = 0;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdaprov = null;
anywheresoftware.b4a.objects.LabelWrapper _icoap = null;
anywheresoftware.b4a.objects.LabelWrapper _txtap = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdsep = null;
anywheresoftware.b4a.objects.LabelWrapper _icosep = null;
anywheresoftware.b4a.objects.LabelWrapper _txtsep = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdtrf = null;
anywheresoftware.b4a.objects.LabelWrapper _icotrf = null;
anywheresoftware.b4a.objects.LabelWrapper _txttrf = null;
int _exittop = 0;
int _exith = 0;
int _exitw = 0;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdsair = null;
anywheresoftware.b4a.objects.LabelWrapper _icosair = null;
anywheresoftware.b4a.objects.LabelWrapper _txtsair = null;
 //BA.debugLineNum = 46;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 47;BA.debugLine="If File.Exists(File.DirAssets, \"backalyneweb.jpg\"";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"backalyneweb.jpg")) { 
 //BA.debugLineNum = 48;BA.debugLine="Activity.SetBackgroundImage(LoadBitmap(File.DirA";
mostCurrent._activity.SetBackgroundImageNew((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmap(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"backalyneweb.jpg").getObject()));
 }else {
 //BA.debugLineNum = 50;BA.debugLine="Activity.Color = Colors.White";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 };
 //BA.debugLineNum = 53;BA.debugLine="Dim overlay As Panel";
_overlay = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 54;BA.debugLine="overlay.Initialize(\"\")";
_overlay.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 55;BA.debugLine="overlay.Color = Colors.ARGB(165, 255, 255, 255)";
_overlay.setColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (165),(int) (255),(int) (255),(int) (255)));
 //BA.debugLineNum = 56;BA.debugLine="Activity.AddView(overlay, 0, 0, Activity.Width, A";
mostCurrent._activity.AddView((android.view.View)(_overlay.getObject()),(int) (0),(int) (0),mostCurrent._activity.getWidth(),mostCurrent._activity.getHeight());
 //BA.debugLineNum = 58;BA.debugLine="Dim margin As Int = 16dip";
_margin = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (16));
 //BA.debugLineNum = 59;BA.debugLine="Dim headerH As Int = 70dip";
_headerh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (70));
 //BA.debugLineNum = 60;BA.debugLine="Dim topCards As Int = headerH + 18dip";
_topcards = (int) (_headerh+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 61;BA.debugLine="Dim gap As Int = 12dip";
_gap = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 63;BA.debugLine="imgLogo.Initialize(\"\")";
mostCurrent._imglogo.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 64;BA.debugLine="If File.Exists(File.DirAssets, \"logoalyne.png\") T";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalyne.png")) { 
 //BA.debugLineNum = 65;BA.debugLine="imgLogo.Bitmap = LoadBitmapResize(File.DirAssets";
mostCurrent._imglogo.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalyne.png",anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.True).getObject()));
 }else if(anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalynebranco.png")) { 
 //BA.debugLineNum = 67;BA.debugLine="imgLogo.Bitmap = LoadBitmapResize(File.DirAssets";
mostCurrent._imglogo.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalynebranco.png",anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.True).getObject()));
 }else if(anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logo.png")) { 
 //BA.debugLineNum = 69;BA.debugLine="imgLogo.Bitmap = LoadBitmapResize(File.DirAssets";
mostCurrent._imglogo.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logo.png",anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.True).getObject()));
 };
 //BA.debugLineNum = 71;BA.debugLine="overlay.AddView(imgLogo, margin, 10dip, 48dip, 48";
_overlay.AddView((android.view.View)(mostCurrent._imglogo.getObject()),_margin,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 73;BA.debugLine="lblTitulo.Initialize(\"\")";
mostCurrent._lbltitulo.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 74;BA.debugLine="lblTitulo.Text = \"WMS\"";
mostCurrent._lbltitulo.setText(BA.ObjectToCharSequence("WMS"));
 //BA.debugLineNum = 75;BA.debugLine="lblTitulo.TextColor = Colors.Black";
mostCurrent._lbltitulo.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 76;BA.debugLine="lblTitulo.TextSize = 20";
mostCurrent._lbltitulo.setTextSize((float) (20));
 //BA.debugLineNum = 77;BA.debugLine="lblTitulo.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lbltitulo.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 78;BA.debugLine="lblTitulo.Gravity = Gravity.LEFT + Gravity.CENTER";
mostCurrent._lbltitulo.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 79;BA.debugLine="overlay.AddView(lblTitulo, margin + 56dip, 10dip,";
_overlay.AddView((android.view.View)(mostCurrent._lbltitulo.getObject()),(int) (_margin+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (mostCurrent._activity.getWidth()-(_margin+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56)))-_margin),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 81;BA.debugLine="lblVersao.Initialize(\"\")";
mostCurrent._lblversao.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 82;BA.debugLine="lblVersao.Text = \"v-\" & Application.VersionName";
mostCurrent._lblversao.setText(BA.ObjectToCharSequence("v-"+anywheresoftware.b4a.keywords.Common.Application.getVersionName()));
 //BA.debugLineNum = 83;BA.debugLine="lblVersao.TextColor = Colors.Black";
mostCurrent._lblversao.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 84;BA.debugLine="lblVersao.TextSize = 14";
mostCurrent._lblversao.setTextSize((float) (14));
 //BA.debugLineNum = 85;BA.debugLine="lblVersao.Gravity = Gravity.RIGHT + Gravity.CENTE";
mostCurrent._lblversao.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.RIGHT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 86;BA.debugLine="overlay.AddView(lblVersao, margin, 40dip, Activit";
_overlay.AddView((android.view.View)(mostCurrent._lblversao.getObject()),_margin,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)),(int) (mostCurrent._activity.getWidth()-_margin*2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));
 //BA.debugLineNum = 88;BA.debugLine="Dim cardH As Int = 120dip";
_cardh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120));
 //BA.debugLineNum = 90;BA.debugLine="If Main.AppMode = \"APROV\" Then";
if ((mostCurrent._main._appmode /*String*/ ).equals("APROV")) { 
 //BA.debugLineNum = 91;BA.debugLine="Dim cardW As Int = Activity.Width - margin * 2";
_cardw = (int) (mostCurrent._activity.getWidth()-_margin*2);
 //BA.debugLineNum = 92;BA.debugLine="btnAprovacoes.Initialize(\"btnAprovacoes\")";
mostCurrent._btnaprovacoes.Initialize(mostCurrent.activityBA,"btnAprovacoes");
 //BA.debugLineNum = 93;BA.debugLine="Dim cdAprov As ColorDrawable";
_cdaprov = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 94;BA.debugLine="cdAprov.Initialize2(Colors.White, 14dip, 2dip, C";
_cdaprov.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 95;BA.debugLine="btnAprovacoes.Background = cdAprov";
mostCurrent._btnaprovacoes.setBackground((android.graphics.drawable.Drawable)(_cdaprov.getObject()));
 //BA.debugLineNum = 96;BA.debugLine="overlay.AddView(btnAprovacoes, margin, topCards,";
_overlay.AddView((android.view.View)(mostCurrent._btnaprovacoes.getObject()),_margin,_topcards,_cardw,_cardh);
 //BA.debugLineNum = 98;BA.debugLine="Dim icoAp As Label";
_icoap = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 99;BA.debugLine="icoAp.Initialize(\"\")";
_icoap.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 100;BA.debugLine="icoAp.Typeface = Typeface.FONTAWESOME";
_icoap.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.getFONTAWESOME());
 //BA.debugLineNum = 101;BA.debugLine="icoAp.Text = \"\"";
_icoap.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 102;BA.debugLine="icoAp.TextColor = Colors.RGB(40, 40, 40)";
_icoap.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (40),(int) (40),(int) (40)));
 //BA.debugLineNum = 103;BA.debugLine="icoAp.TextSize = 34";
_icoap.setTextSize((float) (34));
 //BA.debugLineNum = 104;BA.debugLine="icoAp.Gravity = Gravity.CENTER";
_icoap.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 105;BA.debugLine="icoAp.Enabled = False";
_icoap.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 106;BA.debugLine="btnAprovacoes.AddView(icoAp, 0, 10dip, cardW, 50";
mostCurrent._btnaprovacoes.AddView((android.view.View)(_icoap.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 108;BA.debugLine="Dim txtAp As Label";
_txtap = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 109;BA.debugLine="txtAp.Initialize(\"\")";
_txtap.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 110;BA.debugLine="txtAp.Text = \"APROVAÇÕES\"";
_txtap.setText(BA.ObjectToCharSequence("APROVAÇÕES"));
 //BA.debugLineNum = 111;BA.debugLine="txtAp.TextColor = Colors.Black";
_txtap.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 112;BA.debugLine="txtAp.TextSize = 16";
_txtap.setTextSize((float) (16));
 //BA.debugLineNum = 113;BA.debugLine="txtAp.Typeface = Typeface.DEFAULT_BOLD";
_txtap.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 114;BA.debugLine="txtAp.Gravity = Gravity.CENTER";
_txtap.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 115;BA.debugLine="txtAp.Enabled = False";
_txtap.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 116;BA.debugLine="btnAprovacoes.AddView(txtAp, 0, 62dip, cardW, 44";
mostCurrent._btnaprovacoes.AddView((android.view.View)(_txtap.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (62)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 }else {
 //BA.debugLineNum = 118;BA.debugLine="Dim cardW As Int = (Activity.Width - margin * 2";
_cardw = (int) ((mostCurrent._activity.getWidth()-_margin*2-_gap)/(double)2);
 //BA.debugLineNum = 120;BA.debugLine="btnSeparacao.Initialize(\"btnSeparacao\")";
mostCurrent._btnseparacao.Initialize(mostCurrent.activityBA,"btnSeparacao");
 //BA.debugLineNum = 121;BA.debugLine="Dim cdSep As ColorDrawable";
_cdsep = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 122;BA.debugLine="cdSep.Initialize2(Colors.White, 14dip, 2dip, Col";
_cdsep.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 123;BA.debugLine="btnSeparacao.Background = cdSep";
mostCurrent._btnseparacao.setBackground((android.graphics.drawable.Drawable)(_cdsep.getObject()));
 //BA.debugLineNum = 124;BA.debugLine="overlay.AddView(btnSeparacao, margin, topCards,";
_overlay.AddView((android.view.View)(mostCurrent._btnseparacao.getObject()),_margin,_topcards,_cardw,_cardh);
 //BA.debugLineNum = 126;BA.debugLine="Dim icoSep As Label";
_icosep = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 127;BA.debugLine="icoSep.Initialize(\"\")";
_icosep.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 128;BA.debugLine="icoSep.Typeface = Typeface.FONTAWESOME";
_icosep.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.getFONTAWESOME());
 //BA.debugLineNum = 129;BA.debugLine="icoSep.Text = \"\"";
_icosep.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 130;BA.debugLine="icoSep.TextColor = Colors.RGB(40, 40, 40)";
_icosep.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (40),(int) (40),(int) (40)));
 //BA.debugLineNum = 131;BA.debugLine="icoSep.TextSize = 34";
_icosep.setTextSize((float) (34));
 //BA.debugLineNum = 132;BA.debugLine="icoSep.Gravity = Gravity.CENTER";
_icosep.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 133;BA.debugLine="icoSep.Enabled = False";
_icosep.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 134;BA.debugLine="btnSeparacao.AddView(icoSep, 0, 10dip, cardW, 50";
mostCurrent._btnseparacao.AddView((android.view.View)(_icosep.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 136;BA.debugLine="Dim txtSep As Label";
_txtsep = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 137;BA.debugLine="txtSep.Initialize(\"\")";
_txtsep.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 138;BA.debugLine="txtSep.Text = \"SEPARAÇÃO\"";
_txtsep.setText(BA.ObjectToCharSequence("SEPARAÇÃO"));
 //BA.debugLineNum = 139;BA.debugLine="txtSep.TextColor = Colors.Black";
_txtsep.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 140;BA.debugLine="txtSep.TextSize = 16";
_txtsep.setTextSize((float) (16));
 //BA.debugLineNum = 141;BA.debugLine="txtSep.Typeface = Typeface.DEFAULT_BOLD";
_txtsep.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 142;BA.debugLine="txtSep.Gravity = Gravity.CENTER";
_txtsep.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 143;BA.debugLine="txtSep.Enabled = False";
_txtsep.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 144;BA.debugLine="btnSeparacao.AddView(txtSep, 0, 62dip, cardW, 44";
mostCurrent._btnseparacao.AddView((android.view.View)(_txtsep.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (62)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 //BA.debugLineNum = 146;BA.debugLine="btnConferencia.Initialize(\"btnConferencia\")";
mostCurrent._btnconferencia.Initialize(mostCurrent.activityBA,"btnConferencia");
 //BA.debugLineNum = 147;BA.debugLine="Dim cdTrf As ColorDrawable";
_cdtrf = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 148;BA.debugLine="cdTrf.Initialize2(Colors.White, 14dip, 2dip, Col";
_cdtrf.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (220),(int) (220)));
 //BA.debugLineNum = 149;BA.debugLine="btnConferencia.Background = cdTrf";
mostCurrent._btnconferencia.setBackground((android.graphics.drawable.Drawable)(_cdtrf.getObject()));
 //BA.debugLineNum = 150;BA.debugLine="overlay.AddView(btnConferencia, margin + cardW +";
_overlay.AddView((android.view.View)(mostCurrent._btnconferencia.getObject()),(int) (_margin+_cardw+_gap),_topcards,_cardw,_cardh);
 //BA.debugLineNum = 152;BA.debugLine="Dim icoTrf As Label";
_icotrf = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 153;BA.debugLine="icoTrf.Initialize(\"\")";
_icotrf.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 154;BA.debugLine="icoTrf.Typeface = Typeface.FONTAWESOME";
_icotrf.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.getFONTAWESOME());
 //BA.debugLineNum = 155;BA.debugLine="icoTrf.Text = \"\"";
_icotrf.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 156;BA.debugLine="icoTrf.TextColor = Colors.RGB(40, 40, 40)";
_icotrf.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (40),(int) (40),(int) (40)));
 //BA.debugLineNum = 157;BA.debugLine="icoTrf.TextSize = 34";
_icotrf.setTextSize((float) (34));
 //BA.debugLineNum = 158;BA.debugLine="icoTrf.Gravity = Gravity.CENTER";
_icotrf.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 159;BA.debugLine="icoTrf.Enabled = False";
_icotrf.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 160;BA.debugLine="btnConferencia.AddView(icoTrf, 0, 10dip, cardW,";
mostCurrent._btnconferencia.AddView((android.view.View)(_icotrf.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 162;BA.debugLine="Dim txtTrf As Label";
_txttrf = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 163;BA.debugLine="txtTrf.Initialize(\"\")";
_txttrf.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 164;BA.debugLine="txtTrf.Text = \"CONFERÊNCIA\"";
_txttrf.setText(BA.ObjectToCharSequence("CONFERÊNCIA"));
 //BA.debugLineNum = 165;BA.debugLine="txtTrf.TextColor = Colors.Black";
_txttrf.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 166;BA.debugLine="txtTrf.TextSize = 16";
_txttrf.setTextSize((float) (16));
 //BA.debugLineNum = 167;BA.debugLine="txtTrf.Typeface = Typeface.DEFAULT_BOLD";
_txttrf.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 168;BA.debugLine="txtTrf.Gravity = Gravity.CENTER";
_txttrf.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 169;BA.debugLine="txtTrf.Enabled = False";
_txttrf.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 170;BA.debugLine="btnConferencia.AddView(txtTrf, 0, 62dip, cardW,";
mostCurrent._btnconferencia.AddView((android.view.View)(_txttrf.getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (62)),_cardw,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 };
 //BA.debugLineNum = 173;BA.debugLine="Dim exitTop As Int = topCards + cardH + gap";
_exittop = (int) (_topcards+_cardh+_gap);
 //BA.debugLineNum = 174;BA.debugLine="Dim exitH As Int = 74dip";
_exith = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (74));
 //BA.debugLineNum = 175;BA.debugLine="Dim exitW As Int = Activity.Width - margin * 2";
_exitw = (int) (mostCurrent._activity.getWidth()-_margin*2);
 //BA.debugLineNum = 176;BA.debugLine="btnSair.Initialize(\"btnSair\")";
mostCurrent._btnsair.Initialize(mostCurrent.activityBA,"btnSair");
 //BA.debugLineNum = 177;BA.debugLine="Dim cdSair As ColorDrawable";
_cdsair = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 178;BA.debugLine="cdSair.Initialize2(Colors.RGB(42, 83, 161), 14dip";
_cdsair.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 179;BA.debugLine="btnSair.Background = cdSair";
mostCurrent._btnsair.setBackground((android.graphics.drawable.Drawable)(_cdsair.getObject()));
 //BA.debugLineNum = 180;BA.debugLine="overlay.AddView(btnSair, margin, exitTop, exitW,";
_overlay.AddView((android.view.View)(mostCurrent._btnsair.getObject()),_margin,_exittop,_exitw,_exith);
 //BA.debugLineNum = 182;BA.debugLine="Dim icoSair As Label";
_icosair = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 183;BA.debugLine="icoSair.Initialize(\"\")";
_icosair.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 184;BA.debugLine="icoSair.Typeface = Typeface.FONTAWESOME";
_icosair.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.getFONTAWESOME());
 //BA.debugLineNum = 185;BA.debugLine="icoSair.Text = \"\"";
_icosair.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 186;BA.debugLine="icoSair.TextColor = Colors.White";
_icosair.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 187;BA.debugLine="icoSair.TextSize = 28";
_icosair.setTextSize((float) (28));
 //BA.debugLineNum = 188;BA.debugLine="icoSair.Gravity = Gravity.CENTER";
_icosair.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 189;BA.debugLine="icoSair.Enabled = False";
_icosair.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 190;BA.debugLine="btnSair.AddView(icoSair, 10dip, 0, 56dip, exitH)";
mostCurrent._btnsair.AddView((android.view.View)(_icosair.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (56)),_exith);
 //BA.debugLineNum = 192;BA.debugLine="Dim txtSair As Label";
_txtsair = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 193;BA.debugLine="txtSair.Initialize(\"\")";
_txtsair.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 194;BA.debugLine="txtSair.Text = \"SAIR\"";
_txtsair.setText(BA.ObjectToCharSequence("SAIR"));
 //BA.debugLineNum = 195;BA.debugLine="txtSair.TextColor = Colors.White";
_txtsair.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 196;BA.debugLine="txtSair.TextSize = 18";
_txtsair.setTextSize((float) (18));
 //BA.debugLineNum = 197;BA.debugLine="txtSair.Typeface = Typeface.DEFAULT_BOLD";
_txtsair.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 198;BA.debugLine="txtSair.Gravity = Gravity.CENTER_VERTICAL + Gravi";
_txtsair.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL+anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 199;BA.debugLine="txtSair.Enabled = False";
_txtsair.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 200;BA.debugLine="btnSair.AddView(txtSair, 74dip, 0, exitW - 84dip,";
mostCurrent._btnsair.AddView((android.view.View)(_txtsair.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (74)),(int) (0),(int) (_exitw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (84))),_exith);
 //BA.debugLineNum = 202;BA.debugLine="If Main.AppMode = \"APROV\" Then";
if ((mostCurrent._main._appmode /*String*/ ).equals("APROV")) { 
 //BA.debugLineNum = 203;BA.debugLine="btnCfgMain.Initialize(\"btnCfgMain\")";
mostCurrent._btncfgmain.Initialize(mostCurrent.activityBA,"btnCfgMain");
 //BA.debugLineNum = 204;BA.debugLine="btnCfgMain.Typeface = Typeface.FONTAWESOME";
mostCurrent._btncfgmain.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.getFONTAWESOME());
 //BA.debugLineNum = 205;BA.debugLine="btnCfgMain.Text = \"\"";
mostCurrent._btncfgmain.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 206;BA.debugLine="btnCfgMain.TextColor = Colors.Black";
mostCurrent._btncfgmain.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 207;BA.debugLine="btnCfgMain.TextSize = 32";
mostCurrent._btncfgmain.setTextSize((float) (32));
 //BA.debugLineNum = 208;BA.debugLine="btnCfgMain.Gravity = Gravity.CENTER";
mostCurrent._btncfgmain.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 209;BA.debugLine="btnCfgMain.Color = Colors.Transparent";
mostCurrent._btncfgmain.setColor(anywheresoftware.b4a.keywords.Common.Colors.Transparent);
 //BA.debugLineNum = 210;BA.debugLine="overlay.AddView(btnCfgMain, Activity.Width - mar";
_overlay.AddView((android.view.View)(mostCurrent._btncfgmain.getObject()),(int) (mostCurrent._activity.getWidth()-_margin-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44))),(int) (_exittop+_exith+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44)));
 };
 //BA.debugLineNum = 213;BA.debugLine="atualizaUsuario";
_atualizausuario();
 //BA.debugLineNum = 215;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 1479;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 1481;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 1475;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 1477;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _aprovarpedorig(long _cod,String _pedorig) throws Exception{
ResumableSub_AprovarPedOrig rsub = new ResumableSub_AprovarPedOrig(null,_cod,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_AprovarPedOrig extends BA.ResumableSub {
public ResumableSub_AprovarPedOrig(b4a.Wms.modmenu parent,long _cod,String _pedorig) {
this.parent = parent;
this._cod = _cod;
this._pedorig = _pedorig;
}
b4a.Wms.modmenu parent;
long _cod;
String _pedorig;
String _ped = "";
String _nomeaprov = "";
String _keycol = "";
long _confcod = 0L;
boolean _existed = false;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _ru = null;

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
 //BA.debugLineNum = 1286;BA.debugLine="Dim ped As String = (\"\" & pedorig).Trim";
_ped = (""+_pedorig).trim();
 //BA.debugLineNum = 1287;BA.debugLine="If ped = \"\" Then Return False";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1288;BA.debugLine="Dim nomeAprov As String = GetNomeAprov";
_nomeaprov = _getnomeaprov();
 //BA.debugLineNum = 1290;BA.debugLine="Wait For (ResolveConfKeyCol) Complete (keyCol As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfkeycol());
this.state = 30;
return;
case 30:
//C
this.state = 7;
_keycol = (String) result[0];
;
 //BA.debugLineNum = 1291;BA.debugLine="If keyCol = \"\" Then keyCol = \"PEDIORIG\"";
if (true) break;

case 7:
//if
this.state = 12;
if ((_keycol).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_keycol = "PEDIORIG";
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1292;BA.debugLine="Dim confCod As Long = cod";
_confcod = _cod;
 //BA.debugLineNum = 1293;BA.debugLine="Dim existed As Boolean = (cod > 0)";
_existed = (_cod>0);
 //BA.debugLineNum = 1294;BA.debugLine="If confCod <= 0 Then";
if (true) break;

case 13:
//if
this.state = 16;
if (_confcod<=0) { 
this.state = 15;
}if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 1295;BA.debugLine="Wait For (ResolveConfCodByPed(keyCol, ped)) Comp";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped(_keycol,_ped));
this.state = 31;
return;
case 31:
//C
this.state = 16;
_confcod = (Long) result[0];
;
 //BA.debugLineNum = 1296;BA.debugLine="existed = (confCod > 0)";
_existed = (_confcod>0);
 if (true) break;
;
 //BA.debugLineNum = 1298;BA.debugLine="If confCod <= 0 Then";

case 16:
//if
this.state = 25;
if (_confcod<=0) { 
this.state = 18;
}if (true) break;

case 18:
//C
this.state = 19;
 //BA.debugLineNum = 1299;BA.debugLine="Wait For (ResolveNextConfCod) Complete (confCod";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolvenextconfcod());
this.state = 32;
return;
case 32:
//C
this.state = 19;
_confcod = (Long) result[0];
;
 //BA.debugLineNum = 1300;BA.debugLine="If confCod <= 0 Then Return False";
if (true) break;

case 19:
//if
this.state = 24;
if (_confcod<=0) { 
this.state = 21;
;}if (true) break;

case 21:
//C
this.state = 24;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 24:
//C
this.state = 25;
;
 //BA.debugLineNum = 1301;BA.debugLine="existed = False";
_existed = anywheresoftware.b4a.keywords.Common.False;
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 1304;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1305;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 1306;BA.debugLine="If existed = False Then";
if (true) break;

case 26:
//if
this.state = 29;
if (_existed==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 28;
}if (true) break;

case 28:
//C
this.state = 29;
 //BA.debugLineNum = 1307;BA.debugLine="lf.Put(keyCol, ped)";
_lf.Put((Object)(_keycol),(Object)(_ped));
 //BA.debugLineNum = 1308;BA.debugLine="lf.Put(\"CLIENTE\", \"\")";
_lf.Put((Object)("CLIENTE"),(Object)(""));
 if (true) break;

case 29:
//C
this.state = -1;
;
 //BA.debugLineNum = 1310;BA.debugLine="lf.Put(\"SITUACAO\", \"Em Conferencia\")";
_lf.Put((Object)("SITUACAO"),(Object)("Em Conferencia"));
 //BA.debugLineNum = 1311;BA.debugLine="lf.Put(\"APROVCONF\", \"1\")";
_lf.Put((Object)("APROVCONF"),(Object)("1"));
 //BA.debugLineNum = 1312;BA.debugLine="lf.Put(\"NOMEAPROV\", nomeAprov)";
_lf.Put((Object)("NOMEAPROV"),(Object)(_nomeaprov));
 //BA.debugLineNum = 1313;BA.debugLine="Wait For (SaveAdConfWms(confCod, lf)) Complete (r";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_confcod,_lf));
this.state = 33;
return;
case 33:
//C
this.state = -1;
_ru = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1314;BA.debugLine="Return rU.IsInitialized And rU.GetDefault(\"OK\", F";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_ru.IsInitialized() && BA.ObjectToBoolean(_ru.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))));return;};
 //BA.debugLineNum = 1315;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _complete(String _keycol) throws Exception{
}
public static void  _atualizausuario() throws Exception{
ResumableSub_atualizaUsuario rsub = new ResumableSub_atualizaUsuario(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_atualizaUsuario extends BA.ResumableSub {
public ResumableSub_atualizaUsuario(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
boolean _ok = false;
String _str = "";
String _vsql = "";
b4a.Wms.httpjob _jusu = null;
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
 //BA.debugLineNum = 1387;BA.debugLine="ProgressDialogShow2(\"Atualizando lista Usuário. A";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Atualizando lista Usuário. Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1388;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 27;
return;
case 27:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1389;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 1390;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1391;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 //BA.debugLineNum = 1392;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 1394;BA.debugLine="Dim Str,vSql As String";
_str = "";
_vsql = "";
 //BA.debugLineNum = 1396;BA.debugLine="vSql = \"Select CODFUNC,NOMEUSU,INTER,CODUSU\"&Chr(";
_vsql = "Select CODFUNC,NOMEUSU,INTER,CODUSU"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1397;BA.debugLine="vSql = vSql & \"from AD_VTSIUSU \"&Chr(13)";
_vsql = _vsql+"from AD_VTSIUSU "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1398;BA.debugLine="vSql = vSql & \"WHERE NOMEUSU = '\"&Main.Usuario&\"'";
_vsql = _vsql+"WHERE NOMEUSU = '"+parent.mostCurrent._main._usuario /*String*/ +"' "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1401;BA.debugLine="Str = \"{\" & Chr(13)";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1402;BA.debugLine="Str = Str & Chr(34) & \"serviceName\" & Chr(34) &\":";
_str = _str+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1403;BA.debugLine="Str = Str & \"	\"&Chr(34) & \"requestBody\" & Chr(34)";
_str = _str+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1404;BA.debugLine="Str = Str & \"			\"&Chr(34) & \"sql\" & Chr(34) &\": \"";
_str = _str+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1405;BA.debugLine="Str = Str & \"		}\"& Chr(13)";
_str = _str+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1406;BA.debugLine="Str = Str & \"}\"& Chr(13)";
_str = _str+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1408;BA.debugLine="Dim jUsu As HttpJob";
_jusu = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1409;BA.debugLine="jUsu.Initialize(\"\" , Me)";
_jusu._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 1410;BA.debugLine="jUsu.PostString(Main.gSankhya.ServiceUrl(\"DbExplo";
_jusu._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 1411;BA.debugLine="jUsu.GetRequest.SetContentType(\"application/json;";
_jusu._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 1412;BA.debugLine="jUsu.GetRequest.SetHeader(\"Content-Type\", \"applic";
_jusu._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 1413;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jUsu)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jusu);
 //BA.debugLineNum = 1415;BA.debugLine="Wait For (jUsu) JobDone(jUsu As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jusu));
this.state = 28;
return;
case 28:
//C
this.state = 5;
_jusu = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1417;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 1418;BA.debugLine="JSON.Initialize(jUsu.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_jusu._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 1420;BA.debugLine="Dim root As Map";
_root = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1421;BA.debugLine="root = JSON.NextObject";
_root = _json.NextObject();
 //BA.debugLineNum = 1422;BA.debugLine="Dim Status As String";
_status = "";
 //BA.debugLineNum = 1423;BA.debugLine="Status = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 1424;BA.debugLine="If Status = 1 Then";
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
 //BA.debugLineNum = 1425;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 1426;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 1427;BA.debugLine="Dim elementData As List";
_elementdata = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1429;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 1430;BA.debugLine="Try";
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
 //BA.debugLineNum = 1431;BA.debugLine="Main.SQL1.ExecNonQuery(\"delete from tbUsuario \"";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("delete from tbUsuario ");
 //BA.debugLineNum = 1432;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 1434;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("05832753",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 1435;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 13:
//C
this.state = 14;
this.catchState = 0;
;
 //BA.debugLineNum = 1437;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 //BA.debugLineNum = 1439;BA.debugLine="For i = 0 To rows.Size -1";
if (true) break;

case 14:
//for
this.state = 23;
step44 = 1;
limit44 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 29;
if (true) break;

case 29:
//C
this.state = 23;
if ((step44 > 0 && _i <= limit44) || (step44 < 0 && _i >= limit44)) this.state = 16;
if (true) break;

case 30:
//C
this.state = 29;
_i = ((int)(0 + _i + step44)) ;
if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 1440;BA.debugLine="elementData = rows.Get(i)";
_elementdata = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 1443;BA.debugLine="Main.SQL1.BeginTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .BeginTransaction();
 //BA.debugLineNum = 1444;BA.debugLine="Try";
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
 //BA.debugLineNum = 1445;BA.debugLine="Main.SQL1.ExecNonQuery(\"INSERT INTO tbUsuario";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecNonQuery("INSERT INTO tbUsuario VALUES('"+BA.ObjectToString(_elementdata.Get((int) (0)))+"','"+BA.ObjectToString(_elementdata.Get((int) (1)))+"','"+BA.ObjectToString(_elementdata.Get((int) (2)))+"','"+BA.ObjectToString(_elementdata.Get((int) (3)))+"' )");
 //BA.debugLineNum = 1446;BA.debugLine="Main.SQL1.TransactionSuccessful";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .TransactionSuccessful();
 //BA.debugLineNum = 1448;BA.debugLine="Main.codusu = elementData.Get(3)";
parent.mostCurrent._main._codusu /*String*/  = BA.ObjectToString(_elementdata.Get((int) (3)));
 if (true) break;

case 21:
//C
this.state = 22;
this.catchState = 0;
 //BA.debugLineNum = 1450;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("05832769",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 1451;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mes";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 if (true) break;
if (true) break;

case 22:
//C
this.state = 30;
this.catchState = 0;
;
 //BA.debugLineNum = 1453;BA.debugLine="Main.SQL1.EndTransaction";
parent.mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .EndTransaction();
 if (true) break;
if (true) break;

case 23:
//C
this.state = 26;
;
 //BA.debugLineNum = 1456;BA.debugLine="jUsu.Release";
_jusu._release /*String*/ ();
 //BA.debugLineNum = 1457;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 1461;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 1462;BA.debugLine="Dim statusMessage As String";
_statusmessage = "";
 //BA.debugLineNum = 1463;BA.debugLine="statusMessage = root.Get(\"statusMessage\")";
_statusmessage = BA.ObjectToString(_root.Get((Object)("statusMessage")));
 //BA.debugLineNum = 1465;BA.debugLine="Msgbox(\"Error: \" & statusMessage, \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Error: "+_statusmessage),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 26:
//C
this.state = -1;
;
 //BA.debugLineNum = 1468;BA.debugLine="jUsu.Release";
_jusu._release /*String*/ ();
 //BA.debugLineNum = 1473;BA.debugLine="End Sub";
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
public static void  _jobdone(b4a.Wms.httpjob _jusu) throws Exception{
}
public static String  _btnaprovacoes_click() throws Exception{
 //BA.debugLineNum = 1500;BA.debugLine="Sub btnAprovacoes_Click";
 //BA.debugLineNum = 1501;BA.debugLine="ShowAprovacoes";
_showaprovacoes();
 //BA.debugLineNum = 1502;BA.debugLine="End Sub";
return "";
}
public static String  _btnaprovadores_click() throws Exception{
 //BA.debugLineNum = 362;BA.debugLine="Sub btnAprovadores_Click";
 //BA.debugLineNum = 363;BA.debugLine="ShowAprovadoresPanel";
_showaprovadorespanel();
 //BA.debugLineNum = 364;BA.debugLine="End Sub";
return "";
}
public static String  _btnaprovadoresnovo_click() throws Exception{
 //BA.debugLineNum = 443;BA.debugLine="Sub btnAprovadoresNovo_Click";
 //BA.debugLineNum = 444;BA.debugLine="edtAprovadorNome.Text = \"\"";
mostCurrent._edtaprovadornome.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 445;BA.debugLine="edtAprovadorNome.RequestFocus";
mostCurrent._edtaprovadornome.RequestFocus();
 //BA.debugLineNum = 446;BA.debugLine="End Sub";
return "";
}
public static void  _btnaprovadoressalvar_click() throws Exception{
ResumableSub_btnAprovadoresSalvar_Click rsub = new ResumableSub_btnAprovadoresSalvar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnAprovadoresSalvar_Click extends BA.ResumableSub {
public ResumableSub_btnAprovadoresSalvar_Click(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _nome = "";
String _col = "";
long _nextcod = 0L;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _r = null;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 449;BA.debugLine="Dim nome As String = edtAprovadorNome.Text.Trim";
_nome = parent.mostCurrent._edtaprovadornome.getText().trim();
 //BA.debugLineNum = 450;BA.debugLine="If nome = \"\" Then";
if (true) break;

case 1:
//if
this.state = 4;
if ((_nome).equals("")) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 451;BA.debugLine="Msgbox(\"Informe o Aprovador.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Informe o Aprovador."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 452;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 454;BA.debugLine="Wait For (ResolveAprovNomeCol) Complete (col As S";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveaprovnomecol());
this.state = 21;
return;
case 21:
//C
this.state = 5;
_col = (String) result[0];
;
 //BA.debugLineNum = 455;BA.debugLine="If col = \"\" Then col = \"NOMEUSU\"";
if (true) break;

case 5:
//if
this.state = 10;
if ((_col).equals("")) { 
this.state = 7;
;}if (true) break;

case 7:
//C
this.state = 10;
_col = "NOMEUSU";
if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 456;BA.debugLine="Wait For (ResolveNextAprovListaCod) Complete (nex";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolvenextaprovlistacod());
this.state = 22;
return;
case 22:
//C
this.state = 11;
_nextcod = (Long) result[0];
;
 //BA.debugLineNum = 457;BA.debugLine="If nextCod <= 0 Then";
if (true) break;

case 11:
//if
this.state = 14;
if (_nextcod<=0) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 458;BA.debugLine="Msgbox(\"Falha ao obter COD.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha ao obter COD."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 459;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 14:
//C
this.state = 15;
;
 //BA.debugLineNum = 461;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 462;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 463;BA.debugLine="lf.Put(col, nome)";
_lf.Put((Object)(_col),(Object)(_nome));
 //BA.debugLineNum = 464;BA.debugLine="Wait For (SaveAdConfListaAprovWms(nextCod, lf)) C";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconflistaaprovwms(_nextcod,_lf));
this.state = 23;
return;
case 23:
//C
this.state = 15;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 465;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 15:
//if
this.state = 20;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 17;
}else {
this.state = 19;
}if (true) break;

case 17:
//C
this.state = 20;
 //BA.debugLineNum = 466;BA.debugLine="edtAprovadorNome.Text = \"\"";
parent.mostCurrent._edtaprovadornome.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 467;BA.debugLine="CallSubDelayed(Me, \"LoadAprovadores\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modmenu.getObject(),"LoadAprovadores");
 if (true) break;

case 19:
//C
this.state = 20;
 //BA.debugLineNum = 469;BA.debugLine="Msgbox(\"Falha ao salvar aprovador: \" & r.GetDefa";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha ao salvar aprovador: "+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 20:
//C
this.state = -1;
;
 //BA.debugLineNum = 471;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _btnaprovadoresvoltar_click() throws Exception{
 //BA.debugLineNum = 439;BA.debugLine="Sub btnAprovadoresVoltar_Click";
 //BA.debugLineNum = 440;BA.debugLine="If pnlAprovadores.IsInitialized Then pnlAprovador";
if (mostCurrent._pnlaprovadores.IsInitialized()) { 
mostCurrent._pnlaprovadores.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 441;BA.debugLine="End Sub";
return "";
}
public static void  _btnaprovadorexcluir_click() throws Exception{
ResumableSub_btnAprovadorExcluir_Click rsub = new ResumableSub_btnAprovadorExcluir_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnAprovadorExcluir_Click extends BA.ResumableSub {
public ResumableSub_btnAprovadorExcluir_Click(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
anywheresoftware.b4a.objects.ButtonWrapper _b = null;
long _cod = 0L;
anywheresoftware.b4a.objects.collections.Map _r = null;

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
 //BA.debugLineNum = 502;BA.debugLine="Dim b As Button = Sender";
_b = new anywheresoftware.b4a.objects.ButtonWrapper();
_b = (anywheresoftware.b4a.objects.ButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ButtonWrapper(), (android.widget.Button)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 503;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 504;BA.debugLine="Try";
if (true) break;

case 1:
//try
this.state = 6;
this.catchState = 5;
this.state = 3;
if (true) break;

case 3:
//C
this.state = 6;
this.catchState = 5;
 //BA.debugLineNum = 505;BA.debugLine="cod = b.Tag";
_cod = BA.ObjectToLongNumber(_b.getTag());
 if (true) break;

case 5:
//C
this.state = 6;
this.catchState = 0;
 //BA.debugLineNum = 507;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;
;
 //BA.debugLineNum = 509;BA.debugLine="If cod <= 0 Then Return";

case 6:
//if
this.state = 11;
this.catchState = 0;
if (_cod<=0) { 
this.state = 8;
;}if (true) break;

case 8:
//C
this.state = 11;
if (true) return ;
if (true) break;

case 11:
//C
this.state = 12;
;
 //BA.debugLineNum = 510;BA.debugLine="Wait For (RemoveAdConfListaAprovWms(cod)) Complet";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _removeadconflistaaprovwms(_cod));
this.state = 18;
return;
case 18:
//C
this.state = 12;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 511;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 12:
//if
this.state = 17;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 14;
}else {
this.state = 16;
}if (true) break;

case 14:
//C
this.state = 17;
 //BA.debugLineNum = 512;BA.debugLine="CallSubDelayed(Me, \"LoadAprovadores\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modmenu.getObject(),"LoadAprovadores");
 if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 514;BA.debugLine="Msgbox(\"Falha ao excluir: \" & r.GetDefault(\"MSG\"";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha ao excluir: "+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 17:
//C
this.state = -1;
;
 //BA.debugLineNum = 516;BA.debugLine="End Sub";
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
public static String  _btnaprovrealizadas_click() throws Exception{
 //BA.debugLineNum = 268;BA.debugLine="Sub btnAprovRealizadas_Click";
 //BA.debugLineNum = 269;BA.debugLine="EnsureAprovPanel";
_ensureaprovpanel();
 //BA.debugLineNum = 270;BA.debugLine="aprovShowApproved = True";
_aprovshowapproved = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 271;BA.debugLine="pnlAprov.Visible = True";
mostCurrent._pnlaprov.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 272;BA.debugLine="pnlAprov.BringToFront";
mostCurrent._pnlaprov.BringToFront();
 //BA.debugLineNum = 273;BA.debugLine="CallSubDelayed(Me, \"LoadAprovacoes\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modmenu.getObject(),"LoadAprovacoes");
 //BA.debugLineNum = 274;BA.debugLine="End Sub";
return "";
}
public static void  _btnaprovrow_click() throws Exception{
ResumableSub_btnAprovRow_Click rsub = new ResumableSub_btnAprovRow_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnAprovRow_Click extends BA.ResumableSub {
public ResumableSub_btnAprovRow_Click(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
anywheresoftware.b4a.objects.ButtonWrapper _b = null;
anywheresoftware.b4a.objects.collections.Map _tag = null;
long _cod = 0L;
String _pedorig = "";
boolean _ok = false;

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
 //BA.debugLineNum = 1357;BA.debugLine="Dim b As Button = Sender";
_b = new anywheresoftware.b4a.objects.ButtonWrapper();
_b = (anywheresoftware.b4a.objects.ButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ButtonWrapper(), (android.widget.Button)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 1358;BA.debugLine="Dim tag As Map = b.Tag";
_tag = new anywheresoftware.b4a.objects.collections.Map();
_tag = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_b.getTag()));
 //BA.debugLineNum = 1359;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 1360;BA.debugLine="Dim pedorig As String = \"\"";
_pedorig = "";
 //BA.debugLineNum = 1361;BA.debugLine="If tag.IsInitialized Then";
if (true) break;

case 1:
//if
this.state = 10;
if (_tag.IsInitialized()) { 
this.state = 3;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 1362;BA.debugLine="Try";
if (true) break;

case 4:
//try
this.state = 9;
this.catchState = 8;
this.state = 6;
if (true) break;

case 6:
//C
this.state = 9;
this.catchState = 8;
 //BA.debugLineNum = 1363;BA.debugLine="cod = tag.Get(\"COD\")";
_cod = BA.ObjectToLongNumber(_tag.Get((Object)("COD")));
 if (true) break;

case 8:
//C
this.state = 9;
this.catchState = 0;
 //BA.debugLineNum = 1365;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;

case 9:
//C
this.state = 10;
this.catchState = 0;
;
 //BA.debugLineNum = 1367;BA.debugLine="pedorig = \"\" & tag.GetDefault(\"PED\", \"\")";
_pedorig = ""+BA.ObjectToString(_tag.GetDefault((Object)("PED"),(Object)("")));
 if (true) break;
;
 //BA.debugLineNum = 1369;BA.debugLine="If aprovShowApproved Then";

case 10:
//if
this.state = 15;
if (parent._aprovshowapproved) { 
this.state = 12;
}else {
this.state = 14;
}if (true) break;

case 12:
//C
this.state = 15;
 //BA.debugLineNum = 1370;BA.debugLine="Wait For (CancelarPedOrig(cod, pedorig)) Complet";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _cancelarpedorig(_cod,_pedorig));
this.state = 25;
return;
case 25:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 1372;BA.debugLine="Wait For (AprovarPedOrig(cod, pedorig)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _aprovarpedorig(_cod,_pedorig));
this.state = 26;
return;
case 26:
//C
this.state = 15;
_ok = (Boolean) result[0];
;
 if (true) break;
;
 //BA.debugLineNum = 1374;BA.debugLine="If ok = False Then";

case 15:
//if
this.state = 24;
if (_ok==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 17;
}if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 1375;BA.debugLine="If aprovShowApproved Then";
if (true) break;

case 18:
//if
this.state = 23;
if (parent._aprovshowapproved) { 
this.state = 20;
}else {
this.state = 22;
}if (true) break;

case 20:
//C
this.state = 23;
 //BA.debugLineNum = 1376;BA.debugLine="Msgbox(\"Não foi possível cancelar a aprovação.\"";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi possível cancelar a aprovação."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 1378;BA.debugLine="Msgbox(\"Não foi possível aprovar o pedido.\", \"W";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Não foi possível aprovar o pedido."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 23:
//C
this.state = 24;
;
 //BA.debugLineNum = 1380;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 24:
//C
this.state = -1;
;
 //BA.debugLineNum = 1382;BA.debugLine="CallSubDelayed(Me, \"LoadAprovacoes\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modmenu.getObject(),"LoadAprovacoes");
 //BA.debugLineNum = 1383;BA.debugLine="End Sub";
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
public static String  _btnaprovvoltar_click() throws Exception{
 //BA.debugLineNum = 264;BA.debugLine="Sub btnAprovVoltar_Click";
 //BA.debugLineNum = 265;BA.debugLine="If pnlAprov.IsInitialized Then pnlAprov.Visible =";
if (mostCurrent._pnlaprov.IsInitialized()) { 
mostCurrent._pnlaprov.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 266;BA.debugLine="End Sub";
return "";
}
public static String  _btncfgmain_click() throws Exception{
 //BA.debugLineNum = 276;BA.debugLine="Sub btnCfgMain_Click";
 //BA.debugLineNum = 277;BA.debugLine="ShowPeriodConfig";
_showperiodconfig();
 //BA.debugLineNum = 278;BA.debugLine="End Sub";
return "";
}
public static String  _btnconferencia_click() throws Exception{
 //BA.debugLineNum = 1492;BA.debugLine="Sub btnConferencia_Click";
 //BA.debugLineNum = 1493;BA.debugLine="StartActivity(modConferencia)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modconferencia.getObject()));
 //BA.debugLineNum = 1494;BA.debugLine="End Sub";
return "";
}
public static String  _btnperiodcancelar_click() throws Exception{
 //BA.debugLineNum = 358;BA.debugLine="Sub btnPeriodCancelar_Click";
 //BA.debugLineNum = 359;BA.debugLine="If pnlPeriod.IsInitialized Then pnlPeriod.Visible";
if (mostCurrent._pnlperiod.IsInitialized()) { 
mostCurrent._pnlperiod.setVisible(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 360;BA.debugLine="End Sub";
return "";
}
public static void  _btnperiodsalvar_click() throws Exception{
ResumableSub_btnPeriodSalvar_Click rsub = new ResumableSub_btnPeriodSalvar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnPeriodSalvar_Click extends BA.ResumableSub {
public ResumableSub_btnPeriodSalvar_Click(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _dtini = "";
String _dtfim = "";
String _ativo = "";
long _cod = 0L;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _r = null;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 890;BA.debugLine="Dim dtIni As String = edtDtIni.Text.Trim";
_dtini = parent.mostCurrent._edtdtini.getText().trim();
 //BA.debugLineNum = 891;BA.debugLine="Dim dtFim As String = edtDtFim.Text.Trim";
_dtfim = parent.mostCurrent._edtdtfim.getText().trim();
 //BA.debugLineNum = 892;BA.debugLine="Dim ativo As String = IIf(chkAtivo.Checked, \"1\",";
_ativo = BA.ObjectToString(((parent.mostCurrent._chkativo.getChecked()) ? ((Object)("1")) : ((Object)("0"))));
 //BA.debugLineNum = 893;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 894;BA.debugLine="Wait For (ResolvePeriodCod) Complete (cod As Long";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveperiodcod());
this.state = 14;
return;
case 14:
//C
this.state = 1;
_cod = (Long) result[0];
;
 //BA.debugLineNum = 895;BA.debugLine="If cod <= 0 Then";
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
 //BA.debugLineNum = 896;BA.debugLine="Wait For (ResolveNextPeriodCod) Complete (cod As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolvenextperiodcod());
this.state = 15;
return;
case 15:
//C
this.state = 4;
_cod = (Long) result[0];
;
 if (true) break;
;
 //BA.debugLineNum = 898;BA.debugLine="If cod <= 0 Then";

case 4:
//if
this.state = 7;
if (_cod<=0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 899;BA.debugLine="Msgbox(\"Falha ao obter COD do período.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha ao obter COD do período."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 900;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 902;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 903;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 904;BA.debugLine="lf.Put(\"ID\", \"1\")";
_lf.Put((Object)("ID"),(Object)("1"));
 //BA.debugLineNum = 905;BA.debugLine="lf.Put(\"DTINICICO\", dtIni)";
_lf.Put((Object)("DTINICICO"),(Object)(_dtini));
 //BA.debugLineNum = 906;BA.debugLine="lf.Put(\"DTFIM\", dtFim)";
_lf.Put((Object)("DTFIM"),(Object)(_dtfim));
 //BA.debugLineNum = 907;BA.debugLine="lf.Put(\"ATIVO\", ativo)";
_lf.Put((Object)("ATIVO"),(Object)(_ativo));
 //BA.debugLineNum = 908;BA.debugLine="Wait For (SaveAdConfPerWms(cod, lf)) Complete (r";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfperwms(_cod,_lf));
this.state = 16;
return;
case 16:
//C
this.state = 8;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 909;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 8:
//if
this.state = 13;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 10;
}else {
this.state = 12;
}if (true) break;

case 10:
//C
this.state = 13;
 //BA.debugLineNum = 910;BA.debugLine="Msgbox(\"Período salvo.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Período salvo."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 911;BA.debugLine="pnlPeriod.Visible = False";
parent.mostCurrent._pnlperiod.setVisible(anywheresoftware.b4a.keywords.Common.False);
 if (true) break;

case 12:
//C
this.state = 13;
 //BA.debugLineNum = 913;BA.debugLine="Msgbox(\"Falha ao salvar período: \" & r.GetDefaul";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha ao salvar período: "+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 if (true) break;

case 13:
//C
this.state = -1;
;
 //BA.debugLineNum = 915;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _btnsair_click() throws Exception{
int _result = 0;
 //BA.debugLineNum = 1483;BA.debugLine="Sub btnSair_Click";
 //BA.debugLineNum = 1484;BA.debugLine="Dim result As Int";
_result = 0;
 //BA.debugLineNum = 1485;BA.debugLine="result = Msgbox2(\"Você deseja realmente sair do s";
_result = anywheresoftware.b4a.keywords.Common.Msgbox2(BA.ObjectToCharSequence("Você deseja realmente sair do sistema?"),BA.ObjectToCharSequence(""),"Sim","","Não",(android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.Null),mostCurrent.activityBA);
 //BA.debugLineNum = 1486;BA.debugLine="If result = DialogResponse.Positive Then";
if (_result==anywheresoftware.b4a.keywords.Common.DialogResponse.POSITIVE) { 
 //BA.debugLineNum = 1487;BA.debugLine="ExitApplication";
anywheresoftware.b4a.keywords.Common.ExitApplication();
 };
 //BA.debugLineNum = 1489;BA.debugLine="Fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 1490;BA.debugLine="End Sub";
return "";
}
public static String  _btnseparacao_click() throws Exception{
 //BA.debugLineNum = 1496;BA.debugLine="Sub btnSeparacao_Click";
 //BA.debugLineNum = 1497;BA.debugLine="StartActivity(modSeparacao)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._modseparacao.getObject()));
 //BA.debugLineNum = 1498;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _cancelarpedorig(long _cod,String _pedorig) throws Exception{
ResumableSub_CancelarPedOrig rsub = new ResumableSub_CancelarPedOrig(null,_cod,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_CancelarPedOrig extends BA.ResumableSub {
public ResumableSub_CancelarPedOrig(b4a.Wms.modmenu parent,long _cod,String _pedorig) {
this.parent = parent;
this._cod = _cod;
this._pedorig = _pedorig;
}
b4a.Wms.modmenu parent;
long _cod;
String _pedorig;
String _ped = "";
String _keycol = "";
long _confcod = 0L;
anywheresoftware.b4a.objects.collections.Map _lf = null;
anywheresoftware.b4a.objects.collections.Map _ru = null;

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
 //BA.debugLineNum = 1318;BA.debugLine="Dim ped As String = (\"\" & pedorig).Trim";
_ped = (""+_pedorig).trim();
 //BA.debugLineNum = 1319;BA.debugLine="If ped = \"\" Then Return False";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1320;BA.debugLine="Wait For (ResolveConfKeyCol) Complete (keyCol As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfkeycol());
this.state = 22;
return;
case 22:
//C
this.state = 7;
_keycol = (String) result[0];
;
 //BA.debugLineNum = 1321;BA.debugLine="If keyCol = \"\" Then keyCol = \"PEDIORIG\"";
if (true) break;

case 7:
//if
this.state = 12;
if ((_keycol).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_keycol = "PEDIORIG";
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1322;BA.debugLine="Dim confCod As Long = cod";
_confcod = _cod;
 //BA.debugLineNum = 1323;BA.debugLine="If confCod <= 0 Then";
if (true) break;

case 13:
//if
this.state = 16;
if (_confcod<=0) { 
this.state = 15;
}if (true) break;

case 15:
//C
this.state = 16;
 //BA.debugLineNum = 1324;BA.debugLine="Wait For (ResolveConfCodByPed(keyCol, ped)) Comp";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfcodbyped(_keycol,_ped));
this.state = 23;
return;
case 23:
//C
this.state = 16;
_confcod = (Long) result[0];
;
 if (true) break;
;
 //BA.debugLineNum = 1326;BA.debugLine="If confCod <= 0 Then Return False";

case 16:
//if
this.state = 21;
if (_confcod<=0) { 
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
this.state = -1;
;
 //BA.debugLineNum = 1327;BA.debugLine="Dim lf As Map";
_lf = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1328;BA.debugLine="lf.Initialize";
_lf.Initialize();
 //BA.debugLineNum = 1329;BA.debugLine="lf.Put(\"SITUACAO\", \"Aguardando Aprovação\")";
_lf.Put((Object)("SITUACAO"),(Object)("Aguardando Aprovação"));
 //BA.debugLineNum = 1330;BA.debugLine="lf.Put(\"APROVCONF\", \"0\")";
_lf.Put((Object)("APROVCONF"),(Object)("0"));
 //BA.debugLineNum = 1331;BA.debugLine="Wait For (SaveAdConfWms(confCod, lf)) Complete (r";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _saveadconfwms(_confcod,_lf));
this.state = 24;
return;
case 24:
//C
this.state = -1;
_ru = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1332;BA.debugLine="Return rU.IsInitialized And rU.GetDefault(\"OK\", F";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_ru.IsInitialized() && BA.ObjectToBoolean(_ru.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))));return;};
 //BA.debugLineNum = 1333;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createaprovadorrow(long _cod,String _nome,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.ButtonWrapper _b = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
 //BA.debugLineNum = 473;BA.debugLine="Private Sub CreateAprovadorRow(cod As Long, nome A";
 //BA.debugLineNum = 474;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 475;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 476;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 478;BA.debugLine="Dim l As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 479;BA.debugLine="l.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 480;BA.debugLine="l.Text = nome";
_l.setText(BA.ObjectToCharSequence(_nome));
 //BA.debugLineNum = 481;BA.debugLine="l.TextColor = Colors.RGB(42, 83, 161)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 482;BA.debugLine="l.TextSize = 16";
_l.setTextSize((float) (16));
 //BA.debugLineNum = 483;BA.debugLine="l.Typeface = Typeface.DEFAULT_BOLD";
_l.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 484;BA.debugLine="l.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEF";
_l.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL+anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 486;BA.debugLine="Dim b As Button";
_b = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 487;BA.debugLine="b.Initialize(\"btnAprovadorExcluir\")";
_b.Initialize(mostCurrent.activityBA,"btnAprovadorExcluir");
 //BA.debugLineNum = 488;BA.debugLine="b.Text = \"Excluir\"";
_b.setText(BA.ObjectToCharSequence("Excluir"));
 //BA.debugLineNum = 489;BA.debugLine="b.TextColor = Colors.White";
_b.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 490;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 491;BA.debugLine="cd.Initialize2(Colors.RGB(220, 60, 60), 10dip, 0d";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (60),(int) (60)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (60),(int) (60)));
 //BA.debugLineNum = 492;BA.debugLine="b.Background = cd";
_b.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 493;BA.debugLine="b.TextSize = 14";
_b.setTextSize((float) (14));
 //BA.debugLineNum = 494;BA.debugLine="b.Tag = cod";
_b.setTag((Object)(_cod));
 //BA.debugLineNum = 496;BA.debugLine="p.AddView(l, 12dip, 0, Width - 12dip - 110dip, He";
_p.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (0),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110))),_height);
 //BA.debugLineNum = 497;BA.debugLine="p.AddView(b, Width - 12dip - 96dip, (Height - 36d";
_p.AddView((android.view.View)(_b.getObject()),(int) (_width-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96))),(int) ((_height-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)))/(double)2),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 498;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 499;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.PanelWrapper  _createaprovrow(long _cod,String _pedorig,String _cliente,String _situacao,boolean _aprovado,int _width,int _height) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
int _pad = 0;
int _contentw = 0;
int _halfw = 0;
int _xleft = 0;
int _xright = 0;
String _pedshow = "";
String _sitshow = "";
anywheresoftware.b4a.objects.LabelWrapper _tped = null;
anywheresoftware.b4a.objects.LabelWrapper _vped = null;
anywheresoftware.b4a.objects.LabelWrapper _tsit = null;
anywheresoftware.b4a.objects.LabelWrapper _vsit = null;
anywheresoftware.b4a.objects.LabelWrapper _lcli = null;
anywheresoftware.b4a.objects.ButtonWrapper _btn = null;
anywheresoftware.b4a.objects.collections.Map _tag = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdbtn = null;
int _topy = 0;
int _titleh = 0;
int _valh = 0;
int _btnh = 0;
int _btny = 0;
int _cliy = 0;
int _clih = 0;
 //BA.debugLineNum = 1194;BA.debugLine="Private Sub CreateAprovRow(cod As Long, pedorig As";
 //BA.debugLineNum = 1195;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 1196;BA.debugLine="p.Initialize(\"\")";
_p.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1197;BA.debugLine="p.Color = Colors.White";
_p.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 1199;BA.debugLine="Dim pad As Int = 10dip";
_pad = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 1200;BA.debugLine="Dim contentW As Int = Width - pad * 2";
_contentw = (int) (_width-_pad*2);
 //BA.debugLineNum = 1201;BA.debugLine="Dim halfW As Int = contentW / 2";
_halfw = (int) (_contentw/(double)2);
 //BA.debugLineNum = 1202;BA.debugLine="Dim xLeft As Int = pad";
_xleft = _pad;
 //BA.debugLineNum = 1203;BA.debugLine="Dim xRight As Int = pad + halfW";
_xright = (int) (_pad+_halfw);
 //BA.debugLineNum = 1205;BA.debugLine="Dim pedShow As String = (\"\" & pedorig).Trim";
_pedshow = (""+_pedorig).trim();
 //BA.debugLineNum = 1206;BA.debugLine="If pedShow = \"\" Then pedShow = \"#\" & cod";
if ((_pedshow).equals("")) { 
_pedshow = "#"+BA.NumberToString(_cod);};
 //BA.debugLineNum = 1207;BA.debugLine="Dim sitShow As String = (\"\" & situacao).Trim";
_sitshow = (""+_situacao).trim();
 //BA.debugLineNum = 1208;BA.debugLine="If sitShow = \"\" Then sitShow = \"-\"";
if ((_sitshow).equals("")) { 
_sitshow = "-";};
 //BA.debugLineNum = 1210;BA.debugLine="Dim tPed As Label";
_tped = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1211;BA.debugLine="tPed.Initialize(\"\")";
_tped.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1212;BA.debugLine="tPed.Text = \"N. Pedido\"";
_tped.setText(BA.ObjectToCharSequence("N. Pedido"));
 //BA.debugLineNum = 1213;BA.debugLine="tPed.TextColor = Colors.RGB(110, 110, 110)";
_tped.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (110),(int) (110),(int) (110)));
 //BA.debugLineNum = 1214;BA.debugLine="tPed.TextSize = 11";
_tped.setTextSize((float) (11));
 //BA.debugLineNum = 1215;BA.debugLine="tPed.Typeface = Typeface.DEFAULT_BOLD";
_tped.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1217;BA.debugLine="Dim vPed As Label";
_vped = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1218;BA.debugLine="vPed.Initialize(\"\")";
_vped.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1219;BA.debugLine="vPed.Text = pedShow";
_vped.setText(BA.ObjectToCharSequence(_pedshow));
 //BA.debugLineNum = 1220;BA.debugLine="vPed.TextColor = Colors.RGB(42, 83, 161)";
_vped.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 1221;BA.debugLine="vPed.TextSize = 22";
_vped.setTextSize((float) (22));
 //BA.debugLineNum = 1222;BA.debugLine="vPed.Typeface = Typeface.DEFAULT_BOLD";
_vped.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1224;BA.debugLine="Dim tSit As Label";
_tsit = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1225;BA.debugLine="tSit.Initialize(\"\")";
_tsit.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1226;BA.debugLine="tSit.Text = \"Situação\"";
_tsit.setText(BA.ObjectToCharSequence("Situação"));
 //BA.debugLineNum = 1227;BA.debugLine="tSit.TextColor = Colors.RGB(110, 110, 110)";
_tsit.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (110),(int) (110),(int) (110)));
 //BA.debugLineNum = 1228;BA.debugLine="tSit.TextSize = 11";
_tsit.setTextSize((float) (11));
 //BA.debugLineNum = 1229;BA.debugLine="tSit.Typeface = Typeface.DEFAULT_BOLD";
_tsit.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1231;BA.debugLine="Dim vSit As Label";
_vsit = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1232;BA.debugLine="vSit.Initialize(\"\")";
_vsit.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1233;BA.debugLine="vSit.Text = sitShow";
_vsit.setText(BA.ObjectToCharSequence(_sitshow));
 //BA.debugLineNum = 1234;BA.debugLine="vSit.TextColor = Colors.RGB(42, 83, 161)";
_vsit.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 1235;BA.debugLine="vSit.TextSize = 14";
_vsit.setTextSize((float) (14));
 //BA.debugLineNum = 1236;BA.debugLine="vSit.Typeface = Typeface.DEFAULT_BOLD";
_vsit.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1237;BA.debugLine="vSit.SingleLine = False";
_vsit.setSingleLine(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1239;BA.debugLine="Dim lCli As Label";
_lcli = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1240;BA.debugLine="lCli.Initialize(\"\")";
_lcli.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1241;BA.debugLine="lCli.Text = \"Cliente: \" & cliente";
_lcli.setText(BA.ObjectToCharSequence("Cliente: "+_cliente));
 //BA.debugLineNum = 1242;BA.debugLine="lCli.TextColor = Colors.RGB(42, 83, 161)";
_lcli.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 1243;BA.debugLine="lCli.TextSize = 15";
_lcli.setTextSize((float) (15));
 //BA.debugLineNum = 1244;BA.debugLine="lCli.Typeface = Typeface.DEFAULT_BOLD";
_lcli.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 1245;BA.debugLine="lCli.SingleLine = False";
_lcli.setSingleLine(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1247;BA.debugLine="Dim btn As Button";
_btn = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 1248;BA.debugLine="btn.Initialize(\"btnAprovRow\")";
_btn.Initialize(mostCurrent.activityBA,"btnAprovRow");
 //BA.debugLineNum = 1249;BA.debugLine="Dim tag As Map";
_tag = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1250;BA.debugLine="tag.Initialize";
_tag.Initialize();
 //BA.debugLineNum = 1251;BA.debugLine="tag.Put(\"COD\", cod)";
_tag.Put((Object)("COD"),(Object)(_cod));
 //BA.debugLineNum = 1252;BA.debugLine="tag.Put(\"PED\", pedorig)";
_tag.Put((Object)("PED"),(Object)(_pedorig));
 //BA.debugLineNum = 1253;BA.debugLine="btn.Tag = tag";
_btn.setTag((Object)(_tag.getObject()));
 //BA.debugLineNum = 1254;BA.debugLine="If aprovShowApproved Then";
if (_aprovshowapproved) { 
 //BA.debugLineNum = 1255;BA.debugLine="btn.Text = \"Cancelar\"";
_btn.setText(BA.ObjectToCharSequence("Cancelar"));
 }else {
 //BA.debugLineNum = 1257;BA.debugLine="btn.Text = \"Aprovar\"";
_btn.setText(BA.ObjectToCharSequence("Aprovar"));
 //BA.debugLineNum = 1258;BA.debugLine="If aprovado Then btn.Enabled = False";
if (_aprovado) { 
_btn.setEnabled(anywheresoftware.b4a.keywords.Common.False);};
 };
 //BA.debugLineNum = 1260;BA.debugLine="btn.TextColor = Colors.White";
_btn.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 1261;BA.debugLine="Dim cdBtn As ColorDrawable";
_cdbtn = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 1262;BA.debugLine="cdBtn.Initialize2(Colors.RGB(42, 83, 161), 10dip,";
_cdbtn.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 1263;BA.debugLine="btn.Background = cdBtn";
_btn.setBackground((android.graphics.drawable.Drawable)(_cdbtn.getObject()));
 //BA.debugLineNum = 1264;BA.debugLine="btn.TextSize = 16";
_btn.setTextSize((float) (16));
 //BA.debugLineNum = 1266;BA.debugLine="Dim topY As Int = 8dip";
_topy = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8));
 //BA.debugLineNum = 1267;BA.debugLine="Dim titleH As Int = 14dip";
_titleh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14));
 //BA.debugLineNum = 1268;BA.debugLine="Dim valH As Int = 32dip";
_valh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32));
 //BA.debugLineNum = 1269;BA.debugLine="Dim btnH As Int = 44dip";
_btnh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44));
 //BA.debugLineNum = 1270;BA.debugLine="Dim btnY As Int = Height - btnH - 10dip";
_btny = (int) (_height-_btnh-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)));
 //BA.debugLineNum = 1271;BA.debugLine="Dim cliY As Int = topY + titleH + valH + 10dip";
_cliy = (int) (_topy+_titleh+_valh+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)));
 //BA.debugLineNum = 1272;BA.debugLine="Dim cliH As Int = btnY - cliY - 6dip";
_clih = (int) (_btny-_cliy-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)));
 //BA.debugLineNum = 1273;BA.debugLine="If cliH < 30dip Then cliH = 30dip";
if (_clih<anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))) { 
_clih = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30));};
 //BA.debugLineNum = 1275;BA.debugLine="p.AddView(tPed, xLeft, topY, halfW - 6dip, titleH";
_p.AddView((android.view.View)(_tped.getObject()),_xleft,_topy,(int) (_halfw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),_titleh);
 //BA.debugLineNum = 1276;BA.debugLine="p.AddView(vPed, xLeft, topY + titleH, halfW - 6di";
_p.AddView((android.view.View)(_vped.getObject()),_xleft,(int) (_topy+_titleh),(int) (_halfw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),_valh);
 //BA.debugLineNum = 1277;BA.debugLine="p.AddView(tSit, xRight, topY, halfW - 6dip, title";
_p.AddView((android.view.View)(_tsit.getObject()),_xright,_topy,(int) (_halfw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),_titleh);
 //BA.debugLineNum = 1278;BA.debugLine="p.AddView(vSit, xRight, topY + titleH, halfW - 6d";
_p.AddView((android.view.View)(_vsit.getObject()),_xright,(int) (_topy+_titleh),(int) (_halfw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),_valh);
 //BA.debugLineNum = 1279;BA.debugLine="p.AddView(lCli, xLeft, cliY, contentW, cliH)";
_p.AddView((android.view.View)(_lcli.getObject()),_xleft,_cliy,_contentw,_clih);
 //BA.debugLineNum = 1280;BA.debugLine="p.AddView(btn, xLeft, btnY, contentW, btnH)";
_p.AddView((android.view.View)(_btn.getObject()),_xleft,_btny,_contentw,_btnh);
 //BA.debugLineNum = 1282;BA.debugLine="Return p";
if (true) return _p;
 //BA.debugLineNum = 1283;BA.debugLine="End Sub";
return null;
}
public static String  _ensureaprovadorespanel() throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _header = null;
anywheresoftware.b4a.objects.LabelWrapper _t = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdvoltar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdnovo = null;
anywheresoftware.b4a.objects.PanelWrapper _footer = null;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdsalvar2 = null;
 //BA.debugLineNum = 366;BA.debugLine="Private Sub EnsureAprovadoresPanel";
 //BA.debugLineNum = 367;BA.debugLine="If pnlAprovadores.IsInitialized Then Return";
if (mostCurrent._pnlaprovadores.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 368;BA.debugLine="pnlAprovadores.Initialize(\"\")";
mostCurrent._pnlaprovadores.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 369;BA.debugLine="pnlAprovadores.Color = Colors.White";
mostCurrent._pnlaprovadores.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 370;BA.debugLine="Activity.AddView(pnlAprovadores, 0, 0, 100%x, 100";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlaprovadores.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 372;BA.debugLine="Dim header As Panel";
_header = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 373;BA.debugLine="header.Initialize(\"\")";
_header.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 374;BA.debugLine="header.Color = Colors.RGB(42, 83, 161)";
_header.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 375;BA.debugLine="pnlAprovadores.AddView(header, 0, 0, 100%x, 64dip";
mostCurrent._pnlaprovadores.AddView((android.view.View)(_header.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)));
 //BA.debugLineNum = 377;BA.debugLine="Dim t As Label";
_t = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 378;BA.debugLine="t.Initialize(\"\")";
_t.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 379;BA.debugLine="t.Text = \"Aprovadores\"";
_t.setText(BA.ObjectToCharSequence("Aprovadores"));
 //BA.debugLineNum = 380;BA.debugLine="t.TextColor = Colors.White";
_t.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 381;BA.debugLine="t.TextSize = 20";
_t.setTextSize((float) (20));
 //BA.debugLineNum = 382;BA.debugLine="t.Typeface = Typeface.DEFAULT_BOLD";
_t.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 383;BA.debugLine="t.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEF";
_t.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL+anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 384;BA.debugLine="header.AddView(t, 14dip, 0, 100%x - 200dip, 64dip";
_header.AddView((android.view.View)(_t.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (200))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)));
 //BA.debugLineNum = 386;BA.debugLine="btnAprovadoresVoltar.Initialize(\"btnAprovadoresVo";
mostCurrent._btnaprovadoresvoltar.Initialize(mostCurrent.activityBA,"btnAprovadoresVoltar");
 //BA.debugLineNum = 387;BA.debugLine="btnAprovadoresVoltar.Text = \"Voltar\"";
mostCurrent._btnaprovadoresvoltar.setText(BA.ObjectToCharSequence("Voltar"));
 //BA.debugLineNum = 388;BA.debugLine="btnAprovadoresVoltar.TextColor = Colors.White";
mostCurrent._btnaprovadoresvoltar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 389;BA.debugLine="Dim cdVoltar As ColorDrawable";
_cdvoltar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 390;BA.debugLine="cdVoltar.Initialize2(Colors.Transparent, 8dip, 1d";
_cdvoltar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.Transparent,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 391;BA.debugLine="btnAprovadoresVoltar.Background = cdVoltar";
mostCurrent._btnaprovadoresvoltar.setBackground((android.graphics.drawable.Drawable)(_cdvoltar.getObject()));
 //BA.debugLineNum = 392;BA.debugLine="header.AddView(btnAprovadoresVoltar, 100%x - 96di";
_header.AddView((android.view.View)(mostCurrent._btnaprovadoresvoltar.getObject()),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (82)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 394;BA.debugLine="btnAprovadoresNovo.Initialize(\"btnAprovadoresNovo";
mostCurrent._btnaprovadoresnovo.Initialize(mostCurrent.activityBA,"btnAprovadoresNovo");
 //BA.debugLineNum = 395;BA.debugLine="btnAprovadoresNovo.Text = \"Novo\"";
mostCurrent._btnaprovadoresnovo.setText(BA.ObjectToCharSequence("Novo"));
 //BA.debugLineNum = 396;BA.debugLine="btnAprovadoresNovo.TextColor = Colors.White";
mostCurrent._btnaprovadoresnovo.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 397;BA.debugLine="Dim cdNovo As ColorDrawable";
_cdnovo = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 398;BA.debugLine="cdNovo.Initialize2(Colors.Transparent, 8dip, 1dip";
_cdnovo.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.Transparent,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 399;BA.debugLine="btnAprovadoresNovo.Background = cdNovo";
mostCurrent._btnaprovadoresnovo.setBackground((android.graphics.drawable.Drawable)(_cdnovo.getObject()));
 //BA.debugLineNum = 400;BA.debugLine="header.AddView(btnAprovadoresNovo, 100%x - 188dip";
_header.AddView((android.view.View)(mostCurrent._btnaprovadoresnovo.getObject()),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (188))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (82)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 402;BA.debugLine="clvAprovadores.Initialize(Me, \"clvAprovadores\")";
mostCurrent._clvaprovadores._initialize /*String*/ (mostCurrent.activityBA,modmenu.getObject(),"clvAprovadores");
 //BA.debugLineNum = 403;BA.debugLine="pnlAprovadores.AddView(clvAprovadores.AsView, 0,";
mostCurrent._pnlaprovadores.AddView((android.view.View)(mostCurrent._clvaprovadores._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (86))));
 //BA.debugLineNum = 405;BA.debugLine="Dim footer As Panel";
_footer = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 406;BA.debugLine="footer.Initialize(\"\")";
_footer.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 407;BA.debugLine="footer.Color = Colors.White";
_footer.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 408;BA.debugLine="pnlAprovadores.AddView(footer, 0, 100%y - 86dip,";
mostCurrent._pnlaprovadores.AddView((android.view.View)(_footer.getObject()),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (86))),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (86)));
 //BA.debugLineNum = 410;BA.debugLine="Dim l As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 411;BA.debugLine="l.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 412;BA.debugLine="l.Text = \"Aprovador\"";
_l.setText(BA.ObjectToCharSequence("Aprovador"));
 //BA.debugLineNum = 413;BA.debugLine="l.TextColor = Colors.RGB(110,110,110)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (110),(int) (110),(int) (110)));
 //BA.debugLineNum = 414;BA.debugLine="l.TextSize = 12";
_l.setTextSize((float) (12));
 //BA.debugLineNum = 415;BA.debugLine="l.Typeface = Typeface.DEFAULT_BOLD";
_l.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 416;BA.debugLine="footer.AddView(l, 14dip, 6dip, 100%x - 28dip, 18d";
_footer.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 //BA.debugLineNum = 418;BA.debugLine="edtAprovadorNome.Initialize(\"edtAprovadorNome\")";
mostCurrent._edtaprovadornome.Initialize(mostCurrent.activityBA,"edtAprovadorNome");
 //BA.debugLineNum = 419;BA.debugLine="edtAprovadorNome.Text = \"\"";
mostCurrent._edtaprovadornome.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 420;BA.debugLine="edtAprovadorNome.TextSize = 16";
mostCurrent._edtaprovadornome.setTextSize((float) (16));
 //BA.debugLineNum = 421;BA.debugLine="footer.AddView(edtAprovadorNome, 14dip, 26dip, 10";
_footer.AddView((android.view.View)(mostCurrent._edtaprovadornome.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 423;BA.debugLine="btnAprovadoresSalvar.Initialize(\"btnAprovadoresSa";
mostCurrent._btnaprovadoressalvar.Initialize(mostCurrent.activityBA,"btnAprovadoresSalvar");
 //BA.debugLineNum = 424;BA.debugLine="btnAprovadoresSalvar.Text = \"Salvar\"";
mostCurrent._btnaprovadoressalvar.setText(BA.ObjectToCharSequence("Salvar"));
 //BA.debugLineNum = 425;BA.debugLine="btnAprovadoresSalvar.TextColor = Colors.White";
mostCurrent._btnaprovadoressalvar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 426;BA.debugLine="Dim cdSalvar2 As ColorDrawable";
_cdsalvar2 = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 427;BA.debugLine="cdSalvar2.Initialize2(Colors.RGB(42,83,161), 10di";
_cdsalvar2.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 428;BA.debugLine="btnAprovadoresSalvar.Background = cdSalvar2";
mostCurrent._btnaprovadoressalvar.setBackground((android.graphics.drawable.Drawable)(_cdsalvar2.getObject()));
 //BA.debugLineNum = 429;BA.debugLine="footer.AddView(btnAprovadoresSalvar, 100%x - 14di";
_footer.AddView((android.view.View)(mostCurrent._btnaprovadoressalvar.getObject()),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14))-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 430;BA.debugLine="End Sub";
return "";
}
public static String  _ensureaprovpanel() throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _header = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdvoltar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdreal = null;
 //BA.debugLineNum = 217;BA.debugLine="Private Sub EnsureAprovPanel";
 //BA.debugLineNum = 218;BA.debugLine="If pnlAprov.IsInitialized Then Return";
if (mostCurrent._pnlaprov.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 219;BA.debugLine="pnlAprov.Initialize(\"\")";
mostCurrent._pnlaprov.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 220;BA.debugLine="pnlAprov.Color = Colors.White";
mostCurrent._pnlaprov.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 221;BA.debugLine="Activity.AddView(pnlAprov, 0, 0, 100%x, 100%y)";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlaprov.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 223;BA.debugLine="Dim header As Panel";
_header = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 224;BA.debugLine="header.Initialize(\"\")";
_header.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 225;BA.debugLine="header.Color = Colors.RGB(42, 83, 161)";
_header.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 226;BA.debugLine="pnlAprov.AddView(header, 0, 0, 100%x, 64dip)";
mostCurrent._pnlaprov.AddView((android.view.View)(_header.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)));
 //BA.debugLineNum = 228;BA.debugLine="lblAprovHeader.Initialize(\"\")";
mostCurrent._lblaprovheader.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 229;BA.debugLine="lblAprovHeader.Text = \"Aprovações\"";
mostCurrent._lblaprovheader.setText(BA.ObjectToCharSequence("Aprovações"));
 //BA.debugLineNum = 230;BA.debugLine="lblAprovHeader.TextColor = Colors.White";
mostCurrent._lblaprovheader.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 231;BA.debugLine="lblAprovHeader.TextSize = 20";
mostCurrent._lblaprovheader.setTextSize((float) (20));
 //BA.debugLineNum = 232;BA.debugLine="lblAprovHeader.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lblaprovheader.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 233;BA.debugLine="lblAprovHeader.Gravity = Gravity.CENTER_VERTICAL";
mostCurrent._lblaprovheader.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL+anywheresoftware.b4a.keywords.Common.Gravity.LEFT));
 //BA.debugLineNum = 234;BA.debugLine="header.AddView(lblAprovHeader, 14dip, 0, 100%x -";
_header.AddView((android.view.View)(mostCurrent._lblaprovheader.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),(int) (0),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)));
 //BA.debugLineNum = 236;BA.debugLine="btnAprovVoltar.Initialize(\"btnAprovVoltar\")";
mostCurrent._btnaprovvoltar.Initialize(mostCurrent.activityBA,"btnAprovVoltar");
 //BA.debugLineNum = 237;BA.debugLine="btnAprovVoltar.Text = \"Voltar\"";
mostCurrent._btnaprovvoltar.setText(BA.ObjectToCharSequence("Voltar"));
 //BA.debugLineNum = 238;BA.debugLine="btnAprovVoltar.TextColor = Colors.White";
mostCurrent._btnaprovvoltar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 239;BA.debugLine="Dim cdVoltar As ColorDrawable";
_cdvoltar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 240;BA.debugLine="cdVoltar.Initialize2(Colors.Transparent, 8dip, 1d";
_cdvoltar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.Transparent,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 241;BA.debugLine="btnAprovVoltar.Background = cdVoltar";
mostCurrent._btnaprovvoltar.setBackground((android.graphics.drawable.Drawable)(_cdvoltar.getObject()));
 //BA.debugLineNum = 242;BA.debugLine="header.AddView(btnAprovVoltar, 100%x - 96dip, 14d";
_header.AddView((android.view.View)(mostCurrent._btnaprovvoltar.getObject()),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (82)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 244;BA.debugLine="btnAprovRealizadas.Initialize(\"btnAprovRealizadas";
mostCurrent._btnaprovrealizadas.Initialize(mostCurrent.activityBA,"btnAprovRealizadas");
 //BA.debugLineNum = 245;BA.debugLine="btnAprovRealizadas.Text = \"Ap. Realizadas\"";
mostCurrent._btnaprovrealizadas.setText(BA.ObjectToCharSequence("Ap. Realizadas"));
 //BA.debugLineNum = 246;BA.debugLine="btnAprovRealizadas.TextColor = Colors.White";
mostCurrent._btnaprovrealizadas.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 247;BA.debugLine="Dim cdReal As ColorDrawable";
_cdreal = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 248;BA.debugLine="cdReal.Initialize2(Colors.Transparent, 8dip, 1dip";
_cdreal.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.Transparent,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 249;BA.debugLine="btnAprovRealizadas.Background = cdReal";
mostCurrent._btnaprovrealizadas.setBackground((android.graphics.drawable.Drawable)(_cdreal.getObject()));
 //BA.debugLineNum = 250;BA.debugLine="header.AddView(btnAprovRealizadas, 100%x - 196dip";
_header.AddView((android.view.View)(mostCurrent._btnaprovrealizadas.getObject()),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (196))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (14)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 252;BA.debugLine="clvAprov.Initialize(Me, \"clvAprov\")";
mostCurrent._clvaprov._initialize /*String*/ (mostCurrent.activityBA,modmenu.getObject(),"clvAprov");
 //BA.debugLineNum = 253;BA.debugLine="pnlAprov.AddView(clvAprov.AsView, 0, 64dip, 100%x";
mostCurrent._pnlaprov.AddView((android.view.View)(mostCurrent._clvaprov._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getObject()),(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64)),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),(int) (anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (64))));
 //BA.debugLineNum = 254;BA.debugLine="End Sub";
return "";
}
public static String  _ensureperiodpanel() throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _t = null;
anywheresoftware.b4a.objects.LabelWrapper _tini = null;
anywheresoftware.b4a.objects.LabelWrapper _tfim = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdapv = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdsalvar = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cdcancelar = null;
 //BA.debugLineNum = 280;BA.debugLine="Private Sub EnsurePeriodPanel";
 //BA.debugLineNum = 281;BA.debugLine="If pnlPeriod.IsInitialized Then Return";
if (mostCurrent._pnlperiod.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 282;BA.debugLine="pnlPeriod.Initialize(\"\")";
mostCurrent._pnlperiod.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 283;BA.debugLine="pnlPeriod.Color = Colors.White";
mostCurrent._pnlperiod.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 284;BA.debugLine="Activity.AddView(pnlPeriod, 12dip, 90dip, 100%x -";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._pnlperiod.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (90)),(int) (anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA)-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (260)));
 //BA.debugLineNum = 286;BA.debugLine="Dim t As Label";
_t = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 287;BA.debugLine="t.Initialize(\"\")";
_t.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 288;BA.debugLine="t.Text = \"Aprovação por Período\"";
_t.setText(BA.ObjectToCharSequence("Aprovação por Período"));
 //BA.debugLineNum = 289;BA.debugLine="t.TextColor = Colors.Black";
_t.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 290;BA.debugLine="t.TextSize = 18";
_t.setTextSize((float) (18));
 //BA.debugLineNum = 291;BA.debugLine="t.Typeface = Typeface.DEFAULT_BOLD";
_t.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 292;BA.debugLine="t.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICA";
_t.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 293;BA.debugLine="pnlPeriod.AddView(t, 12dip, 10dip, pnlPeriod.Widt";
mostCurrent._pnlperiod.AddView((android.view.View)(_t.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 295;BA.debugLine="Dim tIni As Label";
_tini = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 296;BA.debugLine="tIni.Initialize(\"\")";
_tini.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 297;BA.debugLine="tIni.Text = \"Dt. Inicio\"";
_tini.setText(BA.ObjectToCharSequence("Dt. Inicio"));
 //BA.debugLineNum = 298;BA.debugLine="tIni.TextColor = Colors.RGB(110,110,110)";
_tini.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (110),(int) (110),(int) (110)));
 //BA.debugLineNum = 299;BA.debugLine="tIni.TextSize = 12";
_tini.setTextSize((float) (12));
 //BA.debugLineNum = 300;BA.debugLine="tIni.Typeface = Typeface.DEFAULT_BOLD";
_tini.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 301;BA.debugLine="pnlPeriod.AddView(tIni, 12dip, 50dip, pnlPeriod.W";
mostCurrent._pnlperiod.AddView((android.view.View)(_tini.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)));
 //BA.debugLineNum = 303;BA.debugLine="edtDtIni.Initialize(\"edtDtIni\")";
mostCurrent._edtdtini.Initialize(mostCurrent.activityBA,"edtDtIni");
 //BA.debugLineNum = 304;BA.debugLine="edtDtIni.Text = \"\"";
mostCurrent._edtdtini.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 305;BA.debugLine="edtDtIni.TextSize = 16";
mostCurrent._edtdtini.setTextSize((float) (16));
 //BA.debugLineNum = 306;BA.debugLine="pnlPeriod.AddView(edtDtIni, 12dip, 72dip, pnlPeri";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._edtdtini.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (72)),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 308;BA.debugLine="Dim tFim As Label";
_tfim = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 309;BA.debugLine="tFim.Initialize(\"\")";
_tfim.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 310;BA.debugLine="tFim.Text = \"Dt. Fim\"";
_tfim.setText(BA.ObjectToCharSequence("Dt. Fim"));
 //BA.debugLineNum = 311;BA.debugLine="tFim.TextColor = Colors.RGB(110,110,110)";
_tfim.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (110),(int) (110),(int) (110)));
 //BA.debugLineNum = 312;BA.debugLine="tFim.TextSize = 12";
_tfim.setTextSize((float) (12));
 //BA.debugLineNum = 313;BA.debugLine="tFim.Typeface = Typeface.DEFAULT_BOLD";
_tfim.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 314;BA.debugLine="pnlPeriod.AddView(tFim, 12dip, 118dip, pnlPeriod.";
mostCurrent._pnlperiod.AddView((android.view.View)(_tfim.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (118)),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)));
 //BA.debugLineNum = 316;BA.debugLine="edtDtFim.Initialize(\"edtDtFim\")";
mostCurrent._edtdtfim.Initialize(mostCurrent.activityBA,"edtDtFim");
 //BA.debugLineNum = 317;BA.debugLine="edtDtFim.Text = \"\"";
mostCurrent._edtdtfim.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 318;BA.debugLine="edtDtFim.TextSize = 16";
mostCurrent._edtdtfim.setTextSize((float) (16));
 //BA.debugLineNum = 319;BA.debugLine="pnlPeriod.AddView(edtDtFim, 12dip, 140dip, pnlPer";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._edtdtfim.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (140)),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 321;BA.debugLine="chkAtivo.Initialize(\"chkAtivo\")";
mostCurrent._chkativo.Initialize(mostCurrent.activityBA,"chkAtivo");
 //BA.debugLineNum = 322;BA.debugLine="chkAtivo.Text = \"Ativo\"";
mostCurrent._chkativo.setText(BA.ObjectToCharSequence("Ativo"));
 //BA.debugLineNum = 323;BA.debugLine="chkAtivo.TextSize = 16";
mostCurrent._chkativo.setTextSize((float) (16));
 //BA.debugLineNum = 324;BA.debugLine="pnlPeriod.AddView(chkAtivo, 12dip, 186dip, 120dip";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._chkativo.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (186)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 326;BA.debugLine="btnAprovadores.Initialize(\"btnAprovadores\")";
mostCurrent._btnaprovadores.Initialize(mostCurrent.activityBA,"btnAprovadores");
 //BA.debugLineNum = 327;BA.debugLine="btnAprovadores.Text = \"Aprovadores\"";
mostCurrent._btnaprovadores.setText(BA.ObjectToCharSequence("Aprovadores"));
 //BA.debugLineNum = 328;BA.debugLine="btnAprovadores.TextColor = Colors.White";
mostCurrent._btnaprovadores.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 329;BA.debugLine="Dim cdApv As ColorDrawable";
_cdapv = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 330;BA.debugLine="cdApv.Initialize2(Colors.RGB(42,83,161), 10dip, 0";
_cdapv.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 331;BA.debugLine="btnAprovadores.Background = cdApv";
mostCurrent._btnaprovadores.setBackground((android.graphics.drawable.Drawable)(_cdapv.getObject()));
 //BA.debugLineNum = 332;BA.debugLine="pnlPeriod.AddView(btnAprovadores, 138dip, 186dip,";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._btnaprovadores.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (138)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (186)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (140)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 334;BA.debugLine="btnPeriodSalvar.Initialize(\"btnPeriodSalvar\")";
mostCurrent._btnperiodsalvar.Initialize(mostCurrent.activityBA,"btnPeriodSalvar");
 //BA.debugLineNum = 335;BA.debugLine="btnPeriodSalvar.Text = \"Salvar\"";
mostCurrent._btnperiodsalvar.setText(BA.ObjectToCharSequence("Salvar"));
 //BA.debugLineNum = 336;BA.debugLine="btnPeriodSalvar.TextColor = Colors.White";
mostCurrent._btnperiodsalvar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 337;BA.debugLine="Dim cdSalvar As ColorDrawable";
_cdsalvar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 338;BA.debugLine="cdSalvar.Initialize2(Colors.RGB(42,83,161), 10dip";
_cdsalvar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (42),(int) (83),(int) (161)));
 //BA.debugLineNum = 339;BA.debugLine="btnPeriodSalvar.Background = cdSalvar";
mostCurrent._btnperiodsalvar.setBackground((android.graphics.drawable.Drawable)(_cdsalvar.getObject()));
 //BA.debugLineNum = 340;BA.debugLine="pnlPeriod.AddView(btnPeriodSalvar, pnlPeriod.Widt";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._btnperiodsalvar.getObject()),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (210))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (226)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 342;BA.debugLine="btnPeriodCancelar.Initialize(\"btnPeriodCancelar\")";
mostCurrent._btnperiodcancelar.Initialize(mostCurrent.activityBA,"btnPeriodCancelar");
 //BA.debugLineNum = 343;BA.debugLine="btnPeriodCancelar.Text = \"Cancelar\"";
mostCurrent._btnperiodcancelar.setText(BA.ObjectToCharSequence("Cancelar"));
 //BA.debugLineNum = 344;BA.debugLine="btnPeriodCancelar.TextColor = Colors.White";
mostCurrent._btnperiodcancelar.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 345;BA.debugLine="Dim cdCancelar As ColorDrawable";
_cdcancelar = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 346;BA.debugLine="cdCancelar.Initialize2(Colors.RGB(120,120,120), 1";
_cdcancelar.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (0)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (120),(int) (120),(int) (120)));
 //BA.debugLineNum = 347;BA.debugLine="btnPeriodCancelar.Background = cdCancelar";
mostCurrent._btnperiodcancelar.setBackground((android.graphics.drawable.Drawable)(_cdcancelar.getObject()));
 //BA.debugLineNum = 348;BA.debugLine="pnlPeriod.AddView(btnPeriodCancelar, pnlPeriod.Wi";
mostCurrent._pnlperiod.AddView((android.view.View)(mostCurrent._btnperiodcancelar.getObject()),(int) (mostCurrent._pnlperiod.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (104))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (226)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (96)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (36)));
 //BA.debugLineNum = 349;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _executerowswithstatus(String _vsql) throws Exception{
ResumableSub_ExecuteRowsWithStatus rsub = new ResumableSub_ExecuteRowsWithStatus(null,_vsql);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ExecuteRowsWithStatus extends BA.ResumableSub {
public ResumableSub_ExecuteRowsWithStatus(b4a.Wms.modmenu parent,String _vsql) {
this.parent = parent;
this._vsql = _vsql;
}
b4a.Wms.modmenu parent;
String _vsql;
anywheresoftware.b4a.objects.collections.Map _out = null;
boolean _ok = false;
String _str = "";
b4a.Wms.httpjob _j = null;
anywheresoftware.b4a.objects.collections.JSONParser _json = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
String _status = "";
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
 //BA.debugLineNum = 1078;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1079;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1080;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 1081;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 1082;BA.debugLine="out.Put(\"ROWS\", Null)";
_out.Put((Object)("ROWS"),anywheresoftware.b4a.keywords.Common.Null);
 //BA.debugLineNum = 1084;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 18;
return;
case 18:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1085;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 1086;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 1087;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 1090;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 1091;BA.debugLine="Str = \"{\" & Chr(13) & _ 		Chr(34) & \"serviceName\"";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1097;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1098;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 1099;BA.debugLine="j.PostString(Main.gSankhya.ServiceUrl(\"DbExplorer";
_j._poststring /*String*/ (parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 1100;BA.debugLine="j.GetRequest.SetContentType(\"application/json;cha";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 1101;BA.debugLine="j.GetRequest.SetHeader(\"Content-Type\", \"applicati";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 1102;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(j)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_j);
 //BA.debugLineNum = 1103;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_j));
this.state = 19;
return;
case 19:
//C
this.state = 5;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1104;BA.debugLine="If j.Success = False Then";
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
 //BA.debugLineNum = 1105;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & j.ErrorMess";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_j._errormessage /*String*/ ));
 //BA.debugLineNum = 1106;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1107;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1109;BA.debugLine="Try";

case 8:
//try
this.state = 17;
this.catchState = 16;
this.state = 10;
if (true) break;

case 10:
//C
this.state = 11;
this.catchState = 16;
 //BA.debugLineNum = 1110;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 1111;BA.debugLine="JSON.Initialize(j.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_j._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 1112;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 1113;BA.debugLine="Dim Status As String = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 1114;BA.debugLine="If Status <> 1 Then";
if (true) break;

case 11:
//if
this.state = 14;
if ((_status).equals(BA.NumberToString(1)) == false) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 1115;BA.debugLine="out.Put(\"MSG\", \"\" & root.GetDefault(\"statusMess";
_out.Put((Object)("MSG"),(Object)(""+BA.ObjectToString(_root.GetDefault((Object)("statusMessage"),(Object)("Erro no retorno.")))));
 //BA.debugLineNum = 1116;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1117;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 14:
//C
this.state = 17;
;
 //BA.debugLineNum = 1119;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 1120;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 1121;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1122;BA.debugLine="out.Put(\"ROWS\", rows)";
_out.Put((Object)("ROWS"),(Object)(_rows.getObject()));
 //BA.debugLineNum = 1123;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1124;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 16:
//C
this.state = 17;
this.catchState = 0;
 //BA.debugLineNum = 1126;BA.debugLine="out.Put(\"MSG\", LastException.Message)";
_out.Put((Object)("MSG"),(Object)(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()));
 //BA.debugLineNum = 1127;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 1128;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 17:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1130;BA.debugLine="End Sub";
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
public static String  _getnomeaprov() throws Exception{
anywheresoftware.b4a.sql.SQL.CursorWrapper _c = null;
String _cod = "";
String _nome = "";
 //BA.debugLineNum = 1132;BA.debugLine="Private Sub GetNomeAprov As String";
 //BA.debugLineNum = 1133;BA.debugLine="If Main.IsMasterLogin Then Return Main.Usuario";
if (mostCurrent._main._ismasterlogin /*boolean*/ ) { 
if (true) return mostCurrent._main._usuario /*String*/ ;};
 //BA.debugLineNum = 1134;BA.debugLine="Try";
try { //BA.debugLineNum = 1135;BA.debugLine="Dim c As Cursor = Main.SQL1.ExecQuery(\"SELECT CO";
_c = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
_c = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(mostCurrent._main._sql1 /*anywheresoftware.b4a.sql.SQL*/ .ExecQuery("SELECT CODUSU, NOMEUSU FROM tbUsuario LIMIT 1")));
 //BA.debugLineNum = 1136;BA.debugLine="If c.RowCount > 0 Then";
if (_c.getRowCount()>0) { 
 //BA.debugLineNum = 1137;BA.debugLine="c.Position = 0";
_c.setPosition((int) (0));
 //BA.debugLineNum = 1138;BA.debugLine="Dim cod As String = (\"\" & c.GetString(\"CODUSU\")";
_cod = (""+_c.GetString("CODUSU")).trim();
 //BA.debugLineNum = 1139;BA.debugLine="Dim nome As String = (\"\" & c.GetString(\"NOMEUSU";
_nome = (""+_c.GetString("NOMEUSU")).trim();
 //BA.debugLineNum = 1140;BA.debugLine="c.Close";
_c.Close();
 //BA.debugLineNum = 1141;BA.debugLine="If cod <> \"\" And nome <> \"\" Then Return cod & \"";
if ((_cod).equals("") == false && (_nome).equals("") == false) { 
if (true) return _cod+" - "+_nome;};
 //BA.debugLineNum = 1142;BA.debugLine="If nome <> \"\" Then Return nome";
if ((_nome).equals("") == false) { 
if (true) return _nome;};
 //BA.debugLineNum = 1143;BA.debugLine="If cod <> \"\" Then Return cod";
if ((_cod).equals("") == false) { 
if (true) return _cod;};
 };
 //BA.debugLineNum = 1145;BA.debugLine="c.Close";
_c.Close();
 } 
       catch (Exception e15) {
			processBA.setLastException(e15); };
 //BA.debugLineNum = 1148;BA.debugLine="Return Main.Usuario";
if (true) return mostCurrent._main._usuario /*String*/ ;
 //BA.debugLineNum = 1149;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 12;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 13;BA.debugLine="Private lblVersao As Label";
mostCurrent._lblversao = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 14;BA.debugLine="Private lblTitulo As Label";
mostCurrent._lbltitulo = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 15;BA.debugLine="Private imgLogo As ImageView";
mostCurrent._imglogo = new anywheresoftware.b4a.objects.ImageViewWrapper();
 //BA.debugLineNum = 17;BA.debugLine="Private btnSair As Panel";
mostCurrent._btnsair = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 18;BA.debugLine="Private btnConferencia As Panel";
mostCurrent._btnconferencia = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 19;BA.debugLine="Private btnSeparacao As Panel";
mostCurrent._btnseparacao = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 20;BA.debugLine="Private btnAprovacoes As Panel";
mostCurrent._btnaprovacoes = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 21;BA.debugLine="Private pnlAprov As Panel";
mostCurrent._pnlaprov = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 22;BA.debugLine="Private lblAprovHeader As Label";
mostCurrent._lblaprovheader = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 23;BA.debugLine="Private btnAprovVoltar As Button";
mostCurrent._btnaprovvoltar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 24;BA.debugLine="Private btnAprovRealizadas As Button";
mostCurrent._btnaprovrealizadas = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 25;BA.debugLine="Private btnCfgMain As Label";
mostCurrent._btncfgmain = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Private pnlPeriod As Panel";
mostCurrent._pnlperiod = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private edtDtIni As EditText";
mostCurrent._edtdtini = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Private edtDtFim As EditText";
mostCurrent._edtdtfim = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 29;BA.debugLine="Private chkAtivo As CheckBox";
mostCurrent._chkativo = new anywheresoftware.b4a.objects.CompoundButtonWrapper.CheckBoxWrapper();
 //BA.debugLineNum = 30;BA.debugLine="Private btnAprovadores As Button";
mostCurrent._btnaprovadores = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Private btnPeriodSalvar As Button";
mostCurrent._btnperiodsalvar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 32;BA.debugLine="Private btnPeriodCancelar As Button";
mostCurrent._btnperiodcancelar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 33;BA.debugLine="Private pnlAprovadores As Panel";
mostCurrent._pnlaprovadores = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 34;BA.debugLine="Private clvAprovadores As CustomListView";
mostCurrent._clvaprovadores = new b4a.Wms.customlistview();
 //BA.debugLineNum = 35;BA.debugLine="Private btnAprovadoresVoltar As Button";
mostCurrent._btnaprovadoresvoltar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 36;BA.debugLine="Private btnAprovadoresNovo As Button";
mostCurrent._btnaprovadoresnovo = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 37;BA.debugLine="Private edtAprovadorNome As EditText";
mostCurrent._edtaprovadornome = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 38;BA.debugLine="Private btnAprovadoresSalvar As Button";
mostCurrent._btnaprovadoressalvar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 39;BA.debugLine="Private aprovNomeCol As String";
mostCurrent._aprovnomecol = "";
 //BA.debugLineNum = 40;BA.debugLine="Private clvAprov As CustomListView";
mostCurrent._clvaprov = new b4a.Wms.customlistview();
 //BA.debugLineNum = 41;BA.debugLine="Private confKeyCol As String";
mostCurrent._confkeycol = "";
 //BA.debugLineNum = 42;BA.debugLine="Private Fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 43;BA.debugLine="Private aprovShowApproved As Boolean";
_aprovshowapproved = false;
 //BA.debugLineNum = 44;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loadaprovacoes() throws Exception{
ResumableSub_LoadAprovacoes rsub = new ResumableSub_LoadAprovacoes(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoadAprovacoes extends BA.ResumableSub {
public ResumableSub_LoadAprovacoes(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _keycol = "";
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _row = null;
long _cod = 0L;
String _pedorig = "";
String _cliente = "";
String _situacao = "";
String _aprov = "";
boolean _isaprov = false;
int _rowh = 0;
int step20;
int limit20;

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
 //BA.debugLineNum = 1152;BA.debugLine="If clvAprov.IsInitialized = False Then Return Fal";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._clvaprov.IsInitialized /*boolean*/ ()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 1153;BA.debugLine="clvAprov.Clear";
parent.mostCurrent._clvaprov._clear /*String*/ ();
 //BA.debugLineNum = 1155;BA.debugLine="Wait For (ResolveConfKeyCol) Complete (keyCol As";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveconfkeycol());
this.state = 45;
return;
case 45:
//C
this.state = 7;
_keycol = (String) result[0];
;
 //BA.debugLineNum = 1156;BA.debugLine="If keyCol = \"\" Then keyCol = \"PEDIORIG\"";
if (true) break;

case 7:
//if
this.state = 12;
if ((_keycol).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_keycol = "PEDIORIG";
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 1157;BA.debugLine="Dim vSql As String";
_vsql = "";
 //BA.debugLineNum = 1158;BA.debugLine="If aprovShowApproved Then";
if (true) break;

case 13:
//if
this.state = 18;
if (parent._aprovshowapproved) { 
this.state = 15;
}else {
this.state = 17;
}if (true) break;

case 15:
//C
this.state = 18;
 //BA.debugLineNum = 1159;BA.debugLine="vSql = \"SELECT COD, \" & keyCol & \", CLIENTE, SIT";
_vsql = "SELECT COD, "+_keycol+", CLIENTE, SITUACAO, ISNULL(APROVCONF, 0) AS APROVCONF FROM AD_CONFWMS WITH (NOLOCK) WHERE ISNULL(APROVCONF, 0) = 1 ORDER BY "+_keycol+" DESC";
 //BA.debugLineNum = 1160;BA.debugLine="lblAprovHeader.Text = \"Ap. Realizadas\"";
parent.mostCurrent._lblaprovheader.setText(BA.ObjectToCharSequence("Ap. Realizadas"));
 if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 1162;BA.debugLine="vSql = \"SELECT COD, \" & keyCol & \", CLIENTE, SIT";
_vsql = "SELECT COD, "+_keycol+", CLIENTE, SITUACAO, ISNULL(APROVCONF, 0) AS APROVCONF FROM AD_CONFWMS WITH (NOLOCK) WHERE ISNULL(APROVCONF, 0) = 0 ORDER BY "+_keycol+" DESC";
 //BA.debugLineNum = 1163;BA.debugLine="lblAprovHeader.Text = \"Aprovações\"";
parent.mostCurrent._lblaprovheader.setText(BA.ObjectToCharSequence("Aprovações"));
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 1165;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 46;
return;
case 46:
//C
this.state = 19;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1166;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
if (true) break;

case 19:
//if
this.state = 22;
if (_r.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || (_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False))).equals((Object)(anywheresoftware.b4a.keywords.Common.False))) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 1167;BA.debugLine="Msgbox(\"Erro ao carregar aprovações: \" & r.GetDe";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao carregar aprovações: "+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 1168;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 22:
//C
this.state = 23;
;
 //BA.debugLineNum = 1171;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 1172;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
if (true) break;

case 23:
//if
this.state = 28;
if (_rows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _rows.getSize()==0) { 
this.state = 25;
;}if (true) break;

case 25:
//C
this.state = 28;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 28:
//C
this.state = 29;
;
 //BA.debugLineNum = 1174;BA.debugLine="For i = 0 To rows.Size - 1";
if (true) break;

case 29:
//for
this.state = 44;
step20 = 1;
limit20 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 47;
if (true) break;

case 47:
//C
this.state = 44;
if ((step20 > 0 && _i <= limit20) || (step20 < 0 && _i >= limit20)) this.state = 31;
if (true) break;

case 48:
//C
this.state = 47;
_i = ((int)(0 + _i + step20)) ;
if (true) break;

case 31:
//C
this.state = 32;
 //BA.debugLineNum = 1175;BA.debugLine="Dim row As List = rows.Get(i)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 1176;BA.debugLine="If row.IsInitialized = False Or row.Size < 5 The";
if (true) break;

case 32:
//if
this.state = 37;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()<5) { 
this.state = 34;
;}if (true) break;

case 34:
//C
this.state = 37;
this.state = 48;
if (true) break;;
if (true) break;

case 37:
//C
this.state = 38;
;
 //BA.debugLineNum = 1177;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 1178;BA.debugLine="Try";
if (true) break;

case 38:
//try
this.state = 43;
this.catchState = 42;
this.state = 40;
if (true) break;

case 40:
//C
this.state = 43;
this.catchState = 42;
 //BA.debugLineNum = 1179;BA.debugLine="cod = row.Get(0)";
_cod = BA.ObjectToLongNumber(_row.Get((int) (0)));
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 1181;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;

case 43:
//C
this.state = 48;
this.catchState = 0;
;
 //BA.debugLineNum = 1183;BA.debugLine="Dim pedorig As String = (\"\" & row.Get(1)).Trim";
_pedorig = (""+BA.ObjectToString(_row.Get((int) (1)))).trim();
 //BA.debugLineNum = 1184;BA.debugLine="Dim cliente As String = (\"\" & row.Get(2)).Trim";
_cliente = (""+BA.ObjectToString(_row.Get((int) (2)))).trim();
 //BA.debugLineNum = 1185;BA.debugLine="Dim situacao As String = (\"\" & row.Get(3)).Trim";
_situacao = (""+BA.ObjectToString(_row.Get((int) (3)))).trim();
 //BA.debugLineNum = 1186;BA.debugLine="Dim aprov As String = (\"\" & row.Get(4)).Trim";
_aprov = (""+BA.ObjectToString(_row.Get((int) (4)))).trim();
 //BA.debugLineNum = 1187;BA.debugLine="Dim isAprov As Boolean = (aprov = \"1\" Or aprov.T";
_isaprov = ((_aprov).equals("1") || (_aprov.toLowerCase()).equals("true"));
 //BA.debugLineNum = 1188;BA.debugLine="Dim rowH As Int = 180dip";
_rowh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (180));
 //BA.debugLineNum = 1189;BA.debugLine="clvAprov.Add(CreateAprovRow(cod, pedorig, client";
parent.mostCurrent._clvaprov._add /*String*/ (_createaprovrow(_cod,_pedorig,_cliente,_situacao,_isaprov,parent.mostCurrent._clvaprov._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),_rowh),_rowh,(Object)(_pedorig));
 if (true) break;
if (true) break;

case 44:
//C
this.state = -1;
;
 //BA.debugLineNum = 1191;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 1192;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loadaprovadores() throws Exception{
ResumableSub_LoadAprovadores rsub = new ResumableSub_LoadAprovadores(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoadAprovadores extends BA.ResumableSub {
public ResumableSub_LoadAprovadores(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _col = "";
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
int _i = 0;
anywheresoftware.b4a.objects.collections.List _row = null;
long _cod = 0L;
String _nome = "";
int _h = 0;
int step13;
int limit13;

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
 //BA.debugLineNum = 541;BA.debugLine="If clvAprovadores.IsInitialized = False Then Retu";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.mostCurrent._clvaprovadores.IsInitialized /*boolean*/ ()==anywheresoftware.b4a.keywords.Common.False) { 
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
 //BA.debugLineNum = 542;BA.debugLine="clvAprovadores.Clear";
parent.mostCurrent._clvaprovadores._clear /*String*/ ();
 //BA.debugLineNum = 543;BA.debugLine="Wait For (ResolveAprovNomeCol) Complete (col As S";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _resolveaprovnomecol());
this.state = 39;
return;
case 39:
//C
this.state = 7;
_col = (String) result[0];
;
 //BA.debugLineNum = 544;BA.debugLine="If col = \"\" Then col = \"NOMEUSU\"";
if (true) break;

case 7:
//if
this.state = 12;
if ((_col).equals("")) { 
this.state = 9;
;}if (true) break;

case 9:
//C
this.state = 12;
_col = "NOMEUSU";
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 545;BA.debugLine="Dim vSql As String = \"SELECT COD, \" & col & \" FRO";
_vsql = "SELECT COD, "+_col+" FROM AD_CONFLISTAPROVWMS WITH (NOLOCK) ORDER BY "+_col;
 //BA.debugLineNum = 546;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 40;
return;
case 40:
//C
this.state = 13;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 547;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
 //BA.debugLineNum = 548;BA.debugLine="Msgbox(\"Erro ao carregar aprovadores: \" & r.GetD";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao carregar aprovadores: "+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")))),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 549;BA.debugLine="Return False";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.False));return;};
 if (true) break;

case 16:
//C
this.state = 17;
;
 //BA.debugLineNum = 551;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 552;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 22:
//C
this.state = 23;
;
 //BA.debugLineNum = 553;BA.debugLine="For i = 0 To rows.Size - 1";
if (true) break;

case 23:
//for
this.state = 38;
step13 = 1;
limit13 = (int) (_rows.getSize()-1);
_i = (int) (0) ;
this.state = 41;
if (true) break;

case 41:
//C
this.state = 38;
if ((step13 > 0 && _i <= limit13) || (step13 < 0 && _i >= limit13)) this.state = 25;
if (true) break;

case 42:
//C
this.state = 41;
_i = ((int)(0 + _i + step13)) ;
if (true) break;

case 25:
//C
this.state = 26;
 //BA.debugLineNum = 554;BA.debugLine="Dim row As List = rows.Get(i)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get(_i)));
 //BA.debugLineNum = 555;BA.debugLine="If row.IsInitialized = False Or row.Size < 2 The";
if (true) break;

case 26:
//if
this.state = 31;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()<2) { 
this.state = 28;
;}if (true) break;

case 28:
//C
this.state = 31;
this.state = 42;
if (true) break;;
if (true) break;

case 31:
//C
this.state = 32;
;
 //BA.debugLineNum = 556;BA.debugLine="Dim cod As Long = 0";
_cod = (long) (0);
 //BA.debugLineNum = 557;BA.debugLine="Try";
if (true) break;

case 32:
//try
this.state = 37;
this.catchState = 36;
this.state = 34;
if (true) break;

case 34:
//C
this.state = 37;
this.catchState = 36;
 //BA.debugLineNum = 558;BA.debugLine="cod = row.Get(0)";
_cod = BA.ObjectToLongNumber(_row.Get((int) (0)));
 if (true) break;

case 36:
//C
this.state = 37;
this.catchState = 0;
 //BA.debugLineNum = 560;BA.debugLine="cod = 0";
_cod = (long) (0);
 if (true) break;
if (true) break;

case 37:
//C
this.state = 42;
this.catchState = 0;
;
 //BA.debugLineNum = 562;BA.debugLine="Dim nome As String = (\"\" & row.Get(1)).Trim";
_nome = (""+BA.ObjectToString(_row.Get((int) (1)))).trim();
 //BA.debugLineNum = 563;BA.debugLine="Dim h As Int = 54dip";
_h = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (54));
 //BA.debugLineNum = 564;BA.debugLine="clvAprovadores.Add(CreateAprovadorRow(cod, nome,";
parent.mostCurrent._clvaprovadores._add /*String*/ (_createaprovadorrow(_cod,_nome,parent.mostCurrent._clvaprovadores._asview /*anywheresoftware.b4a.objects.ConcreteViewWrapper*/ ().getWidth(),_h),_h,(Object)(_cod));
 if (true) break;
if (true) break;

case 38:
//C
this.state = -1;
;
 //BA.debugLineNum = 566;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 567;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _loadperiodconfig() throws Exception{
ResumableSub_LoadPeriodConfig rsub = new ResumableSub_LoadPeriodConfig(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_LoadPeriodConfig extends BA.ResumableSub {
public ResumableSub_LoadPeriodConfig(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _row = null;
String _dtini = "";
String _dtfim = "";
String _ativoraw = "";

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
 //BA.debugLineNum = 870;BA.debugLine="edtDtIni.Text = \"\"";
parent.mostCurrent._edtdtini.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 871;BA.debugLine="edtDtFim.Text = \"\"";
parent.mostCurrent._edtdtfim.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 872;BA.debugLine="chkAtivo.Checked = False";
parent.mostCurrent._chkativo.setChecked(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 873;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 COD, ID, DTINI";
_vsql = "SELECT TOP 1 COD, ID, DTINICICO, DTFIM, ATIVO FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1";
 //BA.debugLineNum = 874;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 19;
return;
case 19:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 875;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
 //BA.debugLineNum = 876;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 877;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 878;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 879;BA.debugLine="If row.IsInitialized = False Or row.Size < 5 Then";
if (true) break;

case 13:
//if
this.state = 18;
if (_row.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _row.getSize()<5) { 
this.state = 15;
;}if (true) break;

case 15:
//C
this.state = 18;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
if (true) break;

case 18:
//C
this.state = -1;
;
 //BA.debugLineNum = 880;BA.debugLine="Dim dtIni As String = \"\" & row.Get(2)";
_dtini = ""+BA.ObjectToString(_row.Get((int) (2)));
 //BA.debugLineNum = 881;BA.debugLine="Dim dtFim As String = \"\" & row.Get(3)";
_dtfim = ""+BA.ObjectToString(_row.Get((int) (3)));
 //BA.debugLineNum = 882;BA.debugLine="Dim ativoRaw As String = \"\" & row.Get(4)";
_ativoraw = ""+BA.ObjectToString(_row.Get((int) (4)));
 //BA.debugLineNum = 883;BA.debugLine="edtDtIni.Text = dtIni";
parent.mostCurrent._edtdtini.setText(BA.ObjectToCharSequence(_dtini));
 //BA.debugLineNum = 884;BA.debugLine="edtDtFim.Text = dtFim";
parent.mostCurrent._edtdtfim.setText(BA.ObjectToCharSequence(_dtfim));
 //BA.debugLineNum = 885;BA.debugLine="chkAtivo.Checked = (ativoRaw = \"1\" Or ativoRaw.To";
parent.mostCurrent._chkativo.setChecked(((_ativoraw).equals("1") || (_ativoraw.toLowerCase()).equals("true") || (_ativoraw).equals("S")));
 //BA.debugLineNum = 886;BA.debugLine="Return True";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(anywheresoftware.b4a.keywords.Common.True));return;};
 //BA.debugLineNum = 887;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.objects.collections.List  _objtolist(Object _o) throws Exception{
anywheresoftware.b4a.objects.collections.List _out = null;
anywheresoftware.b4a.objects.collections.List _lw = null;
 //BA.debugLineNum = 1061;BA.debugLine="Private Sub ObjToList(o As Object) As List";
 //BA.debugLineNum = 1062;BA.debugLine="Dim out As List";
_out = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1063;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 1064;BA.debugLine="If o = Null Then Return out";
if (_o== null) { 
if (true) return _out;};
 //BA.debugLineNum = 1065;BA.debugLine="Try";
try { //BA.debugLineNum = 1066;BA.debugLine="Dim lw As List = o";
_lw = new anywheresoftware.b4a.objects.collections.List();
_lw = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o));
 //BA.debugLineNum = 1067;BA.debugLine="If lw.IsInitialized Then Return lw";
if (_lw.IsInitialized()) { 
if (true) return _lw;};
 } 
       catch (Exception e8) {
			processBA.setLastException(e8); };
 //BA.debugLineNum = 1070;BA.debugLine="Try";
try { //BA.debugLineNum = 1071;BA.debugLine="out.Initialize2(o)";
_out.Initialize2((anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o)));
 } 
       catch (Exception e12) {
			processBA.setLastException(e12); };
 //BA.debugLineNum = 1074;BA.debugLine="Return out";
if (true) return _out;
 //BA.debugLineNum = 1075;BA.debugLine="End Sub";
return null;
}
public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 6;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 10;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _removeadconflistaaprovwms(long _cod) throws Exception{
ResumableSub_RemoveAdConfListaAprovWms rsub = new ResumableSub_RemoveAdConfListaAprovWms(null,_cod);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_RemoveAdConfListaAprovWms extends BA.ResumableSub {
public ResumableSub_RemoveAdConfListaAprovWms(b4a.Wms.modmenu parent,long _cod) {
this.parent = parent;
this._cod = _cod;
}
b4a.Wms.modmenu parent;
long _cod;
anywheresoftware.b4a.objects.collections.Map _out = null;
String _str = "";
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
 //BA.debugLineNum = 675;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 676;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 677;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 678;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 679;BA.debugLine="If cod <= 0 Then";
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
 //BA.debugLineNum = 680;BA.debugLine="out.Put(\"MSG\", \"Chave inválida.\")";
_out.Put((Object)("MSG"),(Object)("Chave inválida."));
 //BA.debugLineNum = 681;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 4:
//C
this.state = 5;
;
 //BA.debugLineNum = 684;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 685;BA.debugLine="Str = \"<serviceRequest serviceName=\" & Chr(34) &";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.removeRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 686;BA.debugLine="Str = Str & \"<requestBody>\" & Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 687;BA.debugLine="Str = Str & \"	<entity rootEntity=\" & Chr(34) & \"A";
_str = _str+"	<entity rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"AD_CONFLISTAPROVWMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow())+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 688;BA.debugLine="Str = Str & \"		<id>\" & Chr(13)";
_str = _str+"		<id>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 689;BA.debugLine="Str = Str & \"			<COD>\" & cod & \"</COD>\" & Chr(13)";
_str = _str+"			<COD>"+BA.NumberToString(_cod)+"</COD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 690;BA.debugLine="Str = Str & \"		</id>\" & Chr(13)";
_str = _str+"		</id>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 691;BA.debugLine="Str = Str & \"	</entity>\" & Chr(13)";
_str = _str+"	</entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 692;BA.debugLine="Str = Str & \"</requestBody>\" & Chr(13)";
_str = _str+"</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 693;BA.debugLine="Str = Str & \"</serviceRequest>\" & Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 695;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 696;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.removeRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 697;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 698;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_CONFLISTAPROVWMS";
 //BA.debugLineNum = 700;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 701;BA.debugLine="jEnv.Initialize(\"\", Me)";
_jenv._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 702;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 37;
return;
case 37:
//C
this.state = 5;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 703;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 704;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 705;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 8:
//C
this.state = 9;
;
 //BA.debugLineNum = 707;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 708;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 709;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 711;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 38;
return;
case 38:
//C
this.state = 9;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 712;BA.debugLine="If jEnv.Success = False Then";
if (true) break;

case 9:
//if
this.state = 12;
if (_jenv._success /*boolean*/ ==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 11;
}if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 713;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & jEnv.ErrorM";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_jenv._errormessage /*String*/ ));
 //BA.debugLineNum = 714;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 715;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 717;BA.debugLine="Try";

case 12:
//try
this.state = 36;
this.catchState = 35;
this.state = 14;
if (true) break;

case 14:
//C
this.state = 15;
this.catchState = 35;
 //BA.debugLineNum = 718;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 719;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 720;BA.debugLine="Dim root As Map = xml.Parse(jEnv.GetString)";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 721;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 722;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 723;BA.debugLine="Dim stat As String = \"\" & atri.Get(\"status\")";
_stat = ""+BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 724;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 15:
//if
this.state = 18;
if ((_stat).equals("1")) { 
this.state = 17;
}if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 725;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 726;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 727;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 729;BA.debugLine="Dim msgObj As Object = resp.Get(\"statusMessage\")";
_msgobj = _resp.Get((Object)("statusMessage"));
 //BA.debugLineNum = 730;BA.debugLine="Dim msg As String = \"\" & msgObj";
_msg = ""+BA.ObjectToString(_msgobj);
 //BA.debugLineNum = 731;BA.debugLine="If msg.Length > 0 Then";
if (true) break;

case 19:
//if
this.state = 28;
if (_msg.length()>0) { 
this.state = 21;
}if (true) break;

case 21:
//C
this.state = 22;
 //BA.debugLineNum = 732;BA.debugLine="Try";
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
 //BA.debugLineNum = 733;BA.debugLine="msg = Fun.decodeBase64(msg)";
_msg = parent.mostCurrent._fun._decodebase64 /*String*/ (_msg);
 if (true) break;

case 26:
//C
this.state = 27;
this.catchState = 35;
 if (true) break;
if (true) break;

case 27:
//C
this.state = 28;
this.catchState = 35;
;
 if (true) break;
;
 //BA.debugLineNum = 737;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha no remo";

case 28:
//if
this.state = 33;
if (_msg.trim().length()==0) { 
this.state = 30;
;}if (true) break;

case 30:
//C
this.state = 33;
_msg = "Falha no removeRecord.";
if (true) break;

case 33:
//C
this.state = 36;
;
 //BA.debugLineNum = 738;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 739;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 740;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 35:
//C
this.state = 36;
this.catchState = 0;
 //BA.debugLineNum = 742;BA.debugLine="out.Put(\"MSG\", \"Erro ao interpretar resposta.\")";
_out.Put((Object)("MSG"),(Object)("Erro ao interpretar resposta."));
 //BA.debugLineNum = 743;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 744;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 36:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 746;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveaprovnomecol() throws Exception{
ResumableSub_ResolveAprovNomeCol rsub = new ResumableSub_ResolveAprovNomeCol(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveAprovNomeCol extends BA.ResumableSub {
public ResumableSub_ResolveAprovNomeCol(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
String _msg = "";
String _u = "";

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
 //BA.debugLineNum = 519;BA.debugLine="If aprovNomeCol <> \"\" Then Return aprovNomeCol";
if (true) break;

case 1:
//if
this.state = 6;
if ((parent.mostCurrent._aprovnomecol).equals("") == false) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._aprovnomecol));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 520;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 NOMEUSU FROM A";
_vsql = "SELECT TOP 1 NOMEUSU FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)";
 //BA.debugLineNum = 521;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 19;
return;
case 19:
//C
this.state = 7;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 522;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 7:
//if
this.state = 10;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 523;BA.debugLine="aprovNomeCol = \"NOMEUSU\"";
parent.mostCurrent._aprovnomecol = "NOMEUSU";
 //BA.debugLineNum = 524;BA.debugLine="Return aprovNomeCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._aprovnomecol));return;};
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 526;BA.debugLine="Dim msg As String = \"\" & r.GetDefault(\"MSG\", \"\")";
_msg = ""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")));
 //BA.debugLineNum = 527;BA.debugLine="Dim u As String = msg.ToUpperCase";
_u = _msg.toUpperCase();
 //BA.debugLineNum = 528;BA.debugLine="If u.Contains(\"NOMEUSU\") And (u.Contains(\"INVALID";
if (true) break;

case 11:
//if
this.state = 18;
if (_u.contains("NOMEUSU") && (_u.contains("INVALID") || _u.contains("NOME DE COLUNA") || _u.contains("COLUMN"))) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 529;BA.debugLine="vSql = \"SELECT TOP 1 NOMEUSUS FROM AD_CONFLISTAP";
_vsql = "SELECT TOP 1 NOMEUSUS FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)";
 //BA.debugLineNum = 530;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 20;
return;
case 20:
//C
this.state = 14;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 531;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 14:
//if
this.state = 17;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 16;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 532;BA.debugLine="aprovNomeCol = \"NOMEUSUS\"";
parent.mostCurrent._aprovnomecol = "NOMEUSUS";
 //BA.debugLineNum = 533;BA.debugLine="Return aprovNomeCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._aprovnomecol));return;};
 if (true) break;

case 17:
//C
this.state = 18;
;
 if (true) break;

case 18:
//C
this.state = -1;
;
 //BA.debugLineNum = 536;BA.debugLine="aprovNomeCol = \"NOMEUSU\"";
parent.mostCurrent._aprovnomecol = "NOMEUSU";
 //BA.debugLineNum = 537;BA.debugLine="Return aprovNomeCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._aprovnomecol));return;};
 //BA.debugLineNum = 538;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveconfcodbyped(String _pedcol,String _pedorig) throws Exception{
ResumableSub_ResolveConfCodByPed rsub = new ResumableSub_ResolveConfCodByPed(null,_pedcol,_pedorig);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveConfCodByPed extends BA.ResumableSub {
public ResumableSub_ResolveConfCodByPed(b4a.Wms.modmenu parent,String _pedcol,String _pedorig) {
this.parent = parent;
this._pedcol = _pedcol;
this._pedorig = _pedorig;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 934;BA.debugLine="Dim z0 As Long = 0";
_z0 = (long) (0);
 //BA.debugLineNum = 935;BA.debugLine="Dim ped As String = (\"\" & pedorig).Trim";
_ped = (""+_pedorig).trim();
 //BA.debugLineNum = 936;BA.debugLine="If ped = \"\" Then Return z0";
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
 //BA.debugLineNum = 937;BA.debugLine="Dim pedEsc As String = ped.Replace(\"'\", \"''\")";
_pedesc = _ped.replace("'","''");
 //BA.debugLineNum = 938;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 COD FROM AD_CO";
_vsql = "SELECT TOP 1 COD FROM AD_CONFWMS WITH (NOLOCK) WHERE LTRIM(RTRIM("+_pedcol+")) = '"+_pedesc+"'";
 //BA.debugLineNum = 939;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 31;
return;
case 31:
//C
this.state = 7;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 940;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
 //BA.debugLineNum = 941;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 942;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
 //BA.debugLineNum = 943;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 944;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
 //BA.debugLineNum = 945;BA.debugLine="Try";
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
 //BA.debugLineNum = 946;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 947;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 948;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 29:
//C
this.state = 30;
this.catchState = 0;
 //BA.debugLineNum = 950;BA.debugLine="Return z0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
 if (true) break;
if (true) break;

case 30:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 952;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveconfkeycol() throws Exception{
ResumableSub_ResolveConfKeyCol rsub = new ResumableSub_ResolveConfKeyCol(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveConfKeyCol extends BA.ResumableSub {
public ResumableSub_ResolveConfKeyCol(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
String _vsql = "";
anywheresoftware.b4a.objects.collections.Map _r = null;
String _msg = "";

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
 //BA.debugLineNum = 1336;BA.debugLine="If confKeyCol <> \"\" Then Return confKeyCol";
if (true) break;

case 1:
//if
this.state = 6;
if ((parent.mostCurrent._confkeycol).equals("") == false) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._confkeycol));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1337;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 PEDIORIG FROM";
_vsql = "SELECT TOP 1 PEDIORIG FROM AD_CONFWMS WITH (NOLOCK)";
 //BA.debugLineNum = 1338;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 19;
return;
case 19:
//C
this.state = 7;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1339;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 7:
//if
this.state = 10;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 1340;BA.debugLine="confKeyCol = \"PEDIORIG\"";
parent.mostCurrent._confkeycol = "PEDIORIG";
 //BA.debugLineNum = 1341;BA.debugLine="Return confKeyCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._confkeycol));return;};
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 1343;BA.debugLine="Dim msg As String = \"\" & r.GetDefault(\"MSG\", \"\")";
_msg = ""+BA.ObjectToString(_r.GetDefault((Object)("MSG"),(Object)("")));
 //BA.debugLineNum = 1344;BA.debugLine="If msg.ToUpperCase.Contains(\"PEDIORIG\") And (msg.";
if (true) break;

case 11:
//if
this.state = 18;
if (_msg.toUpperCase().contains("PEDIORIG") && (_msg.toUpperCase().contains("INVALID") || _msg.toUpperCase().contains("NOME DE COLUNA"))) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 1345;BA.debugLine="vSql = \"SELECT TOP 1 PEDORIG FROM AD_CONFWMS WIT";
_vsql = "SELECT TOP 1 PEDORIG FROM AD_CONFWMS WITH (NOLOCK)";
 //BA.debugLineNum = 1346;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 20;
return;
case 20:
//C
this.state = 14;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 1347;BA.debugLine="If r.IsInitialized And r.GetDefault(\"OK\", False)";
if (true) break;

case 14:
//if
this.state = 17;
if (_r.IsInitialized() && BA.ObjectToBoolean(_r.GetDefault((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False)))) { 
this.state = 16;
}if (true) break;

case 16:
//C
this.state = 17;
 //BA.debugLineNum = 1348;BA.debugLine="confKeyCol = \"PEDORIG\"";
parent.mostCurrent._confkeycol = "PEDORIG";
 //BA.debugLineNum = 1349;BA.debugLine="Return confKeyCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._confkeycol));return;};
 if (true) break;

case 17:
//C
this.state = 18;
;
 if (true) break;

case 18:
//C
this.state = -1;
;
 //BA.debugLineNum = 1352;BA.debugLine="confKeyCol = \"PEDIORIG\"";
parent.mostCurrent._confkeycol = "PEDIORIG";
 //BA.debugLineNum = 1353;BA.debugLine="Return confKeyCol";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(parent.mostCurrent._confkeycol));return;};
 //BA.debugLineNum = 1354;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolvenextaprovlistacod() throws Exception{
ResumableSub_ResolveNextAprovListaCod rsub = new ResumableSub_ResolveNextAprovListaCod(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveNextAprovListaCod extends BA.ResumableSub {
public ResumableSub_ResolveNextAprovListaCod(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 570;BA.debugLine="Dim vSql As String = \"SELECT ISNULL(MAX(COD),0) +";
_vsql = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)";
 //BA.debugLineNum = 571;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 572;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 573;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 574;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 575;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 576;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 577;BA.debugLine="Try";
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
 //BA.debugLineNum = 578;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 579;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 580;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 582;BA.debugLine="Return 0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 584;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolvenextconfcod() throws Exception{
ResumableSub_ResolveNextConfCod rsub = new ResumableSub_ResolveNextConfCod(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveNextConfCod extends BA.ResumableSub {
public ResumableSub_ResolveNextConfCod(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 955;BA.debugLine="Dim z0 As Long = 0";
_z0 = (long) (0);
 //BA.debugLineNum = 956;BA.debugLine="Dim vSql As String = \"SELECT ISNULL(MAX(COD),0) +";
_vsql = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFWMS WITH (NOLOCK)";
 //BA.debugLineNum = 957;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 958;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
 //BA.debugLineNum = 959;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 960;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
 //BA.debugLineNum = 961;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 962;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
 //BA.debugLineNum = 963;BA.debugLine="Try";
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
 //BA.debugLineNum = 964;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 965;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 966;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 968;BA.debugLine="Return z0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_z0));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 970;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolvenextperiodcod() throws Exception{
ResumableSub_ResolveNextPeriodCod rsub = new ResumableSub_ResolveNextPeriodCod(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolveNextPeriodCod extends BA.ResumableSub {
public ResumableSub_ResolveNextPeriodCod(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 766;BA.debugLine="Dim vSql As String = \"SELECT ISNULL(MAX(COD),0) +";
_vsql = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFPERWMS WITH (NOLOCK)";
 //BA.debugLineNum = 767;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 768;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 769;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 770;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 771;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 772;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 773;BA.debugLine="Try";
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
 //BA.debugLineNum = 774;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 775;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 776;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 778;BA.debugLine="Return 0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 780;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _resolveperiodcod() throws Exception{
ResumableSub_ResolvePeriodCod rsub = new ResumableSub_ResolvePeriodCod(null);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ResolvePeriodCod extends BA.ResumableSub {
public ResumableSub_ResolvePeriodCod(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 749;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 COD FROM AD_CO";
_vsql = "SELECT TOP 1 COD FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1";
 //BA.debugLineNum = 750;BA.debugLine="Wait For (ExecuteRowsWithStatus(vSql)) Complete (";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerowswithstatus(_vsql));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_r = (anywheresoftware.b4a.objects.collections.Map) result[0];
;
 //BA.debugLineNum = 751;BA.debugLine="If r.IsInitialized = False Or r.GetDefault(\"OK\",";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 752;BA.debugLine="Dim rows As List = ObjToList(r.Get(\"ROWS\"))";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_r.Get((Object)("ROWS")));
 //BA.debugLineNum = 753;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 12:
//C
this.state = 13;
;
 //BA.debugLineNum = 754;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 755;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
if (true) break;

case 18:
//C
this.state = 19;
;
 //BA.debugLineNum = 756;BA.debugLine="Try";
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
 //BA.debugLineNum = 757;BA.debugLine="Dim v As Long";
_v = 0L;
 //BA.debugLineNum = 758;BA.debugLine="v = row.Get(0)";
_v = BA.ObjectToLongNumber(_row.Get((int) (0)));
 //BA.debugLineNum = 759;BA.debugLine="Return v";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_v));return;};
 if (true) break;

case 23:
//C
this.state = 24;
this.catchState = 0;
 //BA.debugLineNum = 761;BA.debugLine="Return 0";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(0));return;};
 if (true) break;
if (true) break;

case 24:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 763;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _saveadconflistaaprovwms(long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) throws Exception{
ResumableSub_SaveAdConfListaAprovWms rsub = new ResumableSub_SaveAdConfListaAprovWms(null,_cod,_localfields);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_SaveAdConfListaAprovWms extends BA.ResumableSub {
public ResumableSub_SaveAdConfListaAprovWms(b4a.Wms.modmenu parent,long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) {
this.parent = parent;
this._cod = _cod;
this._localfields = _localfields;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 587;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 588;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 589;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 590;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 591;BA.debugLine="If cod <= 0 Then";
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
 //BA.debugLineNum = 592;BA.debugLine="out.Put(\"MSG\", \"Chave inválida.\")";
_out.Put((Object)("MSG"),(Object)("Chave inválida."));
 //BA.debugLineNum = 593;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 595;BA.debugLine="If localFields.IsInitialized = False Or localFiel";

case 4:
//if
this.state = 7;
if (_localfields.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _localfields.getSize()==0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 596;BA.debugLine="out.Put(\"MSG\", \"Sem campos para salvar.\")";
_out.Put((Object)("MSG"),(Object)("Sem campos para salvar."));
 //BA.debugLineNum = 597;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 600;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 601;BA.debugLine="Str = \"<serviceRequest serviceName=\" & Chr(34) &";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 602;BA.debugLine="Str = Str & \"<requestBody>\" & Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 603;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\" & Chr(34) & \"";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"AD_CONFLISTAPROVWMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow())+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 604;BA.debugLine="Str = Str & \"		<entity path=\" & Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 605;BA.debugLine="Str = Str & \"		<dataRow>\" & Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 606;BA.debugLine="Str = Str & \"			<localFields>\" & Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 607;BA.debugLine="For Each k As String In localFields.Keys";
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
 //BA.debugLineNum = 608;BA.debugLine="Dim vv As String = \"\" & localFields.Get(k)";
_vv = ""+BA.ObjectToString(_localfields.Get((Object)(_k)));
 //BA.debugLineNum = 609;BA.debugLine="Str = Str & \"				<\" & k & \">\" & XmlEscape(vv) &";
_str = _str+"				<"+_k+">"+_xmlescape(_vv)+"</"+_k+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 11:
//C
this.state = 12;
;
 //BA.debugLineNum = 611;BA.debugLine="Str = Str & \"			</localFields>\" & Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 612;BA.debugLine="Str = Str & \"			<key>\" & Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 613;BA.debugLine="Str = Str & \"				<COD>\" & cod & \"</COD>\" & Chr(13";
_str = _str+"				<COD>"+BA.NumberToString(_cod)+"</COD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 614;BA.debugLine="Str = Str & \"			</key>\" & Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 615;BA.debugLine="Str = Str & \"		</dataRow>\" & Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 616;BA.debugLine="Str = Str & \"		</dataSet>\" & Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 617;BA.debugLine="Str = Str & \"	<clientEventList/>\" & Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 618;BA.debugLine="Str = Str & \"</requestBody>\" & Chr(13)";
_str = _str+"</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 619;BA.debugLine="Str = Str & \"</serviceRequest>\" & Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 621;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 622;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 623;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 624;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_CONFLISTAPROVWMS";
 //BA.debugLineNum = 626;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 627;BA.debugLine="jEnv.Initialize(\"\", Me)";
_jenv._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 628;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 46;
return;
case 46:
//C
this.state = 12;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 629;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 630;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 631;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 633;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 634;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 635;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 637;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 47;
return;
case 47:
//C
this.state = 16;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 638;BA.debugLine="If jEnv.Success = False Then";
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
 //BA.debugLineNum = 639;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & jEnv.ErrorM";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_jenv._errormessage /*String*/ ));
 //BA.debugLineNum = 640;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 641;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 643;BA.debugLine="Try";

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
 //BA.debugLineNum = 644;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 645;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 646;BA.debugLine="Dim root As Map = xml.Parse(jEnv.GetString)";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 647;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 648;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 649;BA.debugLine="Dim stat As String = \"\" & atri.Get(\"status\")";
_stat = ""+BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 650;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 651;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 652;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 653;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 655;BA.debugLine="Dim msgObj As Object = resp.Get(\"statusMessage\")";
_msgobj = _resp.Get((Object)("statusMessage"));
 //BA.debugLineNum = 656;BA.debugLine="Dim msg As String = \"\" & msgObj";
_msg = ""+BA.ObjectToString(_msgobj);
 //BA.debugLineNum = 657;BA.debugLine="If msg.Length > 0 Then";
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
 //BA.debugLineNum = 658;BA.debugLine="Try";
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
 //BA.debugLineNum = 659;BA.debugLine="msg = Fun.decodeBase64(msg)";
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
 //BA.debugLineNum = 663;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha no save";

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
 //BA.debugLineNum = 664;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 665;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 666;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 668;BA.debugLine="out.Put(\"MSG\", \"Erro ao interpretar resposta.\")";
_out.Put((Object)("MSG"),(Object)("Erro ao interpretar resposta."));
 //BA.debugLineNum = 669;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 670;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 43:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 672;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _saveadconfperwms(long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) throws Exception{
ResumableSub_SaveAdConfPerWms rsub = new ResumableSub_SaveAdConfPerWms(null,_cod,_localfields);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_SaveAdConfPerWms extends BA.ResumableSub {
public ResumableSub_SaveAdConfPerWms(b4a.Wms.modmenu parent,long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) {
this.parent = parent;
this._cod = _cod;
this._localfields = _localfields;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 783;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 784;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 785;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 786;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 787;BA.debugLine="If cod <= 0 Then";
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
 //BA.debugLineNum = 788;BA.debugLine="out.Put(\"MSG\", \"Chave inválida.\")";
_out.Put((Object)("MSG"),(Object)("Chave inválida."));
 //BA.debugLineNum = 789;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 791;BA.debugLine="If localFields.IsInitialized = False Or localFiel";

case 4:
//if
this.state = 7;
if (_localfields.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _localfields.getSize()==0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 792;BA.debugLine="out.Put(\"MSG\", \"Sem campos para salvar.\")";
_out.Put((Object)("MSG"),(Object)("Sem campos para salvar."));
 //BA.debugLineNum = 793;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 795;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 796;BA.debugLine="Str = \"<serviceRequest serviceName=\" & Chr(34) &";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 797;BA.debugLine="Str = Str & \"<requestBody>\" & Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 798;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\" & Chr(34) & \"";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"AD_CONFPERWMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow())+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 799;BA.debugLine="Str = Str & \"		<entity path=\" & Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 800;BA.debugLine="Str = Str & \"		<dataRow>\" & Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 801;BA.debugLine="Str = Str & \"			<localFields>\" & Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 802;BA.debugLine="For Each k As String In localFields.Keys";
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
 //BA.debugLineNum = 803;BA.debugLine="Dim vv As String = \"\" & localFields.Get(k)";
_vv = ""+BA.ObjectToString(_localfields.Get((Object)(_k)));
 //BA.debugLineNum = 804;BA.debugLine="Str = Str & \"				<\" & k & \">\" & XmlEscape(vv) &";
_str = _str+"				<"+_k+">"+_xmlescape(_vv)+"</"+_k+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 11:
//C
this.state = 12;
;
 //BA.debugLineNum = 806;BA.debugLine="Str = Str & \"			</localFields>\" & Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 807;BA.debugLine="Str = Str & \"			<key>\" & Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 808;BA.debugLine="Str = Str & \"				<COD>\" & cod & \"</COD>\" & Chr(13";
_str = _str+"				<COD>"+BA.NumberToString(_cod)+"</COD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 809;BA.debugLine="Str = Str & \"			</key>\" & Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 810;BA.debugLine="Str = Str & \"		</dataRow>\" & Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 811;BA.debugLine="Str = Str & \"		</dataSet>\" & Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 812;BA.debugLine="Str = Str & \"	<clientEventList/>\" & Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 813;BA.debugLine="Str = Str & \"</requestBody>\" & Chr(13)";
_str = _str+"</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 814;BA.debugLine="Str = Str & \"</serviceRequest>\" & Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 816;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 817;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 818;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 819;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_CONFPERWMS";
 //BA.debugLineNum = 821;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 822;BA.debugLine="jEnv.Initialize(\"\", Me)";
_jenv._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 823;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 46;
return;
case 46:
//C
this.state = 12;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 824;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 825;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 826;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 828;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 829;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 830;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 832;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 47;
return;
case 47:
//C
this.state = 16;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 833;BA.debugLine="If jEnv.Success = False Then";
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
 //BA.debugLineNum = 834;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & jEnv.ErrorM";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_jenv._errormessage /*String*/ ));
 //BA.debugLineNum = 835;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 836;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 838;BA.debugLine="Try";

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
 //BA.debugLineNum = 839;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 840;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 841;BA.debugLine="Dim root As Map = xml.Parse(jEnv.GetString)";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 842;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 843;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 844;BA.debugLine="Dim stat As String = \"\" & atri.Get(\"status\")";
_stat = ""+BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 845;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 846;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 847;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 848;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 850;BA.debugLine="Dim msgObj As Object = resp.Get(\"statusMessage\")";
_msgobj = _resp.Get((Object)("statusMessage"));
 //BA.debugLineNum = 851;BA.debugLine="Dim msg As String = \"\" & msgObj";
_msg = ""+BA.ObjectToString(_msgobj);
 //BA.debugLineNum = 852;BA.debugLine="If msg.Length > 0 Then";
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
 //BA.debugLineNum = 853;BA.debugLine="Try";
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
 //BA.debugLineNum = 854;BA.debugLine="msg = Fun.decodeBase64(msg)";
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
 //BA.debugLineNum = 858;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha no save";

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
 //BA.debugLineNum = 859;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 860;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 861;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 863;BA.debugLine="out.Put(\"MSG\", \"Erro ao interpretar resposta.\")";
_out.Put((Object)("MSG"),(Object)("Erro ao interpretar resposta."));
 //BA.debugLineNum = 864;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 865;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 43:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 867;BA.debugLine="End Sub";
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
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _saveadconfwms(long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) throws Exception{
ResumableSub_SaveAdConfWms rsub = new ResumableSub_SaveAdConfWms(null,_cod,_localfields);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_SaveAdConfWms extends BA.ResumableSub {
public ResumableSub_SaveAdConfWms(b4a.Wms.modmenu parent,long _cod,anywheresoftware.b4a.objects.collections.Map _localfields) {
this.parent = parent;
this._cod = _cod;
this._localfields = _localfields;
}
b4a.Wms.modmenu parent;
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
 //BA.debugLineNum = 973;BA.debugLine="Dim out As Map";
_out = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 974;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 975;BA.debugLine="out.Put(\"OK\", False)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.False));
 //BA.debugLineNum = 976;BA.debugLine="out.Put(\"MSG\", \"\")";
_out.Put((Object)("MSG"),(Object)(""));
 //BA.debugLineNum = 978;BA.debugLine="If cod <= 0 Then";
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
 //BA.debugLineNum = 979;BA.debugLine="out.Put(\"MSG\", \"Chave inválida.\")";
_out.Put((Object)("MSG"),(Object)("Chave inválida."));
 //BA.debugLineNum = 980;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 982;BA.debugLine="If localFields.IsInitialized = False Or localFiel";

case 4:
//if
this.state = 7;
if (_localfields.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _localfields.getSize()==0) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 983;BA.debugLine="out.Put(\"MSG\", \"Sem campos para salvar.\")";
_out.Put((Object)("MSG"),(Object)("Sem campos para salvar."));
 //BA.debugLineNum = 984;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 7:
//C
this.state = 8;
;
 //BA.debugLineNum = 987;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 988;BA.debugLine="Str = \"<serviceRequest serviceName=\" & Chr(34) &";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"CRUDServiceProvider.saveRecord"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 989;BA.debugLine="Str = Str & \"<requestBody>\" & Chr(13)";
_str = _str+"<requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 990;BA.debugLine="Str = Str & \"	<dataSet rootEntity=\" & Chr(34) & \"";
_str = _str+"	<dataSet rootEntity="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"AD_CONFWMS"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" includePresentationFields="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"S"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+" datasetid="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.NumberToString(anywheresoftware.b4a.keywords.Common.DateTime.getNow())+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 991;BA.debugLine="Str = Str & \"		<entity path=\" & Chr(34) & Chr(34)";
_str = _str+"		<entity path="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"><fieldset list="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"*"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"/></entity>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 992;BA.debugLine="Str = Str & \"		<dataRow>\" & Chr(13)";
_str = _str+"		<dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 993;BA.debugLine="Str = Str & \"			<localFields>\" & Chr(13)";
_str = _str+"			<localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 994;BA.debugLine="For Each k As String In localFields.Keys";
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
 //BA.debugLineNum = 995;BA.debugLine="Dim vv As String = \"\" & localFields.Get(k)";
_vv = ""+BA.ObjectToString(_localfields.Get((Object)(_k)));
 //BA.debugLineNum = 996;BA.debugLine="Str = Str & \"				<\" & k & \">\" & XmlEscape(vv) &";
_str = _str+"				<"+_k+">"+_xmlescape(_vv)+"</"+_k+">"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 if (true) break;
if (true) break;

case 11:
//C
this.state = 12;
;
 //BA.debugLineNum = 998;BA.debugLine="Str = Str & \"			</localFields>\" & Chr(13)";
_str = _str+"			</localFields>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 999;BA.debugLine="Str = Str & \"			<key>\" & Chr(13)";
_str = _str+"			<key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1000;BA.debugLine="Str = Str & \"				<COD>\" & cod & \"</COD>\" & Chr(13";
_str = _str+"				<COD>"+BA.NumberToString(_cod)+"</COD>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1001;BA.debugLine="Str = Str & \"			</key>\" & Chr(13)";
_str = _str+"			</key>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1002;BA.debugLine="Str = Str & \"		</dataRow>\" & Chr(13)";
_str = _str+"		</dataRow>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1003;BA.debugLine="Str = Str & \"		</dataSet>\" & Chr(13)";
_str = _str+"		</dataSet>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1004;BA.debugLine="Str = Str & \"	<clientEventList/>\" & Chr(13)";
_str = _str+"	<clientEventList/>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1005;BA.debugLine="Str = Str & \"</requestBody>\" & Chr(13)";
_str = _str+"</requestBody>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1006;BA.debugLine="Str = Str & \"</serviceRequest>\" & Chr(13)";
_str = _str+"</serviceRequest>"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 1008;BA.debugLine="Dim strJob As String";
_strjob = "";
 //BA.debugLineNum = 1009;BA.debugLine="strJob = Main.gSankhya.ServiceUrl(\"CRUDServicePro";
_strjob = parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._serviceurl /*String*/ ("CRUDServiceProvider.saveRecord",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1010;BA.debugLine="strJob = strJob & \"&Application=DynaformLauncher\"";
_strjob = _strjob+"&Application=DynaformLauncher";
 //BA.debugLineNum = 1011;BA.debugLine="strJob = strJob & \"&resourceID=br.com.sankhya.men";
_strjob = _strjob+"&resourceID=br.com.sankhya.menu.adicional.AD_CONFWMS";
 //BA.debugLineNum = 1013;BA.debugLine="Dim jEnv As HttpJob";
_jenv = new b4a.Wms.httpjob();
 //BA.debugLineNum = 1014;BA.debugLine="jEnv.Initialize(\"\", Me)";
_jenv._initialize /*String*/ (processBA,"",modmenu.getObject());
 //BA.debugLineNum = 1015;BA.debugLine="Wait For (Main.gSankhya.EnsureAccessToken) Comple";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 46;
return;
case 46:
//C
this.state = 12;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 1016;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 1017;BA.debugLine="out.Put(\"MSG\", \"Falha na autenticação Sankhya. V";
_out.Put((Object)("MSG"),(Object)("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."));
 //BA.debugLineNum = 1018;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 1020;BA.debugLine="jEnv.PostString(strJob, Str)";
_jenv._poststring /*String*/ (_strjob,_str);
 //BA.debugLineNum = 1021;BA.debugLine="jEnv.GetRequest.SetContentType(\"text/xml;charset=";
_jenv._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 1022;BA.debugLine="Main.gSankhya.ApplyAuthHeaders(jEnv)";
parent.mostCurrent._main._gsankhya /*b4a.Wms.sankhya*/ ._applyauthheaders /*String*/ (_jenv);
 //BA.debugLineNum = 1024;BA.debugLine="Wait For (jEnv) JobDone(jEnv As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_jenv));
this.state = 47;
return;
case 47:
//C
this.state = 16;
_jenv = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 1025;BA.debugLine="If jEnv.Success = False Then";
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
 //BA.debugLineNum = 1026;BA.debugLine="out.Put(\"MSG\", \"Erro na conexão: \" & jEnv.ErrorM";
_out.Put((Object)("MSG"),(Object)("Erro na conexão: "+_jenv._errormessage /*String*/ ));
 //BA.debugLineNum = 1027;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1028;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
;
 //BA.debugLineNum = 1030;BA.debugLine="Try";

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
 //BA.debugLineNum = 1031;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 1032;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 1033;BA.debugLine="Dim root As Map = xml.Parse(jEnv.GetString)";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_jenv._getstring /*String*/ ());
 //BA.debugLineNum = 1034;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 1035;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 1036;BA.debugLine="Dim stat As String = \"\" & atri.Get(\"status\")";
_stat = ""+BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 1037;BA.debugLine="If stat = \"1\" Then";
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
 //BA.debugLineNum = 1038;BA.debugLine="out.Put(\"OK\", True)";
_out.Put((Object)("OK"),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1039;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1040;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 25:
//C
this.state = 26;
;
 //BA.debugLineNum = 1042;BA.debugLine="Dim msgObj As Object = resp.Get(\"statusMessage\")";
_msgobj = _resp.Get((Object)("statusMessage"));
 //BA.debugLineNum = 1043;BA.debugLine="Dim msg As String = \"\" & msgObj";
_msg = ""+BA.ObjectToString(_msgobj);
 //BA.debugLineNum = 1044;BA.debugLine="If msg.Length > 0 Then";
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
 //BA.debugLineNum = 1045;BA.debugLine="Try";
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
 //BA.debugLineNum = 1046;BA.debugLine="msg = Fun.decodeBase64(msg)";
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
 //BA.debugLineNum = 1050;BA.debugLine="If msg.Trim.Length = 0 Then msg = \"Falha no save";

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
 //BA.debugLineNum = 1051;BA.debugLine="out.Put(\"MSG\", msg)";
_out.Put((Object)("MSG"),(Object)(_msg));
 //BA.debugLineNum = 1052;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1053;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;

case 42:
//C
this.state = 43;
this.catchState = 0;
 //BA.debugLineNum = 1055;BA.debugLine="out.Put(\"MSG\", \"Erro ao interpretar resposta.\")";
_out.Put((Object)("MSG"),(Object)("Erro ao interpretar resposta."));
 //BA.debugLineNum = 1056;BA.debugLine="jEnv.Release";
_jenv._release /*String*/ ();
 //BA.debugLineNum = 1057;BA.debugLine="Return out";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_out));return;};
 if (true) break;
if (true) break;

case 43:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 1059;BA.debugLine="End Sub";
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
public static String  _showaprovacoes() throws Exception{
 //BA.debugLineNum = 256;BA.debugLine="Private Sub ShowAprovacoes";
 //BA.debugLineNum = 257;BA.debugLine="EnsureAprovPanel";
_ensureaprovpanel();
 //BA.debugLineNum = 258;BA.debugLine="aprovShowApproved = False";
_aprovshowapproved = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 259;BA.debugLine="pnlAprov.Visible = True";
mostCurrent._pnlaprov.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 260;BA.debugLine="pnlAprov.BringToFront";
mostCurrent._pnlaprov.BringToFront();
 //BA.debugLineNum = 261;BA.debugLine="CallSubDelayed(Me, \"LoadAprovacoes\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,modmenu.getObject(),"LoadAprovacoes");
 //BA.debugLineNum = 262;BA.debugLine="End Sub";
return "";
}
public static void  _showaprovadorespanel() throws Exception{
ResumableSub_ShowAprovadoresPanel rsub = new ResumableSub_ShowAprovadoresPanel(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_ShowAprovadoresPanel extends BA.ResumableSub {
public ResumableSub_ShowAprovadoresPanel(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = -1;
 //BA.debugLineNum = 433;BA.debugLine="EnsureAprovadoresPanel";
_ensureaprovadorespanel();
 //BA.debugLineNum = 434;BA.debugLine="Wait For (LoadAprovadores) Complete (ok As Boolea";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _loadaprovadores());
this.state = 1;
return;
case 1:
//C
this.state = -1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 435;BA.debugLine="pnlAprovadores.Visible = True";
parent.mostCurrent._pnlaprovadores.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 436;BA.debugLine="pnlAprovadores.BringToFront";
parent.mostCurrent._pnlaprovadores.BringToFront();
 //BA.debugLineNum = 437;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _showperiodconfig() throws Exception{
ResumableSub_ShowPeriodConfig rsub = new ResumableSub_ShowPeriodConfig(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_ShowPeriodConfig extends BA.ResumableSub {
public ResumableSub_ShowPeriodConfig(b4a.Wms.modmenu parent) {
this.parent = parent;
}
b4a.Wms.modmenu parent;
boolean _ok = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = -1;
 //BA.debugLineNum = 352;BA.debugLine="EnsurePeriodPanel";
_ensureperiodpanel();
 //BA.debugLineNum = 353;BA.debugLine="Wait For (LoadPeriodConfig) Complete (ok As Boole";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _loadperiodconfig());
this.state = 1;
return;
case 1:
//C
this.state = -1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 354;BA.debugLine="pnlPeriod.Visible = True";
parent.mostCurrent._pnlperiod.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 355;BA.debugLine="pnlPeriod.BringToFront";
parent.mostCurrent._pnlperiod.BringToFront();
 //BA.debugLineNum = 356;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _sqlquote(String _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 917;BA.debugLine="Private Sub SqlQuote(v As String) As String";
 //BA.debugLineNum = 918;BA.debugLine="Dim s As String = \"\" & v";
_s = ""+_v;
 //BA.debugLineNum = 919;BA.debugLine="s = s.Replace(\"'\", \"''\")";
_s = _s.replace("'","''");
 //BA.debugLineNum = 920;BA.debugLine="Return \"'\" & s & \"'\"";
if (true) return "'"+_s+"'";
 //BA.debugLineNum = 921;BA.debugLine="End Sub";
return "";
}
public static String  _xmlescape(String _v) throws Exception{
String _s = "";
 //BA.debugLineNum = 923;BA.debugLine="Private Sub XmlEscape(v As String) As String";
 //BA.debugLineNum = 924;BA.debugLine="Dim s As String = \"\" & v";
_s = ""+_v;
 //BA.debugLineNum = 925;BA.debugLine="s = s.Replace(\"&\", \"&amp;\")";
_s = _s.replace("&","&amp;");
 //BA.debugLineNum = 926;BA.debugLine="s = s.Replace(\"<\", \"&lt;\")";
_s = _s.replace("<","&lt;");
 //BA.debugLineNum = 927;BA.debugLine="s = s.Replace(\">\", \"&gt;\")";
_s = _s.replace(">","&gt;");
 //BA.debugLineNum = 928;BA.debugLine="s = s.Replace(Chr(34), \"&quot;\")";
_s = _s.replace(BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34))),"&quot;");
 //BA.debugLineNum = 929;BA.debugLine="s = s.Replace(\"'\", \"&apos;\")";
_s = _s.replace("'","&apos;");
 //BA.debugLineNum = 930;BA.debugLine="Return s";
if (true) return _s;
 //BA.debugLineNum = 931;BA.debugLine="End Sub";
return "";
}
}
