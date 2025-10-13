package br.gov.capes.sucupira.avaliacao.jsf;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class ConsultaFichaAvaliacaoCoordenadorAreaMBean extends SucupiraMBean {

	@Inject
	private ConsultadorAvaliacaoMBean consultadorAvaliacao;
	
	private void inicializarFiltrosCoordenadorArea(){
		consultadorAvaliacao.setDisableTipoAvaliacao(true);
		consultadorAvaliacao.setCheckTipo(true);
		consultadorAvaliacao.setDisableCheckTipoAvaliacao(true);
		consultadorAvaliacao.setExibeRelatorioLote(true);
		
		if (getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()) {
			consultadorAvaliacao.setAreasCombo(getUsuarioLogado().getCoordenadorArea().getAreas());
		} else {
			consultadorAvaliacao.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultadorAvaliacao.setCheckArea(true);
			consultadorAvaliacao.setDisableCheckArea(true);
			consultadorAvaliacao.setDisableArea(true);
		}
	}
	
	public String iniciaProgramaCoordenadorArea(){
		
		checkTransacao("avaliacaoPrograma_fichasProgramasAvaliadas_consultar");
		
		if (!getModuloObjAtual().isPortalCoordenadorArea())
			addMensagemErro("Acessível apenas por cordenadores de área de avaliação.");
		
		consultadorAvaliacao.reset();
		consultadorAvaliacao.setObj(new FichaAvaliacaoPrograma());
		consultadorAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultadorAvaliacao.setExibeNumeroAno(false);
		
		inicializarFiltrosCoordenadorArea();
		
		consultadorAvaliacao.iniciarConversacao();
		return redirect(consultadorAvaliacao.getPaginaListagem());
	}
	
	public String iniciaPropostaCoordenadorArea(){
		
		checkTransacao("cursosNovos_propostasAvaliadas_consultar");
		
		if (!getModuloObjAtual().isPortalCoordenadorArea())
			addMensagemErro("Acessível apenas por cordenadores de área de avaliação.");
		
		consultadorAvaliacao.reset();
		consultadorAvaliacao.setObj(new FichaAvaliacaoProposta());
		consultadorAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultadorAvaliacao.setExibeNumeroAno(true);
		
		inicializarFiltrosCoordenadorArea();
		
		consultadorAvaliacao.iniciarConversacao();
		return redirect(consultadorAvaliacao.getPaginaListagem());
	}

	public String iniciaProjetoCoordenadorArea(){
		
		checkTransacao("minterDinter_fichasAvaliadas_consultar");
		
		if (!getModuloObjAtual().isPortalCoordenadorArea())
			addMensagemErro("Acessível apenas por cordenadores de área de avaliação.");
		
		consultadorAvaliacao.reset();
		consultadorAvaliacao.setObj(new FichaAvaliacaoMinterDinter());
		consultadorAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultadorAvaliacao.setExibeNumeroAno(true);
		
		inicializarFiltrosCoordenadorArea();
		
		consultadorAvaliacao.iniciarConversacao();
		return redirect(consultadorAvaliacao.getPaginaListagem());
	}
}
