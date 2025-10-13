package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class VinculosConsultaGeralParticipanteExternoMBean extends SucupiraMBean<ParticipanteProgramaIes>{
	
	private static final String TRANSACAO = "coletaOnline.participanteExterno.gerenciar";
	
	private static final String FORM_VINCULO = "/coleta_online/consultaGeralParticiExterno/formVinculosConsultaGeralParticiExterno";
	
	private static final String LISTAGEM = "/coleta_online/consultaGeralParticiExterno/listaConsultaGeralParticiExterno";

	@EJB
	private ProcessadorParticipanteExterno processador;
		
	@PostConstruct
    private void init() {
		
		Long idParticipante = getParameterLong("idParticipante");
        if (idParticipante > 0) 
        	preAlterar(idParticipante);
		
	}
	
	public String preAlterar(Long idParticipante){
		checkTransacao(TRANSACAO);
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(idParticipante));
		
		obj.getRelacionamentoPessoa().setRelacionamentosOcorrencia(null);
				
		return redirect(FORM_VINCULO);
	}
	
	public void adicionarParticipacao() {
		
		if (obj.getTiposParticipacao() == null)
			obj.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		
		obj.getTiposParticipacao().add(new TipoParticipacaoParticipanteExterno());
	}
	
	public void removerParticipacao(int index) {
		
		obj.getTiposParticipacao().remove(index);
		
	}
	
	private boolean validate() {
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(obj.getTiposParticipacao()))
			erros.addErro("É necessário informar pelo menos uma participação.");
		
		for (TipoParticipacaoParticipanteExterno participacao : obj.getTiposParticipacao()) {
			
			ValidatorUtil.validateRequired(participacao.getTipoParticipacao(), "Tipo de Participação", erros);
			ValidatorUtil.validateRequiredData(participacao.getDataInicio(), "Início", erros);
			
			if (participacao.getDataFim() != null) {
				ValidatorUtil.validateCampoDate(participacao.getDataFim(), "Fim", erros);
				ValidatorUtil.validaOrdemTemporalDatas(participacao.getDataInicio(), participacao.getDataFim(), true, "Participação", erros);
			}
						
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	private String cadastrar() throws DAOException {
		
		if (!validate())
			return null;
		
		processador.atualizarVinculosSemValidacao(obj);
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Participante Externo");
		
		return LISTAGEM;		
	}
	
}
