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
	Dim San As Sankhya
	Dim Fun As funcao
	
	Private lblEndereco As Label

	Private btnContinuar As Button
	Private btnEnviar As Button
	Private btnCancelar As Button

	Private lblProduto As Label
	Private lblLote As Label
	Private lblQtd As Label
	Private edtEndereco As EditText
	Private edtProduto As EditText
	Private pnlCam As Panel
	Private camScan As QRCodeReaderView
	Private btnCamCancelar As Button
	Private rp As RuntimePermissions
	Private scanTarget As String
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("actvSepaProduto")
	
	San.Initialize
	Fun.Initialize
	
	ConfiguraEditTextModerno(edtEndereco)
	ConfiguraEditTextModerno(edtProduto)
	
	InitCamScanner
	
	AtuaCodBarra(modSeparacao.GNunota)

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
		'atualizaLista
		
							
	Else
		jAtua.Release
		ProgressDialogHide()
		Dim statusMessage As String
		statusMessage = root.Get("statusMessage")
		Msgbox("Error: " & statusMessage, "")
	End If
	
	
	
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
		Case "END"
			edtEndereco.Text = v
	End Select
End Sub

Sub edtProduto_LongClick
	RequestCamAndShow("PROD")
End Sub

Sub edtEndereco_LongClick
	RequestCamAndShow("END")
End Sub
