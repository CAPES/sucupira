package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;

@Named
@ConversationScoped
public class ConsultadorAvaliacaoProgramaMBean extends AbstractConsultadorAvaliacaoPrograma {

	private static final String TRANSACAO = "avaliacaoPrograma_programasAvaliados_consultar";
	
	private static final String LISTAGEM = "/avaliacao_programas/consulta/listaAvaliacaoPrograma";
	
	@Inject
	private AvaliacaoProgramaDao dao;
	
	public String iniciarListagem(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public String consultar() throws Exception{
		if(!consultarFiltros())
			return null;
				
		getPaginacao().setPaginaAtual(1);
		carregarDadosPeriodo();
		carregarDadosListagem();
		
		if (listaProgramas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}

	private void carregarDadosPeriodo() {
		periodo.setCalendarioEventos(getDao(PeriodoAvaliacaoDao.class).findCalendarios(periodo.getId()));
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		listaProgramas = new ArrayList<AvaliacaoPrograma>();
		mapaColetaCalendario = new HashMap<Programa, Map<CalendarioEvento,Long>>();
		
		listaProgramas = dao.findGeral(idProgramaConsulta, nmProgramaConsulta, idIesConsulta, idAreaConConsulta, idAreaAvalConsulta, 
				idModalidadeConsulta, idTpSituacaoConsulta, idTpSituacaoAvalConsulta, periodo.getId(), getPaginacao());
		
		if (!listaProgramas.isEmpty()){
			List<Long> idProgramas = SucupiraUtil.getIdsObjetos(listaProgramas, "programa.id");
			List<Long> idCalendarios = SucupiraUtil.getIdsObjetos(periodo.getCalendarioEventos());
			mapaColetaCalendario = getDao(EnvioColetaDao.class).findIdEnvioHomologadoAgrupadoPorProgramaCalendario(idProgramas, idCalendarios);
		}
	}
	
	@Override
	public String cancelar() {
		finalizarConversacao();
		return super.cancelar();
	}
	
	public String redirectConsulta(){
		return redirect(LISTAGEM);
	}
	
}
