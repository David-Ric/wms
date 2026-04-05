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
	
	Private hsv As HorizontalScrollView
	Dim clv3 As CustomListView
	Private spn1 As Spinner
	Private btn1 As Button
	Dim lbl,lbl2,lbl3,lbl4 As Label
	Private edt1 As EditText
	
	Private pnlInv  As Panel
	Private lblInfo As Label
	Private edtEnd  As EditText
	Private edtPro  As EditText
	Private edtQtd As EditText
	
	Private btnOk As Button
	
	Dim vCODPROD,vQTDORIG,vCODUSUEXEC,vNUTAR,vSEQ As Int
	Dim vSITUACAO,vDHFINALEXEC As String
	
	
End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)

End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	'Activity.LoadLayout("actvInventarioProd")
	Activity.LoadLayout("actvInventario")

	San.Initialize
	Fun.Initialize

	' Define o tamanho do painel interno do HorizontalScrollView
	hsv.Panel.Width = 100%x
	hsv.Panel.Height = 100%y ' Muito importante definir isso!
	
	clv3.Initialize(Me, "clv3")
	hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%y)

	spn1.Add("Pesquisar")
	
	
	btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	
	atualizaLista
	
	
End Sub

Sub atualizaLista
	
	clv3.Clear
	ProgressDialogShow2("Carregando dados, aguarde!!!",False)
	Dim Str,vSql As String
	
	If Main.codusu = 3  Then
		vSql = "SELECT * FROM AD_VAPP_INV_WMS "&Chr(13)
	Else
		vSql = "SELECT * FROM AD_VAPP_INV_WMS  "&Chr(13)
		vSql = vSql & "WHERE CODUSU = "&Main.codusu &Chr(13)
		
		'If edt1.Text.ToLowerCase <> "" Then
			'vSql = vSql & "AND SEP.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		'End If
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
					clv3.Clear
					For i = 0 To rows.Size -1
						elementData = rows.Get(i)
						 'Log(elementData.Get(0)&"-"&elementData.Get(1))
						
						Main.SQL1.BeginTransaction
						Try
							Main.SQL1.ExecNonQuery("insert into tbINV VALUES('" & elementData.Get(0) & "','" _
																				& elementData.Get(1) & "','" _
																				& elementData.Get(2) & "','" _
																				& elementData.Get(3) & "','" _
																				& elementData.Get(4) & "','" _
																				& elementData.Get(5) & "','" _
																				& elementData.Get(6) & "','" _
																				& elementData.Get(7) & "','" _
																				& elementData.Get(8) & "','" _
																				& elementData.Get(9) & "','" _
																				& elementData.Get(10) & "','" _
																				& elementData.Get(11) & "','" _
																				& elementData.Get(12) & "','" _
																				& elementData.Get(13) & "','" _
																				& elementData.Get(14) & "','" _ ' Produto
																				& elementData.Get(15) &"' )") ' Endereco
							Main.SQL1.TransactionSuccessful
							
							Dim m As Map
							m.Initialize					
							m.Put("NUTAR", elementData.Get(0))
							m.Put("SEQ", elementData.Get(1))
							
							clv3.Add(CreateListItem( _
            						"End.: " & elementData.Get(15), _ ' Endereço
            						"" & elementData.Get(4)&"-"& elementData.Get(14), _ ' Produto
            						"Nu. Tarefa: " & elementData.Get(0), _ ' Sequenc
									"   Sequência: " & elementData.Get(1), _	
            						clv3.AsView.Width, 80dip), _
            						80dip, m)					
							
							
						Catch
							Log(LastException.Message)
							Msgbox("Error: " & LastException.Message, "")
						End Try
						Main.SQL1.EndTransaction
					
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
	lbl.TextSize = 14
	lbl.TextColor = Colors.Blue
	

	lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl2.Text = Text1
	lbl2.TextSize = 12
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
	p.AddView(lbl2, 10dip, 00dip, 600dip, Height - 4dip) 'view #1
	p.AddView(lbl3, 10dip, 25dip, 600dip, Height - 4dip) 'view #1
	p.AddView(lbl4, 150dip, 25dip, 600dip, Height - 4dip) 'view #1

	Return p
End Sub


Sub clv3_ItemClick(Index As Int, Value As Object)
	'vNUTAR =  Value
	
	Dim m As Map 
	m = Value 

	vNUTAR  = m.Get("NUTAR")
	vSEQ = m.Get("SEQ")
	
	
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT * FROM tbINV WHERE NUTAR = "& vNUTAR &" and SEQ="&vSEQ )
	cur.Position = 0
	If cur.RowCount > 0 Then
		DateTime.DateFormat = "dd/MM/yyyy hh:mm:ss"
		vDHFINALEXEC = DateTime.Date(DateTime.Now)
		' Log(cur.GetString("CODPROD"))
		vCODPROD = cur.GetString("CODPROD")
		' Log(cur.GetString("SEQ"))
		vSEQ = cur.GetString("SEQ")
		vSITUACAO = "F"
		vCODUSUEXEC = Main.codusu
		
		
		'Log(vDHFINALEXEC)
		'Log(cur.GetString("CODPROD"))
		'Log(cur.GetString("CODEND"))
		'Log(cur.GetString("DESCREND"))
		'Log(cur.GetString("ESTOQUE"))
		
	End If
	
	
	Dim bmp As Bitmap
	bmp.InitializeSample(File.DirAssets, "logo.png",48,48)
	Dim Id As InputDialog
	Id.InputType = Id.INPUT_TYPE_NUMBERS
	Id.Input = ""
	Id.Hint  = "Digite a Quanditadade"
	Id.PasswordMode =  False
	Id.HintColor = Colors.ARGB(196, 255, 140, 0)
	ret = DialogResponse.CANCEL
	ret = Id.Show("Digite a Quantidade.", "Informar Qtd. Inventário", "Ok", "", "", bmp)
	
	If Id.Input="" Then
		Msgbox("Qtd. invalida!!!","")
		Return
	End If
	
	If Id.Input>0 Then
		vQTDORIG = Id.Input
		Log(Id.Input)
		enviDados
	End If

	
End Sub
	
Sub enviDados
	
	ProgressDialogShow2("Enviando Dados... Aguarde!!!",False)
	
	Dim Str As String
	Str = "<serviceRequest serviceName="& Chr(34) &"CRUDServiceProvider.saveRecord"& Chr(34) &">"& Chr(13)
	Str = Str & "<requestBody>"& Chr(13)
	Str = Str & "	<dataSet rootEntity="& Chr(34) &"ItemTarefa"& Chr(34) &" includePresentationFields="& Chr(34) &"S"& Chr(34) & " datasetid="& Chr(34) &"1659004302409_2"& Chr(34) &">"& Chr(34) & Chr(13)
	Str = Str & "		<entity path="& Chr(34) & Chr(34) &"><fieldset list="& Chr(34) &"*"& Chr(34) &"/></entity>"& Chr(13)
	Str = Str & "		<entity path="& Chr(34) &"Produto"& Chr(34) &"><field name="& Chr(34) &"DESCRPROD"& Chr(34) &"/></entity>"& Chr(13)

	Str = Str & "		<dataRow>"& Chr(13)
	Str = Str & "			<localFields>"& Chr(13)
	Str = Str & "				<CODUSUEXEC>"& Main.codusu &"</CODUSUEXEC>"& Chr(13)
	Str = Str & "				<DHINICIALEXEC>"& vDHFINALEXEC &"</DHINICIALEXEC>"& Chr(13)
	Str = Str & "				<DHFINALEXEC>"& vDHFINALEXEC &"</DHFINALEXEC>"& Chr(13)
	Str = Str & "				<CODPROD>"& vCODPROD &"</CODPROD>"& Chr(13)
	Str = Str & "				<QTDORIG>"& vQTDORIG &"</QTDORIG>"& Chr(13)
	Str = Str & "				<SITUACAO>"& vSITUACAO &"</SITUACAO>"& Chr(13)
	Str = Str & "			</localFields>"& Chr(13)
	Str = Str & "			<key>"& Chr(13)
	Str = Str & "				<NUTAREFA>" & vNUTAR & "</NUTAREFA>"& Chr(13)
	Str = Str & "				<SEQUENCIA>"& vSEQ 	 & "</SEQUENCIA>"& Chr(13)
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
				Msgbox("Dados enviado sucesso!!!", "")
				atualizaLista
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
