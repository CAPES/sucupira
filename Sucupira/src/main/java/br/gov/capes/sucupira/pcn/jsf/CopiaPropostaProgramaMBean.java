package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorCopiaPropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class CopiaPropostaProgramaMBean extends SucupiraMBean{

	private final static Logger LOGGER = LoggerFactory.getLogger(CopiaPropostaProgramaMBean.class);
	
	@Inject
	private CalendarioCursosNovosDao daoCalendario;
	
	@Inject
	private SolicitacaoPropostaProgramaMBean solicitacaoProposta;
	
	@EJB
	private ProcessadorCopiaPropostaPrograma processadorCopia;
	
	private Map<PropostaPrograma,Future<PropostaPrograma>> mapaObserver;
	
	private Map<PropostaPrograma,StatusCopia> mapaStatus;
	
	@PostConstruct
	private void reset() {
		mapaObserver = new HashMap<PropostaPrograma, Future<PropostaPrograma>>();
		mapaStatus = new HashMap<PropostaPrograma, StatusCopia>();
	}
	
	private boolean validate(PropostaPrograma p){
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(p.getModalidade()))
			erros.addErro("A proposta "+p.getNumeroAno()+" não apresenta as informações necessárias para cópia dos dados.");
			
		CalendarioCursosNovos calendarioModalidade = null;
		
		if (p.getModalidade().isAcademica())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosAcademicoVigente();
		else if (p.getModalidade().isProfissional())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosProfissionalVigente();
		
		if (ValidatorUtil.isEmpty(calendarioModalidade))
			erros.addErro("Não há calendário de submissão APCN aberto para modalidade "+p.getModalidade().getNome()+".");
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public void iniciaCopia(PropostaPrograma p) throws NegocioException, DAOException{
		
		if (!validate(p))
			return;
		
		if (mapaStatus.containsKey(p) && !mapaStatus.get(p).finalizada)
			addMensagemAviso("A proposta "+p.getNumeroAno()+" já está sendo copiada. Aguarde a conclusão do processo para solicitar novamente.");
		
		mapaStatus.put(p, new StatusCopia());
		mapaObserver.put(p, processadorCopia.copiarProposta(p,getUsuarioPublico()));
	}
	
	public boolean verificaProcessamento(PropostaPrograma p){
		if (mapaObserver.containsKey(p) && mapaObserver.get(p).isDone()){
			try {
				PropostaPrograma nova = mapaObserver.get(p).get();
				mapaStatus.get(p).numAnoPropostaCopiada = nova.getNumeroAno();
			} catch (InterruptedException | ExecutionException e) {
				mapaStatus.get(p).erro = true;
				LOGGER.error("Erro na copia da proposta",e);
			} finally {
				mapaStatus.get(p).finalizada = true;
			}
			return true;
		}
		
		return false;
	}
	
	public void recarregaListagem(){
		solicitacaoProposta.carregaPropostaUsuario();
	}
	
	public List<PropostaPrograma> getPropostasProcessamento(){
		if (ValidatorUtil.isNotEmpty(mapaStatus))
			return new ArrayList<PropostaPrograma>(mapaStatus.keySet());
		
		return new ArrayList<PropostaPrograma>();
	}
	
	public boolean isExisteEmProcessamento(){
		if (ValidatorUtil.isNotEmpty(mapaStatus)){
			for (StatusCopia status : mapaStatus.values()){
				if (!status.finalizada)
					return true;
			}
		}
		
		return false;
	}
	
	public void marcaConcluido(){
		long param = getParameterLong("propostaConcluida");
		PropostaPrograma p = new PropostaPrograma(param);
		if (isConcluido(p)){
			mapaStatus.remove(p);
			mapaObserver.remove(p);
		}
	}
	
	public boolean isConcluido(PropostaPrograma p){
		return mapaStatus.containsKey(p) && mapaStatus.get(p).finalizada;
	}
	
	public boolean isEmProcessamento(PropostaPrograma p){
		return mapaStatus.containsKey(p) && !mapaStatus.get(p).finalizada;
	}
	
	public boolean isSucesso(PropostaPrograma p){
		return mapaStatus.containsKey(p) && (mapaStatus.get(p).finalizada && !mapaStatus.get(p).erro);
	}
	
	public boolean isErro(PropostaPrograma p){
		return mapaStatus.containsKey(p) && (mapaStatus.get(p).finalizada && mapaStatus.get(p).erro);
	}
	
	public boolean isHabilitadoCopia(PropostaPrograma p){
		return !mapaStatus.containsKey(p) || isSucesso(p);
	}
	
	public String getNumeroAnoPropostaCopiada(PropostaPrograma p){
		return isSucesso(p) ? mapaStatus.get(p).numAnoPropostaCopiada : "";
	}

	private class StatusCopia{
		boolean finalizada;
		
		boolean erro;
		
		String numAnoPropostaCopiada;
	}
	
}

