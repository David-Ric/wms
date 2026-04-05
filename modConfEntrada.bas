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
	Type meuTpConfEnt (NURECEBIMENTO(99) As String, NUCONFERENCIA(99) As String, NUNOTA(99) As String, DTRECEBIMENTO(99) As String, CODENDDOCA(99) As String, DESCREND(99) As String, SITUACAO(99) As String, STATUSCONF(99) As String, DESCR_SITUACAO(99) As String, CODUSU(99) As String)
	Dim tbSep As meuTpConfEnt
	Dim GNunota,GNuRec,GNuConf As Int
	Dim GEnd,Status As String

End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	Dim San As Sankhya
	Dim Fun As funcao
	
	Dim clv3 As CustomListView
	Private hsv As HorizontalScrollView
	Private spn1 As Spinner
	Private btn1 As Button
	Private edt1 As EditText
	Dim listaOriginal As List
	Dim lbl,lbl2,lbl3,lbl4 As Label

End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)

End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvConfEntrada")
	
	San.Initialize
	Fun.Initialize
	
	' Define o tamanho do painel interno do HorizontalScrollView
	hsv.Panel.Width = 100%x
	hsv.Panel.Height = 100%y ' Muito importante definir isso!
	
	clv3.Initialize(Me, "clv3")
	hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%y)

	spn1.Add("Pesquisar")
	
	
	btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	
	atualizaExpedi
	
End Sub

Sub atualizaExpedi
	clv3.Clear
	ProgressDialogShow2("Carregando dados, aguarde!!!",False)
	Dim Str,vSql As String
	
	If Main.codusu = 3  Then
		vSql = "Select NURECEBIMENTO, isnull(NUCONFERENCIA,0) NUCONFERENCIA, REC.NUNOTA, DTRECEBIMENTO, CODENDDOCA, EN1.DESCREND, SITUACAO, STATUSCONF, SIT.DESCR_SITUACAO, REC.CODUSU"&Chr(13)
		vSql = vSql & "from TGWREC REC"&Chr(13)
		vSql = vSql & "left join TGWEND EN1 ON EN1.CODEND = REC.CODENDDOCA"&Chr(13)
		vSql = vSql & "left join VGWRECSITUACAO SIT ON SIT.NUNOTA = REC.NUNOTA"&Chr(13)
		vSql = vSql & "where SITUACAO <= 4"&Chr(13)
		If edt1.Text.ToLowerCase <> "" Then
			vSql = vSql & "AND REC.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		End If
	Else
		vSql = "Select NURECEBIMENTO, isnull(NUCONFERENCIA,0) NUCONFERENCIA, REC.NUNOTA, DTRECEBIMENTO, CODENDDOCA, EN1.DESCREND, SITUACAO, STATUSCONF, SIT.DESCR_SITUACAO, REC.CODUSU"&Chr(13)
		vSql = vSql & "from TGWREC REC"&Chr(13)
		vSql = vSql & "left join TGWEND EN1 ON EN1.CODEND = REC.CODENDDOCA"&Chr(13)
		vSql = vSql & "left join VGWRECSITUACAO SIT ON SIT.NUNOTA = REC.NUNOTA"&Chr(13)
		vSql = vSql & "where SITUACAO <= 4"&Chr(13)
		vSql = vSql & " and  REC.CODUSU = "&Main.codusu & Chr(13)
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
					
					'Select NURECEBIMENTO, NUCONFERENCIA, REC.NUNOTA, DTRECEBIMENTO, CODENDDOCA, EN1.DESCREND, SITUACAO, STATUSCONF, SIT.DESCR_SITUACAO, REC.CODUSU
					tbSep.Initialize
					Dim maxIndex As Int = Min(rows.Size - 1, tbSep.NUNOTA.Length - 1)
					For i = 0 To maxIndex
						elementData = rows.Get(i)
					
						tbSep.NURECEBIMENTO(i)	= elementData.Get(0)
						tbSep.NUCONFERENCIA(i)	= elementData.Get(1)
						tbSep.NUNOTA(i)  		= elementData.Get(2)
						tbSep.DTRECEBIMENTO(i)  = elementData.Get(3)
						tbSep.CODENDDOCA(i)  	= elementData.Get(4)
						tbSep.DESCREND(i)    	= elementData.Get(5)
						tbSep.SITUACAO(i)     	= elementData.Get(6)
						tbSep.STATUSCONF(i)		= elementData.Get(7)
						tbSep.DESCR_SITUACAO(i)	= elementData.Get(8)
						tbSep.CODUSU(i)			= elementData.Get(9)
					
						clv3.Add(CreateListItem( _
            						"N. Recebimento: " & elementData.Get(0), _ ' Nu. Recebimento
            						"Status: " & elementData.Get(8), _ ' DESCR_SITUACAO
            						"Nu. Único: " & elementData.Get(2), _
									"Endereço: " & elementData.Get(5), _			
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
	lbl.TextSize = 16
	lbl.TextColor = Colors.Black
	

	lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl2.Text = Text1
	lbl2.TextSize = 16
	lbl2.TextColor = Colors.Black
	If Text1 = "Aguardando conferencia" Then
		lbl2.TextColor = Colors.Blue
	End If
	If Text1 = "Status: Em processo de conferência" Then
		lbl2.TextColor = Colors.Blue
	End If
	If Text1 = "Conferencia com divergencia" Then
		lbl2.TextColor = Colors.Blue
	End If
	
	
	lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl3.Text = Text2
	lbl3.TextSize = 16
	lbl3.TextColor = Colors.Black
	
	lbl4.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl4.Text = Text3
	lbl4.TextSize = 16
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
	GEnd 	= tbSep.DESCREND(Index)
	GNunota = tbSep.NUNOTA(Index)
	GNuConf = tbSep.NUCONFERENCIA(Index)
	GNuRec  = tbSep.NURECEBIMENTO(Index)
'	GQtdVol = tbSep.QTDVOL(Index)
	 
	
	'If Status.Trim = "Conferencia validada" Then
		
	Dim Opcao() As String
			
	Opcao = Array As String("Iniciar Conferência","Conferência","Atualizar Lista")
		
	Dim r As List
	r.Initialize
	r.AddAll(Opcao)
			
	Dim x As id
	Dim m As Int
	'Dim responseString As String
	m = x.InputList1(r,"SELECIONE UMA OPÇÃO")
			
		
	If m = 0 And Status.Trim = "Aguardando conferência" Then
		'StartActivity(modConfProduto)
		IniFinConf(1)
	End If
		
	If m = 1 And (Status.Trim = "Em processo de conferência" Or Status.Trim ="Conferencia com divergencia") Then
		StartActivity(modConfEntrProduto)
	End If
			
	If m = 2 Then
		atualizaExpedi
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
	Str = Str & "				<NURECEBIMENTO>"& GNuRec	& "</NURECEBIMENTO>"& Chr(13)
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
