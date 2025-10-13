package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.minter_dinter.dominio.ComplementoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;

public class DocenteMinterDinterDao extends GenericDao {

	private List<DocenteMinterDinter> findDocentesByProjetoVinculoIes(long idProjeto, boolean docentePromotora){
		
		String sql = " SELECT docenteMD.ID_DOCENTE_MINTER_DINTER, " +
				"		  docenteMD.id_docente, " +
				"		  docenteMD.qt_hora_dedicacao_ies, " +
				"		  docenteMD.qt_hora_dedicacao_programa, " +
				"		  docenteMD.IN_DOCENTE_IES_PROMOTORA, " +
				"		  iesMD.id_instituicao_ensino, " +
				"		  iesMD.SG_INSTITUICAO_ENSINO, " +
				"		  pessoaIesMD.NM_PESSOA, " +
				"		  pessoa.ID_PESSOA as idPessoaDocente, " +
				"		  pessoa.NM_PESSOA as nmPessoaDocente, " +
				"		  compl.ID_COMPL_DOCENTE_MINTER_DINTER, " +
				"		  compl.DT_FIM_TITULO, " +
				"		  compl.DS_BOLSA_PRODUTIVIDADE, " +
				"		  area.ID_AREA_CONHECIMENTO, " +
				"		  area.NM_AREA_CONHECIMENTO, " +
				"		  grau.ID_GRAU_ACADEMICO, " +
				"		  grau.NM_GRAU_ACADEMICO, " +
				"		  ies.ID_INSTITUICAO_ENSINO as idIesTitulo, " +
				"		  ies.SG_INSTITUICAO_ENSINO as sgiesTitulo, " +
				"		  pessoaIes.NM_PESSOA as nmIesTitulo, " +
				"		  pais.ID_PAIS, " +
				"		  pais.NM_PAIS, " +
				"		  categoria.ID_CATEGORIA_DOCENTE, " +
				"		  categoria.NM_CATEGORIA_DOCENTE " +
				" FROM PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD " +
				"	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
				"	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesMD ON iesMD.ID_INSTITUICAO_ENSINO = docenteMD.id_instituicao_ensino " +
				"	LEFT JOIN CORPORATIVO.PESSOA pessoaIesMD ON pessoaIesMD.ID_PESSOA = iesMD.ID_INSTITUICAO_ENSINO " +
				"	LEFT JOIN PPG_MINTER_DINTER.COMPL_DOCENTE_MINTER_DINTER compl ON compl.ID_DOCENTE_MINTER_DINTER = docenteMD.ID_DOCENTE_MINTER_DINTER " +
				"	LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = compl.ID_AREA_CONHECIMENTO_TITULO " +
				"	LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = compl.ID_GRAU_ACADEMICO_TITULO " +
				"	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = compl.ID_IES_TITULO " +
				"	LEFT JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"	LEFT JOIN CORPORATIVO.PAIS pais ON pais.ID_PAIS = compl.ID_PAIS_TITULO " +
				"	LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = compl.ID_CATEGORIA_DOCENTE " +
				" WHERE docenteMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
				"	AND docenteMD.IN_DOCENTE_IES_PROMOTORA = :docentePromotora ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		q.setParameter("docentePromotora", docentePromotora);
		
		List<Object[]> lista = q.getResultList();
		List<DocenteMinterDinter> docentes = new ArrayList<DocenteMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			DocenteMinterDinter docente = new DocenteMinterDinter();
			
			docente.setId(((BigDecimal) obj[i++]).longValue());
			if (obj[i] != null)
				docente.setIdDocente(((BigDecimal) obj[i++] ).longValue());
			else
				i++;
			docente.setQtHorasIes(((BigDecimal) obj[i++]).longValue());
			docente.setQtHorasPrograma(((BigDecimal) obj[i++]).longValue());
			docente.setDocenteIesPromotora(parseBoolean(obj[i++]));
			docente.setIes(new InstituicaoEnsino(parseLong(obj[i++])));
			docente.getIes().setSgInstituicaoEnsino(parseString(obj[i++]));
			docente.getIes().setNmPessoa(parseString(obj[i++]));
			docente.setPessoaFisica(new PessoaFisica());
			docente.getPessoaFisica().setId(((BigDecimal) obj[i++]).longValue());
			docente.getPessoaFisica().setNmPessoa((String) obj[i++]);
			if (obj[i] != null) {
				docente.setComplemento(new ComplementoDocenteMinterDinter());
				docente.getComplemento().setId(parseLong(obj[i++]));
				docente.getComplemento().setDataTitulo(parseDate(obj[i++]));
				docente.getComplemento().setBolsaProdutividade(parseString(obj[i++]));
				docente.getComplemento().setAreaTitulo(new AreaConhecimento(parseLong(obj[i++])));
				docente.getComplemento().getAreaTitulo().setNome(parseString(obj[i++]));
				docente.getComplemento().setGrauTitulo(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
				docente.getComplemento().setInstituicaoTitulo(new InstituicaoEnsino(parseLong(obj[i++])));
				docente.getComplemento().getInstituicaoTitulo().setSgInstituicaoEnsino(parseString(obj[i++]));
				docente.getComplemento().getInstituicaoTitulo().setNmPessoa(parseString(obj[i++]));
				docente.getComplemento().setPaisTitulo(new Pais(parseLong(obj[i++])));
				docente.getComplemento().getPaisTitulo().setNmPais(parseString(obj[i++]));
				docente.getComplemento().setCategoria(new CategoriaDocente(parseLong(obj[i++])));
				docente.getComplemento().getCategoria().setDenominacao(parseString(obj[i++]));
			}
			docente.setSelecionado(true);
			
			docentes.add(docente);
			
		}
		
		return docentes;
		
	}
	
	public List<DocenteMinterDinter> findDocentesPromotoraByProjeto(long idProjeto){
		return findDocentesByProjetoVinculoIes(idProjeto, true);
	}
	
	public List<DocenteMinterDinter> findDocentesReceptoraByProjeto(long idProjeto){
		return findDocentesByProjetoVinculoIes(idProjeto, false);
	}
	
	
	public List<DocenteMinterDinter> findByProjeto(long idProjeto){
		
		String sql = " SELECT docenteMD.ID_DOCENTE_MINTER_DINTER, " +
					 "		  docenteMD.IN_DOCENTE_IES_PROMOTORA, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA " +
					 " FROM PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD " +
					 " 	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
					 " WHERE docenteMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DocenteMinterDinter> docentes = new ArrayList<DocenteMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			DocenteMinterDinter docente = new DocenteMinterDinter();
			
			docente.setId(((BigDecimal) obj[i++]).longValue());
			docente.setDocenteIesPromotora(parseBoolean(obj[i++]));
			docente.setPessoaFisica(new PessoaFisica(((BigDecimal) obj[i++]).longValue()));
			docente.getPessoaFisica().setNmPessoa((String) obj[i++]);
			
			docentes.add(docente);
			
		}
		return docentes;
	}
	
	/**
	 * Retorna o docente minter/dinter apenas com o nome preenchido
	 * 
	 * 
	 */
	public DocenteMinterDinter findSimplificadoById(long idDocenteMD){
		
		String sql = " SELECT docenteMD.ID_DOCENTE_MINTER_DINTER, " +
					 "		  docenteMD.IN_DOCENTE_IES_PROMOTORA, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA " +
					 " FROM PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD " +
					 " 	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
					 " WHERE docenteMD.ID_DOCENTE_MINTER_DINTER = :idDocenteMD ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDocenteMD", idDocenteMD);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			DocenteMinterDinter docente = new DocenteMinterDinter();
			
			docente.setId(((BigDecimal) obj[i++]).longValue());
			docente.setDocenteIesPromotora(parseBoolean(obj[i++]));
			docente.setPessoaFisica(new PessoaFisica(((BigDecimal) obj[i++]).longValue()));
			docente.getPessoaFisica().setNmPessoa((String) obj[i++]);
			
			return docente;
			
		}
		
		return null;
		
	}
	
	/**
	 * Retorna o docente minter/dinter com todas as informações agregadas
	 * 
	 * @param idDocente
	 * @return
	 */
	public DocenteMinterDinter findById(long idDocente){
		
		String sql = " SELECT docenteMD.ID_DOCENTE_MINTER_DINTER, " +
				"		  docenteMD.id_docente, " +
				"		  docenteMD.qt_hora_dedicacao_ies, " +
				"		  docenteMD.qt_hora_dedicacao_programa, " +
				"		  docenteMD.IN_DOCENTE_IES_PROMOTORA, " +
				"		  iesMD.id_instituicao_ensino, " +
				"		  iesMD.SG_INSTITUICAO_ENSINO, " +
				"		  pessoaIesMD.NM_PESSOA, " +
				"		  pessoa.ID_PESSOA as idPessoaDocente, " +
				"		  pessoa.NM_PESSOA as nmPessoaDocente, " +
				"		  compl.ID_COMPL_DOCENTE_MINTER_DINTER, " +
				"		  compl.DT_FIM_TITULO, " +
				"		  compl.DS_BOLSA_PRODUTIVIDADE, " +
				"		  area.ID_AREA_CONHECIMENTO, " +
				"		  area.NM_AREA_CONHECIMENTO, " +
				"		  grau.ID_GRAU_ACADEMICO, " +
				"		  grau.NM_GRAU_ACADEMICO, " +
				"		  ies.ID_INSTITUICAO_ENSINO as idIesTitulo, " +
				"		  ies.SG_INSTITUICAO_ENSINO as sgiesTitulo, " +
				"		  pessoaIes.NM_PESSOA as nmIesTitulo, " +
				"		  pais.ID_PAIS, " +
				"		  pais.NM_PAIS, " +
				"		  categoria.ID_CATEGORIA_DOCENTE, " +
				"		  categoria.NM_CATEGORIA_DOCENTE " +
				" FROM PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD " +
				"	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
				"	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesMD ON iesMD.ID_INSTITUICAO_ENSINO = docenteMD.id_instituicao_ensino " +
				"	JOIN CORPORATIVO.PESSOA pessoaIesMD ON pessoaIesMD.ID_PESSOA = iesMD.ID_INSTITUICAO_ENSINO " +
				"	LEFT JOIN PPG_MINTER_DINTER.COMPL_DOCENTE_MINTER_DINTER compl ON compl.ID_DOCENTE_MINTER_DINTER = docenteMD.ID_DOCENTE_MINTER_DINTER " +
				"	LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = compl.ID_AREA_CONHECIMENTO_TITULO " +
				"	LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = compl.ID_GRAU_ACADEMICO_TITULO " +
				"	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = compl.ID_IES_TITULO " +
				"	LEFT JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"	LEFT JOIN CORPORATIVO.PAIS pais ON pais.ID_PAIS = compl.ID_PAIS_TITULO " +
				"	LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = compl.ID_CATEGORIA_DOCENTE " +
				" WHERE docenteMD.ID_DOCENTE_MINTER_DINTER = :idDocenteMD " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDocenteMD", idDocente);
		
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista){
			int i = 0;
			DocenteMinterDinter docente = new DocenteMinterDinter();
			
			docente.setId(((BigDecimal) obj[i++]).longValue());
			if (obj[i] != null)
				docente.setIdDocente(((BigDecimal) obj[i++] ).longValue());
			else
				i++;
			docente.setQtHorasIes(((BigDecimal) obj[i++]).longValue());
			docente.setQtHorasPrograma(((BigDecimal) obj[i++]).longValue());
			docente.setDocenteIesPromotora(parseBoolean(obj[i++]));
			docente.setIes(new InstituicaoEnsino(parseLong(obj[i++])));
			docente.getIes().setSgInstituicaoEnsino(parseString(obj[i++]));
			docente.getIes().setNmPessoa(parseString(obj[i++]));
			docente.setPessoaFisica(new PessoaFisica());
			docente.getPessoaFisica().setId(((BigDecimal) obj[i++]).longValue());
			docente.getPessoaFisica().setNmPessoa((String) obj[i++]);
			if (obj[i] != null) {
				docente.setComplemento(new ComplementoDocenteMinterDinter());
				docente.getComplemento().setId(parseLong(obj[i++]));
				docente.getComplemento().setDataTitulo(parseDate(obj[i++]));
				docente.getComplemento().setBolsaProdutividade(parseString(obj[i++]));
				docente.getComplemento().setAreaTitulo(new AreaConhecimento(parseLong(obj[i++])));
				docente.getComplemento().getAreaTitulo().setNome(parseString(obj[i++]));
				docente.getComplemento().setGrauTitulo(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
				docente.getComplemento().setInstituicaoTitulo(new InstituicaoEnsino(parseLong(obj[i++])));
				docente.getComplemento().getInstituicaoTitulo().setSgInstituicaoEnsino(parseString(obj[i++]));
				docente.getComplemento().getInstituicaoTitulo().setNmPessoa(parseString(obj[i++]));
				docente.getComplemento().setPaisTitulo(new Pais(parseLong(obj[i++])));
				docente.getComplemento().getPaisTitulo().setNmPais(parseString(obj[i++]));
				docente.getComplemento().setCategoria(new CategoriaDocente(parseLong(obj[i++])));
				docente.getComplemento().getCategoria().setDenominacao(parseString(obj[i++]));
			}
			
			return docente;
			
		}
		
		return null;
		
	}
}
