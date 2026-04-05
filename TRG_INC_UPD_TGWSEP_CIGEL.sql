USE [CIGEL_PROD]
GO
/****** Object:  Trigger [sankhya].[TRG_INC_UPD_TGWSEP_CIGEL]    Script Date: 17/12/2025 08:02:27 ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
/*
 Autor: Iranildo Cavalcante 
 Date: 25/03/2021
 Ref. Após Conferencia da Separação no coletor
		verificar se conferencia esta ok e se tem algum Qtd. diferencia
*/ 
ALTER TRIGGER [sankhya].[TRG_INC_UPD_TGWSEP_CIGEL] ON [sankhya].[TGWSEP] 
FOR INSERT, UPDATE AS
BEGIN
DECLARE
	  @ERRMSG             VARCHAR(255),
	  @SOLICITANTE        CHAR(30),
	  @SITUACAO CHAR(1),
	  @FIM_CONF INT,
	  @QTDDIF FLOAT,
	  @NUCONFERENCIA INT=0,
	  @NUTAREFA INT=0,
	  @NUSEPARACAO INT = 0, 
	  @NUNOTA INT = 0,
	  @CODEMP INT = 0

	, @CODPROD INT=0
	, @REFERENCIA VARCHAR(15)
	, @CONT_REF INT=0
	, @produto INT=0
	, @cont_item int=0
	, @AD_INICONFAPP int= 0
	, @AD_QTDVOL int = 0 

	  IF (SANKHYA.STP_GET_ATUALIZANDO() = 1)
		RETURN

	  SELECT @CODEMP = CODEMPOC
		, @SITUACAO = SITUACAO
		, @NUCONFERENCIA = NUCONFERENCIA
		, @NUTAREFA = NUTAREFA
		, @NUSEPARACAO = NUSEPARACAO
		, @NUNOTA = ISNULL(NUNOTA,0)
		, @AD_INICONFAPP = ISNULL(AD_INICONFAPP,0)
		, @AD_QTDVOL = AD_QTDVOL

	  FROM INSERTED 


		/*
			adiciona o ponto no cod barra para conferencia.
			Esse regra para tender os produto que tem o mesmo código de barra
			outro exemplo são as amostra que tem o mesmo códig barras.
		*/

		IF @SITUACAO = 2 and UPDATE(SITUACAO) AND @NUNOTA <> 0
		BEGIN

			DECLARE cItem CURSOR FOR -- cursos com item da Separação
			SELECT ITE.CODPROD
				, PRO.REFERENCIA
			FROM TGWITT ITE (nolock)
			JOIN TGFPRO PRO (nolock) ON PRO.CODPROD = ITE.CODPROD 
			WHERE ITE.NUTAREFA = @NUTAREFA
				AND ITE.CODEMP  = 1
			GROUP BY ITE.CODPROD, PRO.REFERENCIA
			ORDER BY ITE.CODPROD

			OPEN cItem
			FETCH NEXT FROM cItem INTO @CODPROD, @REFERENCIA
			WHILE @@FETCH_STATUS = 0
			BEGIN

				SELECT @CONT_REF = COUNT(*) -- conta quantos item tem com mesmo referencia(cod.barra) na industria
				FROM TGFPRO P1 
				WHERE P1.REFERENCIA = @REFERENCIA
					AND SUBSTRING(RTRIM(P1.CODPROD),1,1) = '1'

				IF @CONT_REF > 1
				BEGIN

					DECLARE cProduto CURSOR FOR -- cursos do cad. prod com item mesmo referencia(cod. barra)
					SELECT P2.CODPROD
					FROM TGFPRO P2
					WHERE P2.REFERENCIA = @REFERENCIA
						AND SUBSTRING(RTRIM(P2.CODPROD),1,1) = '1'

					OPEN cProduto
					FETCH NEXT FROM cProduto INTO @produto
					WHILE @@FETCH_STATUS = 0
					BEGIN
				
						if @cont_item = 0
							UPDATE TGFPRO SET REFERENCIA = REPLACE(RTRIM(LTRIM(REFERENCIA)),'.','') WHERE CODPROD = @produto  -- remove o ponto do Cód bar.

						if @cont_item = 1
							UPDATE TGFPRO SET REFERENCIA = RTRIM(LTRIM(REFERENCIA))+'.' WHERE CODPROD = @produto  -- Add o ponto do Cód bar.
					
						if @cont_item = 2
							UPDATE TGFPRO SET REFERENCIA = RTRIM(LTRIM(REFERENCIA))+'..' WHERE CODPROD = @produto  -- Add o ponto do Cód bar.

					
						FETCH NEXT FROM cProduto INTO @produto

						set @cont_item = @cont_item +1

					END
					CLOSE cProduto;
					DEALLOCATE cProduto;


				END

				FETCH NEXT FROM cItem INTO @CODPROD, @REFERENCIA
				
			END
			CLOSE cItem;
			DEALLOCATE cItem;

			
			/*
			**-- atualização da Conferencia conforme Solicitação do Diretor dia 26/10/2021 16:50
			**-- a conferencia vai ser feita manual sem sistema
			**-- o sistema vai incluir a conferencia automatica para passa no processo do conferencia via coletor.
			*/
			EXEC AD_STP_EXEC_CONF @NUTAREFA, @NUSEPARACAO
		

		END



/*
Não faz a conferencia 02/12/2025

		/*
			Regra para aplicativo Wms GAlyne
			autor: Iranildo Cavalcante
			Data: 10/06/2025
		*/
		-- ***********************
		-- Se o app atualiozar o campo NUCONFERENCIA para null e o campo AD_INICONFAPP maior 0
		-- ***********************
		IF UPDATE(NUCONFERENCIA) AND @NUCONFERENCIA = NULL  AND @AD_INICONFAPP > 0
		BEGIN
			UPDATE TGWSEP SET AD_INICONFAPP =0
			WHERE NUSEPARACAO = @NUSEPARACAO
		END

		-- ***********************
		-- Se o app atualizar o campo AD_INICONFAPP para 1 roda a store procedure Iniciar Conferencia.
		-- ***********************
		IF UPDATE(AD_INICONFAPP) AND @AD_INICONFAPP = 1
		BEGIN
			exec AD_STP_INI_CONF @NUTAREFA, @NUSEPARACAO
		END

		-- ***********************
		-- Se o app atualizar o campo AD_INICONFAPP para 2 roda o fechamento da conferencia.
		-- ***********************
		IF UPDATE(AD_INICONFAPP) AND @AD_INICONFAPP = 2
		BEGIN
			DECLARE @vCodProd INT=0
				 , @vQtdSep	Float = 0
				 , @vQtdConf Float = 0
				 , @vStat varchar(10)= ''
				 , @vRec  varchar(1)= ''
				 , @vCont int = 0

			
	
			
					-- consuta para ver se tem item com divergencia 
					DECLARE cItem CURSOR FOR
					SELECT T.CODPROD
						,  T.QTDDEST
						,  T.QTDECONF
						,  T.STAT
						,  T.RECONTAGEM
					FROM (
						SELECT
							WITT.CODPROD,
							WITT.QTDDEST,
							ISNULL(COI.QTDECONF,0) AS QTDECONF,
							CASE 
								WHEN COI.CODPROD IS NULL THEN 'Não conferido'
								WHEN WITT.QTDDEST <> COI.QTDECONF THEN 'Divergente'
								ELSE 'Conferido OK'
							END AS STAT
							, RECONTAGEM
						FROM TGWITT WITT
						JOIN TGWSEP SEP ON SEP.NUTAREFA = WITT.NUTAREFA
						LEFT JOIN TGWCOI COI ON COI.NUCONFERENCIA = SEP.NUCONFERENCIA AND WITT.CODPROD = COI.CODPROD AND RECONTAGEM <> 'S'
						WHERE SEP.NUTAREFA = (SELECT NUTAREFA FROM TGWSEP WHERE NUNOTA = @NUNOTA AND NUSEPARACAO = @NUSEPARACAO)
					) T 
					WHERE T.QTDDEST <> T.QTDECONF 
					OR T.CODPROD IS NULL

					
					OPEN cItem
					FETCH NEXT FROM cItem INTO @vCodProd ,@vQtdSep, @vQtdConf, @vStat, @vRec
					WHILE @@FETCH_STATUS = 0
					BEGIN
						
						IF round(@vQtdSep,0) <> round(@vQtdConf,0) and @vRec <> 'S'
						BEGIN
							-- SELECT MAX(ISNULL(CODMDIV,0))+1 FROM TGWCOI WHERE NUCONFERENCIA = 50194 AND RECONTAGEM = 'S'
							
							UPDATE TGWCOI SET RECONTAGEM = 'S'
								   --, CODMDIV = (SELECT MAX(ISNULL(CODMDIV,0))+1 FROM TGWCOI WHERE NUCONFERENCIA = @NUCONFERENCIA AND RECONTAGEM = 'S' AND CODPROD = @vCodProd)

							WHERE NUCONFERENCIA = @NUCONFERENCIA
							AND CODPROD = @vCodProd
							
							UPDATE TGWSEP SET STATUSCONF = 3
										, SITUACAO = 4 
										, AD_INICONFAPP = NULL
							WHERE NUCONFERENCIA = @NUCONFERENCIA
								AND NUSEPARACAO = @NUSEPARACAO

						END

						if @vStat = 'Não conferido'
							set @vCont = @vCont + 1



						FETCH NEXT FROM cItem INTO @vCodProd ,@vQtdSep, @vQtdConf, @vStat, @vRec
				
					END
					CLOSE cItem;
					DEALLOCATE cItem;



					
			IF round(@vQtdSep,0) <> round(@vQtdConf,0) or @vCont <> 0
			BEGIN
				-- DIVERGENCIA
				UPDATE TGWSEP SET STATUSCONF = 3
							, SITUACAO = 4 
							, AD_INICONFAPP = NULL
				WHERE NUCONFERENCIA = @NUCONFERENCIA
					AND NUSEPARACAO = @NUSEPARACAO

			END ELSE
			BEGIN
				-- 
				UPDATE TGWCON SET SITUACAO = 'F'
					, DHFINALCONF = CONVERT(DATETIME,GETDATE()) 
				WHERE NUCONFERENCIA = @NUCONFERENCIA


				UPDATE TGWSEP SET SITUACAO = 5 
				WHERE NUSEPARACAO = @NUSEPARACAO

			END
			
			

			



		END



		-- ***********************
		-- Se o app atualizar o campo AD_INICONFAPP para 3 roda o fechamento da conferencia e libera docas.
		-- ***********************
		IF UPDATE(AD_INICONFAPP) AND @AD_INICONFAPP = 3
		BEGIN
			-- roda o fechamento da conferencia e libera docas
			UPDATE TGWCON SET DESTFINAL = 'S' 
			WHERE NUCONFERENCIA = @NUCONFERENCIA

			UPDATE TGWSEP SET SITUACAO = 6 
			WHERE NUSEPARACAO = @NUSEPARACAO
			
			-- limpa o estoque esta estava no endereço de checkout reserva
			DELETE 
			FROM TGWEST 
			WHERE CODEND = (SELECT CODENDDESTINO FROM TGWITT ITT WHERE ITT.NUTAREFA = @NUTAREFA GROUP BY CODENDDESTINO)
			AND CODEMP = @CODEMP
			AND CODEND IN (SELECT CODEND FROM TGWEND WHERE ANALITICO = 'S' AND EXCLCONF='S' GROUP BY CODEND)

		END


		-- ***********************
		-- Se o app atualizar o campo AD_QTDVOL roda a store procedure incluir volume 
		-- AD_STP_INS_VOLUME 762114, 22
		-- ***********************
		--IF UPDATE(AD_QTDVOL) AND @AD_INICONFAPP = 2 and @AD_QTDVOL > 0
		IF UPDATE(AD_QTDVOL) and @AD_QTDVOL > 0
		BEGIN
			exec AD_STP_INS_VOLUME @NUNOTA, @AD_QTDVOL

			-- pega a nunota do pedido do Cliente para atualizar o Qtd. Vol.
			declare @vNota int=0
			select @vNota =	(CASE 
								WHEN CHARINDEX('Nro. Único:', AD_OBSFORVEN) > 0 AND CHARINDEX('Cód. Parc.', AD_OBSFORVEN) > 0 THEN
									SUBSTRING(AD_OBSFORVEN,
									CHARINDEX('Nro. Único:', AD_OBSFORVEN) + LEN('Nro. Único: '),
									CHARINDEX('Cód. Parc.', AD_OBSFORVEN) - CHARINDEX('Nro. Único:', AD_OBSFORVEN) - LEN('Nro. Único: '))
								ELSE 0
								END) 
			from TGFCAB 
			WHERE NUNOTA = @NUNOTA

			-- atualiza a qtd volume do pedido do Cliente.
			if @vNota <> 0  
				UPDATE TGFCAB SET QTDVOL = @AD_QTDVOL
				WHERE NUNOTA = @vNota
		END
*/


RETURN
ERROR:
	EXEC SANKHYA.SNK_ERROR @ERRMSG

	SELECT @SOLICITANTE = program_name
	FROM MASTER.DBO.SYSPROCESSES
	WHERE SPID = @@SPID

    IF (UPPER(@SOLICITANTE) LIKE 'MICROSOFT%') OR
             (@SOLICITANTE = 'MS SQLEM') OR 
             (@SOLICITANTE = 'MS SQL QUERY ANALYZER') OR
		(UPPER(@SOLICITANTE) LIKE 'TOAD%')	 
    ROLLBACK TRANSACTION
END


/*
GO
EXEC sp_settriggerorder @triggername=N'[sankhya].[TRG_INC_UPD_TGWSEP_CIGEL]', @order=N'Last', @stmttype=N'INSERT'
GO
EXEC sp_settriggerorder @triggername=N'[sankhya].[TRG_INC_UPD_TGWSEP_CIGEL]', @order=N'Last', @stmttype=N'UPDATE'
*/