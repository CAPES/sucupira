package br.gov.capes.sucupira.indicadores.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dominio.AcessoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;

/**
 * Responsável realizar as consultas que diz respeito aos acessos das glosas de produções.
 *
 * @author Alysson Lima
 *
 */
public class AcessoGlosaDao extends GenericDao{

	
	public Map<Long, List<Long>> findAcessosExistentes(FaseEventoGlosaArea fase, List<Long> idsConsultores){
		
		String sql = 
				" SELECT ACESSO.ID_RELACIONAMENTO, ACESSO.ID_PROGRAMA " +
				" FROM ppg_painel_indicadores.acesso_glosa acesso " +
				" WHERE ACESSO.ID_FASE_EVENTO_GLOSA_AREA = :idFaseEvento " +
				" AND " + SQLUtil.gerarStringIn("ACESSO.ID_RELACIONAMENTO", idsConsultores);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFaseEvento", fase.getId());
		
		Map<Long, List<Long>> acessos = new HashMap<Long, List<Long>>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			Long idConsultor = parseLong(obj[i++]);
			Long idPrograma = parseLong(obj[i++]);
			
			if(acessos.containsKey(idConsultor)){
				if(!acessos.get(idConsultor).contains(idPrograma))
					acessos.get(idConsultor).add(idPrograma);
			} else {
				acessos.put(idConsultor, new ArrayList<Long>());
				acessos.get(idConsultor).add(idPrograma);
			}
		}		
		
		return acessos;
	}
	
	public List<AcessoGlosa> findByFase(FaseEventoGlosaArea fase){
		String sql = 
				" SELECT ACESSO.ID_ACESSO_GLOSA, ACESSO.ID_FASE_EVENTO_GLOSA_AREA, programa.ID_PROGRAMA, programa.NM_PROGRAMA, " +
				" programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
				" REL.ID_RELACIONAMENTO, PAPEL.ID_PAPEL_PESSOA, PESSOA.ID_PESSOA, PESSOA.NM_PESSOA as nomeConsultor " +
				
				" FROM ppg_painel_indicadores.acesso_glosa acesso " +
				" INNER JOIN ppg_gestao.PROGRAMA_PPG programa ON PROGRAMA.ID_PROGRAMA = ACESSO.ID_PROGRAMA " +
				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				" INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
				" INNER	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				" INNER JOIN corporativo.relacionamento_pessoa rel ON REL.ID_RELACIONAMENTO = ACESSO.ID_RELACIONAMENTO " +
				" INNER JOIN CORPORATIVO.PAPEL_PESSOA papel ON PAPEL.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL " +
				" INNER JOIN CORPORATIVO.PESSOA pessoa ON PESSOA.ID_PESSOA = PAPEL.ID_PESSOA " +
				" WHERE acesso.ID_FASE_EVENTO_GLOSA_AREA = :idFase ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFase", fase.getId());
		
		@SuppressWarnings("unchecked")
		List<AcessoGlosa> acessos = new ArrayList<AcessoGlosa>();
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj: lista){
			int i = 0;
			AcessoGlosa acesso = new AcessoGlosa();
			acesso.setId(parseLong(obj[i++]));
			acesso.setFaseEvento(new FaseEventoGlosaArea());
			acesso.getFaseEvento().setId(parseLong(obj[i++]));
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			programa.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			programa.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			programa.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			RelacionamentoPessoa rp = new RelacionamentoPessoa(parseLong(obj[i++]));
			rp.setSubPapel(new PapelPessoa());
			rp.getSubPapel().setPessoa(new PessoaFisica());
			rp.getSubPapel().setId(parseLong(obj[i++]));
			rp.getSubPapel().getPessoa().setId(parseLong(obj[i++]));
			rp.getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			acesso.setPrograma(programa);
			acesso.setConsultor(rp);
			
			acessos.add(acesso);
		}
		
		return acessos;
	}
	
	public List<AcessoGlosa> findExistentesRemover(FaseEventoGlosaArea fase, long idConsultor, List<Long> idsPrograma){
		String hql = 
				" SELECT acesso " +
				" FROM AcessoGlosa acesso " +
				" WHERE acesso.faseEvento.id = :idFase " +
				" AND acesso.consultor.id = :idConsultor" +
				" AND " + SQLUtil.gerarStringIn("acesso.programa.id", idsPrograma);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFase", fase.getId());
		q.setParameter("idConsultor", idConsultor);
		
		@SuppressWarnings("unchecked")
		List<AcessoGlosa> acessos = (List<AcessoGlosa>)q.getResultList();
		
		return acessos;
	}
	
}
