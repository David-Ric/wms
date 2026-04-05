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
	
	Type meuTpSep (NUNOTA(99) As String, DESCR_SITUACAO(99) As String, CLIENTEORI(99) As String, NUSEPARACAO(99) As String, NUTAREFA(99) As String, NumeroUnico(99) As String)
	Dim tbSep As meuTpSep
	Dim GNunota,GNuSep,GNuTare As Int
	Dim GEnd As String
	Dim GNuconf,GSepItem As String
	Dim Status As String
	
	Dim atuaLista As Boolean = False
	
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
	
End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)

End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvSeparacao")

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
		vSql = "Select SEP.NUNOTA, SEP.DES_SITUACAO, par.RAZAOSOCIAL, SEP.NUSEPARACAO, SEP.NUTAREFA, Sep.NumeroUnico "&Chr(13)
		vSql = vSql & "FROM AD_VAPP_SEP_WMS SEP "&Chr(13)
		vSql = vSql & "LEFT JOIN TGFPAR PAR ON PAR.CODPARC = SEP.CodClie "&Chr(13)
		If edt1.Text.ToLowerCase <> "" Then
			vSql = vSql & "WHERE SEP.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
		End If
		
	Else
		Dim codUsuSql As Int = 0
		If IsNumber(Main.codusu) Then codUsuSql = Main.codusu
		If codUsuSql <= 0 Then
			ProgressDialogHide()
			Msgbox("Usuário não identificado. Faça login novamente.", "")
			Return
		End If
		vSql = "Select SEP.NUNOTA, SEP.DES_SITUACAO, par.RAZAOSOCIAL, SEP.NUSEPARACAO, SEP.NUTAREFA, Sep.NumeroUnico "&Chr(13)
		vSql = vSql & "FROM AD_VAPP_SEP_WMS SEP "&Chr(13)
		vSql = vSql & "LEFT JOIN TGFPAR PAR ON PAR.CODPARC = SEP.CodClie "&Chr(13)
		vSql = vSql & "WHERE SEP.NUTAREFA IN (Select NUTAREFA FROM TGWUXT WHERE CODUSUEXEC = "&codUsuSql &" And SITTAREFA = 'A') "&Chr(13)
		If edt1.Text.ToLowerCase <> "" Then
			vSql = vSql & "AND SEP.NUNOTA = "&edt1.Text.ToLowerCase & Chr(13)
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
				
				'listaOriginal.Initialize
				'listaOriginal = rows
				
				If rows.Size = 0 Then
					Msgbox("Não foi vinculado Pedido a este usuário!!!","Aviso")
				Else
					' PreencherCLV(rows)
					
					
					tbSep.Initialize
					Dim maxIndex As Int = Min(rows.Size - 1, tbSep.NUNOTA.Length - 1)
					For i = 0 To maxIndex
						elementData = rows.Get(i)
					
						tbSep.NUNOTA(i)  		= elementData.Get(0)
						tbSep.DESCR_SITUACAO(i) = elementData.Get(1)
						tbSep.CLIENTEORI(i)  	= elementData.Get(2)
						tbSep.NUSEPARACAO(i)	= elementData.Get(3)
						tbSep.NUTAREFA(i)	    = elementData.Get(4)
						tbSep.NumeroUnico(i)    = elementData.Get(5)
					
						clv3.Add(CreateListItem( _
            						"Cliente: " & elementData.Get(2), _ ' Cliente
            						"Status: " & elementData.Get(1), _ ' Situação
            						"Pedido CD: " & elementData.Get(0), _
									"   Pedico Cliente: " & elementData.Get(5), _			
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
	GNunota = tbSep.NUNOTA(Index)
	GNuSep  = tbSep.NUSEPARACAO(Index)
	GNuTare = tbSep.NUTAREFA(Index)
	GSepItem = ""

	Dim Opcao() As String
			
	Opcao = Array As String("Separação","Atualizar Lista","Separação por Itens")
		
	Dim r As List
	r.Initialize
	r.AddAll(Opcao)
			
	Dim x As id
	Dim m As Int
	'Dim responseString As String
	m = x.InputList1(r,"SELECIONE UMA OPÇÃO")
	
	
	'Log(Status.Trim)
	'If m = 0 And Status.Trim = "Enviado para separacao" Then
		'StartActivity(modSepaProduto)
	'End If

	If m = 0 And Status.Trim = "Enviado para separacao" Then
		GSepItem = 0
		StartActivity(modSepaItem)
	End If

	If m = 1 Then
		atualizaLista
	End If

	If m = 2 Then
		GSepItem = 1
		StartActivity(modSepaItem)
	End If
	
End Sub

Sub EnviarCheck
	
	Dim cur As Cursor
	cur = Main.SQL1.ExecQuery("SELECT NUTAREFA, CODPROD, CONTROLE, QTD, SEQUENCIA,PRODUTO,ENDERECO,DESC_ENDERECO,ORDEM FROM tbITT where NUTAREFA = "& GNuTare & " and QTD_SEP=0 ")
	cur.Position = 0
	If cur.RowCount > 0 Then
		Msgbox("Tem produto pendente de separar!!! "&cur.GetString("CODPROD")&" "& cur.GetString("PRODUTO"),"Aviso")
		Return
	End If
	cur.Close
	
	
End Sub
