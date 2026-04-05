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
	Type meuTypeConf (CODEMP(999) As String, NUNOTA(999) As String, CODPROD(999) As String, DESCR(999) As String, CONTROLE(999) As String, DEST(999) As String, NUCONFERENCIA(999) As String, QTDDEST(999) As Int, STATCONF(999) As String)
	Dim tbConf As meuTypeConf

End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	
	Dim clv3 As CustomListView
	Dim San As Sankhya
	
	Dim clv3 As CustomListView
	Private hsv As HorizontalScrollView
	Private edt1 As EditText
	Private spn1 As Spinner
	Dim lbl,lbl2,lbl3 As Label
	'Dim bmp1, bmp2 As Bitmap

	Dim listaOriginal As List
	Private Painel1 As Panel
	Private btnCanc As Button
	Private btnSalvar As Button
	Private lblCodProduto As Label
	Private lblProduto As Label
	Private edtQtd As EditText
	Private edtProd As EditText
	Private edtLote As EditText
	Private btn1 As Button
	
'	Dim vQtd As Int
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvexpeitem")
	
	San.Initialize
	' Define o tamanho do painel interno do HorizontalScrollView
	hsv.Panel.Width = 100%x
	hsv.Panel.Height = 100%y ' Muito importante definir isso!
	
	clv3.Initialize(Me, "clv3")
	hsv.Panel.AddView(clv3.AsView, 0, 0%y, 100%x, 90%y)

	spn1.Add("Pesquisar")
	
	ConfiguraEditTextModerno(edtProd)
	ConfiguraEditTextModerno(edtQtd)
	ConfiguraEditTextModerno(edtLote)
	
	btn1.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	btnCanc.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	btnSalvar.Color = Colors.RGB(42, 83, 161) ' Cor teal padrão da Sankhya
	
	
	atualizaExpedi
End Sub

Sub atualizaExpedi
	
	ProgressDialogShow2("Carregando dados, aguarde!!!",False)
	Dim Str,vSql As String
	
	vSql = "Select CODEMP, NUNOTA, CODPROD, DESCRPROD, CONTROLE, DEST, NUCONFERENCIA,QTDDEST,STATCONF "&Chr(13)
	vSql = vSql & "FROM AD_EXPEDIWMS "&Chr(13)
	vSql = vSql & "WHERE DESCR_SITUACAO <> 'Concluido'  "&Chr(13)
	vSql = vSql & "And NUNOTA = "&modConferencia.GNunota &Chr(13)
	vSql = vSql & "GROUP BY CODEMP, NUNOTA, CODPROD, DESCRPROD, CONTROLE, DEST, NUCONFERENCIA,QTDDEST,STATCONF"&Chr(13)
	vSql = vSql & "order by STATCONF desc,CODPROD "&Chr(13)
	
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
	
	Dim jAExp As HttpJob
	jAExp.Initialize("" , Me)
	jAExp.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", True), Str)
	jAExp.GetRequest.SetContentType("application/json;charset=ISO-8859-1")
	jAExp.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(jAExp)
	
	Wait For (jAExp) JobDone(jAExp As HttpJob)
	
	If jAExp.Success Then
		Try
	
			Dim JSON As JSONParser
			JSON.Initialize(jAExp.GetString2("ISO-8859-1"))
					
			Dim root As Map
			root = JSON.NextObject
			Dim status As String
			status = root.Get("status")
			If status = 1 Then
				Dim responseBody As Map = root.Get("responseBody")
				Dim rows As List = responseBody.Get("rows")
				Dim elementData As List
				
				listaOriginal.Initialize
				listaOriginal = rows
				PreencherCLV(rows)
				
				'clv3.Clear
				tbConf.Initialize
				For i = 0 To rows.Size -1
					elementData = rows.Get(i)
					
					tbConf.CODEMP(i)  		= elementData.Get(0)
					tbConf.NUNOTA(i)  		= elementData.Get(1)
					tbConf.CODPROD(i)  		= elementData.Get(2)
					tbConf.DESCR(i) 		= elementData.Get(3)
					tbConf.CONTROLE(i)  	= elementData.Get(4)
					tbConf.DEST(i)  		= elementData.Get(5)
					tbConf.NUCONFERENCIA(i) = elementData.Get(6)
					tbConf.QTDDEST(i) 		= elementData.Get(7)
					tbConf.STATCONF(i) 		= elementData.Get(8)
					
				Next
				'atualizaWcp
				ProgressDialogHide()
				jAExp.Release
			Else
				ProgressDialogHide()
				jAExp.Release
				Dim statusMessage As String
				statusMessage = root.Get("statusMessage")
				Msgbox("Error: " & statusMessage, "")
				
			End If
		
		Catch
			ProgressDialogHide()
			jAExp.Release
			Log(LastException)
			Msgbox("Erro ao interpretar resposta!", "")
		End Try
	Else
		ProgressDialogHide()
		jAExp.Release
		Msgbox("Erro na conexão: " & jAExp.ErrorMessage, "")
	End If
	jAExp.Release
	
End Sub

Sub PreencherCLV(dados As List)
	' CODEMP, NUNOTA, CODPROD, DESCRPROD, CONTROLE, DEST, NUCONFERENCIA
	' "N. Pedido: " & elemento.Get(1) & " - Std.: " & elemento.Get(8), _
	clv3.Clear
	For Each elemento As List In dados
		clv3.Add(CreateListItem( _
            elemento.Get(2)&" - "&elemento.Get(3), _ ' Produto
            elemento.Get(5), _ ' Destino
            elemento.Get(8), _
            clv3.AsView.Width, 80dip), _
            80dip, elemento.Get(0))
			
	Next
End Sub

Sub CreateListItem(Text As String,Text1 As String,Text2 As String, Width As Int, Height As Int) As Panel
	
	Dim p As Panel
	p.Initialize("")
	p.Color = Colors.White
	
	lbl.Initialize("")
	lbl2.Initialize("")
	lbl3.Initialize("")
	
	lbl.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl.Text = Text
	lbl.TextSize = 14
	lbl.TextColor = Colors.Black
	

	lbl2.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl2.Text = Text1
	lbl2.TextSize = 12
	lbl2.TextColor = Colors.Black
	
	If Text1 = "Aguardando conferencia" Then
		lbl2.TextColor = Colors.Blue
	End If
	If Text1 = "Conferencia validada" Then
		lbl2.TextColor = Colors.Green
	End If
	
	
	lbl3.Gravity = Bit.Or(Gravity.CENTER_VERTICAL, Gravity.LEFT)
	lbl3.Text = Text2
	lbl3.TextSize = 12
	lbl3.TextColor = Colors.Black
	
	If Text2 = "Falta Conferir" Then
		lbl3.TextColor = Colors.Red
	End If
	If Text2 = "Conferido OK" Then
		lbl3.TextColor = Colors.Green
	End If
	
	
	p.AddView(lbl, 10dip, -20dip, 300dip, Height - 4dip) 'view #1
	p.AddView(lbl2, 10dip, 10dip, 300dip, Height - 4dip) 'view #1
	p.AddView(lbl3, 10dip, 30dip, 600dip, Height - 4dip) 'view #1

	Return p
End Sub

Sub clv3_ItemClick(Index As Int, Value As Object)
	lblCodProduto.Text = tbConf.CODPROD(Index)
	lblProduto.Text = tbConf.DESCR(Index)
	
	
	Dim Opcao() As String
			
	Opcao = Array As String("Informar Conferência")
	
	Dim r As List
	r.Initialize
	r.AddAll(Opcao)
			
	Dim x As id
	Dim m As Int
	'Dim responseString As String
	m = x.InputList1(r,"SELECIONE UMA OPÇÃO")
			
		
	If m = 0 Then
		StartActivity(modConfProduto)
	End If
'		
'	If m = 1 Then
'		'Msgbox("Ok! opção! "&NuConf,"")
'		'StartActivity(modConfItem)
'		'atualizaAponta
'		'Sankhya.Login("modGeral","atualizaAponta")
'		'Sankhya.getSessionCall(Main.vNOMEUSU,Main.vINTERNO,"modGeral","atualizaAponta")
'	End If
'		
'	If m = 2 Then
'		Msgbox("Ok! opção! "&Value,"")
'	End If
'		
'	If m = 3 Then
'		'atualizarAtv
'		'Sankhya.Login("modGeral","atualizarAtv")
'		'Sankhya.getSessionCall(Main.vNOMEUSU,Main.vINTERNO,"modGeral","atualizarAtv")
'	End If
	
End Sub

Sub Activity_Resume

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

Sub Activity_Pause (UserClosed As Boolean)

End Sub

Sub btn1_Click
	Dim termo As String = edt1.Text.ToLowerCase
	Dim listaFiltrada As List
	listaFiltrada.Initialize

	For Each item As List In listaOriginal
		Dim produto As String = item.Get(3)
		Dim codigo As String = item.Get(2)
		
		If produto.ToLowerCase.Contains(termo) Or _
           codigo.ToLowerCase.Contains(termo) Then
			listaFiltrada.Add(item)
		End If
	Next

	PreencherCLV(listaFiltrada)
End Sub

Sub btnCanc_Click
	Painel1.Visible = False
	btn1.Visible = True
End Sub

Sub btnSalvar_Click
	Painel1.Visible = False
	btn1.Visible = True
	'Dim vQtdDig As Int = edtQtd.Text
	'If vQtdDig	< edtQtd Then
'		Msgbox("Valor nao bate","")
	'End If
End Sub


