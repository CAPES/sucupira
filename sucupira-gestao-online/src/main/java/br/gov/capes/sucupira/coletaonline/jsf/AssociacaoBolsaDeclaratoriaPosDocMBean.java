package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.componente.jsf.ControladorOrdemItensListagem;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.scpb.webservice.BolsaDeclaratoria;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador;
import br.gov.capes.sucupira.coletaonline.negocio.ServicoPessoaBolsa;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;

@Named
@ViewScoped
public class AssociacaoBolsaDeclaratoriaPosDocMBean extends ProgramaIesMBean<PosDoc> {

    public static final String LISTAGEM_POS_DOC = "/coleta_online/posDoc/listagemManutencaoPosDoc";

    @Inject
    private PosDocValidador posDocValidador;

    @Inject
    private ServicoPessoaBolsa servicoPessoaBolsa;

    @Inject
    private BolsaServiceHelper bolsaServiceHelper;

    @Inject
    private ControladorOrdemItensListagem<PessoaBolsaLegado> controladorOrdemBolsa;

    @Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private PapelPessoaDao papelPessoaDao;

    private List<PessoaBolsaLegado> listaBolsas;

    private PessoaBolsaLegado bolsaPosDoc;

    @PostConstruct
    private void init() {
        posDocValidador.isAutorizadoOperacao();

        getGenericDao().checkExitencia(PosDoc.class, getParameterLong("idPosDoc"));
        obj = getGenericDao().findByPrimaryKey(PosDoc.class, getParameterLong("idPosDoc"));
        obj.getPessoa().setCorreioEletronico(correioEletronicoDao.findCorreioEletronicoByPessoa(obj.getPessoa().getId()));

        resetDadosBolsa();

        carregaBolsasDeclaratorias();
    }

    private void carregaBolsasDeclaratorias() {
        List<BolsaDeclaratoria> bolsasDeclaratorias = bolsaServiceHelper.getHistoricoBolsasByIdentificadorRegistrado(obj.getPessoa().getDsIdentificadorRegistrado()).getBolsasDeclaratorias();

        for (BolsaDeclaratoria b : bolsasDeclaratorias) {
            PessoaBolsaLegado bolsaLegado = new PessoaBolsaLegado();

            bolsaLegado.setRelacionamento(new RelacionamentoPessoa());
            bolsaLegado.getRelacionamento().setSuperPapel(new PapelPessoa());

            bolsaLegado.setId(b.getIdBolsa());
            bolsaLegado.setSgIes(b.getSiglaIESEstudo());
            bolsaLegado.getRelacionamento().setSuperPapel(papelPessoaDao.findByPapelPessoa(b.getIdIESEstudo()));
            bolsaLegado.setInicioBolsa(b.getInicioBolsa().toGregorianCalendar().getTime());
            bolsaLegado.setFimBolsa(b.getFimBolsa().toGregorianCalendar().getTime());

            if(bolsaLegado.getFimBolsa().after(CalendarUtil.descartarHoras(new Date())) || bolsaLegado.getFimBolsa().equals(CalendarUtil.descartarHoras(new Date())))
                bolsaLegado.setSituacao(PessoaBolsaLegado.ATIVA);
            else
                bolsaLegado.setSituacao(PessoaBolsaLegado.CANCELADA);

            bolsaLegado.setIndexColecao(controladorOrdemBolsa.proximoIndice());
            controladorOrdemBolsa.adicionaItem(bolsaLegado);
        }
    }

    public void resetDadosBolsa(){
        bolsaPosDoc = new PessoaBolsaLegado();
        bolsaPosDoc.setIndexColecao(0);
        bolsaPosDoc.setRelacionamento(new RelacionamentoPessoa());
        bolsaPosDoc.getRelacionamento().setSuperPapel(new PapelPessoa());
    }

    public String cadastrarBolsas() throws DAOException {
        for (OrdemItemListagem<PessoaBolsaLegado> item : controladorOrdemBolsa.getItens())
            listaBolsas.add(item.getObjeto());

        servicoPessoaBolsa.associarBolsaDeclaratoriaPosDoc(obj, listaBolsas);

        addMensagemInformacao("Bolsa(s) Declaratória(s) associada(s) ao Pós-Doc com sucesso.");

        return redirect(LISTAGEM_POS_DOC);
    }

    public void adicionarBolsa() {
        setarValoresBolsa();

        bolsaPosDoc.setIndexColecao(controladorOrdemBolsa.proximoIndice());
        controladorOrdemBolsa.adicionaItem(bolsaPosDoc);

        resetDadosBolsa();
    }

    public void preAlterarBolsa() {
        bolsaPosDoc = CloneUtil.clone(controladorOrdemBolsa.getObjeto(getParameterInt("nrOrdem")));
    }

    public void alterarBolsa() {
        setarValoresBolsa();

        controladorOrdemBolsa.substituiItem(bolsaPosDoc.getIndexColecao(), bolsaPosDoc);

        resetDadosBolsa();
    }

    private boolean setarValoresBolsa() {
        if (!validateAdicionarBolsa())
            return true;

        if(bolsaPosDoc.getFimBolsa().after(CalendarUtil.descartarHoras(new Date())) || bolsaPosDoc.getFimBolsa().equals(CalendarUtil.descartarHoras(new Date())))
            bolsaPosDoc.setSituacao(PessoaBolsaLegado.ATIVA);
        else
            bolsaPosDoc.setSituacao(PessoaBolsaLegado.CANCELADA);

        bolsaPosDoc.setSgIes(getProgramaIesAtual().getInstituicaoEnsino().getSgInstituicaoEnsino());
        bolsaPosDoc.getRelacionamento().setSuperPapel(papelPessoaDao.findByPapelPessoa(bolsaPosDoc.getRelacionamento().getSuperPapel().getId()));
        return false;
    }

    public void removerBolsa() {
        controladorOrdemBolsa.removeItem(getParameterInt("nrOrdem"));
        resetDadosBolsa();
    }

    public boolean validateAdicionarBolsa() {
        erros = new ListaMensagens();

        ValidatorUtil.validateRequired(bolsaPosDoc.getRelacionamento().getSuperPapel(), "Financiador (Documento)", erros);

        if (ValidatorUtil.validateRequiredData(bolsaPosDoc.getInicioBolsa(), "Início da Bolsa", erros)) {
            ValidatorUtil.validaDataMaiorDataAtual(bolsaPosDoc.getInicioBolsa(), "Início da Bolsa", erros);

            if (ValidatorUtil.validateRequiredData(bolsaPosDoc.getFimBolsa(), "Fim da Bolsa", erros))
                ValidatorUtil.validaOrdemTemporalDatas(bolsaPosDoc.getInicioBolsa(), bolsaPosDoc.getFimBolsa(), true, "Período da bolsa", erros);
        }

        addMensagens(erros);
        return erros.isEmpty();
    }

    public List<SelectItem> getFinanciadores() throws Exception{
        return toSelectItens(getDao(FinanciadorDao.class).findByPrograma(getProgramaAtual().getId(), false, null), "id", "descricaoNomeDocumento");
    }

    public PessoaBolsaLegado getBolsaPosDoc() {
        return bolsaPosDoc;
    }

    public void setBolsaPosDoc(PessoaBolsaLegado bolsaPosDoc) {
        this.bolsaPosDoc = bolsaPosDoc;
    }

    public ControladorOrdemItensListagem<PessoaBolsaLegado> getControladorOrdemBolsa() {
        return controladorOrdemBolsa;
    }

    public void setControladorOrdemBolsa(ControladorOrdemItensListagem<PessoaBolsaLegado> controladorOrdemBolsa) {
        this.controladorOrdemBolsa = controladorOrdemBolsa;
    }
}