B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Service
Version=7.8
@EndOfDesignText@
#Region  Service Attributes 
	#StartAtBoot: False
	#ExcludeFromLibrary: True
#End Region

Sub Process_Globals
	'These global variables will be declared once when the application starts.
	'These variables can be accessed from all modules.

End Sub

Sub Service_Create
	'This is the program entry point.
	'This is a good place to load resources that are not specific to a single activity.
	Main.SQL1.Initialize(File.DirInternal, "dbWmsV24.db", True)
	If Main.gSankhya.IsInitialized = False Then Main.gSankhya.Initialize
End Sub

Sub Service_Start (StartingIntent As Intent)
	'------------------------------------------------------------------------
	'------------ Tabela de Configuração conexão com o servidor FTP.
	'------------------------------------------------------------------------
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConexao'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbConexao (Servidor Text, Usuario TEXT, Senha TEXT, tpSetor TEXT)")
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("INSERT INTO tbConexao VALUES('grupoalyne.nuvemdatacom.com.br:8274/mge','separar','a0ctv$me9','0')")
			Main.SQL1.TransactionSuccessful
		Catch
			Log(LastException.Message)
		End Try
		Main.SQL1.EndTransaction
	End If
	
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='conexao_token'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE conexao_token (XToken Text, ClientId TEXT, ClientSecret TEXT)")
		Main.SQL1.BeginTransaction
		Try
			Main.SQL1.ExecNonQuery("INSERT INTO conexao_token VALUES('','', '')")
			Main.SQL1.TransactionSuccessful
		Catch
			Log(LastException.Message)
		End Try
		Main.SQL1.EndTransaction
	End If
	
	Main.SQL1.BeginTransaction
	Try
		Dim cntNew As Int = Main.SQL1.ExecQuerySingleResult("SELECT COUNT(*) FROM conexao_token")
		If cntNew = 0 Then Main.SQL1.ExecNonQuery("INSERT INTO conexao_token VALUES('','', '')")
		
		Dim cNew As Cursor = Main.SQL1.ExecQuery("SELECT * FROM conexao_token")
		cNew.Position = 0
		Dim newX As String = cNew.GetString("XToken")
		Dim newId As String = cNew.GetString("ClientId")
		Dim newSec As String = cNew.GetString("ClientSecret")
		cNew.Close
		
		If newX.Trim = "" And newId.Trim = "" And newSec.Trim = "" Then
			Dim cOld As Cursor = Main.SQL1.ExecQuery("SELECT * FROM tbConexao")
			cOld.Position = 0
			Dim oldSrv As String = cOld.GetString("Servidor")
			Dim oldUsu As String = cOld.GetString("Usuario")
			Dim oldPwd As String = cOld.GetString("Senha")
			cOld.Close
			
			If oldSrv.Trim <> "" Or oldUsu.Trim <> "" Or oldPwd.Trim <> "" Then
				Main.SQL1.ExecNonQuery2("UPDATE conexao_token SET XToken=?, ClientId=?, ClientSecret=?", Array As Object(oldSrv, oldUsu, oldPwd))
			End If
		End If
		
		Main.SQL1.TransactionSuccessful
	Catch
		Log(LastException.Message)
	End Try
	Main.SQL1.EndTransaction

	'------------------------------------------------------------------------
	'------------ Tabela de USUARIO E SENHA importado sankhya.
	'------------------------------------------------------------------------
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbUsuario'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbUsuario (CODFUNC Text, NOMEUSU TEXT, INTERNO TEXT, CODUSU TEXT)")
	End If
	
	'------------------------------------------------------------------------
	'------------ Tabela de CODIGO BARRAS importado sankhya.
	'------------------------------------------------------------------------
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbCodbarra'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbCodbarra (CODPROD Text, CODBARRA TEXT, CODVOL TEXT, QUANTIDADE TEXT)")
	End If
	
	'------------------------------------------------------------------------
	'------------ Tabela de ITENS FORAM SEPARADOS importado sankhya.
	'------------------------------------------------------------------------
	' NUTAREFA, SEQUENCIA, CODPROD, PRODUTO, CONTROLE, CODEND, DESC_ENDERECO, QTD_SEG, CODVOL, QTD_SEG2, ISNULL(CODVOL2,'') AS CODVOL2, ENDERECO, ORDEM
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbITT'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbITT (NUTAREFA int, SEQUENCIA int, CODPROD int, PRODUTO text, CONTROLE text, CODEND int, DESC_ENDERECO text, QTD int, CODVOL text, QTD_SEG int, CODVOL2 text, ENDERECO text, ORDEM int, QTD_SEP int, DHINI text, DHFIN text, NURECEBIMENTO int  )")
	End If


	'------------------------------------------------------------------------
	'------------ Tabela de ITENS CONFERIDOS importado sankhya.
	'------------------------------------------------------------------------
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbICC'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbICC (NUCONFERENCIA Text, SEQUENCIA int, CODUSU TEXT, CODBARRA TEXT, CONTROLE TEXT, QUANTIDADE float, CODPROD TEXT, ENVIADO TEXT)")
	End If
	
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbConfWms'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbConfWms (NUNOTA int, CODPROD int, QUANTIDADE float, DTH text, APROVADOR int, TIPO_BIPAGEM text, CONFERENTE int, ENVIADO text)")
	End If

	'------------------------------------------------------------------------
	'------------ Tabela de INVENTARIO importado sankhya.
	'------------------------------------------------------------------------
	If Main.SQL1.ExecQuerySingleResult("SELECT count(name) FROM sqlite_master WHERE type='table' AND name ='tbINV'") = 0 Then
		Main.SQL1.ExecNonQuery("CREATE TABLE tbINV (NUTAR Text, SEQ int, EMP INT, CODLOC TEXT, CODPROD TEXT, CODPARC TEXT, CODEND TEXT, CODVOL TEXT, CODUSU INT, IDPALETE TEXT, DT TEXT, ESTOQUE INT, QTD_CONT INT, LOTE TEXT, DESCPROD TEXT, DESCREND TEXT )")
	End If


	
End Sub

Sub Service_TaskRemoved
	'This event will be raised when the user removes the app from the recent apps list.
End Sub

'Return true to allow the OS default exceptions handler to handle the uncaught exception.
Sub Application_Error (Error As Exception, StackTrace As String) As Boolean
	Return True
End Sub

Sub Service_Destroy
	
End Sub
