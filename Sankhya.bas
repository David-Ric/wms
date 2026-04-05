B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Class
Version=7.8
@EndOfDesignText@
Sub Class_Globals
	Public vSql As String
	Public vTab As String
	Public LastLoginInfo As String
	Public LastLoginCreds As String
	Dim Str As String
	Dim Vjsessionid As String
	Dim SrvPort As String
	Dim vRot As String
	Dim vObj As Object
	Dim fun As funcao
	Dim StringUtils1 As StringUtils
	Private Const FixedXToken As String = ""
	Private Const FixedClientId As String = ""
	Private Const FixedClientSecret As String = ""
	Private Const GatewayBaseUrl As String = "https://api.sankhya.com.br/gateway/v1"
	Dim CurrBaseHost As String
	Dim CurrAccessPin As String
End Sub

Public Sub ServiceUrl(serviceName As String, outputTypeJson As Boolean) As String
	Dim host As String = GetBaseHost
	Dim url As String = host & "/gateway/v1/mge/service.sbr?serviceName=" & serviceName
	If outputTypeJson Then url = url & "&outputType=json"
	Return url
End Sub

Public Sub ServiceUrlModule(module As String, serviceName As String, outputTypeJson As Boolean) As String
	Dim host As String = GetBaseHost
	Dim url As String = host & "/gateway/v1/" & module & "/service.sbr?serviceName=" & serviceName
	If outputTypeJson Then url = url & "&outputType=json"
	Return url
End Sub

Private Sub LoadAuthConfigIfEmpty
	If Main.SankhyaXToken <> "" And Main.SankhyaClientId <> "" And Main.SankhyaClientSecret <> "" Then Return
	If FixedXToken <> "" And FixedClientId <> "" And FixedClientSecret <> "" Then
		Main.SankhyaXToken = FixedXToken
		Main.SankhyaClientId = FixedClientId
		Main.SankhyaClientSecret = FixedClientSecret
		Return
	End If
	
	Try
		Dim iniFile As String = "conexao.ini"
		If File.Exists(File.DirInternal, iniFile) = False Then
			If File.Exists(File.DirAssets, iniFile) Then
				File.Copy(File.DirAssets, iniFile, File.DirInternal, iniFile)
			Else
				Dim template As String = _
					"APIBASEURL=https://api.sankhya.com.br" & CRLF & _
					"XTOKEN=" & CRLF & _
					"CLIENTID=" & CRLF & _
					"CLIENTSECRET=" & CRLF & _
					"XTOKENHOMO=" & CRLF & _
					"CLIENTIDHOMO=" & CRLF & _
					"CLIENTSECRETHOMO=" & CRLF & _
					"BASE=1" & CRLF & _
					"ACESS_CONFIG=" & CRLF
				File.WriteString(File.DirInternal, iniFile, template)
			End If
		End If
		If File.Exists(File.DirInternal, iniFile) Then
			Dim baseMode As String = "1"
			Dim xProd As String = ""
			Dim idProd As String = ""
			Dim secProd As String = ""
			Dim xHomo As String = ""
			Dim idHomo As String = ""
			Dim secHomo As String = ""
			Dim raw As String = File.ReadString(File.DirInternal, iniFile)
			Dim lines() As String = Regex.Split("[\r\n]+", raw)
			For Each ln As String In lines
				Dim l As String = ln.Trim
				If l.Length = 0 Then Continue
				If l.StartsWith("#") Or l.StartsWith(";") Then Continue
				Dim p As Int = l.IndexOf("=")
				If p <= 0 Then Continue
				Dim k As String = l.SubString2(0, p).Trim.ToUpperCase
				Dim v As String = l.SubString(p + 1).Trim
				v = v.Replace("\:", ":").Replace("\=", "=")
				Select k
					Case "APIBASEURL"
						CurrBaseHost = v
					Case "BASE"
						baseMode = v
					Case "XTOKEN"
						xProd = v
					Case "CLIENTID"
						idProd = v
					Case "CLIENTSECRET"
						secProd = v
					Case "XTOKENHOMO"
						xHomo = v
					Case "CLIENTIDHOMO"
						idHomo = v
					Case "CLIENTSECRETHOMO"
						secHomo = v
					Case "ACESS_CONFIG"
						CurrAccessPin = v
				End Select
			Next
			
			If baseMode.Trim = "2" And xHomo <> "" And idHomo <> "" And secHomo <> "" Then
				Main.SankhyaXToken = xHomo
				Main.SankhyaClientId = idHomo
				Main.SankhyaClientSecret = secHomo
			Else
				Main.SankhyaXToken = xProd
				Main.SankhyaClientId = idProd
				Main.SankhyaClientSecret = secProd
			End If
			
			If (Main.SankhyaXToken = "" Or Main.SankhyaClientId = "" Or Main.SankhyaClientSecret = "") And File.Exists(File.DirAssets, iniFile) Then
				Dim rawAssets As String = File.ReadString(File.DirAssets, iniFile)
				Dim x2 As String = ""
				Dim id2 As String = ""
				Dim sec2 As String = ""
				Dim xH2 As String = ""
				Dim idH2 As String = ""
				Dim secH2 As String = ""
				Dim base2 As String = ""
				Dim mode2 As String = "1"
				Dim pin2 As String = ""
				Dim lines2() As String = Regex.Split("[\r\n]+", rawAssets)
				For Each ln2 As String In lines2
					Dim l2 As String = ln2.Trim
					If l2.Length = 0 Then Continue
					If l2.StartsWith("#") Or l2.StartsWith(";") Then Continue
					Dim p2 As Int = l2.IndexOf("=")
					If p2 <= 0 Then Continue
					Dim k2 As String = l2.SubString2(0, p2).Trim.ToUpperCase
					Dim v2 As String = l2.SubString(p2 + 1).Trim
					v2 = v2.Replace("\:", ":").Replace("\=", "=")
					Select k2
						Case "APIBASEURL"
							base2 = v2
						Case "BASE"
							mode2 = v2
						Case "XTOKEN"
							x2 = v2
						Case "CLIENTID"
							id2 = v2
						Case "CLIENTSECRET"
							sec2 = v2
						Case "XTOKENHOMO"
							xH2 = v2
						Case "CLIENTIDHOMO"
							idH2 = v2
						Case "CLIENTSECRETHOMO"
							secH2 = v2
						Case "ACESS_CONFIG"
							pin2 = v2
					End Select
				Next
				Dim okProd As Boolean = (x2 <> "" And id2 <> "" And sec2 <> "")
				Dim okHomo As Boolean = (xH2 <> "" And idH2 <> "" And secH2 <> "")
				If okProd Or okHomo Then
					File.WriteString(File.DirInternal, iniFile, rawAssets)
					CurrBaseHost = base2
					CurrAccessPin = pin2
					If mode2.Trim = "2" And okHomo Then
						Main.SankhyaXToken = xH2
						Main.SankhyaClientId = idH2
						Main.SankhyaClientSecret = secH2
					Else
						Main.SankhyaXToken = x2
						Main.SankhyaClientId = id2
						Main.SankhyaClientSecret = sec2
					End If
				End If
			End If
		End If
	Catch
	End Try
End Sub

Public Sub EnsureAccessToken As ResumableSub
	LoadAuthConfigIfEmpty
	If Main.SankhyaAccessToken <> "" And DateTime.Now < (Main.SankhyaTokenExpiresAt - 60000) Then
		Dim msLeft As Long = Main.SankhyaTokenExpiresAt - DateTime.Now
		LastLoginInfo = "status=1; token_ok; ms_left=" & msLeft
		LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
		Return True
	End If
	
	If Main.SankhyaXToken.Trim = "" Or Main.SankhyaClientId.Trim = "" Or Main.SankhyaClientSecret.Trim = "" Then
		Main.SankhyaAccessToken = ""
		Main.SankhyaTokenType = ""
		Main.SankhyaTokenExpiresAt = 0
		LastLoginInfo = "status=0; credenciais_vazias"
		LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
		Return False
	End If

	Dim body As String
	body = "client_id=" & UrlEncode(Main.SankhyaClientId) & "&client_secret=" & UrlEncode(Main.SankhyaClientSecret) & "&grant_type=client_credentials"

	Dim j As HttpJob
	j.Initialize("", Me)
	j.PostString(GetBaseHost & "/authenticate", body)
	j.GetRequest.SetContentType("application/x-www-form-urlencoded")
	j.GetRequest.SetHeader("Content-Type", "application/x-www-form-urlencoded")
	j.GetRequest.SetHeader("X-Token", Main.SankhyaXToken)

	Wait For (j) JobDone(j As HttpJob)
	
	Dim rawResp As String = ""
	Try
		rawResp = j.GetString
	Catch
	End Try
	
	Dim resp1Line As String = rawResp.Replace(CRLF, " ").Replace(Chr(10), " ").Replace(Chr(13), " ")
	If resp1Line.Length > 800 Then resp1Line = resp1Line.SubString2(0, 800) & "..."

	If j.Success = False Then
		Main.SankhyaAccessToken = ""
		Main.SankhyaTokenType = ""
		Main.SankhyaTokenExpiresAt = 0
		LastLoginInfo = "status=0; erro_http=" & j.ErrorMessage & "; resp=" & resp1Line
		LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
		j.Release
		Return False
	End If

	Dim root As Map
	Try
		Dim JSON As JSONParser
		JSON.Initialize(rawResp)
		root = JSON.NextObject
	Catch
		Main.SankhyaAccessToken = ""
		Main.SankhyaTokenType = ""
		Main.SankhyaTokenExpiresAt = 0
		LastLoginInfo = "status=0; json_invalido; resp=" & resp1Line
		LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
		j.Release
		Return False
	End Try
	Main.SankhyaAccessToken = root.Get("access_token")
	If Main.SankhyaAccessToken = "" Then
		Main.SankhyaTokenType = ""
		Main.SankhyaTokenExpiresAt = 0
		LastLoginInfo = "status=0; sem_access_token; resp=" & resp1Line
		LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
		j.Release
		Return False
	End If
	Main.SankhyaTokenType = root.GetDefault("token_type", "Bearer")
	Dim expiresIn As Long = 900
	Try
		Dim ex As Object = root.Get("expires_in")
		If ex <> Null Then
			Dim s As String = ex
			Dim s2 As String = Regex.Replace("[^\d]", s, "")
			If s2 <> "" Then expiresIn = s2
		End If
	Catch
	End Try
	Main.SankhyaTokenExpiresAt = DateTime.Now + (expiresIn * 1000)
	LastLoginInfo = "status=1; token_ok; token_type=" & Main.SankhyaTokenType & "; expires_in=" & expiresIn
	LastLoginCreds = "client_id=***; client_secret=***; x_token=***"
	j.Release
	Return True
End Sub

Private Sub UrlEncode(v As String) As String
	If v = Null Then Return ""
	Try
		Return StringUtils1.EncodeUrl(v, "UTF8")
	Catch
		Return v
	End Try
End Sub

Public Sub ApplyAuthHeaders(job As HttpJob)
	job.GetRequest.SetHeader("Authorization", Main.SankhyaTokenType & " " & Main.SankhyaAccessToken)
	job.GetRequest.SetHeader("X-Token", Main.SankhyaXToken)
End Sub

Public Sub LoginXMLRS As ResumableSub
	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	If ok Then
		LastLoginInfo = "status=1; token_ok"
	Else
		LastLoginInfo = "status=0; token_erro"
	End If
	Return LastLoginInfo
End Sub

Private Sub NormalizeBaseHost(v As String) As String
	If v = Null Then Return "https://api.sankhya.com.br"
	Dim s As String = v.Trim
	If s.EndsWith("/") Then s = s.SubString2(0, s.Length - 1)
	Return s
End Sub

Public Sub GetConfigAccessPin As String
	LoadAuthConfigIfEmpty
	If CurrAccessPin = "" Then
		Return ""
	End If
	Return CurrAccessPin
End Sub

Private Sub GetBaseHost As String
	Dim b As String = CurrBaseHost
	If b = "" Then b = "https://api.sankhya.com.br"
	Return NormalizeBaseHost(b)
End Sub

Public Sub LoginXMLRSUser(nome As String, interno As String) As ResumableSub
	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	If ok Then
		LastLoginInfo = "status=1; usuario=" & nome & "; token_ok"
	Else
		LastLoginInfo = "status=0; usuario=" & nome & "; token_erro"
	End If
	LastLoginCreds = "usuario=" & nome & "; senha=***"
	Return LastLoginInfo
End Sub

Public Sub Initialize()
	fun.Initialize
End Sub

Public Sub Login(Objeto As String, Rotina As String)
	vRot = Rotina
	vObj = Objeto

	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	If ok = False Then
		ToastMessageShow("Erro autenticação Sankhya", True)
		ProgressDialogHide()
		Return
	End If

	CallSub(vObj, vRot)
	ProgressDialogHide()
End Sub

Public Sub Logout
	Main.SankhyaAccessToken = ""
	Main.SankhyaTokenType = ""
	Main.SankhyaTokenExpiresAt = 0
End Sub

Public Sub LoginXML()
	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	If ok Then
		LastLoginInfo = "status=1; token_ok"
	Else
		LastLoginInfo = "status=0; token_erro"
	End If
End Sub

Public Sub getSessionActv(nome As String, interno As String, actv As String)
	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	ProgressDialogHide()
	If ok = False Then
		ToastMessageShow("Erro autenticação Sankhya", True)
		Return
	End If
	If actv.Length() > 0 Then
		StartActivity(actv)
	End If
End Sub

Public Sub getSessionCall(nome As String, interno As String, Obj As String, Rot As String)
	Wait For (EnsureAccessToken) Complete (ok As Boolean)
	ProgressDialogHide()
	If ok = False Then
		ToastMessageShow("Erro autenticação Sankhya", True)
		Return
	End If
	CallSub(Obj, Rot)
	

End Sub
