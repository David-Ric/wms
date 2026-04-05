B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Activity
Version=7.8
@EndOfDesignText@
Sub Process_Globals
End Sub

Sub Globals
	Private sv As ScrollView
	Private txtApi As EditText
	Private txtToken As EditText
	Private txtClientId As EditText
	Private txtSecret As EditText
	Private txtPin As EditText
	Private btnSalvar As Button
	Private btnCancelar As Button
End Sub

Sub Activity_Create(FirstTime As Boolean)
	Activity.Color = Colors.White
	sv.Initialize(1000dip)
	Activity.AddView(sv, 0, 0, Activity.Width, Activity.Height)
	Dim p As Panel
	p.Initialize("")
	sv.Panel.AddView(p, 0, 0, Activity.Width, 600dip)
	Dim pad As Int = 12dip
	Dim labH As Int = 24dip
	Dim etH As Int = 44dip
	Dim y As Int = pad
	Dim w As Int = Activity.Width - 2 * pad
	Dim lApi As Label
	lApi.Initialize("")
	lApi.Text = "API Base URL"
	p.AddView(lApi, pad, y, w, labH)
	y = y + labH + 2dip
	txtApi.Initialize("txtApi")
	txtApi.SingleLine = True
	p.AddView(txtApi, pad, y, w, etH)
	y = y + etH + pad
	Dim lTok As Label
	lTok.Initialize("")
	lTok.Text = "X-Token"
	p.AddView(lTok, pad, y, w, labH)
	y = y + labH + 2dip
	txtToken.Initialize("txtToken")
	txtToken.SingleLine = True
	p.AddView(txtToken, pad, y, w, etH)
	y = y + etH + pad
	Dim lId As Label
	lId.Initialize("")
	lId.Text = "Client Id"
	p.AddView(lId, pad, y, w, labH)
	y = y + labH + 2dip
	txtClientId.Initialize("txtClientId")
	txtClientId.SingleLine = True
	p.AddView(txtClientId, pad, y, w, etH)
	y = y + etH + pad
	Dim lSec As Label
	lSec.Initialize("")
	lSec.Text = "Client Secret"
	p.AddView(lSec, pad, y, w, labH)
	y = y + labH + 2dip
	txtSecret.Initialize("txtSecret")
	txtSecret.PasswordMode = True
	txtSecret.SingleLine = True
	p.AddView(txtSecret, pad, y, w, etH)
	y = y + etH + pad
	Dim lPin As Label
	lPin.Initialize("")
	lPin.Text = "PIN de Acesso (ACESS_CONFIG)"
	p.AddView(lPin, pad, y, w, labH)
	y = y + labH + 2dip
	txtPin.Initialize("txtPin")
	txtPin.SingleLine = True
	txtPin.InputType = txtPin.INPUT_TYPE_NUMBERS
	p.AddView(txtPin, pad, y, w, etH)
	y = y + etH + 2dip
	btnSalvar.Initialize("btnSalvar")
	btnSalvar.Text = "Salvar"
	p.AddView(btnSalvar, pad, y, (w - pad) / 2, 46dip)
	btnCancelar.Initialize("btnCancelar")
	btnCancelar.Text = "Cancelar"
	p.AddView(btnCancelar, pad + (w - pad) / 2 + pad, y, (w - pad) / 2, 46dip)
	y = y + 46dip + pad
	p.Height = y
	CarregarValores
End Sub

Sub Activity_Resume
End Sub

Sub Activity_Pause (UserClosed As Boolean)
End Sub

Private Sub CarregarValores
	Dim iniFile As String = "conexao.ini"
	If File.Exists(File.DirInternal, iniFile) = False Then
		Dim template As String = _
			"APIBASEURL=https://api.sankhya.com.br" & CRLF & _
			"XTOKEN=" & CRLF & _
			"CLIENTID=" & CRLF & _
			"CLIENTSECRET=" & CRLF & _
			"ACESS_CONFIG=" & CRLF
		File.WriteString(File.DirInternal, iniFile, template)
	End If
	Dim raw As String = File.ReadString(File.DirInternal, iniFile)
	Dim lines() As String = Regex.Split("[\r\n]+", raw)
	For Each ln As String In lines
		Dim l As String = ln.Trim
		If l.Length = 0 Then Continue
		If l.StartsWith("#") Or l.StartsWith(";") Then Continue
		Dim p As Int = l.IndexOf("=")
		If p <= 0 Then Continue
		Dim k As String = l.SubString2(0, p).Trim.ToUpperCase
		Dim v As String = l.SubString(p + 1).Trim
		Select k
			Case "APIBASEURL"
				txtApi.Text = v
			Case "XTOKEN"
				txtToken.Text = v
			Case "CLIENTID"
				txtClientId.Text = v
			Case "CLIENTSECRET"
				txtSecret.Text = v
			Case "ACESS_CONFIG"
				txtPin.Text = v
		End Select
	Next
End Sub

Private Sub btnSalvar_Click
	Dim api As String = txtApi.Text.Trim
	Dim xt As String = txtToken.Text.Trim
	Dim cid As String = txtClientId.Text.Trim
	Dim sec As String = txtSecret.Text.Trim
	Dim pin As String = txtPin.Text.Trim
	If api = "" Then api = "https://api.sankhya.com.br"
	Dim sb As StringBuilder
	sb.Initialize
	sb.Append("APIBASEURL=").Append(api).Append(CRLF)
	sb.Append("XTOKEN=").Append(xt).Append(CRLF)
	sb.Append("CLIENTID=").Append(cid).Append(CRLF)
	sb.Append("CLIENTSECRET=").Append(sec).Append(CRLF)
	sb.Append("ACESS_CONFIG=").Append(pin).Append(CRLF)
	File.WriteString(File.DirInternal, "conexao.ini", sb.ToString)
	ToastMessageShow("Salvo.", False)
	Activity.Finish
End Sub

Private Sub btnCancelar_Click
	Activity.Finish
End Sub
