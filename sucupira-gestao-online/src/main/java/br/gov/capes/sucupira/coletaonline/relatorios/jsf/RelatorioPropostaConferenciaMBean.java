package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência das Propostas do Programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioPropostaConferenciaMBean")
@RequestScoped
public class RelatorioPropostaConferenciaMBean extends TemplateRelatorioProgramaMBean<Programa>{

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioProposta";
	
	/** Representa uma lista de Metadados de Programa */
	private List<MetadadosPrograma> listaMetadadosPrograma;
	
	/**
	 * Método responsável pela geração de relatório de proposta de conferência
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		this.programaIes = programaIes;
		
		Programa p = getDao(ProgramaDao.class).findById(programaIes.getPrograma().getId());
		
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoColetaOnline(ano.intValue(), 0, p.getModalidade().getId(), 
				ProgramaUtil.isProgramaEmAssociacao(p), p.isProgramaFormacao());

		if(formulario == null || ValidatorUtil.isEmpty(formulario.getMetadados())) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;			
		}
		
		listaMetadadosPrograma = formulario.getMetadados();
		
		List<DetalheMetadadoPrograma> listaDetalhes = new ArrayList<DetalheMetadadoPrograma>();
		for (MetadadosPrograma m : listaMetadadosPrograma) {
			listaDetalhes.addAll(m.getDetalhesMetadadoPrograma());
		}
		
		List<ConteudoMetadado> conteudosAtivos = getDao(ConteudoMetadadoDao.class).findAllAtivosByDetalhesProgProjetado(listaDetalhes, programaIes.getPrograma().getId());
		ConteudoMetadado conteudoAtivo = null;
		
		for (MetadadosPrograma m : listaMetadadosPrograma) {
			for (DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()) {
				conteudoAtivo = findConteudoByDetalhe(conteudosAtivos, d);
				
				if(conteudoAtivo == null) {
					d.setConteudoMetadadoAtual(new ConteudoMetadado());
					d.getConteudoMetadadoAtual().setDetalheMetadado(d);
					d.getConteudoMetadadoAtual().setPrograma(getProgramaAtual());
				} else {
					d.setConteudoMetadadoAtual(conteudoAtivo);
					
					//Controla a variável do combo de acordo com a resposta cadastrada
					d.setInRespostaSim(!conteudoAtivo.getVlConteudoMetadado().equals("Não."));
				}
			}
		}
		
		return RELATORIO;
	}
	
	private ConteudoMetadado findConteudoByDetalhe(List<ConteudoMetadado> conteudos, DetalheMetadadoPrograma d) {
		for (ConteudoMetadado c : conteudos) {
			if(c.getDetalheMetadado() != null && c.getDetalheMetadado().getId() == d.getId())
				return c;
		}
		
		return null;
	}

	public List<MetadadosPrograma> getListaMetadadosPrograma() {
		return listaMetadadosPrograma;
	}

	public void setListaMetadadosPrograma(
			List<MetadadosPrograma> listaMetadadosPrograma) {
		this.listaMetadadosPrograma = listaMetadadosPrograma;
	}

}
