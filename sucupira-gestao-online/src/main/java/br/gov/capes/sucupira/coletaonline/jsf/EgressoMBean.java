package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;

@Named
@SessionScoped
public class EgressoMBean extends ColetaOnlineMBean<Egresso> {

	private final static String TRANSACAO = "coletaOnline_egresso_gerenciar";
	
    @Inject
    private ControladorPaginacaoListagem componentePaginacao;

    @Inject
    private EgressoDao egressoDao;

    private static final String LISTAGEM = "/coleta_online/egresso/listagem";

    private Integer ano;
    private boolean checkNomeEgresso;
    private boolean checkNivelEgresso;
    private boolean checkAnoEgresso;

    private Integer anoConsulta;
    private long iesConsulta;
    private String nomeEgresso;
    private String nomeEgressoConsulta;
    private Long nivelConsulta;
    private Long nivel;
    private List<Egresso> listaEgresso;
    private String tipoExibicaoRelatorio;

    @Override
    public String preAlterar() throws Exception {
        return null;
    }

    public String listarEgressos() throws Exception {
        tipoExibicaoRelatorio = "html";
        ano = getAnoAtual();
        consultar();
        return LISTAGEM;
    }

    public String consultar() throws Exception {
    	
    	checkTransacao(TRANSACAO);
    	
        validaConsulta();
        
        if(!erros.isEmpty())
        	return null;
        
        componentePaginacao.setPaginacao(new PaginacaoListagem(1));
        
        iesConsulta = 0;
        Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
		if( getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes ) {
            iesConsulta = getProgramaIesAtual().getInstituicaoEnsino().getId();
		}
        
        listaEgresso = egressoDao.findGeral(anoConsulta, nomeEgressoConsulta, null, nivelConsulta,getProgramaAtual().getId(), iesConsulta, true, componentePaginacao.getPaginacao(), true, true);
        if (ValidatorUtil.isEmpty(listaEgresso)) {
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            return null;
        }
        if (tipoExibicaoRelatorio.equals("html")) {
            return null;
        }else {
            return gerarXls();
        }
    }

    @Override
    public void carregarDadosListagem() throws Exception {
    	iesConsulta = 0;
    	Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
		if( getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes ) {
            iesConsulta = getProgramaIesAtual().getInstituicaoEnsino().getId();
		}
    	
        listaEgresso = egressoDao.findGeral(anoConsulta, nomeEgressoConsulta, null, nivelConsulta,getProgramaAtual().getId(), iesConsulta, true, componentePaginacao.getPaginacao(), true, true);
    }

    private void validaConsulta() {
        erros = new ListaMensagens();

        resetarFiltrosConsulta();

        if (checkAnoEgresso && ValidatorUtil.validateRequired(ano, "Ano", erros))
            anoConsulta = ano;

        if (checkNomeEgresso && ValidatorUtil.validateRequired(nomeEgresso, "Egresso", erros))
            nomeEgressoConsulta = nomeEgresso;

        if (checkNivelEgresso && ValidatorUtil.validateRequired(nivel, "Nível", erros))
            nivelConsulta = nivel;

        if (!erros.isEmpty())
            addMensagens(erros);

    }


    public List<SelectItem> getGrausDiscente(){
        List<GrauAcademico> niveis = new ArrayList<GrauAcademico>();
        GrauAcademico mestrado = new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO);
        mestrado.setNome("MESTRADO");
        GrauAcademico mestradoP = new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL);
        mestradoP.setNome("MESTRADO PROFISSIONAL");
        GrauAcademico doutorado = new GrauAcademico(GrauAcademico.DOUTORADO);
        doutorado.setNome("DOUTORADO");
        GrauAcademico doutoradoP = new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
        doutoradoP.setNome("DOUTORADO PROFISSIONAL");
        niveis.add(mestrado);
        niveis.add(mestradoP);
        niveis.add(doutorado);
        niveis.add(doutoradoP);
        return toSelectItens(niveis, "id", "denominacao");
    }


    private void resetarFiltrosConsulta() {
        anoConsulta = null;
        nomeEgressoConsulta = null;
        nivelConsulta = null;
    }



    private String gerarXls() throws NegocioException, IOException, ParseException, DAOException {
        listaEgresso = egressoDao.findGeral(anoConsulta, nomeEgressoConsulta, null, nivelConsulta,getProgramaAtual().getId(),null, false,null, false, true);
        List<String[]> linhas = new ArrayList<String[]>();
        linhas.add(new String[] {"Ano de Referência:", "Egresso", "Nível"});
        for (Egresso egresso : listaEgresso) {
            linhas.add(new String[] {
                    anoConsulta == null ? String.valueOf(egresso.getAno()) : String.valueOf(ano), egresso.getPessoa().getNmPessoa(), egresso.getDiscente().getGrauAcademico().getDenominacao()
            });

        }
        return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
    }


    public Integer getAno() {    return ano;  }

    public void setAno(Integer ano) {   this.ano = ano;  }

    public boolean isCheckNomeEgresso() {    return checkNomeEgresso;  }

    public void setCheckNomeEgresso(boolean checkNomeEgresso) {    this.checkNomeEgresso = checkNomeEgresso;  }

    public String getNomeEgresso() {    return nomeEgresso;  }

    public void setNomeEgresso(String nomeEgresso) {    this.nomeEgresso = nomeEgresso;  }

    public List<Egresso> getListaEgresso() {     return listaEgresso;  }

    public void setListaEgresso(List<Egresso> listaEgresso) {     this.listaEgresso = listaEgresso;  }

    public boolean isCheckNivelEgresso() {  return checkNivelEgresso;  }

    public void setCheckNivelEgresso(boolean checkNivelEgresso) {   this.checkNivelEgresso = checkNivelEgresso;  }

    public Long getNivel() { return nivel;  }

    public void setNivel(Long nivel) {  this.nivel = nivel; }

    public ControladorPaginacaoListagem getComponentePaginacao() {    return componentePaginacao;  }

    public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {     this.componentePaginacao = componentePaginacao;   }

    public String getTipoExibicaoRelatorio() {     return tipoExibicaoRelatorio;  }

    public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {     this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;  }

	public boolean isCheckAnoEgresso() { return checkAnoEgresso; }

	public void setCheckAnoEgresso(boolean checkAnoEgresso) { this.checkAnoEgresso = checkAnoEgresso; }
}
