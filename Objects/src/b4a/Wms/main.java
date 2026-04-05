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

public class main extends Activity implements B4AActivity{
	public static main mostCurrent;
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
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.Wms", "b4a.Wms.main");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (main).");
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
		activityBA = new BA(this, layout, processBA, "b4a.Wms", "b4a.Wms.main");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.Wms.main", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (main) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (main) Resume **");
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
		return main.class;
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
            BA.LogInfo("** Activity (main) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (main) Pause event (activity is not paused). **");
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
            main mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (main) Resume **");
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
public static anywheresoftware.b4a.sql.SQL _sql1 = null;
public static String _vjsessionid = "";
public static String _srvport = "";
public static String _usuario = "";
public static String _interno = "";
public static String _codusu = "";
public static String _sankhyaxtoken = "";
public static String _sankhyaclientid = "";
public static String _sankhyaclientsecret = "";
public static String _sankhyaaccesstoken = "";
public static String _sankhyatokentype = "";
public static long _sankhyatokenexpiresat = 0L;
public static b4a.Wms.sankhya _gsankhya = null;
public static String _appmode = "";
public static boolean _ismasterlogin = false;
public static String _masterrole = "";
public anywheresoftware.b4a.objects.LabelWrapper _lblversao = null;
public anywheresoftware.b4a.objects.ImageViewWrapper _imageview1 = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblbemvindo = null;
public b4a.Wms.funcao _fun = null;
public anywheresoftware.b4a.objects.EditTextWrapper _txtusuario = null;
public anywheresoftware.b4a.objects.EditTextWrapper _txtsenha = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnacessar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnconfig = null;
public anywheresoftware.b4a.objects.PanelWrapper _pnlconfig = null;
public anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rdoprod = null;
public anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rdohomo = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnsalvar = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnfechar = null;
public anywheresoftware.b4a.objects.EditTextWrapper _txtoken = null;
public anywheresoftware.b4a.objects.EditTextWrapper _txtclientid = null;
public anywheresoftware.b4a.objects.EditTextWrapper _txtsecret = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblcfgtoken = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblcfgclientid = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblcfgsecret = null;
public static String _cfgclientid = "";
public static String _cfgclientsecret = "";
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

public static boolean isAnyActivityVisible() {
    boolean vis = false;
vis = vis | (main.mostCurrent != null);
vis = vis | (modmenu.mostCurrent != null);
vis = vis | (modinventarioprod.mostCurrent != null);
vis = vis | (modsepaitem.mostCurrent != null);
vis = vis | (modconferencia.mostCurrent != null);
vis = vis | (modconfproduto.mostCurrent != null);
vis = vis | (modconfentrada.mostCurrent != null);
vis = vis | (modconfentrproduto.mostCurrent != null);
vis = vis | (modconfitem.mostCurrent != null);
vis = vis | (modsepaproduto.mostCurrent != null);
vis = vis | (modseparacao.mostCurrent != null);
return vis;}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 86;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 90;BA.debugLine="Activity.LoadLayout(\"main\")";
mostCurrent._activity.LoadLayout("main",mostCurrent.activityBA);
 //BA.debugLineNum = 91;BA.debugLine="lblVersao.Text = \"Wms v-\"&Application.VersionName";
mostCurrent._lblversao.setText(BA.ObjectToCharSequence("Wms v-"+anywheresoftware.b4a.keywords.Common.Application.getVersionName()));
 //BA.debugLineNum = 92;BA.debugLine="ApplyLoginTheme";
_applylogintheme();
 //BA.debugLineNum = 94;BA.debugLine="If FirstTime Then";
if (_firsttime) { 
 //BA.debugLineNum = 95;BA.debugLine="gSankhya.Initialize";
_gsankhya._initialize /*String*/ (processBA);
 };
 //BA.debugLineNum = 97;BA.debugLine="fun.Initialize";
mostCurrent._fun._initialize /*String*/ (processBA);
 //BA.debugLineNum = 99;BA.debugLine="ConfiguraEditTextModerno(txtUsuario)";
_configuraedittextmoderno(mostCurrent._txtusuario);
 //BA.debugLineNum = 100;BA.debugLine="ConfiguraEditTextModerno(txtSenha)";
_configuraedittextmoderno(mostCurrent._txtsenha);
 //BA.debugLineNum = 101;BA.debugLine="ConfiguraEditTextModerno(txToken)";
_configuraedittextmoderno(mostCurrent._txtoken);
 //BA.debugLineNum = 102;BA.debugLine="ConfiguraEditTextModerno(txtClientId)";
_configuraedittextmoderno(mostCurrent._txtclientid);
 //BA.debugLineNum = 103;BA.debugLine="ConfiguraEditTextModerno(txtSecret)";
_configuraedittextmoderno(mostCurrent._txtsecret);
 //BA.debugLineNum = 105;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 33;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 34;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 16;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 31;BA.debugLine="End Sub";
return "";
}
public static String  _applylogintheme() throws Exception{
int _w = 0;
int _h = 0;
int _offset = 0;
int _extrainputs = 0;
anywheresoftware.b4j.object.JavaObject _jou = null;
anywheresoftware.b4j.object.JavaObject _jos = null;
 //BA.debugLineNum = 107;BA.debugLine="Private Sub ApplyLoginTheme";
 //BA.debugLineNum = 108;BA.debugLine="If File.Exists(File.DirAssets, \"backalyneweb.jpg\"";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"backalyneweb.jpg")) { 
 //BA.debugLineNum = 109;BA.debugLine="Activity.SetBackgroundImage(LoadBitmapResize(Fil";
mostCurrent._activity.SetBackgroundImageNew((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"backalyneweb.jpg",mostCurrent._activity.getWidth(),mostCurrent._activity.getHeight(),anywheresoftware.b4a.keywords.Common.True).getObject()));
 }else {
 //BA.debugLineNum = 111;BA.debugLine="Activity.Color = Colors.White";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 };
 //BA.debugLineNum = 113;BA.debugLine="If ImageView1.IsInitialized Then";
if (mostCurrent._imageview1.IsInitialized()) { 
 //BA.debugLineNum = 114;BA.debugLine="If File.Exists(File.DirAssets, \"logoalynebranco.";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalynebranco.png")) { 
 //BA.debugLineNum = 115;BA.debugLine="Dim w As Int = ImageView1.Width";
_w = mostCurrent._imageview1.getWidth();
 //BA.debugLineNum = 116;BA.debugLine="Dim h As Int = ImageView1.Height";
_h = mostCurrent._imageview1.getHeight();
 //BA.debugLineNum = 117;BA.debugLine="If w <= 0 Or h <= 0 Then";
if (_w<=0 || _h<=0) { 
 //BA.debugLineNum = 118;BA.debugLine="ImageView1.Bitmap = LoadBitmap(File.DirAssets,";
mostCurrent._imageview1.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmap(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalynebranco.png").getObject()));
 }else {
 //BA.debugLineNum = 120;BA.debugLine="ImageView1.Bitmap = LoadBitmapResize(File.DirA";
mostCurrent._imageview1.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logoalynebranco.png",_w,_h,anywheresoftware.b4a.keywords.Common.True).getObject()));
 };
 };
 };
 //BA.debugLineNum = 124;BA.debugLine="If lblBemVindo.IsInitialized Then";
if (mostCurrent._lblbemvindo.IsInitialized()) { 
 //BA.debugLineNum = 125;BA.debugLine="lblBemVindo.Text = \"Bem - vindo(a) ao seu Wms!\"";
mostCurrent._lblbemvindo.setText(BA.ObjectToCharSequence("Bem - vindo(a) ao seu Wms!"));
 //BA.debugLineNum = 126;BA.debugLine="lblBemVindo.TextColor = Colors.White";
mostCurrent._lblbemvindo.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 };
 //BA.debugLineNum = 128;BA.debugLine="If lblVersao.IsInitialized Then";
if (mostCurrent._lblversao.IsInitialized()) { 
 //BA.debugLineNum = 129;BA.debugLine="lblVersao.TextColor = Colors.White";
mostCurrent._lblversao.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 };
 //BA.debugLineNum = 132;BA.debugLine="Dim offset As Int = 30dip";
_offset = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30));
 //BA.debugLineNum = 133;BA.debugLine="If ImageView1.IsInitialized Then ImageView1.Top =";
if (mostCurrent._imageview1.IsInitialized()) { 
mostCurrent._imageview1.setTop((int) (mostCurrent._imageview1.getTop()+_offset));};
 //BA.debugLineNum = 134;BA.debugLine="If lblBemVindo.IsInitialized Then lblBemVindo.Top";
if (mostCurrent._lblbemvindo.IsInitialized()) { 
mostCurrent._lblbemvindo.setTop((int) (mostCurrent._lblbemvindo.getTop()+_offset));};
 //BA.debugLineNum = 135;BA.debugLine="If lblVersao.IsInitialized And lblBemVindo.IsInit";
if (mostCurrent._lblversao.IsInitialized() && mostCurrent._lblbemvindo.IsInitialized()) { 
mostCurrent._lblversao.setTop((int) (mostCurrent._lblbemvindo.getTop()+mostCurrent._lblbemvindo.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2))));};
 //BA.debugLineNum = 136;BA.debugLine="Dim extraInputs As Int = 10dip";
_extrainputs = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 137;BA.debugLine="If txtUsuario.IsInitialized Then";
if (mostCurrent._txtusuario.IsInitialized()) { 
 //BA.debugLineNum = 138;BA.debugLine="txtUsuario.Top = txtUsuario.Top + offset + 20dip";
mostCurrent._txtusuario.setTop((int) (mostCurrent._txtusuario.getTop()+_offset+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 //BA.debugLineNum = 139;BA.debugLine="Dim joU As JavaObject = txtUsuario";
_jou = new anywheresoftware.b4j.object.JavaObject();
_jou = (anywheresoftware.b4j.object.JavaObject) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4j.object.JavaObject(), (java.lang.Object)(mostCurrent._txtusuario.getObject()));
 //BA.debugLineNum = 140;BA.debugLine="joU.RunMethod(\"setPadding\", Array As Object(5dip";
_jou.RunMethod("setPadding",new Object[]{(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)))});
 };
 //BA.debugLineNum = 142;BA.debugLine="If txtSenha.IsInitialized Then";
if (mostCurrent._txtsenha.IsInitialized()) { 
 //BA.debugLineNum = 143;BA.debugLine="Dim joS As JavaObject = txtSenha";
_jos = new anywheresoftware.b4j.object.JavaObject();
_jos = (anywheresoftware.b4j.object.JavaObject) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4j.object.JavaObject(), (java.lang.Object)(mostCurrent._txtsenha.getObject()));
 //BA.debugLineNum = 144;BA.debugLine="joS.RunMethod(\"setPadding\", Array As Object(5dip";
_jos.RunMethod("setPadding",new Object[]{(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)))});
 };
 //BA.debugLineNum = 146;BA.debugLine="If txtUsuario.IsInitialized And txtSenha.IsInitia";
if (mostCurrent._txtusuario.IsInitialized() && mostCurrent._txtsenha.IsInitialized()) { 
 //BA.debugLineNum = 147;BA.debugLine="txtSenha.Top = txtUsuario.Top + txtUsuario.Heigh";
mostCurrent._txtsenha.setTop((int) (mostCurrent._txtusuario.getTop()+mostCurrent._txtusuario.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))));
 }else if(mostCurrent._txtsenha.IsInitialized()) { 
 //BA.debugLineNum = 149;BA.debugLine="txtSenha.Top = txtSenha.Top + offset + 20dip + e";
mostCurrent._txtsenha.setTop((int) (mostCurrent._txtsenha.getTop()+_offset+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))+_extrainputs));
 };
 //BA.debugLineNum = 151;BA.debugLine="If btnAcessar.IsInitialized Then";
if (mostCurrent._btnacessar.IsInitialized()) { 
 //BA.debugLineNum = 152;BA.debugLine="If txtSenha.IsInitialized Then";
if (mostCurrent._txtsenha.IsInitialized()) { 
 //BA.debugLineNum = 153;BA.debugLine="btnAcessar.Top = txtSenha.Top + txtSenha.Height";
mostCurrent._btnacessar.setTop((int) (mostCurrent._txtsenha.getTop()+mostCurrent._txtsenha.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (16))));
 }else {
 //BA.debugLineNum = 155;BA.debugLine="btnAcessar.Top = btnAcessar.Top + offset + extr";
mostCurrent._btnacessar.setTop((int) (mostCurrent._btnacessar.getTop()+_offset+_extrainputs));
 };
 };
 //BA.debugLineNum = 158;BA.debugLine="If btnConfig.IsInitialized Then";
if (mostCurrent._btnconfig.IsInitialized()) { 
 //BA.debugLineNum = 159;BA.debugLine="If btnAcessar.IsInitialized Then";
if (mostCurrent._btnacessar.IsInitialized()) { 
 //BA.debugLineNum = 160;BA.debugLine="btnConfig.Top = btnAcessar.Top + btnAcessar.Hei";
mostCurrent._btnconfig.setTop((int) (mostCurrent._btnacessar.getTop()+mostCurrent._btnacessar.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))));
 }else {
 //BA.debugLineNum = 162;BA.debugLine="btnConfig.Top = btnConfig.Top + offset + extraI";
mostCurrent._btnconfig.setTop((int) (mostCurrent._btnconfig.getTop()+_offset+_extrainputs));
 };
 };
 //BA.debugLineNum = 165;BA.debugLine="End Sub";
return "";
}
public static void  _btnacessar_click() throws Exception{
ResumableSub_btnAcessar_Click rsub = new ResumableSub_btnAcessar_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_btnAcessar_Click extends BA.ResumableSub {
public ResumableSub_btnAcessar_Click(b4a.Wms.main parent) {
this.parent = parent;
}
b4a.Wms.main parent;
anywheresoftware.b4a.objects.collections.Map _ini = null;
String _mconfuser = "";
String _mconfpass = "";
String _maprovuser = "";
String _maprovpass = "";
boolean _ok = false;
boolean _valid = false;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 659;BA.debugLine="Usuario = txtUsuario.Text.Trim";
parent._usuario = parent.mostCurrent._txtusuario.getText().trim();
 //BA.debugLineNum = 660;BA.debugLine="interno = txtSenha.Text.Trim";
parent._interno = parent.mostCurrent._txtsenha.getText().trim();
 //BA.debugLineNum = 662;BA.debugLine="AppMode = \"\"";
parent._appmode = "";
 //BA.debugLineNum = 663;BA.debugLine="IsMasterLogin = False";
parent._ismasterlogin = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 664;BA.debugLine="MasterRole = \"\"";
parent._masterrole = "";
 //BA.debugLineNum = 666;BA.debugLine="Dim ini As Map = ReadConexaoIni";
_ini = new anywheresoftware.b4a.objects.collections.Map();
_ini = _readconexaoini();
 //BA.debugLineNum = 667;BA.debugLine="Dim mConfUser As String = (\"\" & ini.GetDefault(\"M";
_mconfuser = (""+BA.ObjectToString(_ini.GetDefault((Object)("MASTER_CONF_USER"),(Object)("conf")))).trim();
 //BA.debugLineNum = 668;BA.debugLine="Dim mConfPass As String = (\"\" & ini.GetDefault(\"M";
_mconfpass = (""+BA.ObjectToString(_ini.GetDefault((Object)("MASTER_CONF_PASS"),(Object)("3521")))).trim();
 //BA.debugLineNum = 669;BA.debugLine="Dim mAprovUser As String = (\"\" & ini.GetDefault(\"";
_maprovuser = (""+BA.ObjectToString(_ini.GetDefault((Object)("MASTER_APROV_USER"),(Object)("aprov")))).trim();
 //BA.debugLineNum = 670;BA.debugLine="Dim mAprovPass As String = (\"\" & ini.GetDefault(\"";
_maprovpass = (""+BA.ObjectToString(_ini.GetDefault((Object)("MASTER_APROV_PASS"),(Object)("3521")))).trim();
 //BA.debugLineNum = 672;BA.debugLine="Wait For (gSankhya.EnsureAccessToken) Complete (o";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, parent._gsankhya._ensureaccesstoken /*anywheresoftware.b4a.keywords.Common.ResumableSubWrapper*/ ());
this.state = 15;
return;
case 15:
//C
this.state = 1;
_ok = (Boolean) result[0];
;
 //BA.debugLineNum = 673;BA.debugLine="If ok = False Then";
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
 //BA.debugLineNum = 674;BA.debugLine="Msgbox(\"Falha na autenticação Sankhya. Verifique";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 675;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 678;BA.debugLine="If Usuario.ToLowerCase = mConfUser.ToLowerCase An";

case 4:
//if
this.state = 7;
if ((parent._usuario.toLowerCase()).equals(_mconfuser.toLowerCase()) && (parent._interno).equals(_mconfpass)) { 
this.state = 6;
}if (true) break;

case 6:
//C
this.state = 7;
 //BA.debugLineNum = 679;BA.debugLine="IsMasterLogin = True";
parent._ismasterlogin = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 680;BA.debugLine="MasterRole = \"CONF\"";
parent._masterrole = "CONF";
 //BA.debugLineNum = 681;BA.debugLine="AppMode = \"DEFAULT\"";
parent._appmode = "DEFAULT";
 //BA.debugLineNum = 682;BA.debugLine="StartActivity(modMenu)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(parent.mostCurrent._modmenu.getObject()));
 //BA.debugLineNum = 683;BA.debugLine="Return";
if (true) return ;
 if (true) break;
;
 //BA.debugLineNum = 686;BA.debugLine="If Usuario.ToLowerCase = mAprovUser.ToLowerCase A";

case 7:
//if
this.state = 10;
if ((parent._usuario.toLowerCase()).equals(_maprovuser.toLowerCase()) && (parent._interno).equals(_maprovpass)) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 687;BA.debugLine="IsMasterLogin = True";
parent._ismasterlogin = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 688;BA.debugLine="MasterRole = \"APROV\"";
parent._masterrole = "APROV";
 //BA.debugLineNum = 689;BA.debugLine="AppMode = \"APROV\"";
parent._appmode = "APROV";
 //BA.debugLineNum = 690;BA.debugLine="StartActivity(modMenu)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(parent.mostCurrent._modmenu.getObject()));
 //BA.debugLineNum = 691;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 10:
//C
this.state = 11;
;
 //BA.debugLineNum = 694;BA.debugLine="Wait For (ValidateUserCredentials(Usuario, intern";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _validateusercredentials(parent._usuario,parent._interno));
this.state = 16;
return;
case 16:
//C
this.state = 11;
_valid = (Boolean) result[0];
;
 //BA.debugLineNum = 695;BA.debugLine="If valid = False Then";
if (true) break;

case 11:
//if
this.state = 14;
if (_valid==anywheresoftware.b4a.keywords.Common.False) { 
this.state = 13;
}if (true) break;

case 13:
//C
this.state = 14;
 //BA.debugLineNum = 696;BA.debugLine="Msgbox(\"Usuário ou senha inválidos.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Usuário ou senha inválidos."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 697;BA.debugLine="Return";
if (true) return ;
 if (true) break;

case 14:
//C
this.state = -1;
;
 //BA.debugLineNum = 699;BA.debugLine="AppMode = \"DEFAULT\"";
parent._appmode = "DEFAULT";
 //BA.debugLineNum = 700;BA.debugLine="StartActivity(modMenu)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(parent.mostCurrent._modmenu.getObject()));
 //BA.debugLineNum = 702;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _complete(boolean _ok) throws Exception{
}
public static String  _btnconfig_click() throws Exception{
String _expected = "";
anywheresoftware.b4a.agraham.dialogs.InputDialog _id = null;
int _ret = 0;
anywheresoftware.b4a.objects.collections.Map _ini = null;
String _basesel = "";
int _tsalvar = 0;
int _tfechar = 0;
 //BA.debugLineNum = 229;BA.debugLine="Sub btnConfig_Click";
 //BA.debugLineNum = 230;BA.debugLine="Dim expected As String = gSankhya.GetConfigAccess";
_expected = _gsankhya._getconfigaccesspin /*String*/ ();
 //BA.debugLineNum = 231;BA.debugLine="If expected <> \"\" Then";
if ((_expected).equals("") == false) { 
 //BA.debugLineNum = 232;BA.debugLine="Dim id As InputDialog";
_id = new anywheresoftware.b4a.agraham.dialogs.InputDialog();
 //BA.debugLineNum = 233;BA.debugLine="id.InputType = id.INPUT_TYPE_NUMBERS";
_id.setInputType(_id.INPUT_TYPE_NUMBERS);
 //BA.debugLineNum = 234;BA.debugLine="id.Hint = \"Senha\"";
_id.setHint("Senha");
 //BA.debugLineNum = 235;BA.debugLine="Dim ret As Int = id.Show(\"Digite a senha de aces";
_ret = _id.Show("Digite a senha de acesso","Ajustes de Rede","OK","","Cancelar",mostCurrent.activityBA,(android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.Null));
 //BA.debugLineNum = 236;BA.debugLine="If ret <> DialogResponse.POSITIVE Then Return";
if (_ret!=anywheresoftware.b4a.keywords.Common.DialogResponse.POSITIVE) { 
if (true) return "";};
 //BA.debugLineNum = 237;BA.debugLine="If id.Input.Trim <> expected.Trim Then";
if ((_id.getInput().trim()).equals(_expected.trim()) == false) { 
 //BA.debugLineNum = 238;BA.debugLine="Msgbox(\"Senha incorreta.\", \"Wms\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Senha incorreta."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 239;BA.debugLine="Return";
if (true) return "";
 };
 };
 //BA.debugLineNum = 243;BA.debugLine="pnlConfig.Visible = True";
mostCurrent._pnlconfig.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 244;BA.debugLine="btnAcessar.Visible = False";
mostCurrent._btnacessar.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 245;BA.debugLine="btnConfig.Visible = False";
mostCurrent._btnconfig.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 246;BA.debugLine="If pnlConfig.Height < Activity.Height - 24dip The";
if (mostCurrent._pnlconfig.getHeight()<mostCurrent._activity.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))) { 
 //BA.debugLineNum = 247;BA.debugLine="pnlConfig.Height = Activity.Height - 24dip";
mostCurrent._pnlconfig.setHeight((int) (mostCurrent._activity.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))));
 };
 //BA.debugLineNum = 249;BA.debugLine="Dim ini As Map = ReadConexaoIni";
_ini = new anywheresoftware.b4a.objects.collections.Map();
_ini = _readconexaoini();
 //BA.debugLineNum = 250;BA.debugLine="EnsureBaseSelector";
_ensurebaseselector();
 //BA.debugLineNum = 251;BA.debugLine="Dim baseSel As String = ini.GetDefault(\"BASE\", \"1";
_basesel = BA.ObjectToString(_ini.GetDefault((Object)("BASE"),(Object)("1")));
 //BA.debugLineNum = 252;BA.debugLine="SetSelectedBase(baseSel)";
_setselectedbase(_basesel);
 //BA.debugLineNum = 253;BA.debugLine="LoadConfigFields(ini, baseSel)";
_loadconfigfields(_ini,_basesel);
 //BA.debugLineNum = 254;BA.debugLine="If btnSalvar.IsInitialized Then";
if (mostCurrent._btnsalvar.IsInitialized()) { 
 //BA.debugLineNum = 255;BA.debugLine="Dim tSalvar As Int = btnSalvar.Top";
_tsalvar = mostCurrent._btnsalvar.getTop();
 //BA.debugLineNum = 256;BA.debugLine="If btnSalvar.Tag Is Int Then tSalvar = btnSalvar";
if (mostCurrent._btnsalvar.getTag() instanceof Integer) { 
_tsalvar = (int)(BA.ObjectToNumber(mostCurrent._btnsalvar.getTag()));};
 //BA.debugLineNum = 257;BA.debugLine="btnSalvar.Tag = tSalvar";
mostCurrent._btnsalvar.setTag((Object)(_tsalvar));
 //BA.debugLineNum = 258;BA.debugLine="btnSalvar.Top = tSalvar + 20dip";
mostCurrent._btnsalvar.setTop((int) (_tsalvar+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 };
 //BA.debugLineNum = 260;BA.debugLine="If btnFechar.IsInitialized Then";
if (mostCurrent._btnfechar.IsInitialized()) { 
 //BA.debugLineNum = 261;BA.debugLine="Dim tFechar As Int = btnFechar.Top";
_tfechar = mostCurrent._btnfechar.getTop();
 //BA.debugLineNum = 262;BA.debugLine="If btnFechar.Tag Is Int Then tFechar = btnFechar";
if (mostCurrent._btnfechar.getTag() instanceof Integer) { 
_tfechar = (int)(BA.ObjectToNumber(mostCurrent._btnfechar.getTag()));};
 //BA.debugLineNum = 263;BA.debugLine="btnFechar.Tag = tFechar";
mostCurrent._btnfechar.setTag((Object)(_tfechar));
 //BA.debugLineNum = 264;BA.debugLine="btnFechar.Top = tFechar + 20dip";
mostCurrent._btnfechar.setTop((int) (_tfechar+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 };
 //BA.debugLineNum = 266;BA.debugLine="CallSubDelayed(Me, \"LayoutConfigPanel\")";
anywheresoftware.b4a.keywords.Common.CallSubDelayed(processBA,main.getObject(),"LayoutConfigPanel");
 //BA.debugLineNum = 268;BA.debugLine="End Sub";
return "";
}
public static String  _btnfechar_click() throws Exception{
 //BA.debugLineNum = 223;BA.debugLine="Sub btnFechar_Click";
 //BA.debugLineNum = 224;BA.debugLine="pnlConfig.Visible = False";
mostCurrent._pnlconfig.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 225;BA.debugLine="btnAcessar.Visible = True";
mostCurrent._btnacessar.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 226;BA.debugLine="btnConfig.Visible = True";
mostCurrent._btnconfig.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 227;BA.debugLine="End Sub";
return "";
}
public static String  _btnsalvar_click() throws Exception{
String _newx = "";
String _newid = "";
String _newsec = "";
anywheresoftware.b4a.objects.collections.Map _oldini = null;
String _api = "";
String _pin = "";
String _basesel = "";
 //BA.debugLineNum = 182;BA.debugLine="Sub btnSalvar_Click";
 //BA.debugLineNum = 183;BA.debugLine="Dim newX As String = txToken.Text.Trim";
_newx = mostCurrent._txtoken.getText().trim();
 //BA.debugLineNum = 184;BA.debugLine="Dim newId As String = txtClientId.Text.Trim";
_newid = mostCurrent._txtclientid.getText().trim();
 //BA.debugLineNum = 185;BA.debugLine="Dim newSec As String = txtSecret.Text.Trim";
_newsec = mostCurrent._txtsecret.getText().trim();
 //BA.debugLineNum = 186;BA.debugLine="If newX = \"\" Or newId = \"\" Or newSec = \"\" Then";
if ((_newx).equals("") || (_newid).equals("") || (_newsec).equals("")) { 
 //BA.debugLineNum = 187;BA.debugLine="Msgbox(\"Preencha Token, ClientId e Secret.\", \"Wm";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Preencha Token, ClientId e Secret."),BA.ObjectToCharSequence("Wms"),mostCurrent.activityBA);
 //BA.debugLineNum = 188;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 190;BA.debugLine="cfgClientId = newId";
mostCurrent._cfgclientid = _newid;
 //BA.debugLineNum = 191;BA.debugLine="cfgClientSecret = newSec";
mostCurrent._cfgclientsecret = _newsec;
 //BA.debugLineNum = 193;BA.debugLine="Dim oldIni As Map = ReadConexaoIni";
_oldini = new anywheresoftware.b4a.objects.collections.Map();
_oldini = _readconexaoini();
 //BA.debugLineNum = 194;BA.debugLine="Dim api As String = oldIni.GetDefault(\"APIBASEURL";
_api = BA.ObjectToString(_oldini.GetDefault((Object)("APIBASEURL"),(Object)("https://api.sankhya.com.br")));
 //BA.debugLineNum = 195;BA.debugLine="Dim pin As String = oldIni.GetDefault(\"ACESS_CONF";
_pin = BA.ObjectToString(_oldini.GetDefault((Object)("ACESS_CONFIG"),(Object)("")));
 //BA.debugLineNum = 197;BA.debugLine="Dim baseSel As String = GetSelectedBase";
_basesel = _getselectedbase();
 //BA.debugLineNum = 198;BA.debugLine="oldIni.Put(\"APIBASEURL\", api)";
_oldini.Put((Object)("APIBASEURL"),(Object)(_api));
 //BA.debugLineNum = 199;BA.debugLine="oldIni.Put(\"ACESS_CONFIG\", pin)";
_oldini.Put((Object)("ACESS_CONFIG"),(Object)(_pin));
 //BA.debugLineNum = 200;BA.debugLine="oldIni.Put(\"BASE\", baseSel)";
_oldini.Put((Object)("BASE"),(Object)(_basesel));
 //BA.debugLineNum = 201;BA.debugLine="If baseSel = \"2\" Then";
if ((_basesel).equals("2")) { 
 //BA.debugLineNum = 202;BA.debugLine="oldIni.Put(\"XTOKENHOMO\", newX)";
_oldini.Put((Object)("XTOKENHOMO"),(Object)(_newx));
 //BA.debugLineNum = 203;BA.debugLine="oldIni.Put(\"CLIENTIDHOMO\", newId)";
_oldini.Put((Object)("CLIENTIDHOMO"),(Object)(_newid));
 //BA.debugLineNum = 204;BA.debugLine="oldIni.Put(\"CLIENTSECRETHOMO\", newSec)";
_oldini.Put((Object)("CLIENTSECRETHOMO"),(Object)(_newsec));
 }else {
 //BA.debugLineNum = 206;BA.debugLine="oldIni.Put(\"XTOKEN\", newX)";
_oldini.Put((Object)("XTOKEN"),(Object)(_newx));
 //BA.debugLineNum = 207;BA.debugLine="oldIni.Put(\"CLIENTID\", newId)";
_oldini.Put((Object)("CLIENTID"),(Object)(_newid));
 //BA.debugLineNum = 208;BA.debugLine="oldIni.Put(\"CLIENTSECRET\", newSec)";
_oldini.Put((Object)("CLIENTSECRET"),(Object)(_newsec));
 };
 //BA.debugLineNum = 210;BA.debugLine="File.WriteString(File.DirInternal, \"conexao.ini\",";
anywheresoftware.b4a.keywords.Common.File.WriteString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini",_serializeini(_oldini));
 //BA.debugLineNum = 212;BA.debugLine="SankhyaXToken = newX";
_sankhyaxtoken = _newx;
 //BA.debugLineNum = 213;BA.debugLine="SankhyaClientId = newId";
_sankhyaclientid = _newid;
 //BA.debugLineNum = 214;BA.debugLine="SankhyaClientSecret = newSec";
_sankhyaclientsecret = _newsec;
 //BA.debugLineNum = 215;BA.debugLine="gSankhya.Logout";
_gsankhya._logout /*String*/ ();
 //BA.debugLineNum = 217;BA.debugLine="pnlConfig.Visible = False";
mostCurrent._pnlconfig.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 218;BA.debugLine="btnAcessar.Visible = True";
mostCurrent._btnacessar.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 219;BA.debugLine="btnConfig.Visible = True";
mostCurrent._btnconfig.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 221;BA.debugLine="End Sub";
return "";
}
public static String  _configuraedittextmoderno(anywheresoftware.b4a.objects.EditTextWrapper _et) throws Exception{
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
anywheresoftware.b4j.object.JavaObject _jo = null;
 //BA.debugLineNum = 167;BA.debugLine="Sub ConfiguraEditTextModerno(et As EditText)";
 //BA.debugLineNum = 168;BA.debugLine="If et.IsInitialized = False Then Return";
if (_et.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 170;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 171;BA.debugLine="cd.Initialize2(Colors.White, 2dip,3dip, Colors.RG";
_cd.Initialize2(anywheresoftware.b4a.keywords.Common.Colors.White,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (3)),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (200),(int) (200),(int) (200)));
 //BA.debugLineNum = 172;BA.debugLine="et.Background = cd";
_et.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 175;BA.debugLine="et.TextColor = Colors.Black";
_et.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 176;BA.debugLine="et.HintColor = Colors.RGB(160, 160, 160) ' cinza";
_et.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (160),(int) (160),(int) (160)));
 //BA.debugLineNum = 177;BA.debugLine="et.TextSize = 16";
_et.setTextSize((float) (16));
 //BA.debugLineNum = 178;BA.debugLine="Dim jo As JavaObject = et";
_jo = new anywheresoftware.b4j.object.JavaObject();
_jo = (anywheresoftware.b4j.object.JavaObject) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4j.object.JavaObject(), (java.lang.Object)(_et.getObject()));
 //BA.debugLineNum = 179;BA.debugLine="jo.RunMethod(\"setPadding\", Array As Object(5dip,";
_jo.RunMethod("setPadding",new Object[]{(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))),(Object)(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6)))});
 //BA.debugLineNum = 180;BA.debugLine="End Sub";
return "";
}
public static String  _ensurebaseselector() throws Exception{
int _x = 0;
int _wavail = 0;
int _weach = 0;
 //BA.debugLineNum = 297;BA.debugLine="Private Sub EnsureBaseSelector";
 //BA.debugLineNum = 298;BA.debugLine="If rdoProd.IsInitialized Then Return";
if (mostCurrent._rdoprod.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 299;BA.debugLine="rdoProd.Initialize(\"rdoProd\")";
mostCurrent._rdoprod.Initialize(mostCurrent.activityBA,"rdoProd");
 //BA.debugLineNum = 300;BA.debugLine="rdoProd.Text = \"PROD (1)\"";
mostCurrent._rdoprod.setText(BA.ObjectToCharSequence("PROD (1)"));
 //BA.debugLineNum = 301;BA.debugLine="rdoProd.TextColor = Colors.Black";
mostCurrent._rdoprod.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 302;BA.debugLine="rdoHomo.Initialize(\"rdoHomo\")";
mostCurrent._rdohomo.Initialize(mostCurrent.activityBA,"rdoHomo");
 //BA.debugLineNum = 303;BA.debugLine="rdoHomo.Text = \"HOMO (2)\"";
mostCurrent._rdohomo.setText(BA.ObjectToCharSequence("HOMO (2)"));
 //BA.debugLineNum = 304;BA.debugLine="rdoHomo.TextColor = Colors.Black";
mostCurrent._rdohomo.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 306;BA.debugLine="Dim x As Int = 12dip";
_x = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 307;BA.debugLine="Dim wAvail As Int = pnlConfig.Width - x * 2";
_wavail = (int) (mostCurrent._pnlconfig.getWidth()-_x*2);
 //BA.debugLineNum = 308;BA.debugLine="If wAvail <= 0 Then wAvail = Activity.Width - x *";
if (_wavail<=0) { 
_wavail = (int) (mostCurrent._activity.getWidth()-_x*2);};
 //BA.debugLineNum = 309;BA.debugLine="If wAvail <= 0 Then wAvail = 200dip";
if (_wavail<=0) { 
_wavail = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (200));};
 //BA.debugLineNum = 310;BA.debugLine="Dim wEach As Int = wAvail / 2";
_weach = (int) (_wavail/(double)2);
 //BA.debugLineNum = 311;BA.debugLine="pnlConfig.AddView(rdoProd, x, 0, wEach, 26dip)";
mostCurrent._pnlconfig.AddView((android.view.View)(mostCurrent._rdoprod.getObject()),_x,(int) (0),_weach,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)));
 //BA.debugLineNum = 312;BA.debugLine="pnlConfig.AddView(rdoHomo, x + wEach, 0, wEach, 2";
mostCurrent._pnlconfig.AddView((android.view.View)(mostCurrent._rdohomo.getObject()),(int) (_x+_weach),(int) (0),_weach,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)));
 //BA.debugLineNum = 313;BA.debugLine="End Sub";
return "";
}
public static String  _ensureconfigoverlaylabels() throws Exception{
 //BA.debugLineNum = 270;BA.debugLine="Private Sub EnsureConfigOverlayLabels";
 //BA.debugLineNum = 271;BA.debugLine="If lblCfgToken.IsInitialized Then Return";
if (mostCurrent._lblcfgtoken.IsInitialized()) { 
if (true) return "";};
 //BA.debugLineNum = 272;BA.debugLine="lblCfgToken.Initialize(\"\")";
mostCurrent._lblcfgtoken.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 273;BA.debugLine="lblCfgToken.Text = \"Token\"";
mostCurrent._lblcfgtoken.setText(BA.ObjectToCharSequence("Token"));
 //BA.debugLineNum = 274;BA.debugLine="lblCfgToken.TextColor = Colors.Black";
mostCurrent._lblcfgtoken.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 275;BA.debugLine="lblCfgToken.TextSize = 18";
mostCurrent._lblcfgtoken.setTextSize((float) (18));
 //BA.debugLineNum = 276;BA.debugLine="lblCfgToken.Gravity = Gravity.LEFT + Gravity.CENT";
mostCurrent._lblcfgtoken.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 277;BA.debugLine="lblCfgToken.Color = Colors.White";
mostCurrent._lblcfgtoken.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 278;BA.debugLine="pnlConfig.AddView(lblCfgToken, 0, 0, 0, 0)";
mostCurrent._pnlconfig.AddView((android.view.View)(mostCurrent._lblcfgtoken.getObject()),(int) (0),(int) (0),(int) (0),(int) (0));
 //BA.debugLineNum = 280;BA.debugLine="lblCfgClientId.Initialize(\"\")";
mostCurrent._lblcfgclientid.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 281;BA.debugLine="lblCfgClientId.Text = \"Client Id\"";
mostCurrent._lblcfgclientid.setText(BA.ObjectToCharSequence("Client Id"));
 //BA.debugLineNum = 282;BA.debugLine="lblCfgClientId.TextColor = Colors.Black";
mostCurrent._lblcfgclientid.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 283;BA.debugLine="lblCfgClientId.TextSize = 18";
mostCurrent._lblcfgclientid.setTextSize((float) (18));
 //BA.debugLineNum = 284;BA.debugLine="lblCfgClientId.Gravity = Gravity.LEFT + Gravity.C";
mostCurrent._lblcfgclientid.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 285;BA.debugLine="lblCfgClientId.Color = Colors.White";
mostCurrent._lblcfgclientid.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 286;BA.debugLine="pnlConfig.AddView(lblCfgClientId, 0, 0, 0, 0)";
mostCurrent._pnlconfig.AddView((android.view.View)(mostCurrent._lblcfgclientid.getObject()),(int) (0),(int) (0),(int) (0),(int) (0));
 //BA.debugLineNum = 288;BA.debugLine="lblCfgSecret.Initialize(\"\")";
mostCurrent._lblcfgsecret.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 289;BA.debugLine="lblCfgSecret.Text = \"Secret\"";
mostCurrent._lblcfgsecret.setText(BA.ObjectToCharSequence("Secret"));
 //BA.debugLineNum = 290;BA.debugLine="lblCfgSecret.TextColor = Colors.Black";
mostCurrent._lblcfgsecret.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 291;BA.debugLine="lblCfgSecret.TextSize = 18";
mostCurrent._lblcfgsecret.setTextSize((float) (18));
 //BA.debugLineNum = 292;BA.debugLine="lblCfgSecret.Gravity = Gravity.LEFT + Gravity.CEN";
mostCurrent._lblcfgsecret.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 293;BA.debugLine="lblCfgSecret.Color = Colors.White";
mostCurrent._lblcfgsecret.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 294;BA.debugLine="pnlConfig.AddView(lblCfgSecret, 0, 0, 0, 0)";
mostCurrent._pnlconfig.AddView((android.view.View)(mostCurrent._lblcfgsecret.getObject()),(int) (0),(int) (0),(int) (0),(int) (0));
 //BA.debugLineNum = 295;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _executerows(String _vsql) throws Exception{
ResumableSub_ExecuteRows rsub = new ResumableSub_ExecuteRows(null,_vsql);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ExecuteRows extends BA.ResumableSub {
public ResumableSub_ExecuteRows(b4a.Wms.main parent,String _vsql) {
this.parent = parent;
this._vsql = _vsql;
}
b4a.Wms.main parent;
String _vsql;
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
 //BA.debugLineNum = 592;BA.debugLine="Dim Str As String";
_str = "";
 //BA.debugLineNum = 593;BA.debugLine="Str = \"{\" & Chr(13) & _ 		Chr(34) & \"serviceName\"";
_str = "{"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"serviceName"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+":"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"DbExplorerSP.executeQuery"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+","+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"	"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"requestBody"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": {"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"			"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"sql"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+": "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+_vsql+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"		}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)))+"}"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (13)));
 //BA.debugLineNum = 599;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 600;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (processBA,"",main.getObject());
 //BA.debugLineNum = 601;BA.debugLine="j.PostString(gSankhya.ServiceUrl(\"DbExplorerSP.ex";
_j._poststring /*String*/ (parent._gsankhya._serviceurl /*String*/ ("DbExplorerSP.executeQuery",anywheresoftware.b4a.keywords.Common.True),_str);
 //BA.debugLineNum = 602;BA.debugLine="j.GetRequest.SetContentType(\"application/json;cha";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("application/json;charset=ISO-8859-1");
 //BA.debugLineNum = 603;BA.debugLine="j.GetRequest.SetHeader(\"Content-Type\", \"applicati";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetHeader("Content-Type","application/json");
 //BA.debugLineNum = 604;BA.debugLine="gSankhya.ApplyAuthHeaders(j)";
parent._gsankhya._applyauthheaders /*String*/ (_j);
 //BA.debugLineNum = 605;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_j));
this.state = 14;
return;
case 14:
//C
this.state = 1;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 606;BA.debugLine="If j.Success = False Then";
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
 //BA.debugLineNum = 607;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 608;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;
;
 //BA.debugLineNum = 610;BA.debugLine="Try";

case 4:
//try
this.state = 13;
this.catchState = 12;
this.state = 6;
if (true) break;

case 6:
//C
this.state = 7;
this.catchState = 12;
 //BA.debugLineNum = 611;BA.debugLine="Dim JSON As JSONParser";
_json = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 612;BA.debugLine="JSON.Initialize(j.GetString2(\"ISO-8859-1\"))";
_json.Initialize(_j._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 613;BA.debugLine="Dim root As Map = JSON.NextObject";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _json.NextObject();
 //BA.debugLineNum = 614;BA.debugLine="Dim Status As String = root.Get(\"status\")";
_status = BA.ObjectToString(_root.Get((Object)("status")));
 //BA.debugLineNum = 615;BA.debugLine="If Status <> 1 Then";
if (true) break;

case 7:
//if
this.state = 10;
if ((_status).equals(BA.NumberToString(1)) == false) { 
this.state = 9;
}if (true) break;

case 9:
//C
this.state = 10;
 //BA.debugLineNum = 616;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 617;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;

case 10:
//C
this.state = 13;
;
 //BA.debugLineNum = 619;BA.debugLine="Dim responseBody As Map = root.Get(\"responseBody";
_responsebody = new anywheresoftware.b4a.objects.collections.Map();
_responsebody = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("responseBody"))));
 //BA.debugLineNum = 620;BA.debugLine="Dim rows As List = responseBody.Get(\"rows\")";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_responsebody.Get((Object)("rows"))));
 //BA.debugLineNum = 621;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 622;BA.debugLine="Return rows";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)(_rows));return;};
 if (true) break;

case 12:
//C
this.state = 13;
this.catchState = 0;
 //BA.debugLineNum = 624;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 625;BA.debugLine="Return Null";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,anywheresoftware.b4a.keywords.Common.Null);return;};
 if (true) break;
if (true) break;

case 13:
//C
this.state = -1;
this.catchState = 0;
;
 //BA.debugLineNum = 627;BA.debugLine="End Sub";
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
public static void  _jobdone(b4a.Wms.httpjob _j) throws Exception{
}
public static String  _getselectedbase() throws Exception{
 //BA.debugLineNum = 393;BA.debugLine="Private Sub GetSelectedBase As String";
 //BA.debugLineNum = 394;BA.debugLine="If rdoHomo.IsInitialized And rdoHomo.Checked Then";
if (mostCurrent._rdohomo.IsInitialized() && mostCurrent._rdohomo.getChecked()) { 
if (true) return "2";};
 //BA.debugLineNum = 395;BA.debugLine="Return \"1\"";
if (true) return "1";
 //BA.debugLineNum = 396;BA.debugLine="End Sub";
return "";
}
public static void  _getsession() throws Exception{
ResumableSub_getSession rsub = new ResumableSub_getSession(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_getSession extends BA.ResumableSub {
public ResumableSub_getSession(b4a.Wms.main parent) {
this.parent = parent;
}
b4a.Wms.main parent;
anywheresoftware.b4a.sql.SQL.CursorWrapper _cursor = null;
String _str = "";
b4a.Wms.httpjob _j = null;
b4a.Wms.xml2map _xml = null;
anywheresoftware.b4a.objects.collections.Map _root = null;
anywheresoftware.b4a.objects.collections.Map _resp = null;
anywheresoftware.b4a.objects.collections.Map _atri = null;
String _stat = "";
anywheresoftware.b4a.objects.collections.Map _resp_body = null;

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
 //BA.debugLineNum = 706;BA.debugLine="ProgressDialogShow2(\"Conectando... Aguarde!!!\",Fa";
anywheresoftware.b4a.keywords.Common.ProgressDialogShow2(mostCurrent.activityBA,BA.ObjectToCharSequence("Conectando... Aguarde!!!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 708;BA.debugLine="Dim cursor As Cursor";
_cursor = new anywheresoftware.b4a.sql.SQL.CursorWrapper();
 //BA.debugLineNum = 709;BA.debugLine="cursor = SQL1.ExecQuery(\"SELECT Servidor FROM tbC";
_cursor = (anywheresoftware.b4a.sql.SQL.CursorWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.sql.SQL.CursorWrapper(), (android.database.Cursor)(parent._sql1.ExecQuery("SELECT Servidor FROM tbConexao")));
 //BA.debugLineNum = 710;BA.debugLine="cursor.Position = 0";
_cursor.setPosition((int) (0));
 //BA.debugLineNum = 711;BA.debugLine="SrvPort = cursor.GetString(\"Servidor\")";
parent._srvport = _cursor.GetString("Servidor");
 //BA.debugLineNum = 712;BA.debugLine="SrvPort = SrvPort";
parent._srvport = parent._srvport;
 //BA.debugLineNum = 713;BA.debugLine="cursor.Close";
_cursor.Close();
 //BA.debugLineNum = 715;BA.debugLine="Dim Str As  String";
_str = "";
 //BA.debugLineNum = 716;BA.debugLine="Str = \"<serviceRequest serviceName=\"& Chr(34) &\"M";
_str = "<serviceRequest serviceName="+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"MobileLoginSP.login"+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.Chr((int) (34)))+"> ";
 //BA.debugLineNum = 717;BA.debugLine="Str = Str & \"<requestBody> \"";
_str = _str+"<requestBody> ";
 //BA.debugLineNum = 718;BA.debugLine="Str = Str & \"<NOMUSU>\"&Usuario&\"</NOMUSU> \"";
_str = _str+"<NOMUSU>"+parent._usuario+"</NOMUSU> ";
 //BA.debugLineNum = 719;BA.debugLine="Str = Str & \"<INTERNO>\"&interno&\"</INTERNO> \"";
_str = _str+"<INTERNO>"+parent._interno+"</INTERNO> ";
 //BA.debugLineNum = 720;BA.debugLine="Str = Str & \"</requestBody> \"";
_str = _str+"</requestBody> ";
 //BA.debugLineNum = 721;BA.debugLine="Str = Str & \"</serviceRequest> \"";
_str = _str+"</serviceRequest> ";
 //BA.debugLineNum = 723;BA.debugLine="Dim j As HttpJob";
_j = new b4a.Wms.httpjob();
 //BA.debugLineNum = 724;BA.debugLine="j.Initialize(\"\", Me)";
_j._initialize /*String*/ (processBA,"",main.getObject());
 //BA.debugLineNum = 725;BA.debugLine="j.PostString(\"http://\" & SrvPort & \"/mge/service.";
_j._poststring /*String*/ ("http://"+parent._srvport+"/mge/service.sbr?serviceName=MobileLoginSP.login",_str);
 //BA.debugLineNum = 726;BA.debugLine="j.GetRequest.SetContentType(\"text/xml;charset=ISO";
_j._getrequest /*anywheresoftware.b4h.okhttp.OkHttpClientWrapper.OkHttpRequest*/ ().SetContentType("text/xml;charset=ISO-8859-1");
 //BA.debugLineNum = 728;BA.debugLine="Wait For (j) JobDone(j As HttpJob)";
anywheresoftware.b4a.keywords.Common.WaitFor("jobdone", processBA, this, (Object)(_j));
this.state = 25;
return;
case 25:
//C
this.state = 1;
_j = (b4a.Wms.httpjob) result[0];
;
 //BA.debugLineNum = 730;BA.debugLine="If j.Success Then";
if (true) break;

case 1:
//if
this.state = 24;
if (_j._success /*boolean*/ ) { 
this.state = 3;
}else {
this.state = 17;
}if (true) break;

case 3:
//C
this.state = 4;
 //BA.debugLineNum = 731;BA.debugLine="Try";
if (true) break;

case 4:
//try
this.state = 15;
this.catchState = 14;
this.state = 6;
if (true) break;

case 6:
//C
this.state = 7;
this.catchState = 14;
 //BA.debugLineNum = 735;BA.debugLine="Dim xml As Xml2Map";
_xml = new b4a.Wms.xml2map();
 //BA.debugLineNum = 736;BA.debugLine="xml.Initialize";
_xml._initialize /*String*/ (processBA);
 //BA.debugLineNum = 738;BA.debugLine="Dim root As Map = xml.Parse(j.GetString2(\"ISO-8";
_root = new anywheresoftware.b4a.objects.collections.Map();
_root = _xml._parse /*anywheresoftware.b4a.objects.collections.Map*/ (_j._getstring2 /*String*/ ("ISO-8859-1"));
 //BA.debugLineNum = 739;BA.debugLine="Dim resp As Map = root.Get(\"serviceResponse\")";
_resp = new anywheresoftware.b4a.objects.collections.Map();
_resp = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_root.Get((Object)("serviceResponse"))));
 //BA.debugLineNum = 740;BA.debugLine="Dim atri As Map = resp.Get(\"Attributes\")";
_atri = new anywheresoftware.b4a.objects.collections.Map();
_atri = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("Attributes"))));
 //BA.debugLineNum = 741;BA.debugLine="Dim stat As String = atri.Get(\"status\")";
_stat = BA.ObjectToString(_atri.Get((Object)("status")));
 //BA.debugLineNum = 743;BA.debugLine="If stat = \"1\" Then";
if (true) break;

case 7:
//if
this.state = 12;
if ((_stat).equals("1")) { 
this.state = 9;
}else {
this.state = 11;
}if (true) break;

case 9:
//C
this.state = 12;
 //BA.debugLineNum = 744;BA.debugLine="Dim resp_Body As Map = resp.Get(\"responseBody\"";
_resp_body = new anywheresoftware.b4a.objects.collections.Map();
_resp_body = (anywheresoftware.b4a.objects.collections.Map) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.Map(), (java.util.Map)(_resp.Get((Object)("responseBody"))));
 //BA.debugLineNum = 745;BA.debugLine="Vjsessionid = resp_Body.Get(\"jsessionid\")";
parent._vjsessionid = BA.ObjectToString(_resp_body.Get((Object)("jsessionid")));
 //BA.debugLineNum = 746;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 748;BA.debugLine="StartActivity(modMenu)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(parent.mostCurrent._modmenu.getObject()));
 if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 750;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 751;BA.debugLine="Msgbox(fun.decodeBase64(resp.Get(\"statusMessag";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence(parent.mostCurrent._fun._decodebase64 /*String*/ (BA.ObjectToString(_resp.Get((Object)("statusMessage"))))),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 12:
//C
this.state = 15;
;
 if (true) break;

case 14:
//C
this.state = 15;
this.catchState = 0;
 //BA.debugLineNum = 755;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 756;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("01638452",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 757;BA.debugLine="Msgbox(\"Erro ao interpretar resposta!\", \"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro ao interpretar resposta!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;
if (true) break;

case 15:
//C
this.state = 24;
this.catchState = 0;
;
 if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 761;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 763;BA.debugLine="ProgressDialogHide()";
anywheresoftware.b4a.keywords.Common.ProgressDialogHide();
 //BA.debugLineNum = 764;BA.debugLine="If j.ErrorMessage.Contains(\"timeout\") Then";
if (true) break;

case 18:
//if
this.state = 23;
if (_j._errormessage /*String*/ .contains("timeout")) { 
this.state = 20;
}else {
this.state = 22;
}if (true) break;

case 20:
//C
this.state = 23;
 //BA.debugLineNum = 765;BA.debugLine="Msgbox(\"O servidor demorou muito para responder";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("O servidor demorou muito para responder. Tente novamente mais tarde."),BA.ObjectToCharSequence("Erro de conexão"),mostCurrent.activityBA);
 if (true) break;

case 22:
//C
this.state = 23;
 //BA.debugLineNum = 767;BA.debugLine="Msgbox(\"Erro na conexão: \" & j.ErrorMessage,\"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Erro na conexão: "+_j._errormessage /*String*/ ),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 if (true) break;

case 23:
//C
this.state = 24;
;
 //BA.debugLineNum = 769;BA.debugLine="j.Release";
_j._release /*String*/ ();
 if (true) break;

case 24:
//C
this.state = -1;
;
 //BA.debugLineNum = 771;BA.debugLine="j.Release";
_j._release /*String*/ ();
 //BA.debugLineNum = 774;BA.debugLine="End Sub";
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
 //BA.debugLineNum = 56;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 60;BA.debugLine="Private lblVersao As Label";
mostCurrent._lblversao = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 61;BA.debugLine="Private ImageView1 As ImageView";
mostCurrent._imageview1 = new anywheresoftware.b4a.objects.ImageViewWrapper();
 //BA.debugLineNum = 62;BA.debugLine="Private lblBemVindo As Label";
mostCurrent._lblbemvindo = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 63;BA.debugLine="Dim fun As funcao";
mostCurrent._fun = new b4a.Wms.funcao();
 //BA.debugLineNum = 64;BA.debugLine="Private txtUsuario As EditText";
mostCurrent._txtusuario = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 65;BA.debugLine="Private txtSenha As EditText";
mostCurrent._txtsenha = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 66;BA.debugLine="Private btnAcessar As Button";
mostCurrent._btnacessar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 67;BA.debugLine="Private btnConfig As Button";
mostCurrent._btnconfig = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 68;BA.debugLine="Private pnlConfig As Panel";
mostCurrent._pnlconfig = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 69;BA.debugLine="Private rdoProd As RadioButton";
mostCurrent._rdoprod = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 70;BA.debugLine="Private rdoHomo As RadioButton";
mostCurrent._rdohomo = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 72;BA.debugLine="Private btnSalvar As Button";
mostCurrent._btnsalvar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 73;BA.debugLine="Private btnFechar As Button";
mostCurrent._btnfechar = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 74;BA.debugLine="Private txToken As EditText";
mostCurrent._txtoken = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 75;BA.debugLine="Private txtClientId As EditText";
mostCurrent._txtclientid = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 76;BA.debugLine="Private txtSecret As EditText";
mostCurrent._txtsecret = new anywheresoftware.b4a.objects.EditTextWrapper();
 //BA.debugLineNum = 77;BA.debugLine="Private lblCfgToken As Label";
mostCurrent._lblcfgtoken = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 78;BA.debugLine="Private lblCfgClientId As Label";
mostCurrent._lblcfgclientid = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 79;BA.debugLine="Private lblCfgSecret As Label";
mostCurrent._lblcfgsecret = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 80;BA.debugLine="Private cfgClientId As String";
mostCurrent._cfgclientid = "";
 //BA.debugLineNum = 81;BA.debugLine="Private cfgClientSecret As String";
mostCurrent._cfgclientsecret = "";
 //BA.debugLineNum = 84;BA.debugLine="End Sub";
return "";
}
public static String  _layoutconfigpanel() throws Exception{
int _x = 0;
int _w = 0;
int _y = 0;
int _topbuttons = 0;
int _lblh = 0;
int _gaplbl = 0;
int _gapfield = 0;
int _eth = 0;
int _weach = 0;
 //BA.debugLineNum = 315;BA.debugLine="Private Sub LayoutConfigPanel";
 //BA.debugLineNum = 316;BA.debugLine="If pnlConfig.IsInitialized = False Then Return";
if (mostCurrent._pnlconfig.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 317;BA.debugLine="EnsureConfigOverlayLabels";
_ensureconfigoverlaylabels();
 //BA.debugLineNum = 318;BA.debugLine="If rdoProd.IsInitialized = False Then EnsureBaseS";
if (mostCurrent._rdoprod.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
_ensurebaseselector();};
 //BA.debugLineNum = 320;BA.debugLine="Dim x As Int = 12dip";
_x = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 321;BA.debugLine="Dim w As Int = pnlConfig.Width - x * 2";
_w = (int) (mostCurrent._pnlconfig.getWidth()-_x*2);
 //BA.debugLineNum = 322;BA.debugLine="If w <= 0 Then w = Activity.Width - x * 2";
if (_w<=0) { 
_w = (int) (mostCurrent._activity.getWidth()-_x*2);};
 //BA.debugLineNum = 323;BA.debugLine="If w <= 0 Then w = 260dip";
if (_w<=0) { 
_w = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (260));};
 //BA.debugLineNum = 325;BA.debugLine="Dim y As Int = 12dip";
_y = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 326;BA.debugLine="Dim topButtons As Int = 0";
_topbuttons = (int) (0);
 //BA.debugLineNum = 327;BA.debugLine="If btnSalvar.IsInitialized Then topButtons = Max(";
if (mostCurrent._btnsalvar.IsInitialized()) { 
_topbuttons = (int) (anywheresoftware.b4a.keywords.Common.Max(_topbuttons,mostCurrent._btnsalvar.getTop()+mostCurrent._btnsalvar.getHeight()));};
 //BA.debugLineNum = 328;BA.debugLine="If btnFechar.IsInitialized Then topButtons = Max(";
if (mostCurrent._btnfechar.IsInitialized()) { 
_topbuttons = (int) (anywheresoftware.b4a.keywords.Common.Max(_topbuttons,mostCurrent._btnfechar.getTop()+mostCurrent._btnfechar.getHeight()));};
 //BA.debugLineNum = 329;BA.debugLine="If topButtons > 0 Then y = topButtons + 24dip";
if (_topbuttons>0) { 
_y = (int) (_topbuttons+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24)));};
 //BA.debugLineNum = 331;BA.debugLine="Dim lblH As Int = 26dip";
_lblh = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26));
 //BA.debugLineNum = 332;BA.debugLine="Dim gapLbl As Int = 6dip";
_gaplbl = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (6));
 //BA.debugLineNum = 333;BA.debugLine="Dim gapField As Int = 18dip";
_gapfield = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18));
 //BA.debugLineNum = 334;BA.debugLine="Dim etH As Int = 44dip";
_eth = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (44));
 //BA.debugLineNum = 335;BA.debugLine="If txToken.IsInitialized And txToken.Height > 0 T";
if (mostCurrent._txtoken.IsInitialized() && mostCurrent._txtoken.getHeight()>0) { 
_eth = mostCurrent._txtoken.getHeight();};
 //BA.debugLineNum = 337;BA.debugLine="lblCfgToken.Left = x";
mostCurrent._lblcfgtoken.setLeft(_x);
 //BA.debugLineNum = 338;BA.debugLine="lblCfgToken.Top = y";
mostCurrent._lblcfgtoken.setTop(_y);
 //BA.debugLineNum = 339;BA.debugLine="lblCfgToken.Width = w";
mostCurrent._lblcfgtoken.setWidth(_w);
 //BA.debugLineNum = 340;BA.debugLine="lblCfgToken.Height = lblH";
mostCurrent._lblcfgtoken.setHeight(_lblh);
 //BA.debugLineNum = 341;BA.debugLine="lblCfgToken.Gravity = Gravity.LEFT + Gravity.CENT";
mostCurrent._lblcfgtoken.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 342;BA.debugLine="y = y + lblH + gapLbl";
_y = (int) (_y+_lblh+_gaplbl);
 //BA.debugLineNum = 344;BA.debugLine="If txToken.IsInitialized Then";
if (mostCurrent._txtoken.IsInitialized()) { 
 //BA.debugLineNum = 345;BA.debugLine="txToken.Left = x";
mostCurrent._txtoken.setLeft(_x);
 //BA.debugLineNum = 346;BA.debugLine="txToken.Top = y";
mostCurrent._txtoken.setTop(_y);
 //BA.debugLineNum = 347;BA.debugLine="txToken.Width = w";
mostCurrent._txtoken.setWidth(_w);
 //BA.debugLineNum = 348;BA.debugLine="txToken.Height = etH";
mostCurrent._txtoken.setHeight(_eth);
 //BA.debugLineNum = 349;BA.debugLine="y = y + etH + gapField";
_y = (int) (_y+_eth+_gapfield);
 };
 //BA.debugLineNum = 352;BA.debugLine="lblCfgClientId.Left = x";
mostCurrent._lblcfgclientid.setLeft(_x);
 //BA.debugLineNum = 353;BA.debugLine="lblCfgClientId.Top = y";
mostCurrent._lblcfgclientid.setTop(_y);
 //BA.debugLineNum = 354;BA.debugLine="lblCfgClientId.Width = w";
mostCurrent._lblcfgclientid.setWidth(_w);
 //BA.debugLineNum = 355;BA.debugLine="lblCfgClientId.Height = lblH";
mostCurrent._lblcfgclientid.setHeight(_lblh);
 //BA.debugLineNum = 356;BA.debugLine="lblCfgClientId.Gravity = Gravity.LEFT + Gravity.C";
mostCurrent._lblcfgclientid.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 357;BA.debugLine="y = y + lblH + gapLbl";
_y = (int) (_y+_lblh+_gaplbl);
 //BA.debugLineNum = 359;BA.debugLine="If txtClientId.IsInitialized Then";
if (mostCurrent._txtclientid.IsInitialized()) { 
 //BA.debugLineNum = 360;BA.debugLine="txtClientId.Left = x";
mostCurrent._txtclientid.setLeft(_x);
 //BA.debugLineNum = 361;BA.debugLine="txtClientId.Top = y";
mostCurrent._txtclientid.setTop(_y);
 //BA.debugLineNum = 362;BA.debugLine="txtClientId.Width = w";
mostCurrent._txtclientid.setWidth(_w);
 //BA.debugLineNum = 363;BA.debugLine="txtClientId.Height = etH";
mostCurrent._txtclientid.setHeight(_eth);
 //BA.debugLineNum = 364;BA.debugLine="y = y + etH + gapField";
_y = (int) (_y+_eth+_gapfield);
 };
 //BA.debugLineNum = 367;BA.debugLine="lblCfgSecret.Left = x";
mostCurrent._lblcfgsecret.setLeft(_x);
 //BA.debugLineNum = 368;BA.debugLine="lblCfgSecret.Top = y";
mostCurrent._lblcfgsecret.setTop(_y);
 //BA.debugLineNum = 369;BA.debugLine="lblCfgSecret.Width = w";
mostCurrent._lblcfgsecret.setWidth(_w);
 //BA.debugLineNum = 370;BA.debugLine="lblCfgSecret.Height = lblH";
mostCurrent._lblcfgsecret.setHeight(_lblh);
 //BA.debugLineNum = 371;BA.debugLine="lblCfgSecret.Gravity = Gravity.LEFT + Gravity.CEN";
mostCurrent._lblcfgsecret.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.LEFT+anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL));
 //BA.debugLineNum = 372;BA.debugLine="y = y + lblH + gapLbl";
_y = (int) (_y+_lblh+_gaplbl);
 //BA.debugLineNum = 374;BA.debugLine="If txtSecret.IsInitialized Then";
if (mostCurrent._txtsecret.IsInitialized()) { 
 //BA.debugLineNum = 375;BA.debugLine="txtSecret.Left = x";
mostCurrent._txtsecret.setLeft(_x);
 //BA.debugLineNum = 376;BA.debugLine="txtSecret.Top = y";
mostCurrent._txtsecret.setTop(_y);
 //BA.debugLineNum = 377;BA.debugLine="txtSecret.Width = w";
mostCurrent._txtsecret.setWidth(_w);
 //BA.debugLineNum = 378;BA.debugLine="txtSecret.Height = etH";
mostCurrent._txtsecret.setHeight(_eth);
 //BA.debugLineNum = 379;BA.debugLine="y = y + etH + 16dip";
_y = (int) (_y+_eth+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (16)));
 };
 //BA.debugLineNum = 382;BA.debugLine="Dim wEach As Int = w / 2";
_weach = (int) (_w/(double)2);
 //BA.debugLineNum = 383;BA.debugLine="rdoProd.Left = x";
mostCurrent._rdoprod.setLeft(_x);
 //BA.debugLineNum = 384;BA.debugLine="rdoProd.Top = y";
mostCurrent._rdoprod.setTop(_y);
 //BA.debugLineNum = 385;BA.debugLine="rdoProd.Width = wEach";
mostCurrent._rdoprod.setWidth(_weach);
 //BA.debugLineNum = 386;BA.debugLine="rdoProd.Height = 26dip";
mostCurrent._rdoprod.setHeight(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)));
 //BA.debugLineNum = 387;BA.debugLine="rdoHomo.Left = x + wEach";
mostCurrent._rdohomo.setLeft((int) (_x+_weach));
 //BA.debugLineNum = 388;BA.debugLine="rdoHomo.Top = y";
mostCurrent._rdohomo.setTop(_y);
 //BA.debugLineNum = 389;BA.debugLine="rdoHomo.Width = wEach";
mostCurrent._rdohomo.setWidth(_weach);
 //BA.debugLineNum = 390;BA.debugLine="rdoHomo.Height = 26dip";
mostCurrent._rdohomo.setHeight(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (26)));
 //BA.debugLineNum = 391;BA.debugLine="End Sub";
return "";
}
public static String  _loadconfigfields(anywheresoftware.b4a.objects.collections.Map _ini,String _basesel) throws Exception{
String _b = "";
 //BA.debugLineNum = 405;BA.debugLine="Private Sub LoadConfigFields(ini As Map, baseSel A";
 //BA.debugLineNum = 406;BA.debugLine="Dim b As String = baseSel";
_b = _basesel;
 //BA.debugLineNum = 407;BA.debugLine="If b = \"2\" Then";
if ((_b).equals("2")) { 
 //BA.debugLineNum = 408;BA.debugLine="txToken.Text = ini.GetDefault(\"XTOKENHOMO\", \"\")";
mostCurrent._txtoken.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("XTOKENHOMO"),(Object)(""))));
 //BA.debugLineNum = 409;BA.debugLine="txtClientId.Text = ini.GetDefault(\"CLIENTIDHOMO\"";
mostCurrent._txtclientid.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("CLIENTIDHOMO"),(Object)(""))));
 //BA.debugLineNum = 410;BA.debugLine="txtSecret.Text = ini.GetDefault(\"CLIENTSECRETHOM";
mostCurrent._txtsecret.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("CLIENTSECRETHOMO"),(Object)(""))));
 }else {
 //BA.debugLineNum = 412;BA.debugLine="txToken.Text = ini.GetDefault(\"XTOKEN\", \"\")";
mostCurrent._txtoken.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("XTOKEN"),(Object)(""))));
 //BA.debugLineNum = 413;BA.debugLine="txtClientId.Text = ini.GetDefault(\"CLIENTID\", \"\"";
mostCurrent._txtclientid.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("CLIENTID"),(Object)(""))));
 //BA.debugLineNum = 414;BA.debugLine="txtSecret.Text = ini.GetDefault(\"CLIENTSECRET\",";
mostCurrent._txtsecret.setText(BA.ObjectToCharSequence(_ini.GetDefault((Object)("CLIENTSECRET"),(Object)(""))));
 };
 //BA.debugLineNum = 416;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _objtolist(Object _o) throws Exception{
anywheresoftware.b4a.objects.collections.List _out = null;
anywheresoftware.b4a.objects.collections.List _lw = null;
 //BA.debugLineNum = 629;BA.debugLine="Private Sub ObjToList(o As Object) As List";
 //BA.debugLineNum = 630;BA.debugLine="Dim out As List";
_out = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 631;BA.debugLine="out.Initialize";
_out.Initialize();
 //BA.debugLineNum = 632;BA.debugLine="If o = Null Then Return out";
if (_o== null) { 
if (true) return _out;};
 //BA.debugLineNum = 633;BA.debugLine="Try";
try { //BA.debugLineNum = 634;BA.debugLine="Dim lw As List = o";
_lw = new anywheresoftware.b4a.objects.collections.List();
_lw = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o));
 //BA.debugLineNum = 635;BA.debugLine="If lw.IsInitialized Then Return lw";
if (_lw.IsInitialized()) { 
if (true) return _lw;};
 } 
       catch (Exception e8) {
			processBA.setLastException(e8); };
 //BA.debugLineNum = 638;BA.debugLine="Try";
try { //BA.debugLineNum = 639;BA.debugLine="out.Initialize2(o)";
_out.Initialize2((anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_o)));
 } 
       catch (Exception e12) {
			processBA.setLastException(e12); };
 //BA.debugLineNum = 642;BA.debugLine="Return out";
if (true) return _out;
 //BA.debugLineNum = 643;BA.debugLine="End Sub";
return null;
}
public static String  _pnlconfig_longclick() throws Exception{
anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper _bmp = null;
anywheresoftware.b4a.agraham.dialogs.InputDialog _id = null;
String _ret = "";
 //BA.debugLineNum = 776;BA.debugLine="Sub pnlConfig_LongClick";
 //BA.debugLineNum = 778;BA.debugLine="Dim bmp As Bitmap";
_bmp = new anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper();
 //BA.debugLineNum = 779;BA.debugLine="bmp.InitializeSample(File.DirAssets, \"logo.png\",4";
_bmp.InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"logo.png",(int) (48),(int) (48));
 //BA.debugLineNum = 780;BA.debugLine="Dim Id As InputDialog";
_id = new anywheresoftware.b4a.agraham.dialogs.InputDialog();
 //BA.debugLineNum = 781;BA.debugLine="Id.InputType = Id.INPUT_TYPE_NUMBERS";
_id.setInputType(_id.INPUT_TYPE_NUMBERS);
 //BA.debugLineNum = 782;BA.debugLine="Id.Input = \"\"";
_id.setInput("");
 //BA.debugLineNum = 783;BA.debugLine="Id.Hint  = \"Digite o Password\"";
_id.setHint("Digite o Password");
 //BA.debugLineNum = 784;BA.debugLine="Id.PasswordMode =  True";
_id.setPasswordMode(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 785;BA.debugLine="Id.HintColor = Colors.ARGB(196, 255, 140, 0)";
_id.setHintColor(anywheresoftware.b4a.keywords.Common.Colors.ARGB((int) (196),(int) (255),(int) (140),(int) (0)));
 //BA.debugLineNum = 786;BA.debugLine="ret = DialogResponse.CANCEL";
_ret = BA.NumberToString(anywheresoftware.b4a.keywords.Common.DialogResponse.CANCEL);
 //BA.debugLineNum = 787;BA.debugLine="ret = Id.Show(\"Digite o Password\", \"Limpar tabela";
_ret = BA.NumberToString(_id.Show("Digite o Password","Limpar tabela temp","Ok","","",mostCurrent.activityBA,(android.graphics.Bitmap)(_bmp.getObject())));
 //BA.debugLineNum = 788;BA.debugLine="If Id.Input=\"3521\" Then";
if ((_id.getInput()).equals("3521")) { 
 //BA.debugLineNum = 789;BA.debugLine="SQL1.BeginTransaction";
_sql1.BeginTransaction();
 //BA.debugLineNum = 790;BA.debugLine="Try";
try { //BA.debugLineNum = 792;BA.debugLine="SQL1.ExecNonQuery(\"delete from tbICC \")";
_sql1.ExecNonQuery("delete from tbICC ");
 //BA.debugLineNum = 793;BA.debugLine="SQL1.ExecNonQuery(\"delete from tbINV \")";
_sql1.ExecNonQuery("delete from tbINV ");
 //BA.debugLineNum = 795;BA.debugLine="SQL1.TransactionSuccessful";
_sql1.TransactionSuccessful();
 //BA.debugLineNum = 796;BA.debugLine="Msgbox(\"Tabelas temp reiniciada!\",\"\")";
anywheresoftware.b4a.keywords.Common.Msgbox(BA.ObjectToCharSequence("Tabelas temp reiniciada!"),BA.ObjectToCharSequence(""),mostCurrent.activityBA);
 } 
       catch (Exception e19) {
			processBA.setLastException(e19); //BA.debugLineNum = 798;BA.debugLine="Log(LastException.Message)";
anywheresoftware.b4a.keywords.Common.LogImpl("01703958",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 799;BA.debugLine="ToastMessageShow(\"Error: \" & LastException.Mess";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 801;BA.debugLine="SQL1.EndTransaction";
_sql1.EndTransaction();
 };
 //BA.debugLineNum = 805;BA.debugLine="End Sub";
return "";
}

public static void initializeProcessGlobals() {
    
    if (main.processGlobalsRun == false) {
	    main.processGlobalsRun = true;
		try {
		        main._process_globals();
modmenu._process_globals();
starter._process_globals();
modinventarioprod._process_globals();
modsepaitem._process_globals();
modconferencia._process_globals();
modconfproduto._process_globals();
modconfentrada._process_globals();
modconfentrproduto._process_globals();
modconfitem._process_globals();
modsepaproduto._process_globals();
modseparacao._process_globals();
httputils2service._process_globals();
		
        } catch (Exception e) {
			throw new RuntimeException(e);
		}
    }
}public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 36;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 39;BA.debugLine="Dim SQL1 As SQL";
_sql1 = new anywheresoftware.b4a.sql.SQL();
 //BA.debugLineNum = 41;BA.debugLine="Dim Vjsessionid As String";
_vjsessionid = "";
 //BA.debugLineNum = 42;BA.debugLine="Dim SrvPort,Usuario,interno,codusu As String";
_srvport = "";
_usuario = "";
_interno = "";
_codusu = "";
 //BA.debugLineNum = 43;BA.debugLine="Dim SankhyaXToken As String";
_sankhyaxtoken = "";
 //BA.debugLineNum = 44;BA.debugLine="Dim SankhyaClientId As String";
_sankhyaclientid = "";
 //BA.debugLineNum = 45;BA.debugLine="Dim SankhyaClientSecret As String";
_sankhyaclientsecret = "";
 //BA.debugLineNum = 46;BA.debugLine="Dim SankhyaAccessToken As String";
_sankhyaaccesstoken = "";
 //BA.debugLineNum = 47;BA.debugLine="Dim SankhyaTokenType As String";
_sankhyatokentype = "";
 //BA.debugLineNum = 48;BA.debugLine="Dim SankhyaTokenExpiresAt As Long";
_sankhyatokenexpiresat = 0L;
 //BA.debugLineNum = 49;BA.debugLine="Dim gSankhya As Sankhya";
_gsankhya = new b4a.Wms.sankhya();
 //BA.debugLineNum = 50;BA.debugLine="Dim AppMode As String";
_appmode = "";
 //BA.debugLineNum = 51;BA.debugLine="Dim IsMasterLogin As Boolean";
_ismasterlogin = false;
 //BA.debugLineNum = 52;BA.debugLine="Dim MasterRole As String";
_masterrole = "";
 //BA.debugLineNum = 54;BA.debugLine="End Sub";
return "";
}
public static String  _rdohomo_checkedchange(boolean _checked) throws Exception{
anywheresoftware.b4a.objects.collections.Map _ini = null;
 //BA.debugLineNum = 425;BA.debugLine="Sub rdoHomo_CheckedChange(Checked As Boolean)";
 //BA.debugLineNum = 426;BA.debugLine="If Checked = False Then Return";
if (_checked==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 427;BA.debugLine="If rdoProd.IsInitialized Then rdoProd.Checked = F";
if (mostCurrent._rdoprod.IsInitialized()) { 
mostCurrent._rdoprod.setChecked(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 428;BA.debugLine="Dim ini As Map = ReadConexaoIni";
_ini = new anywheresoftware.b4a.objects.collections.Map();
_ini = _readconexaoini();
 //BA.debugLineNum = 429;BA.debugLine="LoadConfigFields(ini, \"2\")";
_loadconfigfields(_ini,"2");
 //BA.debugLineNum = 430;BA.debugLine="End Sub";
return "";
}
public static String  _rdoprod_checkedchange(boolean _checked) throws Exception{
anywheresoftware.b4a.objects.collections.Map _ini = null;
 //BA.debugLineNum = 418;BA.debugLine="Sub rdoProd_CheckedChange(Checked As Boolean)";
 //BA.debugLineNum = 419;BA.debugLine="If Checked = False Then Return";
if (_checked==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 420;BA.debugLine="If rdoHomo.IsInitialized Then rdoHomo.Checked = F";
if (mostCurrent._rdohomo.IsInitialized()) { 
mostCurrent._rdohomo.setChecked(anywheresoftware.b4a.keywords.Common.False);};
 //BA.debugLineNum = 421;BA.debugLine="Dim ini As Map = ReadConexaoIni";
_ini = new anywheresoftware.b4a.objects.collections.Map();
_ini = _readconexaoini();
 //BA.debugLineNum = 422;BA.debugLine="LoadConfigFields(ini, \"1\")";
_loadconfigfields(_ini,"1");
 //BA.debugLineNum = 423;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.Map  _readconexaoini() throws Exception{
anywheresoftware.b4a.objects.collections.Map _m = null;
String _template = "";
String _raw = "";
String[] _lines = null;
String _ln = "";
String _l = "";
int _p = 0;
String _k = "";
String _v = "";
String _rawa = "";
anywheresoftware.b4a.objects.collections.Map _ma = null;
String[] _linesa = null;
String _lna = "";
String _la = "";
int _pa = 0;
String _ka = "";
String _va = "";
boolean _changed = false;
anywheresoftware.b4a.objects.collections.List _mergekeys = null;
String _mk = "";
String _cur = "";
String _av = "";
boolean _hasprod = false;
boolean _hashomo = false;
boolean _hasauth = false;
String _rawassets = "";
anywheresoftware.b4a.objects.collections.Map _m2 = null;
String[] _lines2 = null;
String _ln2 = "";
String _l2 = "";
int _p2 = 0;
String _k2 = "";
String _v2 = "";
boolean _hasprod2 = false;
boolean _hashomo2 = false;
boolean _hasauth2 = false;
 //BA.debugLineNum = 475;BA.debugLine="Private Sub ReadConexaoIni As Map";
 //BA.debugLineNum = 476;BA.debugLine="Dim m As Map";
_m = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 477;BA.debugLine="m.Initialize";
_m.Initialize();
 //BA.debugLineNum = 478;BA.debugLine="Try";
try { //BA.debugLineNum = 479;BA.debugLine="If File.Exists(File.DirInternal, \"conexao.ini\")";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini")==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 480;BA.debugLine="If File.Exists(File.DirAssets, \"conexao.ini\") T";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini")) { 
 //BA.debugLineNum = 481;BA.debugLine="File.Copy(File.DirAssets, \"conexao.ini\", File.";
anywheresoftware.b4a.keywords.Common.File.Copy(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini",anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini");
 }else {
 //BA.debugLineNum = 483;BA.debugLine="Dim template As String = _ 					\"APIBASEURL=ht";
_template = "APIBASEURL=https://api.sankhya.com.br"+anywheresoftware.b4a.keywords.Common.CRLF+"XTOKEN="+anywheresoftware.b4a.keywords.Common.CRLF+"CLIENTID="+anywheresoftware.b4a.keywords.Common.CRLF+"CLIENTSECRET="+anywheresoftware.b4a.keywords.Common.CRLF+"XTOKENHOMO="+anywheresoftware.b4a.keywords.Common.CRLF+"CLIENTIDHOMO="+anywheresoftware.b4a.keywords.Common.CRLF+"CLIENTSECRETHOMO="+anywheresoftware.b4a.keywords.Common.CRLF+"BASE=1"+anywheresoftware.b4a.keywords.Common.CRLF+"ACESS_CONFIG="+anywheresoftware.b4a.keywords.Common.CRLF+"MASTER_CONF_USER=conf"+anywheresoftware.b4a.keywords.Common.CRLF+"MASTER_CONF_PASS=3521"+anywheresoftware.b4a.keywords.Common.CRLF+"MASTER_APROV_USER=aprov"+anywheresoftware.b4a.keywords.Common.CRLF+"MASTER_APROV_PASS=3521"+anywheresoftware.b4a.keywords.Common.CRLF;
 //BA.debugLineNum = 497;BA.debugLine="File.WriteString(File.DirInternal, \"conexao.in";
anywheresoftware.b4a.keywords.Common.File.WriteString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini",_template);
 };
 };
 //BA.debugLineNum = 500;BA.debugLine="Dim raw As String = File.ReadString(File.DirInte";
_raw = anywheresoftware.b4a.keywords.Common.File.ReadString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini");
 //BA.debugLineNum = 501;BA.debugLine="Dim lines() As String = Regex.Split(\"[\\r\\n]+\", r";
_lines = anywheresoftware.b4a.keywords.Common.Regex.Split("[\\r\\n]+",_raw);
 //BA.debugLineNum = 502;BA.debugLine="For Each ln As String In lines";
{
final String[] group14 = _lines;
final int groupLen14 = group14.length
;int index14 = 0;
;
for (; index14 < groupLen14;index14++){
_ln = group14[index14];
 //BA.debugLineNum = 503;BA.debugLine="Dim l As String = ln.Trim";
_l = _ln.trim();
 //BA.debugLineNum = 504;BA.debugLine="If l.Length = 0 Then Continue";
if (_l.length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 505;BA.debugLine="If l.StartsWith(\"#\") Or l.StartsWith(\";\") Then";
if (_l.startsWith("#") || _l.startsWith(";")) { 
if (true) continue;};
 //BA.debugLineNum = 506;BA.debugLine="Dim p As Int = l.IndexOf(\"=\")";
_p = _l.indexOf("=");
 //BA.debugLineNum = 507;BA.debugLine="If p <= 0 Then Continue";
if (_p<=0) { 
if (true) continue;};
 //BA.debugLineNum = 508;BA.debugLine="Dim k As String = l.SubString2(0, p).Trim.ToUpp";
_k = _l.substring((int) (0),_p).trim().toUpperCase();
 //BA.debugLineNum = 509;BA.debugLine="Dim v As String = l.SubString(p + 1).Trim";
_v = _l.substring((int) (_p+1)).trim();
 //BA.debugLineNum = 510;BA.debugLine="m.Put(k, v)";
_m.Put((Object)(_k),(Object)(_v));
 }
};
 //BA.debugLineNum = 513;BA.debugLine="If File.Exists(File.DirAssets, \"conexao.ini\") Th";
if (anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini")) { 
 //BA.debugLineNum = 514;BA.debugLine="Dim rawA As String = File.ReadString(File.DirAs";
_rawa = anywheresoftware.b4a.keywords.Common.File.ReadString(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini");
 //BA.debugLineNum = 515;BA.debugLine="Dim mA As Map";
_ma = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 516;BA.debugLine="mA.Initialize";
_ma.Initialize();
 //BA.debugLineNum = 517;BA.debugLine="Dim linesA() As String = Regex.Split(\"[\\r\\n]+\",";
_linesa = anywheresoftware.b4a.keywords.Common.Regex.Split("[\\r\\n]+",_rawa);
 //BA.debugLineNum = 518;BA.debugLine="For Each lnA As String In linesA";
{
final String[] group29 = _linesa;
final int groupLen29 = group29.length
;int index29 = 0;
;
for (; index29 < groupLen29;index29++){
_lna = group29[index29];
 //BA.debugLineNum = 519;BA.debugLine="Dim lA As String = lnA.Trim";
_la = _lna.trim();
 //BA.debugLineNum = 520;BA.debugLine="If lA.Length = 0 Then Continue";
if (_la.length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 521;BA.debugLine="If lA.StartsWith(\"#\") Or lA.StartsWith(\";\") Th";
if (_la.startsWith("#") || _la.startsWith(";")) { 
if (true) continue;};
 //BA.debugLineNum = 522;BA.debugLine="Dim pA As Int = lA.IndexOf(\"=\")";
_pa = _la.indexOf("=");
 //BA.debugLineNum = 523;BA.debugLine="If pA <= 0 Then Continue";
if (_pa<=0) { 
if (true) continue;};
 //BA.debugLineNum = 524;BA.debugLine="Dim kA As String = lA.SubString2(0, pA).Trim.T";
_ka = _la.substring((int) (0),_pa).trim().toUpperCase();
 //BA.debugLineNum = 525;BA.debugLine="Dim vA As String = lA.SubString(pA + 1).Trim";
_va = _la.substring((int) (_pa+1)).trim();
 //BA.debugLineNum = 526;BA.debugLine="mA.Put(kA, vA)";
_ma.Put((Object)(_ka),(Object)(_va));
 }
};
 //BA.debugLineNum = 529;BA.debugLine="Dim changed As Boolean = False";
_changed = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 530;BA.debugLine="Dim mergeKeys As List";
_mergekeys = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 531;BA.debugLine="mergeKeys.Initialize";
_mergekeys.Initialize();
 //BA.debugLineNum = 532;BA.debugLine="mergeKeys.Add(\"XTOKEN\")";
_mergekeys.Add((Object)("XTOKEN"));
 //BA.debugLineNum = 533;BA.debugLine="mergeKeys.Add(\"CLIENTID\")";
_mergekeys.Add((Object)("CLIENTID"));
 //BA.debugLineNum = 534;BA.debugLine="mergeKeys.Add(\"CLIENTSECRET\")";
_mergekeys.Add((Object)("CLIENTSECRET"));
 //BA.debugLineNum = 535;BA.debugLine="mergeKeys.Add(\"XTOKENHOMO\")";
_mergekeys.Add((Object)("XTOKENHOMO"));
 //BA.debugLineNum = 536;BA.debugLine="mergeKeys.Add(\"CLIENTIDHOMO\")";
_mergekeys.Add((Object)("CLIENTIDHOMO"));
 //BA.debugLineNum = 537;BA.debugLine="mergeKeys.Add(\"CLIENTSECRETHOMO\")";
_mergekeys.Add((Object)("CLIENTSECRETHOMO"));
 //BA.debugLineNum = 538;BA.debugLine="mergeKeys.Add(\"BASE\")";
_mergekeys.Add((Object)("BASE"));
 //BA.debugLineNum = 539;BA.debugLine="mergeKeys.Add(\"MASTER_CONF_USER\")";
_mergekeys.Add((Object)("MASTER_CONF_USER"));
 //BA.debugLineNum = 540;BA.debugLine="mergeKeys.Add(\"MASTER_CONF_PASS\")";
_mergekeys.Add((Object)("MASTER_CONF_PASS"));
 //BA.debugLineNum = 541;BA.debugLine="mergeKeys.Add(\"MASTER_APROV_USER\")";
_mergekeys.Add((Object)("MASTER_APROV_USER"));
 //BA.debugLineNum = 542;BA.debugLine="mergeKeys.Add(\"MASTER_APROV_PASS\")";
_mergekeys.Add((Object)("MASTER_APROV_PASS"));
 //BA.debugLineNum = 544;BA.debugLine="For Each mk As String In mergeKeys";
{
final anywheresoftware.b4a.BA.IterableList group53 = _mergekeys;
final int groupLen53 = group53.getSize()
;int index53 = 0;
;
for (; index53 < groupLen53;index53++){
_mk = BA.ObjectToString(group53.Get(index53));
 //BA.debugLineNum = 545;BA.debugLine="Dim cur As String = m.GetDefault(mk, \"\")";
_cur = BA.ObjectToString(_m.GetDefault((Object)(_mk),(Object)("")));
 //BA.debugLineNum = 546;BA.debugLine="If cur = \"\" Then";
if ((_cur).equals("")) { 
 //BA.debugLineNum = 547;BA.debugLine="Dim av As String = mA.GetDefault(mk, \"\")";
_av = BA.ObjectToString(_ma.GetDefault((Object)(_mk),(Object)("")));
 //BA.debugLineNum = 548;BA.debugLine="If av <> \"\" Then";
if ((_av).equals("") == false) { 
 //BA.debugLineNum = 549;BA.debugLine="m.Put(mk, av)";
_m.Put((Object)(_mk),(Object)(_av));
 //BA.debugLineNum = 550;BA.debugLine="changed = True";
_changed = anywheresoftware.b4a.keywords.Common.True;
 };
 };
 }
};
 //BA.debugLineNum = 555;BA.debugLine="If changed Then";
if (_changed) { 
 //BA.debugLineNum = 556;BA.debugLine="File.WriteString(File.DirInternal, \"conexao.in";
anywheresoftware.b4a.keywords.Common.File.WriteString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini",_serializeini(_m));
 };
 };
 //BA.debugLineNum = 560;BA.debugLine="Dim hasProd As Boolean = (m.GetDefault(\"XTOKEN\",";
_hasprod = ((_m.GetDefault((Object)("XTOKEN"),(Object)(""))).equals((Object)("")) == false && (_m.GetDefault((Object)("CLIENTID"),(Object)(""))).equals((Object)("")) == false && (_m.GetDefault((Object)("CLIENTSECRET"),(Object)(""))).equals((Object)("")) == false);
 //BA.debugLineNum = 561;BA.debugLine="Dim hasHomo As Boolean = (m.GetDefault(\"XTOKENHO";
_hashomo = ((_m.GetDefault((Object)("XTOKENHOMO"),(Object)(""))).equals((Object)("")) == false && (_m.GetDefault((Object)("CLIENTIDHOMO"),(Object)(""))).equals((Object)("")) == false && (_m.GetDefault((Object)("CLIENTSECRETHOMO"),(Object)(""))).equals((Object)("")) == false);
 //BA.debugLineNum = 562;BA.debugLine="Dim hasAuth As Boolean = (hasProd Or hasHomo)";
_hasauth = (_hasprod || _hashomo);
 //BA.debugLineNum = 563;BA.debugLine="If hasAuth = False And File.Exists(File.DirAsset";
if (_hasauth==anywheresoftware.b4a.keywords.Common.False && anywheresoftware.b4a.keywords.Common.File.Exists(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini")) { 
 //BA.debugLineNum = 564;BA.debugLine="Dim rawAssets As String = File.ReadString(File.";
_rawassets = anywheresoftware.b4a.keywords.Common.File.ReadString(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"conexao.ini");
 //BA.debugLineNum = 565;BA.debugLine="Dim m2 As Map";
_m2 = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 566;BA.debugLine="m2.Initialize";
_m2.Initialize();
 //BA.debugLineNum = 567;BA.debugLine="Dim lines2() As String = Regex.Split(\"[\\r\\n]+\",";
_lines2 = anywheresoftware.b4a.keywords.Common.Regex.Split("[\\r\\n]+",_rawassets);
 //BA.debugLineNum = 568;BA.debugLine="For Each ln2 As String In lines2";
{
final String[] group75 = _lines2;
final int groupLen75 = group75.length
;int index75 = 0;
;
for (; index75 < groupLen75;index75++){
_ln2 = group75[index75];
 //BA.debugLineNum = 569;BA.debugLine="Dim l2 As String = ln2.Trim";
_l2 = _ln2.trim();
 //BA.debugLineNum = 570;BA.debugLine="If l2.Length = 0 Then Continue";
if (_l2.length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 571;BA.debugLine="If l2.StartsWith(\"#\") Or l2.StartsWith(\";\") Th";
if (_l2.startsWith("#") || _l2.startsWith(";")) { 
if (true) continue;};
 //BA.debugLineNum = 572;BA.debugLine="Dim p2 As Int = l2.IndexOf(\"=\")";
_p2 = _l2.indexOf("=");
 //BA.debugLineNum = 573;BA.debugLine="If p2 <= 0 Then Continue";
if (_p2<=0) { 
if (true) continue;};
 //BA.debugLineNum = 574;BA.debugLine="Dim k2 As String = l2.SubString2(0, p2).Trim.T";
_k2 = _l2.substring((int) (0),_p2).trim().toUpperCase();
 //BA.debugLineNum = 575;BA.debugLine="Dim v2 As String = l2.SubString(p2 + 1).Trim";
_v2 = _l2.substring((int) (_p2+1)).trim();
 //BA.debugLineNum = 576;BA.debugLine="m2.Put(k2, v2)";
_m2.Put((Object)(_k2),(Object)(_v2));
 }
};
 //BA.debugLineNum = 578;BA.debugLine="Dim hasProd2 As Boolean = (m2.GetDefault(\"XTOKE";
_hasprod2 = ((_m2.GetDefault((Object)("XTOKEN"),(Object)(""))).equals((Object)("")) == false && (_m2.GetDefault((Object)("CLIENTID"),(Object)(""))).equals((Object)("")) == false && (_m2.GetDefault((Object)("CLIENTSECRET"),(Object)(""))).equals((Object)("")) == false);
 //BA.debugLineNum = 579;BA.debugLine="Dim hasHomo2 As Boolean = (m2.GetDefault(\"XTOKE";
_hashomo2 = ((_m2.GetDefault((Object)("XTOKENHOMO"),(Object)(""))).equals((Object)("")) == false && (_m2.GetDefault((Object)("CLIENTIDHOMO"),(Object)(""))).equals((Object)("")) == false && (_m2.GetDefault((Object)("CLIENTSECRETHOMO"),(Object)(""))).equals((Object)("")) == false);
 //BA.debugLineNum = 580;BA.debugLine="Dim hasAuth2 As Boolean = (hasProd2 Or hasHomo2";
_hasauth2 = (_hasprod2 || _hashomo2);
 //BA.debugLineNum = 581;BA.debugLine="If hasAuth2 Then";
if (_hasauth2) { 
 //BA.debugLineNum = 582;BA.debugLine="File.WriteString(File.DirInternal, \"conexao.in";
anywheresoftware.b4a.keywords.Common.File.WriteString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini",_rawassets);
 //BA.debugLineNum = 583;BA.debugLine="Return m2";
if (true) return _m2;
 };
 };
 } 
       catch (Exception e94) {
			processBA.setLastException(e94); };
 //BA.debugLineNum = 588;BA.debugLine="Return m";
if (true) return _m;
 //BA.debugLineNum = 589;BA.debugLine="End Sub";
return null;
}
public static String  _saveinibase(String _basesel) throws Exception{
anywheresoftware.b4a.objects.collections.Map _ini = null;
 //BA.debugLineNum = 469;BA.debugLine="Private Sub SaveIniBase(baseSel As String)";
 //BA.debugLineNum = 470;BA.debugLine="Dim ini As Map = ReadConexaoIni";
_ini = new anywheresoftware.b4a.objects.collections.Map();
_ini = _readconexaoini();
 //BA.debugLineNum = 471;BA.debugLine="ini.Put(\"BASE\", baseSel)";
_ini.Put((Object)("BASE"),(Object)(_basesel));
 //BA.debugLineNum = 472;BA.debugLine="File.WriteString(File.DirInternal, \"conexao.ini\",";
anywheresoftware.b4a.keywords.Common.File.WriteString(anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"conexao.ini",_serializeini(_ini));
 //BA.debugLineNum = 473;BA.debugLine="End Sub";
return "";
}
public static String  _serializeini(anywheresoftware.b4a.objects.collections.Map _m) throws Exception{
anywheresoftware.b4a.keywords.StringBuilderWrapper _sb = null;
anywheresoftware.b4a.objects.collections.Map _written = null;
anywheresoftware.b4a.objects.collections.List _order = null;
String _k = "";
String _v = "";
String _k2 = "";
String _v2 = "";
 //BA.debugLineNum = 432;BA.debugLine="Private Sub SerializeIni(m As Map) As String";
 //BA.debugLineNum = 433;BA.debugLine="Dim sb As StringBuilder";
_sb = new anywheresoftware.b4a.keywords.StringBuilderWrapper();
 //BA.debugLineNum = 434;BA.debugLine="sb.Initialize";
_sb.Initialize();
 //BA.debugLineNum = 436;BA.debugLine="Dim written As Map";
_written = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 437;BA.debugLine="written.Initialize";
_written.Initialize();
 //BA.debugLineNum = 439;BA.debugLine="Dim order As List";
_order = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 440;BA.debugLine="order.Initialize";
_order.Initialize();
 //BA.debugLineNum = 441;BA.debugLine="order.Add(\"APIBASEURL\")";
_order.Add((Object)("APIBASEURL"));
 //BA.debugLineNum = 442;BA.debugLine="order.Add(\"XTOKEN\")";
_order.Add((Object)("XTOKEN"));
 //BA.debugLineNum = 443;BA.debugLine="order.Add(\"CLIENTID\")";
_order.Add((Object)("CLIENTID"));
 //BA.debugLineNum = 444;BA.debugLine="order.Add(\"CLIENTSECRET\")";
_order.Add((Object)("CLIENTSECRET"));
 //BA.debugLineNum = 445;BA.debugLine="order.Add(\"XTOKENHOMO\")";
_order.Add((Object)("XTOKENHOMO"));
 //BA.debugLineNum = 446;BA.debugLine="order.Add(\"CLIENTIDHOMO\")";
_order.Add((Object)("CLIENTIDHOMO"));
 //BA.debugLineNum = 447;BA.debugLine="order.Add(\"CLIENTSECRETHOMO\")";
_order.Add((Object)("CLIENTSECRETHOMO"));
 //BA.debugLineNum = 448;BA.debugLine="order.Add(\"BASE\")";
_order.Add((Object)("BASE"));
 //BA.debugLineNum = 449;BA.debugLine="order.Add(\"ACESS_CONFIG\")";
_order.Add((Object)("ACESS_CONFIG"));
 //BA.debugLineNum = 450;BA.debugLine="order.Add(\"MASTER_CONF_USER\")";
_order.Add((Object)("MASTER_CONF_USER"));
 //BA.debugLineNum = 451;BA.debugLine="order.Add(\"MASTER_CONF_PASS\")";
_order.Add((Object)("MASTER_CONF_PASS"));
 //BA.debugLineNum = 452;BA.debugLine="order.Add(\"MASTER_APROV_USER\")";
_order.Add((Object)("MASTER_APROV_USER"));
 //BA.debugLineNum = 453;BA.debugLine="order.Add(\"MASTER_APROV_PASS\")";
_order.Add((Object)("MASTER_APROV_PASS"));
 //BA.debugLineNum = 455;BA.debugLine="For Each k As String In order";
{
final anywheresoftware.b4a.BA.IterableList group20 = _order;
final int groupLen20 = group20.getSize()
;int index20 = 0;
;
for (; index20 < groupLen20;index20++){
_k = BA.ObjectToString(group20.Get(index20));
 //BA.debugLineNum = 456;BA.debugLine="Dim v As String = m.GetDefault(k, \"\")";
_v = BA.ObjectToString(_m.GetDefault((Object)(_k),(Object)("")));
 //BA.debugLineNum = 457;BA.debugLine="sb.Append(k).Append(\"=\").Append(v).Append(CRLF)";
_sb.Append(_k).Append("=").Append(_v).Append(anywheresoftware.b4a.keywords.Common.CRLF);
 //BA.debugLineNum = 458;BA.debugLine="written.Put(k, True)";
_written.Put((Object)(_k),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 461;BA.debugLine="For Each k2 As String In m.Keys";
{
final anywheresoftware.b4a.BA.IterableList group25 = _m.Keys();
final int groupLen25 = group25.getSize()
;int index25 = 0;
;
for (; index25 < groupLen25;index25++){
_k2 = BA.ObjectToString(group25.Get(index25));
 //BA.debugLineNum = 462;BA.debugLine="If written.ContainsKey(k2) Then Continue";
if (_written.ContainsKey((Object)(_k2))) { 
if (true) continue;};
 //BA.debugLineNum = 463;BA.debugLine="Dim v2 As String = m.Get(k2)";
_v2 = BA.ObjectToString(_m.Get((Object)(_k2)));
 //BA.debugLineNum = 464;BA.debugLine="sb.Append(k2).Append(\"=\").Append(v2).Append(CRLF";
_sb.Append(_k2).Append("=").Append(_v2).Append(anywheresoftware.b4a.keywords.Common.CRLF);
 }
};
 //BA.debugLineNum = 466;BA.debugLine="Return sb.ToString";
if (true) return _sb.ToString();
 //BA.debugLineNum = 467;BA.debugLine="End Sub";
return "";
}
public static String  _setselectedbase(String _basesel) throws Exception{
String _b = "";
 //BA.debugLineNum = 398;BA.debugLine="Private Sub SetSelectedBase(baseSel As String)";
 //BA.debugLineNum = 399;BA.debugLine="Dim b As String = baseSel";
_b = _basesel;
 //BA.debugLineNum = 400;BA.debugLine="If b <> \"2\" Then b = \"1\"";
if ((_b).equals("2") == false) { 
_b = "1";};
 //BA.debugLineNum = 401;BA.debugLine="If rdoProd.IsInitialized Then rdoProd.Checked = (";
if (mostCurrent._rdoprod.IsInitialized()) { 
mostCurrent._rdoprod.setChecked(((_b).equals("1")));};
 //BA.debugLineNum = 402;BA.debugLine="If rdoHomo.IsInitialized Then rdoHomo.Checked = (";
if (mostCurrent._rdohomo.IsInitialized()) { 
mostCurrent._rdohomo.setChecked(((_b).equals("2")));};
 //BA.debugLineNum = 403;BA.debugLine="End Sub";
return "";
}
public static String  _txtsenha_enterpressed() throws Exception{
 //BA.debugLineNum = 807;BA.debugLine="Sub txtSenha_EnterPressed";
 //BA.debugLineNum = 808;BA.debugLine="btnAcessar_Click";
_btnacessar_click();
 //BA.debugLineNum = 809;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.keywords.Common.ResumableSubWrapper  _validateusercredentials(String _nome,String _senha) throws Exception{
ResumableSub_ValidateUserCredentials rsub = new ResumableSub_ValidateUserCredentials(null,_nome,_senha);
rsub.resume(processBA, null);
return (anywheresoftware.b4a.keywords.Common.ResumableSubWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.keywords.Common.ResumableSubWrapper(), rsub);
}
public static class ResumableSub_ValidateUserCredentials extends BA.ResumableSub {
public ResumableSub_ValidateUserCredentials(b4a.Wms.main parent,String _nome,String _senha) {
this.parent = parent;
this._nome = _nome;
this._senha = _senha;
}
b4a.Wms.main parent;
String _nome;
String _senha;
String _useresc = "";
String _vsql = "";
Object _res = null;
anywheresoftware.b4a.objects.collections.List _rows = null;
anywheresoftware.b4a.objects.collections.List _row = null;
String _interdb = "";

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
 //BA.debugLineNum = 646;BA.debugLine="Dim userEsc As String = (\"\" & nome).Replace(\"'\",";
_useresc = (""+_nome).replace("'","''");
 //BA.debugLineNum = 647;BA.debugLine="Dim vSql As String = \"SELECT TOP 1 INTER FROM AD_";
_vsql = "SELECT TOP 1 INTER FROM AD_VTSIUSU WITH (NOLOCK) WHERE NOMEUSU = '"+_useresc+"'";
 //BA.debugLineNum = 648;BA.debugLine="Wait For (ExecuteRows(vSql)) Complete (res As Obj";
anywheresoftware.b4a.keywords.Common.WaitFor("complete", processBA, this, _executerows(_vsql));
this.state = 19;
return;
case 19:
//C
this.state = 1;
_res = (Object) result[0];
;
 //BA.debugLineNum = 649;BA.debugLine="If res = Null Then Return False";
if (true) break;

case 1:
//if
this.state = 6;
if (_res== null) { 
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
 //BA.debugLineNum = 650;BA.debugLine="Dim rows As List = ObjToList(res)";
_rows = new anywheresoftware.b4a.objects.collections.List();
_rows = _objtolist(_res);
 //BA.debugLineNum = 651;BA.debugLine="If rows.IsInitialized = False Or rows.Size = 0 Th";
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
 //BA.debugLineNum = 652;BA.debugLine="Dim row As List = rows.Get(0)";
_row = new anywheresoftware.b4a.objects.collections.List();
_row = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_rows.Get((int) (0))));
 //BA.debugLineNum = 653;BA.debugLine="If row.IsInitialized = False Or row.Size = 0 Then";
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
this.state = -1;
;
 //BA.debugLineNum = 654;BA.debugLine="Dim interDb As String = (\"\" & row.Get(0)).Trim";
_interdb = (""+BA.ObjectToString(_row.Get((int) (0)))).trim();
 //BA.debugLineNum = 655;BA.debugLine="Return interDb = (\"\" & senha).Trim";
if (true) {
anywheresoftware.b4a.keywords.Common.ReturnFromResumableSub(this,(Object)((_interdb).equals((""+_senha).trim())));return;};
 //BA.debugLineNum = 656;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
}
