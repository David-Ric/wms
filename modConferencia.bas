B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Activity
Version=7.8
@EndOfDesignText@
#Region  Activity Attributes 
	#FullScreen: True
	#IncludeTitle: False
#End Region

Sub Process_Globals
	'These global variables will be declared once when the application starts.
	'These variables can be accessed from all modules.
	Type meuTypeSep (NUNOTA(99) As String, DESCR_SITUACAO(99) As String, CLIENTEORI(99) As String, ORDEMCARGA(99) As String, NUCONFERENCIA(99) As String, CODUSUCONF(99) As String, DEST(99) As String, NUSEPARACAO(99) As String, QTDVOL(99) As String, CAIXA(99) As String)
	Dim tbSep As meuTypeSep
	Dim GNunota,GNuSep,GNuconf As Int
	Dim GEnd,Status As String
	
	Dim atuaLista As Boolean = False
End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	'Private txtPesquisa As EditText
	'Private btnPesquisar As Button
	'Private clvLista As CustomListView
	'Private listaCompleta As List
	Dim San As Sankhya
	Dim clv3 As CustomListView
	Private hsv As HorizontalScrollView
	Private edt1 As EditText
	Private spn1 As Spinner
	Dim lbl,lbl2,lbl3,lbl4 As Label
	'Dim bmp1, bmp2 As Bitmap
	Dim Fun As funcao
	Dim listaOriginal As List
	Private btn1 As Button
	Private btnOk As Button
	Private pnlPtin As Panel
	Private edtCx As EditText
	Private edtFrac As EditText
	Dim InfVol As Boolean
	
	Private clvNew As CustomListView
	Private pnlScan As Panel
	Private edtQr As EditText
	Private btnScanOk As Button
	Private btnScanConcluir As Button
	Private btnScanFinalizar As Button
	Private lblTitulo As Label
	Private lblVersao As Label
	Private btnListaVoltar As Button
	Private todayStr As String
	Private tmrAutoOk As Timer
	Private lastInputAt As Long
	Private currentItem As Map
	Private pnlChoiceOverlay As Panel
	Private pnlChoice As Panel
	Private pnlCam As Panel
	Private camScan As QRCodeReaderView
	Private btnCamCancelar As Button
	Private rp As RuntimePermissions
	Private confScanMode As String
	Private expectedQtyByProd As Map
	Private scannedQtyByProd As Map
	Private expectedNunota As String
	Private edtQtdScan As EditText
	Private pendingNunotaSc As String
	Private pendingCodprodSc As String
	Private pendingHasScan As Boolean
	Private pnlItensOverlay As Panel
	Private pnlItens As Panel
	Private clvItens As CustomListView
	Private btnItensFechar As Button
	Private activePedOrig As String
	Private lblScanCodTitle As Label
	Private lblScanCodValue As Label
	Private lblScanQuantTitle As Label
	Private lblScanQuantValue As Label
	Private lblScanBipadaTitle As Label
	Private lblScanBipadaValue As Label
	Private lblScanPctTitle As Label
	Private lblScanPctValue As Label
	Private btnScanVoltar As Button
	Private btnScanCancelar As Button
	Private pnlDoneOverlay As Panel
	Private pnlDone As Panel
	Private lblDone As Label
	Private btnDoneVoltar As Button
	Private scanBusy As Boolean
	Private lastResolveErrorMsg As String
	Private doneAction As String
	Private confCacheReady As Boolean
	Private confIsActive As Boolean
End Sub

Sub Activity_Resume
	confIsActive = True
	If lastResolveErrorMsg <> "" Then
		Dim m As String = lastResolveErrorMsg
		lastResolveErrorMsg = ""
		Msgbox(m, "Wms")
	End If
	If atuaLista Then
		LoadPedidos
		atuaLista = False
	End If
End Sub

Sub Activity_Pause (UserClosed As Boolean)
	confIsActive = False
	If camScan.IsInitialized Then camScan.stopScan
End Sub

Private Sub SafeMsg(m As String, t As String)
	If confIsActive Then
		Msgbox(m, t)
	Else
		lastResolveErrorMsg = m
	End If
End Sub

Sub Activity_Create(FirstTime As Boolean)
	Activity.Color = Colors.White
	
	Dim header As Panel
	header.Initialize("")
	header.Color = Colors.RGB(42, 83, 161)
	Activity.AddView(header, 0, 0, Activity.Width, 70dip)
	
	lblTitulo.Initialize("")
	lblTitulo.Text = "CONFERÊNCIAS"
	lblTitulo.TextColor = Colors.White
	lblTitulo.TextSize = 22
	lblTitulo.Typeface = Typeface.DEFAULT_BOLD
	lblTitulo.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICAL
	header.AddView(lblTitulo, 12dip, 8dip, Activity.Width - 120dip, 34dip)
	
	lblVersao.Initialize("")
	lblVersao.Text = "v-" & Application.VersionName
	lblVersao.TextColor = Colors.White
	lblVersao.TextSize = 12
	lblVersao.Gravity = Gravity.RIGHT + Gravity.CENTER_VERTICAL
	header.AddView(lblVersao, 12dip, 40dip, Activity.Width - 120dip, 22dip)

	btnListaVoltar.Initialize("btnListaVoltar")
	btnListaVoltar.Text = "Voltar"
	btnListaVoltar.TextColor = Colors.White
	Dim cdVoltarTop As ColorDrawable
	cdVoltarTop.Initialize2(Colors.Transparent, 8dip, 1dip, Colors.White)
	btnListaVoltar.Background = cdVoltarTop
	header.AddView(btnListaVoltar, Activity.Width - 96dip, 16dip, 82dip, 36dip)
	
	clvNew.Initialize(Me, "clvNew")
	Activity.AddView(clvNew.AsView, 0, 70dip, 100%x, 100%y - 70dip)
	
	DateTime.DateFormat = "dd/MM/yyyy"
	todayStr = DateTime.Date(DateTime.Now)
	
	pnlScan.Initialize("pnlScan")
	Dim cd As ColorDrawable
	cd.Initialize2(Colors.ARGB(200, 255, 255, 255), 10dip, 2dip, Colors.RGB(220, 220, 220))
	pnlScan.Background = cd
	pnlScan.Visible = False
	Activity.AddView(pnlScan, 12dip, 110dip, 100%x - 24dip, 290dip)
	
	edtQr.Initialize("edtQr")
	edtQr.Hint = "Código / QR"
	edtQr.SingleLine = True
	Dim cdInputQr As ColorDrawable
	cdInputQr.Initialize2(Colors.White, 8dip, 1dip, Colors.RGB(200, 200, 200))
	edtQr.Background = cdInputQr
	edtQr.TextColor = Colors.Black
	edtQr.HintColor = Colors.RGB(160, 160, 160)
	edtQr.TextSize = 18
	pnlScan.AddView(edtQr, 12dip, 12dip, pnlScan.Width - 24dip, 44dip)
	
	edtQtdScan.Initialize("edtQtdScan")
	edtQtdScan.Hint = "Quantidade"
	edtQtdScan.SingleLine = True
	Dim cdInputQtd As ColorDrawable
	cdInputQtd.Initialize2(Colors.White, 8dip, 1dip, Colors.RGB(200, 200, 200))
	edtQtdScan.Background = cdInputQtd
	edtQtdScan.TextColor = Colors.Black
	edtQtdScan.HintColor = Colors.RGB(160, 160, 160)
	edtQtdScan.TextSize = 18
	pnlScan.AddView(edtQtdScan, 12dip, 62dip, pnlScan.Width - 24dip - 92dip - 6dip, 44dip)
	edtQtdScan.Visible = False
	
	btnScanOk.Initialize("btnScanOk")
	btnScanOk.Text = "OK"
	btnScanOk.Visible = False
	pnlScan.AddView(btnScanOk, pnlScan.Width - 92dip, 120dip, 80dip, 44dip)
	
	btnScanConcluir.Initialize("btnScanConcluir")
	btnScanConcluir.Text = "Enviar"
	btnScanConcluir.TextColor = Colors.White
	Dim cdConcluir As ColorDrawable
	cdConcluir.Initialize2(Colors.RGB(42, 83, 161), 10dip, 0dip, Colors.RGB(42, 83, 161))
	btnScanConcluir.Background = cdConcluir
	btnScanConcluir.Visible = False
	pnlScan.AddView(btnScanConcluir, pnlScan.Width - 92dip, 62dip, 80dip, 44dip)
	
	btnScanFinalizar.Initialize("btnScanFinalizar")
	btnScanFinalizar.Text = "Concluir Conferência"
	btnScanFinalizar.TextColor = Colors.White
	Dim cdFinal As ColorDrawable
	cdFinal.Initialize2(Colors.RGB(0, 150, 0), 10dip, 0dip, Colors.RGB(0, 150, 0))
	btnScanFinalizar.Background = cdFinal
	btnScanFinalizar.Visible = True
	pnlScan.AddView(btnScanFinalizar, 12dip, pnlScan.Height - 108dip, pnlScan.Width - 24dip, 44dip)
	
	Dim infoTop As Int = 112dip
	Dim gap As Int = 10dip
	Dim colW As Int = (pnlScan.Width - 24dip - gap * 3) / 4
	Dim x1 As Int = 12dip
	Dim x2 As Int = x1 + colW + gap
	Dim x3 As Int = x2 + colW + gap
	Dim x4 As Int = x3 + colW + gap
	
	lblScanCodTitle.Initialize("")
	lblScanCodTitle.Text = "COD. PROD"
	lblScanCodTitle.TextColor = Colors.Black
	lblScanCodTitle.TextSize = 12
	pnlScan.AddView(lblScanCodTitle, x1, infoTop, colW, 18dip)
	
	lblScanCodValue.Initialize("")
	lblScanCodValue.TextColor = Colors.RGB(0, 100, 180)
	lblScanCodValue.TextSize = 16
	lblScanCodValue.Typeface = Typeface.DEFAULT_BOLD
	pnlScan.AddView(lblScanCodValue, x1, infoTop + 18dip, colW, 24dip)
	
	lblScanQuantTitle.Initialize("")
	lblScanQuantTitle.Text = "QUANT."
	lblScanQuantTitle.TextColor = Colors.Black
	lblScanQuantTitle.TextSize = 12
	pnlScan.AddView(lblScanQuantTitle, x2, infoTop, colW, 18dip)
	
	lblScanQuantValue.Initialize("")
	lblScanQuantValue.TextColor = Colors.RGB(0, 100, 180)
	lblScanQuantValue.TextSize = 16
	lblScanQuantValue.Typeface = Typeface.DEFAULT_BOLD
	pnlScan.AddView(lblScanQuantValue, x2, infoTop + 18dip, colW, 24dip)
	
	lblScanBipadaTitle.Initialize("")
	lblScanBipadaTitle.Text = "QTD. BIPADA"
	lblScanBipadaTitle.TextColor = Colors.Black
	lblScanBipadaTitle.TextSize = 12
	pnlScan.AddView(lblScanBipadaTitle, x3, infoTop, colW, 18dip)
	
	lblScanBipadaValue.Initialize("")
	lblScanBipadaValue.TextColor = Colors.RGB(0, 100, 180)
	lblScanBipadaValue.TextSize = 16
	lblScanBipadaValue.Typeface = Typeface.DEFAULT_BOLD
	pnlScan.AddView(lblScanBipadaValue, x3, infoTop + 18dip, colW, 24dip)
	
	lblScanPctTitle.Initialize("")
	lblScanPctTitle.Text = "%"
	lblScanPctTitle.TextColor = Colors.Black
	lblScanPctTitle.TextSize = 12
	pnlScan.AddView(lblScanPctTitle, x4, infoTop, colW, 18dip)
	
	lblScanPctValue.Initialize("")
	lblScanPctValue.TextColor = Colors.RGB(0, 100, 180)
	lblScanPctValue.TextSize = 16
	lblScanPctValue.Typeface = Typeface.DEFAULT_BOLD
	pnlScan.AddView(lblScanPctValue, x4, infoTop + 18dip, colW, 24dip)
	
	btnScanVoltar.Initialize("btnScanVoltar")
	btnScanVoltar.Text = "Voltar"
	btnScanVoltar.TextColor = Colors.White
	Dim cdVoltar As ColorDrawable
	cdVoltar.Initialize2(Colors.RGB(120, 120, 120), 10dip, 0dip, Colors.RGB(120, 120, 120))
	btnScanVoltar.Background = cdVoltar
	pnlScan.AddView(btnScanVoltar, 12dip, pnlScan.Height - 56dip, (pnlScan.Width - 30dip) / 2, 44dip)
	
	btnScanCancelar.Initialize("btnScanCancelar")
	btnScanCancelar.Text = "Cancelar"
	btnScanCancelar.TextColor = Colors.White
	Dim cdScanCancelar As ColorDrawable
	cdScanCancelar.Initialize2(Colors.RGB(200, 0, 0), 10dip, 0dip, Colors.RGB(200, 0, 0))
	btnScanCancelar.Background = cdScanCancelar
	pnlScan.AddView(btnScanCancelar, 18dip + (pnlScan.Width - 30dip) / 2, pnlScan.Height - 56dip, (pnlScan.Width - 30dip) / 2, 44dip)
	
	edtQr.Text = ""
	edtQr.RequestFocus
	
	tmrAutoOk.Initialize("tmrAutoOk", 200)
	tmrAutoOk.Enabled = False
	
	activePedOrig = ""
	
	pnlCam.Initialize("pnlCam")
	pnlCam.Color = Colors.Black
	pnlCam.Visible = False
	Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)
	
	camScan.Initialize("camScan")
	pnlCam.AddView(camScan, 0, 0, Activity.Width, Activity.Height - 70dip)
	
	btnCamCancelar.Initialize("btnCamCancelar")
	btnCamCancelar.Text = "Cancelar"
	btnCamCancelar.TextColor = Colors.White
	Dim cdCamCancelar As ColorDrawable
	cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161), 0dip, 0dip, Colors.RGB(42, 83, 161))
	btnCamCancelar.Background = cdCamCancelar
	pnlCam.AddView(btnCamCancelar, 0, Activity.Height - 70dip, Activity.Width, 70dip)
	
	LoadPedidos
End Sub

Sub btnListaVoltar_Click
	Activity.Finish
End Sub

Sub edtQr_TextChanged (Old As String, New As String)
	If pnlScan.IsInitialized = False Or pnlScan.Visible = False Then Return
	ScheduleAutoOk
End Sub

Sub edtQtdScan_TextChanged (Old As String, New As String)
	If pnlScan.IsInitialized = False Or pnlScan.Visible = False Then Return
	ScheduleAutoOk
End Sub

Private Sub ScheduleAutoOk
	If confScanMode = "CEGA" Then Return
	lastInputAt = DateTime.Now
	If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled = True
End Sub

Sub tmrAutoOk_Tick
	If pnlScan.IsInitialized = False Or pnlScan.Visible = False Then
		tmrAutoOk.Enabled = False
		Return
	End If
	If confScanMode = "CEGA" Then
		tmrAutoOk.Enabled = False
		Return
	End If
	If DateTime.Now - lastInputAt < 180 Then Return
	tmrAutoOk.Enabled = False
	Dim code As String = edtQr.Text.Trim
	If code.Length = 0 Then Return
	btnScanOk_Click
End Sub

Private Sub EnsureItensUI
	If pnlItensOverlay.IsInitialized Then Return
	
	pnlItensOverlay.Initialize("pnlItensOverlay")
	pnlItensOverlay.Color = Colors.ARGB(120, 0, 0, 0)
	pnlItensOverlay.Visible = False
	Activity.AddView(pnlItensOverlay, 0, 0, 100%x, 100%y)
	
	Dim wPanel As Int = 100%x - 24dip
	Dim hPanel As Int = 100%y - 110dip
	pnlItens.Initialize("")
	Dim cd As ColorDrawable
	cd.Initialize2(Colors.White, 12dip, 2dip, Colors.RGB(220, 220, 220))
	pnlItens.Background = cd
	pnlItens.Visible = False
	Activity.AddView(pnlItens, 12dip, 80dip, wPanel, hPanel)
	
	btnItensFechar.Initialize("btnItensFechar")
	btnItensFechar.Text = "Fechar"
	btnItensFechar.TextColor = Colors.White
	Dim cdFechar As ColorDrawable
	cdFechar.Initialize2(Colors.RGB(120, 120, 120), 10dip, 0dip, Colors.RGB(120, 120, 120))
	btnItensFechar.Background = cdFechar
	pnlItens.AddView(btnItensFechar, wPanel - 92dip, 12dip, 80dip, 44dip)
	
	clvItens.Initialize(Me, "clvItens")
	pnlItens.AddView(clvItens.AsView, 0, 68dip, wPanel, hPanel - 76dip)
End Sub

Private Sub ShowItensPanel
	EnsureItensUI
	pnlItensOverlay.Visible = True
	pnlItensOverlay.BringToFront
	pnlItens.Visible = True
	pnlItens.BringToFront
	clvItens.AsView.BringToFront
	btnItensFechar.BringToFront
	CallSubDelayed(Me, "RefreshItensList")
End Sub

Private Sub HideItensPanel
	If pnlItens.IsInitialized Then pnlItens.Visible = False
	If pnlItensOverlay.IsInitialized Then pnlItensOverlay.Visible = False
End Sub

Private Sub RefreshItensList
	If clvItens.IsInitialized = False Then Return
	If expectedQtyByProd.IsInitialized = False Then Return
	clvItens.Clear
	Dim w As Int = clvItens.AsView.Width
	If w <= 0 And pnlItens.IsInitialized Then w = pnlItens.Width
	If w <= 0 Then w = 100%x - 24dip
	Dim keys As List
	keys.Initialize
	For Each k As String In expectedQtyByProd.Keys
		keys.Add(k)
	Next
	keys.Sort(True)
	For Each cod As String In keys
		Dim expected As Double = ToDouble(expectedQtyByProd.Get(cod))
		Dim scanned As Double = 0
		If scannedQtyByProd.IsInitialized And scannedQtyByProd.ContainsKey(cod) Then scanned = ToDouble(scannedQtyByProd.Get(cod))
		clvItens.Add(CreateItensRow(cod, expected, scanned, w, 92dip), 92dip, cod)
	Next
End Sub

Private Sub CreateItensRow(codprod As String, expected As Double, scanned As Double, Width As Int, Height As Int) As Panel
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	
	Dim isDone As Boolean = (scanned + 0.000001 >= expected)
	Dim colorBipada As Int
	If isDone Then
		colorBipada = Colors.RGB(0, 100, 180)
	Else
		colorBipada = Colors.RGB(200, 0, 0)
	End If
	
	Dim colW As Int = (Width - 24dip) / 4
	
	Dim t1 As Label
	t1.Initialize("")
	t1.Text = "COD. PROD"
	t1.TextColor = Colors.Black
	t1.TextSize = 12
	t1.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(t1, 12dip, 8dip, colW, 18dip)
	
	Dim v1 As Label
	v1.Initialize("")
	v1.Text = codprod
	v1.TextColor = Colors.RGB(0, 100, 180)
	v1.TextSize = 16
	v1.Typeface = Typeface.DEFAULT_BOLD
	v1.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(v1, 12dip, 28dip, colW, 24dip)
	
	Dim t2 As Label
	t2.Initialize("")
	t2.Text = "QUANT."
	t2.TextColor = Colors.Black
	t2.TextSize = 12
	t2.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(t2, 12dip + colW, 8dip, colW, 18dip)
	
	Dim v2 As Label
	v2.Initialize("")
	v2.Text = NumberFormat2(expected, 1, 2, 2, False)
	v2.TextColor = Colors.RGB(0, 100, 180)
	v2.TextSize = 16
	v2.Typeface = Typeface.DEFAULT_BOLD
	v2.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(v2, 12dip + colW, 28dip, colW, 24dip)
	
	Dim t3 As Label
	t3.Initialize("")
	t3.Text = "QTD. BIPADA"
	t3.TextColor = Colors.Black
	t3.TextSize = 12
	t3.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(t3, 12dip + colW * 2, 8dip, colW, 18dip)
	
	Dim v3 As Label
	v3.Initialize("")
	v3.Text = NumberFormat2(scanned, 1, 2, 2, False)
	v3.TextColor = colorBipada
	v3.TextSize = 16
	v3.Typeface = Typeface.DEFAULT_BOLD
	v3.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(v3, 12dip + colW * 2, 28dip, colW, 24dip)
	
	Dim t4 As Label
	t4.Initialize("")
	t4.Text = "%"
	t4.TextColor = Colors.Black
	t4.TextSize = 12
	t4.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(t4, 12dip + colW * 3, 8dip, colW, 18dip)
	
	Dim pct As Double = 0
	If expected > 0 Then pct = (scanned / expected) * 100
	Dim colorPct As Int
	If pct + 0.000001 >= 100 Then
		colorPct = Colors.RGB(0, 150, 0)
	Else
		colorPct = Colors.RGB(200, 0, 0)
	End If
	Dim v4 As Label
	v4.Initialize("")
	v4.Text = NumberFormat2(pct, 1, 0, 0, False) & "%"
	v4.TextColor = colorPct
	v4.TextSize = 16
	v4.Typeface = Typeface.DEFAULT_BOLD
	v4.Gravity = Gravity.LEFT + Gravity.TOP
	p.AddView(v4, 12dip + colW * 3, 28dip, colW, 24dip)
	
	Dim sep As Panel
	sep.Initialize("")
	sep.Color = Colors.RGB(220, 220, 220)
	p.AddView(sep, 12dip, Height - 2dip, Width - 24dip, 1dip)
	Return p
End Sub

Sub LoadPedidos
	clvNew.Clear
	clvNew.AsView.Color = Colors.White
	ProgressDialogShow2("Carregando pedidos para conferência...", False)
	Dim vSqlPedidos As String
	vSqlPedidos = "SELECT TOP 2 A.PEDORIG, ISNULL(A.CLIENTE, '') AS CLIENTE " & _
		"FROM AD_ACOMPWMS A WITH (NOLOCK) " & _
		"WHERE A.DTLIBERADO IS NOT NULL " & _
		"AND A.PEDORIG IS NOT NULL " & _
		"ORDER BY A.DTLIBERADO DESC"
	Wait For (ExecuteRowsWithStatus(vSqlPedidos)) Complete (rPed As Map)
	If rPed.IsInitialized = False Or rPed.GetDefault("OK", False) = False Then
		ProgressDialogHide()
		Msgbox("Erro ao carregar pedidos: " & rPed.GetDefault("MSG", ""), "")
		Return
	End If
	Dim rowsPedidos As List = ObjToList(rPed.Get("ROWS"))
	If rowsPedidos.IsInitialized = False Or rowsPedidos.Size = 0 Then
		ProgressDialogHide()
		Msgbox("Sem pedidos liberados nos últimos 5 dias.", "")
		Return
	End If
	For i = 0 To rowsPedidos.Size - 1
		Dim elementData As List = rowsPedidos.Get(i)
		Dim pedorig As String = ("" & elementData.Get(0)).Trim
		Dim cliente As String = ""
		If elementData.IsInitialized And elementData.Size > 1 Then cliente = ("" & elementData.Get(1)).Trim
		Dim nunota As String = ""
		Dim numnota As String = ""
		Dim pedsepara As String = ""
		Dim tag As Map
		tag.Initialize
		tag.Put("NUMNOTA", numnota)
		tag.Put("NUNOTA", nunota)
		tag.Put("PEDORIG", pedorig)
		tag.Put("PEDSEPARA", pedsepara)
		tag.Put("CLIENTE", cliente)
		clvNew.Add(CreateItem(pedorig, nunota, pedsepara, clvNew.AsView.Width, 64dip), 64dip, tag)
	Next
	ProgressDialogHide()
End Sub

Private Sub CreatePedidoItem(codprod As String, descrprod As String, qtd As Double, Width As Int, Height As Int) As Panel
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.RGB(248, 248, 248)
	Dim innerW As Int = Width - 24dip
	Dim leftW As Int = 110dip
	Dim rightW As Int = 90dip
	Dim midW As Int = innerW - leftW - rightW - 12dip
	If midW < 80dip Then midW = 80dip
	
	Dim lblCod As Label
	lblCod.Initialize("")
	lblCod.Text = codprod
	lblCod.TextColor = Colors.RGB(0, 100, 180)
	lblCod.TextSize = 16
	lblCod.Typeface = Typeface.DEFAULT_BOLD
	lblCod.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICAL
	p.AddView(lblCod, 18dip, 0, leftW, Height)
	
	Dim lblDesc As Label
	lblDesc.Initialize("")
	lblDesc.Text = descrprod
	lblDesc.TextColor = Colors.Black
	lblDesc.TextSize = 13
	lblDesc.Gravity = Gravity.LEFT + Gravity.CENTER_VERTICAL
	p.AddView(lblDesc, 18dip + leftW, 0, midW, Height)
	
	Dim lblQtd As Label
	lblQtd.Initialize("")
	If qtd > 0 Then
		lblQtd.Text = NumberFormat2(qtd, 1, 0, 2, False)
	Else
		lblQtd.Text = ""
	End If
	lblQtd.TextColor = Colors.Black
	lblQtd.TextSize = 15
	lblQtd.Typeface = Typeface.DEFAULT_BOLD
	lblQtd.Gravity = Gravity.RIGHT + Gravity.CENTER_VERTICAL
	p.AddView(lblQtd, Width - 12dip - rightW, 0, rightW, Height)
	
	Dim sep As Panel
	sep.Initialize("")
	sep.Color = Colors.RGB(230, 230, 230)
	p.AddView(sep, 12dip, Height - 1dip, Width - 24dip, 1dip)
	Return p
End Sub

Sub CreateItem(pedorig As String, nunota As String, pedsepara As String, Width As Int, Height As Int) As Panel
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	Dim xLeft As Int = 12dip
	
	Dim leftTitle As Label
	leftTitle.Initialize("")
	leftTitle.Text = "PED. ORIGEM"
	leftTitle.TextColor = Colors.Black
	leftTitle.TextSize = 14
	leftTitle.Gravity = Gravity.CENTER_HORIZONTAL + Gravity.TOP
	p.AddView(leftTitle, xLeft, 6dip, Width - 24dip, 20dip)
	
	Dim leftValue As Label
	leftValue.Initialize("")
	leftValue.Text = pedorig
	leftValue.TextColor = Colors.RGB(0, 100, 180)
	leftValue.TextSize = 22
	leftValue.Typeface = Typeface.DEFAULT_BOLD
	leftValue.Gravity = Gravity.CENTER_HORIZONTAL + Gravity.BOTTOM
	p.AddView(leftValue, xLeft, 26dip, Width - 24dip, Height - 32dip)
	
	Dim sep As Panel
	sep.Initialize("")
	sep.Color = Colors.RGB(42, 83, 161)
	p.AddView(sep, 12dip, Height - 2dip, Width - 24dip, 1dip)
	Return p
End Sub

Sub clvNew_ItemClick (Index As Int, Value As Object)
	Dim tag As Map = Value
	currentItem = tag
	GNunota = 0
	expectedNunota = ""
	CallSubDelayed(Me, "PrefetchPedidoCache")
	If pnlChoiceOverlay.IsInitialized = False Then
		pnlChoiceOverlay.Initialize("pnlChoiceOverlay")
		pnlChoiceOverlay.Color = Colors.ARGB(120, 0, 0, 0)
		pnlChoiceOverlay.Enabled = True
		Activity.AddView(pnlChoiceOverlay, 0, 0, 100%x, 100%y)
	End If
	pnlChoiceOverlay.Visible = True
	pnlChoiceOverlay.BringToFront
	
	If pnlChoice.IsInitialized = False Then
		pnlChoice.Initialize("")
		Dim cd As ColorDrawable
		cd.Initialize2(Colors.White, 12dip, 2dip, Colors.RGB(220, 220, 220))
		pnlChoice.Background = cd
		Activity.AddView(pnlChoice, 12dip, 80dip, 100%x - 24dip, 214dip)
		
		Dim btnUma As Button
		btnUma.Initialize("btnUma")
		btnUma.Text = "Bipagem um à um"
		btnUma.TextColor = Colors.White
		Dim cdUma As ColorDrawable
		cdUma.Initialize2(Colors.RGB(42, 83, 161), 10dip, 0dip, Colors.RGB(42, 83, 161))
		btnUma.Background = cdUma
		pnlChoice.AddView(btnUma, 12dip, 12dip, pnlChoice.Width - 24dip, 48dip)
		
		Dim btnCega As Button
		btnCega.Initialize("btnCega")
		btnCega.Text = "Conferência cega"
		btnCega.TextColor = Colors.White
		Dim cdCega As ColorDrawable
		cdCega.Initialize2(Colors.RGB(42, 83, 161), 10dip, 0dip, Colors.RGB(42, 83, 161))
		btnCega.Background = cdCega
		pnlChoice.AddView(btnCega, 12dip, 68dip, pnlChoice.Width - 24dip, 48dip)
		
		Dim btnCancelar As Button
		btnCancelar.Initialize("btnCancelar")
		btnCancelar.Text = "Cancelar"
		btnCancelar.TextColor = Colors.White
		Dim cdCancelar As ColorDrawable
		cdCancelar.Initialize2(Colors.RGB(120, 120, 120), 10dip, 0dip, Colors.RGB(120, 120, 120))
		btnCancelar.Background = cdCancelar
		pnlChoice.AddView(btnCancelar, 12dip, 124dip, pnlChoice.Width - 24dip, 48dip)
	End If
	pnlChoice.Visible = True
	pnlChoice.BringToFront
End Sub

Sub PrefetchPedidoCache
	If currentItem.IsInitialized = False Then Return
	Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
	If pedorig = "" Then Return
	ProgressDialogShow2("Carregando itens do pedido...", False)
	Wait For (EnsurePedidoCache(pedorig)) Complete (ok As Boolean)
	ProgressDialogHide
End Sub

Private Sub PrepareExpectedFromCurrentItem As Boolean
	If currentItem.IsInitialized = False Then Return False
	Dim itemsObj As Object = currentItem.Get("ITEMS")
	If itemsObj = Null Then Return False
	Dim m As Map
	Try
		m = itemsObj
	Catch
		Return False
	End Try
	If m.IsInitialized = False Or m.Size = 0 Then Return False
	expectedQtyByProd.Initialize
	scannedQtyByProd.Initialize
	For Each k As String In m.Keys
		expectedQtyByProd.Put(k, ToDouble(m.Get(k)))
		scannedQtyByProd.Put(k, 0.0)
	Next
	Dim erpNun As String = NormalizeNum(currentItem.Get("NUNOTA_CAB"))
	If erpNun <> "" Then
		expectedNunota = erpNun
	Else
		expectedNunota = NormalizeNum(currentItem.Get("NUNOTA_WMS"))
	End If
	Return True
End Sub

Sub pnlChoiceOverlay_Click
	CloseChoiceModal
End Sub

Private Sub CloseChoiceModal
	If pnlChoice.IsInitialized Then pnlChoice.Visible = False
	If pnlChoiceOverlay.IsInitialized Then pnlChoiceOverlay.Visible = False
End Sub

Private Sub ShowChoiceModal
	If pnlChoiceOverlay.IsInitialized Then
		pnlChoiceOverlay.Visible = True
		pnlChoiceOverlay.BringToFront
	End If
	If pnlChoice.IsInitialized Then
		pnlChoice.Visible = True
		pnlChoice.BringToFront
	End If
End Sub

Private Sub ShowCamScanner
	If pnlCam.IsInitialized = False Then Return
	pnlCam.Visible = True
	pnlCam.BringToFront
	CallSubDelayed(Me, "StartCamScan")
End Sub

Private Sub StartCamScan
	If pnlCam.IsInitialized = False Then Return
	If pnlCam.Visible = False Then Return
	If camScan.IsInitialized Then camScan.startScan
End Sub

Private Sub HideCamScanner
	If camScan.IsInitialized Then camScan.stopScan
	If pnlCam.IsInitialized Then pnlCam.Visible = False
End Sub

Sub btnUma_Click
	CloseChoiceModal
	confScanMode = "UMA"
	edtQtdScan.Visible = False
	If btnScanConcluir.IsInitialized Then btnScanConcluir.Visible = False
	StartConfScan
End Sub

Sub btnCega_Click
	CloseChoiceModal
	confScanMode = "CEGA"
	edtQtdScan.Visible = True
	If btnScanConcluir.IsInitialized Then btnScanConcluir.Visible = True
	Dim pedorig As String = ""
	Dim cliente As String = ""
	If currentItem.IsInitialized Then
		pedorig = ("" & currentItem.Get("PEDORIG")).Trim
		cliente = ("" & currentItem.Get("CLIENTE")).Trim
	End If
	If pedorig = "" Then
		SafeMsg("Pedido sem PEDORIG.", "Wms")
		ShowChoiceModal
		Return
	End If
	ProgressDialogShow2("Validando aprovação...", False)
	Wait For (IsPeriodoAprovacaoAtivoNow) Complete (periodOk As Boolean)
	If periodOk Then
		ProgressDialogHide
		Dim cod As Long = 0
		Wait For (ResolveConfCodByPed("PEDIORIG", pedorig)) Complete (codFound As Long)
		cod = codFound
		If cod <= 0 Then
			Wait For (ResolveNextConfCod) Complete (cod As Long)
			If cod > 0 Then
				Dim lfIns As Map
				lfIns.Initialize
				lfIns.Put("PEDIORIG", pedorig)
				lfIns.Put("CLIENTE", ("" & currentItem.GetDefault("CLIENTE","")).Trim)
				lfIns.Put("SITUACAO", "Em Conferencia")
				lfIns.Put("APROVCONF", "1")
				lfIns.Put("NOMECONF", GetNomeConf)
				Wait For (SaveAdConfWms(cod, lfIns)) Complete (rIns As Map)
			End If
		End If
		If cod > 0 Then
			Wait For (UpdateAdConfWmsIniCon(cod)) Complete (rIni2 As Map)
		End If
		StartConfScan
		Return
	End If
	Wait For (EnsureConfAprovacaoCega(pedorig, cliente)) Complete (res As Map)
	ProgressDialogHide
	If res.IsInitialized = False Or res.GetDefault("OK", False) = False Then
		SafeMsg("Erro ao solicitar/verificar aprovação: " & res.GetDefault("MSG", ""), "Wms")
		confScanMode = ""
		ShowChoiceModal
		Return
	End If
	If res.GetDefault("APROVADO", False) = False Then
		SafeMsg("Aguardando Aprovação para Conferência.", "Wms")
		confScanMode = ""
		ShowChoiceModal
		Return
	End If
	Dim cod As Long = 0
	Try
		cod = res.GetDefault("COD", 0)
	Catch
		cod = 0
	End Try
	If cod <= 0 Then
		Wait For (ResolveConfCodByPed("PEDIORIG", pedorig)) Complete (codFound As Long)
		cod = codFound
	End If
	If cod > 0 Then
		Wait For (UpdateAdConfWmsIniCon(cod)) Complete (rIni As Map)
		If rIni.IsInitialized = False Or rIni.GetDefault("OK", False) = False Then
			SafeMsg("Falha ao atualizar AD_CONFWMS (DHINICON): " & rIni.GetDefault("MSG", ""), "Wms")
		End If
	End If
	StartConfScan
End Sub

Private Sub IsPeriodoAprovacaoAtivoNow As ResumableSub
	Dim vSql As String = "SELECT CASE WHEN ISNULL(ATIVO,0)=1 AND GETDATE() BETWEEN DTINICICO AND DTFIM THEN 1 ELSE 0 END AS OK FROM AD_CONFPERWMS WITH (NOLOCK) WHERE ID = 1"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return False
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return False
	Dim row As List = rows.Get(0)
	If row.IsInitialized = False Or row.Size = 0 Then Return False
	Try
		Dim v As String = "" & row.Get(0)
		Return (v = "1")
	Catch
		Return False
	End Try
End Sub

Sub btnItens_Click
	CloseChoiceModal
End Sub

Private Sub StartConfScan
	pendingHasScan = False
	pendingNunotaSc = ""
	pendingCodprodSc = ""
	Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
	If pedorig = "" Then
		ToastMessageShow("Pedido sem PEDORIG.", True)
		ShowChoiceModal
		Return
	End If
	ProgressDialogShow2("Carregando itens do pedido...", False)
	Wait For (EnsurePedidoCache(pedorig)) Complete (ok As Boolean)
	ProgressDialogHide
	If ok = False Then
		ToastMessageShow("Não foi possível carregar os itens do pedido.", True)
		ShowChoiceModal
		Return
	End If
	pnlScan.Visible = True
	pnlScan.BringToFront
	edtQr.Text = ""
	edtQtdScan.Text = ""
	edtQr.RequestFocus
	UpdateScanInfo("")
End Sub

Sub btnScanVoltar_Click
	If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled = False
	pnlScan.Visible = False
	ShowChoiceModal
End Sub

Sub btnScanCancelar_Click
	If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled = False
	Dim pedorig As String = ""
	If currentItem.IsInitialized Then pedorig = ("" & currentItem.Get("PEDORIG")).Trim
	If pedorig <> "" Then DbResetScanned(pedorig)
	If pedorig <> "" Then
		Dim cod As Long = 0
		Wait For (ResolveConfCodByPed("PEDIORIG", pedorig)) Complete (cod As Long)
		If cod > 0 Then
			Dim lf As Map
			lf.Initialize
			lf.Put("SITUACAO", "Aguardando Aprovação")
			lf.Put("APROVCONF", "0")
			Wait For (SaveAdConfWms(cod, lf)) Complete (rU As Map)
		End If
	End If
	If expectedQtyByProd.IsInitialized Then expectedQtyByProd.Clear
	If scannedQtyByProd.IsInitialized Then
		Dim keys As List
		keys.Initialize
		For Each k As String In scannedQtyByProd.Keys
			keys.Add(k)
		Next
		For i = 0 To keys.Size - 1
			scannedQtyByProd.Put(keys.Get(i), 0.0)
		Next
	End If
	activePedOrig = ""
	expectedNunota = ""
	pendingHasScan = False
	pendingNunotaSc = ""
	pendingCodprodSc = ""
	pnlScan.Visible = False
	HideItensPanel
	ShowChoiceModal
End Sub

Sub btnCancelar_Click
	CloseChoiceModal
End Sub

Sub btnCamCancelar_Click
	HideCamScanner
	ShowChoiceModal
End Sub

Sub camScan_result_found(retval As String)
	HideCamScanner
	If retval = Null Then
		ShowChoiceModal
		Return
	End If
	Dim code As String = retval.Trim
	If code.Length = 0 Then
		ShowChoiceModal
		Return
	End If
	If confScanMode = "CEGA" Then
		pnlScan.Visible = True
		pnlScan.BringToFront
		edtQr.Text = code
		edtQtdScan.Text = ""
		CallSubDelayed(Me, "CegaPrefillFromQr")
		Return
	End If
	edtQr.Text = code
	btnScanOk_Click
End Sub

Sub Activity_KeyPress (KeyCode As Int) As Boolean
	If pnlScan.IsInitialized And pnlScan.Visible And KeyCode = KeyCodes.KEYCODE_ENTER Then
		If confScanMode = "CEGA" Then
			Dim qtdTxt As String = ""
			If edtQtdScan.IsInitialized And edtQtdScan.Visible Then qtdTxt = edtQtdScan.Text.Trim
			If qtdTxt.Length > 0 Then
				btnScanOk_Click
			Else
				CallSubDelayed(Me, "CegaPrefillFromQr")
			End If
			Return True
		End If
		btnScanOk_Click
		Return True
	End If
	Return False
End Sub

Sub edtQr_EnterPressed
	If confScanMode = "CEGA" Then
		CallSubDelayed(Me, "CegaPrefillFromQr")
		Return
	End If
	btnScanOk_Click
End Sub

Sub edtQtdScan_EnterPressed
	btnScanOk_Click
End Sub

Sub btnScanConcluir_Click
	btnScanOk_Click
End Sub

Sub btnScanFinalizar_Click
	If currentItem.IsInitialized = False Then Return
	If scanBusy Then Return
	scanBusy = True
	Try
		ProgressDialogShow2("Verificando dados do pedido...", False)
		Wait For (VerifyConferenceComplete) Complete (ok As Boolean)
		ProgressDialogHide
		If ok Then
			Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
			Dim cod As Long = 0
			If pedorig <> "" Then
				Wait For (ResolveConfCodByPed("PEDIORIG", pedorig)) Complete (codFound As Long)
				cod = codFound
			End If
			If cod > 0 Then
				Wait For (UpdateAdConfWmsFimCon(cod)) Complete (rFim As Map)
				If rFim.IsInitialized = False Or rFim.GetDefault("OK", False) = False Then
					SafeMsg("Conferência concluída, mas falhou ao atualizar AD_CONFWMS: " & rFim.GetDefault("MSG", ""), "Wms")
				End If
			Else
				SafeMsg("Conferência concluída, mas não foi possível localizar o registro em AD_CONFWMS.", "Wms")
			End If
			ShowMessageModal("CONFERÊNCIA CONCLUÍDA COM SUCESSO!", Colors.RGB(0, 150, 0), "CONF")
		Else
			ShowMessageModal("Ainda existem itens pendentes.", Colors.RGB(200, 0, 0), "ITEM")
		End If
	Catch
		ProgressDialogHide
		Msgbox("Erro: " & LastException.Message, "")
	End Try
	scanBusy = False
End Sub

Sub btnScanOk_Click
	If currentItem.IsInitialized = False Then Return
	If scanBusy Then Return
	scanBusy = True
	If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled = False
	Try
		Dim code As String = edtQr.Text.Trim
		If code.Length = 0 Then
			scanBusy = False
			Return
		End If
		Dim parsed As Map = ParseProdQty(code)
		Dim codprodSc As String = NormalizeNum(parsed.GetDefault("CODPROD", ""))
		Dim quantFromCode As Double = parsed.GetDefault("QUANT", 0.0)
		Dim parsedOk As Boolean = (codprodSc <> "")
		If parsedOk = False Then
			If IsNumber(code) Then
				codprodSc = NormalizeNum(code)
				quantFromCode = 0
			Else
				ToastMessageShow("Leitura inválida. Esperado: CODPRODQQUANT (ex: 12045677Q12)", True)
				edtQr.Text = ""
				edtQr.RequestFocus
				scanBusy = False
				Return
			End If
		End If
		
		Dim quantSc As Double
		If confScanMode = "CEGA" Then
			Dim qtdTxt As String = edtQtdScan.Text.Trim.Replace(",", ".")
			If qtdTxt.Length = 0 Then
				ApplyCegaScanCode(code)
				scanBusy = False
				Return
			End If
			If IsNumber(qtdTxt) = False Then
				ToastMessageShow("Quantidade inválida.", False)
				edtQtdScan.RequestFocus
				scanBusy = False
				Return
			End If
			quantSc = qtdTxt
			If quantSc <= 0 Then
				ToastMessageShow("Quantidade inválida.", False)
				edtQtdScan.RequestFocus
				scanBusy = False
				Return
			End If
		Else
			If quantFromCode > 0 Then
				quantSc = quantFromCode
			Else
				quantSc = 1
			End If
		End If
		
		Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
		If pedorig = "" Then
			ToastMessageShow("Pedido sem PEDORIG.", True)
			pnlScan.Visible = False
			ShowChoiceModal
			scanBusy = False
			Return
		End If
		If activePedOrig <> pedorig Then
			If DbLoadPedido(pedorig) = False Then
				activePedOrig = pedorig
				If expectedQtyByProd.IsInitialized Then expectedQtyByProd.Clear Else expectedQtyByProd.Initialize
				If scannedQtyByProd.IsInitialized Then scannedQtyByProd.Clear Else scannedQtyByProd.Initialize
			End If
		End If
		If expectedQtyByProd.IsInitialized = False Then expectedQtyByProd.Initialize
		If scannedQtyByProd.IsInitialized = False Then scannedQtyByProd.Initialize
		
		If expectedQtyByProd.ContainsKey(codprodSc) = False Then
			Dim expCache As Double = DbGetExpectedQty(pedorig, codprodSc)
			If expCache > 0 Then
				expectedQtyByProd.Put(codprodSc, expCache)
				scannedQtyByProd.Put(codprodSc, DbGetScannedQty(pedorig, codprodSc))
			Else
				Wait For (ResolveExpectedQtyByPedOrigCodProd(pedorig, codprodSc)) Complete (exp As Double)
				If exp < 0 Then
					Msgbox("Erro ao consultar itens no Sankhya: " & lastResolveErrorMsg, "")
					edtQr.RequestFocus
					scanBusy = False
					Return
				End If
				If exp = 0 Then
					ToastMessageShow("O produto " & codprodSc & " não pertence a esse pedido. 12045677Q12", True)
					edtQr.Text = ""
					edtQtdScan.Text = ""
					If confScanMode = "CEGA" Then
						edtQtdScan.RequestFocus
					Else
						edtQr.RequestFocus
					End If
					scanBusy = False
					Return
				End If
				expectedQtyByProd.Put(codprodSc, exp)
				If scannedQtyByProd.ContainsKey(codprodSc) = False Then scannedQtyByProd.Put(codprodSc, 0.0)
				DbUpsertExpected(pedorig, codprodSc, exp)
			End If
		End If
		
		Dim expected As Double = ToDouble(expectedQtyByProd.Get(codprodSc))
		Dim scanned As Double = 0
		If scannedQtyByProd.IsInitialized And scannedQtyByProd.ContainsKey(codprodSc) Then scanned = ToDouble(scannedQtyByProd.Get(codprodSc))
		Dim remaining As Double = expected - scanned
		If remaining <= 0 Then
			ShowMessageModal("PRODUTO " & codprodSc & " JÁ ESTÁ NO TOTAL.", Colors.RGB(0, 150, 0), "ITEM")
			UpdateScanInfo(codprodSc)
			edtQr.Text = ""
			edtQtdScan.Text = ""
			edtQr.RequestFocus
			scanBusy = False
			Return
		End If
		
		If quantSc > remaining + 0.000001 Then
			ShowMessageModal("QUANTIDADE MAIOR QUE O NECESSÁRIO." & CRLF & "RESTANTE: " & NumberFormat2(remaining, 1, 2, 2, False), Colors.RGB(200, 0, 0), "ITEM")
			If confScanMode = "CEGA" Then
				edtQtdScan.RequestFocus
			Else
				edtQr.Text = ""
				edtQr.RequestFocus
			End If
			scanBusy = False
			Return
		End If
		
		Dim addQty As Double = quantSc
		Dim newScanned As Double = scanned + addQty
		scannedQtyByProd.Put(codprodSc, newScanned)
		DbSetScanned(pedorig, codprodSc, newScanned)
		UpdateScanInfo(codprodSc)
		
		If newScanned + 0.000001 >= expected Then
			ShowMessageModal("PRODUTO " & codprodSc & " ATINGIU O TOTAL.", Colors.RGB(0, 150, 0), "ITEM")
		End If
		
		pendingHasScan = False
		pendingNunotaSc = ""
		pendingCodprodSc = ""
		edtQr.Text = ""
		edtQtdScan.Text = ""
		
		edtQr.RequestFocus
	Catch
		Msgbox("Erro: " & LastException.Message, "")
	End Try
	scanBusy = False
End Sub

Private Sub IsAllDone As Boolean
	Return False
End Sub

Private Sub VerifyConferenceComplete As ResumableSub
	If currentItem.IsInitialized = False Then Return False
	Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
	If pedorig = "" Then Return False
	If activePedOrig <> pedorig Or expectedQtyByProd.IsInitialized = False Or expectedQtyByProd.Size = 0 Then
		If DbLoadPedido(pedorig) = False Then Return False
	End If
	If expectedQtyByProd.IsInitialized = False Or expectedQtyByProd.Size = 0 Then Return False
	If scannedQtyByProd.IsInitialized = False Then scannedQtyByProd.Initialize
	
	For Each cod As String In expectedQtyByProd.Keys
		Dim exp As Double = ToDouble(expectedQtyByProd.Get(cod))
		Dim sc As Double = 0
		If scannedQtyByProd.ContainsKey(cod) Then sc = ToDouble(scannedQtyByProd.Get(cod))
		If sc + 0.000001 < exp Then Return False
	Next
	Return True
End Sub

Private Sub EnsureConfCacheTables
	If confCacheReady Then Return
	Try
		If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfPedCache'") = 0 Then
			Main.SQL1.ExecNonQuery("CREATE TABLE tbConfPedCache (PEDORIG TEXT PRIMARY KEY, DTCACHE INTEGER)")
		End If
		If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfItemCache'") = 0 Then
			Main.SQL1.ExecNonQuery("CREATE TABLE tbConfItemCache (PEDORIG TEXT, CODPROD TEXT, QTDE float, QTDBIP float, PRIMARY KEY (PEDORIG, CODPROD))")
		End If
	Catch
	End Try
	confCacheReady = True
End Sub

Private Sub EnsurePedidoCache(pedorig As String) As ResumableSub
	EnsureConfCacheTables
	If DbLoadPedido(pedorig) Then Return True
	Wait For (FetchAndStorePedidoItens(pedorig)) Complete (ok As Boolean)
	If ok Then DbLoadPedido(pedorig)
	Return ok
End Sub

Private Sub FetchAndStorePedidoItens(pedorig As String) As ResumableSub
	EnsureConfCacheTables
	Dim pedEsc As String = pedorig.Replace("'", "''")
	Dim vSql As String = "SELECT CODPROD, SUM(QTDDEST) AS QTD " & _
		"FROM AD_EXPEDIWMS WITH (NOLOCK) " & _
		"WHERE LTRIM(RTRIM(PEDORIG)) = '" & pedEsc & "' " & _
		"GROUP BY CODPROD"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then Return False
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return False
	
	Dim prevScanned As Map
	prevScanned.Initialize
	Try
		Dim cPrev As Cursor = Main.SQL1.ExecQuery2("SELECT CODPROD, QTDBIP FROM tbConfItemCache WHERE PEDORIG=?", Array As String(pedorig))
		For i = 0 To cPrev.RowCount - 1
			cPrev.Position = i
			prevScanned.Put("" & cPrev.GetString("CODPROD"), ToDouble(cPrev.GetDouble("QTDBIP")))
		Next
		cPrev.Close
	Catch
	End Try
	
	Main.SQL1.BeginTransaction
	Try
		Main.SQL1.ExecNonQuery2("DELETE FROM tbConfItemCache WHERE PEDORIG=?", Array As String(pedorig))
		For i = 0 To rows.Size - 1
			Dim elementData As List = rows.Get(i)
			Dim cod As String = NormalizeNum(elementData.Get(0))
			Dim exp As Double = ToDouble(elementData.Get(1))
			If cod = "" Then Continue
			Dim sc As Double = ToDouble(prevScanned.GetDefault(cod, 0.0))
			If sc > exp Then sc = exp
			Main.SQL1.ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)", _
				Array As Object(pedorig, cod, exp, sc))
		Next
		Main.SQL1.ExecNonQuery2("INSERT OR REPLACE INTO tbConfPedCache (PEDORIG, DTCACHE) VALUES (?,?)", Array As Object(pedorig, DateTime.Now))
		Main.SQL1.TransactionSuccessful
	Catch
	End Try
	Main.SQL1.EndTransaction
	
	Return True
End Sub

Private Sub DbLoadPedido(pedorig As String) As Boolean
	EnsureConfCacheTables
	Try
		Dim c As Cursor = Main.SQL1.ExecQuery2("SELECT CODPROD, QTDE, QTDBIP FROM tbConfItemCache WHERE PEDORIG=? ORDER BY CODPROD", Array As String(pedorig))
		If c.RowCount = 0 Then
			c.Close
			Return False
		End If
		activePedOrig = pedorig
		If expectedQtyByProd.IsInitialized Then expectedQtyByProd.Clear Else expectedQtyByProd.Initialize
		If scannedQtyByProd.IsInitialized Then scannedQtyByProd.Clear Else scannedQtyByProd.Initialize
		For i = 0 To c.RowCount - 1
			c.Position = i
			Dim cod As String = NormalizeNum(c.GetString("CODPROD"))
			If cod = "" Then Continue
			expectedQtyByProd.Put(cod, ToDouble(c.GetDouble("QTDE")))
			scannedQtyByProd.Put(cod, ToDouble(c.GetDouble("QTDBIP")))
		Next
		c.Close
		Return True
	Catch
		Return False
	End Try
End Sub

Private Sub DbGetExpectedQty(pedorig As String, codprod As String) As Double
	EnsureConfCacheTables
	Try
		Dim c As Cursor = Main.SQL1.ExecQuery2("SELECT QTDE FROM tbConfItemCache WHERE PEDORIG=? AND CODPROD=?", Array As String(pedorig, codprod))
		If c.RowCount = 0 Then
			c.Close
			Return 0.0
		End If
		c.Position = 0
		Dim v As Double = ToDouble(c.GetDouble("QTDE"))
		c.Close
		Return v
	Catch
		Return 0.0
	End Try
End Sub

Private Sub DbGetScannedQty(pedorig As String, codprod As String) As Double
	EnsureConfCacheTables
	Try
		Dim c As Cursor = Main.SQL1.ExecQuery2("SELECT QTDBIP FROM tbConfItemCache WHERE PEDORIG=? AND CODPROD=?", Array As String(pedorig, codprod))
		If c.RowCount = 0 Then
			c.Close
			Return 0.0
		End If
		c.Position = 0
		Dim v As Double = ToDouble(c.GetDouble("QTDBIP"))
		c.Close
		Return v
	Catch
		Return 0.0
	End Try
End Sub

Private Sub DbUpsertExpected(pedorig As String, codprod As String, expected As Double)
	EnsureConfCacheTables
	Dim scanned As Double = DbGetScannedQty(pedorig, codprod)
	If scanned > expected Then scanned = expected
	Try
		Main.SQL1.ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)", _
			Array As Object(pedorig, codprod, expected, scanned))
	Catch
	End Try
End Sub

Private Sub DbSetScanned(pedorig As String, codprod As String, scanned As Double)
	EnsureConfCacheTables
	Dim expected As Double = DbGetExpectedQty(pedorig, codprod)
	If expected > 0 And scanned > expected Then scanned = expected
	Try
		Main.SQL1.ExecNonQuery2("INSERT OR REPLACE INTO tbConfItemCache (PEDORIG, CODPROD, QTDE, QTDBIP) VALUES (?,?,?,?)", _
			Array As Object(pedorig, codprod, expected, scanned))
	Catch
	End Try
End Sub

Private Sub DbResetScanned(pedorig As String)
	EnsureConfCacheTables
	Try
		Main.SQL1.ExecNonQuery2("UPDATE tbConfItemCache SET QTDBIP=0 WHERE PEDORIG=?", Array As String(pedorig))
	Catch
	End Try
End Sub

Private Sub UpdateScanInfo(codprod As String)
	If codprod = "" Or expectedQtyByProd.IsInitialized = False Or expectedQtyByProd.ContainsKey(codprod) = False Then
		lblScanCodValue.Text = ""
		lblScanQuantValue.Text = ""
		lblScanBipadaValue.Text = ""
		lblScanPctValue.Text = ""
		Return
	End If
	Dim expected As Double = ToDouble(expectedQtyByProd.Get(codprod))
	Dim scanned As Double = 0
	If scannedQtyByProd.IsInitialized And scannedQtyByProd.ContainsKey(codprod) Then scanned = ToDouble(scannedQtyByProd.Get(codprod))
	Dim pct As Double = 0
	If expected > 0 Then pct = (scanned / expected) * 100
	
	lblScanCodValue.Text = codprod
	lblScanQuantValue.Text = NumberFormat2(expected, 1, 2, 2, False)
	lblScanBipadaValue.Text = NumberFormat2(scanned, 1, 2, 2, False)
	If scanned + 0.000001 < expected Then
		lblScanBipadaValue.TextColor = Colors.RGB(200, 0, 0)
	Else
		lblScanBipadaValue.TextColor = Colors.RGB(0, 100, 180)
	End If
	lblScanPctValue.Text = NumberFormat2(pct, 1, 1, 1, False) & "%"
	If pct + 0.000001 >= 100 Then
		lblScanPctValue.TextColor = Colors.RGB(0, 150, 0)
	Else
		lblScanPctValue.TextColor = Colors.RGB(200, 0, 0)
	End If
End Sub

Private Sub EnsureDoneUI
	If pnlDoneOverlay.IsInitialized Then Return
	
	pnlDoneOverlay.Initialize("pnlDoneOverlay")
	pnlDoneOverlay.Color = Colors.ARGB(120, 0, 0, 0)
	pnlDoneOverlay.Visible = False
	Activity.AddView(pnlDoneOverlay, 0, 0, 100%x, 100%y)
	
	pnlDone.Initialize("")
	Dim cd As ColorDrawable
	cd.Initialize2(Colors.White, 12dip, 2dip, Colors.RGB(220, 220, 220))
	pnlDone.Background = cd
	pnlDone.Visible = False
	Activity.AddView(pnlDone, 24dip, 140dip, 100%x - 48dip, 220dip)
	
	lblDone.Initialize("")
	lblDone.Text = ""
	lblDone.TextColor = Colors.RGB(0, 150, 0)
	lblDone.TextSize = 22
	lblDone.Typeface = Typeface.DEFAULT_BOLD
	lblDone.SingleLine = False
	lblDone.Gravity = Gravity.CENTER
	pnlDone.AddView(lblDone, 12dip, 24dip, pnlDone.Width - 24dip, 120dip)
	
	btnDoneVoltar.Initialize("btnDoneVoltar")
	btnDoneVoltar.Text = "OK"
	btnDoneVoltar.TextColor = Colors.White
	Dim cdBtn As ColorDrawable
	cdBtn.Initialize2(Colors.RGB(42, 83, 161), 10dip, 0dip, Colors.RGB(42, 83, 161))
	btnDoneVoltar.Background = cdBtn
	pnlDone.AddView(btnDoneVoltar, 12dip, pnlDone.Height - 56dip, pnlDone.Width - 24dip, 44dip)
End Sub

Private Sub ShowMessageModal(msg As String, color As Int, action As String)
	EnsureDoneUI
	doneAction = action
	lblDone.Text = msg
	lblDone.TextColor = color
	lblDone.TextSize = 22
	btnDoneVoltar.Text = "OK"
	If pnlDone.IsInitialized Then pnlDone.Top = 70dip
	ShowDoneModal
End Sub

Private Sub ShowDoneModal
	EnsureDoneUI
	pnlDoneOverlay.Visible = True
	pnlDoneOverlay.BringToFront
	pnlDone.Visible = True
	pnlDone.BringToFront
	btnDoneVoltar.BringToFront
End Sub

Private Sub HideDoneModal
	If pnlDone.IsInitialized Then pnlDone.Visible = False
	If pnlDoneOverlay.IsInitialized Then pnlDoneOverlay.Visible = False
End Sub

Sub pnlDoneOverlay_Click
	btnDoneVoltar_Click
End Sub

Sub btnDoneVoltar_Click
	HideDoneModal
	If doneAction = "CONF" Then
		If tmrAutoOk.IsInitialized Then tmrAutoOk.Enabled = False
		If expectedQtyByProd.IsInitialized Then expectedQtyByProd.Clear
		If scannedQtyByProd.IsInitialized Then scannedQtyByProd.Clear
		activePedOrig = ""
		expectedNunota = ""
		pendingHasScan = False
		pendingNunotaSc = ""
		pendingCodprodSc = ""
		If pnlCam.IsInitialized Then pnlCam.Visible = False
		HideItensPanel
		CloseChoiceModal
		If pnlScan.IsInitialized Then pnlScan.Visible = False
		UpdateScanInfo("")
		CallSubDelayed(Me, "LoadPedidos")
	Else
		If pnlScan.IsInitialized And pnlScan.Visible Then edtQr.RequestFocus
	End If
	doneAction = ""
End Sub

Sub pnlItensOverlay_Click
	HideItensPanel
	ShowChoiceModal
End Sub

Sub btnItensFechar_Click
	HideItensPanel
	ShowChoiceModal
End Sub

Private Sub LoadExpectedItensByPedOrig(pedOrig As String) As ResumableSub
	Dim pedNorm As String = ("" & pedOrig).Trim
	If pedNorm = "" Then Return False
	Dim pedEsc As String = pedNorm.Replace("'", "''")
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then Return False
	Wait For (ExecuteRows("SELECT CODPROD, SUM(QTDDEST) AS QTD " & _
		"FROM AD_EXPEDIWMS WITH (NOLOCK) " & _
		"WHERE LTRIM(RTRIM(PEDORIG)) = '" & pedEsc & "' " & _
		"GROUP BY CODPROD " & _
		"ORDER BY CODPROD ")) Complete (resExp As Object)
	Dim rows As List = ObjToList(resExp)
	If rows.IsInitialized = False Or rows.Size = 0 Then Return False
	If expectedQtyByProd.IsInitialized = False Then
		expectedQtyByProd.Initialize
	Else
		expectedQtyByProd.Clear
	End If
	If scannedQtyByProd.IsInitialized = False Then scannedQtyByProd.Initialize
	For i = 0 To rows.Size - 1
		Dim elementData As List = rows.Get(i)
		Dim cod As String = NormalizeNum(elementData.Get(0))
		Dim qtd As Double = ToDouble(elementData.Get(1))
		If cod <> "" Then
			expectedQtyByProd.Put(cod, qtd)
			If scannedQtyByProd.ContainsKey(cod) = False Then scannedQtyByProd.Put(cod, 0.0)
		End If
	Next
	Return expectedQtyByProd.Size > 0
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
			Dim msg As String = "" & root.GetDefault("statusMessage", "")
			If msg.Trim.Length = 0 Or msg = "Erro no retorno." Then
				If root.ContainsKey("error") Then
					msg = "" & root.Get("error")
					Dim p As String = "" & root.GetDefault("path", "")
					If p.Trim.Length > 0 Then msg = msg & " (" & p & ")"
				Else
					msg = "Erro no retorno."
				End If
			End If
			out.Put("MSG", msg)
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

Private Sub ExecuteRows(vSql As String) As ResumableSub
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
		j.Release
		Return Null
	End If
	Try
		Dim JSON As JSONParser
		JSON.Initialize(j.GetString2("ISO-8859-1"))
		Dim root As Map = JSON.NextObject
		Dim Status As String = root.Get("status")
		If Status <> 1 Then
			j.Release
			Return Null
		End If
		Dim responseBody As Map = root.Get("responseBody")
		Dim rows As List = responseBody.Get("rows")
		j.Release
		If rows.IsInitialized = False Then Return Null
		Return rows
	Catch
		j.Release
		Return Null
	End Try
End Sub

Private Sub ResolveNunotaFromNumNota(numNota As String) As ResumableSub
	If numNota = "" Or IsNumber(numNota) = False Then Return ""
	Wait For (ExecuteRows("SELECT TOP 1 NUNOTA FROM TGFCAB WHERE NUMNOTA = " & numNota & " ORDER BY NUNOTA DESC")) Complete (res As Object)
	If res = Null Then Return ""
	Dim rows As List = ObjToList(res)
	If rows.IsInitialized = False Or rows.Size = 0 Then Return ""
	Dim elementData As List = rows.Get(0)
	If elementData.Size = 0 Then Return ""
	Dim v As String = NormalizeNum(elementData.Get(0))
	Return v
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

Private Sub ToDouble(v As Object) As Double
	Dim s As String = "" & v
	s = s.Trim.Replace(",", ".")
	If s.Length = 0 Or s.ToLowerCase = "null" Then Return 0
	If IsNumber(s) = False Then Return 0
	Return s
End Sub

Private Sub ParseProdQty(s As String) As Map
	Dim r As Map
	r.Initialize
	Dim m As Matcher = Regex.Matcher("(?i)(\d+)Q(\d+(?:\.\d+)?)", s)
	If m.Find = False Then Return r
	r.Put("CODPROD", m.Group(1))
	r.Put("QUANT", ToDouble(m.Group(2)))
	Return r
End Sub

Private Sub ResolveExpectedQtyByPedOrigCodProd(pedOrig As String, codprod As String) As ResumableSub
	lastResolveErrorMsg = ""
	Dim pedNorm As String = ("" & pedOrig).Trim
	Dim codNorm As String = NormalizeNum(codprod)
	If pedNorm = "" Or codNorm = "" Then Return 0.0
	Dim pedEsc As String = pedNorm.Replace("'", "''")
	Dim codExpr As String
	If IsNumber(codNorm) Then
		codExpr = codNorm
	Else
		codExpr = SqlQuote(codNorm)
	End If
	Dim vSql As String = "SELECT SUM(QTDDEST) AS QTD " & _
		"FROM AD_EXPEDIWMS WITH (NOLOCK) " & _
		"WHERE LTRIM(RTRIM(PEDORIG)) = '" & pedEsc & "' " & _
		"AND CODPROD = " & codExpr & " " & _
		"GROUP BY CODPROD"
	Wait For (ExecuteRowsWithStatus(vSql)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then
		lastResolveErrorMsg = "" & r.GetDefault("MSG", "")
		Return -1.0
	End If
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Or rows.Size = 0 Then Return 0.0
	Dim elementData As List = rows.Get(0)
	If elementData.IsInitialized = False Or elementData.Size = 0 Then Return 0.0
	Dim qtd As Double = ToDouble(elementData.Get(0))
	Return qtd
End Sub

Sub CegaPrefillFromQr
	If confScanMode <> "CEGA" Then Return
	If pnlScan.IsInitialized = False Or pnlScan.Visible = False Then Return
	Dim code As String = edtQr.Text.Trim
	If code.Length = 0 Then Return
	edtQtdScan.Text = ""
	ApplyCegaScanCode(code)
End Sub

Private Sub ApplyCegaScanCode(code As String) As ResumableSub
	Dim parsed As Map = ParseProdQty(code)
	Dim codprodSc As String = NormalizeNum(parsed.GetDefault("CODPROD", ""))
	If codprodSc = "" And IsNumber(code) Then codprodSc = NormalizeNum(code)
	If codprodSc = "" Then
		ToastMessageShow("Leitura inválida. Esperado: CODPRODQQUANT (ex: 12045677Q12)", True)
		edtQr.Text = ""
		edtQr.RequestFocus
		Return False
	End If
	
	If currentItem.IsInitialized = False Then Return False
	Dim pedorig As String = ("" & currentItem.Get("PEDORIG")).Trim
	If pedorig = "" Then
		ToastMessageShow("Pedido sem PEDORIG.", True)
		edtQr.RequestFocus
		Return False
	End If
	If activePedOrig <> pedorig Then
		If DbLoadPedido(pedorig) = False Then
			activePedOrig = pedorig
			If expectedQtyByProd.IsInitialized Then expectedQtyByProd.Clear Else expectedQtyByProd.Initialize
			If scannedQtyByProd.IsInitialized Then scannedQtyByProd.Clear Else scannedQtyByProd.Initialize
		End If
	End If
	If expectedQtyByProd.IsInitialized = False Then expectedQtyByProd.Initialize
	If scannedQtyByProd.IsInitialized = False Then scannedQtyByProd.Initialize
	
	If expectedQtyByProd.ContainsKey(codprodSc) = False Then
		Dim expCache As Double = DbGetExpectedQty(pedorig, codprodSc)
		If expCache > 0 Then
			expectedQtyByProd.Put(codprodSc, expCache)
			scannedQtyByProd.Put(codprodSc, DbGetScannedQty(pedorig, codprodSc))
		Else
			Wait For (ResolveExpectedQtyByPedOrigCodProd(pedorig, codprodSc)) Complete (exp As Double)
			If exp < 0 Then
				Msgbox("Erro ao consultar itens no Sankhya: " & lastResolveErrorMsg, "")
				edtQr.RequestFocus
				Return False
			End If
			If exp = 0 Then
				ToastMessageShow("O produto " & codprodSc & " não pertence a esse pedido.", True)
				edtQr.Text = ""
				edtQr.RequestFocus
				Return False
			End If
			expectedQtyByProd.Put(codprodSc, exp)
			If scannedQtyByProd.ContainsKey(codprodSc) = False Then scannedQtyByProd.Put(codprodSc, 0.0)
			DbUpsertExpected(pedorig, codprodSc, exp)
		End If
	End If
	
	Dim expected As Double = ToDouble(expectedQtyByProd.Get(codprodSc))
	Dim scanned As Double = 0
	If scannedQtyByProd.IsInitialized And scannedQtyByProd.ContainsKey(codprodSc) Then scanned = ToDouble(scannedQtyByProd.Get(codprodSc))
	Dim remaining As Double = expected - scanned
	edtQtdScan.Text = ""
	UpdateScanInfo(codprodSc)
	edtQtdScan.RequestFocus
	Return True
End Sub

Private Sub ParseNPQ(s As String) As Map
	Dim r As Map
	r.Initialize
	Dim m As Matcher = Regex.Matcher("(?i)N(\d+)P(\d+)Q(\d+(?:\.\d+)?)", s)
	If m.Find = False Then Return r
	r.Put("NUNOTA", m.Group(1))
	r.Put("CODPROD", m.Group(2))
	r.Put("QUANT", m.Group(3))
	Return r
End Sub

Private Sub NormalizeNum(s As Object) As String
	Dim v As String = "" & s
	v = v.Trim
	If v.Length = 0 Then Return ""
	If v.ToLowerCase = "null" Then Return ""
	Do While v.Length > 1 And v.StartsWith("0")
		v = v.SubString(1)
	Loop
	Return v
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

Private Sub GetNomeConf As String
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

Private Sub EnsureConfAprovacaoCega(pedorig As String, cliente As String) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	out.Put("APROVADO", False)
	out.Put("INSERTED", False)
	out.Put("COD", 0)
	
	Dim ped As String = ("" & pedorig).Trim
	If ped = "" Then
		out.Put("MSG", "PEDORIG vazio.")
		Return out
	End If
	Dim cli As String = ("" & cliente).Trim
	Dim pedEsc As String = ped.Replace("'", "''")
	
	Dim pedCol As String = "PEDIORIG"
	Dim vSqlSel As String = "SELECT TOP 1 COD, ISNULL(APROVCONF, 0) AS APROVCONF, ISNULL(CLIENTE, '') AS CLIENTE, ISNULL(NOMECONF, '') AS NOMECONF " & _
		"FROM AD_CONFWMS WITH (NOLOCK) " & _
		"WHERE LTRIM(RTRIM(" & pedCol & ")) = '" & pedEsc & "'"
	Wait For (ExecuteRowsWithStatus(vSqlSel)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then
		out.Put("MSG", "" & r.GetDefault("MSG", "Falha ao consultar AD_CONFWMS."))
		Return out
	End If
	Dim rows As List = ObjToList(r.Get("ROWS"))
	If rows.IsInitialized = False Then
		out.Put("MSG", "Falha ao ler retorno da consulta AD_CONFWMS.")
		Return out
	End If
	If rows.IsInitialized = False Or rows.Size = 0 Then
		Wait For (ResolveNextConfCod) Complete (nextCod As Long)
		If nextCod <= 0 Then
			out.Put("MSG", "Não foi possível obter o próximo COD.")
			Return out
		End If
		Dim lf As Map
		lf.Initialize
		lf.Put(pedCol, ped)
		lf.Put("CLIENTE", cli)
		lf.Put("SITUACAO", "Aguardando Aprovação")
		lf.Put("APROVCONF", "0")
		lf.Put("NOMECONF", GetNomeConf)
		Wait For (SaveAdConfWms(nextCod, lf)) Complete (rI As Map)
		If rI.IsInitialized = False Or rI.GetDefault("OK", False) = False Then
			out.Put("MSG", "" & rI.GetDefault("MSG", "Falha ao inserir em AD_CONFWMS."))
			Return out
		End If
		out.Put("OK", True)
		out.Put("APROVADO", False)
		out.Put("INSERTED", True)
		out.Put("COD", nextCod)
		Return out
	End If
	
	Dim row As List = rows.Get(0)
	Dim cod As Long = 0
	Dim aprovRaw As String = ""
	Dim cliDb As String = ""
	Dim nomeConfDb As String = ""
	If row.IsInitialized Then
		If row.Size > 0 Then
			Try
				cod = row.Get(0)
			Catch
				cod = 0
			End Try
		End If
		If row.Size > 1 Then aprovRaw = "" & row.Get(1)
		If row.Size > 2 Then cliDb = ("" & row.Get(2)).Trim
		If row.Size > 3 Then nomeConfDb = ("" & row.Get(3)).Trim
	End If
	out.Put("COD", cod)
	
	If cod > 0 And cliDb = "" And cli <> "" Then
		Dim lfU As Map
		lfU.Initialize
		lfU.Put("CLIENTE", cli)
		Wait For (SaveAdConfWms(cod, lfU)) Complete (rU As Map)
	End If
	
	If cod > 0 And nomeConfDb = "" Then
		Dim lfN As Map
		lfN.Initialize
		lfN.Put("NOMECONF", GetNomeConf)
		Wait For (SaveAdConfWms(cod, lfN)) Complete (rN As Map)
	End If
	
	Dim a As String = aprovRaw.Trim.ToLowerCase
	out.Put("OK", True)
	out.Put("APROVADO", (a = "1" Or a = "true"))
	Return out
End Sub

Private Sub UpdateAdConfWmsIniCon(cod As Long) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	If cod <= 0 Then
		out.Put("MSG", "COD inválido.")
		Return out
	End If
	DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
	Dim dt As String = DateTime.Date(DateTime.Now)
	Dim lf As Map
	lf.Initialize
	lf.Put("DHINICON", dt)
	Wait For (SaveAdConfWms(cod, lf)) Complete (r As Map)
	If r.IsInitialized = False Or r.GetDefault("OK", False) = False Then
		out.Put("MSG", "" & r.GetDefault("MSG", "Falha ao salvar DHINICON."))
		Return out
	End If
	out.Put("OK", True)
	Return out
End Sub

Private Sub UpdateAdConfWmsFimCon(cod As Long) As ResumableSub
	Dim out As Map
	out.Initialize
	out.Put("OK", False)
	out.Put("MSG", "")
	If cod <= 0 Then
		out.Put("MSG", "COD inválido.")
		Return out
	End If
	DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
	Dim dt As String = DateTime.Date(DateTime.Now)
	Dim lf As Map
	lf.Initialize
	lf.Put("SITUACAO", "Concluido")
	lf.Put("DHFINCON", dt)
	Wait For (SaveAdConfWms(cod, lf)) Complete (r As Map)
	If r.IsInitialized And r.GetDefault("OK", False) = True Then
		out.Put("OK", True)
		Return out
	End If
	Dim msg As String = "" & r.GetDefault("MSG", "")
	Dim u As String = msg.ToUpperCase
	If u.Contains("DHFINCON") And (u.Contains("INVALID") Or u.Contains("NOME DE COLUNA") Or u.Contains("COLUMN")) Then
		Dim lf2 As Map
		lf2.Initialize
		lf2.Put("SITUACAO", "Concluido")
		Wait For (SaveAdConfWms(cod, lf2)) Complete (r2 As Map)
		If r2.IsInitialized And r2.GetDefault("OK", False) = True Then
			out.Put("OK", True)
			out.Put("MSG", "DHFINCON não existe/indisponível, atualizado somente SITUACAO.")
			Return out
		End If
	End If
	If msg.Trim.Length = 0 Then msg = "Falha ao salvar DHFINCON/SITUACAO."
	out.Put("MSG", msg)
	Return out
End Sub

Sub ExtractValue(s As String, k As String) As String
	Dim m As Matcher = Regex.Matcher("(?i)\b" & k & "\b\s*[:=]\s*([A-Za-z0-9\-_.]+)", s)
	If m.Find Then Return m.Group(1)
	Return ""
End Sub

Sub ExtractNumber(s As String, k As String) As Double
	Dim m As Matcher = Regex.Matcher("(?i)\b" & k & "\b\s*[:=]\s*([0-9]+(\.[0-9]+)?)", s)
	If m.Find Then Return m.Group(1)
	Dim m2 As Matcher = Regex.Matcher("([0-9]+(\.[0-9]+)?)", s)
	If m2.Find Then Return m2.Group(1)
	Return 0
End Sub

Sub atualizaExpedi
	clv3.Clear
	ProgressDialogShow2("Carregando dados, aguarde!!!",False)
	Dim Str,vSql As String
	
	If Main.codusu = 3  Then
		vSql = "Select " & _
			  "WMS.NUNOTA, " & _
			  "WMS.CODPROD, " & _
			  "WMS.DESCRPROD, " & _
			  "WMS.QTDDEST, " & _
			  "ISNULL(VO2.CODVOL, 'UN') as UN_BASE, " & _
			  "WMS.DESCR_SITUACAO, " & _
			  "ISNULL(WMS.CLIENTEORI,'Sem pedido com referen.') as CLIE, " & _
			  "WMS.ORDEMCARGA, " & _
			  "WMS.NUCONFERENCIA, " & _
			  "WMS.CODUSUCONF, " & _
			  "WMS.DEST, " & _
			  "WMS.NUSEPARACAO, " & _
			  "WMS.PEDORIG, " & _
			  "WMS.CodClie, " & _
			  "CAB.QTDVOL, " & _
			  "CAIXA"&Chr(13)
		vSql = vSql & "FROM AD_EXPEDIWMS WMS"&Chr(13)
		vSql = vSql & "join TGFCAB CAB ON CAB.NUNOTA = WMS.NUNOTA"&Chr(13)
		vSql = vSql & "LEFT JOIN TGFVOA VO2 ON VO2.CODPROD = WMS.CODPROD AND VO2.OPCAOSEP = 'S' AND VO2.CODVOL <> 'CX'"&Chr(13)
		vSql = vSql & "WHERE WMS.DESCR_SITUACAO <> 'Concluido' "&Chr(13)
		If edt1.Text.ToLowerCase <> "" Then
			vSql = vSql & "AND WMS.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		End If
	Else
		vSql = "Select " & _
			  "WMS.NUNOTA, " & _
			  "WMS.CODPROD, " & _
			  "WMS.DESCRPROD, " & _
			  "WMS.QTDDEST, " & _
			  "ISNULL(VO2.CODVOL, 'UN') as UN_BASE, " & _
			  "WMS.DESCR_SITUACAO, " & _
			  "ISNULL(WMS.CLIENTEORI,'Sem pedido com referen.') as CLIE, " & _
			  "WMS.ORDEMCARGA, " & _
			  "WMS.NUCONFERENCIA, " & _
			  "WMS.CODUSUCONF, " & _
			  "WMS.DEST, " & _
			  "WMS.NUSEPARACAO, " & _
			  "WMS.PEDORIG, " & _
			  "WMS.CodClie, " & _
			  "CAB.QTDVOL, " & _
			  "CAIXA"&Chr(13)
		vSql = vSql & "FROM AD_EXPEDIWMS WMS"&Chr(13)
		vSql = vSql & "join TGFCAB CAB ON CAB.NUNOTA = WMS.NUNOTA"&Chr(13)
		vSql = vSql & "LEFT JOIN TGFVOA VO2 ON VO2.CODPROD = WMS.CODPROD AND VO2.OPCAOSEP = 'S' AND VO2.CODVOL <> 'CX'"&Chr(13)
		vSql = vSql & "WHERE CODUSUCONF = "&Main.codusu &"  And WMS.DESCR_SITUACAO <> 'Concluido' "&Chr(13)
		If edt1.Text.ToLowerCase <> "" Then
			vSql = vSql & "AND WMS.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		End If
	End If
	
	
	Str = "{" & Chr(13)
	Str = Str & Chr(34) & "serviceName" & Chr(34) &":"& Chr(34) &"DbExplorerSP.executeQuery"& Chr(34)& ","& Chr(13)
	Str = Str & "	"&Chr(34) & "requestBody" & Chr(34) &": {"& Chr(13)
	Str = Str & "			"&Chr(34) & "sql" & Chr(34) &": " & Chr(34) & vSql & Chr(34)& Chr(13)
	Str = Str & "		}"& Chr(13)
	Str = Str & "}"& Chr(13)
							 
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ProgressDialogHide()
		Msgbox("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.", "Wms")
		Return
	End If
	
	Dim jExp As HttpJob
	jExp.Initialize("" , Me)
	jExp.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jExp.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jExp.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jExp)
	
	Wait For (jExp) JobDone(jExp As HttpJob)
	
	If jExp.Success Then
	Try
	
		Dim JSON As JSONParser
		JSON.Initialize(jExp.GetString2("ISO-8859-1"))
					
			Dim root As Map
			root = JSON.NextObject
			Dim Status As String
			Status = root.Get("status")
			If Status = 1 Then
				Dim responseBody As Map = root.Get("responseBody")
				Dim rows As List = responseBody.Get("rows")
				Dim elementData As List
				
				listaOriginal.Initialize
				listaOriginal = rows
				
				If rows.Size = 0 Then
					Msgbox("Não foi vinculado Pedido a este usuário!!!","Aviso")
				Else					
					' PreencherCLV(rows)
					
					
					tbSep.Initialize
					Dim maxIndex As Int = Min(rows.Size - 1, tbSep.NUNOTA.Length - 1)
					For i = 0 To maxIndex
						elementData = rows.Get(i)
					
						tbSep.NUNOTA(i)  		= elementData.Get(0)
						tbSep.DESCR_SITUACAO(i) = elementData.Get(5)
						tbSep.CLIENTEORI(i)  	= elementData.Get(6)
						tbSep.ORDEMCARGA(i)  	= elementData.Get(7)
						tbSep.NUCONFERENCIA(i)  = elementData.Get(8)
						tbSep.CODUSUCONF(i)     = elementData.Get(9)
						tbSep.DEST(i)     		= elementData.Get(10)
						tbSep.NUSEPARACAO(i)	= elementData.Get(11)
						tbSep.QTDVOL(i)			= elementData.Get(14)
						tbSep.CAIXA(i)			= elementData.Get(15)
					
						clv3.Add(CreateListItem( _
            						elementData.Get(6), _ 
            						elementData.Get(5), _ 
            						"Pedido: " & elementData.Get(0) & " - Prod: " & elementData.Get(1), _
									"Dest: " & elementData.Get(10) & " | Qtde: " & elementData.Get(3) & " " & elementData.Get(4), _			
            						clv3.AsView.Width, 80dip), _
            						80dip, elementData.Get(0))					
					Next
					
				End If
				
				
				
				ProgressDialogHide()
				jExp.Release
							
			Else
				ProgressDialogHide()
				jExp.Release
				Dim statusMessage As String
				statusMessage = root.Get("statusMessage")
				Msgbox("Error: " & statusMessage, "")
				
			End If
		
	Catch
			ProgressDialogHide()
			jExp.Release
			Log(LastException)
			Msgbox("Erro ao interpretar resposta!", "")
	End Try
	Else
		ProgressDialogHide()
		'Msgbox("Erro na conexão: " & jExp.ErrorMessage, "")
		ProgressDialogHide()
		If jExp.ErrorMessage.Contains("timeout") Then
			Msgbox("O servidor demorou muito para responder. Tente novamente mais tarde.", "Erro de conexão")
		Else
			Msgbox("Erro na conexão: " & jExp.ErrorMessage,"")
		End If
		jExp.Release
	End If
	
	
End Sub

Sub PreencherCLV(dados As List)
	
	clv3.Clear
	For Each elemento As List In dados
		clv3.Add(CreateListItem( _
            elemento.Get(2), _ ' Cliente
            elemento.Get(1), _ ' Situação
            "Pedido: " & elemento.Get(0), _
			elemento.Get(6), _			
            clv3.AsView.Width, 80dip), _
            80dip, elemento.Get(0))
			
	Next
	
	tbSep.Initialize
	For i = 0 To elemento.Size -1
		tbSep.NUNOTA(i)  		= elemento.Get(0)
		tbSep.DESCR_SITUACAO(i) = elemento.Get(1)
		tbSep.CLIENTEORI(i)  	= elemento.Get(2)
		tbSep.ORDEMCARGA(i)  	= elemento.Get(3)
		tbSep.NUCONFERENCIA(i)  = elemento.Get(4)
		tbSep.CODUSUCONF(i)     = elemento.Get(5)
		tbSep.DEST(i)     		= elemento.Get(6)
		tbSep.NUSEPARACAO(i)	= elemento.Get(7)
		tbSep.QTDVOL(i)			= elemento.Get(10)
		tbSep.CAIXA(i)			= elemento.Get(11)
	Next
	
End Sub

Sub CreateListItem(Text As String,Text1 As String,Text2 As String,Text3 As String, Width As Int, Height As Int) As Panel
	
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	
	lbl.Initialize("")
	lbl2.Initialize("")
	lbl3.Initialize("")
	lbl4.Initialize("")
	
	lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl.Text = Text
	lbl.TextSize = 14
	lbl.TextColor = Colors.Black
	

	lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl2.Text = Text1
	lbl2.TextSize = 14
	lbl2.TextColor = Colors.Black
	If Text1 = "Aguardando conferencia" Then
		lbl2.TextColor = Colors.Blue
	End If
	If Text1 = "Em processo de conferencia" Then
		lbl2.TextColor = Colors.Red
	End If
	If Text1 = "Conferencia com divergencia" Then
		lbl2.TextColor = Colors.Red
	End If
	
	
	lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl3.Text = Text2
	lbl3.TextSize = 14
	lbl3.TextColor = Colors.Black
	
	lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl4.Text = Text3
	lbl4.TextSize = 14
	lbl4.TextColor = Colors.Black
	
	
	p.AddView(lbl, 10dip, -25dip, 600dip, Height - 4dip) 'view #1
	p.AddView(lbl2, 100dip, 00dip, 600dip, Height - 4dip) 'view #1
	p.AddView(lbl3, 10dip, 25dip, 600dip, Height - 4dip) 'view #1
	p.AddView(lbl4, 150dip, 25dip, 600dip, Height - 4dip) 'view #1

	Return p
End Sub

Sub clv3_ItemClick(Index As Int, Value As Object)
	If Index < 0 Or Index > tbSep.NUNOTA.Length - 1 Then Return
	
	Status  = tbSep.DESCR_SITUACAO(Index)
	GEnd 	= tbSep.DEST(Index)
	GNunota = tbSep.NUNOTA(Index)
	GNuconf = tbSep.NUCONFERENCIA(Index)
	GNuSep  = tbSep.NUSEPARACAO(Index)
'	GQtdVol = tbSep.QTDVOL(Index)
	 
	
	'If Status.Trim = "Conferencia validada" Then
		
			Dim Opcao() As String
			
			Opcao = Array As String("Iniciar Conferência","Conferência","Enviar para Doca","Ver itens","Informar Volumes","Atualizar Lista")
		
			Dim r As List
			r.Initialize
			r.AddAll(Opcao)
			
			Dim x As id
			Dim m As Int
			'Dim responseString As String
			m = x.InputList1(r,"SELECIONE UMA OPÇÃO")
			
		
			If m = 0 And Status.Trim = "Aguardando conferencia" Then
				'StartActivity(modConfProduto)
				IniFinConf(1)
			End If
		
			If m = 1 And (Status.Trim = "Em processo de conferencia" Or Status.Trim ="Conferencia com divergencia") Then
				StartActivity(modConfProduto)
			End If
			
			If m = 2 And Status.Trim = "Separação Concluida" Then
				If InfVol = False Then
					Msgbox("Envio para a doca não permitida. Informar volume(s)","")
					Return
				End If
				IniFinConf(3)
			End If
			
			'Log(Status.Trim)
			If m = 3 And Status.Trim = "Em processo de conferencia" Then
				StartActivity(modConfItem)
			End If
			
			If m = 3 And Status.Trim ="Conferencia com divergencia" Then
				StartActivity(modConfItem)
			End If
			
			
			If m = 4 Then
'				Dim bmp As Bitmap
'				bmp.InitializeSample(File.DirAssets, "logo.png",48,48)
'				
'				Dim Id As InputDialog
'				Id.InputType = Id.INPUT_TYPE_NUMBERS
'				Id.Input = GQtdVol
'				Id.Hint  = "Digite a Qtd. Vol."
'				'Id.PasswordMode =  False
'				Id.HintColor = Colors.ARGB(196, 255, 140, 0)
'				ret = DialogResponse.CANCEL
'				ret = Id.Show("Digite a Qtd. Vol.", "Digite a Qtd. Volume", "Ok", "", "", bmp)
'				If Id.Input > 0 Then
'					'Msgbox("Qtd.: " & Id.Input,"")
'					envQtdVol(Id.Input)
'				End If

				Dim vCx As Int = tbSep.CAIXA(Index)
				edtCx.Text = vCx
				edtFrac.Text = 0
				pnlPtin.Visible = True
				
				
			End If

		
			If m = 5 Then
				atualizaExpedi
			End If
		
		
	'End If

	
	
End Sub

Sub btn1_Click
'	Dim termo As String = edt1.Text.ToLowerCase
'	Dim listaFiltrada As List
'	listaFiltrada.Initialize
'
'	For Each item As List In listaOriginal
'		Dim cliente  As String = item.Get(2)
'		Dim situacao As String = item.Get(1)
'		Dim Nunota   As String = item.Get(0)
'
'		If cliente.ToLowerCase.Contains(termo) Or _
'           situacao.ToLowerCase.Contains(termo) Or _
'           Nunota.ToLowerCase.Contains(termo) Then
'			listaFiltrada.Add(item)
'		End If
'	Next
'
'	PreencherCLV(listaFiltrada)
	atualizaExpedi
End Sub

Sub IniFinConf(vNum As Int)
	'*** N=1  Inicia // N=2  Finaliza
	ProgressDialogShow2("Processando Conferência... Aguarde!!!",False)
	Dim Str As String
	Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
	Str = Str & "<requestBody>"& Chr(13)
	Str = Str & "	<dataSet rootEntity="& Chr(34) &"Separacao"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
	Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
	
	Str = Str & "		<dataRow>"& Chr(13)
	Str = Str & "			<localFields>"& Chr(13)
	Str = Str & "				<AD_INICONFAPP>" & vNum & "</AD_INICONFAPP>"& Chr(13)
	Str = Str & "			</localFields>"& Chr(13)
	Str = Str & "			<key>"& Chr(13)
	Str = Str & "				<NUSEPARACAO>"& GNuSep	& "</NUSEPARACAO>"& Chr(13)
	Str = Str & "			</key>"& Chr(13)
	Str = Str & "		</dataRow>"& Chr(13)
	
	Str = Str & "		</dataSet>"& Chr(13)
	Str = Str & "	<clientEventList/>"& Chr(13)
	Str = Str & "	</requestBody>"& Chr(13)
	Str = Str & "</serviceRequest>"& Chr(13)
	
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_Z38"
	
	Dim jIFin As HttpJob
	jIFin.Initialize("jobProPedItem", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ProgressDialogHide()
		Msgbox("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.", "Wms")
		Return
	End If
	jIFin.PostString(strJob, Str)
	jIFin.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jIFin)
	
	Wait For (jIFin) JobDone(jIFin As HttpJob)

	If jIFin.Success Then
		Try
			' ***** Api consumindo a resposta do XML
			' ***** o retorno vem padão XML
			Dim xml As Xml2Map
			xml.Initialize
						
			Dim root As Map
			root = xml.Parse(jIFin.GetString)
			Dim resp As Map
			resp = root.Get("serviceResponse")
			Dim atri As Map
			atri = resp.Get("Attributes")
			Dim stat As String
			stat = atri.Get("status")
						
			If stat = "1" Then
				'Dim respBody As Map = resp.Get("responseBody")
				'Dim entities As Map = respBody.Get("entities")
				'Dim entity As Map = entities.Get("entity")
				ProgressDialogHide()
				jIFin.Release
				
				' atualiza o grid
				Main.SQL1.BeginTransaction
				Try
					' limpa a tabela de itens conferidos para iniciar do zero
					Main.SQL1.ExecNonQuery("delete from tbICC ")
					Main.SQL1.TransactionSuccessful
				Catch
					Log(LastException.Message)
					ToastMessageShow("Error: " & LastException.Message, True)
				End Try
				Main.SQL1.EndTransaction				
				
				atualizaExpedi
			Else
				ProgressDialogHide()
				jIFin.Release
				Msgbox(Fun.decodeBase64(resp.Get("statusMessage")), "Wms")
			End If
		
		Catch
			ProgressDialogHide()
			jIFin.Release
			Msgbox("Erro ao interpretar resposta!", "")
		End Try
	Else
		ProgressDialogHide()
		jIFin.Release
		Msgbox("Erro na conexão: " & jIFin.ErrorMessage,"")
	End If
	jIFin.Release
	
	
End Sub

Sub envQtdVol(nQtd As Int)
	
	ProgressDialogShow2("Enviando Dados... Aguarde!!!",False)
	
	Dim Str As String
	Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
	Str = Str & "<requestBody>"& Chr(13)
	Str = Str & "	<dataSet rootEntity="& Chr(34) &"Separacao"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
	Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
	
	Str = Str & "		<dataRow>"& Chr(13)
	Str = Str & "			<localFields>"& Chr(13)
	Str = Str & "				<AD_QTDVOL>" & nQtd & "</AD_QTDVOL>"& Chr(13)
	Str = Str & "			</localFields>"& Chr(13)
	Str = Str & "			<key>"& Chr(13)
	Str = Str & "				<NUSEPARACAO>"& GNuSep	& "</NUSEPARACAO>"& Chr(13)
	Str = Str & "			</key>"& Chr(13)
	Str = Str & "		</dataRow>"& Chr(13)
	
	Str = Str & "		</dataSet>"& Chr(13)
	Str = Str & "	<clientEventList/>"& Chr(13)
	Str = Str & "	</requestBody>"& Chr(13)
	Str = Str & "</serviceRequest>"& Chr(13)
	
	' Log(Str)
	
	
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_Z38"
	
	Dim jQtdV As HttpJob
	jQtdV.Initialize("jobProPedItem", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ProgressDialogHide()
		Msgbox("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.", "Wms")
		Return
	End If
	jQtdV.PostString(strJob, Str)
	jQtdV.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jQtdV)
	
	Wait For (jQtdV) JobDone(jQtdV As HttpJob)

	If jQtdV.Success Then
		Try
			' ***** Api consumindo a resposta do XML
			' ***** o retorno vem padão XML
			Dim xml As Xml2Map
			xml.Initialize
						
			Dim root As Map
			root = xml.Parse(jQtdV.GetString)
			Dim resp As Map
			resp = root.Get("serviceResponse")
			Dim atri As Map
			atri = resp.Get("Attributes")
			Dim stat As String
			stat = atri.Get("status")
						
			If stat = "1" Then
				'Dim respBody As Map = resp.Get("responseBody")
				'Dim entities As Map = respBody.Get("entities")
				'Dim entity As Map = entities.Get("entity")
				ProgressDialogHide()
				jQtdV.Release
				InfVol = True
				Msgbox("Atualizado o Volume!!!","Wms")
			Else
				ProgressDialogHide()
				jQtdV.Release
				Msgbox(Fun.decodeBase64(resp.Get("statusMessage")), "Wms")
			End If
	
		Catch
			ProgressDialogHide()
			jQtdV.Release
			Msgbox("Erro ao interpretar resposta!", "")
		End Try
	Else
		ProgressDialogHide()
		Msgbox("Erro na conexão: " & jQtdV.ErrorMessage,"")
	End If
	jQtdV.Release
	
	
	
End Sub

Sub btnOk_Click
	pnlPtin.Visible = False
	Dim vQtd As Int
	vQtd = edtFrac.Text+edtCx.Text
	envQtdVol(vQtd)
End Sub
