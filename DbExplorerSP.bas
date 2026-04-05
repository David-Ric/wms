B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Class
Version=7.8
@EndOfDesignText@
Sub Class_Globals
	Public vSql As String
	Public vTab As String
	Dim job As HttpJob
	Dim Str As String
'	Dim vCodVend As String
	Dim Vjsessionid As String
	Dim SrvPort As String
	
End Sub

'Inicializa o objeto. Você pode adicionasr parâmetros a este método, se necessário.
Public Sub Initialize
	
End Sub

Public Sub Login()
	atualizarOps
	
End Sub

Sub JobDone(job2 As HttpJob)
	' Log("JobName = " & Job2.JobName & ", Success = " & Job2.Success)
	If job2.Success = True Then
		' Log(job2.GetString)
		Select job2.JobName

			Case "jobLogin"

				Dim JSON As JSONParser
				JSON.Initialize(job2.GetString)
				
				Dim root As Map = JSON.NextObject
				Dim status As String
				status = root.Get("status")
				If status = 1 Then
					Dim responseBody As Map = root.Get("responseBody")
					Dim jsessionid As Map = responseBody.Get("jsessionid")
					For i = 0 To jsessionid.Size -1
						Vjsessionid = jsessionid.GetValueAt(i)
						atualizarOps
						
					Next
				Else
					Dim statusMessage As String
					statusMessage = root.Get("statusMessage")
					Log(statusMessage)
				End If
		
		
			Case "tbOps" ' Atualizar a tabela de Clientes.
				
				Dim JSON As JSONParser
				JSON.Initialize(job2.GetString)
				
				Dim root As Map
				root = JSON.NextObject
				Dim status As String
				status = root.Get("status")
				If status = 1 Then
					Dim responseBody As Map = root.Get("responseBody")
					Dim rows As List = responseBody.Get("rows")
					'Main.lvDados = responseBody.Get("rows")
					Dim elementData As List
					
					
					For i = 0 To rows.Size -1
						elementData = rows.Get(i)
						Log(elementData.Get(0)) ' CODPROD
						Log(elementData.Get(1)) ' DESCRI
						
						
						
						
						
					Next
					ProgressDialogHide()
					' chama Sub Atualizar Produtos
					ProgressDialogShow2("Atualizando Produtos. Aguarde!!!",False)
					' atualizarProdutos
					
				Else
					Dim statusMessage As String
					statusMessage = root.Get("statusMessage")
					ProgressDialogHide()
				End If
		
		
		
		End Select
	Else
		ProgressDialogHide()
		Log("Error: " & job2.ErrorMessage)
		ToastMessageShow("Error: " & job2.ErrorMessage, True)
	End If
	
End Sub

Public Sub Logout

	Vjsessionid = ""
	
End Sub



Public Sub atualizarOps
	
	vTab = "tbOps"
	vSql = " Select SEQ.IDIPROC "
	vSql = vSql & " , PA.CODPRODPA "
	vSql = vSql & " , PRO.DESCRPROD As PRODUTO "
	vSql = vSql & " , PA.QTDPRODUZIR As QTD_APRODUZ "
	vSql = vSql & " , PA.NROLOTE "
	vSql = vSql & " , ISNULL((Select SUM(QTDAPONTADA) from TPRAPA   "
	vSql = vSql & " WHERE NUAPO  IN (Select NUAPO from TPRAPO  "
	vSql = vSql & " 						WHERE IDIATV  IN (Select IDIATV from TPRIATV WHERE IDIPROC  = SEQ.IDIPROC))),0) As QTD_PRODUZ "
	vSql = vSql & " , (Case when CONCLUIDO ='N' THEN 'Não' else 'Sim' END)  AS CONCLUIDA  "
	vSql = vSql & " from AD_SEQPRO SEQ "
	vSql = vSql & " join TPRIPA PA ON PA.IDIPROC = SEQ.IDIPROC "
	vSql = vSql & " join TGFPRO pro on pro.CODPROD = PA.CODPRODPA  "
	vSql = vSql & " where SEQ.DATA >='2022-07-07'  "
						
	Str = "{" & Chr(13)
	Str = Str & Chr(34) & "serviceName" & Chr(34) &":"& Chr(34) &"DbExplorerSP.executeQuery"& Chr(34)& ","& Chr(13)
	Str = Str & "	"&Chr(34) & "requestBody" & Chr(34) &": {"& Chr(13)
	Str = Str & "			"&Chr(34) & "sql" & Chr(34) &": " & Chr(34) & vSql & Chr(34)& Chr(13)
	Str = Str & "		}"& Chr(13)
	Str = Str & "}"& Chr(13)
							 
	job.Initialize(vTab, Me)
	job.PostString(Main.gSankhya.ServiceUrl("DbExplorerSP.executeQuery", False), Str)
	job.GetRequest.SetContentType("application/json")
	job.GetRequest.SetHeader("Content-Type", "application/json")
	Main.gSankhya.ApplyAuthHeaders(job)
	
End Sub




