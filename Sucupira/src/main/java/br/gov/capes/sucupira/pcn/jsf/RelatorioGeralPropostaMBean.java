package br.gov.capes.sucupira.pcn.jsf;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;

/**
 * Responsável por gerar o relatório geral da proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ConversationScoped
public class RelatorioGeralPropostaMBean extends ProgramaIesMBean<PropostaPrograma> implements ConsultadorProposta{
	
	private final static String RELATORIO = "/cursos_novos/relatorios/geralProposta/relatorioGeralProposta";
	
	/** Responsável pelas consultas gerais de propostas de cursos novos */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/**
	 * Construtor padrão
	 */
	public RelatorioGeralPropostaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaPrograma();
	}
	
	@Override
	public String iniciarConsulta() throws ArqException{
		iniciarOperacao();
		reset();
		consultador.reset();
		
		consultador.setUtilizarAddIes(true);
		consultador.setExibirComboIes(false);
		consultador.setExibirIes(true);
		
		consultador.setUtilizarAddSituacao(true);
		
		consultador.setExibirPrograma(true);
		
		consultador.setUtilizarAddCalendario(true);
		consultador.setExibirCalendario(true);
		
		consultador.setUtilizarAddArea(true);
		
		consultador.setExibirTipoRelatorio(true);
		consultador.setExibirModalidade(true);
		
		consultador.setRelatorio(true);
		
		consultador.setConsultador(this);
		
		return consultador.redirectConsulta();
	}

	@Override
	public String finalizarConsulta() throws ArqException{
		return null;
	}

	@Override
	public void recuperarDadosProposta() throws DAOException {
		consultador.recuperarDadosProposta(obj);
	}

	/**
	 * Responsável por gerar o relatório
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String gerarRelatorio(PropostaPrograma proposta,boolean publico) throws Exception{
		return consultador.gerarRelatorio(proposta,publico);
	}
	
	public String gerarComprovante(PropostaPrograma proposta) throws Exception{
		return consultador.gerarComprovante(proposta, true);
	}
	
	public boolean isHabilitaComprovante(PropostaPrograma propostaPrograma) throws Exception{
		if(ValidatorUtil.isEmpty(propostaPrograma.getInstituicoes()))
			propostaPrograma.setHistorico(getDao(PropostaSituacaoDao.class).findByField(PropostaSituacao.class, "proposta.id", propostaPrograma.getId(), "dataCadastro", "DESC"));
		return consultador.possuiComprovante(propostaPrograma);
	}
	
}