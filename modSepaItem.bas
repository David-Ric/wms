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
	
	Type meuTpSepItem (NUTAREFA(999) As String, SEQUENCIA(999) As String, CODPROD(999) As String, PRODUTO(999) As String, CONTROLE(999) As String, CODEND(999) As String,ENDERECO(999) As String, QTDORIG(999) As Float, QTD_SEG(999) As Float)
	Dim tbTpItem As meuTpSepItem
	Dim GNuTare,GNuSeq,GOrdem,GTotSeq As Int

End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	Dim San As Sankhya
	Dim Fun As funcao
	
	Private hsv As HorizontalScrollView
	Dim clv3 As CustomListView
	Private spn1 As Spinner
	Private btn1 As Button
	Dim lbl,lbl2,lbl3,lbl4 As Label
	Private edt1 As EditText
	

	Private lblProduto As Label
	Private lblLote As Label
	Private lblQtd As Label
	Private lblEndereco As Label
	Private btnCancelar As Button
	Private Painel1 As Panel
	Private edtEndereco As EditText
	Private edtProduto As EditText
	Private lblInforma As Label
	Private btnContinuar As Button
	Private lblResult As Label
	
	Private vQtdSep As Int
	Private vEndereco, vEndDestino, vEndDestCod As String
	Private vDtIni, vDtFin As String
	Dim IME As IME
	Private btnEnviar As Button
	Private pnlCam As Panel
	Private camScan As QRCodeReaderView
	Private btnCamCancelar As Button
	Private rp As RuntimePermissions
	Private scanTarget As String
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvSepaItem")
	
	IME.Initialize("IME")
	San.Initialize
	Fun.Initialize

	' Define o tamanho do painel interno do HorizontalScrollView
	hsv.Panel.Width = 100%x
	hsv.Panel.Height = 100%y ' Muito importante definir isso!
	
	clv3.Initialize(Me, "clv3")
	hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%y)

	spn1.Add("Pesquisar")
	
	btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	
	Main.SQL1.BeginTransaction
	Try
		Main.SQL1.ExecNonQuery("delete from tbITT ")
		Main.SQL1.TransactionSuccessful
	Catch
		Log(LastException.Message)
		ToastMessageShow("Error: " & LastException.Message, True)
	End Try
	Main.SQL1.EndTransaction
	
	
	'DateTime.DateFormat = "yyyy-MM-dd hh:mm:ss"
	'vDtIni = DateTime.Date(DateTime.Now)
	'Log(vDtIni)
	
	AtuaCodBarra(modSeparacao.GNunota)
	
	ConfiguraEditTextModerno(edtEndereco)
	ConfiguraEditTextModerno(edtProduto)
	
	InitCamScanner
	
	GTotSeq = 0
	edtEndereco.RequestFocus
End Sub

Sub AtuaCodBarra(vNunota As String)
	
	ProgressDialogShow2("Atualizando Cód. Barras. Aguarde!!!",False)
	Dim Str,vSql As String
		

	vSql = " Select CODPROD,CODBARRA,CODVOL,QUANTIDADE "&Chr(13)
	vSql = vSql & " from VFXEAN "&Chr(13)
	vSql = vSql & " where TABELA<> 'TGFEST' AND "&Chr(13)
	vSql = vSql & " CODPROD IN ("&Chr(13)
	vSql = vSql & "				Select CODPROD "&Chr(13)
	vSql = vSql & "				FROM TGWITT "&Chr(13)
	vSql = vSql & "				WHERE NUTAREFA = (Select NUTAREFA from TGWSEP WHERE nunota = " & vNunota & " and NUSEPARACAO = "& modSeparacao.GNuSep& " ) "&Chr(13)
	vSql = vSql & "				GROUP BY CODPROD"&Chr(13)
	vSql = vSql & "				)"&Chr(13)
	vSql = vSql & " GROUP BY CODPROD,CODBARRA,CODVOL,QUANTIDADE"&Chr(13)
		
	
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
	
	Dim jAtua As HttpJob
	jAtua.Initialize("" , Me)
	jAtua.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jAtua.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jAtua.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jAtua)
	
	Wait For (jAtua) JobDone(jAtua As HttpJob)
	
	Dim JSON As JSONParser
	JSON.Initialize(jAtua.GetString2("ISO-8859-1"))
				
	Dim root As Map
	root = JSON.NextObject
	Dim status As String
	status = root.Get("status")
	If status = 1 Then
		Dim responseBody As Map = root.Get("responseBody")
		Dim rows As List = responseBody.Get("rows")
		Dim elementData As List
		
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("delete from tbCodbarra ")
			Main.SQL1.TransactionSuccessful
		Catch
			Log(LastException.Message)
			ToastMessageShow("Error: " & LastException.Message, True)
		End Try
		Main.SQL1.EndTransaction
		
		For i = 0 To rows.Size -1
			elementData = rows.Get(i)
			' Log(elementData.Get(0)&"-"&elementData.Get(1))
			Main.SQL1.BeginTransaction
			Try
				Main.SQL1.ExecNonQuery("INSERT INTO tbCodbarra VALUES('" & elementData.Get(0) & "','" & elementData.Get(1) & "','" & elementData.Get(2) & "','" & elementData.Get(3) &"' )")
				Main.SQL1.TransactionSuccessful
				'Log(elementData.Get(1)&"-"&elementData.Get(2)&"-"&elementData.Get(3))
				
			Catch
				Log(LastException.Message)
				Msgbox("Error: " & LastException.Message, "")
			End Try
			Main.SQL1.EndTransaction
				
		Next
		
		jAtua.Release
		ProgressDialogHide()
		atualizaDados
		
							
	Else
		jAtua.Release
		ProgressDialogHide()
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		Msgbox("Error: " & statusMessage, "")
	End If
	
	
	
End Sub

Sub ConfiguraEditTextModerno(et As EditText)
	' Borda cinza clara arredondada, fundo branco
	Dim cd As ColorDrawable
	cd.Initialize2(Colors.White, 2dip,3dip, Colors.RGB(200, 200, 200)) ' cinza claro
	et.Background = cd

	' Cor do texto normal e do hint
	et.TextColor = Colors.Black
	et.HintColor = Colors.RGB(160, 160, 160) ' cinza mais fraco para o hint
	et.TextSize = 16
End Sub

Sub atualizaDados
	
	ProgressDialogShow2("Carregando dados, aguarde!!!",False)
	Dim Str,vSql As String
	clv3.Clear
	
	If Main.codusu = 3  Then
		vSql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"&Chr(13)
		vSql = vSql & "FROM AD_VAPP_SEP_WMS_ITT"&Chr(13)
		vSql = vSql & "WHERE NUTAREFA = " & modSeparacao.GNuTare &Chr(13)
		vSql = vSql & "ORDER BY ORDEM"&Chr(13)
		'If edt1.Text.ToLowerCase <> "" Then
			'vSql = vSql & "WHERE SEP.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		'End If
		
	Else
		vSql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"&Chr(13)
		vSql = vSql & "FROM AD_VAPP_SEP_WMS_ITT"&Chr(13)
		vSql = vSql & "WHERE CODENDORIGEM IN (Select CODENDINI FROM TGWEAS where CODAREASEP IN (Select CODAREASEP FROM TGWUAS where CODUSUSEP = "&Main.codusu &"))"&Chr(13)
		vSql = vSql & "And NUTAREFA = " & modSeparacao.GNuTare &Chr(13)
		vSql = vSql & "ORDER BY ORDEM"&Chr(13)
		
	End If
	
	If modSeparacao.GSepItem = 1 Then
		vSql = " Select NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM, DESC_DEST, CODENDDEST, DHFINALEXEC"&Chr(13)
		vSql = vSql & "FROM AD_VAPP_SEP_WMS_ITT"&Chr(13)
		vSql = vSql & "WHERE CODUSUEXEC = " & Main.codusu &Chr(13)
		vSql = vSql & "ORDER BY ORDEM"&Chr(13)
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
				
				'listaOriginal.Initialize
				'listaOriginal = rows
				
				If rows.Size = 0 Then
					Msgbox("Não foi vinculado Pedido a este usuário!!!","Aviso")
				Else
					' PreencherCLV(rows)
					
					
					tbTpItem.Initialize
					For i = 0 To rows.Size -1
						elementData = rows.Get(i)
						
						vEndDestino = elementData.Get(13) ' endereco destino Checkout
						vEndDestCod = elementData.Get(14) ' endereco destino Checkout
						
						
						Main.SQL1.BeginTransaction
						Try
							Dim cur As Cursor
							cur = Main.SQL1.ExecQuery("SELECT NUTAREFA,QTD_SEP FROM tbITT where NUTAREFA = "& modSeparacao.GNuTare & " and SEQUENCIA = " & elementData.Get(1) & " and CODPROD = " & elementData.Get(2)  )
							cur.Position = 0
							
							' NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM
							If cur.RowCount = 0 Then
								Main.SQL1.ExecNonQuery2("INSERT INTO tbITT " _
													            & "(NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD, CODVOL, QTD_SEG, CODVOL2, ENDERECO, ORDEM, DHFIN, QTD_SEP) " _
													            & "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", Array As Object( _
													                elementData.Get(0), _ ' Nutarefa
													                elementData.Get(1), _ ' sequen
													                elementData.Get(2), _ ' codpro
													                elementData.Get(3), _ ' produt
													                elementData.Get(4), _ ' controle
													                elementData.Get(5), _ ' coden
													                elementData.Get(6), _ ' desc_end
																	elementData.Get(7), _ ' qtd
													                elementData.Get(8), _ ' codvol
													                elementData.Get(9), _ ' qtd_seg
																	elementData.Get(10), _   ' codvol2
																	elementData.Get(11), _   ' endere
																	elementData.Get(12), _   ' ordem
																	elementData.Get(15), _    ' data hora fin
													                0 _ ' qtd_sep
													            ))
								
								
							Else
								Main.SQL1.ExecNonQuery2("UPDATE tbITT SET " _
													        & "NUTAREFA = ?, SEQUENCIA = ?, PRODUTO = ?, CONTROLE = ?, DESC_ENDERECO = ?, QTD = ?, CODVOL = ?, QTD_SEG = ?, CODVOL2 = ?, ENDERECO = ?, ORDEM = ?, DHFIN = ? " _
													        & "WHERE NUTAREFA = ? AND SEQUENCIA = ?", Array As Object( _
													            elementData.Get(0), _   ' nutarefa
													            elementData.Get(1), _   ' sequen
													            elementData.Get(3), _   ' produto
													            elementData.Get(4), _   ' controle
													            elementData.Get(6), _   ' desc_ende
																elementData.Get(7), _   ' qtd
													            elementData.Get(8), _   ' codvol
													            elementData.Get(9), _   ' qtd_seg2
																elementData.Get(10), _  ' codvol2
													            elementData.Get(11), _   ' endereco
													            elementData.Get(12), _    ' ordem
																elementData.Get(15) _    ' data hora fin
													        ))
															
							End If
							Log(elementData.Get(15))
							If elementData.Get(15) = Null Or elementData.Get(15) = "" Then
								Main.SQL1.ExecNonQuery2("UPDATE tbITT SET QTD_SEP = 0" _
														& " WHERE NUTAREFA = ? AND SEQUENCIA = ?", Array As Object( _
													            elementData.Get(0), _   ' nutarefa
													            elementData.Get(1) _   ' sequen
														))										
							Else
								Main.SQL1.ExecNonQuery2("UPDATE tbITT SET QTD_SEP = (case when QTD = 0 then QTD_SEG else QTD end)" _
														& " WHERE NUTAREFA = ? AND SEQUENCIA = ?", Array As Object( _
													            elementData.Get(0), _   ' nutarefa
													            elementData.Get(1) _   ' sequen
														))										
												
							End If
							Main.SQL1.TransactionSuccessful
							cur.Close
							
						Catch
							Log(LastException.Message)
							ToastMessageShow("Error: " & LastException.Message, True)
						End Try
						Main.SQL1.EndTransaction
					
					
					
					
'						clv3.Add(CreateListItem( _
'            						elementData.Get(2)& "-" & elementData.Get(3), _ ' Codigo e Produto
'            						"Lote: " & elementData.Get(4), _ ' Situação
'            						"Quantidade: " & elementData.Get(7), _
'									"   Endereço: " & elementData.Get(6), _			
'            						clv3.AsView.Width, 100dip), _
'            						100dip, elementData.Get(1))					
					Next
					
				End If
				
				atualizaLista
				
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
	
	If vQtdSep > 0 Then
		lbl2.TextColor = Colors.Blue
		lbl3.TextColor = Colors.Blue
	End If
	
	
	p.AddView(lbl, 10dip, -30dip, 445dip, Height - 4dip) 'view #1
	p.AddView(lbl2, 25dip, 00dip, 450dip, Height - 4dip) 'view #1
	p.AddView(lbl3, 150dip, 00dip, 450dip, Height - 4dip) 'view #1
	p.AddView(lbl4, 00dip, 30dip, 450dip, Height - 4dip) 'view #1

	Return p
End Sub

Sub clv3_ItemClick(Index As Int, Value As Object)
	'Status  = tbSep.DESCR_SITUACAO(Index)
	GNuTare = modSeparacao.GNuTare
	GNuSeq  = Value
	
	
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,QTD_SEP,ORDEM FROM tbITT where NUTAREFA = "& GNuTare & " and SEQUENCIA="&GNuSeq )
	cur.Position = 0
	GTotSeq = cur.RowCount
	Dim vOrdem As String
	vOrdem = cur.GetString("ORDEM")
	Log(cur.GetString("CODPROD"))
	Log(cur.GetString("QTD_SEP"))
	cur.Close
	
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,ORDEM FROM tbITT where NUTAREFA = "& GNuTare & " and QTD_SEP=0 and  ORDEM < "& vOrdem &" order by ORDEM")
	cur.Position = 0
	If cur.RowCount > 0 Then
		Msgbox("Tem produto anterior para separar!!! "&cur.GetString("CODPROD")&" "& cur.GetString("PRODUTO"),"Aviso")
		Return
	End If
	cur.Close	
	' (NUTAREFA TEXT, CODPROD TEXT, CONTROLE TEXT, QTD int, SEQUENCIA INT, PRODUTO  text, CODEND int, ENDERECO text, QTD_SEP int)
	carregaIten(GNuSeq)
	
End Sub

Sub carregaIten(Seq As Int)
	
	DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
	vDtIni = DateTime.Date(DateTime.Now)
	
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, CODVOL, QTD_SEG, CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO,ORDEM  FROM tbITT where QTD_SEP=0 and NUTAREFA = "& GNuTare & " and SEQUENCIA = "&Seq &" order by ORDEM")
	cur.Position = 0
	If cur.RowCount = 0 Then
		atualizaLista
		Msgbox("A separação já foi concluida ou Itens já foi separado!!!","Aviso")
		Painel1.Visible = False
		btn1.Visible = True
	End If
	For i = 0 To cur.RowCount - 1
		cur.Position = i
		
		' StartActivity("actvSepaProduto")
		Painel1.Visible = True
		btn1.Visible = False
		
		lblInforma.Text  = "Separação - Pegue o produto."
		lblProduto.Text  = "Prod: " & cur.GetString("CODPROD") &"-"& cur.GetString("PRODUTO")
		lblLote.Text 	 = "Lote: " & cur.GetString("CONTROLE")
		lblQtd.Text 	 = "Qtd: " & cur.GetString("QTD")&" "&cur.GetString("CODVOL")&" ou "& cur.GetString("QTD_SEG")&" "&cur.GetString("CODVOL2")
		lblEndereco.Text = "End.: " & cur.GetString("DESC_ENDERECO")
		
		vEndereco = cur.GetString("ENDERECO")
		vQtdSep   = cur.GetString("QTD_SEP")
		GOrdem	  = cur.GetString("ORDEM")
		
		
	Next

End Sub

Sub pulaIten
	
	DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
	vDtIni = DateTime.Date(DateTime.Now)
	
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD,CODVOL,QTD_SEG,CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO,ORDEM  FROM tbITT where QTD_SEP=0 and ORDEM > "&GOrdem&" and NUTAREFA = "& modSeparacao.GNuTare & " order by ORDEM")
	cur.Position = 0
	If cur.RowCount = 0 Then
		Msgbox("Itens já foi separado!!!","Aviso")
		Painel1.Visible = False
		btn1.Visible = True
		atualizaLista
	Else
		Painel1.Visible = True
		btn1.Visible = False
		
		lblInforma.Text  = "Separação - Pegue o produto abaixo."
		lblProduto.Text  = "Prod: " & cur.GetString("CODPROD") &"-"& cur.GetString("PRODUTO")
		lblLote.Text 	 = "Lote: " & cur.GetString("CONTROLE")
		lblQtd.Text 	 = "Qtd: " & cur.GetString("QTD")&" "&cur.GetString("CODVOL")&" ou "& cur.GetString("QTD_SEG")&" "&cur.GetString("CODVOL2")
		lblEndereco.Text = "Endereço: " & cur.GetString("DESC_ENDERECO")
		
		vEndereco = cur.GetString("ENDERECO")
		vQtdSep = cur.GetString("QTD_SEP")
		GOrdem	= cur.GetString("ORDEM")
		
		'Log("*** pula item")
		'Log(cur.GetString("CODPROD"))
		'Log(cur.GetString("ENDERECO"))
		'Log(cur.GetString("QTD"))
		'Log(cur.GetString("QTD_SEP"))
		
		
	End If
	


End Sub

Sub atualizaLista
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, CODVOL, QTD_SEG, CODVOL2, SEQUENCIA,PRODUTO,ENDERECO,QTD_SEP,DESC_ENDERECO  FROM tbITT where NUTAREFA = "& modSeparacao.GNuTare & " order by ORDEM")
	cur.Position = 0
	
	clv3.Clear
	For i = 0 To cur.RowCount - 1
		cur.Position = i
		vQtdSep = cur.GetString("QTD_SEP")
		Log(vQtdSep)
		Log(cur.GetString("QTD"))
		'Log(cur.GetString("CODPROD"))
		' (NUTAREFA TEXT, CODPROD TEXT, CONTROLE TEXT, QTD int, SEQUENCIA INT, PRODUTO  text, CODEND int, ENDERECO text, QTD_SEP int)
		clv3.Add(CreateListItem( _
		            						cur.GetString("CODPROD")& "-" & cur.GetString("PRODUTO"), _ ' Codigo e Produto
		            						"Lote: " & cur.GetString("CONTROLE"), _ ' Situação
		            						"Qtd: " & cur.GetString("QTD")&" "& cur.GetString("CODVOL")& " ou " & cur.GetString("QTD_SEG")&" "& cur.GetString("CODVOL2"), _
											"   Endereço: " & cur.GetString("DESC_ENDERECO"), _			
		            						clv3.AsView.Width, 100dip), _
		            						100dip, cur.GetString("SEQUENCIA"))
	Next
End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)
	If camScan.IsInitialized Then camScan.stopScan
	If pnlCam.IsInitialized Then pnlCam.Visible = False
End Sub

Private Sub InitCamScanner
	pnlCam.Initialize("pnlCam")
	pnlCam.Color = Colors.Black
	pnlCam.Visible = False
	Activity.AddView(pnlCam, 0, 0, 100%x, 100%y)
	
	camScan.Initialize("camScan")
	pnlCam.AddView(camScan, 0, 0, 100%x, 100%y - 70dip)
	
	btnCamCancelar.Initialize("btnCamCancelar")
	btnCamCancelar.Text = "Cancelar"
	btnCamCancelar.TextColor = Colors.White
	Dim cdCamCancelar As ColorDrawable
	cdCamCancelar.Initialize2(Colors.RGB(42, 83, 161), 0dip, 0dip, Colors.RGB(42, 83, 161))
	btnCamCancelar.Background = cdCamCancelar
	pnlCam.AddView(btnCamCancelar, 0, 100%y - 70dip, 100%x, 70dip)
End Sub

Private Sub RequestCamAndShow(target As String)
	scanTarget = target
	rp.CheckAndRequest(rp.PERMISSION_CAMERA)
	Wait For Activity_PermissionResult (Permission As String, Result As Boolean)
	If Result = False Then
		Msgbox("Permissão de câmera negada.", "")
		Return
	End If
	ShowCamScanner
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

Sub btnCamCancelar_Click
	HideCamScanner
End Sub

Sub camScan_result_found(retval As String)
	HideCamScanner
	If retval = Null Then Return
	Dim v As String = retval.Trim
	If v.Length = 0 Then Return
	Select scanTarget
		Case "PROD"
			edtProduto.Text = v
			edtEndereco.RequestFocus
		Case "END"
			edtEndereco.Text = v
			edtProduto.RequestFocus
	End Select
End Sub

Sub edtProduto_LongClick
	RequestCamAndShow("PROD")
End Sub

Sub edtEndereco_LongClick
	RequestCamAndShow("END")
End Sub

Sub btnCancelar_Click
	'Painel1.Visible = False
	'btn1.Visible = True
	GNuSeq = GNuSeq + 1
	lblResult.Text=""
	'carregaIten(GNuSeq)
	pulaIten
End Sub

Sub Activity_KeyPress (KeyCode As Int) As Boolean
	If KeyCode = KeyCodes.KEYCODE_BACK Then
		' Se o Painel1 estiver visível, não fecha a Activity
		If Painel1.Visible = True Then
			' Cancela o back
			' Painel1.Visible = False
			' btn1.Visible = True
			' atualizaLista
			Return True    ' <- bloqueia a ação padrão do botão voltar
		End If
	End If
	Return False   ' permite o comportamento normal do botão voltar
End Sub

Sub btnContinuar_Click
	DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
	vDtFin = DateTime.Date(DateTime.Now)
	
	Dim CurPro As Cursor
	Dim CurSep,Cur As Cursor
	
	Dim vCodBar As String
	Dim vCodProd As String
	Dim vQtdDig,vQtdSal,vQtdCodBarra As Float
	Dim vControle As String
	Dim vSeq As Int
	
	vCodBar = edtProduto.Text.Trim
	vControle = edtEndereco.Text.Trim

	'Log(vEndereco)
	'Log(edtEndereco.Text.Trim)
	If vEndereco <> edtEndereco.Text.Trim Then
		Msgbox("O endereco "&edtEndereco.Text&" não é valido. ","Atenção!")
		lblResult.Text = "O endereco "&edtEndereco.Text&" não é valido. "
		lblResult.TextColor = Colors.Red
		Return
	End If

	
	CurPro = Main.SQL1.ExecQuery("SELECT CODPROD, QUANTIDADE FROM tbCodbarra WHERE CODBARRA = '"& vCodBar &"'"  )
	CurPro.Position = 0
	If CurPro.RowCount = 0 Then
		Msgbox("O produto "&vCodBar&" não pertence ao pedido/nota. ","Atenção!")
		CurPro.Close
		lblResult.Text = "O "&vCodBar&" não pertence ao pedido. "
		lblResult.TextColor = Colors.Red
		edtProduto.Text=""
		edtEndereco.Text=""
		
		Return
	End If
	vCodProd = CurPro.GetString("CODPROD")
	vQtdCodBarra = CurPro.GetString("QUANTIDADE")
	CurPro.Close
	'Log(vQtdCodBarra)
	
	
	Cur = Main.SQL1.ExecQuery("SELECT SEQUENCIA FROM tbITT WHERE ENDERECO = '"& vEndereco &"' and CODPROD= "&vCodProd )
	Cur.Position = 0
	If Cur.RowCount > 0 Then
		GNuSeq = Cur.GetString("SEQUENCIA")
	End If
	Cur.Close
	
	
	ProgressDialogShow2("Enviando Dados... Aguarde!!!",False)
	
	Dim Str As String
	Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
	Str = Str & "<requestBody>"& Chr(13)
	Str = Str & "	<dataSet rootEntity="& Chr(34) &"ItemTarefa"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
	Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
	Str = Str & "		<entity path="& Chr(34) &"Produto"& Chr(34) &"><field name="& Chr(34) &"DESCRPROD"& Chr(34) &"/></entity>"& Chr(13)

	
	'For i = 0 To Cur.RowCount - 1
		'Cur.Position = i
		
		Str = Str & "		<dataRow>"& Chr(13)
		Str = Str & "			<localFields>"& Chr(13)
		Str = Str & "				<SITUACAO>F</SITUACAO>"& Chr(13)
		Str = Str & "				<CODUSUEXEC>"& Main.codusu &"</CODUSUEXEC>"& Chr(13)
		Str = Str & "				<DHINICIALEXEC>"& vDtIni &"</DHINICIALEXEC>"& Chr(13)
		Str = Str & "				<DHFINALEXEC>"& vDtFin &"</DHFINALEXEC>"& Chr(13)
		Str = Str & "				<AD_APPWMS>1</AD_APPWMS>"& Chr(13)
		Str = Str & "			</localFields>"& Chr(13)
		Str = Str & "			<key>"& Chr(13)
		Str = Str & "				<NUTAREFA>" & GNuTare	& "</NUTAREFA>"& Chr(13)
		Str = Str & "				<SEQUENCIA>"& GNuSeq 	& "</SEQUENCIA>"& Chr(13)
		Str = Str & "			</key>"& Chr(13)
		Str = Str & "		</dataRow>"& Chr(13)
	
	'Next
	
	Str = Str & "		</dataSet>"& Chr(13)
	Str = Str & "	<clientEventList/>"& Chr(13)
	Str = Str & "	</requestBody>"& Chr(13)
	Str = Str & "</serviceRequest>"& Chr(13)
	
	' Log(Str)
		
		
	Dim strJob As String
	strJob = Main.gSankhya.ServiceUrl("CRUDServiceProvider.saveRecord", False)
	strJob = strJob & "&Application=DynaformLauncher"
	strJob = strJob & "&resourceID=br.com.sankhya.menu.adicional.AD_Z38"
	
	Dim jEnv As HttpJob
	jEnv.Initialize("jobProPedItem", Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ProgressDialogHide()
		Msgbox("Falha na autenticação Sankhya. Verifique XToken/ClientId/ClientSecret.", "Wms")
		Return
	End If
	jEnv.PostString(strJob, Str)
	jEnv.GetRequest.SetContentType("text/xml;charset=ISO-8859-1")
	Main.gSankhya.ApplyAuthHeaders(jEnv)
	
	Wait For (jEnv) JobDone(jEnv As HttpJob)
	
	If jEnv.Success Then
		Try
	

			' ***** Api consumindo a resposta do XML
			' ***** o retorno vem padão XML
			Dim xml As Xml2Map
			xml.Initialize
						
			Dim root As Map
			root = xml.Parse(jEnv.GetString)
			Dim resp As Map
			resp = root.Get("serviceResponse")
			Dim atri As Map
			atri = resp.Get("Attributes")
			Dim stat As String
			stat = atri.Get("status")
						
			If stat = "1" Then
				ProgressDialogHide()
			
				Main.SQL1.BeginTransaction
				Try
		
					'Log(vDtIni)
					'Log(vDtFin)
					Dim vSql As String
					vSql = "update tbITT set QTD_SEP = (case when QTD = 0 then QTD_SEG else QTD end) "
					vSql = vSql & " , DHINI = '" & vDtIni & "'"
					vSql = vSql & " , DHFIN = '" & vDtFin & "'"
					vSql = vSql & " where ENDERECO = "&vEndereco
					vSql = vSql & "    and CODPROD = "&vCodProd
			
					'Log(vSql)
					Main.SQL1.ExecNonQuery(vSql)
					Main.SQL1.TransactionSuccessful
		
					'Log(vEndereco)
					'Log(vCodProd)
		
					edtProduto.Text=""
					edtEndereco.Text=""
					lblResult.Text=""
		
		
					'carregaIten(GNuSeq)
					'pulaIten

				Catch
					Log(LastException.Message)
					ToastMessageShow("Error: " & LastException.Message, True)
				End Try
				Main.SQL1.EndTransaction
				
				GNuSeq = GNuSeq+1
				pulaIten
				
				
			Else
				ProgressDialogHide()
				'jEnv.Release
				Msgbox(Fun.decodeBase64(resp.Get("statusMessage")), "Wms")
			End If
	
		Catch
			ProgressDialogHide()
			jEnv.Release
			Log(LastException)
			Msgbox("Erro ao interpretar resposta!", "")
		End Try
	Else
		ProgressDialogHide()
		'Msgbox("Erro na conexão: " & jExp.ErrorMessage, "")
		ProgressDialogHide()
		If jEnv.ErrorMessage.Contains("timeout") Then
			Msgbox("O servidor demorou muito para responder. Tente novamente mais tarde.", "Erro de conexão")
		Else
			Msgbox("Erro na conexão: " & jEnv.ErrorMessage,"")
		End If
		jEnv.Release
	End If
	jEnv.Release
	ProgressDialogHide()


End Sub

' Quando o usuário apertar Enter em edtEndereco
Sub edtEndereco_EnterPressed
	edtProduto.RequestFocus  ' Troca o foco para o próximo EditText
End Sub

Sub edtProduto_EnterPressed
	'btnContinuar.RequestFocus  ' Troca o foco para o próximo EditText
	btnContinuar_Click
End Sub

Sub btnEnviar_Click
	Dim bmp As Bitmap
	bmp.InitializeSample(File.DirAssets, "logo.png",48,48)
	Dim Id As InputDialog
	Id.InputType = Id.INPUT_TYPE_NUMBERS
	Id.Input = ""
	Id.Hint  = "Digite o Endereço Destino"
	'Id.PasswordMode =  True
	Id.HintColor = Colors.ARGB(196, 255, 140, 0)
	ret = DialogResponse.CANCEL
	ret = Id.Show("Digite o Endereço", "Leve para o endreço: "&vEndDestCod, "Ok", "", "", bmp)
	If Id.Input = vEndDestCod Then
		
		Dim cur As Cursor
		cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD,CODVOL, QTD_SEG, CODVOL2, SEQUENCIA, PRODUTO, ENDERECO, QTD_SEP, DESC_ENDERECO, ORDEM, DHINI, DHFIN  FROM tbITT where QTD_SEP<>0  order by ORDEM")
		cur.Position = 0
		For i = 0 To cur.RowCount - 1
		cur.Position = i
		
			Log("*** pula item")
			Log(cur.GetString("CODPROD"))
			Log(cur.GetString("QTD_SEP"))
			Log(cur.GetString("DHINI"))
			Log(cur.GetString("DHFIN"))
		
		
'		SQL1.BeginTransaction
'		Try
'			' limpa a tabela de itens conferidos para iniciar do zero
'			SQL1.ExecNonQuery("delete from tbICC ")
'			SQL1.TransactionSuccessful
'			Msgbox("Tabelas temp reiniciada!","")
'		Catch
'			Log(LastException.Message)
'			ToastMessageShow("Error: " & LastException.Message, True)
'		End Try
'		SQL1.EndTransaction

		Next
	End If
End Sub
