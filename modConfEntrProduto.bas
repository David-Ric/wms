B4A=true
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
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	Dim San As Sankhya
	Dim Fun As funcao
	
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
	Dim Fun As funcao
	Private lblResult As Label
	Dim tmrLeitura As Timer
	Private pnlCam As Panel
	Private camScan As QRCodeReaderView
	Private btnCamCancelar As Button
	Private rp As RuntimePermissions
	Private scanTarget As String

End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)
	If camScan.IsInitialized Then camScan.stopScan
	If pnlCam.IsInitialized Then pnlCam.Visible = False
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	'Activity.LoadLayout("Layout1")
	Activity.LoadLayout("actvConfProduto")
	
	Fun.Initialize

	lblPedido.Text = "Nota: " & modConfEntrada.GNunota
	lblConferente.Text = "Conferente: " & Main.Usuario
	lblEndereco.Text = "Endereço: " & modConfEntrada.GEnd
	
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
	
	AtuaCodBarra(modConfEntrada.GNunota)
	
	If modConferencia.GNuconf = 0 Then
		' IniFinConf(1) '-- param 1 iniciar
	End If
	
	
	IME.Initialize("IME")
	IME.AddHandleActionEvent(edtProd) ' edtTexto é o nome do seu EditText
	IME.AddHandleActionEvent(edtLote) ' edtTexto é o nome do seu EditText
	tmrLeitura.Initialize("tmrLeitura", 200)

	InitCamScanner
	
	edtProd.RequestFocus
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
	vSql = vSql & "				select CODPROD from TGFITE WHERE NUNOTA = (select NUNOTA from TGWREC WHERE NURECEBIMENTO = "& modConfEntrada.GNuRec& ") "&Chr(13)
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
		AtuaItensRec(vNunota)
		
							
	Else
		jAtua.Release
		ProgressDialogHide()
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		Msgbox("Error: " & statusMessage, "")
	End If
	
	
	
End Sub

Sub edtProd_TextChanged (Old As String, New As String)
'	tmrLeitura.Enabled = False
'	tmrLeitura.Enabled = True
End Sub

Sub tmrLeitura_Tick
	tmrLeitura.Enabled = False
	Dim codigo As String = edtProd.Text.Trim
	If codigo.Length < 8 Then
		ToastMessageShow("Leitura inválida, use o leitor!", True)
		edtProd.Text = ""
	Else
		edtLote.RequestFocus
	End If
End Sub

Sub AtuaItensRec(vNunota As String)
	ProgressDialogShow2("Atualizando Itens Nota. Aguarde!!!",False)
	Dim Str,vSql As String
		
	vSql = " Select REC.NURECEBIMENTO, ITE.CODPROD, RTRIM(ITE.CONTROLE) AS CONTROLE, ITE.QTDNEG "&Chr(13)
	vSql = vSql & " FROM TGWREC REC "&Chr(13)
	vSql = vSql & " JOIN TGFITE ITE ON ITE.NUNOTA = REC.NUNOTA "&Chr(13)
	vSql = vSql & " WHERE REC.NURECEBIMENTO = "& modConfEntrada.GNuRec &Chr(13)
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
			' NUTAREFA int, SEQUENCIA int, CODPROD int, PRODUTO text, CONTROLE text, CODEND int, DESC_ENDERECO text, QTD int, CODVOL text, QTD_SEG int, CODVOL2 text, ENDERECO text, ORDEM int, QTD_SEP int, DHINI text, DHFIN text, NURECEBIMENTO int
			'Log(elementData.Get(0)&"-"&elementData.Get(1)&"-"&elementData.Get(2)&"-"&elementData.Get(3))
			Main.SQL1.BeginTransaction
			Try
				' (NUTAREFA int, SEQUENCIA int, CODPROD int, PRODUTO text, CONTROLE text, CODEND int, DESC_ENDERECO text, QTD int, CODVOL text, QTD_SEG int, CODVOL2 text, ENDERECO text, ORDEM int, QTD_SEP int, DHINI text, DHFIN text, NURECEBIMENTO int  )
				Main.SQL1.ExecNonQuery("INSERT INTO tbITT (NURECEBIMENTO,CODPROD,CONTROLE,QTD) VALUES(" & elementData.Get(0) & "," & elementData.Get(1) & ",'" & elementData.Get(2) & "'," & elementData.Get(3) &" )")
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

Sub btnCancelar_Click
	Activity.Finish
End Sub

Sub btnContinuar_Click
	Dim CurPro As Cursor
	Dim CurSep,Cur As Cursor
	
	
	Dim vCodBar As String
	Dim vCodProd As String
	Dim vQtdSep,vQtdDig,vQtdSal,vQtdCodBarra As Float
	Dim vControle As String
	Dim vSeq As Int
	
	vCodBar = edtProd.Text.Trim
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
	
	
	'CurSep = Main.SQL1.ExecQuery("SELECT QTD FROM tbITT WHERE CODPROD="& vCodProd &" and CONTROLE ='"&vControle.ToUpperCase&"' " )
	CurSep = Main.SQL1.ExecQuery("SELECT sum(QTD) as QTD FROM tbITT WHERE CODPROD="& vCodProd &" and CONTROLE ='" & vControle & "'")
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
	Cur = Main.SQL1.ExecQuery("SELECT QUANTIDADE as qtd  FROM tbICC WHERE CODPROD='"& vCodProd &"' and CONTROLE ='" & vControle & "' " )
	'Cur = Main.SQL1.ExecQuery("SELECT sum(QUANTIDADE) as qtd  FROM tbICC WHERE CODPROD='"& vCodProd &"' and CONTROLE ='" & vControle & "' " )
	Cur.Position = 0
	If Cur.RowCount > 0 Then
		vQtdSal = Cur.GetInt("qtd")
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
			vQtdDig = vQtdSal + vQtdDig
			Main.SQL1.ExecNonQuery("INSERT INTO tbICC VALUES('" & modConfEntrada.GNuConf & "'," & vSeq & ",'" & Main.codusu & "','" & vCodBar &"','" & vControle & "',"& vQtdDig & ","&vCodProd&",'N' )")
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
		lblResult.Text = "ERRO "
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
	
	Else
		Msgbox("Não tem registro." ,"Infor.")
		IniFinConf(2)
	End If
	
	
End Sub

Sub IniFinConf(vNum As Int)
	'*** N=1  Inicia // N=2  Finaliza
	ProgressDialogShow2("Processando Conferência... Aguarde!!!",False)
	Dim Str As String
	Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
	Str = Str & "<requestBody>"& Chr(13)
	Str = Str & "	<dataSet rootEntity="& Chr(34) &"Recebimento"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
	Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
	
	Str = Str & "		<dataRow>"& Chr(13)
	Str = Str & "			<localFields>"& Chr(13)
	Str = Str & "				<AD_INICONFAPP>" & vNum & "</AD_INICONFAPP>"& Chr(13)
	Str = Str & "			</localFields>"& Chr(13)
	Str = Str & "			<key>"& Chr(13)
	Str = Str & "				<NURECEBIMENTO>"& modConfEntrada.GNuRec	& "</NURECEBIMENTO>"& Chr(13)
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
				Msgbox(Fun.decodeBase64(resp.Get("statusMessage")), "Wms")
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

Sub edtProd_EnterPressed
	' Quando o usuário apertar Enter/Done/etc
	edtLote.RequestFocus
End Sub

Sub edtLote_EnterPressed
	' Quando o usuário apertar Enter/Done/etc
	'edtLote.RequestFocus
	btnContinuar_Click
End Sub

Sub edtLote_Action
	btnContinuar_Click
	' edtOutraCoisa.RequestFocus
End Sub

'Sub edtProd_TextChanged (Old As String, New As String)
'	If New.Length > 0 Then
'		If New.Length < 8 Then
'			Log(New.Length)
'			' código de barra deve ter pelo menos 8 dígitos
'			ToastMessageShow("Leitura inválida, use o leitor!", True)
'			edtProd.Text = ""
'		End If
'	End If
'End Sub
'
'Sub IME_HandleAction As Boolean
'	'Aqui você testa o EditText que disparou
'	If Sender Is EditText Then
'		Dim et As EditText = Sender
'		If et = edtProd Then
'			Dim codigo As String = edtProd.Text.Trim
'			If codigo.Length < 8 Then
'				ToastMessageShow("Leitura inválida, use o leitor!", True)
'				edtProd.Text = ""
'				Return True
'			End If
'			' Se válido, já pula para o próximo campo
'			edtLote.RequestFocus
'			Return True
'		End If
'	End If
'	Return False
'End Sub
