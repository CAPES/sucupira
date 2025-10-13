package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável pelos dados das produções relevantes
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorProducaoRelevante extends ProcessadorSucupira{

	@Inject
	private ProducaoRelevanteDao producaoDao;
	
	@EJB
	private ProcessadorProducao processadorProducao;
	
	/**
	 * Método responsável pelo cadastro de {@link ProducaoRelevante}
	 * 
	 * @param producaoRelevante
	 * @param qtde 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrar(ProducaoRelevante producaoRelevante, int qtdeProducoes) throws DAOException, NegocioException{
		validateProducaoRelevante(producaoRelevante, qtdeProducoes);
		save(producaoRelevante);
	}
	
	private void validateProducaoRelevante(ProducaoRelevante p, int qtdeProducoes) throws NegocioException {
		if(p == null) 
			throw new NegocioException("Dados da produção estão nulos.");
		
		if(qtdeProducoes >= ProducaoRelevante.MAX_PRODUCOES)
			throw new NegocioException("A produção não poderá ser inserida como relevante pois o programa já possui " + ProducaoRelevante.MAX_PRODUCOES + " produções releventes inseridas para o ano citado.");
		
		if(producaoDao.isProducaoRelevante(p.getProducao().getId()))
			throw new NegocioException("A produção não poderá ser inserida como relevante pois já foi inserida para o ano citado.");
	}

	/**
	 * Método responsável pela remoção de {@link ProducaoRelevante}
	 * @param producaoRelevanteToRemove
	 * @throws DAOException
	 */
	public synchronized void remover(ProducaoRelevante producaoRelevanteToRemove) throws DAOException{

		remove(producaoRelevanteToRemove);
		
		int nrOrdem = 1;
		List<ProducaoRelevante> producoes = getDao(ProducaoRelevanteDao.class).findByProgramaTipoProducao(producaoRelevanteToRemove.getPrograma().getId(), producaoRelevanteToRemove.getProducao().getTipo().getId());
		
		for(ProducaoRelevante p : producoes){
			p.setNrOrdem(nrOrdem++);
			update(p);
		}
	}
	
	/**
	 * Método responsável por alterar as {@link ProducaoRelevante}
	 * 
	 * @param producaoRelevante
	 * @param producaoRelevante2
	 * @throws DAOException
	 */
	public void alterar(ProducaoRelevante producaoRelevante, ProducaoRelevante producaoRelevante2) throws DAOException{
		update(producaoRelevante);
		update(producaoRelevante2);
	}
	
	public Map<ProducaoRelevante,ProducaoRelevante> migraProducaoRelevante(List<ProducaoRelevante> relevantes, Map<Producao,Producao> producaoDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<Docente,Docente> docenteDePara, 
			Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, InstituicaoEnsino iesOrigem, 
			Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, InstituicaoEnsino iesDestino, Programa programaOrigem, Programa programaDestino,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(relevantes))
			throw new NegocioException("Não foram informadas produções relevantes para migração.");
		
		List<ProducaoRelevante> relevantesBD = getGenericDao().findByField(ProducaoRelevante.class, "programa.id", programaOrigem.getId());
		
		List<Producao> producoes = new ArrayList<>();
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProducaoRelevante relevante : relevantes){
			
			if (!relevantesBD.contains(relevante))
				erros.addErro("A produção relevante "+relevante.getProducao().getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!producaoDePara.containsKey(relevante.getProducao()))
				producoes.add(relevante.getProducao());
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		try {
			producaoDePara.putAll(processadorProducao.migraProducao(producoes, relacionamentoDePara, docenteDePara, discenteDePara, 
					participanteDePara, iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, programaOrigem, 
					programaDestino, status));
			
			Map<ProducaoRelevante,ProducaoRelevante> relevanteDePara = new HashMap<>();
			for (ProducaoRelevante relevante : relevantesBD){
				if (relevantes.contains(relevante)){
					ProducaoRelevante novaRelevante = CloneUtil.clone(relevante);
					novaRelevante.setId(0);
					novaRelevante.setPrograma(programaDestino);
					novaRelevante.setProducao(producaoDePara.get(relevante.getProducao()));
					
					cadastrar(novaRelevante, 0);
					relevanteDePara.put(relevante, novaRelevante);
					
					if (status != null)
						status.notificaValorStatusMigracao(ProducaoRelevante.class, relevante.getId(), novaRelevante.getId());
				}
			}
			return relevanteDePara;
		} catch (Exception e){
			NegocioException ex = new NegocioException("Ocorreu um erro ao salvar uma produção relevante migrada.", e);
			if (e instanceof NegocioException)
				ex.setListaMensagens(((NegocioException) e).getListaMensagens());
			
			throw ex;
		}
	}
	
	public Map<ProducaoRelevante,ProducaoRelevante> fundiProducaoRelevante(MigracaoPrograma migracao, List<ProducaoRelevante> relevantes, Map<Producao,Producao> producaoDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<Docente,Docente> docenteDePara, 
			Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, InstituicaoEnsino iesOrigem, 
			Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, InstituicaoEnsino iesDestino, Programa programaOrigem, Programa programaDestino, 
			Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(relevantes))
			throw new NegocioException("Não foram informadas produções relevantes para migração.");
		
		List<ProducaoRelevante> relevantesBD = getGenericDao().findByField(ProducaoRelevante.class, "programa.id", programaOrigem.getId());
		
		List<Producao> producoes = new ArrayList<>();
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProducaoRelevante relevante : relevantes){
			
			if (!relevantesBD.contains(relevante))
				erros.addErro("A produção relevante "+relevante.getProducao().getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (relevante.getProducao().getDataProducao().before(dataReferencia))
				erros.addErro("A produção relevante "+relevante.getProducao().getNome().toUpperCase()+" é anterior a data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
			
			if (!producaoDePara.containsKey(relevante.getProducao()))
				producoes.add(relevante.getProducao());
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		try {
			producaoDePara.putAll(processadorProducao.fundiProducao(migracao, producoes, relacionamentoDePara, docenteDePara, discenteDePara, participanteDePara, 
					iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, programaOrigem, programaDestino, dataReferencia, status));
			
			Map<ProducaoRelevante,ProducaoRelevante> relevanteDePara = new HashMap<>();
			for (ProducaoRelevante relevante : relevantesBD){
				if (relevantes.contains(relevante)){
					ProducaoRelevante novaRelevante = CloneUtil.clone(relevante);
					novaRelevante.setId(0);
					novaRelevante.setPrograma(programaDestino);
					novaRelevante.setProducao(producaoDePara.get(relevante.getProducao()));
					
					cadastrar(novaRelevante, 0);
					relevanteDePara.put(relevante, novaRelevante);
					
					if (status != null)
						status.notificaValorStatusMigracao(ProducaoRelevante.class, relevante.getId(), novaRelevante.getId());
				}
			}
			return relevanteDePara;
		} catch (Exception e){
			NegocioException ex = new NegocioException("Ocorreu um erro ao salvar uma produção relevante migrada.", e);
			if (e instanceof NegocioException)
				ex.setListaMensagens(((NegocioException) e).getListaMensagens());
			
			throw ex;
		}
	}
}
