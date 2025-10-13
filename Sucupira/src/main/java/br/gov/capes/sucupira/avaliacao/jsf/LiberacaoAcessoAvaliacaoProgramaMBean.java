package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.AcessoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAcessoAvaliacaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class LiberacaoAcessoAvaliacaoProgramaMBean extends SucupiraMBean<AcessoAvaliacaoPrograma> {

	private static final String FORM_CADASTRO = "/avaliacao_programas/liberacaoAcesso/formLiberacaoAcessoAvaliacaoPrograma";
	
	private AreaAvaliacao area;
	
	@EJB
	private ProcessadorAcessoAvaliacaoPrograma processador;
	
	@PostConstruct
	private void reset(){
		obj = new AcessoAvaliacaoPrograma();
		area = new AreaAvaliacao();
	}
	
	public String iniciaCadastro(long idClientela) throws DAOException, ConfiguracaoAmbienteException{
		
		getGenericDao().checkExitencia(ContextoAvaliacao.class, idClientela);
		
		iniciarConversacao();
		
		obj = getDao(AcessoAvaliacaoProgramaDao.class).findByContextoAvaliacao(idClientela);
		if (ValidatorUtil.isEmpty(obj))
			obj = new AcessoAvaliacaoPrograma();
		
		ContextoAvaliacao clientela = getGenericDao().findByPrimaryKey(ContextoAvaliacao.class, idClientela);
		clientela.setPeriodoAvaliacao(clientela.getEtapaAvaliacao().getPeriodoAvaliacao());
		List<RelacionamentoPessoa> listaConsultores = new ArrayList<RelacionamentoPessoa>();
		List<ContextoRelacionamento> consultoresClientela = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(clientela.getId());
		if (!consultoresClientela.isEmpty()){
			List<Long> lista = new ArrayList<Long>();
			for(ContextoRelacionamento cr : consultoresClientela)
				lista.add(cr.getRelacionamento().getSubPapel().getPessoa().getId());
			
			Map<Long, IdentificadorRegistrado> mapaIdentificador = getDao(IdentificadorRegistradoDao.class)
					.findIdentificadorByPessoaTipoDocumento(lista, TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);
			
			for(ContextoRelacionamento c : consultoresClientela){
				if (mapaIdentificador.containsKey(c.getRelacionamento().getPessoaFisica().getId()))
					c.getRelacionamento().getPessoaFisica().setIdentificadorRegistrado(mapaIdentificador.get(c.getRelacionamento().getPessoaFisica().getId()));
				
				listaConsultores.add(c.getRelacionamento());
			}
			
		}
		clientela.setConsultores(listaConsultores);
		clientela.setEntidades(getDao(EntidadeAvaliativaProgramaDao.class).findByContextoAvaliacao(clientela.getId()));
		clientela.setEventoSAE(getDao(ConsultasSAEDao.class).findEventoSAEByEventoSAE(clientela.getIdEventoSAE()));
		List<ModalidadeSAE> tiposComissao = getDao(ConsultasSAEDao.class).findTipoComissaoByEventoModalidadeSAE(clientela.getIdEventoSAE(),null);
		if (!tiposComissao.isEmpty())
			clientela.setModalidadeSAE(tiposComissao.get(0));
		
		obj.setClientela(clientela);
		area = getGenericDao().findByPrimaryKey(clientela.getAreaAvaliacao());
		return redirect(FORM_CADASTRO);
	}
	
	public String cadastrarAcesso() throws DAOException, NegocioException{
		
		if(!validaCadastro())
			return null;
		
		processador.cadastrar(obj);
		addMensagemInformacao("Acesso liberado com sucesso.");
		finalizarConversacao();
		
		return cancelar();
	}

	private boolean validaCadastro() {
		erros = new ListaMensagens();
		ValidatorUtil.validateRequired(obj.getClientela(), erros, "Não foi possível identificar a agenda/clientela selecionada.");
		ValidatorUtil.validateRequiredData(obj.getInicio(), "Período Inicial do Acesso", erros);
		if (ValidatorUtil.isNotEmpty(obj.getFim())){
			ValidatorUtil.validateCampoDate(obj.getFim(), "Período Final do Acesso", erros);
			ValidatorUtil.validaOrdemTemporalDatas(obj.getInicio(), obj.getFim(), false, "Período do Acesso", erros);
		}
		if (erros.isEmpty())
			return true;
		
		addMensagens(erros);
		return false;
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área  para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorArea(long idPessoa){

		return ValidatorUtil.isNotEmpty(area) && area.getCoordenador().getId() == idPessoa;
		
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto 
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjunto(long idPessoa){

		return ValidatorUtil.isNotEmpty(area) 
					&& ValidatorUtil.isNotEmpty(area.getAdjunto()) && area.getAdjunto().getId() == idPessoa;
		
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto profissional
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjuntoProfissional(long idPessoa){

		return ValidatorUtil.isNotEmpty(area) 
					&& ValidatorUtil.isNotEmpty(area.getAdjuntoProfissional()) && area.getAdjuntoProfissional().getId() == idPessoa;
		
	}
	
}
