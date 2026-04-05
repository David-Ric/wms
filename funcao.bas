B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Class
Version=7.8
@EndOfDesignText@
Sub Class_Globals
	
End Sub

'Inicializa o objeto. Você pode adicionar parâmetros a este método, se necessário.
Public Sub Initialize

End Sub

Sub Space(Length As Int) As String
	Dim sb As StringBuilder
	sb.Initialize
	For i = 1 To Length
		sb.Append(" ")
	Next
	Return sb.ToString
End Sub

Sub Replicate(vChar As String, Qtd As Int)
	Private TotSpace As String
	For i = 1 To Qtd
		TotSpace = TotSpace & vChar
	Next
	Return TotSpace
End Sub

Sub encodeBase64(str As String) As String
	Dim su As StringUtils
	Dim bc As ByteConverter
	Dim byt() As Byte = bc.StringToBytes(str, "UTF-8")
	Dim out As String = su.EncodeBase64(byt)
	Return out
End Sub

Sub decodeBase64(str As String) As String
	Dim su As StringUtils
	Dim bico As ByteConverter
	Dim byt() As Byte = su.DecodeBase64(str)
	Dim out As String = bico.StringFromBytes(byt,"ISO-8859-1")
	Return out
End Sub

