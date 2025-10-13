package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteBolsaDeclaratoria;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;

public class DiscenteBolsaDeclaratoriaDao extends GenericDao {
	

	public List<DiscenteBolsaDeclaratoria> findBolsasByDiscente(long idDiscente) {
		
		String sql = "SELECT bolsa.ID_DISCENTE_BOLSA_DECLARATORIA,  " + 
					" bolsa.CS_SITUACAO_BOLSA, " + 
					" bolsa.DT_INICIO_BOLSA, " + 
					" bolsa.DT_FIM_BOLSA, " + 
					" bolsa.DT_SITUACAO, " +
					" bolsa.id_relacionamento, " +
					" pessoa.NM_PESSOA, " + 
					" ir.DS_IDENTIFICADOR_REGISTRADO, " +
					" ir.ID_TIPO_IDENTIFICADOR " +
					" FROM PPG_ONLINE.DISCENTE_BOLSA_DECLARATORIA bolsa " + 
					" INNER JOIN ppg_online.agencia_fomento_programa pf ON pf.ID_PROGRAMA_FINANCIADOR = bolsa.ID_PROGRAMA_FINANCIADOR " + 
					" INNER JOIN ppg_gestao.agencia_fomento financiador ON financiador.ID_AGENCIA_FOMENTO = pf.ID_AGENCIA_FOMENTO " + 
					" INNER JOIN corporativo.papel_pessoa papelPessoa ON papelPessoa.ID_PAPEL_PESSOA = financiador.ID_AGENCIA_FOMENTO " + 
					" INNER JOIN corporativo.pessoa pessoa ON pessoa.ID_PESSOA = papelPessoa.ID_PESSOA " + 
					" LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoa.ID_PESSOA " + 
					" WHERE bolsa.ID_DISCENTE = :idDiscente " +
					" AND ir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																				 TipoIdentificadorRegistrado.CPF, 
																				 TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																				 TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		List<DiscenteBolsaDeclaratoria> bolsas = new ArrayList<>();
		
		List<Object[]> list = q.getResultList();
		
		for(Object[] obj : list) {
			int i = 0;
			
			DiscenteBolsaDeclaratoria bd = new DiscenteBolsaDeclaratoria();
			bd.setId(parseLong(obj[i++]));
			bd.setSituacaoBolsa(parseCharacter(obj[i++]));
			bd.setDtInicioBolsa(parseDate(obj[i++]));
			bd.setDtFimBolsa(parseDate(obj[i++]));
			bd.setDtSituacaoBolsa(parseDate(obj[i++]));
			
			bd.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			bd.getRelacionamento().setSuperPapel(new PapelPessoa());
			bd.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
			bd.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			bd.getRelacionamento().getSuperPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			bd.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			bd.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			
			bolsas.add(bd);
			
		}
		
		return bolsas;
	}
	
	public List<DiscenteBolsaDeclaratoria> findBolsasByDiscenteToView(long idDiscente) {
		
		String sql = "SELECT bolsa.ID_DISCENTE_BOLSA_DECLARATORIA,  " + 
					" bolsa.CS_SITUACAO_BOLSA, " + 
					" bolsa.DT_INICIO_BOLSA, " + 
					" bolsa.DT_FIM_BOLSA, " + 
					" bolsa.DT_SITUACAO, " +
					" bolsa.id_relacionamento, " +
					" pessoa.NM_PESSOA, " + 
					" pf.ID_AGENCIA_FOMENTO, " +
					" ir.DS_IDENTIFICADOR_REGISTRADO, " +
					" tipoId.ds_tipo_identificador, " +
					" discente.id_discente,  " +
					" ies.sg_instituicao_ensino, " +
					" grau.nm_grau_academico " +
					
					" FROM PPG_ONLINE.DISCENTE_BOLSA_DECLARATORIA bolsa " + 
					" INNER JOIN ppg_online.discente discente ON discente.ID_DISCENTE = bolsa.ID_DISCENTE " +
					" INNER JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
					" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
					" JOIN corporativo.instituicao_ensino ies ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
					
					" INNER JOIN ppg_online.agencia_fomento_programa pf ON pf.ID_PROGRAMA_FINANCIADOR = bolsa.ID_PROGRAMA_FINANCIADOR " + 
					" INNER JOIN ppg_gestao.agencia_fomento financiador ON financiador.ID_AGENCIA_FOMENTO = pf.ID_AGENCIA_FOMENTO " + 
					" INNER JOIN corporativo.papel_pessoa papelPessoa ON papelPessoa.ID_PAPEL_PESSOA = financiador.ID_AGENCIA_FOMENTO " + 
					" INNER JOIN corporativo.pessoa pessoa ON pessoa.ID_PESSOA = papelPessoa.ID_PESSOA " + 
					" LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoa.ID_PESSOA " + 
					" LEFT JOIN CORPORATIVO.tipo_identificador_registrado tipoId ON tipoId.ID_TIPO_IDENTIFICADOR = ir.ID_TIPO_IDENTIFICADOR " +
					" WHERE bolsa.ID_DISCENTE = :idDiscente " +
					" AND ir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																				 TipoIdentificadorRegistrado.CPF, 
																				 TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																				 TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		List<DiscenteBolsaDeclaratoria> bolsas = new ArrayList<>();
		
		List<Object[]> list = q.getResultList();
		
		for(Object[] obj : list) {
			int i = 0;
			
			DiscenteBolsaDeclaratoria bd = new DiscenteBolsaDeclaratoria();
			bd.setId(parseLong(obj[i++]));
			bd.setSituacaoBolsa(parseCharacter(obj[i++]));
			bd.setDtInicioBolsa(parseDate(obj[i++]));
			bd.setDtFimBolsa(parseDate(obj[i++]));
			bd.setDtSituacaoBolsa(parseDate(obj[i++]));
			
			bd.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			bd.getRelacionamento().setSuperPapel(new PapelPessoa());
			bd.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
			bd.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			bd.setProgramaFinanciador(new ProgramaFinanciador());
			bd.getProgramaFinanciador().setId(parseLong(obj[i++]));
			bd.getProgramaFinanciador().setFinanciador(new Financiador());
			bd.getProgramaFinanciador().getFinanciador().setPessoa(new PessoaFisica());
			bd.getProgramaFinanciador().getFinanciador().getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			bd.getProgramaFinanciador().getFinanciador().getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado());
			bd.getProgramaFinanciador().getFinanciador().getPessoa().getTipoIdentificador().setDsTipoIdentificador(parseString(obj[i++]));
			
			bd.setDiscente(new Discente(parseLong(obj[i++])));
			bd.getDiscente().setAssociacaoIesDiscenteAtual(new DiscenteIes());
			bd.getDiscente().getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino());
			bd.getDiscente().getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			
			bd.getDiscente().setGrauAcademico(new GrauAcademico());
			bd.getDiscente().getGrauAcademico().setNome(parseString(obj[i++]));
			
			
			bolsas.add(bd);
			
		}
		
		return bolsas;
	}
}
