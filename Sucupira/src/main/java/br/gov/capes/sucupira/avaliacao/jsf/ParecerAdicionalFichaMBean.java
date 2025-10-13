package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.faces.bean.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorParecerAdicionalFicha;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;


/**
 * MBean responsável por permitir e informar um parecer adicional para uma ficha de 
 * avaliação do CTC
 * 
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class ParecerAdicionalFichaMBean  extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{

	private final static String TRANSACAO = "cursosNovos_liberacaoParecerComplementar_gerenciar";
	
	/** Responsável por realizar as validações de regra de negócio referente ao parecer de 
	 * ficha */
	@Inject
	private ProcessadorParecerAdicionalFicha processador;
	
	/** Responsável pelas operações de consulta referente ao consultador de ficha de avaliação */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);
		consultador.setEstorno(false);
		consultador.setParecerAdicionalFicha(true);
		return consultador.visualizar(abstractFicha);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarListagem() throws Exception{
		checkTransacao(TRANSACAO);
		consultador.setConsultador(this);
		consultador.reset();
		consultador.setDescricao("Permitir Parecer Adicional");
		
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		
		consultador.setExibirSituacao(true);
		
		consultador.setObj(new FichaAvaliacaoProposta());

		List<SelectItem> lista = new ArrayList<SelectItem>();
		lista.add(new SelectItem(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO_DESC));
		consultador.setSituacoesAvaliacao(lista);
		
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
		
		return redirect(consultador.consultar());
	}
	
	/**
	 * Método responsável pela liberação de parecer adicional
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String liberarParecerAdicional() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		processador.liberarParecerAdicional((FichaAvaliacaoProposta) consultador.getObj());
		
		addMensagemInformacao("Parecer adicional liberado com sucesso.");
		
		return cancelar();
	}

}
