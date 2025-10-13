package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.CursoRelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.InstituicaoRelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.PessoaRelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.RelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;

/**
 * Responsável por realizar as consultas que diz respeito ao relatório do projeto minter/dinter
 * 
 * @author Rafael Amorim
 *
 */
public class RelatorioProjetoMinterDinterDao extends GenericDao {
	
	/**
	 * Método responsável pelo relatório de listagens de {@link PropostaMinterDinter}
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param idIesPromotora
	 * @param idIesReceptora
	 * @param idCoordIesPromotora
	 * @param idCoordIesReceptora
	 * @param idAreaAvaliacao
	 * @param conceitosSelecionados
	 * @param situacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @return
	 */
	public List<RelatorioGeralProjetoDTO> relatorioListagemPropostas(Long numero , Long ano , String nomePrograma , Long idIesPromotora , Long idIesReceptora ,
			Long idAreaAvaliacao , List<String> conceitosSelecionados ,Long situacao ,Date periodoInicial,Date periodoFinal){
		
		String sql = " SELECT projeto.NR_PROP_MINTER_DINTER as NUMERO_SOLICITACAO, " +
					 "		  projeto.AN_PROP_MINTER_DINTER as ANO_SOLICITACAO, " +
					 "		  programa.CD_PROGRAMA_PPG as CODIGO_PROGRAMA, " +
					 "		  programa.NM_PROGRAMA as NOME_PROGRAMA, " +
					 "		  tipo.DS_TIPO_MINTER_DINTER as TIPO_PROJETO, " +
					 "		  area.NM_AREA_AVALIACAO as AREA_AVALIACAO, " +
					 "		  areaBasica.NM_AREA_CONHECIMENTO as AREA_BASICA, " +
					 "		  corporativo.FC_GRANDE_AREA_CONHECIMENTO(areaBasica.CD_AREA_CONHECIMENTO,2) as GRANDE_AREA, " +
					 "		  modalidade.NM_PROGRAMA_MODALIDADE as MODALIDADE, " +
					 "		  cursoPpg.NM_CURSO, " +
					 "		  cursoPpg.CD_CURSO_PPG, " +
					 "		  COALESCE((CASE grau.ID_GRAU_ACADEMICO" +
					 "		  		WHEN 27 THEN 'ME' WHEN 30 THEN 'MF' WHEN 28 THEN 'DO' ELSE NULL END),'-') AS NIVEL_CURSO," +
					 "		  conceito.CS_CONCEITO, " +
					 "		  iesAssociacao.SG_INSTITUICAO_ENSINO, " +
					 "		  pessoaIesP.NM_PESSOA as NOME_IES_PROMOTORA, " +
					 "		  iesPromotora.SG_INSTITUICAO_ENSINO as SIGLA_IES_PROMOTORA, " +
					 "		  enderecoIesP.NM_MUNICIPIO as MUNICIPIO_IES_PROMOTORA, " +
					 "		  enderecoIesP.SG_UF as UF_IES_PROMOTORA, " +
					 "		  enderecoIesP.NM_REGIAO as REGIAO_IES_PROMOTORA, " +
					 "		  pessoaIesR.NM_PESSOA as NOME_IES_RECEPTORA, " +
					 "		  iesReceptora.SG_INSTITUICAO_ENSINO as SIGLA_IES_RECEPTORA, " +
					 "		  enderecoIesR.NM_MUNICIPIO as MUNICIPIO_IES_RECEPTORA, " +
					 "		  enderecoIesR.NM_UF as UF_IES_RECEPTORA, " +
					 "		  enderecoIesR.NM_REGIAO as REGIAO_IES_RECEPTORA, " +
					 "		  enderecoIesR.NM_PAIS as PAIS_IES_RECEPTORA, " +
					 "		  tipoSituacao.NM_PROP_TP_SITUACAO as SITUACAO_PROJETO, " +
					 "		  COALESCE(fichaMD.DS_TP_SITUACAO_FICHA_PREENCHID,'-') as SITUACAO_FICHA_AVALIACAO, " +
					 "		  COALESCE(" +
					 "			(CASE tipo.ID_TIPO_MINTER_DINTER " +
					 "				WHEN :tipoM THEN fichaMD.conceitoMestrado " +
					 "				WHEN :tipoMI THEN fichaMD.conceitoMestrado " +
					 "				ELSE NULL " +
					 "			 END),'-') AS APROVADO_COMISSAO_MESTRADO," +
					 "		  COALESCE(" +
					 "			(CASE tipo.ID_TIPO_MINTER_DINTER " +
					 "				WHEN :tipoD THEN fichaMD.conceitoDoutorado " +
					 "				WHEN :tipoDI THEN fichaMD.conceitoDoutorado " +
					 "				ELSE NULL " +
					 "			 END),'-') AS APROVADO_COMISSAO_DOUTORADO," +
					 "		  COALESCE(" +
					 "			TO_CHAR(" +
					 "				(SELECT MAX(DH_CADASTRO) " +
					 "				 FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER " +
					 "				 WHERE ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
					 "					AND ID_PROP_TP_SITUACAO = :situacaoAnalisadaAvaliacao), 'DD/MM/YYYY'),'-') as DATA_AVALIACAO_AREA," +
					 "		  COALESCE(TO_CHAR(fichaMD.DT_DISPONIVEL,'DD/MM/YYYY'),'-') as DATA_PUBLICACAO_AVALIACAO, " +
					 "		  COALESCE(" +
					 "			(SELECT 'SIM' " +
					 "			 FROM DUAL " +
					 "			 WHERE EXISTS( SELECT 1 FROM PPG_AVALIACAO.RECONSIDERACAO " +
					 "						   WHERE ID_FICHA_AVALIACAO_PREENCHIDA = fichaMD.ID_FICHA_AVALIACAO_PREENCHIDA)), 'NÃO') as RECONSIDERACAO, " +
					 "		  COALESCE(" +
					 "			(CASE tipo.ID_TIPO_MINTER_DINTER " +
					 "				WHEN :tipoM THEN reconsideracao.conceitoMestrado " +
					 "				WHEN :tipoMI THEN reconsideracao.conceitoMestrado " +
					 "				ELSE NULL " +
					 "			 END),'-') AS APROVADO_COMISSAO_RECON_MES, " +
					 "		  COALESCE(" +
					 "			(CASE tipo.ID_TIPO_MINTER_DINTER " +
					 "				WHEN :tipoD THEN reconsideracao.conceitoDoutorado " +
					 "				WHEN :tipoDI THEN reconsideracao.conceitoDoutorado " +
					 "				ELSE NULL END),'-') AS APROVADO_COMISSAO_RECON_DOU, " +
					 "		  COALESCE(" +
					 "			TO_CHAR(" +
					 "				(SELECT MAX(DH_CADASTRO) " +
					 "				 FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER " +
					 "				 WHERE ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
					 "					AND ID_PROP_TP_SITUACAO = :situacaoAnalisadaReconsideracao),'DD/MM/YYYY'),'-') as DATA_RECONS_AREA, " +
					 "		  COALESCE(TO_CHAR(reconsideracao.DT_DISPONIVEL,'DD/MM/YYYY'),'-') as DATA_PUBLICACAO_RECON, " +
					 " 		  CASE WHEN SOL_DIL_TECNICA.ID_SITUACAO_PROP_MINTER_DINTER IS NULL " +
					 "  	  		THEN 'NÃO' ELSE 'SIM' END AS SOLICITADO_DIL_TECNICA," +
					 "  	  COALESCE((TP_SIT_DIL_TECNICA.NM_PROP_TP_SITUACAO),'-') AS SITUACAO_DILIGENCIA, " +
					 "		  proReitor.NM_PESSOA as PRO_REITOR_PROMOTORA, " +
					 "		  proReitor.DS_IDENTIFICADOR_REGISTRADO AS IDENTIFICADOR_PRO_REITOR_P," +
					 "		  proReitor.DS_CORREIO_ELETRONICO as EMAIL_PRO_REITOR_P," +
					 "		  proReitor.CD_AREA as CD_AREA_PRO_REITOR_P, " +
					 "		  proReitor.NR_TELEFONE as TELEFONE_PRO_REITOR_P, " +
					 "		  coordenador.NM_PESSOA as COORDENADOR_PROMOTORA, " +
					 "		  coordenador.DS_IDENTIFICADOR_REGISTRADO as IDENTIFICADOR_COORDENADOR_P, " +
					 "		  coordenador.DS_CORREIO_ELETRONICO as EMAIL_COORDENADOR_P, " +
					 "		  coordenador.CD_AREA as CD_AREA_COORD_P, " +
					 "		  coordenador.NR_TELEFONE as TELEFONE_COORDENADOR_P, " +
					 "		  proReitorR.NM_PESSOA as PRO_REITOR_RECEPTORA, " +
					 "		  proReitorR.DS_IDENTIFICADOR_REGISTRADO AS IDENTIFICADOR_PRO_REITOR_R, " +
					 "		  proReitorR.DS_CORREIO_ELETRONICO as EMAIL_PRO_REITOR_R, " +
					 "		  proReitorR.CD_AREA as CD_AREA_PRO_REITOR_R, " +
					 "		  proReitorR.NR_TELEFONE as TELEFONE_PRO_REITOR_R, " +
					 "		  coordenadorR.NM_PESSOA as COORDENADOR_RECEPTORA, " +
					 "		  coordenadorR.DS_IDENTIFICADOR_REGISTRADO as IDENTIFICADOR_COORDENADOR_R, " +
					 "		  coordenadorR.DS_CORREIO_ELETRONICO as EMAIL_COORDENADOR_R, " +
					 "		  coordenadorR.CD_AREA as CD_AREA_COORD_R, " +
					 "		  coordenadorR.NR_TELEFONE as TELEFONE_COORDENADOR_R " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
					 "	JOIN CURSO.CURSO_PPG cursoPpg ON cursoPpg.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = cursoPpg.ID_GRAU_ACADEMICO " +
					 "	JOIN CURSO.VW_CURSO_CONCEITO conceito ON conceito.ID_CURSO = cursoPpg.ID_CURSO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaBasica.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER " +
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND programaIes.ID_INSTITUICAO_ENSINO <> projeto.ID_IES_PROMOTORA " +
					 "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesAssociacao ON iesAssociacao.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesPromotora ON iesPromotora.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesPromotora.ID_INSTITUICAO_ENSINO "+
					 "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesReceptora ON iesReceptora.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA" +
					 "	LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesReceptora.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tipoSituacao ON tipoSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " +
					 "	LEFT JOIN (SELECT MAX(DH_CADASTRO) AS DH_CADASTRO, ID_PROPOSTA_MINTER_DINTER FROM  PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER " +
					 "				WHERE ID_PROP_TP_SITUACAO = 7 GROUP BY ID_PROPOSTA_MINTER_DINTER) POSSUI_dil_tecnica" +
					 "	ON POSSUI_dil_tecnica.ID_PROPOSTA_MINTER_DINTER = PROJETO.ID_PROPOSTA_MINTER_DINTER" +
					 "	LEFT JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER SOL_DIL_TECNICA ON SOL_DIL_TECNICA.DH_CADASTRO = POSSUI_dil_tecnica.DH_CADASTRO" +
					 "		AND SOL_DIL_TECNICA.ID_PROPOSTA_MINTER_DINTER = POSSUI_DIL_TECNICA.ID_PROPOSTA_MINTER_DINTER" +
					 "	LEFT JOIN (SELECT MAX(DH_CADASTRO) AS DH_CADASTRO, ID_PROPOSTA_MINTER_DINTER FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER " +
					 "			WHERE ID_PROP_TP_SITUACAO IN (8,9,16) GROUP BY ID_PROPOSTA_MINTER_DINTER) ULT_SIT_DIL_TECNICA" +
					 "	ON ULT_SIT_DIL_TECNICA.ID_PROPOSTA_MINTER_DINTER = PROJETO.ID_PROPOSTA_MINTER_DINTER" +
					 "	LEFT JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER SIT_DIL_TECNICA ON SIT_DIL_TECNICA.DH_CADASTRO = ULT_SIT_DIL_TECNICA.DH_CADASTRO" +
					 "		AND SIT_DIL_TECNICA.ID_PROPOSTA_MINTER_DINTER = ULT_SIT_DIL_TECNICA.ID_PROPOSTA_MINTER_DINTER" +
					 "		AND SOL_DIL_TECNICA.ID_SITUACAO_PROP_MINTER_DINTER IS NOT NULL" +
					 "	LEFT JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO TP_SIT_DIL_TECNICA ON TP_SIT_DIL_TECNICA.ID_PROP_TP_SITUACAO =  SIT_DIL_TECNICA.ID_PROP_TP_SITUACAO";
		
		/** Dados coordenador ies promotora */
		sql += "	JOIN ( " +
				"		SELECT pessoa.NM_PESSOA, " +
				"			   identificador.DS_IDENTIFICADOR_REGISTRADO, " +
				"			   email.DS_CORREIO_ELETRONICO, " +
				"			   COALESCE(telefone.CD_AREA,'-') as CD_AREA, " +
				"			   COALESCE(telefone.NR_TELEFONE,'-') as NR_TELEFONE, " +
				"			   coordenador.ID_PROPOSTA_MINTER_DINTER " +
				"		FROM PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordenador " +
				"			JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = coordenador.ID_PESSOA " +
				"			JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador ON identificador.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND identificador.ID_TIPO_IDENTIFICADOR = :cpf " +
				"			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND email.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND email.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND telefone.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND telefone.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"		WHERE coordenador.IN_COORDENADOR_PROMOTORA = :coordPromotora " +
				"		ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE " +
				"		) coordenador ON coordenador.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER ";
		
		/** Dados coordenador ies receptora */
		sql += "	LEFT JOIN ( " +
				"		SELECT  COALESCE(pessoa.NM_PESSOA,COALESCE(pessoaPre.NM_PESSOA, '-')) as NM_PESSOA, " +
				"				COALESCE(identificador.DS_IDENTIFICADOR_REGISTRADO, COALESCE(identificadorPre.DS_IDENTIFICADOR_REGISTRADO,'-')) as DS_IDENTIFICADOR_REGISTRADO, " +
				"				COALESCE(email.DS_CORREIO_ELETRONICO,COALESCE(emailPre.DS_CORREIO_ELETRONICO,'-')) as DS_CORREIO_ELETRONICO, " +
				"				COALESCE(telefone.CD_AREA,COALESCE(telefonePre.CD_AREA,'-')) as CD_AREA, " +
				"				COALESCE(telefone.NR_TELEFONE,COALESCE(telefonePre.NR_TELEFONE,'-')) as NR_TELEFONE, " +
				"				coordenador.ID_PROPOSTA_MINTER_DINTER " +
				"		FROM PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordenador " +
				"			LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = coordenador.ID_PESSOA " +
				"			LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador ON identificador.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND identificador.ID_TIPO_IDENTIFICADOR = :cpf " +
				"			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND email.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND email.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND telefone.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND telefone.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPre ON pessoaPre.ID_PESSOA = coordenador.ID_PESSOA_FISICA_PRE " +
				"			LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO identificadorPre ON identificadorPre.ID_PESSOA = pessoaPre.ID_PESSOA " +
				"				AND identificadorPre.ID_TIPO_IDENTIFICADOR = :cpf " +
				"			LEFT JOIN CORPORATIVO_PRE.CORREIO_ELETRONICO emailPre ON emailPre.ID_PESSOA = pessoaPre.ID_PESSOA " +
				"				AND emailPre.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND emailPre.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO_PRE.TELEFONE telefonePre ON telefonePre.ID_PESSOA = pessoaPre.ID_PESSOA " +
				"				AND telefonePre.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND telefonePre.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"		WHERE coordenador.IN_COORDENADOR_PROMOTORA = :coordReceptora " +
				"		) coordenadorR ON coordenadorR.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER ";
		
		/** Dados do Pro-reitor da Ies Promotora */
		sql += "	LEFT JOIN ( " +
				"		SELECT  pessoa.NM_PESSOA, " +
				"				identificador.DS_IDENTIFICADOR_REGISTRADO, " +
				"				email.DS_CORREIO_ELETRONICO, " +
				"				COALESCE(telefone.CD_AREA,'-') as CD_AREA, " +
				"				COALESCE(telefone.NR_TELEFONE,'-') as NR_TELEFONE, " +
				"				superPapel.ID_PESSOA " +
				"		FROM CORPORATIVO.RELACIONAMENTO_PESSOA proReitor " +
				"			JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO ON relO.ID_RELACIONAMENTO = proReitor.ID_RELACIONAMENTO " +
				"			JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = proReitor.ID_SUB_PAPEL " +
				"			JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA " +
				"			JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador ON identificador.ID_PESSOA = pessoa.ID_PESSOA " +
				"			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND email.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND email.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND telefone.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND telefone.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = proReitor.ID_SUPER_PAPEL " +
				"		WHERE (relO.DT_FIM_RELACIONAMENTO >= :hoje OR relO.DT_FIM_RELACIONAMENTO IS NULL) " +
				"			AND subPapel.ID_TIPO_PAPEL = :proReitoria " +
				"			AND superPapel.ID_TIPO_PAPEL = :refInstituicao " +
				"			AND proReitor.ID_TIPO_RELACIONAMENTO = :proReitor " +
				"			AND identificador.ID_TIPO_IDENTIFICADOR = :cpf " +
				"		ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE " +
				"		) proReitor ON proReitor.ID_PESSOA = iesPromotora.ID_INSTITUICAO_ENSINO ";
  
		/** ENDERECO IES PROMOTORA */
		sql += "	LEFT JOIN ( " +
				"		SELECT  DISTINCT endereco.ID_PESSOA, " +
				"				municipio.NM_MUNICIPIO, " +
				"				uf.SG_UF, " +
				"				regiao.NM_REGIAO " +
				"		FROM CORPORATIVO.ENDERECO_FISICO endereco " +
				"			JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endereco.ID_MUNICIPIO " +
				"			JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF " +
				"			JOIN CORPORATIVO.REGIAO regiao ON regiao.ID_REGIAO = uf.ID_REGIAO " +
				"		WHERE endereco.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"			AND endereco.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"		) enderecoIesP ON iesPromotora.ID_INSTITUICAO_ENSINO = enderecoIesP.ID_PESSOA " ;
		
		/** Dados do Pro-reitor da Ies Receptora */
		sql += "	LEFT JOIN ( " +
				"		SELECT  COALESCE(pessoa.NM_PESSOA,'-') as NM_PESSOA, " +
				"				COALESCE(identificador.DS_IDENTIFICADOR_REGISTRADO,'-') as DS_IDENTIFICADOR_REGISTRADO, " +
				"				COALESCE(email.DS_CORREIO_ELETRONICO,'-') as DS_CORREIO_ELETRONICO, " +
				"				COALESCE(telefone.CD_AREA,'-') as CD_AREA, " +
				"				COALESCE(telefone.NR_TELEFONE,'-') as NR_TELEFONE, " +
				"				superPapel.ID_PESSOA " +
				"		FROM CORPORATIVO.RELACIONAMENTO_PESSOA proReitor " +
				"			JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO ON relO.ID_RELACIONAMENTO = proReitor.ID_RELACIONAMENTO " +
				"			JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = proReitor.ID_SUB_PAPEL " +
				"			JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA " +
				"			JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador ON identificador.ID_PESSOA = pessoa.ID_PESSOA " +
				"			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND email.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND email.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA " +
				"				AND telefone.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"				AND telefone.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = proReitor.ID_SUPER_PAPEL " +
				"		WHERE (relO.DT_FIM_RELACIONAMENTO >= :hoje OR relO.DT_FIM_RELACIONAMENTO IS NULL) " +
				"			AND subPapel.ID_TIPO_PAPEL = :proReitoria  " +
				"			AND superPapel.ID_TIPO_PAPEL = :refInstituicao " +
				"			AND proReitor.ID_TIPO_RELACIONAMENTO = :proReitor " +
				"			AND identificador.ID_TIPO_IDENTIFICADOR = :cpf " +
				"		ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE " +
				"		) proReitorR ON proReitorR.ID_PESSOA = iesReceptora.ID_INSTITUICAO_ENSINO ";
		
		/** ENDERECO IES RECEPTORA */
		sql += "	LEFT JOIN ( " +
				"		SELECT 	DISTINCT endereco.ID_PESSOA, " +
				"				municipio.NM_MUNICIPIO, " +
				"				uf.NM_UF, " +
				"				regiao.NM_REGIAO, " +
				"				pais.NM_PAIS  " +
				"		FROM CORPORATIVO.ENDERECO_FISICO endereco " +
				"			JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endereco.ID_MUNICIPIO " +
				"			JOIN CORPORATIVO.PAIS pais ON pais.ID_PAIS = endereco.ID_PAIS " +
				"			LEFT JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF " +
				"			LEFT JOIN CORPORATIVO.REGIAO regiao ON regiao.ID_REGIAO = uf.ID_REGIAO " +
				"		WHERE endereco.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"			AND endereco.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"		) enderecoIesR ON iesReceptora.ID_INSTITUICAO_ENSINO = enderecoIesR.ID_PESSOA ";
		
		sql += "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
				"	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tipoSituacao ON tipoSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO ";
  
		/** Dados da Avaliação */
		sql += "	LEFT JOIN ( " +
				"		SELECT  ficha.ID_PROPOSTA_MINTER_DINTER , " +
				"				preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"				preenchimento.DT_DISPONIVEL," +
				"				preenchimento.VL_NOTA_MESTRADO, " +
				"				COALESCE(conceitoMestrado.NM_ITEM_GRUPO_CONCEITO,(CASE preenchimento.IN_APROVADA WHEN 0 THEN 'NÃO' ELSE 'SIM' END)) as conceitoMestrado, " +
				"				preenchimento.VL_NOTA_DOUTORADO, " +
				"				COALESCE(conceitoDoutorado.NM_ITEM_GRUPO_CONCEITO,(CASE preenchimento.IN_APROVADA_DOUTORADO WHEN 0 THEN 'NÃO' ELSE 'SIM' END)) as conceitoDoutorado, " +
				"				tpSituacao.DS_TP_SITUACAO_FICHA_PREENCHID " +
				"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER ficha " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = ficha.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacao ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " +
				"			JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacao ON tpSituacao.ID_TP_SITUACAO_FICHA_PREENCHID = situacao.ID_TP_SITUACAO_FICHA_PREENCH " +
				"			LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoMestrado ON conceitoMestrado.ID_ITEM_GRUPO_CONCEITO = preenchimento.ID_ITEM_GRUPO_CONCEITO " +
				"			LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoDoutorado ON conceitoDoutorado.ID_ITEM_GRUPO_CONCEITO = preenchimento.ID_CONCEITO_FINAL_DOUTORADO " +
				"		) fichaMD ON fichaMD.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER ";
  
		/** Dados da reconsideração */
		sql += "	LEFT JOIN ( " +
				"		SELECT  reconsideracao.ID_RECONSIDERACAO, " +
				"				reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"				reconsideracao.DT_DISPONIVEL, " +
				"				reconsideracao.VL_NOTA_MESTRADO, " +
				"				COALESCE(conceitoMestrado.NM_ITEM_GRUPO_CONCEITO,(CASE reconsideracao.IN_APROVADA_MESTRADO WHEN 0 THEN 'NÃO' ELSE 'SIM' END)) as conceitoMestrado, " +
				"				reconsideracao.VL_NOTA_DOUTORADO, " +
				"				COALESCE(conceitoDoutorado.NM_ITEM_GRUPO_CONCEITO,(CASE reconsideracao.IN_APROVADA_DOUTORADO WHEN 0 THEN 'NÃO' ELSE 'SIM' END)) as conceitoDoutorado " +
				"		FROM PPG_AVALIACAO.RECONSIDERACAO reconsideracao " +
				"			LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoMestrado ON conceitoMestrado.ID_ITEM_GRUPO_CONCEITO = reconsideracao.ID_CONCEITO_FINAL_MESTRADO " +
				"			LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoDoutorado ON conceitoDoutorado.ID_ITEM_GRUPO_CONCEITO = reconsideracao.ID_CONCEITO_FINAL_DOUTORADO " +
				"		) reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = fichaMD.ID_FICHA_AVALIACAO_PREENCHIDA ";
		
		sql += "	where 1=1 ";
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano))
			sql += " AND projeto.NR_PROP_MINTER_DINTER = :numero AND projeto.AN_PROP_MINTER_DINTER = :ano ";
		
		if(ValidatorUtil.isNotEmpty(nomePrograma) )
			sql += " AND "+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomePrograma");
		
		if(ValidatorUtil.isNotEmpty(idIesPromotora))
			sql += " AND iesPromotora.id_instituicao_ensino = :idIesPromotora ";
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			sql += " AND iesReceptora.id_instituicao_ensino = :idIesReceptora ";
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			sql += " AND area.id_area_avaliacao = :idAreaAvaliacao ";
		
		if(ValidatorUtil.isNotEmpty(periodoInicial) && ValidatorUtil.isNotEmpty(periodoFinal))
			sql += " AND projeto.dh_cadastro BETWEEN :periodoInicial AND :periodoFinal ";
		else if(periodoInicial != null)
			sql += " AND :periodoInicial <= projeto.dh_cadastro  ";
		else if(periodoFinal !=null)
			sql += " AND projeto.DH_CADASTRO <= :periodoFinal  ";
		
		if (ValidatorUtil.isNotEmpty(situacao))
			sql += " AND tipoSituacao.id_prop_tp_situacao = :situacao ";
		
		if(ValidatorUtil.isNotEmpty(conceitosSelecionados))
			sql += " AND exists(SELECT 1 FROM CURSO.VW_CURSO_CONCEITO vwConceito " +
					" WHERE vwConceito.ID_PROGRAMA = programa.ID_PROGRAMA AND "+SQLUtil.gerarStringInAsString("vwConceito.CS_CONCEITO", conceitosSelecionados)+") ";
		
		sql += "	ORDER BY projeto.AN_PROP_MINTER_DINTER,projeto.NR_PROP_MINTER_DINTER ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("coordPromotora", Boolean.TRUE);
		q.setParameter("coordReceptora", Boolean.FALSE);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("tipoM", TipoMinterDinter.MINTER);
		q.setParameter("tipoMI", TipoMinterDinter.MINTER_INTERNACIONAL);
		q.setParameter("tipoD", TipoMinterDinter.DINTER);
		q.setParameter("tipoDI", TipoMinterDinter.DINTER_INTERNACIONAL);
		q.setParameter("principalFinalidade", new Character('S'));
		q.setParameter("finalidadeContato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("proReitoria", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		q.setParameter("refInstituicao", TipoPapelPessoa.TIPO_PAPEL_IES);
		q.setParameter("proReitor", TipoRelacionamentoPessoa.TIPO_PRO_REITOR);
		q.setParameter("situacaoAnalisadaAvaliacao", TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO);
		q.setParameter("situacaoAnalisadaReconsideracao", TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
			q.setParameter("numero",numero);
			q.setParameter("ano", ano);
		}
		
		if(ValidatorUtil.isNotEmpty(nomePrograma) )
			q.setParameter("nomePrograma","%"+nomePrograma.toUpperCase()+"%");
		
		if(ValidatorUtil.isNotEmpty(idIesPromotora))
			q.setParameter("idIesPromotora",idIesPromotora);
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			q.setParameter("idIesReceptora",idIesReceptora);
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			q.setParameter("idAreaAvaliacao",idAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(periodoInicial) && ValidatorUtil.isNotEmpty(periodoFinal)){
			q.setParameter("periodoInicial",periodoInicial);
			q.setParameter("periodoFinal",periodoFinal);
		} else if(periodoInicial != null)
			q.setParameter("periodoInicial",periodoInicial);
		else if(periodoFinal !=null)
			q.setParameter("periodoFinal",periodoFinal);
		
		if (ValidatorUtil.isNotEmpty(situacao))
			q.setParameter("situacao", situacao);
		
		List<Object[]> resultList = q.getResultList();
		
		List<RelatorioGeralProjetoDTO> linha = new ArrayList<RelatorioGeralProjetoDTO>();
		
		for(Object[] obj : resultList){
			
			int i = 0;
			
			RelatorioGeralProjetoDTO projeto = new RelatorioGeralProjetoDTO();

			projeto.setNumero(parseLong(obj[i++]));
			projeto.setAno(parseLong(obj[i++]));
			projeto.setCodigoPrograma(parseString(obj[i++]));
			projeto.setNomePrograma(parseString(obj[i++]));
			projeto.setTipoProjeto(parseString(obj[i++]));
			projeto.setAreaAvaliacao(parseString(obj[i++]));
			projeto.setAreaConhecimento(parseString(obj[i++]));
			projeto.setGrandeArea(parseString(obj[i++]));
			projeto.setModalidade(parseString(obj[i++]));
			
			CursoRelatorioGeralProjetoDTO curso = new CursoRelatorioGeralProjetoDTO();
			curso.setNome(parseString(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNivel(parseString(obj[i++]));
			curso.setConceito(parseString(obj[i++]));
			projeto.setCursos(new ArrayList<CursoRelatorioGeralProjetoDTO>());
			projeto.getCursos().add(curso);
			
			String iesAssociada = parseString(obj[i++]);
			if (iesAssociada != null) {
				projeto.setInstituicoesAssociadas(new ArrayList<String>());
				projeto.getInstituicoesAssociadas().add(iesAssociada);
			}
			
			projeto.setIesPromotora(new InstituicaoRelatorioGeralProjetoDTO());
			projeto.getIesPromotora().setNome(parseString(obj[i++]));
			projeto.getIesPromotora().setSigla(parseString(obj[i++]));
			projeto.getIesPromotora().setMunicipio(parseString(obj[i++]));
			projeto.getIesPromotora().setUf(parseString(obj[i++]));
			projeto.getIesPromotora().setRegiao(parseString(obj[i++]));
			
			projeto.setIesReceptora(new InstituicaoRelatorioGeralProjetoDTO());
			projeto.getIesReceptora().setNome(parseString(obj[i++]));
			projeto.getIesReceptora().setSigla(parseString(obj[i++]));
			projeto.getIesReceptora().setMunicipio(parseString(obj[i++]));
			projeto.getIesReceptora().setUf(parseString(obj[i++]));
			projeto.getIesReceptora().setRegiao(parseString(obj[i++]));
			projeto.getIesReceptora().setPais(parseString(obj[i++]));
			
			projeto.setSituacao(parseString(obj[i++]));
			projeto.setSitucaoFicha(parseString(obj[i++]));
			
			projeto.setAprovadoMestradoAvaliacao(parseString(obj[i++]));
			projeto.setAprovadoDoutoradoAvaliacao(parseString(obj[i++]));
			projeto.setDataAvaliacaoArea(parseString(obj[i++]));
			projeto.setDataPublicacaoAvaliacao(parseString(obj[i++]));
			
			projeto.setSolicitouReconsideracao(parseString(obj[i++]));
			projeto.setAprovadoMestradoReconsideracao(parseString(obj[i++]));
			projeto.setAprovadoDoutoradoReconsideracao(parseString(obj[i++]));
			projeto.setDataReconsideracaoArea(parseString(obj[i++]));
			projeto.setDataPublicacaoReconsideracao(parseString(obj[i++]));
			projeto.setSolicitouDiligencia(parseString(obj[i++]));
			projeto.setSituacaoDiligencia(parseString(obj[i++]));
			
			projeto.getIesPromotora().setProReitor(new PessoaRelatorioGeralProjetoDTO());
			projeto.getIesPromotora().getProReitor().setNome(parseString(obj[i++]));
			projeto.getIesPromotora().getProReitor().setIdentificador(parseString(obj[i++]));
			projeto.getIesPromotora().getProReitor().setEmail(parseString(obj[i++]));
			projeto.getIesPromotora().getProReitor().setCdArea(parseString(obj[i++]));
			projeto.getIesPromotora().getProReitor().setTelefone(parseString(obj[i++]));
			
			projeto.setCoordenadorPromotora(new PessoaRelatorioGeralProjetoDTO());
			projeto.getCoordenadorPromotora().setNome(parseString(obj[i++]));
			projeto.getCoordenadorPromotora().setIdentificador(parseString(obj[i++]));
			projeto.getCoordenadorPromotora().setEmail(parseString(obj[i++]));
			projeto.getCoordenadorPromotora().setCdArea(parseString(obj[i++]));
			projeto.getCoordenadorPromotora().setTelefone(parseString(obj[i++]));
			
			projeto.getIesReceptora().setProReitor(new PessoaRelatorioGeralProjetoDTO());
			projeto.getIesReceptora().getProReitor().setNome(parseString(obj[i++]));
			projeto.getIesReceptora().getProReitor().setIdentificador(parseString(obj[i++]));
			projeto.getIesReceptora().getProReitor().setEmail(parseString(obj[i++]));
			projeto.getIesReceptora().getProReitor().setCdArea(parseString(obj[i++]));
			projeto.getIesReceptora().getProReitor().setTelefone(parseString(obj[i++]));
			
			projeto.setCoordenadorReceptora(new PessoaRelatorioGeralProjetoDTO());
			projeto.getCoordenadorReceptora().setNome(parseString(obj[i++]));
			projeto.getCoordenadorReceptora().setIdentificador(parseString(obj[i++]));
			projeto.getCoordenadorReceptora().setEmail(parseString(obj[i++]));
			projeto.getCoordenadorReceptora().setCdArea(parseString(obj[i++]));
			projeto.getCoordenadorReceptora().setTelefone(parseString(obj[i++]));
			
			if (!linha.contains(projeto))
				linha.add(projeto);
			else {
				if (!linha.get(linha.indexOf(projeto)).getCursos().contains(curso))
					linha.get(linha.indexOf(projeto)).getCursos().add(curso);
				
				if (iesAssociada != null && !linha.get(linha.indexOf(projeto)).getInstituicoesAssociadas().contains(iesAssociada))
					linha.get(linha.indexOf(projeto)).getInstituicoesAssociadas().add(iesAssociada);
			}
			
		}
		return linha;
	}

}
