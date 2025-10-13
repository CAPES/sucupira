package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.IRelatorioSolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dto.RegistroRelatorioSolicitacaoMinterDinterTFSDto;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.RelatorioSolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsavel por controlar a interface de entrada de dados do caso de uso Solicitação de Programa Minter/Dinter/Turma Fora de Sede
 * @author taekob
 *
 */
@Named
@ViewScoped
public class RelatorioSolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> implements Serializable, 
	IRelatorioSolicitacaoProgramaMinterDinterMBean {
	
	private static final long serialVersionUID = -5932424115631364049L;

	@Inject
	private RelatorioSolicitacaoProgramaMinterDinterDao relatorioDao;
	
	public RelatorioSolicitacaoProgramaMinterDinterMBean() {
		
	}

	@Override
	public String gerarRelatorioDeSolicitacoesMinterDinter(Long idIes, Long idPrograma, Long idAreaAvaliacao,
			Integer idStatusSituacao, Date dataInicio, Date dataFim) throws IOException {
		
		List<RegistroRelatorioSolicitacaoMinterDinterTFSDto> registros = relatorioDao
				.findRelatorioDeSolicitacoesMinterDinter(idIes, idPrograma, idAreaAvaliacao, idStatusSituacao, dataInicio, dataFim);
		
		if (registros.isEmpty()) {
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
		} else {
			gerarXLSSolicitacaoMinterDinterTFS(registros);
		}
		
		return null;
	}
	
	private void gerarXLSSolicitacaoMinterDinterTFS(List<RegistroRelatorioSolicitacaoMinterDinterTFSDto> registros) throws IOException {
		List<String[]> linhas = new ArrayList<>();
		
		linhas.add(RegistroRelatorioSolicitacaoMinterDinterTFSDto.getCabecalhoRelatorio());
		for (RegistroRelatorioSolicitacaoMinterDinterTFSDto registro : registros) {
				linhas.add(registro.getLinhaParaRelatorio());
		}
		
		SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

}
