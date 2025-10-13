package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.pcn.dao.PropostaAtividadesDocentesDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaDocente;

/**
 * MBean responsável pelas consultas gerais de propostas de atividades relacionada a Docentes
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaAtividadesDocentesMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_ATIVIDADES_DOCENTES = "/public/proposta/propostaAtividadesDocentes";
	
	/** Responsável pelas validações de regra de negócio de proposta de docente */
	@EJB
	private ProcessadorPropostaDocente processador;
	
	/** Indica o docente associado à proposta. */
	private PropostaDocente docente;
	
	/** Representa uma lista de sub tipos de produção */
	private List<SubtipoProducao> subtipos;
	
	/** Representa uma lista de quantitavos de produção */
	private List<PropostaQuantProducaoDocente> complementares;
	
	/**
	 * Construtor padrão
	 */
	public PropostaAtividadesDocentesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		docente = new PropostaDocente();
		docente.inicializaDados();
	}
	
	@Override
	public String iniciar() throws DAOException{
		if(!isAtivo()){
			setAtivo(true);
			
			subtipos = getDao(SubtipoProducaoDao.class).findAllExcetoTrabalhoConclusao();
			
			reset();
			carregaSubtipos();
		}
		
		carregarDocentes();
		
		selecionaDocente(null);
		
		return redirect(PROPOSTA_ATIVIDADES_DOCENTES);
	}
	
	/**
	 * Responsável por carregar os subtipos de produção
	 */
	private void carregaSubtipos(){
		complementares = new ArrayList<PropostaQuantProducaoDocente>();
		for(SubtipoProducao subtipo : subtipos){
			PropostaQuantProducaoDocente p = new PropostaQuantProducaoDocente();
			p.setSubtipo(subtipo);
			complementares.add(p);
		}
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		carregarDocentes();
		
		Map<Long, Long> mapaAtividadesDocentes = getDao(PropostaAtividadesDocentesDao.class).findMapaAtividadesDocentes(proposta.getId());
		
		for(PropostaDocente d : proposta.getDocentes())
			if(mapaAtividadesDocentes.get(d.getId()) == 0)
				erros.addErro(d.getPessoa().getNome() + ": É necessário informar algum quantitativo de orientação e produção.");
		
		return erros;
	}
	
	/**
	 * Carrega os docentes associados a proposta
	 */
	private void carregarDocentes(){
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			if(ValidatorUtil.isEmpty(docente)){
				return redirect(PROPOSTA_ATIVIDADES_DOCENTES);
			}
			
			for( PropostaQuantProducaoDocente pqpd: complementares){
				if(pqpd.getPropostaDocente() != null && docente != null && pqpd.getPropostaDocente().getId() != docente.getId()){
					
					selecionaDocente(null);
					addMensagemAviso("Os dados informados pertencem a outro docente. Por favor preencha novamente os campos abaixo");
					return null;
				}
			}
			
			PropostaDocente d = getGenericDao().findByPrimaryKey(docente);
			
			//Setando apenas os quantitativos no docente.
			d.setQtdOrientandoDoutorado(docente.getQtdOrientandoDoutorado());
			d.setQtdOrientandoEspecializacao(docente.getQtdOrientandoEspecializacao());
			d.setQtdOrientandoIniciacao(docente.getQtdOrientandoIniciacao());
			d.setQtdOrientandoMestrado(docente.getQtdOrientandoMestrado());
			d.setQtdOrientandoMestradoProf(docente.getQtdOrientandoMestradoProf());
			d.setQtdOrientandoDoutoradoProf(docente.getQtdOrientandoDoutoradoProf());
			d.setQtdOrientandoProjetoFinal(docente.getQtdOrientandoProjetoFinal());
			d.setQtdParticipacaoProjeto(docente.getQtdParticipacaoProjeto());
			
			d.setProducoesComplementares(complementares);
			processador.atualizar(d);
			
			return redirect(PROPOSTA_ATIVIDADES_DOCENTES);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por carregar os dados do docente selecionado
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public void selecionaDocente(AjaxBehaviorEvent e) throws DAOException{
		if(docente.getId() > 0){
			docente = getGenericDao().findByPrimaryKey(docente);
			complementares = getDao(PropostaQuantProducaoDocenteDao.class).findAllByDocente(docente.getId());
			
			if(ValidatorUtil.isEmpty(complementares))
				carregaSubtipos();
		}
		else{
			reset();
			carregaSubtipos();
		}
	}
	
	/**
	 * Indica se foi selecionado algum docente
	 * 
	 * @return
	 */
	public boolean isDocenteSelecionado(){
		return !ValidatorUtil.isEmpty(docente);
	}

	@Override
	public String getTitulo(){
		return "Atividades dos Docentes";
	}

	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}

	public List<PropostaQuantProducaoDocente> getComplementares() {
		return complementares;
	}

	public void setComplementares(List<PropostaQuantProducaoDocente> complementares) {
		this.complementares = complementares;
	}

}
