Group=Default Group
ModulesStructureVersion=1
Type=Activity
Version=7.8
@EndOfDesignText@
#Region  Activity Attributes 
	#FullScreen: False
	#IncludeTitle: False
#End Region

Sub Process_Globals
	'These global variables will be declared once when the application starts.
	'These variables can be accessed from all modules.

End Sub

Sub Globals
	Private lblVersao As Label
	Private lblTitulo As Label
	Private imgLogo As ImageView
	
	Private btnSair As Panel
	Private btnConferencia As Panel
	Private btnSeparacao As Panel
	Private btnAprovacoes As Panel
	Private pnlAprov As Panel
	Private lblAprovHeader As Label
	Private btnAprovVoltar As Button
	Private btnAprovRealizadas As Button
	Private btnCfgMain As Label
	Private pnlPeriod As Panel
	Private edtDtIni As EditText
	Private edtDtFim As EditText
	Private lblPickIni As Label
	Private lblPickFim As Label
	Private chkAtivo As CheckBox
	Private btnAprovadores As Button
	Private btnPeriodSalvar As Button
	Private btnPeriodCancelar As Button
	Private dtPickTarget As EditText
	Private ddPick As DateDialog
	Private tdPick As TimeDialog
	Private pnlAprovadores As Panel
	Private clvAprovadores As CustomListView
	Private btnAprovadoresVoltar As Button
	Private btnAprovadoresNovo As Button
	Private edtAprovadorNome As EditText
	Private btnAprovadoresSalvar As Button
	Private aprovNomeCol As String
	Private clvAprov As CustomListView
	Private confKeyCol As String
	Private Fun As funcao
	Private aprovShowApproved As Boolean
End Sub

Sub Activity_Create(FirstTime As Boolean)
	If File.Exists(File.DirAssets, "backalyneweb.jpg") Then
		Activity.SetBackgroundImage(LoadBitmap(File.DirAssets, "backalyneweb.jpg"))
	Else
		Activity.Color = Colors.White
	End If
	
	Dim overlay As Panel
	overlay.Initialize("")
	overlay.Color = Colors.ARGB(165, 255, 255, 255)
	Activity.AddView(overlay, 0, 0, Activity.Width, Activity.Height)
	
	Dim margin As Int = 16dip
	Dim headerH As Int = 70dip
	Dim topCards As Int = headerH + 18dip
	Dim gap As Int = 12dip
	
	imgLogo.Initialize("")
	If File.Exists(File.DirAssets, "logoalyne.png") Then
		imgLogo.Bitmap = LoadBitmapResize(File.DirAssets, "logoalyne.png", 48dip, 48dip, True)
	Else If File.Exists(File.DirAssets, "logoalynebranco.png") Then
		imgLogo.Bitmap = LoadBitmapResize(File.DirAssets, "logoalynebranco.png", 48dip, 48dip, True)
	Else If File.Exists(File.DirAssets, "logo.png") Then
		imgLogo.Bitmap = LoadBitmapResize(File.DirAssets, "logo.png", 48dip, 48dip, True)
	End If
	overlay.AddView(imgLogo, margin, 10dip, 48dip, 48dip)
	
	lblTitulo.Initialize("")
	lblTitulo.Text = "WMS"
	lblTitulo.TextColor = Colors.Black
	lblTitulo.TextSize = 20
	lblTitulo.Typeface = Typeface.DEFAULT_BOLD
	lblTitulo.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICAL
	overlay.AddView(lblTitulo, margin + 56dip, 10dip, Activity.Width - (margin + 56dip) - margin, 48dip)
	
	lblVersao.Initialize("")
	lblVersao.Text = "v-" & Application.VersionName
	lblVersao.TextColor = Colors.Black
	lblVersao.TextSize = 14
	lblVersao.Gravity = Gravity.RIGHT + Gravity.CENTER_VERTICAL
	overlay.AddView(lblVersao, margin, 40dip, Activity.Width - margin * 2, 24dip)
	
	Dim cardH As Int = 120dip
	
	If Main.AppMode = "APROV" Then
		Dim cardW As Int = Activity.Width - margin * 2
		btnAprovacoes.Initialize("btnAprovacoes")
		Dim cdAprov As ColorDrawable
		cdAprov.Initialize2(Colors.White, 14dip, 2dip, Colors.RGB(220, 220, 220))
		btnAprovacoes.Background = cdAprov
		overlay.AddView(btnAprovacoes, margin, topCards, cardW, cardH)
		
		Dim icoAp As Label
		icoAp.Initialize("")
		icoAp.Typeface = Typeface.FONTAWESOME
		icoAp.Text = ""
		icoAp.TextColor = Colors.RGB(40, 40, 40)
		icoAp.TextSize = 34
		icoAp.Gravity = Gravity.CENTER
		icoAp.Enabled = False
		btnAprovacoes.AddView(icoAp, 0, 10dip, cardW, 50dip)
		
		Dim txtAp As Label
		txtAp.Initialize("")
		txtAp.Text = "APROVAÇÕES"
		txtAp.TextColor = Colors.Black
		txtAp.TextSize = 16
		txtAp.Typeface = Typeface.DEFAULT_BOLD
		txtAp.Gravity = Gravity.CENTER
		txtAp.Enabled = False
		btnAprovacoes.AddView(txtAp, 0, 62dip, cardW, 44dip)
	Else
		Dim cardW As Int = (Activity.Width - margin * 2 - gap) / 2
		
		btnSeparacao.Initialize("btnSeparacao")
		Dim cdSep As ColorDrawable
		cdSep.Initialize2(Colors.White, 14dip, 2dip, Colors.RGB(220, 220, 220))
		btnSeparacao.Background = cdSep
		overlay.AddView(btnSeparacao, margin, topCards, cardW, cardH)
		
		Dim icoSep As Label
		icoSep.Initialize("")
		icoSep.Typeface = Typeface.FONTAWESOME
		icoSep.Text = ""
		icoSep.TextColor = Colors.RGB(40, 40, 40)
		icoSep.TextSize = 34
		icoSep.Gravity = Gravity.CENTER
		icoSep.Enabled = False
		btnSeparacao.AddView(icoSep, 0, 10dip, cardW, 50dip)
		
		Dim txtSep As Label
		txtSep.Initialize("")
		txtSep.Text = "SEPARAÇÃO"
		txtSep.TextColor = Colors.Black
		txtSep.TextSize = 16
		txtSep.Typeface = Typeface.DEFAULT_BOLD
		txtSep.Gravity = Gravity.CENTER
		txtSep.Enabled = False
		btnSeparacao.AddView(txtSep, 0, 62dip, cardW, 44dip)
		
		btnConferencia.Initialize("btnConferencia")
		Dim cdTrf As ColorDrawable
		cdTrf.Initialize2(Colors.White, 14dip, 2dip, Colors.RGB(220, 220, 220))
		btnConferencia.Background = cdTrf
		overlay.AddView(btnConferencia, margin + cardW + gap, topCards, cardW, cardH)
		
		Dim icoTrf As Label
		icoTrf.Initialize("")
		icoTrf.Typeface = Typeface.FONTAWESOME
		icoTrf.Text = ""
		icoTrf.TextColor = Colors.RGB(40, 40, 40)
		icoTrf.TextSize = 34
		icoTrf.Gravity = Gravity.CENTER
		icoTrf.Enabled = False
		btnConferencia.AddView(icoTrf, 0, 10dip, cardW, 50dip)
		
		Dim txtTrf As Label
		txtTrf.Initialize("")
		txtTrf.Text = "CONFERÊNCIA"
		txtTrf.TextColor = Colors.Black
		txtTrf.TextSize = 16
		txtTrf.Typeface = Typeface.DEFAULT_BOLD
		txtTrf.Gravity = Gravity.CENTER
		txtTrf.Enabled = False
		btnConferencia.AddView(txtTrf, 0, 62dip, cardW, 44dip)
	End If
	
	Dim exitTop As Int = topCards + cardH + gap
	Dim exitH As Int = 74dip
	Dim exitW As Int = Activity.Width - margin * 2
	btnSair.Initialize("btnSair")
	Dim cdSair As ColorDrawable
	cdSair.Initialize2(Colors.RGB(42, 83, 161), 14dip, 0dip, Colors.RGB(42, 83, 161))
	btnSair.Background = cdSair
	overlay.AddView(btnSair, margin, exitTop, exitW, exitH)
	
	Dim icoSair As Label
	icoSair.Initialize("")
	icoSair.Typeface = Typeface.FONTAWESOME
	icoSair.Text = ""
	icoSair.TextColor = Colors.White
	icoSair.TextSize = 28
	icoSair.Gravity = Gravity.CENTER
	icoSair.Enabled = False
	btnSair.AddView(icoSair, 10dip, 0, 56dip, exitH)
	
	Dim txtSair As Label
	txtSair.Initialize("")
	txtSair.Text = "SAIR"
	txtSair.TextColor = Colors.White
	txtSair.TextSize = 18
	txtSair.Typeface = Typeface.DEFAULT_BOLD
	txtSair.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEFT
	txtSair.Enabled = False
	btnSair.AddView(txtSair, 74dip, 0, exitW - 84dip, exitH)
	
	If Main.AppMode = "APROV" Then
		btnCfgMain.Initialize("btnCfgMain")
		btnCfgMain.Typeface = Typeface.FONTAWESOME
		btnCfgMain.Text = ""
		btnCfgMain.TextColor = Colors.Black
		btnCfgMain.TextSize = 32
		btnCfgMain.Gravity = Gravity.CENTER
		btnCfgMain.Color = Colors.Transparent
		overlay.AddView(btnCfgMain, Activity.Width - margin - 44dip, exitTop + exitH + 20dip, 44dip, 44dip)
	End If
	
	atualizaUsuario
	
End Sub

Private Sub EnsureAprovPanel
	If pnlAprov.IsInitialized Then Return
	pnlAprov.Initialize("")
	pnlAprov.Color = Colors.White
	Activity.AddView(pnlAprov, 0, 0, 100%x, 100%y)
	
	Dim header As Panel
	header.Initialize("")
	header.Color = Colors.RGB(42, 83, 161)
	pnlAprov.AddView(header, 0, 0, 100%x, 64dip)
	
	lblAprovHeader.Initialize("")
	lblAprovHeader.Text = "Aprovações"
	lblAprovHeader.TextColor = Colors.White
	lblAprovHeader.TextSize = 20
	lblAprovHeader.Typeface = Typeface.DEFAULT_BOLD
	lblAprovHeader.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEFT
	header.AddView(lblAprovHeader, 14dip, 0, 100%x - 120dip, 64dip)
	
	btnAprovVoltar.Initialize("btnAprovVoltar")
	btnAprovVoltar.Text = "Voltar"
	btnAprovVoltar.TextColor = Colors.White
	Dim cdVoltar As ColorDrawable
	cdVoltar.Initialize2(Colors.Transparent, 8dip, 1dip, Colors.White)
	btnAprovVoltar.Background = cdVoltar
	header.AddView(btnAprovVoltar, 100%x - 96dip, 14dip, 82dip, 36dip)
	
	btnAprovRealizadas.Initialize("btnAprovRealizadas")
	btnAprovRealizadas.Text = "Ap. Realizadas"
	btnAprovRealizadas.TextColor = Colors.White
	Dim cdReal As ColorDrawable
	cdReal.Initialize2(Colors.Transparent, 8dip, 1dip, Colors.White)
	btnAprovRealizadas.Background = cdReal
	header.AddView(btnAprovRealizadas, 100%x - 196dip, 14dip, 96dip, 36dip)
	
	clvAprov.Initialize(Me, "clvAprov")
	pnlAprov.AddView(clvAprov.AsView, 0, 64dip, 100%x, 100%y - 64dip)
End Sub

Private Sub ShowAprovacoes
	EnsureAprovPanel
	aprovShowApproved = False
	pnlAprov.Visible = True
	pnlAprov.BringToFront
	CallSubDelayed(Me, "LoadAprovacoes")
End Sub

Sub btnAprovVoltar_Click
	If pnlAprov.IsInitialized Then pnlAprov.Visible = False
End Sub

Sub btnAprovRealizadas_Click
	EnsureAprovPanel
	aprovShowApproved = True
	pnlAprov.Visible = True
	pnlAprov.BringToFront
	CallSubDelayed(Me, "LoadAprovacoes")
End Sub

Sub btnCfgMain_Click
	ShowPeriodConfig
End Sub

Private Sub EnsurePeriodPanel
	If pnlPeriod.IsInitialized Then Return
	pnlPeriod.Initialize("")
	pnlPeriod.Color = Colors.White
	Dim pnlH As Int = 280dip
	Activity.AddView(pnlPeriod, 12dip, 90dip, 100%x - 24dip, pnlH)
	
	Dim t As Label
	t.Initialize("")
	t.Text = "Aprovação por Período"
	t.TextColor = Colors.Black
	t.TextSize = 18
	t.Typeface = Typeface.DEFAULT_BOLD
	t.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICAL
	pnlPeriod.AddView(t, 12dip, 10dip, pnlPeriod.Width - 24dip, 32dip)
	
	Dim tIni As Label
	tIni.Initialize("")
	tIni.Text = "Dt. Inicio"
	tIni.TextColor = Colors.RGB(110,110,110)
	tIni.TextSize = 12
	tIni.Typeface = Typeface.DEFAULT_BOLD
	pnlPeriod.AddView(tIni, 12dip, 50dip, pnlPeriod.Width - 24dip, 20dip)
	
	edtDtIni.Initialize("edtDtIni")
	edtDtIni.Text = ""
	edtDtIni.TextSize = 16
	Dim iconW As Int = 40dip
	Dim gapIcon As Int = 6dip
	Dim editW As Int = pnlPeriod.Width - 24dip - iconW - gapIcon
	pnlPeriod.AddView(edtDtIni, 12dip, 72dip, editW, 40dip)
	
	lblPickIni.Initialize("lblPickDt")
	lblPickIni.Typeface = Typeface.FONTAWESOME
	lblPickIni.Text = ""
	lblPickIni.TextColor = Colors.Black
	lblPickIni.TextSize = 22
	lblPickIni.Gravity = Gravity.CENTER
	lblPickIni.Tag = "INI"
	pnlPeriod.AddView(lblPickIni, 12dip + editW + gapIcon, 72dip, iconW, 40dip)
	
	Dim tFim As Label
	tFim.Initialize("")
	tFim.Text = "Dt. Fim"
	tFim.TextColor = Colors.RGB(110,110,110)
	tFim.TextSize = 12
	tFim.Typeface = Typeface.DEFAULT_BOLD
	pnlPeriod.AddView(tFim, 12dip, 118dip, pnlPeriod.Width - 24dip, 20dip)
	
	edtDtFim.Initialize("edtDtFim")
	edtDtFim.Text = ""
	edtDtFim.TextSize = 16
	pnlPeriod.AddView(edtDtFim, 12dip, 140dip, editW, 40dip)
	
	lblPickFim.Initialize("lblPickDt")
	lblPickFim.Typeface = Typeface.FONTAWESOME
	lblPickFim.Text = ""
	lblPickFim.TextColor = Colors.Black
	lblPickFim.TextSize = 22
	lblPickFim.Gravity = Gravity.CENTER
	lblPickFim.Tag = "FIM"
	pnlPeriod.AddView(lblPickFim, 12dip + editW + gapIcon, 140dip, iconW, 40dip)
	
	chkAtivo.Initialize("chkAtivo")
	chkAtivo.Text = "Ativo"
	chkAtivo.TextSize = 16
	pnlPeriod.AddView(chkAtivo, 12dip, 186dip, 120dip, 32dip)
	
	btnAprovadores.Initialize("btnAprovadores")
	btnAprovadores.Text = "Aprovadores"
	btnAprovadores.TextColor = Colors.White
	Dim cdApv As ColorDrawable
	cdApv.Initialize2(Colors.RGB(42,83,161), 10dip, 0dip, Colors.RGB(42,83,161))
	btnAprovadores.Background = cdApv
	pnlPeriod.AddView(btnAprovadores, 138dip, 186dip, 140dip, 32dip)
	
	btnPeriodSalvar.Initialize("btnPeriodSalvar")
	btnPeriodSalvar.Text = "Salvar"
	btnPeriodSalvar.TextColor = Colors.White
	Dim cdSalvar As ColorDrawable
	cdSalvar.Initialize2(Colors.RGB(42,83,161), 10dip, 0dip, Colors.RGB(42,83,161))
	btnPeriodSalvar.Background = cdSalvar
	Dim btnH As Int = 36dip
	Dim btnY As Int = pnlH - btnH - 10dip
	pnlPeriod.AddView(btnPeriodSalvar, pnlPeriod.Width - 210dip, btnY, 96dip, btnH)
	
	btnPeriodCancelar.Initialize("btnPeriodCancelar")
	btnPeriodCancelar.Text = "Cancelar"
	btnPeriodCancelar.TextColor = Colors.White
	Dim cdCancelar As ColorDrawable
	cdCancelar.Initialize2(Colors.RGB(120,120,120), 10dip, 0dip, Colors.RGB(120,120,120))
	btnPeriodCancelar.Background = cdCancelar
	pnlPeriod.AddView(btnPeriodCancelar, pnlPeriod.Width - 104dip, btnY, 96dip, btnH)
End Sub

Private Sub ShowPeriodConfig
	EnsurePeriodPanel
	Wait For (LoadPeriodConfig) Complete (ok As Boolean)
	pnlPeriod.Visible = True
	pnlPeriod.BringToFront
End Sub

Sub btnPeriodCancelar_Click
	If pnlPeriod.IsInitialized Then pnlPeriod.Visible = False
End Sub

Sub btnAprovadores_Click
	ShowAprovadoresPanel
End Sub

Private Sub Two(v As Int) As String
	If v < 10 Then Return "0" & v
	Return "" & v
End Sub

Private Sub TryParsePickerValue(raw As String) As Map
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("DT", DateTime.Now)
	out.Put("H", DateTime.GetHour(DateTime.Now))
	out.Put("M", DateTime.GetMinute(DateTime.Now))
	
	Dim s As String = ("" & raw).Trim
	If s = "" Then Return out
	
	Dim datePart As String = s
	Dim timePart As String = ""
	Dim parts() As String = Regex.Split("\\s+", s)
	If parts.Length >= 1 Then datePart = parts(0).Trim
	If parts.Length >= 2 Then timePart = parts(1).Trim
	
	Try
		Dim oldDf As String = DateTime.DateFormat
		DateTime.DateFormat = "dd/MM/yyyy"
		Dim dt As Long = DateTime.DateParse(datePart)
		DateTime.DateFormat = oldDf
		
		Dim hh As Int = 0
		Dim mm As Int = 0
		If timePart <> "" Then
			Dim t() As String = Regex.Split(":", timePart)
			If t.Length >= 1 And IsNumber(t(0)) Then hh = t(0)
			If t.Length >= 2 And IsNumber(t(1)) Then mm = t(1)
		End If
		
		out.Put("OK", True)
		out.Put("DT", dt)
		out.Put("H", hh)
		out.Put("M", mm)
		Return out
	Catch
		Return out
	End Try
End Sub

Sub lblPickDt_Click
	Dim l As Label
	l = Sender
	Dim which As String
	which = "" & l.Tag
	
	dtPickTarget = edtDtIni
	If which = "FIM" Then dtPickTarget = edtDtFim
	
	Dim p As Map = TryParsePickerValue(dtPickTarget.Text)
	If p.IsInitialized And p.GetDefault("OK", False) Then
		ddPick.DateTicks = p.Get("DT")
	Else
		ddPick.DateTicks = DateTime.Now
	End If
	Dim r1 As Int
	r1 = ddPick.Show("Selecione a Data", "Data", "OK", "", "Cancelar", Null)
	If r1 <> DialogResponse.POSITIVE Then Return
	
	tdPick.Is24Hours = True
	If p.IsInitialized And p.GetDefault("OK", False) Then
		tdPick.Hour = p.Get("H")
		tdPick.Minute = p.Get("M")
	Else
		tdPick.Hour = DateTime.GetHour(DateTime.Now)
		tdPick.Minute = DateTime.GetMinute(DateTime.Now)
	End If
	Dim r2 As Int
	r2 = tdPick.Show("Selecione a Hora", "Hora", "OK", "", "Cancelar", Null)
	If r2 <> DialogResponse.POSITIVE Then Return
	
	Dim oldDf As String = DateTime.DateFormat
	DateTime.DateFormat = "dd/MM/yyyy"
	Dim d As String = DateTime.Date(ddPick.DateTicks)
	DateTime.DateFormat = oldDf
	
	Dim hh As String = Two(tdPick.Hour)
	Dim mm As String = Two(tdPick.Minute)
	dtPickTarget.Text = d & " " & hh & ":" & mm & ":00"
End Sub

Private Sub EnsureAprovadoresPanel
	If pnlAprovadores.IsInitialized Then Return
	pnlAprovadores.Initialize("")
	pnlAprovadores.Color = Colors.White
	Activity.AddView(pnlAprovadores, 0, 0, 100%x, 100%y)
	
	Dim header As Panel
	header.Initialize("")
	header.Color = Colors.RGB(42, 83, 161)
	pnlAprovadores.AddView(header, 0, 0, 100%x, 64dip)
	
	Dim t As Label
	t.Initialize("")
	t.Text = "Aprovadores"
	t.TextColor = Colors.White
	t.TextSize = 20
	t.Typeface = Typeface.DEFAULT_BOLD
	t.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEFT
	header.AddView(t, 14dip, 0, 100%x - 200dip, 64dip)
	
	btnAprovadoresVoltar.Initialize("btnAprovadoresVoltar")
	btnAprovadoresVoltar.Text = "Voltar"
	btnAprovadoresVoltar.TextColor = Colors.White
	Dim cdVoltar As ColorDrawable
	cdVoltar.Initialize2(Colors.Transparent, 8dip, 1dip, Colors.White)
	btnAprovadoresVoltar.Background = cdVoltar
	header.AddView(btnAprovadoresVoltar, 100%x - 96dip, 14dip, 82dip, 36dip)
	
	btnAprovadoresNovo.Initialize("btnAprovadoresNovo")
	btnAprovadoresNovo.Text = "Novo"
	btnAprovadoresNovo.TextColor = Colors.White
	Dim cdNovo As ColorDrawable
	cdNovo.Initialize2(Colors.Transparent, 8dip, 1dip, Colors.White)
	btnAprovadoresNovo.Background = cdNovo
	header.AddView(btnAprovadoresNovo, 100%x - 188dip, 14dip, 82dip, 36dip)
	
	clvAprovadores.Initialize(Me, "clvAprovadores")
	pnlAprovadores.AddView(clvAprovadores.AsView, 0, 64dip, 100%x, 100%y - 64dip - 86dip)
	
	Dim footer As Panel
	footer.Initialize("")
	footer.Color = Colors.White
	pnlAprovadores.AddView(footer, 0, 100%y - 86dip, 100%x, 86dip)
	
	Dim l As Label
	l.Initialize("")
	l.Text = "Aprovador"
	l.TextColor = Colors.RGB(80,80,80)
	l.TextSize = 13
	l.Typeface = Typeface.DEFAULT_BOLD
	footer.AddView(l, 14dip, 2dip, 100%x - 28dip, 18dip)
	
	edtAprovadorNome.Initialize("edtAprovadorNome")
	edtAprovadorNome.Text = ""
	edtAprovadorNome.TextSize = 16
	footer.AddView(edtAprovadorNome, 14dip, 21dip, 100%x - 28dip - 110dip, 40dip)
	
	btnAprovadoresSalvar.Initialize("btnAprovadoresSalvar")
	btnAprovadoresSalvar.Text = "Salvar"
	btnAprovadoresSalvar.TextColor = Colors.White
	Dim cdSalvar2 As ColorDrawable
	cdSalvar2.Initialize2(Colors.RGB(42,83,161), 10dip, 0dip, Colors.RGB(42,83,161))
	btnAprovadoresSalvar.Background = cdSalvar2
	footer.AddView(btnAprovadoresSalvar, 100%x - 14dip - 96dip, 21dip, 96dip, 40dip)
End Sub

Private Sub ShowAprovadoresPanel
	EnsureAprovadoresPanel
	Wait For (LoadAprovadores) Complete (ok As Boolean)
	pnlAprovadores.Visible = True
	pnlAprovadores.BringToFront
End Sub

Sub btnAprovadoresVoltar_Click
	If pnlAprovadores.IsInitialized Then pnlAprovadores.Visible = False
End Sub

Sub btnAprovadoresNovo_Click
	edtAprovadorNome.Text = ""
	edtAprovadorNome.RequestFocus
End Sub

Sub btnAprovadoresSalvar_Click
	Dim nome As String = edtAprovadorNome.Text.Trim
	If nome = "" Then
		Msgbox("Informe o Aprovador.", "Wms")
		Return
	End If
	Wait For (ResolveAprovNomeCol) Complete (col As String)
	If col = "" Then col = "NOMEUSU"
	Wait For (ResolveNextAprovListaCod) Complete (nextCod As Long)
	If nextCod <= 0 Then
		Msgbox("Falha ao obter COD.", "Wms")
		Return
	End If
	Dim lf As Map
	lf.Initialize
	lf.Put(col, nome)
	Wait For (SaveAdConfListaAprovWms(nextCod, lf)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) Then
		edtAprovadorNome.Text = ""
		CallSubDelayed(Me, "LoadAprovadores")
	Else
		Msgbox("Falha ao salvar aprovador: " & r.GetDefault("MSG", ""), "Wms")
	End If
End Sub

Private Sub CreateAprovadorRow(cod As Long, nome As String, Width As Int, Height As Int) As Panel
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	
	Dim l As Label
	l.Initialize("")
	l.Text = nome
	l.TextColor = Colors.RGB(42, 83, 161)
	l.TextSize = 16
	l.Typeface = Typeface.DEFAULT_BOLD
	l.Gravity = Gravity.CENTER_VERTICAL + Gravity.LEFT
	
	Dim b As Button
	b.Initialize("btnAprovadorExcluir")
	b.Text = "Excluir"
	b.TextColor = Colors.White
	Dim cd As ColorDrawable
	cd.Initialize2(Colors.RGB(220, 60, 60), 10dip, 0dip, Colors.RGB(220, 60, 60))
	b.Background = cd
	b.TextSize = 14
	b.Tag = cod
	
	p.AddView(l, 12dip, 0, Width - 12dip - 110dip, Height)
	p.AddView(b, Width - 12dip - 96dip, (Height - 36dip) / 2, 96dip, 36dip)
	Return p
End Sub

Sub btnAprovadorExcluir_Click
	Dim b As Button = Sender
	Dim cod As Long = 0
	Try
		cod = b.Tag
	Catch
		cod = 0
	End Try
	If cod <= 0 Then Return
	Wait For (RemoveAdConfListaAprovWms(cod)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) Then
		CallSubDelayed(Me, "LoadAprovadores")
	Else
		Msgbox("Falha ao excluir: " & r.GetDefault("MSG", ""), "Wms")
	End If
End Sub

Private Sub ResolveAprovNomeCol As ResumableSub
	If aprovNomeCol <> "" Then Return aprovNomeCol
	Dim vSql As String = "SELECT TOP 1 NOMEUSU FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) Then
		aprovNomeCol = "NOMEUSU"
		Return aprovNomeCol
	End If
	Dim msg As String = "" & r.GetDefault("MSG", "")
	Dim u As String = msg.ToUpperCase
	If u.Contains("NOMEUSU") And (u.Contains("INVALID") Or u.Contains("NOME DE COLUNA") Or u.Contains("COLUMN")) Then
		vSql = "SELECT TOP 1 NOMEUSUS FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)"
		Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
		If r.IsInitialized And r.GetDefault("OK", False) Then
			aprovNomeCol = "NOMEUSUS"
			Return aprovNomeCol
		End If
	End If
	aprovNomeCol = "NOMEUSU"
	Return aprovNomeCol
End Sub

Private Sub LoadAprovadores As ResumableSub
	If clvAprovadores.IsInitialized = False Then Return False
	clvAprovadores.Clear
	Wait For (ResolveAprovNomeCol) Complete (col As String)
	If col = "" Then col = "NOMEUSU"
	Dim vSql As String = "SELECT COD, " & col & " FROM AD_CONFLISTAPROVWMS WITH (NOLOCK) ORDER BY " & col
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then
		Msgbox("Erro ao carregar aprovadores: " & r.GetDefault("MSG", ""), "Wms")
		Return False
	End If
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return True
	For i = 0 To rows.Size - 1
		Dim row As List = rows.Get(i)
		If row.IsInitialized = False Or row.Size < 2 Then Continue
		Dim cod As Long = 0
		Try
			cod = row.Get(0)
		Catch
			cod = 0
		End Try
		Dim nome As String = ("" & row.Get(1)).Trim
		Dim h As Int = 54dip
		clvAprovadores.Add(CreateAprovadorRow(cod, nome, clvAprovadores.AsView.Width, h), h, cod)
	Next
	Return True
End Sub

Private Sub ResolveNextAprovListaCod As ResumableSub
	Dim vSql As String = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFLISTAPROVWMS WITH (NOLOCK)"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return 0
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return 0
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return 0
	Try
		Dim v As Long
		v = row.Get(0)
		Return v
	Catch
		Return 0
	End Try
End Sub

Private Sub SaveAdConfListaAprovWms(cod As Long, localFields As Map) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	If cod <= 0 Then
		out.Put("MSG", "Chave inválida.")
		Return out
	End If
	If localFields.IsInitialized = False Or localFields.Size = 0 Then
		out.Put("MSG", "Sem campos para salvar.")
		Return out
	End If
	
	Dim Str As String
	Str = "<serviceRequest serviceName=" & Chr(34) & "CRUDServiceProvider.saveRecord" & Chr(34) & ">" & Chr(13)
	Str = Str & "<requestBody>" & Chr(13)
	Str = Str & "	<dataSet rootEntity=" & Chr(34) & "AD_CONFLISTAPROVWMS" & Chr(34) & " includePresentationFields=" & Chr(34) & "S" & Chr(34) & " datasetid=" & Chr(34) & DateTime.Now & Chr(34) & ">" & Chr(13)
	Str = Str & "		<entity path=" & Chr(34) & Chr(34) & "><fieldset list=" & Chr(34) & "*" & Chr(34) & "/></entity>" & Chr(13)
	Str = Str & "		<dataRow>" & Chr(13)
	Str = Str & "			<localFields>" & Chr(13)
	For Each k As String In localFields.Keys
		Dim vv As String = "" & localFields.Get(k)
		Str = Str & "				<" & k & ">" & XmlEscape(vv) & "</" & k & ">" & Chr(13)
	Next
	Str = Str & "			</localFields>" & Chr(13)
	Str = Str & "			<key>" & Chr(13)
	Str = Str & "				<COD>" & cod & "</COD>" & Chr(13)
	Str = Str & "			</key>" & Chr(13)
	Str = Str & "		</dataRow>" & Chr(13)
	Str = Str & "		</dataSet>" & Chr(13)
	Str = Str & "	<clientEventList/>" & Chr(13)
	Str = Str & "</requestBody>" & Chr(13)
	Str = Str & "</serviceRequest>" & Chr(13)
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_CONFLISTAPROVWMS"
	
	Dim jEnv As HttpJob
	jEnv.Initialize("", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		out.Put("MSG", "Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.")
		Return out
	End If
	jEnv.PostString(strJob, Str)
	jEnv.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jEnv)
	
	Wait For (jEnv) JobDone(jEnv As HttpJob)
	If jEnv.Success = False Then
		out.Put("MSG", "Erro na conexão: " & jEnv.ErrorMessage)
		jEnv.Release
		Return out
	End If
	Try
		Dim xml As Xml2Map
		xml.Initialize
		Dim root As Map = xml.Parse(jEnv.GetString)
		Dim resp As Map = root.Get("serviceResponse")
		Dim atri As Map = resp.Get("Attributes")
		Dim stat As String = "" & atri.Get("status")
		If stat = "1" Then
			out.Put("OK", True)
			jEnv.Release
			Return out
		End If
		Dim msgObj As Object = resp.Get("statusMessage")
		Dim msg As String = "" & msgObj
		If msg.Length > 0 Then
			Try
				msg = Fun.decodeBase64(msg)
			Catch
			End Try
		End If
		If msg.Trim.Length = 0 Then msg = "Falha no saveRecord."
		out.Put("MSG", msg)
		jEnv.Release
		Return out
	Catch
		out.Put("MSG", "Erro ao interpretar resposta.")
		jEnv.Release
		Return out
	End Try
End Sub

Private Sub RemoveAdConfListaAprovWms(cod As Long) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	If cod <= 0 Then
		out.Put("MSG", "Chave inválida.")
		Return out
	End If
	
	Dim Str As String
	Str = "<serviceRequest serviceName=" & Chr(34) & "CRUDServiceProvider.removeRecord" & Chr(34) & ">" & Chr(13)
	Str = Str & "<requestBody>" & Chr(13)
	Str = Str & "	<entity rootEntity=" & Chr(34) & "AD_CONFLISTAPROVWMS" & Chr(34) & " datasetid=" & Chr(34) & DateTime.Now & Chr(34) & ">" & Chr(13)
	Str = Str & "		<id>" & Chr(13)
	Str = Str & "			<COD>" & cod & "</COD>" & Chr(13)
	Str = Str & "		</id>" & Chr(13)
	Str = Str & "	</entity>" & Chr(13)
	Str = Str & "</requestBody>" & Chr(13)
	Str = Str & "</serviceRequest>" & Chr(13)
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.removeRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_CONFLISTAPROVWMS"
	
	Dim jEnv As HttpJob
	jEnv.Initialize("", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		out.Put("MSG", "Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.")
		Return out
	End If
	jEnv.PostString(strJob, Str)
	jEnv.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jEnv)
	
	Wait For (jEnv) JobDone(jEnv As HttpJob)
	If jEnv.Success = False Then
		out.Put("MSG", "Erro na conexão: " & jEnv.ErrorMessage)
		jEnv.Release
		Return out
	End If
	Try
		Dim xml As Xml2Map
		xml.Initialize
		Dim root As Map = xml.Parse(jEnv.GetString)
		Dim resp As Map = root.Get("serviceResponse")
		Dim atri As Map = resp.Get("Attributes")
		Dim stat As String = "" & atri.Get("status")
		If stat = "1" Then
			out.Put("OK", True)
			jEnv.Release
			Return out
		End If
		Dim msgObj As Object = resp.Get("statusMessage")
		Dim msg As String = "" & msgObj
		If msg.Length > 0 Then
			Try
				msg = Fun.decodeBase64(msg)
			Catch
			End Try
		End If
		If msg.Trim.Length = 0 Then msg = "Falha no removeRecord."
		out.Put("MSG", msg)
		jEnv.Release
		Return out
	Catch
		out.Put("MSG", "Erro ao interpretar resposta.")
		jEnv.Release
		Return out
	End Try
End Sub

Private Sub ResolvePeriodCod As ResumableSub
	Dim vSql As String = "SELECT TOP 1 COD FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return 0
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return 0
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return 0
	Try
		Dim v As Long
		v = row.Get(0)
		Return v
	Catch
		Return 0
	End Try
End Sub

Private Sub ResolveNextPeriodCod As ResumableSub
	Dim vSql As String = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFPERWMS WITH (NOLOCK)"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return 0
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return 0
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return 0
	Try
		Dim v As Long
		v = row.Get(0)
		Return v
	Catch
		Return 0
	End Try
End Sub

Private Sub SaveAdConfPerWms(cod As Long, localFields As Map) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	If cod <= 0 Then
		out.Put("MSG", "Chave inválida.")
		Return out
	End If
	If localFields.IsInitialized = False Or localFields.Size = 0 Then
		out.Put("MSG", "Sem campos para salvar.")
		Return out
	End If
	Dim Str As String
	Str = "<serviceRequest serviceName=" & Chr(34) & "CRUDServiceProvider.saveRecord" & Chr(34) & ">" & Chr(13)
	Str = Str & "<requestBody>" & Chr(13)
	Str = Str & "	<dataSet rootEntity=" & Chr(34) & "AD_CONFPERWMS" & Chr(34) & " includePresentationFields=" & Chr(34) & "S" & Chr(34) & " datasetid=" & Chr(34) & DateTime.Now & Chr(34) & ">" & Chr(13)
	Str = Str & "		<entity path=" & Chr(34) & Chr(34) & "><fieldset list=" & Chr(34) & "*" & Chr(34) & "/></entity>" & Chr(13)
	Str = Str & "		<dataRow>" & Chr(13)
	Str = Str & "			<localFields>" & Chr(13)
	For Each k As String In localFields.Keys
		Dim vv As String = "" & localFields.Get(k)
		Str = Str & "				<" & k & ">" & XmlEscape(vv) & "</" & k & ">" & Chr(13)
	Next
	Str = Str & "			</localFields>" & Chr(13)
	Str = Str & "			<key>" & Chr(13)
	Str = Str & "				<COD>" & cod & "</COD>" & Chr(13)
	Str = Str & "			</key>" & Chr(13)
	Str = Str & "		</dataRow>" & Chr(13)
	Str = Str & "		</dataSet>" & Chr(13)
	Str = Str & "	<clientEventList/>" & Chr(13)
	Str = Str & "</requestBody>" & Chr(13)
	Str = Str & "</serviceRequest>" & Chr(13)
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_CONFPERWMS"
	
	Dim jEnv As HttpJob
	jEnv.Initialize("", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		out.Put("MSG", "Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.")
		Return out
	End If
	jEnv.PostString(strJob, Str)
	jEnv.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jEnv)
	
	Wait For (jEnv) JobDone(jEnv As HttpJob)
	If jEnv.Success = False Then
		out.Put("MSG", "Erro na conexão: " & jEnv.ErrorMessage)
		jEnv.Release
		Return out
	End If
	Try
		Dim xml As Xml2Map
		xml.Initialize
		Dim root As Map = xml.Parse(jEnv.GetString)
		Dim resp As Map = root.Get("serviceResponse")
		Dim atri As Map = resp.Get("Attributes")
		Dim stat As String = "" & atri.Get("status")
		If stat = "1" Then
			out.Put("OK", True)
			jEnv.Release
			Return out
		End If
		Dim msgObj As Object = resp.Get("statusMessage")
		Dim msg As String = "" & msgObj
		If msg.Length > 0 Then
			Try
				msg = Fun.decodeBase64(msg)
			Catch
			End Try
		End If
		If msg.Trim.Length = 0 Then msg = "Falha no saveRecord."
		out.Put("MSG", msg)
		jEnv.Release
		Return out
	Catch
		out.Put("MSG", "Erro ao interpretar resposta.")
		jEnv.Release
		Return out
	End Try
End Sub

Private Sub LoadPeriodConfig As ResumableSub
	edtDtIni.Text = ""
	edtDtFim.Text = ""
	chkAtivo.Checked = False
	Dim vSql As String = "SELECT TOP 1 COD, ID, DTINICICO, DTFIM, ATIVO FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return False
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return True
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size < 5 Then Return True
	Dim dtIni As String = "" & row.Get(2)
	Dim dtFim As String = "" & row.Get(3)
	Dim ativoRaw As String = "" & row.Get(4)
	edtDtIni.Text = dtIni
	edtDtFim.Text = dtFim
	chkAtivo.Checked = (ativoRaw = "1" Or ativoRaw.ToLowerCase = "true" Or ativoRaw = "S")
	Return True
End Sub

Sub btnPeriodSalvar_Click
	Dim dtIni As String = edtDtIni.Text.Trim
	Dim dtFim As String = edtDtFim.Text.Trim
	Dim ativo As String = IIf(chkAtivo.Checked, "1", "0")
	Dim cod As Long = 0
	Wait For (ResolvePeriodCod) Complete (cod As Long)
	If cod <= 0 Then
		Wait For (ResolveNextPeriodCod) Complete (cod As Long)
	End If
	If cod <= 0 Then
		Msgbox("Falha ao obter COD do período.", "Wms")
		Return
	End If
	Dim lf As Map
	lf.Initialize
	lf.Put("ID", "1")
	lf.Put("DTINICICO", dtIni)
	lf.Put("DTFIM", dtFim)
	lf.Put("ATIVO", ativo)
	Wait For (SaveAdConfPerWms(cod, lf)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) Then
		Msgbox("Período salvo.", "Wms")
		pnlPeriod.Visible = False
	Else
		Msgbox("Falha ao salvar período: " & r.GetDefault("MSG", ""), "Wms")
	End If
End Sub

Private Sub SqlQuote(v As String) As String
	Dim s As String = "" & v
	s = s.Replace("'", "''")
	Return "'" & s & "'"
End Sub

Private Sub XmlEscape(v As String) As String
	Dim s As String = "" & v
	s = s.Replace("&", "&amp;")
	s = s.Replace("<", "&lt;")
	s = s.Replace(">", "&gt;")
	s = s.Replace(Chr(34), "&quot;")
	s = s.Replace("'", "&apos;")
	Return s
End Sub

Private Sub ResolveConfCodByPed(pedCol As String, pedorig As String) As ResumableSub
	Dim z0 As Long = 0
	Dim ped As String = ("" & pedorig).Trim
	If ped = "" Then Return z0
	Dim pedEsc As String = ped.Replace("'", "''")
	Dim vSql As String = "SELECT TOP 1 COD FROM AD_CONFWMS WITH (NOLOCK) WHERE LTRIM(RTRIM(" & pedCol & ")) = '" & pedEsc & "'"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return z0
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return z0
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return z0
	Try
		Dim v As Long
		v = row.Get(0)
		Return v
	Catch
		Return z0
	End Try
End Sub

Private Sub ResolveNextConfCod As ResumableSub
	Dim z0 As Long = 0
	Dim vSql As String = "SELECT ISNULL(MAX(COD),0) + 1 AS NEXTCOD FROM AD_CONFWMS WITH (NOLOCK)"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return z0
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return z0
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return z0
	Try
		Dim v As Long
		v = row.Get(0)
		Return v
	Catch
		Return z0
	End Try
End Sub

Private Sub SaveAdConfWms(cod As Long, localFields As Map) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	
	If cod <= 0 Then
		out.Put("MSG", "Chave inválida.")
		Return out
	End If
	If localFields.IsInitialized = False Or localFields.Size = 0 Then
		out.Put("MSG", "Sem campos para salvar.")
		Return out
	End If
	
	Dim Str As String
	Str = "<serviceRequest serviceName=" & Chr(34) & "CRUDServiceProvider.saveRecord" & Chr(34) & ">" & Chr(13)
	Str = Str & "<requestBody>" & Chr(13)
	Str = Str & "	<dataSet rootEntity=" & Chr(34) & "AD_CONFWMS" & Chr(34) & " includePresentationFields=" & Chr(34) & "S" & Chr(34) & " datasetid=" & Chr(34) & DateTime.Now & Chr(34) & ">" & Chr(13)
	Str = Str & "		<entity path=" & Chr(34) & Chr(34) & "><fieldset list=" & Chr(34) & "*" & Chr(34) & "/></entity>" & Chr(13)
	Str = Str & "		<dataRow>" & Chr(13)
	Str = Str & "			<localFields>" & Chr(13)
	For Each k As String In localFields.Keys
		Dim vv As String = "" & localFields.Get(k)
		Str = Str & "				<" & k & ">" & XmlEscape(vv) & "</" & k & ">" & Chr(13)
	Next
	Str = Str & "			</localFields>" & Chr(13)
	Str = Str & "			<key>" & Chr(13)
	Str = Str & "				<COD>" & cod & "</COD>" & Chr(13)
	Str = Str & "			</key>" & Chr(13)
	Str = Str & "		</dataRow>" & Chr(13)
	Str = Str & "		</dataSet>" & Chr(13)
	Str = Str & "	<clientEventList/>" & Chr(13)
	Str = Str & "</requestBody>" & Chr(13)
	Str = Str & "</serviceRequest>" & Chr(13)
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_CONFWMS"
	
	Dim jEnv As HttpJob
	jEnv.Initialize("", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		out.Put("MSG", "Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.")
		Return out
	End If
	jEnv.PostString(strJob, Str)
	jEnv.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jEnv)
	
	Wait For (jEnv) JobDone(jEnv As HttpJob)
	If jEnv.Success = False Then
		out.Put("MSG", "Erro na conexão: " & jEnv.ErrorMessage)
		jEnv.Release
		Return out
	End If
	Try
		Dim xml As Xml2Map
		xml.Initialize
		Dim root As Map = xml.Parse(jEnv.GetString)
		Dim resp As Map = root.Get("serviceResponse")
		Dim atri As Map = resp.Get("Attributes")
		Dim stat As String = "" & atri.Get("status")
		If stat = "1" Then
			out.Put("OK", True)
			jEnv.Release
			Return out
		End If
		Dim msgObj As Object = resp.Get("statusMessage")
		Dim msg As String = "" & msgObj
		If msg.Length > 0 Then
			Try
				msg = Fun.decodeBase64(msg)
			Catch
			End Try
		End If
		If msg.Trim.Length = 0 Then msg = "Falha no saveRecord."
		out.Put("MSG", msg)
		jEnv.Release
		Return out
	Catch
		out.Put("MSG", "Erro ao interpretar resposta.")
		jEnv.Release
		Return out
	End Try
End Sub

Private Sub ObjToList(o As Object) As List
	Dim out As List
	out.Initialize
	If o = Null Then Return out
	Try
		Dim lw As List = o
		If lw.IsInitialized Then Return lw
	Catch
	End Try
	Try
		out.Initialize2(o)
	Catch
	End Try
	Return out
End Sub

Private Sub ExecuteRowsWithStatus(vSql As String) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	out.Put("ROWS", Null)
	
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		out.Put("MSG", "Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.")
		Return out
	End If
	
	Dim Str As String
	Str = "{" & Chr(13) & _
		Chr(34) & "serviceName" & Chr(34) & ":" & Chr(34) & "DbExplorerSP.executeQuery" & Chr(34) & "," & Chr(13) & _
		"	" & Chr(34) & "requestBody" & Chr(34) & ": {" & Chr(13) & _
		"			" & Chr(34) & "sql" & Chr(34) & ": " & Chr(34) & vSql & Chr(34) & Chr(13) & _
		"		}" & Chr(13) & _
		"}" & Chr(13)
	Dim j As HttpJob
	j.Initialize("", Me)
	j.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	j.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	j.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(j)
	Wait For (j) JobDone(j As HttpJob)
	If j.Success = False Then
		out.Put("MSG", "Erro na conexão: " & j.ErrorMessage)
		j.Release
		Return out
	End If
	Try
		Dim JSON As JSONParser
		JSON.Initialize(j.GetString2("ISO-8859-1"))
		Dim root As Map = JSON.NextObject
		Dim Status As String = root.Get("status")
		If Status <> 1 Then
			out.Put("MSG", "" & root.GetDefault("statusMessage", "Erro no retorno."))
			j.Release
			Return out
		End If
		Dim responseBody As Map = root.Get("responseBody")
		Dim rows As List = responseBody.Get("rows")
		out.Put("OK", True)
		out.Put("ROWS", rows)
		j.Release
		Return out
	Catch
		out.Put("MSG", LastException.Message)
		j.Release
		Return out
	End Try
End Sub

Private Sub GetNomeAprov As String
	If Main.IsMasterLogin Then Return Main.Usuario
	Try
		Dim c As Cursor = Main.SQL1.ExecQuery("SELECT CODUSU, NOMEUSU FROM tbUsuario LIMIT 1")
		If c.RowCount > 0 Then
			c.Position = 0
			Dim cod As String = ("" & c.GetString("CODUSU")).Trim
			Dim nome As String = ("" & c.GetString("NOMEUSU")).Trim
			c.Close
			If cod <> "" And nome <> "" Then Return cod & " - " & nome
			If nome <> "" Then Return nome
			If cod <> "" Then Return cod
		End If
		c.Close
	Catch
	End Try
	Return Main.Usuario
End Sub

Private Sub LoadAprovacoes As ResumableSub
	If clvAprov.IsInitialized = False Then Return False
	clvAprov.Clear
	
	Wait For (ResolveConfKeyCol) Complete (keyCol As String)
	If keyCol = "" Then keyCol = "PEDIORIG"
	Dim vSql As String
	If aprovShowApproved Then
		vSql = "SELECT COD, " & keyCol & ", CLIENTE, SITUACAO, ISNULL(APROVCONF, 0) AS APROVCONF FROM AD_CONFWMS WITH (NOLOCK) WHERE ISNULL(APROVCONF, 0) = 1 ORDER BY " & keyCol & " DESC"
		lblAprovHeader.Text = "Ap. Realizadas"
	Else
		vSql = "SELECT COD, " & keyCol & ", CLIENTE, SITUACAO, ISNULL(APROVCONF, 0) AS APROVCONF FROM AD_CONFWMS WITH (NOLOCK) WHERE ISNULL(APROVCONF, 0) = 0 ORDER BY " & keyCol & " DESC"
		lblAprovHeader.Text = "Aprovações"
	End If
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then
		Msgbox("Erro ao carregar aprovações: " & r.GetDefault("MSG", ""), "Wms")
		Return False
	End If
	
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return True
	
	For i = 0 To rows.Size - 1
		Dim row As List = rows.Get(i)
		If row.IsInitialized = False Or row.Size < 5 Then Continue
		Dim cod As Long = 0
		Try
			cod = row.Get(0)
		Catch
			cod = 0
		End Try
		Dim pedorig As String = ("" & row.Get(1)).Trim
		Dim cliente As String = ("" & row.Get(2)).Trim
		Dim situacao As String = ("" & row.Get(3)).Trim
		Dim aprov As String = ("" & row.Get(4)).Trim
		Dim isAprov As Boolean = (aprov = "1" Or aprov.ToLowerCase = "true")
		Dim rowH As Int = 180dip
		clvAprov.Add(CreateAprovRow(cod, pedorig, cliente, situacao, isAprov, clvAprov.AsView.Width, rowH), rowH, pedorig)
	Next
	Return True
End Sub

Private Sub CreateAprovRow(cod As Long, pedorig As String, cliente As String, situacao As String, aprovado As Boolean, Width As Int, Height As Int) As Panel
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	
	Dim pad As Int = 10dip
	Dim contentW As Int = Width - pad * 2
	Dim halfW As Int = contentW / 2
	Dim xLeft As Int = pad
	Dim xRight As Int = pad + halfW
	
	Dim pedShow As String = ("" & pedorig).Trim
	If pedShow = "" Then pedShow = "#" & cod
	Dim sitShow As String = ("" & situacao).Trim
	If sitShow = "" Then sitShow = "-"
	
	Dim tPed As Label
	tPed.Initialize("")
	tPed.Text = "N. Pedido"
	tPed.TextColor = Colors.RGB(110, 110, 110)
	tPed.TextSize = 11
	tPed.Typeface = Typeface.DEFAULT_BOLD
	
	Dim vPed As Label
	vPed.Initialize("")
	vPed.Text = pedShow
	vPed.TextColor = Colors.RGB(42, 83, 161)
	vPed.TextSize = 22
	vPed.Typeface = Typeface.DEFAULT_BOLD
	
	Dim tSit As Label
	tSit.Initialize("")
	tSit.Text = "Situação"
	tSit.TextColor = Colors.RGB(110, 110, 110)
	tSit.TextSize = 11
	tSit.Typeface = Typeface.DEFAULT_BOLD
	
	Dim vSit As Label
	vSit.Initialize("")
	vSit.Text = sitShow
	vSit.TextColor = Colors.RGB(42, 83, 161)
	vSit.TextSize = 14
	vSit.Typeface = Typeface.DEFAULT_BOLD
	vSit.SingleLine = False
	
	Dim lCli As Label
	lCli.Initialize("")
	lCli.Text = "Cliente: " & cliente
	lCli.TextColor = Colors.RGB(42, 83, 161)
	lCli.TextSize = 15
	lCli.Typeface = Typeface.DEFAULT_BOLD
	lCli.SingleLine = False
	
	Dim btn As Button
	btn.Initialize("btnAprovRow")
	Dim tag As Map
	tag.Initialize
	tag.Put("COD", cod)
	tag.Put("PED", pedorig)
	btn.Tag = tag
	If aprovShowApproved Then
		btn.Text = "Cancelar"
	Else
		btn.Text = "Aprovar"
		If aprovado Then btn.Enabled = False
	End If
	btn.TextColor = Colors.White
	Dim cdBtn As ColorDrawable
	cdBtn.Initialize2(Colors.RGB(42, 83, 161), 10dip, 0dip, Colors.RGB(42, 83, 161))
	btn.Background = cdBtn
	btn.TextSize = 16
	
	Dim topY As Int = 8dip
	Dim titleH As Int = 14dip
	Dim valH As Int = 32dip
	Dim btnH As Int = 44dip
	Dim btnY As Int = Height - btnH - 10dip
	Dim cliY As Int = topY + titleH + valH + 10dip
	Dim cliH As Int = btnY - cliY - 6dip
	If cliH < 30dip Then cliH = 30dip
	
	p.AddView(tPed, xLeft, topY, halfW - 6dip, titleH)
	p.AddView(vPed, xLeft, topY + titleH, halfW - 6dip, valH)
	p.AddView(tSit, xRight, topY, halfW - 6dip, titleH)
	p.AddView(vSit, xRight, topY + titleH, halfW - 6dip, valH)
	p.AddView(lCli, xLeft, cliY, contentW, cliH)
	p.AddView(btn, xLeft, btnY, contentW, btnH)
	
	Return p
End Sub

Private Sub AprovarPedOrig(cod As Long, pedorig As String) As ResumableSub
	Dim ped As String = ("" & pedorig).Trim
	If ped = "" Then Return False
	Dim nomeAprov As String = GetNomeAprov
	
	Wait For (ResolveConfKeyCol) Complete (keyCol As String)
	If keyCol = "" Then keyCol = "PEDIORIG"
	Dim confCod As Long = cod
	Dim existed As Boolean = (cod > 0)
	If confCod <= 0 Then
		Wait For (ResolveConfCodByPed(keyCol, ped)) Complete (confCod As Long)
		existed = (confCod > 0)
	End If
	If confCod <= 0 Then
		Wait For (ResolveNextConfCod) Complete (confCod As Long)
		If confCod <= 0 Then Return False
		existed = False
	End If
	
	Dim lf As Map
	lf.Initialize
	If existed = False Then
		lf.Put(keyCol, ped)
		lf.Put("CLIENTE", "")
	End If
	lf.Put("SITUACAO", "Em Conferencia")
	lf.Put("APROVCONF", "1")
	lf.Put("NOMEAPROV", nomeAprov)
	Wait For (SaveAdConfWms(confCod, lf)) Complete (rU As Map)
	Return rU.IsInitialized And rU.GetDefault("OK", False)
End Sub

Private Sub CancelarPedOrig(cod As Long, pedorig As String) As ResumableSub
	Dim ped As String = ("" & pedorig).Trim
	If ped = "" Then Return False
	Wait For (ResolveConfKeyCol) Complete (keyCol As String)
	If keyCol = "" Then keyCol = "PEDIORIG"
	Dim confCod As Long = cod
	If confCod <= 0 Then
		Wait For (ResolveConfCodByPed(keyCol, ped)) Complete (confCod As Long)
	End If
	If confCod <= 0 Then Return False
	Dim lf As Map
	lf.Initialize
	lf.Put("SITUACAO", "Aguardando Aprovação")
	lf.Put("APROVCONF", "0")
	Wait For (SaveAdConfWms(confCod, lf)) Complete (rU As Map)
	Return rU.IsInitialized And rU.GetDefault("OK", False)
End Sub

Private Sub ResolveConfKeyCol As ResumableSub
	If confKeyCol <> "" Then Return confKeyCol
	Dim vSql As String = "SELECT TOP 1 PEDIORIG FROM AD_CONFWMS WITH (NOLOCK)"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) Then
		confKeyCol = "PEDIORIG"
		Return confKeyCol
	End If
	Dim msg As String = "" & r.GetDefault("MSG", "")
	If msg.ToUpperCase.Contains("PEDIORIG") And (msg.ToUpperCase.Contains("INVALID") Or msg.ToUpperCase.Contains("NOME DE COLUNA")) Then
		vSql = "SELECT TOP 1 PEDORIG FROM AD_CONFWMS WITH (NOLOCK)"
		Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
		If r.IsInitialized And r.GetDefault("OK", False) Then
			confKeyCol = "PEDORIG"
			Return confKeyCol
		End If
	End If
	confKeyCol = "PEDIORIG"
	Return confKeyCol
End Sub

Sub btnAprovRow_Click
	Dim b As Button = Sender
	Dim tag As Map = b.Tag
	Dim cod As Long = 0
	Dim pedorig As String = ""
	If tag.IsInitialized Then
		Try
			cod = tag.Get("COD")
		Catch
			cod = 0
		End Try
		pedorig = "" & tag.GetDefault("PED", "")
	End If
	If aprovShowApproved Then
		Wait For (CancelarPedOrig(cod, pedorig)) Complete (ok As Boolean)
	Else
		Wait For (AprovarPedOrig(cod, pedorig)) Complete (ok As Boolean)
	End If
	If ok = False Then
		If aprovShowApproved Then
			Msgbox("Não foi possível cancelar a aprovação.", "Wms")
		Else
			Msgbox("Não foi possível aprovar o pedido.", "Wms")
		End If
		Return
	End If
	CallSubDelayed(Me, "LoadAprovacoes")
End Sub

Sub atualizaUsuario
	
	ProgressDialogShow2("Atualizando lista Usuário. Aguarde!!!",False)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ProgressDialogHide()
		Msgbox("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.", "")
		Return
	End If
	Dim Str,vSql As String
		
	vSql = "Select CODFUNC,NOMEUSU,INTER,CODUSU"&Chr(13)
	vSql = vSql & "from AD_VTSIUSU "&Chr(13)
	vSql = vSql & "WHERE NOMEUSU = '"&Main.Usuario&"' "&Chr(13)
		
	
	Str = "{" & Chr(13)
	Str = Str & Chr(34) & "serviceName" & Chr(34) &":"& Chr(34) &"DbExplorerSP.executeQuery"& Chr(34)& ","& Chr(13)
	Str = Str & "	"&Chr(34) & "requestBody" & Chr(34) &": {"& Chr(13)
	Str = Str & "			"&Chr(34) & "sql" & Chr(34) &": " & Chr(34) & vSql & Chr(34)& Chr(13)
	Str = Str & "		}"& Chr(13)
	Str = Str & "}"& Chr(13)
							 
	Dim jUsu As HttpJob
	jUsu.Initialize("" , Me)
	jUsu.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jUsu.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jUsu.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jUsu)
	
	Wait For (jUsu) JobDone(jUsu As HttpJob)
	
	Dim JSON As JSONParser
	JSON.Initialize(jUsu.GetString2("ISO-8859-1"))
				
	Dim root As Map
	root = JSON.NextObject
	Dim Status As String
	Status = root.Get("status")
	If Status = 1 Then
		Dim responseBody As Map = root.Get("responseBody")
		Dim rows As List = responseBody.Get("rows")
		Dim elementData As List
		
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("delete from tbUsuario ")
			Main.SQL1.TransactionSuccessful
		Catch
			Log(LastException.Message)
			ToastMessageShow("Error: " & LastException.Message, True)
		End Try
		Main.SQL1.EndTransaction
		
		For i = 0 To rows.Size -1
			elementData = rows.Get(i)
			'Log(elementData.Get(0)&"-"&elementData.Get(1))
			
			Main.SQL1.BeginTransaction
			Try
				Main.SQL1.ExecNonQuery("INSERT INTO tbUsuario VALUES('" & elementData.Get(0) & "','" & elementData.Get(1) & "','" & elementData.Get(2) & "','" & elementData.Get(3) &"' )")
				Main.SQL1.TransactionSuccessful
				'Log(elementData.Get(1)&"-"&elementData.Get(3))
				Main.codusu = elementData.Get(3)
			Catch
				Log(LastException.Message)
				ToastMessageShow("Error: " & LastException.Message, True)
			End Try
			Main.SQL1.EndTransaction
				
		Next
		jUsu.Release
		ProgressDialogHide()
		
					
	Else
		ProgressDialogHide()
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		'ToastMessageShow("Error: " & statusMessage, True)
		Msgbox("Error: " & statusMessage, "")
		
	End If
	jUsu.Release
	
	
	
	
End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)

End Sub

Sub btnSair_Click
	Dim result As Int
	result = Msgbox2("Você deseja realmente sair do sistema?", "", "Sim", "", "Não", Null)
	If result = DialogResponse.Positive Then
		ExitApplication
	End If
	Fun.Initialize
End Sub

Sub btnConferencia_Click
	StartActivity(modConferencia)
End Sub

Sub btnSeparacao_Click
	StartActivity(modSeparacao)
End Sub

Sub btnAprovacoes_Click
	ShowAprovacoes
End Sub

 

