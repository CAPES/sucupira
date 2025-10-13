package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.PeriodoAvaliacaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * DAO responsável por cuidar das consultas de formularios de programa
 * @author Jusabe Samuel
 *
 */
public class FormularioMetadadoProgramaDao extends FormularioMetadadoProgramaPersistDao{

	/**
	 * Retorna todos os registros do formulário de produção
	 * @return
	 */
	public List<FormularioMetadadoPrograma> findGeral(int anoBase, long idEvento, boolean considerarModalidade, Long idModalidade, boolean considerarEmRede, boolean emRede, 
			boolean considerarProgramaFormacao, boolean programaFormacao, PaginacaoListagem paginacao){
		
		String select = " SELECT form.id, form.nome, form.anoBase, form.emRede, form.programaFormacao, form.avancado, " +
						"		 evento.id, evento.denominacao, modalidade.id, modalidade.nome, form.idPeriodoAvaliacao ";
		
		String hql = 	" FROM FormularioMetadadoPrograma form " +
						" JOIN form.evento evento " +
						" LEFT JOIN form.modalidade modalidade" +
						" WHERE form.dhExclusao IS NULL ";
		
		if (considerarProgramaFormacao)
			hql += " AND form.programaFormacao = :programaFormacao ";
		if (considerarEmRede)
			hql += " AND form.emRede = :emRede ";
		if(isNotEmpty(anoBase))
			hql += " AND form.anoBase = :anoBase ";
		if(idEvento > 0)
			hql += " AND evento.id = :idEvento ";
		if(considerarModalidade){
			if (idModalidade == null)
				hql += " AND modalidade.id IS NULL ";
			else
				hql += " AND modalidade.id = :idModalidade ";
		}
		
		hql += " ORDER BY form.anoBase DESC, form.nome ";
				
		Query q = getEntityManager().createQuery(select + hql);
		
		if (considerarProgramaFormacao)
			q.setParameter("programaFormacao", programaFormacao);
		if (considerarEmRede)
			q.setParameter("emRede", emRede);
		if(isNotEmpty(anoBase))
			q.setParameter("anoBase", anoBase);
		if(idEvento > 0)
			q.setParameter("idEvento", idEvento);
		if(considerarModalidade && idModalidade != null)
			q.setParameter("idModalidade", idModalidade);
			
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT form.id) " + hql);
			
			if (considerarProgramaFormacao)
				count.setParameter("programaFormacao", programaFormacao);
			if (considerarEmRede)
				count.setParameter("emRede", emRede);
			if(isNotEmpty(anoBase))
				count.setParameter("anoBase", anoBase);
			if(idEvento > 0)
				count.setParameter("idEvento", idEvento);
			if(considerarModalidade && idModalidade != null)
				count.setParameter("idModalidade", idModalidade);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<FormularioMetadadoPrograma> forms = new ArrayList<FormularioMetadadoPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			FormularioMetadadoPrograma f = new FormularioMetadadoPrograma();
			f.setId((Long)obj[i++]);
			f.setNome((String)obj[i++]);
			f.setAnoBase((Integer)obj[i++]);
			f.setEmRede(parseBoolean(obj[i++]));
			f.setProgramaFormacao(parseBoolean(obj[i++]));
			f.setAvancado(parseBoolean(obj[i++]));
			f.setEvento(new Evento((Long)obj[i++]));
			f.getEvento().setDenominacao((String)obj[i++]);
			
			if (ValidatorUtil.isNotEmpty(obj[i])){
				f.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
				f.getModalidade().setNome(parseString(obj[i++]));
			}
			f.setIdPeriodoAvaliacao(parseLong(obj[i++]));
			
			forms.add(f);
		}

		return forms;
	}
	
	public List<FormularioMetadadoPrograma> findByPeriodo(FormularioMetadadoPrograma formulario){
		
		String sql = " SELECT formulario.ID_FORM_METADADOS_PROGRAMA, formulario.NM_FORM_METADADOS_PROGRAMA, formulario.AN_BASE " +
				 " FROM PPG_ONLINE.FORM_METADADOS_PROGRAMA formulario " +
				 " WHERE formulario.DH_EXCLUSAO IS NULL " +
				 " AND formulario.id_evento = :idEvento " +
				 " AND formulario.in_programa_formacao = :isProgramaFormacao AND formulario.an_base = :anoBase " +
				 " AND formulario.id_programa_modalidade = :idModalidade  AND formulario.id_periodo_avaliacao = :idPeriodo " +
				 " AND formulario.in_em_rede = :isEmRede " +
				 " ORDER BY formulario.AN_BASE DESC";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", formulario.getEvento().getId());
		q.setParameter("anoBase", formulario.getAnoBase());
		q.setParameter("isProgramaFormacao", formulario.isProgramaFormacao());
		q.setParameter("idModalidade", formulario.getModalidade().getId());
		q.setParameter("isEmRede", formulario.isEmRede());
		q.setParameter("idPeriodo", formulario.getPeriodoAvaliacao().getId());
			
		List<FormularioMetadadoPrograma> forms = new ArrayList<FormularioMetadadoPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			FormularioMetadadoPrograma f = new FormularioMetadadoPrograma();
			f.setId(parseLong(obj[i++]));
			f.setNome(parseString(obj[i++]));
			f.setAnoBase(parseInteger(obj[i++]));
			
			forms.add(f);
		}
	
		return forms;
	}

	/**
	 * Busca o formulário com metadados e detalhes dado um identificador válido
	 * @param idFormulario
	 * @return
	 */
	public FormularioMetadadoPrograma findProjetadoById(long idFormulario){
		return findProjetado(idFormulario, 0, 0, 0, false, null, false, false, false, false);
	}
	
	/**
	 * Busca o formulário de cursos novos com metadados e detalhes
	 * @return
	 */
	public FormularioMetadadoPrograma findProjetadoCursosNovos(){
		return findProjetado(0, FormularioMetadadoPrograma.TODOS_ANOS, 0, Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO, true, null, true, false, true, false);
	}
	
	/**
	 * Busca o formulário de análise de mérito com metadados e detalhes dado o evento correspondente
	 * @param idEvento
	 * @return
	 */
	public FormularioMetadadoPrograma findProjetadoAnaliseMerito(long idEvento){
		return findProjetado(0, FormularioMetadadoPrograma.TODOS_ANOS, 0, idEvento, true, null, true, false, true, false);
	}
	
	/**
	 * Busca o formulário de programa com metadados e detalhes dado ano base, modalidade, informação de rede e programa de formação
	 * @param anoBase
	 * @param idModalidade
	 * @param emRede
	 * @param programaFormacao
	 * @return
	 */
	public FormularioMetadadoPrograma findProjetadoColetaOnline(int anoBase, long idPeriodo, long idModalidade, boolean emRede, boolean programaFormacao){
		return findProjetado(0, anoBase, idPeriodo, Evento.COLETA_INFORMACAO, true, idModalidade, true, emRede, true, programaFormacao);
	}
	
	/**
	 * Busca o formulário inteiro de forma projetada
	 * @param idFormulario
	 * @return
	 */
	private FormularioMetadadoPrograma findProjetado(long idFormulario, int ano, long idPeriodo, long idEvento, boolean consideraModalidade, Long idModalidade, 
			boolean considerarEmRede, boolean emRede, boolean considerarProgramaFormacao, boolean programaFormacao) {
		
		String hql =	" SELECT DISTINCT form.id, form.nome, form.anoBase, form.dhCadastro, form.emRede, form.programaFormacao, " +
						" evento.id, evento.denominacao, modalidade.id, modalidade.nome, " +
						
						" COALESCE(metadado.id, 0), metadado.nmItemPropostaPrograma, metadado.textoAjuda, " +
						" metadado.nrOrdemApresentacao, metadado.dhInicio, metadado.formulario.id, " +
						
						" COALESCE(detalhe.id, 0), detalhe.nmDetalheMetadadoPrograma, detalhe.nrOrdemApresentacao, " +
						" detalhe.textoAjuda, detalhe.qtCaracteres, detalhe.inHabilitaConteudo, " +
						" detalhe.descricao, detalhe.metadadoPrograma.id, " +
						" detalhe.dhInicio, detalhe.tipoDado, form.quadrienal, form.avancado, form.idPeriodoAvaliacao " +
						
						" FROM FormularioMetadadoPrograma form " +
						" JOIN form.evento evento " +
						" LEFT JOIN form.modalidade modalidade " +
						" LEFT JOIN form.metadados metadado " +
						" LEFT JOIN metadado.detalhesMetadadoPrograma detalhe " +
						" LEFT JOIN metadado.itens itens " +
						" WHERE form.dhExclusao IS NULL " +
						" AND metadado.dhFim IS NULL " +
						" AND detalhe.dhFim IS NULL ";
		
		if(considerarProgramaFormacao)
			hql += " AND form.programaFormacao = :programaFormacao ";
		
		if(considerarEmRede)
			hql += " AND form.emRede = :emRede ";
		
		if(idFormulario > 0)
			hql += " AND form.id = :idFormulario ";
		
		if(ano != 0) {
			hql += 	" AND (form.anoBase = :ano " +
					" 	OR form.idPeriodoAvaliacao = (SELECT periodoCalendario.periodoAvaliacao.id " + 
					"			FROM PeriodoAvaliacaoCalendario periodoCalendario " + 
					"			JOIN periodoCalendario.calendarioEvento calendario " + 
					"			WHERE periodoCalendario.periodoAvaliacao.id = form.idPeriodoAvaliacao " + 
					"			AND calendario.anoBase = :ano) )";
		}
		
		if(idPeriodo != 0) {
			hql += " AND form.idPeriodoAvaliacao = :idPeriodo";
		}
		
		if(idEvento > 0)
			hql += " AND evento.id = :idEvento ";
		
		if (consideraModalidade){
			if(idModalidade != null)
				hql += " AND modalidade.id = :idModalidade ";
			else
				hql += " AND modalidade.id IS NULL ";
		}
		
		hql += " ORDER BY metadado.nrOrdemApresentacao, detalhe.nrOrdemApresentacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(considerarProgramaFormacao)
			q.setParameter("programaFormacao",programaFormacao);
		if (considerarEmRede)
			q.setParameter("emRede", emRede);
		if(idFormulario > 0)
			q.setParameter("idFormulario", idFormulario);
		if(ano != 0)
			q.setParameter("ano", ano);
		if(idEvento > 0)
			q.setParameter("idEvento", idEvento);
		if(consideraModalidade && idModalidade != null)
			q.setParameter("idModalidade", idModalidade);
		if(idPeriodo != 0) {
			q.setParameter("idPeriodo", idPeriodo);
		}
		
		FormularioMetadadoPrograma f = null;
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			if(f == null){
				f = new FormularioMetadadoPrograma();
				f.setEvento(new Evento());
				f.setId((Long)obj[i++]);
				f.setNome((String)obj[i++]);
				f.setAnoBase((Integer)obj[i++]);
				f.setDhCadastro((Date)obj[i++]);
				f.setEmRede(parseBoolean(obj[i++]));
				f.setProgramaFormacao(parseBoolean(obj[i++]));
				f.getEvento().setId((Long)obj[i++]);
				f.getEvento().setDenominacao((String)obj[i++]);
				
				if (ValidatorUtil.isNotEmpty(obj[i])){
					f.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
					f.getModalidade().setNome(parseString(obj[i++]));
				} else
					i+=2;
				
				f.setMetadados(new ArrayList<MetadadosPrograma>());
			}else{
				i+=10;
			}
			
			MetadadosPrograma m = new MetadadosPrograma();
			m.setFormulario(new FormularioMetadadoPrograma());
			m.setId((Long)obj[i++]);
			if(m.getId() > 0){
				
				m.setNmItemPropostaPrograma((String)obj[i++]);
				m.setTextoAjuda((String)obj[i++]);
				m.setNrOrdemApresentacao((Long)obj[i++]);
				m.setDhInicio((Date)obj[i++]);
				m.getFormulario().setId((Long)obj[i++]);
				
				int indexMetadado = f.getMetadados().indexOf(m);
				if(indexMetadado < 0){
					m.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
					f.getMetadados().add(m);
					indexMetadado = f.getMetadados().size() - 1;
				}
				
				DetalheMetadadoPrograma d = new DetalheMetadadoPrograma();
				d.setMetadadoPrograma(new MetadadosPrograma());
				d.setId((Long)obj[i++]);
				if(d.getId() > 0){
					
					d.setNmDetalheMetadadoPrograma((String)obj[i++]);
					d.setNrOrdemApresentacao((Long)obj[i++]);
					d.setTextoAjuda((String)obj[i++]);
					d.setQtCaracteres((Long)obj[i++]);
					d.setInHabilitaConteudo((Boolean)obj[i++]);
					d.setDescricao((String)obj[i++]);
					d.setPossuiInforAdicional(isNotEmpty(d.getDescricao()));
					d.getMetadadoPrograma().setId((Long)obj[i++]);
					d.setDhInicio((Date)obj[i++]);
					d.setTipoDado((String)obj[i++]);
					
					if(f.getMetadados().get(indexMetadado).getDetalhesMetadadoPrograma().indexOf(d) < 0)
						f.getMetadados().get(indexMetadado).getDetalhesMetadadoPrograma().add(d);
				}else
					i+=9;
			}
			Boolean quadrienal = parseBoolean(obj[i++]);
			if(quadrienal==null)
				quadrienal = new Boolean(false);
			
			f.setQuadrienal(quadrienal);
			Boolean avancado = parseBoolean(obj[i++]);
			if(avancado==null)
				avancado = new Boolean(false);
			
			f.setAvancado(avancado);
			f.setIdPeriodoAvaliacao(parseLong(obj[i++]));
		}
		
		return f;
	}
	/**
	 * Responsável por recuperar todos {@link ItemFormularioDinamico}
	 * 
	 * @return
	 */
	public List<ItemFormularioDinamico> findItens(long idFormulario){
		String hql = "SELECT distinct item " +
				"FROM ItemFormularioDinamico item " +
				"WHERE item.metadado.id = :idFormulario " +
				"	AND item.ativo = :ativo " +
				"	AND item.dataExclusao IS NULL " +
				"ORDER BY item.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFormulario", idFormulario);
		q.setParameter("ativo", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<ItemFormularioDinamico> itens = q.getResultList();
		
		/*for(ItemFormularioDinamico i : itens){
			if(i.getTipoDado().isAutocomplete())
				i.getListaValor().getListaValoresItemFormulario().iterator();
		}*/
		
		return itens;
	}
	public List<MetadadosPrograma> findMetadados(long idFormulario){
		String hql = "SELECT distinct metadados " +
				"FROM MetadadosPrograma metadados " +
				"WHERE metadados.formulario.id = :idFormulario " +
				"ORDER BY metadados.nrOrdemApresentacao";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFormulario", idFormulario);
		@SuppressWarnings("unchecked")
		List<MetadadosPrograma> itens = q.getResultList();
		return itens;
	}
	
	public PeriodoAvaliacaoAdapter findPeriodo (long idPeriodo){
		String sql = " SELECT periodo.ID_PERIODO_AVALIACAO, periodo.NM_PERIODO_AVALIACAO " +
					 " FROM PPG_AVALIACAO.PERIODO_AVALIACAO periodo  " +
					 " WHERE periodo.ID_PERIODO_AVALIACAO =  :idPeriodo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPeriodo", idPeriodo);
				
		List<Object[]> lista = q.getResultList();
		PeriodoAvaliacaoAdapter periodo = FacadeFabricaDominio.getFabricaGestao().newPeriodoAvaliacao();
		for (Object[] obj : lista){
			int i = 0;
			periodo.setId(parseLong(obj[i++]));
			//periodo.setNome(parseString(obj[i++]));
		}
		
		return periodo;
	}
	
	public List<FormularioMetadadoPrograma> findByPrograma (long idPrograma, PaginacaoListagem paginacao){
		String sql = " SELECT formulario.ID_FORM_METADADOS_PROGRAMA, formulario.NM_FORM_METADADOS_PROGRAMA, formulario.AN_BASE " +
					 " FROM PPG_ONLINE.FORM_METADADOS_PROGRAMA formulario " +
					 " WHERE formulario.DH_EXCLUSAO IS NULL " +
					 "	AND EXISTS ( " +
					 "		SELECT 1 " +
					 "		FROM PPG_ONLINE.CONTEUDO_METADADO conteudo " +
					 "			JOIN PPG_ONLINE.DETALHE_METADADO_PROGRAMA detalhe ON detalhe.ID_DETALHE_METADADO_PROGRAMA = conteudo.ID_DETALHE_METADADO " +
					 "			JOIN PPG_ONLINE.METADADOS_PROGRAMA metadado ON metadado.ID_METADADOS_PROGRAMA = detalhe.ID_METADADO_PROGRAMA " +
					 "		WHERE conteudo.ID_PROGRAMA = :idPrograma  " +
					 "			AND metadado.ID_FORM_METADADOS_PROGRAMA = formulario.ID_FORM_METADADOS_PROGRAMA " +
					 "	)" +
					 " ORDER BY formulario.AN_BASE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		if (paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<FormularioMetadadoPrograma> resultado = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FormularioMetadadoPrograma formulario = new FormularioMetadadoPrograma();
			formulario.setId(parseLong(obj[i++]));
			formulario.setNome(parseString(obj[i++]));
			formulario.setAnoBase(parseInteger(obj[i++]));
			
			resultado.add(formulario);
		}
		
		return resultado;
	}
	
	public List<FormularioMetadadoPrograma> findByEvento (long idEvento){
		String sql = " SELECT formulario.ID_FORM_METADADOS_PROGRAMA, formulario.NM_FORM_METADADOS_PROGRAMA, formulario.AN_BASE " +
					 " FROM PPG_ONLINE.FORM_METADADOS_PROGRAMA formulario " +
					 " WHERE formulario.DH_EXCLUSAO IS NULL " +
					 "  AND formulario.id_evento = :idEvento " +
					 "	AND EXISTS ( " +
					 "		SELECT 1 " +
					 "		FROM PPG_ONLINE.METADADOS_PROGRAMA metadado " +
					 "		WHERE metadado.ID_FORM_METADADOS_PROGRAMA = formulario.ID_FORM_METADADOS_PROGRAMA " +
					 "	)" +
					 " ORDER BY formulario.AN_BASE DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		
		List<FormularioMetadadoPrograma> resultado = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FormularioMetadadoPrograma formulario = new FormularioMetadadoPrograma();
			formulario.setId(parseLong(obj[i++]));
			formulario.setNome(parseString(obj[i++]));
			formulario.setAnoBase(parseInteger(obj[i++]));
			
			resultado.add(formulario);
		}
		
		return resultado;
	}
	
	public List<Integer> getAnosFormulario() {
		
		String sql = " SELECT DISTINCT(form.an_base) " +
					 " FROM PPG_ONLINE.FORM_METADADOS_PROGRAMA form" +
					 " WHERE form.an_base > 0 " +
					 " AND form.ID_PERIODO_AVALIACAO IS NULL " +
					 " AND form.dh_exclusao IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		return q.getResultList();
	}
	
}