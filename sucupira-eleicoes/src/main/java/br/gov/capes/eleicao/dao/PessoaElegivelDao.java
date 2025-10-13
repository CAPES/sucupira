package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dominio.DadosPessoaElegivel;
import br.gov.capes.eleicao.dominio.Elegivel;

/**
 * Responsável por realizar as consultas que diz respeito aos elegíveis.
 * 
 * @author Thalisson Muriel
 *
 */
public class PessoaElegivelDao extends GenericDao{
	
	/**
	 * Responsável por recuperar os eventos de um determinado eleitor.
	 * 
	 * @param idEleitor
	 * @return
	 */
	public List<Elegivel> findByEventoNomePessoa(long idEvento, String nome){
		String sql = "SELECT DISTINCT elegivel.id_pessoa_elegivel, pessoa.id_pessoa, pessoa.nm_pessoa, " +
				"pessoa.ds_identificador_registrado, relPessoa.id_relacionamento, docente.id_docente, " +
				"categoria.nm_categoria_docente, programa.id_programa, programa.nm_programa, " +
				"programa.cd_programa_ppg, pessoaIes.nm_pessoa AS nomeIes " +
				"FROM ppg_eleicao.pessoa_elegivel elegivel " +
				"JOIN ppg_eleicao.evento_indicacao evento " +
				"	ON elegivel.id_evento_indicacao = evento.id_evento_indicacao " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = elegivel.id_pessoa_fisica " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN ppg_online.docente docente " +
				"	ON relPessoa.id_relacionamento = docente.id_relacionamento " +
				"JOIN ppg_online.docente_categoria dc " +
				"	ON dc.id_docente = docente.id_docente " +
				"JOIN ppg_online.categoria_docente categoria " +
				"	ON dc.id_categoria_docente = categoria.id_categoria_docente " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON programaIes.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON programa.id_programa = programaIes.id_programa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON pessoaIes.id_pessoa = programaIes.id_instituicao_ensino " +
				"WHERE elegivel.in_ativo = :ativo " +
				"AND (dc.dt_fim IS NULL OR dc.dt_fim >= :dataAtual) " +
				"AND evento.id_evento_indicacao = :idEvento " +
				"AND ( UPPER(pessoa.nm_pessoa) LIKE UPPER(:nome) OR  pessoa.ds_identificador_registrado = (:cpf)) " +
				"ORDER BY pessoa.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		q.setParameter("idEvento", idEvento);
		q.setParameter("nome", "%"+nome.trim()+"%");
		q.setParameter("cpf", nome.trim());
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Elegivel> elegiveis = new ArrayList<Elegivel>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Elegivel elegivel = new Elegivel();
			elegivel.inicializaDados();
			elegivel.setDados(new DadosPessoaElegivel());
			
			elegivel.setId(parseLong(obj[i++]));
			elegivel.getPessoa().setId(parseLong(obj[i++]));
			elegivel.getPessoa().setNmPessoa(parseString(obj[i++]));
			elegivel.getDados().setIdentificador(parseString(obj[i++]));
			elegivel.getDados().getRelacionamento().setId(parseLong(obj[i++]));
			elegivel.getDados().getDocente().setId(parseLong(obj[i++]));
			elegivel.getDados().setCategoriaDocente(parseString(obj[i++]));
			elegivel.getDados().getPrograma().setId(parseLong(obj[i++]));
			elegivel.getDados().getPrograma().setNome(parseString(obj[i++]));
			elegivel.getDados().getPrograma().setCodigo(parseString(obj[i++]));
			elegivel.getDados().getIes().setNmPessoa(parseString(obj[i++]));
			
			elegiveis.add(elegivel);
		}
		
		return elegiveis;
	}
	
	public Elegivel findByEventoDocente(long idEvento, long idDocente){
		String sql = "SELECT DISTINCT elegivel.id_pessoa_elegivel, pessoa.id_pessoa, pessoa.nm_pessoa, " +
				"pessoa.ds_identificador_registrado, relPessoa.id_relacionamento, docente.id_docente, " +
				"categoria.nm_categoria_docente, programa.id_programa, programa.nm_programa, " +
				"programa.cd_programa_ppg, pessoaIes.nm_pessoa AS nomeIes " +
				"FROM ppg_eleicao.pessoa_elegivel elegivel " +
				"JOIN ppg_eleicao.evento_indicacao evento " +
				"	ON elegivel.id_evento_indicacao = evento.id_evento_indicacao " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = elegivel.id_pessoa_fisica " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN ppg_online.docente docente " +
				"	ON relPessoa.id_relacionamento = docente.id_relacionamento " +
				"JOIN ppg_online.docente_categoria dc " +
				"	ON dc.id_docente = docente.id_docente " +
				"JOIN ppg_online.categoria_docente categoria " +
				"	ON dc.id_categoria_docente = categoria.id_categoria_docente " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON programaIes.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON programa.id_programa = programaIes.id_programa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON pessoaIes.id_pessoa = programaIes.id_instituicao_ensino " +
				"WHERE evento.id_evento_indicacao = :idEvento " +
				"AND (dc.dt_fim IS NULL OR dc.dt_fim >= :dataAtual) " +
				"AND docente.id_docente = :idDocente " +
				"ORDER BY pessoa.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		q.setParameter("idDocente", idDocente);
		
		Object[] obj = (Object[]) q.getSingleResult();
		
		int i = 0;
		
		Elegivel elegivel = new Elegivel();
		elegivel.inicializaDados();
		elegivel.setDados(new DadosPessoaElegivel());
		
		elegivel.setId(parseLong(obj[i++]));
		elegivel.getPessoa().setId(parseLong(obj[i++]));
		elegivel.getPessoa().setNmPessoa(parseString(obj[i++]));
		elegivel.getDados().setIdentificador(parseString(obj[i++]));
		elegivel.getDados().getRelacionamento().setId(parseLong(obj[i++]));
		elegivel.getDados().getDocente().setId(parseLong(obj[i++]));
		elegivel.getDados().setCategoriaDocente(parseString(obj[i++]));
		elegivel.getDados().getPrograma().setId(parseLong(obj[i++]));
		elegivel.getDados().getPrograma().setNome(parseString(obj[i++]));
		elegivel.getDados().getPrograma().setCodigo(parseString(obj[i++]));
		elegivel.getDados().getIes().setNmPessoa(parseString(obj[i++]));
		
		return elegivel;
	}
	
	public Map<Long, Elegivel> findByEventoDocentes(long idEvento, List<Long> idsDocentes){
		String sql = "SELECT DISTINCT elegivel.id_pessoa_elegivel, pessoa.id_pessoa, pessoa.nm_pessoa, " +
				"pessoa.ds_identificador_registrado, relPessoa.id_relacionamento, docente.id_docente, " +
				"categoria.nm_categoria_docente, programa.id_programa, programa.nm_programa, " +
				"programa.cd_programa_ppg, pessoaIes.nm_pessoa AS nomeIes " +
				"FROM ppg_eleicao.pessoa_elegivel elegivel " +
				"JOIN ppg_eleicao.evento_indicacao evento " +
				"	ON elegivel.id_evento_indicacao = evento.id_evento_indicacao " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = elegivel.id_pessoa_fisica " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN ppg_online.docente docente " +
				"	ON relPessoa.id_relacionamento = docente.id_relacionamento " +
				"JOIN ppg_online.docente_categoria dc " +
				"	ON dc.id_docente = docente.id_docente " +
				"JOIN ppg_online.categoria_docente categoria " +
				"	ON dc.id_categoria_docente = categoria.id_categoria_docente " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON programaIes.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON programa.id_programa = programaIes.id_programa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON pessoaIes.id_pessoa = programaIes.id_instituicao_ensino " +
				"WHERE evento.id_evento_indicacao = :idEvento " +
				"AND (dc.dt_fim IS NULL OR dc.dt_fim >= :dataAtual) " +
				"AND " + SQLUtil.gerarStringIn("docente.id_docente", idsDocentes) +
				"ORDER BY pessoa.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Elegivel> mapaElegiveis = new HashMap<Long, Elegivel>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Elegivel elegivel = new Elegivel();
			elegivel.inicializaDados();
			elegivel.setDados(new DadosPessoaElegivel());
			
			elegivel.setId(parseLong(obj[i++]));
			elegivel.getPessoa().setId(parseLong(obj[i++]));
			elegivel.getPessoa().setNmPessoa(parseString(obj[i++]));
			elegivel.getDados().setIdentificador(parseString(obj[i++]));
			elegivel.getDados().getRelacionamento().setId(parseLong(obj[i++]));
			elegivel.getDados().getDocente().setId(parseLong(obj[i++]));
			elegivel.getDados().setCategoriaDocente(parseString(obj[i++]));
			elegivel.getDados().getPrograma().setId(parseLong(obj[i++]));
			elegivel.getDados().getPrograma().setNome(parseString(obj[i++]));
			elegivel.getDados().getPrograma().setCodigo(parseString(obj[i++]));
			elegivel.getDados().getIes().setNmPessoa(parseString(obj[i++]));
			
			mapaElegiveis.put(elegivel.getId(), elegivel);
		}
		
		return mapaElegiveis;
	}
	
	public List<Elegivel>findAllByEvento(long idEvento, PaginacaoListagem paginacao){
		
		String select = " SELECT elegivel.ID_PESSOA_ELEGIVEL, elegivel.ID_PESSOA_FISICA, pessoa.NM_PESSOA, pessoa.DS_IDENTIFICADOR_REGISTRADO ";
		String sql = " FROM PPG_ELEICAO.PESSOA_ELEGIVEL elegivel " +
					 " JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = elegivel.ID_PESSOA_FISICA " +
					 " WHERE elegivel.ID_EVENTO_INDICACAO = :idEvento " + 
					 " AND elegivel.IN_ATIVO = :ativo " +
					 " ORDER BY pessoa.NM_PESSOA ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("ativo", Boolean.TRUE);
				
		if (paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count( distinct elegivel.ID_PESSOA_FISICA)  " + sql);	
			count.setParameter("idEvento", idEvento);
			count.setParameter("ativo", Boolean.TRUE);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Elegivel> elegiveis = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			Elegivel e = new Elegivel();
			int i = 0;
			
			e.setId(parseLong(obj[i++]));
			e.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			e.getPessoa().setNmPessoa(parseString(obj[i++]));
			e.getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			
			elegiveis.add(e);
			
		}
		
		return elegiveis;
	}
	
}