package br.gov.capes.corporativo.dao;

import java.util.Date;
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
import br.gov.capes.corporativo.dominio.VinculoEmprego;

/**
 * DAO responsável em centralizar as consultas referentes ao Vínculo de Emprego
 * 
 * @author Thiago Adelino
 *
 */
public class VinculoEmpregoDao extends GenericDao{
	
	/**
	 * Retorna o {@link VinculoEmprego} baseado no relacionamento pessoa e programa
	 * 
	 * @param idRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public VinculoEmprego findByRelPessoaPrograma(long idRelacionamento, long idPrograma){
		
		String hql = 	" SELECT vinculo.id, vinculo.dataInicio, vinculo.dataFim, " +
						" vinculo.cargaHorariaSemanal, vinculo.inProfessorSubstituto, vinculo.inServidorPublico, " +
						" vinculo.inServidorAtivo, vinculo.tipoVinculo, vinculo.tipoRegimeTrabalho, pessoa.nmPessoa " +
						" FROM VinculoEmprego vinculo " +
						" JOIN vinculo.relacionamentoPessoa rel " +
						" JOIN rel.superPapel superpapel " +
						" JOIN superpapel.pessoa pessoa  " +
						" WHERE vinculo.idPrograma = :idPrograma " +
						" AND vinculo.relacionamentoPessoa.id = :idRelacionamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("idPrograma", idPrograma);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			VinculoEmprego v = new VinculoEmprego();
			
			v.setId((Long)obj[i++]);
			v.setDataInicio((Date)obj[i++]);
			v.setDataFim((Date)obj[i++]);
			v.setCargaHorariaSemanal((String)obj[i++]);
			v.setInProfessorSubstituto((Character)obj[i++]);
			v.setInServidorPublico((Character)obj[i++]);
			v.setInServidorAtivo((Character)obj[i++]);
			v.setTipoVinculo((Character)obj[i++]);
			v.setTipoRegimeTrabalho((Character)obj[i++]);
			
			v.setRelacionamentoPessoa(new RelacionamentoPessoa(idRelacionamento));
			v.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa());
			v.getRelacionamentoPessoa().getSuperPapel().setPessoa(new InstituicaoEnsino());
			v.setIdPrograma(idPrograma);
			
			v.getRelacionamentoPessoa().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			return v;
		}
		
		return null;
	}
	
	/**
	 * Retorna os {@link VinculoEmprego} baseado nos relacionamento pessoa e programa
	 * 
	 * @param idsRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, VinculoEmprego> findByRelacionamentosPrograma(List<Long> idsRelacionamento, long idPrograma){
		
		String sql = 	" SELECT DISTINCT vinculo.id_vinculo_emprego, " +
						" vinculo.dt_admissao, vinculo.dt_desligamento, " +
						" vinculo.tp_vinculo, vinculo.tp_regime_trabalho, " +
						" relacionamento.id_relacionamento, " +
						" pessoa.nm_pessoa as nm_docente, pessoa_ies.nm_pessoa as nm_ies " +
						
						" FROM corporativo.vinculo_emprego vinculo " +
						" JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.id_relacionamento = vinculo.id_relacionamento " +
						" JOIN corporativo.papel_pessoa subpapel ON subpapel.id_papel_pessoa = relacionamento.id_sub_papel " +
						" JOIN corporativo.papel_pessoa superpapel ON superpapel.id_papel_pessoa = relacionamento.id_super_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = superpapel.id_pessoa " +
						
						" WHERE vinculo.id_programa_snpg = :idPrograma ";
		
		if(isNotEmpty(idsRelacionamento)){
			sql += " AND " + SQLUtil.gerarStringIn("relacionamento.id_relacionamento", idsRelacionamento);
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<Long, VinculoEmprego> mapaVinculos = new HashMap<Long, VinculoEmprego>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			VinculoEmprego v = new VinculoEmprego();
			
			v.setId(parseLong(obj[i++]));
			v.setDataInicio((Date)obj[i++]);
			v.setDataFim((Date)obj[i++]);
			v.setTipoVinculo((Character)obj[i++]);
			v.setTipoRegimeTrabalho((Character)obj[i++]);
			v.setIdPrograma(idPrograma);
			
			v.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[i++])));
			
			v.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			v.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
			v.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			v.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa());
			v.getRelacionamentoPessoa().getSuperPapel().setPessoa(new InstituicaoEnsino());
			v.getRelacionamentoPessoa().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			mapaVinculos.put(v.getRelacionamentoPessoa().getId(), v);
		}
		
		return mapaVinculos;
	}
}
