package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class ConsultadorPropostasOrigemProgramaMBean extends SucupiraMBean<PropostaPrograma> {

    @Inject
    PropostaProgramaDao propostaProgramaDao;

    private List<SelectItem> listaProgramas;
    private List<PropostaPrograma> listaPropostas;
    private Programa programa;
    private boolean exibirFiltroPrograma;

    @PostConstruct
    private void init() {
        listaProgramas = new ArrayList<>();
        listaPropostas = new ArrayList<>();
        programa = new Programa();
        exibirFiltroPrograma = isModuloProReitor();

        if (exibirFiltroPrograma)
            listaProgramas.addAll(toSelectItens(FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsino(getUsuarioLogado().getIes().getId()), "id", "descricao"));
        else {
            programa = (Programa) getUsuarioLogado().getPrograma();
            consultar();
        }
    }

    public String iniciaListagem() {
        return redirect("/cursos_novos/proposta/listaPropostaCursoNovo.xhtml");
    }

    private boolean validaConsulta() {
        erros = new ListaMensagens();

        ValidatorUtil.validateRequired(programa, "Programa", erros);

        if(!erros.isEmpty()) {
            addMensagens(erros);
            return false;
        }

        return true;
    }

    public void consultar() {
        if (!validaConsulta())
            return;

        carregarDadosListagem();

        if (ValidatorUtil.isEmpty(listaPropostas))
            ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
    }

    public void carregarDadosListagem() {
        listaPropostas = propostaProgramaDao.findPropostasOrigem(programa.getId());
    }

    public List<SelectItem> getListaProgramas() {
        return listaProgramas;
    }

    public void setListaProgramas(List<SelectItem> listaProgramas) {
        this.listaProgramas = listaProgramas;
    }

    public List<PropostaPrograma> getListaPropostas() {
        return listaPropostas;
    }

    public void setListaPropostas(List<PropostaPrograma> listaPropostas) {
        this.listaPropostas = listaPropostas;
    }

    public Programa getPrograma() {
        return programa;
    }

    public void setPrograma(Programa programa) {
        this.programa = programa;
    }

    public boolean isExibirFiltroPrograma() {
        return exibirFiltroPrograma;
    }

    public void setExibirFiltroPrograma(boolean exibirFiltroPrograma) {
        this.exibirFiltroPrograma = exibirFiltroPrograma;
    }

}