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
	
	
End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.

	Private lblPedido As Label
	Private lblConferente As Label
	Private lblEndereco As Label
	
	Private edtQtd As EditText
	Private edtProd As EditText
	Private edtLote As EditText
	
	Private btnContinuar As Button
	Private btnEnviar As Button
	Private btnCancelar As Button
	Dim IME As IME
	Dim fun As funcao
	Private lblResult As Label
	
	Dim EtiquetaModo As String
	Dim EtiquetaAprovador As Int
	Dim EtiquetaNunota As Int
	Dim EtiquetaConcluida As Boolean
	Private pnlCam As Panel
	Private camScan As QRCodeReaderView
	Private btnCamCancelar As Button
	Private rp As RuntimePermissions
	Private scanTarget As String
	
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvConfProduto")
	
	fun.Initialize
	EtiquetaModo = ""
	EtiquetaAprovador = 0
	EtiquetaNunota = 0
	EtiquetaConcluida = False
	
	lblPedido.Text = "Pedido: " & modConferencia.GNunota
	lblConferente.Text = "Conferente: " & Main.Usuario
	lblEndereco.Text = "End: " & modConferencia.GEnd
	
	ConfiguraEditTextModerno(edtQtd)
	ConfiguraEditTextModerno(edtProd)
	ConfiguraEditTextModerno(edtLote)
	
	If modConferencia.Status = "Conferencia com divergencia" Then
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
	End If
	
	AtuaCodBarra(modConferencia.GNunota)
	'Log(modConferencia.GNuconf.Trim)
	If modConferencia.GNuconf = 0 Then
		IniFinConf(1) '-- param 1 iniciar
	End If
	
	
	IME.Initialize("IME")
	IME.AddHandleActionEvent(edtLote) ' edtTexto é o nome do seu EditText
	IME.AddHandleActionEvent(edtProd) ' edtTexto é o nome do seu EditText

	InitCamScanner
	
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
	Str = Str & "				<NUSEPARACAO>"& modConferencia.GNuSep	& "</NUSEPARACAO>"& Chr(13)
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
				'jIFin.Release
				Msgbox("Enviado com Sucesso!","Atenção!")
				modConferencia.atuaLista = True
				Activity.Finish
				
			Else
				ProgressDialogHide()
				'jIFin.Release
				Msgbox(fun.decodeBase64(resp.Get("statusMessage")), "Wms")
			End If
		
		Catch
			ProgressDialogHide()
			'jIFin.Release
			Msgbox("Erro ao interpretar resposta!"& jIFin.ErrorMessage, "")
		End Try
	Else
		ProgressDialogHide()
		If jIFin.ErrorMessage.Contains("timeout") Then
			Msgbox("O servidor demorou muito para responder. Tente novamente mais tarde.", "Erro de conexão")
		Else
			Msgbox("Erro na conexão: " & jIFin.ErrorMessage,"")
		End If
		'jIFin.Release
		'Msgbox("Erro na conexão: " & jIFin.ErrorMessage,"")
	End If
	jIFin.Release
	
	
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
			edtProd.Text = v
			edtQtd.RequestFocus
		Case "LOTE"
			edtLote.Text = v
			edtQtd.RequestFocus
	End Select
End Sub

Sub edtProd_LongClick
	RequestCamAndShow("PROD")
End Sub

Sub edtLote_LongClick
	RequestCamAndShow("LOTE")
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

Sub AtuaCodBarra(vNunota As String)
	
	ProgressDialogShow2("Atualizando Cód. Barras. Aguarde!!!",False)
	Dim Str,vSql As String
		

	vSql = " Select CODPROD,CODBARRA,CODVOL,QUANTIDADE "&Chr(13)
	vSql = vSql & " from VFXEAN "&Chr(13)
	vSql = vSql & " where TABELA<> 'TGFEST' AND "&Chr(13)
	vSql = vSql & " CODPROD IN ("&Chr(13)
	vSql = vSql & "				Select CODPROD "&Chr(13)
	vSql = vSql & "				FROM TGWITT "&Chr(13)
	vSql = vSql & "				WHERE NUTAREFA = (Select NUTAREFA from TGWSEP WHERE nunota = " & vNunota & " and NUSEPARACAO = "& modConferencia.GNuSep& " ) "&Chr(13)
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
		AtuaItensSep(vNunota)
		
							
	Else
		jAtua.Release
		ProgressDialogHide()
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		Msgbox("Error: " & statusMessage, "")
	End If
	
	
	
End Sub

Sub AtuaItensSep(vNunota As String)
	ProgressDialogShow2("Atualizando Itens Nota. Aguarde!!!",False)
	Dim Str,vSql As String
		
	vSql = " Select NUTAREFA,CODPROD,RTRIM(CONTROLE) AS CONTROLE, SUM(QTDDEST) As QTD "&Chr(13)
	vSql = vSql & " FROM TGWITT  "&Chr(13)
	vSql = vSql & " WHERE NUTAREFA = (Select top 1 NUTAREFA FROM TGWSEP WHERE NUNOTA = " & vNunota & " and NUSEPARACAO = "& modConferencia.GNuSep& ") "&Chr(13)
	vSql = vSql & " And SITUACAO = 'F' "&Chr(13)
	vSql = vSql & " group by NUTAREFA,CODPROD,CONTROLE "&Chr(13)
	vSql = vSql & " ORDER BY 2 "&Chr(13)
		
	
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
	
	Dim jIten As HttpJob
	jIten.Initialize("" , Me)
	jIten.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jIten.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jIten.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jIten)
	
	Wait For (jIten) JobDone(jIten As HttpJob)
	
	Dim JSON As JSONParser
	JSON.Initialize(jIten.GetString2("ISO-8859-1"))
				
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
			Main.SQL1.ExecNonQuery("delete from tbITT ")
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
				' ' (NUTAREFA int, SEQUENCIA int, CODPROD int, PRODUTO text, CONTROLE text, CODEND int, DESC_ENDERECO text, QTD int, CODVOL text, QTD_SEG int, CODVOL2 text, ENDERECO text, ORDEM int, QTD_SEP int, DHINI text, DHFIN text, NURECEBIMENTO int  )
				'Main.SQL1.ExecNonQuery("INSERT INTO tbITT VALUES('" & elementData.Get(0) & "','" & elementData.Get(1) & "','" & elementData.Get(2) & "','" & elementData.Get(3) &"' )")
				Main.SQL1.ExecNonQuery("INSERT INTO tbITT (NUTAREFA,CODPROD,CONTROLE,QTD )  VALUES('" & elementData.Get(0) & "','" & elementData.Get(1) & "','" & elementData.Get(2) & "','" & elementData.Get(3) &"' )")
				Main.SQL1.TransactionSuccessful
				 'Log(elementData.Get(1)&"-"&elementData.Get(2)&"-"&elementData.Get(3))
				
			Catch
				Log(LastException.Message)
				ToastMessageShow("Error: " & LastException.Message, True)
			End Try
			Main.SQL1.EndTransaction
				
		Next
		
		ProgressDialogHide()
		jIten.Release
	Else
		ProgressDialogHide()
		jIten.Release
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		ToastMessageShow("Error: " & statusMessage, True)
		
	End If
	jIten.Release
End Sub

Private Sub HandleEtiquetaScan(raw As String) As ResumableSub
	If raw = "" Then Return False
	If EtiquetaConcluida Then
		Msgbox("Conferência concluída. Não é permitido bipar novos itens.", "Atenção!")
		Return True
	End If
	
	Dim parsed As Map = ParseEtiquetaPayload(raw)
	If parsed.IsInitialized = False Then Return False
	If parsed.ContainsKey("NUNOTA") = False Or parsed.ContainsKey("ITENS") = False Then Return False
	
	Dim nunota As Int = parsed.Get("NUNOTA")
	Dim itens As List = parsed.Get("ITENS")
	If nunota = 0 Or itens.IsInitialized = False Or itens.Size = 0 Then Return False
	
	If nunota <> modConferencia.GNunota Then
		Msgbox("Etiqueta do pedido " & nunota & " não corresponde ao pedido selecionado (" & modConferencia.GNunota & ").", "Atenção!")
		Return True
	End If
	
	EtiquetaNunota = nunota
	
	If EtiquetaModo = "" Then
		Dim modo As String = SelecionarModoEtiqueta
		If modo = "" Then
			ResetEtiquetaFlow
			Return True
		End If
		
		If modo = "BIPAGEM MISTA" Then
			Wait For (VerificarAprovacaoEtiquetaMista(nunota)) Complete (aprovRes As Map)
			Dim ok As Boolean = aprovRes.Get("OK")
			Dim aprovador As Int = aprovRes.Get("APROVADOR")
			If ok = False Then
				Dim r As Int = Msgbox2("APROVAÇÃO PENDENTE!", "Wms", "Tentar Novamente", "", "Sair", Null)
				If r = DialogResponse.POSITIVE Then
					EtiquetaModo = ""
					Return True
				Else
					ResetEtiquetaFlow
					Return True
				End If
			End If
			EtiquetaAprovador = aprovador
		End If
		
		EtiquetaModo = modo
	End If
	
	Dim tipo As String
	If itens.Size > 1 Then
		tipo = "PALETE"
	Else If EtiquetaModo = "BIPAGEM UM A UM" Then
		tipo = "UMA A UM"
	Else
		tipo = EtiquetaModo
	End If
	
	For Each it As Map In itens
		Dim codprod As Int = it.Get("CODPROD")
		Dim qtd As Float = it.Get("QTD")
		
		If EtiquetaModo = "BIPAGEM MISTA" Then
			Dim qtdM As Float = SolicitarQuantidadeMista(codprod)
			If qtdM <= 0 Then Return True
			qtd = qtdM
		End If
		
		Wait For (ProcessarItemEtiqueta(nunota, codprod, qtd, tipo)) Complete (continua As Boolean)
		If continua = False Then Return True
	Next
	
	AtualizarResumoEtiqueta(nunota)
	
	edtQtd.Text = 1
	edtProd.Text = ""
	edtLote.Text = ""
	edtProd.RequestFocus
	
	Return True
End Sub

Private Sub SelecionarModoEtiqueta As String
	Dim Opcao() As String
	Opcao = Array As String("Bipagem um a um", "Bipagem Mista")
	
	Dim r As List
	r.Initialize
	r.AddAll(Opcao)
	
	Dim x As id
	Dim m As Int
	m = x.InputList1(r, "SELECIONE O TIPO DE BIPAGEM")
	
	If m = 0 Then Return "BIPAGEM UM A UM"
	If m = 1 Then Return "BIPAGEM MISTA"
	Return ""
End Sub

Private Sub SolicitarQuantidadeMista(codprod As Int) As Float
	Dim Id As InputDialog
	Id.InputType = Id.INPUT_TYPE_NUMBERS
	Id.Hint = "Quantidade"
	Dim ret As Int
	ret = Id.Show("Digite a quantidade para o produto " & codprod, "Conferência Mista", "OK", "", "Cancelar", Null)
	If ret <> DialogResponse.POSITIVE Then Return 0
	If IsNumber(Id.Input) = False Then Return 0
	Return Id.Input
End Sub

Private Sub ParseEtiquetaPayload(raw As String) As Map
	Dim res As Map
	
	Dim itens As List
	itens.Initialize
	
	Dim nunota As Int = 0
	
	Dim up As String = raw.ToUpperCase
	
	If up.Contains("NUNOTA=") Or up.Contains("CODPROD=") Then
		Dim normalized As String = raw
		If up.Contains("ITENS=") = False Then
			normalized = normalized.Replace("|", ";")
		End If
		Dim parts() As String = Regex.Split(";", normalized)
		Dim codprodSingle As Int = 0
		Dim qtdSingle As Float = 0
		Dim itensRaw As String = ""
		
		For i = 0 To parts.Length - 1
			Dim p As String = parts(i).Trim
			If p = "" Then Continue
			Dim kv() As String = Regex.Split("=", p)
			If kv.Length < 2 Then Continue
			Dim k As String = kv(0).Trim.ToUpperCase
			Dim v As String = kv(1).Trim
			
			If k = "NUNOTA" And IsNumber(v) Then nunota = v
			If k = "CODPROD" And IsNumber(v) Then codprodSingle = v
			If (k = "QTD" Or k = "QUANT" Or k = "QUANTIDADE") And IsNumber(v) Then qtdSingle = v
			If k = "ITENS" Then itensRaw = v
		Next
		
		If itensRaw <> "" Then
			Dim itensParts() As String = Regex.Split("\\|", itensRaw)
			For j = 0 To itensParts.Length - 1
				Dim ip As String = itensParts(j).Trim
				If ip = "" Then Continue
				Dim pq() As String = Regex.Split("[,:]", ip)
				If pq.Length < 2 Then Continue
				If IsNumber(pq(0).Trim) = False Or IsNumber(pq(1).Trim) = False Then Continue
				Dim it As Map
				it.Initialize
				it.Put("CODPROD", pq(0).Trim)
				it.Put("QTD", pq(1).Trim)
				itens.Add(it)
			Next
		Else If nunota > 0 And codprodSingle > 0 And qtdSingle > 0 Then
			Dim it As Map
			it.Initialize
			it.Put("CODPROD", codprodSingle)
			it.Put("QTD", qtdSingle)
			itens.Add(it)
		End If
		
		If nunota > 0 And itens.Size > 0 Then
			res.Initialize
			res.Put("NUNOTA", nunota)
			res.Put("ITENS", itens)
			Return res
		End If
		Return res
	End If
	
	If raw.Contains("|") Then
		Dim t() As String = Regex.Split("\\|", raw)
		If t.Length >= 3 And IsNumber(t(0).Trim) And IsNumber(t(1).Trim) And IsNumber(t(2).Trim) Then
			nunota = t(0).Trim
			Dim it As Map
			it.Initialize
			it.Put("CODPROD", t(1).Trim)
			it.Put("QTD", t(2).Trim)
			itens.Add(it)
			res.Initialize
			res.Put("NUNOTA", nunota)
			res.Put("ITENS", itens)
			Return res
		End If
	End If
	Return res
End Sub

Private Sub VerificarAprovacaoEtiquetaMista(nunota As Int) As ResumableSub
	Dim res As Map
	res.Initialize
	res.Put("OK", False)
	res.Put("APROVADOR", 0)
	
	Dim vSql As String
	vSql = "SELECT TOP 1 CODUSU, CONFERENCIA_MISTA FROM AD_TGWAPROVCONF WHERE NUNOTA = " & nunota & " ORDER BY DT_APONTAMENTO DESC"
	
	Dim Str As String
	Str = "{" & Chr(13)
	Str = Str & Chr(34) & "serviceName" & Chr(34) & ":" & Chr(34) & "DbExplorerSP.executeQuery" & Chr(34) & "," & Chr(13)
	Str = Str & "	" & Chr(34) & "requestBody" & Chr(34) & ": {" & Chr(13)
	Str = Str & "			" & Chr(34) & "sql" & Chr(34) & ": " & Chr(34) & vSql & Chr(34) & Chr(13)
	Str = Str & "		}" & Chr(13)
	Str = Str & "}" & Chr(13)
	
	Dim jAprov As HttpJob
	jAprov.Initialize("" , Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		jAprov.Release
		Return res
	End If
	jAprov.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jAprov.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jAprov.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jAprov)
	
	Wait For (jAprov) JobDone(jAprov As HttpJob)
	
	If jAprov.Success Then
		Try
			Dim JSON As JSONParser
			JSON.Initialize(jAprov.GetString2("ISO-8859-1"))
			Dim root As Map = JSON.NextObject
			Dim status As Int = root.Get("status")
			If status = 1 Then
				Dim responseBody As Map = root.Get("responseBody")
				Dim rows As List = responseBody.Get("rows")
				If rows.Size > 0 Then
					Dim elementData As List = rows.Get(0)
					Dim aprovador As Int = elementData.Get(0)
					Dim flag As String = "" & elementData.Get(1)
					flag = flag.Trim.ToUpperCase
					If flag = "TRUE" Or flag = "S" Or flag = "1" Then
						res.Put("OK", True)
						res.Put("APROVADOR", aprovador)
					End If
				End If
			End If
		Catch
		End Try
	End If
	
	jAprov.Release
	Return res
End Sub

Private Sub ProcessarItemEtiqueta(nunota As Int, codprod As Int, qtd As Float, tipo As String) As ResumableSub
	If codprod <= 0 Or qtd <= 0 Then
		Msgbox("Etiqueta inválida (produto ou quantidade).", "Atenção!")
		Return False
	End If
	
	Dim qtdReq As Float = Main.SQL1.ExecQuerySingleResult("SELECT IFNULL(SUM(QTD),0) FROM tbITT WHERE CODPROD = " & codprod)
	If qtdReq <= 0 Then
		Msgbox("O produto " & codprod & " não pertence ao pedido.", "Atenção!")
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
		Return False
	End If
	
	Dim qtdCon As Float = Main.SQL1.ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = " & nunota & " AND CODPROD = " & codprod)
	If qtdCon >= qtdReq Then
		Msgbox("Conferência para este produto já finalizada!", "Atenção!")
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
		Return False
	End If
	
	If (qtdCon + qtd) > qtdReq Then
		Msgbox("Quantidade excede o previsto. Previsto: " & qtdReq & " / Já conferido: " & qtdCon, "Atenção!")
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
		Return False
	End If
	
	Dim dth As String = DateTime.Now
	Dim aprovador As Int = 0
	If EtiquetaModo = "BIPAGEM MISTA" Then aprovador = EtiquetaAprovador
	
	Main.SQL1.BeginTransaction
	Try
		Main.SQL1.ExecNonQuery("INSERT INTO tbConfWms VALUES(" & nunota & "," & codprod & "," & qtd & ",'" & dth & "'," & aprovador & ",'" & SqlEscape(tipo) & "'," & Main.codusu & ",'N')")
		Main.SQL1.TransactionSuccessful
	Catch
	End Try
	Main.SQL1.EndTransaction
	
	Wait For (EnviarBipagemServidor(nunota, codprod, qtd, aprovador, tipo)) Complete (enviado As Boolean)
	If enviado Then
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("UPDATE tbConfWms SET ENVIADO = 'S' WHERE NUNOTA = " & nunota & " AND CODPROD = " & codprod & " AND DTH = '" & dth & "'")
			Main.SQL1.TransactionSuccessful
		Catch
		End Try
		Main.SQL1.EndTransaction
	End If
	
	qtdCon = Main.SQL1.ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = " & nunota & " AND CODPROD = " & codprod)
	If qtdCon >= qtdReq Then
		Msgbox("Conferência concluída para o produto " & codprod & ".", "Wms")
	End If
	
	lblResult.Text = "OK"
	lblResult.TextColor = Colors.Green
	
	Return True
End Sub

Private Sub EnviarBipagemServidor(nunota As Int, codprod As Int, qtd As Float, aprovador As Int, tipo As String) As ResumableSub
	Dim vAprov As String
	If aprovador > 0 Then
		vAprov = aprovador
	Else
		vAprov = "NULL"
	End If
	
	Dim vSql As String
	vSql = "INSERT INTO AD_TGWCONFWMS (NUNOTA, CODPROD, QUANT, DT_CONFERENCIA, APROVADOR, TIPO_BIPAGEM, CONFERENTE) VALUES (" & nunota & "," & codprod & "," & qtd & ", GETDATE(), " & vAprov & ", '" & SqlEscape(tipo) & "', " & Main.codusu & ")"
	
	Dim Str As String
	Str = "{" & Chr(13)
	Str = Str & Chr(34) & "serviceName" & Chr(34) & ":" & Chr(34) & "DbExplorerSP.executeQuery" & Chr(34) & "," & Chr(13)
	Str = Str & "	" & Chr(34) & "requestBody" & Chr(34) & ": {" & Chr(13)
	Str = Str & "			" & Chr(34) & "sql" & Chr(34) & ": " & Chr(34) & vSql & Chr(34) & Chr(13)
	Str = Str & "		}" & Chr(13)
	Str = Str & "}" & Chr(13)
	
	Dim jIns As HttpJob
	jIns.Initialize("" , Me)
	Wait For (Main.gSankhya.EnsureAccessToken) Complete (okTok As Boolean)
	If okTok = False Then
		jIns.Release
		Return False
	End If
	jIns.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jIns.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jIns.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jIns)
	
	Wait For (jIns) JobDone(jIns As HttpJob)
	
	Dim ok As Boolean = False
	If jIns.Success Then
		Try
			Dim JSON As JSONParser
			JSON.Initialize(jIns.GetString2("ISO-8859-1"))
			Dim root As Map = JSON.NextObject
			Dim status As Int = root.Get("status")
			If status = 1 Then ok = True
		Catch
		End Try
	End If
	
	jIns.Release
	Return ok
End Sub

Private Sub AtualizarResumoEtiqueta(nunota As Int)
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT CODPROD, SUM(QTD) AS QTDREQ FROM tbITT GROUP BY CODPROD")
	cur.Position = 0
	
	Dim concluidos As Int = 0
	For i = 0 To cur.RowCount - 1
		cur.Position = i
		Dim codprod As Int = cur.GetInt("CODPROD")
		Dim qtdReq As Float = cur.GetString("QTDREQ")
		Dim qtdCon As Float = Main.SQL1.ExecQuerySingleResult("SELECT IFNULL(SUM(QUANTIDADE),0) FROM tbConfWms WHERE NUNOTA = " & nunota & " AND CODPROD = " & codprod)
		If qtdCon >= qtdReq Then concluidos = concluidos + 1
	Next
	
	Dim total As Int = cur.RowCount
	cur.Close
	
	Dim faltam As Int = total - concluidos
	If faltam <= 0 Then
		EtiquetaConcluida = True
		Msgbox("Conferência concluída!", "Wms")
	Else
		ToastMessageShow("Faltam " & faltam & " produto(s) para concluir.", False)
	End If
End Sub

Private Sub ResetEtiquetaFlow
	EtiquetaModo = ""
	EtiquetaAprovador = 0
	EtiquetaNunota = 0
	EtiquetaConcluida = False
	Main.SQL1.BeginTransaction
	Try
		Main.SQL1.ExecNonQuery("DELETE FROM tbConfWms WHERE NUNOTA = " & modConferencia.GNunota)
		Main.SQL1.TransactionSuccessful
	Catch
	End Try
	Main.SQL1.EndTransaction
	
	edtQtd.Text = 1
	edtProd.Text = ""
	edtLote.Text = ""
	edtProd.RequestFocus
End Sub

Private Sub SqlEscape(v As String) As String
	If v = Null Then Return ""
	Return v.Replace("'", "''")
End Sub

Sub btnContinuar_Click
	Dim raw As String = edtProd.Text.Trim
	Wait For (HandleEtiquetaScan(raw)) Complete (handled As Boolean)
	If handled Then Return
	
	Dim CurPro As Cursor
	Dim CurSep,Cur As Cursor
	
	
	Dim vCodBar As String
	Dim vCodProd As String
	Dim vQtdSep,vQtdDig,vQtdSal,vQtdCodBarra As Float
	Dim vControle As String
	Dim vSeq As Int
	
	vCodBar = raw
	vControle = edtLote.Text.Trim
	vQtdDig = edtQtd.Text.Trim
	
	CurPro = Main.SQL1.ExecQuery("SELECT CODPROD, QUANTIDADE FROM tbCodbarra WHERE CODBARRA = '"& vCodBar &"' " )
	CurPro.Position = 0
	If CurPro.RowCount = 0 Then
		Msgbox("O produto "&vCodBar&" não pertence ao pedido/nota. ","Atenção!")
		CurPro.Close
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
		edtQtd.Text = 1
		edtProd.Text=""
		edtLote.Text=""
		edtProd.RequestFocus
		
		Return
	End If
	vCodProd = CurPro.GetString("CODPROD")
	vQtdCodBarra = CurPro.GetString("QUANTIDADE")
	CurPro.Close
	'edtLote.Visible = True
	
	CurSep = Main.SQL1.ExecQuery("SELECT SEQUENCIA FROM tbICC order by SEQUENCIA desc LIMIT 1" )
	CurSep.Position = 0
	If CurSep.RowCount > 0 Then
		'Log(CurSep.GetInt("SEQUENCIA") + 1)
		vSeq = CurSep.GetInt("SEQUENCIA") + 1
	Else
		vSeq = 1
	End If
	CurSep.Close
	
	
	CurSep = Main.SQL1.ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD='"& vCodProd &"' and CONTROLE ='"&vControle.ToUpperCase&"' " )
	CurSep.Position = 0
	If CurSep.RowCount = 0 Then
		Msgbox("Não houve separação do produto: " & vCodBar & " com lote: " & vControle.ToUpperCase,"Atenção!")
		CurSep.Close
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
		
		edtQtd.Text = 1
		edtProd.Text=""
		edtLote.Text=""
		edtProd.RequestFocus
		
		Return
	End If
	vQtdSep = CurSep.GetString("QTD")
	CurSep.Close
	
	
	' NUCONFERENCIA,SEQUENCIA,CODUSU,CODBARRA,CONTROLE,QUANTIDADE
	Cur = Main.SQL1.ExecQuery("SELECT NUCONFERENCIA,SEQUENCIA,CODUSU,CODBARRA,CONTROLE,QUANTIDADE,CODPROD  FROM tbICC WHERE CODPROD='"& vCodProd &"' and CONTROLE ='"&vControle.ToUpperCase&"' " )
	Cur.Position = 0
	If Cur.RowCount > 0 Then
		vQtdSal = Cur.GetString("QUANTIDADE")
	End If
	
	'Log("Separ: "&vQtdSep)
	'Log("Salvo: "&vQtdSal)
	'Log("Digit: "&vQtdDig)
	
	
	
	vQtdDig = (vQtdCodBarra*vQtdDig)
	Log("Qtd Código Barras: "&(vQtdDig))
	
'	If (vQtdDig+vQtdSal) > vQtdSep Then
'		Msgbox("A quantidade conferida é superior à quantidade solicitada na nota. Favor, contar novamente este produto. ","Atenção!")
'		lblResult.Text = "ERRO"
'		lblResult.TextColor = Colors.Red
'		
'		edtQtd.Text = 1
'		edtProd.Text=""
'		edtLote.Text=""
'		edtProd.RequestFocus
'		
'		Return
'	End If
		

	
	If Cur.RowCount = 0 Then
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("INSERT INTO tbICC VALUES('" & modConferencia.GNuconf & "'," & vSeq & ",'" & Main.codusu & "','" & vCodBar &"','" & vControle & "',"& vQtdDig & ","&vCodProd&",'N' )")
			Main.SQL1.TransactionSuccessful
		Catch
			Log(LastException.Message)
			ToastMessageShow("Error: " & LastException.Message, True)
		End Try
		Main.SQL1.EndTransaction
	Else
		Main.SQL1.BeginTransaction
		Try
			Dim vSql As String
			vSql = "update tbICC set QUANTIDADE = "& (vQtdDig+vQtdSal)
			vSql = vSql & " , ENVIADO='N' "
			vSql = vSql & " where CODBARRA = "&vCodBar
			vSql = vSql & " and CONTROLE = '"&vControle.ToUpperCase&"'"
			
			Main.SQL1.ExecNonQuery(vSql)
			Main.SQL1.TransactionSuccessful
			
		Catch
			Log(LastException.Message)
			ToastMessageShow("Error: " & LastException.Message, True)
		End Try
		Main.SQL1.EndTransaction
	End If
	Cur.Close
	
	
	' Msgbox("Conferência Incluida!!! ","Aviso!")
	
	If (vQtdDig+vQtdSal) > vQtdSep Then
		lblResult.Text = "ERRO"
		lblResult.TextColor = Colors.Red
	Else
		lblResult.Text = "OK"
		lblResult.TextColor = Colors.Green
	End If
	
	
	edtQtd.Text = 1
	edtProd.Text=""
	edtLote.Text=""
	edtProd.RequestFocus

End Sub

Sub btnEnviar_Click

Dim cur As Cursor
cur = Main.SQL1.ExecQuery("SELECT NUCONFERENCIA, SEQUENCIA, CODUSU, CODBARRA, CONTROLE, QUANTIDADE, CODPROD FROM tbICC where ENVIADO<>'S' " )
cur.Position = 0
For i = 0 To cur.RowCount - 1
		cur.Position = i
		
		Dim vCodProd As Int = cur.GetString("CODPROD")
		Dim vControle As String = cur.GetString("CONTROLE")
		Dim vQtdSep As Float = cur.GetString("QUANTIDADE")
		
		Dim CurSep As Cursor
		CurSep = Main.SQL1.ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD='"& vCodProd &"' and CONTROLE ='"&vControle.ToUpperCase&"' " )
		CurSep.Position = 0
		If CurSep.RowCount > 0 Then
				Dim vQtdCon As Float = CurSep.GetString("QTD")
				'If vQtdSep <> vQtdCon Then
					'Msgbox("Item com divergencia!!! "&vCodProd&" Lote "&vControle,"Atenção!")
					'Return
				'End If
		End If
		CurSep.Close
Next


If 	cur.RowCount > 0 Then
		
		ProgressDialogShow2("Enviando Dados... Aguarde!!!",False)
	
		Dim Str As String
		Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
		Str = Str & "<requestBody>"& Chr(13)
		Str = Str & "	<dataSet rootEntity="& Chr(34) &"ItemConferencia"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
		Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
		Str = Str & "		<entity path="& Chr(34) &"Produto"& Chr(34) &"><field name="& Chr(34) &"DESCRPROD"& Chr(34) &"/></entity>"& Chr(13)

	
	For i = 0 To cur.RowCount - 1
		cur.Position = i
		
		Str = Str & "		<dataRow>"& Chr(13)
		Str = Str & "			<localFields>"& Chr(13)
		Str = Str & "				<QTDECONF>" & cur.GetString("QUANTIDADE") & "</QTDECONF>"& Chr(13)
		Str = Str & "				<RECONTAGEM>N</RECONTAGEM>"& Chr(13)
		Str = Str & "			</localFields>"& Chr(13)
		Str = Str & "			<key>"& Chr(13)
		Str = Str & "				<NUCONFERENCIA>"& cur.GetString("NUCONFERENCIA")	& "</NUCONFERENCIA>"& Chr(13)
		Str = Str & "				<SEQUENCIA>" 	& cur.GetString("SEQUENCIA") 		& "</SEQUENCIA>"& Chr(13)
		Str = Str & "				<CODUSU>" 		& cur.GetString("CODUSU") 			& "</CODUSU>"& Chr(13)
		Str = Str & "				<CODBARRA>"		& cur.GetString("CODBARRA") 		& "</CODBARRA>"& Chr(13)
		Str = Str & "				<CONTROLE>"		& cur.GetString("CONTROLE") 		& "</CONTROLE>"& Chr(13)
		Str = Str & "				<CODPROD>"		& cur.GetString("CODPROD") 		& "</CODPROD>"& Chr(13)
		Str = Str & "				<TIPOVOLUME>N</TIPOVOLUME>"& Chr(13)
		Str = Str & "				<CODVOLUME>0</CODVOLUME>"& Chr(13)
		Str = Str & "			</key>"& Chr(13)
		Str = Str & "		</dataRow>"& Chr(13)
	
	Next
	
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
				' limpa a tabela de itens conferidos para iniciar do zero
				Main.SQL1.ExecNonQuery("update tbICC set ENVIADO = 'S' where ENVIADO<>'S' ")
				Main.SQL1.TransactionSuccessful
			Catch
				Log(LastException.Message)
				ToastMessageShow("Error: " & LastException.Message, True)
			End Try
			Main.SQL1.EndTransaction
			
			' // envia o fechamento da Conferencia
			IniFinConf(2) '**-- fechamento
				
		Else
			ProgressDialogHide()
			'jEnv.Release
			Msgbox(fun.decodeBase64(resp.Get("statusMessage")), "Wms")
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
	
Else
		Msgbox("Não tem registro." ,"Infor.")
		IniFinConf(2)
End If
	
	
End Sub

Sub btnCancelar_Click
	Activity.Finish
End Sub

Sub edtLote_Action
	btnContinuar_Click
	' edtOutraCoisa.RequestFocus
End Sub

Sub edtProd_EnterPressed
	' Quando o usuário apertar Enter/Done/etc
	edtLote.RequestFocus
End Sub

