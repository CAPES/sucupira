package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.ConsultorAgendaDestaqueDto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class VisualizarAgendaAvaliacaoDestaqueMBean extends SucupiraMBean<AgendaAvaliacaoDestaque> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5964433388822127812L;
	
	private static final String TRANSACAO = "sucupira_manterAgendaAvaliacaoDestaque_gerenciar";
	
	private List<ConsultorAgendaDestaqueDto> consultores;
	
	@Inject
	private AgendaAvaliacaoDestaqueDao agendaDestaqueDao;
	
	@Inject
	private ConsultasSAEDao consultasSaeDao;
	
	@PostConstruct
	public void init() {
		
		checkTransacao(TRANSACAO);

		long idAgenda = getParameterLong("agenda");
		
		obj = getGenericDao().findByPrimaryKey(AgendaAvaliacaoDestaque.class,idAgenda);
		
		
		consultores = new ArrayList<ConsultorAgendaDestaqueDto>();

		carregaConsutoresAgendaDestaque();
	}
	
	public void carregaConsutoresAgendaDestaque() {
		
		long idEventoSae = 0;
		if(!obj.getConsultores().isEmpty())
			idEventoSae = obj.getConsultores().get(0).getIdEventoAssociadoSae();
		
		if(idEventoSae > 0) {
			List<PessoaFisica> consultoresSae = new ArrayList<>();
			
			try {
				consultoresSae = consultasSaeDao.findConsultoresByIdEvento(idEventoSae);
			} catch (DAOException e) {
				addMensagemErro("Ocorreu um erro ao tentar carregar os consultores no serviço do SAE.");
			}
		
			if (ValidatorUtil.isNotEmpty(consultoresSae)) {
				List<ConsultorAgendaDestaqueDto> listPessoas = agendaDestaqueDao.findConsultoresByIdsPessoaSAE(SucupiraUtil.getIdsObjetos(consultoresSae));
				for (ConsultorAgendaDestaqueDto consultorAgendaDestaqueDto : listPessoas) {
					if(existeConsultorAgendaDestaque(consultorAgendaDestaqueDto.getIdConsultor(), obj.getId())) {
						consultores.add(consultorAgendaDestaqueDto);
					}
				}
			}
		}
	}
	
	private boolean existeConsultorAgendaDestaque(long idConsultor, long idAgenda) {
		return agendaDestaqueDao.existeConsultorAgendaDestaque(idConsultor, idAgenda);
	}


	public List<ConsultorAgendaDestaqueDto> getConsultores() {
		return consultores;
	}

	public void setConsultores(List<ConsultorAgendaDestaqueDto> consultores) {
		this.consultores = consultores;
	}
	
	
}
