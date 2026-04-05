USE [SANKHYA_PROD]
GO

/****** Object:  View [sankhya].[AD_EXPEDIWMS]    Script Date: 03/07/2025 16:21:37 ******/
SET ANSI_NULLS ON
GO

SET QUOTED_IDENTIFIER ON
GO

/* Runtime-info
Application: CadastroTelasAdicionais
Referer: http://10.0.0.254:8280/mge/flex/CadastroTelasAdicionais.swf/[[DYNAMIC]]/3
ResourceID: br.com.sankhya.core.cfg.TelasPersonalizadas
service-name: TelasAdicionais.converterTabelaParaView
autor: Iranildo Cavalcante
tela: AD_EXPEDIWMS - Expedição Wms
uri: /mge/service.sbr
select * from AD_EXPEDIWMS
*/ 
ALTER VIEW [sankhya].[AD_EXPEDIWMS] (CODEMP,ORDEMCARGA,NUNOTA,DESCR_SITUACAO,NUTAREFA,SEQUENCIA,CODPROD,DESCRPROD,CONTROLE,CODENDORIGEM,ORIG,CODENDDESTINO,DEST,SITUACAO,CODUSUEXEC,NOMESEP,NOMECON,DHINICIALEXEC,PALMPC,CLIENTEORI,NUCONFERENCIA
,CODUSUCONF,QTDDEST,NUSEPARACAO,PEDORIG,CodClie,CAIXA,STATCONF) AS 

    WITH CTE_CLI AS (
	SELECT 
		CAB1.AD_PALMPC,
		CONVERT(varchar(10), PAR.CODPARC) + '-' + PAR.RAZAOSOCIAL AS CLIENTEORI
	FROM TGFCAB CAB1
	JOIN TGFPAR PAR ON PAR.CODPARC = CAB1.CODPARC
	WHERE CAB1.CODEMP <> 4 
	  AND CAB1.TIPMOV = 'P'
		),
		CTE_VOA AS (
			SELECT 
				ITE.NUNOTA,
				/*
				SUM(CASE 
					WHEN VOA.DIVIDEMULTIPLICA = 'M' THEN ITE.QTDNEG / VOA.QUANTIDADE
					ELSE ITE.QTDNEG * VOA.QUANTIDADE 
				END) AS CAIXA
				*/
				SUM(case when VOA.CODVOL = 'CX' THEN 
					(CASE 
					WHEN VOA.DIVIDEMULTIPLICA = 'M' THEN ITE.QTDNEG / VOA.QUANTIDADE
					ELSE ITE.QTDNEG * VOA.QUANTIDADE 
				   END)
				   ELSE 0 END) AS CAIXA

			FROM TGFITE ITE
			LEFT JOIN TGFVOA VOA ON VOA.CODPROD = ITE.CODPROD AND VOA.AD_UNCOM = 'S' --AND VOA.CODVOL = 'CX'
			GROUP BY ITE.NUNOTA
		)
		SELECT 
			ITT.CODEMP,
			SEP.ORDEMCARGA,
			SEP.NUNOTA,
			--SIT.DESCR_SITUACAO,
			 (case when SEP.SITUACAO =  0 then 'Aguardando separacao' 
				   when SEP.SITUACAO =  1 then 'Enviado para separacao'
				   when SEP.SITUACAO =  2 then 'Aguardando conferencia'
				   when SEP.SITUACAO =  3 then 'Em processo de conferencia'
				   when SEP.SITUACAO =  3 then 'Em processo de conferencia'
				   when SEP.SITUACAO =  4 then 'Conferencia com divergencia' 
				   when SEP.SITUACAO =  5 then 'Separação Concluida' 
				   when SEP.SITUACAO >= 6 then 'Concluido'
				end
					) as DESCR_SITUACAO,
			/*
			( ISNULL(CAST(CASE MIN(CASE WHEN SEP.SITUACAO = 5 THEN 10 WHEN SEP.SITUACAO = 6 THEN 11 ELSE SEP.SITUACAO END) 
                                  WHEN 0 THEN 'Aguardando separacao'
                                  WHEN 1 THEN CASE WHEN COUNT(DISTINCT ITT.NUTAREFA) = 0
                                                   THEN 'Enviado para separacao' 
                                                   ELSE 'Em processo de Separacao' END
                                  WHEN 2 THEN 'Aguardando conferencia'
                                  WHEN 3 THEN 'Em processo de conferencia'
                                  WHEN 4 THEN CASE MIN(SEP.STATUSCONF) 
                                                  WHEN 2 THEN 'Problemas na confirmacao da nota'
                                                  WHEN 3 THEN 'Aguardando recontagem' 
                                                  ELSE 'Conferencia com divergencia' END
                                  WHEN 7 THEN 'Aguardando conferencia de volumes'
                                  WHEN 8 THEN (CASE WHEN NOT EXISTS(SELECT 1
								  	   	 	  			 		    FROM TGFITE ITE
																    WHERE ITE.NUNOTA = SEP.NUNOTA
																      AND ITE.QTDNEG > ITE.QTDCONFERIDA) THEN 'Pedido totalmente cortado'
											   ELSE 'Pedido parcialmente cortado' END)
                                  WHEN 10 THEN 'Conferencia validada'
                                  WHEN 11 THEN 'Concluido' END AS VARCHAR(40)), 'Nao Enviado')) AS DESCR_SITUACAO,
								  */
								  

			ITT.NUTAREFA,
			ITT.SEQUENCIA,
			ITT.CODPROD,
			PRO.DESCRPROD,
			ITT.CONTROLE,
			CODENDORIGEM,
			EN1.DESCREND AS ORIG,
			CODENDDESTINO,
			EN2.DESCREND AS DEST,
			ITT.SITUACAO,
			ITT.CODUSUEXEC,
			RTRIM(US1.NOMEUSU)+'-'+SUBSTRING(US1.NOMEUSUCPLT,1,25) AS NOMESEP,
			RTRIM(US2.NOMEUSU)+'-'+SUBSTRING(US2.NOMEUSUCPLT,1,25) AS NOMECON,
			ITT.DHINICIALEXEC,
			CAB.AD_PALMPC,
			CLI.CLIENTEORI,
			ISNULL(CON.NUCONFERENCIA, 0) AS NUCONFERENCIA,
			SEP.AD_CODUSUCONF,
			ITT.QTDDEST,
			SEP.NUSEPARACAO,
			-- Número Único
			CASE 
				WHEN CHARINDEX('Nro. Único:', AD_OBSFORVEN) > 0 
				  AND CHARINDEX('Cód. Parc.', AD_OBSFORVEN) > 0 THEN
					SUBSTRING(
						AD_OBSFORVEN,
						CHARINDEX('Nro. Único:', AD_OBSFORVEN) + LEN('Nro. Único: '),
						CHARINDEX('Cód. Parc.', AD_OBSFORVEN) - CHARINDEX('Nro. Único:', AD_OBSFORVEN) - LEN('Nro. Único: ')
					)
				ELSE NULL
			END AS NumeroUnico,
			-- CodClie
			CASE 
				WHEN CHARINDEX('Cód. Parc.:', AD_OBSFORVEN) > 0 
				  AND CHARINDEX('para separação', AD_OBSFORVEN) > 0 THEN
					SUBSTRING(
						AD_OBSFORVEN,
						CHARINDEX('Cód. Parc.:', AD_OBSFORVEN) + LEN('Cód. Parc.: '),
						CHARINDEX('para separação', AD_OBSFORVEN) - CHARINDEX('Cód. Parc.:', AD_OBSFORVEN) - LEN('Cód. Parc.: ')
					)
				ELSE NULL
			END AS CodClie,
			VOA.CAIXA,
			CASE 
								WHEN COI.CODPROD IS NULL THEN 'Falta Conferir'
								WHEN ITT.QTDDEST <> COI.QTDECONF THEN 'Divergente'
								ELSE 'Conferido OK'
							END AS STATCONF

		FROM TGWITT ITT
		JOIN TGWTAR TAR ON TAR.NUTAREFA = ITT.NUTAREFA
		JOIN TGFPRO PRO ON PRO.CODPROD = ITT.CODPROD
		JOIN TGWSEP SEP ON SEP.NUTAREFA = ITT.NUTAREFA
		LEFT JOIN TSIUSU US1 ON US1.CODUSU = ITT.CODUSUEXEC
		LEFT JOIN TGFCAB CAB ON SEP.NUNOTA = CAB.NUNOTA
		JOIN TGWEND EN1 ON EN1.CODEND = ITT.CODENDORIGEM
		JOIN TGWEND EN2 ON EN2.CODEND = ITT.CODENDDESTINO
		LEFT JOIN TGWCON CON ON CON.NUCONFERENCIA = SEP.NUCONFERENCIA
		LEFT JOIN TSIUSU US2 ON US2.CODUSU = CON.CODUSU
		LEFT JOIN CTE_CLI CLI ON CLI.AD_PALMPC = CAB.AD_PALMPC
		LEFT JOIN CTE_VOA VOA ON VOA.NUNOTA = SEP.NUNOTA
		LEFT JOIN TGWCOI COI ON COI.NUCONFERENCIA = SEP.NUCONFERENCIA AND ITT.CODPROD = COI.CODPROD AND RECONTAGEM <> 'S'
		WHERE --SEP.SITUACAO <= 5 AND -- CONCLUIDO NÃO ENTRADA
			ITT.SITUACAO <> 'C'
			AND TAR.CODTAREFA = 3
			AND ITT.CODEMP = 4
			--AND SEP.DTSEPARACAO >= CAST(CAST(GETDATE() - 5 AS DATE) AS DATETIME)








GO


