package b4a.Wms;


import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.B4AClass;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.debug.*;

public class customlistview extends B4AClass.ImplB4AClass implements BA.SubDelegator{
    private static java.util.HashMap<String, java.lang.reflect.Method> htSubs;
    private void innerInitialize(BA _ba) throws Exception {
        if (ba == null) {
            ba = new BA(_ba, this, htSubs, "b4a.Wms.customlistview");
            if (htSubs == null) {
                ba.loadHtSubs(this.getClass());
                htSubs = ba.htSubs;
            }
            
        }
        if (BA.isShellModeRuntimeCheck(ba)) 
			   this.getClass().getMethod("_class_globals", b4a.Wms.customlistview.class).invoke(this, new Object[] {null});
        else
            ba.raiseEvent2(null, true, "class_globals", false);
    }

 public anywheresoftware.b4a.keywords.Common __c = null;
public anywheresoftware.b4a.objects.ScrollViewWrapper _sv = null;
public anywheresoftware.b4a.objects.collections.List _items = null;
public anywheresoftware.b4a.objects.collections.List _panels = null;
public anywheresoftware.b4a.objects.collections.List _heights = null;
public float _dividerheight = 0f;
public String _eventname = "";
public Object _callback = null;
public anywheresoftware.b4a.objects.StringUtils _su = null;
public int _defaulttextsize = 0;
public int _defaulttextcolor = 0;
public int _defaulttextbackgroundcolor = 0;
public Object _defaulttextbackground = null;
public anywheresoftware.b4a.objects.drawable.ColorDrawable _presseddrawable = null;
public int _animationduration = 0;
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
public b4a.Wms.modseparacao _modseparacao = null;
public b4a.Wms.httputils2service _httputils2service = null;
public String  _add(anywheresoftware.b4a.objects.PanelWrapper _pnl,int _itemheight,Object _value) throws Exception{
 //BA.debugLineNum = 246;BA.debugLine="Public Sub Add(Pnl As Panel, ItemHeight As Int, Va";
 //BA.debugLineNum = 247;BA.debugLine="InsertAt(items.Size, Pnl, ItemHeight, Value)";
_insertat(_items.getSize(),_pnl,_itemheight,_value);
 //BA.debugLineNum = 248;BA.debugLine="End Sub";
return "";
}
public String  _addtextitem(Object _text,Object _value) throws Exception{
 //BA.debugLineNum = 116;BA.debugLine="Public Sub AddTextItem(Text As Object, Value As Ob";
 //BA.debugLineNum = 117;BA.debugLine="InsertAtTextItem(items.Size, Text, Value)";
_insertattextitem(_items.getSize(),_text,_value);
 //BA.debugLineNum = 118;BA.debugLine="End Sub";
return "";
}
public anywheresoftware.b4a.objects.ConcreteViewWrapper  _asview() throws Exception{
 //BA.debugLineNum = 43;BA.debugLine="Public Sub AsView As View";
 //BA.debugLineNum = 44;BA.debugLine="Return sv";
if (true) return (anywheresoftware.b4a.objects.ConcreteViewWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ConcreteViewWrapper(), (android.view.View)(_sv.getObject()));
 //BA.debugLineNum = 45;BA.debugLine="End Sub";
return null;
}
public String  _class_globals() throws Exception{
 //BA.debugLineNum = 7;BA.debugLine="Sub Class_Globals";
 //BA.debugLineNum = 8;BA.debugLine="Public sv As ScrollView";
_sv = new anywheresoftware.b4a.objects.ScrollViewWrapper();
 //BA.debugLineNum = 9;BA.debugLine="Private items As List";
_items = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 10;BA.debugLine="Private panels As List";
_panels = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 11;BA.debugLine="Private heights As List";
_heights = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 12;BA.debugLine="Private dividerHeight As Float";
_dividerheight = 0f;
 //BA.debugLineNum = 13;BA.debugLine="Private EventName As String";
_eventname = "";
 //BA.debugLineNum = 14;BA.debugLine="Private CallBack As Object";
_callback = new Object();
 //BA.debugLineNum = 15;BA.debugLine="Private su As StringUtils";
_su = new anywheresoftware.b4a.objects.StringUtils();
 //BA.debugLineNum = 16;BA.debugLine="Public DefaultTextSize As Int";
_defaulttextsize = 0;
 //BA.debugLineNum = 17;BA.debugLine="Public DefaultTextColor As Int";
_defaulttextcolor = 0;
 //BA.debugLineNum = 18;BA.debugLine="Public DefaultTextBackgroundColor As Int";
_defaulttextbackgroundcolor = 0;
 //BA.debugLineNum = 19;BA.debugLine="Private DefaultTextBackground As Object";
_defaulttextbackground = new Object();
 //BA.debugLineNum = 20;BA.debugLine="Private PressedDrawable As ColorDrawable";
_presseddrawable = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 21;BA.debugLine="Public AnimationDuration As Int = 300";
_animationduration = (int) (300);
 //BA.debugLineNum = 22;BA.debugLine="End Sub";
return "";
}
public String  _clear() throws Exception{
int _i = 0;
 //BA.debugLineNum = 67;BA.debugLine="Public Sub Clear";
 //BA.debugLineNum = 68;BA.debugLine="items.Clear";
_items.Clear();
 //BA.debugLineNum = 69;BA.debugLine="panels.Clear";
_panels.Clear();
 //BA.debugLineNum = 70;BA.debugLine="heights.Clear";
_heights.Clear();
 //BA.debugLineNum = 71;BA.debugLine="sv.Panel.Height = 0";
_sv.getPanel().setHeight((int) (0));
 //BA.debugLineNum = 72;BA.debugLine="For i = sv.Panel.NumberOfViews - 1 To 0 Step -1";
{
final int step5 = -1;
final int limit5 = (int) (0);
_i = (int) (_sv.getPanel().getNumberOfViews()-1) ;
for (;_i >= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 73;BA.debugLine="sv.Panel.RemoveViewAt(i)";
_sv.getPanel().RemoveViewAt(_i);
 }
};
 //BA.debugLineNum = 75;BA.debugLine="End Sub";
return "";
}
public String  _designercreateview(anywheresoftware.b4a.objects.PanelWrapper _base,anywheresoftware.b4a.objects.LabelWrapper _lbl,anywheresoftware.b4a.objects.collections.Map _props) throws Exception{
 //BA.debugLineNum = 48;BA.debugLine="Public Sub DesignerCreateView(base As Panel, lbl A";
 //BA.debugLineNum = 49;BA.debugLine="ReplaceBasePanelWithView(base, sv)";
_replacebasepanelwithview(_base,(anywheresoftware.b4a.objects.ConcreteViewWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ConcreteViewWrapper(), (android.view.View)(_sv.getObject())));
 //BA.debugLineNum = 50;BA.debugLine="sv.Color = props.Get(\"DividerColor\")";
_sv.setColor((int)(BA.ObjectToNumber(_props.Get((Object)("DividerColor")))));
 //BA.debugLineNum = 51;BA.debugLine="dividerHeight = DipToCurrent(props.Get(\"DividerHe";
_dividerheight = (float) (__c.DipToCurrent((int)(BA.ObjectToNumber(_props.Get((Object)("DividerHeight"))))));
 //BA.debugLineNum = 52;BA.debugLine="PressedDrawable.Initialize(props.Get(\"PressedColo";
_presseddrawable.Initialize((int)(BA.ObjectToNumber(_props.Get((Object)("PressedColor")))),__c.DipToCurrent((int) (2)));
 //BA.debugLineNum = 53;BA.debugLine="AnimationDuration = props.GetDefault(\"InsertAnima";
_animationduration = (int)(BA.ObjectToNumber(_props.GetDefault((Object)("InsertAnimationDuration"),(Object)(_animationduration))));
 //BA.debugLineNum = 54;BA.debugLine="DefaultTextSize = lbl.TextSize";
_defaulttextsize = (int) (_lbl.getTextSize());
 //BA.debugLineNum = 55;BA.debugLine="DefaultTextColor = lbl.TextColor";
_defaulttextcolor = _lbl.getTextColor();
 //BA.debugLineNum = 56;BA.debugLine="DefaultTextBackground = base.Background";
_defaulttextbackground = (Object)(_base.getBackground());
 //BA.debugLineNum = 57;BA.debugLine="End Sub";
return "";
}
public int  _getitemfromview(anywheresoftware.b4a.objects.ConcreteViewWrapper _v) throws Exception{
Object _parent = null;
anywheresoftware.b4a.objects.ConcreteViewWrapper _current = null;
 //BA.debugLineNum = 268;BA.debugLine="Public Sub GetItemFromView(v As View) As Int";
 //BA.debugLineNum = 269;BA.debugLine="Dim parent = v As Object, current As View";
_parent = (Object)(_v.getObject());
_current = new anywheresoftware.b4a.objects.ConcreteViewWrapper();
 //BA.debugLineNum = 270;BA.debugLine="Do While (parent Is Panel) = False Or sv.Panel <>";
while ((_parent instanceof android.view.ViewGroup)==__c.False || (_sv.getPanel()).equals((android.view.ViewGroup)(_parent)) == false) {
 //BA.debugLineNum = 271;BA.debugLine="current = parent";
_current = (anywheresoftware.b4a.objects.ConcreteViewWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ConcreteViewWrapper(), (android.view.View)(_parent));
 //BA.debugLineNum = 272;BA.debugLine="parent = current.Parent";
_parent = _current.getParent();
 }
;
 //BA.debugLineNum = 274;BA.debugLine="v = current";
_v = _current;
 //BA.debugLineNum = 275;BA.debugLine="Return v.Tag";
if (true) return (int)(BA.ObjectToNumber(_v.getTag()));
 //BA.debugLineNum = 276;BA.debugLine="End Sub";
return 0;
}
public anywheresoftware.b4a.objects.PanelWrapper  _getpanel(int _index) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
 //BA.debugLineNum = 85;BA.debugLine="Public Sub GetPanel(Index As Int) As Panel";
 //BA.debugLineNum = 86;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 87;BA.debugLine="p = panels.Get(Index) 'this is the parent panel";
_p = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_panels.Get(_index)));
 //BA.debugLineNum = 88;BA.debugLine="Return p.GetView(0)";
if (true) return (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_p.GetView((int) (0)).getObject()));
 //BA.debugLineNum = 89;BA.debugLine="End Sub";
return null;
}
public int  _getsize() throws Exception{
 //BA.debugLineNum = 80;BA.debugLine="Public Sub GetSize As Int";
 //BA.debugLineNum = 81;BA.debugLine="Return items.Size";
if (true) return _items.getSize();
 //BA.debugLineNum = 82;BA.debugLine="End Sub";
return 0;
}
public Object  _getvalue(int _index) throws Exception{
 //BA.debugLineNum = 92;BA.debugLine="Public Sub GetValue(Index As Int) As Object";
 //BA.debugLineNum = 93;BA.debugLine="Return items.Get(Index)";
if (true) return _items.Get(_index);
 //BA.debugLineNum = 94;BA.debugLine="End Sub";
return null;
}
public String  _initialize(anywheresoftware.b4a.BA _ba,Object _vcallback,String _veventname) throws Exception{
innerInitialize(_ba);
 //BA.debugLineNum = 25;BA.debugLine="Public Sub Initialize (vCallback As Object, vEvent";
 //BA.debugLineNum = 26;BA.debugLine="EventName = vEventName";
_eventname = _veventname;
 //BA.debugLineNum = 27;BA.debugLine="CallBack = vCallback";
_callback = _vcallback;
 //BA.debugLineNum = 28;BA.debugLine="sv.Initialize2(0, \"sv\")";
_sv.Initialize2(ba,(int) (0),"sv");
 //BA.debugLineNum = 29;BA.debugLine="items.Initialize";
_items.Initialize();
 //BA.debugLineNum = 30;BA.debugLine="panels.Initialize";
_panels.Initialize();
 //BA.debugLineNum = 31;BA.debugLine="heights.Initialize";
_heights.Initialize();
 //BA.debugLineNum = 33;BA.debugLine="dividerHeight = 2dip";
_dividerheight = (float) (__c.DipToCurrent((int) (2)));
 //BA.debugLineNum = 34;BA.debugLine="sv.Color = 0xFFD9D7DE";
_sv.setColor(((int)0xffd9d7de));
 //BA.debugLineNum = 35;BA.debugLine="DefaultTextColor = Colors.White";
_defaulttextcolor = __c.Colors.White;
 //BA.debugLineNum = 36;BA.debugLine="DefaultTextSize = 16";
_defaulttextsize = (int) (16);
 //BA.debugLineNum = 37;BA.debugLine="DefaultTextBackgroundColor = Colors.Black";
_defaulttextbackgroundcolor = __c.Colors.Black;
 //BA.debugLineNum = 38;BA.debugLine="DefaultTextBackground = Null";
_defaulttextbackground = __c.Null;
 //BA.debugLineNum = 39;BA.debugLine="PressedDrawable.Initialize(0xFF7EB4FA, 2dip)";
_presseddrawable.Initialize(((int)0xff7eb4fa),__c.DipToCurrent((int) (2)));
 //BA.debugLineNum = 40;BA.debugLine="End Sub";
return "";
}
public String  _insertat(int _index,anywheresoftware.b4a.objects.PanelWrapper _pnl,int _itemheight,Object _value) throws Exception{
 //BA.debugLineNum = 164;BA.debugLine="Public Sub InsertAt(Index As Int, pnl As Panel, It";
 //BA.debugLineNum = 165;BA.debugLine="InsertAtImpl(Index, pnl, ItemHeight, Value, 0)";
_insertatimpl(_index,_pnl,_itemheight,_value,(int) (0));
 //BA.debugLineNum = 166;BA.debugLine="End Sub";
return "";
}
public void  _insertatimpl(int _index,anywheresoftware.b4a.objects.PanelWrapper _pnl,int _itemheight,Object _value,int _initialheight) throws Exception{
ResumableSub_InsertAtImpl rsub = new ResumableSub_InsertAtImpl(this,_index,_pnl,_itemheight,_value,_initialheight);
rsub.resume(ba, null);
}
public static class ResumableSub_InsertAtImpl extends BA.ResumableSub {
public ResumableSub_InsertAtImpl(b4a.Wms.customlistview parent,int _index,anywheresoftware.b4a.objects.PanelWrapper _pnl,int _itemheight,Object _value,int _initialheight) {
this.parent = parent;
this._index = _index;
this._pnl = _pnl;
this._itemheight = _itemheight;
this._value = _value;
this._initialheight = _initialheight;
}
b4a.Wms.customlistview parent;
int _index;
anywheresoftware.b4a.objects.PanelWrapper _pnl;
int _itemheight;
Object _value;
int _initialheight;
anywheresoftware.b4a.objects.drawable.StateListDrawable _sd = null;
anywheresoftware.b4a.objects.PanelWrapper _p = null;
anywheresoftware.b4a.objects.drawable.ColorDrawable _cd = null;
int _includedividierheight = 0;
int _top = 0;
anywheresoftware.b4a.objects.PanelWrapper _previouspanel = null;
anywheresoftware.b4a.objects.PanelWrapper _p2 = null;
int _i = 0;
int _newtop = 0;
boolean _shouldsetpanelheight = false;
int _newsvheight = 0;
int step35;
int limit35;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 170;BA.debugLine="Dim sd As StateListDrawable";
_sd = new anywheresoftware.b4a.objects.drawable.StateListDrawable();
 //BA.debugLineNum = 171;BA.debugLine="If Not(Pnl.Background Is StateListDrawable) Then";
if (true) break;

case 1:
//if
this.state = 6;
if (parent.__c.Not(_pnl.getBackground() instanceof android.graphics.drawable.StateListDrawable)) { 
this.state = 3;
}else {
this.state = 5;
}if (true) break;

case 3:
//C
this.state = 6;
 //BA.debugLineNum = 172;BA.debugLine="sd.Initialize";
_sd.Initialize();
 //BA.debugLineNum = 173;BA.debugLine="sd.AddState(sd.State_Pressed, PressedDrawable)";
_sd.AddState(_sd.State_Pressed,(android.graphics.drawable.Drawable)(parent._presseddrawable.getObject()));
 //BA.debugLineNum = 174;BA.debugLine="sd.AddCatchAllState(Pnl.Background)";
_sd.AddCatchAllState(_pnl.getBackground());
 if (true) break;

case 5:
//C
this.state = 6;
 //BA.debugLineNum = 176;BA.debugLine="sd = Pnl.Background";
_sd = (anywheresoftware.b4a.objects.drawable.StateListDrawable) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.drawable.StateListDrawable(), (android.graphics.drawable.StateListDrawable)(_pnl.getBackground()));
 if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 180;BA.debugLine="Dim p As Panel";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 181;BA.debugLine="p.Initialize(\"panel\")";
_p.Initialize(ba,"panel");
 //BA.debugLineNum = 182;BA.debugLine="p.Background = sd";
_p.setBackground((android.graphics.drawable.Drawable)(_sd.getObject()));
 //BA.debugLineNum = 183;BA.debugLine="Dim cd As ColorDrawable";
_cd = new anywheresoftware.b4a.objects.drawable.ColorDrawable();
 //BA.debugLineNum = 184;BA.debugLine="cd.Initialize(Colors.Transparent, 0)";
_cd.Initialize(parent.__c.Colors.Transparent,(int) (0));
 //BA.debugLineNum = 185;BA.debugLine="Pnl.Background = cd";
_pnl.setBackground((android.graphics.drawable.Drawable)(_cd.getObject()));
 //BA.debugLineNum = 186;BA.debugLine="p.AddView(Pnl, 0, 0, sv.Width, ItemHeight)";
_p.AddView((android.view.View)(_pnl.getObject()),(int) (0),(int) (0),parent._sv.getWidth(),_itemheight);
 //BA.debugLineNum = 187;BA.debugLine="p.Tag = Index";
_p.setTag((Object)(_index));
 //BA.debugLineNum = 188;BA.debugLine="Dim IncludeDividierHeight As Int";
_includedividierheight = 0;
 //BA.debugLineNum = 189;BA.debugLine="If InitialHeight = 0 Then IncludeDividierHeight =";
if (true) break;

case 7:
//if
this.state = 14;
if (_initialheight==0) { 
this.state = 9;
;}
else {
this.state = 11;
;}if (true) break;

case 9:
//C
this.state = 14;
_includedividierheight = (int) (parent._dividerheight);
if (true) break;

case 11:
//C
this.state = 14;
_includedividierheight = (int) (0);
if (true) break;

case 14:
//C
this.state = 15;
;
 //BA.debugLineNum = 191;BA.debugLine="If Index = items.Size And InitialHeight = 0 Then";
if (true) break;

case 15:
//if
this.state = 50;
if (_index==parent._items.getSize() && _initialheight==0) { 
this.state = 17;
}else {
this.state = 27;
}if (true) break;

case 17:
//C
this.state = 18;
 //BA.debugLineNum = 192;BA.debugLine="items.Add(Value)";
parent._items.Add(_value);
 //BA.debugLineNum = 193;BA.debugLine="panels.Add(p)";
parent._panels.Add((Object)(_p.getObject()));
 //BA.debugLineNum = 194;BA.debugLine="heights.Add(ItemHeight)";
parent._heights.Add((Object)(_itemheight));
 //BA.debugLineNum = 195;BA.debugLine="Dim top As Int";
_top = 0;
 //BA.debugLineNum = 196;BA.debugLine="If Index = 0 Then top = dividerHeight Else top =";
if (true) break;

case 18:
//if
this.state = 25;
if (_index==0) { 
this.state = 20;
;}
else {
this.state = 22;
;}if (true) break;

case 20:
//C
this.state = 25;
_top = (int) (parent._dividerheight);
if (true) break;

case 22:
//C
this.state = 25;
_top = parent._sv.getPanel().getHeight();
if (true) break;

case 25:
//C
this.state = 50;
;
 //BA.debugLineNum = 197;BA.debugLine="sv.Panel.AddView(p, 0, top, sv.Width, ItemHeight";
parent._sv.getPanel().AddView((android.view.View)(_p.getObject()),(int) (0),_top,parent._sv.getWidth(),_itemheight);
 if (true) break;

case 27:
//C
this.state = 28;
 //BA.debugLineNum = 199;BA.debugLine="Dim top As Int";
_top = 0;
 //BA.debugLineNum = 200;BA.debugLine="If Index = 0 Then";
if (true) break;

case 28:
//if
this.state = 33;
if (_index==0) { 
this.state = 30;
}else {
this.state = 32;
}if (true) break;

case 30:
//C
this.state = 33;
 //BA.debugLineNum = 201;BA.debugLine="top = dividerHeight";
_top = (int) (parent._dividerheight);
 if (true) break;

case 32:
//C
this.state = 33;
 //BA.debugLineNum = 203;BA.debugLine="Dim previousPanel As Panel = panels.Get(Index -";
_previouspanel = new anywheresoftware.b4a.objects.PanelWrapper();
_previouspanel = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(parent._panels.Get((int) (_index-1))));
 //BA.debugLineNum = 204;BA.debugLine="top = previousPanel.top + heights.Get(Index - 1";
_top = (int) (_previouspanel.getTop()+(double)(BA.ObjectToNumber(parent._heights.Get((int) (_index-1))))+parent._dividerheight);
 if (true) break;

case 33:
//C
this.state = 34;
;
 //BA.debugLineNum = 206;BA.debugLine="Dim p2 As Panel";
_p2 = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 207;BA.debugLine="For i = Index To panels.Size - 1";
if (true) break;

case 34:
//for
this.state = 43;
step35 = 1;
limit35 = (int) (parent._panels.getSize()-1);
_i = _index ;
this.state = 65;
if (true) break;

case 65:
//C
this.state = 43;
if ((step35 > 0 && _i <= limit35) || (step35 < 0 && _i >= limit35)) this.state = 36;
if (true) break;

case 66:
//C
this.state = 65;
_i = ((int)(0 + _i + step35)) ;
if (true) break;

case 36:
//C
this.state = 37;
 //BA.debugLineNum = 208;BA.debugLine="p2 = panels.Get(i)";
_p2 = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(parent._panels.Get(_i)));
 //BA.debugLineNum = 209;BA.debugLine="Dim NewTop As Int = p2.top + ItemHeight - Initi";
_newtop = (int) (_p2.getTop()+_itemheight-_initialheight+_includedividierheight);
 //BA.debugLineNum = 210;BA.debugLine="If  Min(NewTop, p2.Top) - sv.ScrollPosition < s";
if (true) break;

case 37:
//if
this.state = 42;
if (parent.__c.Min(_newtop,_p2.getTop())-parent._sv.getScrollPosition()<parent._sv.getHeight()) { 
this.state = 39;
}else {
this.state = 41;
}if (true) break;

case 39:
//C
this.state = 42;
 //BA.debugLineNum = 211;BA.debugLine="p2.SetLayoutAnimated(AnimationDuration, 0, New";
_p2.SetLayoutAnimated(parent._animationduration,(int) (0),_newtop,_p2.getWidth(),(int)(BA.ObjectToNumber(parent._heights.Get(_i))));
 if (true) break;

case 41:
//C
this.state = 42;
 //BA.debugLineNum = 213;BA.debugLine="p2.top = NewTop";
_p2.setTop(_newtop);
 if (true) break;

case 42:
//C
this.state = 66;
;
 //BA.debugLineNum = 215;BA.debugLine="p2.Tag = i + 1";
_p2.setTag((Object)(_i+1));
 if (true) break;
if (true) break;

case 43:
//C
this.state = 44;
;
 //BA.debugLineNum = 217;BA.debugLine="items.InsertAt(Index, Value)";
parent._items.InsertAt(_index,_value);
 //BA.debugLineNum = 218;BA.debugLine="panels.InsertAt(Index, p)";
parent._panels.InsertAt(_index,(Object)(_p.getObject()));
 //BA.debugLineNum = 219;BA.debugLine="heights.InsertAt(Index, ItemHeight)";
parent._heights.InsertAt(_index,(Object)(_itemheight));
 //BA.debugLineNum = 220;BA.debugLine="Dim ShouldSetPanelHeight As Boolean";
_shouldsetpanelheight = false;
 //BA.debugLineNum = 221;BA.debugLine="If InitialHeight > ItemHeight Then";
if (true) break;

case 44:
//if
this.state = 49;
if (_initialheight>_itemheight) { 
this.state = 46;
}else {
this.state = 48;
}if (true) break;

case 46:
//C
this.state = 49;
 //BA.debugLineNum = 222;BA.debugLine="sv.Panel.AddView(p, 0, top, sv.Width, InitialHe";
parent._sv.getPanel().AddView((android.view.View)(_p.getObject()),(int) (0),_top,parent._sv.getWidth(),_initialheight);
 //BA.debugLineNum = 223;BA.debugLine="Pnl.Height = InitialHeight";
_pnl.setHeight(_initialheight);
 //BA.debugLineNum = 224;BA.debugLine="ShouldSetPanelHeight = True";
_shouldsetpanelheight = parent.__c.True;
 if (true) break;

case 48:
//C
this.state = 49;
 //BA.debugLineNum = 226;BA.debugLine="sv.Panel.AddView(p, 0, top, sv.Width, ItemHeigh";
parent._sv.getPanel().AddView((android.view.View)(_p.getObject()),(int) (0),_top,parent._sv.getWidth(),_itemheight);
 if (true) break;

case 49:
//C
this.state = 50;
;
 //BA.debugLineNum = 229;BA.debugLine="p.SendToBack";
_p.SendToBack();
 if (true) break;

case 50:
//C
this.state = 51;
;
 //BA.debugLineNum = 231;BA.debugLine="Dim NewSvHeight As Int = sv.Panel.Height + ItemHe";
_newsvheight = (int) (parent._sv.getPanel().getHeight()+_itemheight-_initialheight+_includedividierheight);
 //BA.debugLineNum = 232;BA.debugLine="sv.Panel.Height = NewSvHeight";
parent._sv.getPanel().setHeight(_newsvheight);
 //BA.debugLineNum = 233;BA.debugLine="If items.Size = 1 Then sv.Panel.Height = sv.Panel";
if (true) break;

case 51:
//if
this.state = 56;
if (parent._items.getSize()==1) { 
this.state = 53;
;}if (true) break;

case 53:
//C
this.state = 56;
parent._sv.getPanel().setHeight((int) (parent._sv.getPanel().getHeight()+_includedividierheight));
if (true) break;

case 56:
//C
this.state = 57;
;
 //BA.debugLineNum = 234;BA.debugLine="If ShouldSetPanelHeight Then";
if (true) break;

case 57:
//if
this.state = 64;
if (_shouldsetpanelheight) { 
this.state = 59;
}if (true) break;

case 59:
//C
this.state = 60;
 //BA.debugLineNum = 235;BA.debugLine="Sleep(AnimationDuration)";
parent.__c.Sleep(ba,this,parent._animationduration);
this.state = 67;
return;
case 67:
//C
this.state = 60;
;
 //BA.debugLineNum = 236;BA.debugLine="If p.Parent <> Null Then";
if (true) break;

case 60:
//if
this.state = 63;
if (_p.getParent()!= null) { 
this.state = 62;
}if (true) break;

case 62:
//C
this.state = 63;
 //BA.debugLineNum = 238;BA.debugLine="p.Height = ItemHeight";
_p.setHeight(_itemheight);
 //BA.debugLineNum = 239;BA.debugLine="Pnl.Height = ItemHeight";
_pnl.setHeight(_itemheight);
 if (true) break;

case 63:
//C
this.state = 64;
;
 if (true) break;

case 64:
//C
this.state = -1;
;
 //BA.debugLineNum = 242;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public String  _insertattextitem(int _index,Object _text,Object _value) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _pnl = null;
anywheresoftware.b4a.objects.LabelWrapper _lbl = null;
int _minheight = 0;
 //BA.debugLineNum = 121;BA.debugLine="Public Sub InsertAtTextItem(Index As Int, Text As";
 //BA.debugLineNum = 122;BA.debugLine="Dim pnl As Panel";
_pnl = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 123;BA.debugLine="pnl.Initialize(\"\")";
_pnl.Initialize(ba,"");
 //BA.debugLineNum = 124;BA.debugLine="Dim lbl As Label";
_lbl = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 125;BA.debugLine="lbl.Initialize(\"\")";
_lbl.Initialize(ba,"");
 //BA.debugLineNum = 126;BA.debugLine="lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gra";
_lbl.setGravity(__c.Bit.Or(__c.Gravity.CENTER_VERTICAL,__c.Gravity.LEFT));
 //BA.debugLineNum = 127;BA.debugLine="pnl.AddView(lbl, 5dip, 2dip, sv.Width - 5dip, 20d";
_pnl.AddView((android.view.View)(_lbl.getObject()),__c.DipToCurrent((int) (5)),__c.DipToCurrent((int) (2)),(int) (_sv.getWidth()-__c.DipToCurrent((int) (5))),__c.DipToCurrent((int) (20)));
 //BA.debugLineNum = 128;BA.debugLine="lbl.Text = Text";
_lbl.setText(BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 129;BA.debugLine="lbl.TextSize = DefaultTextSize";
_lbl.setTextSize((float) (_defaulttextsize));
 //BA.debugLineNum = 130;BA.debugLine="lbl.TextColor = DefaultTextColor";
_lbl.setTextColor(_defaulttextcolor);
 //BA.debugLineNum = 131;BA.debugLine="If DefaultTextBackground <> Null Then";
if (_defaulttextbackground!= null) { 
 //BA.debugLineNum = 132;BA.debugLine="pnl.Background = DefaultTextBackground";
_pnl.setBackground((android.graphics.drawable.Drawable)(_defaulttextbackground));
 }else {
 //BA.debugLineNum = 134;BA.debugLine="pnl.Color = DefaultTextBackgroundColor";
_pnl.setColor(_defaulttextbackgroundcolor);
 };
 //BA.debugLineNum = 136;BA.debugLine="Dim minHeight As Int = su.MeasureMultilineTextHei";
_minheight = _su.MeasureMultilineTextHeight((android.widget.TextView)(_lbl.getObject()),BA.ObjectToCharSequence(_text));
 //BA.debugLineNum = 137;BA.debugLine="lbl.Height = Max(50dip, minHeight)";
_lbl.setHeight((int) (__c.Max(__c.DipToCurrent((int) (50)),_minheight)));
 //BA.debugLineNum = 138;BA.debugLine="InsertAt(Index, pnl, lbl.Height + 2dip, Value)";
_insertat(_index,_pnl,(int) (_lbl.getHeight()+__c.DipToCurrent((int) (2))),_value);
 //BA.debugLineNum = 139;BA.debugLine="End Sub";
return "";
}
public String  _jumptoitem(int _index) throws Exception{
int _top = 0;
int _i = 0;
 //BA.debugLineNum = 251;BA.debugLine="Public Sub JumpToItem(Index As Int)";
 //BA.debugLineNum = 252;BA.debugLine="Dim top As Int";
_top = 0;
 //BA.debugLineNum = 253;BA.debugLine="For i = 0 To Min(Index - 1, items.Size - 1)";
{
final int step2 = 1;
final int limit2 = (int) (__c.Min(_index-1,_items.getSize()-1));
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 254;BA.debugLine="top = top + heights.Get(i) + dividerHeight";
_top = (int) (_top+(double)(BA.ObjectToNumber(_heights.Get(_i)))+_dividerheight);
 }
};
 //BA.debugLineNum = 256;BA.debugLine="sv.ScrollToNow(top)";
_sv.ScrollToNow(_top);
 //BA.debugLineNum = 257;BA.debugLine="End Sub";
return "";
}
public String  _panel_click() throws Exception{
anywheresoftware.b4a.objects.ConcreteViewWrapper _v = null;
 //BA.debugLineNum = 259;BA.debugLine="Private Sub Panel_Click";
 //BA.debugLineNum = 260;BA.debugLine="If SubExists(CallBack, EventName & \"_ItemClick\")";
if (__c.SubExists(ba,_callback,_eventname+"_ItemClick")) { 
 //BA.debugLineNum = 261;BA.debugLine="Dim v As View";
_v = new anywheresoftware.b4a.objects.ConcreteViewWrapper();
 //BA.debugLineNum = 262;BA.debugLine="v = Sender";
_v = (anywheresoftware.b4a.objects.ConcreteViewWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.ConcreteViewWrapper(), (android.view.View)(__c.Sender(ba)));
 //BA.debugLineNum = 263;BA.debugLine="CallSub3(CallBack, EventName & \"_ItemClick\", v.T";
__c.CallSubNew3(ba,_callback,_eventname+"_ItemClick",_v.getTag(),_items.Get((int)(BA.ObjectToNumber(_v.getTag()))));
 };
 //BA.debugLineNum = 265;BA.debugLine="End Sub";
return "";
}
public String  _removeat(int _index) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _removepanel = null;
anywheresoftware.b4a.objects.PanelWrapper _p = null;
int _i = 0;
int _newtop = 0;
 //BA.debugLineNum = 97;BA.debugLine="Public Sub RemoveAt(Index As Int)";
 //BA.debugLineNum = 98;BA.debugLine="Dim removePanel, p As Panel";
_removepanel = new anywheresoftware.b4a.objects.PanelWrapper();
_p = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 99;BA.debugLine="removePanel = panels.Get(Index)";
_removepanel = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_panels.Get(_index)));
 //BA.debugLineNum = 100;BA.debugLine="For i = Index + 1 To items.Size - 1";
{
final int step3 = 1;
final int limit3 = (int) (_items.getSize()-1);
_i = (int) (_index+1) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 101;BA.debugLine="p = panels.Get(i)";
_p = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_panels.Get(_i)));
 //BA.debugLineNum = 102;BA.debugLine="p.Tag = i - 1";
_p.setTag((Object)(_i-1));
 //BA.debugLineNum = 103;BA.debugLine="Dim NewTop As Int = p.Top - heights.Get(Index) -";
_newtop = (int) (_p.getTop()-(double)(BA.ObjectToNumber(_heights.Get(_index)))-_dividerheight);
 //BA.debugLineNum = 104;BA.debugLine="p.top = NewTop";
_p.setTop(_newtop);
 }
};
 //BA.debugLineNum = 106;BA.debugLine="sv.Panel.Height = sv.Panel.Height - heights.Get(I";
_sv.getPanel().setHeight((int) (_sv.getPanel().getHeight()-(double)(BA.ObjectToNumber(_heights.Get(_index)))-_dividerheight));
 //BA.debugLineNum = 107;BA.debugLine="items.RemoveAt(Index)";
_items.RemoveAt(_index);
 //BA.debugLineNum = 108;BA.debugLine="panels.RemoveAt(Index)";
_panels.RemoveAt(_index);
 //BA.debugLineNum = 109;BA.debugLine="heights.RemoveAt(Index)";
_heights.RemoveAt(_index);
 //BA.debugLineNum = 110;BA.debugLine="removePanel.RemoveView";
_removepanel.RemoveView();
 //BA.debugLineNum = 111;BA.debugLine="End Sub";
return "";
}
public String  _replaceat(int _index,anywheresoftware.b4a.objects.PanelWrapper _pnl,int _itemheight,Object _value) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _removepanel = null;
int _height = 0;
 //BA.debugLineNum = 153;BA.debugLine="Public Sub ReplaceAt(Index As Int, pnl As Panel, I";
 //BA.debugLineNum = 154;BA.debugLine="Dim removePanel As Panel = panels.Get(Index)";
_removepanel = new anywheresoftware.b4a.objects.PanelWrapper();
_removepanel = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_panels.Get(_index)));
 //BA.debugLineNum = 155;BA.debugLine="Dim height As Int = heights.Get(Index)";
_height = (int)(BA.ObjectToNumber(_heights.Get(_index)));
 //BA.debugLineNum = 156;BA.debugLine="items.RemoveAt(Index)";
_items.RemoveAt(_index);
 //BA.debugLineNum = 157;BA.debugLine="panels.RemoveAt(Index)";
_panels.RemoveAt(_index);
 //BA.debugLineNum = 158;BA.debugLine="heights.RemoveAt(Index)";
_heights.RemoveAt(_index);
 //BA.debugLineNum = 159;BA.debugLine="removePanel.RemoveView";
_removepanel.RemoveView();
 //BA.debugLineNum = 160;BA.debugLine="InsertAtImpl(Index, pnl, ItemHeight, Value, heigh";
_insertatimpl(_index,_pnl,_itemheight,_value,_height);
 //BA.debugLineNum = 161;BA.debugLine="End Sub";
return "";
}
public String  _replacebasepanelwithview(anywheresoftware.b4a.objects.PanelWrapper _base,anywheresoftware.b4a.objects.ConcreteViewWrapper _view) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _parent = null;
 //BA.debugLineNum = 59;BA.debugLine="Private Sub ReplaceBasePanelWithView(base As Panel";
 //BA.debugLineNum = 60;BA.debugLine="Dim parent As Panel = base.Parent";
_parent = new anywheresoftware.b4a.objects.PanelWrapper();
_parent = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_base.getParent()));
 //BA.debugLineNum = 61;BA.debugLine="parent.AddView(view, base.Left, base.Top, base.Wi";
_parent.AddView((android.view.View)(_view.getObject()),_base.getLeft(),_base.getTop(),_base.getWidth(),_base.getHeight());
 //BA.debugLineNum = 62;BA.debugLine="base.RemoveView";
_base.RemoveView();
 //BA.debugLineNum = 63;BA.debugLine="End Sub";
return "";
}
public String  _resizeitem(int _index,int _itemheight) throws Exception{
anywheresoftware.b4a.objects.PanelWrapper _p = null;
Object _value = null;
anywheresoftware.b4a.objects.PanelWrapper _parent = null;
 //BA.debugLineNum = 142;BA.debugLine="Public Sub ResizeItem(Index As Int, ItemHeight As";
 //BA.debugLineNum = 143;BA.debugLine="Dim p As Panel = GetPanel(Index)";
_p = new anywheresoftware.b4a.objects.PanelWrapper();
_p = _getpanel(_index);
 //BA.debugLineNum = 144;BA.debugLine="Dim value As Object = items.Get(Index)";
_value = _items.Get(_index);
 //BA.debugLineNum = 145;BA.debugLine="Dim parent As Panel = p.Parent";
_parent = new anywheresoftware.b4a.objects.PanelWrapper();
_parent = (anywheresoftware.b4a.objects.PanelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.PanelWrapper(), (android.view.ViewGroup)(_p.getParent()));
 //BA.debugLineNum = 146;BA.debugLine="p.Background = parent.Background";
_p.setBackground(_parent.getBackground());
 //BA.debugLineNum = 147;BA.debugLine="p.RemoveView";
_p.RemoveView();
 //BA.debugLineNum = 148;BA.debugLine="ReplaceAt(Index, p, ItemHeight, value)";
_replaceat(_index,_p,_itemheight,_value);
 //BA.debugLineNum = 149;BA.debugLine="End Sub";
return "";
}
public Object callSub(String sub, Object sender, Object[] args) throws Exception {
BA.senderHolder.set(sender);
return BA.SubDelegator.SubNotFound;
}
}
