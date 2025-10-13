package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.*;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRecurso;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRecursoInformacaoAdicional;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Named
@SessionScoped
public class ManterRecursoInformacaoAdicionalMBean extends SucupiraMBean<RecursoInformacaoAdicional> {

    private static final String ADICIONAR_INFORMACOES = "/gestao_recursos/manutencaoRecurso/adicionarInformacoes";

    private TipoRecursoDocumento tpRecursoDocumento;

    private Boolean exibirPortalPublico;

    private UploadedFile uploader;

    @EJB
    private ProcessadorRecursoInformacaoAdicional processador;

    public void reset(){
        exibirPortalPublico = null;
        obj = null;
        uploader = null;
        tpRecursoDocumento = null;
    }
    public String iniciaAdicionarInformacao(Recurso r){
        reset();
        RecursoInformacaoAdicional ad = new RecursoInformacaoAdicional();
        ad.setDocumentos(new ArrayList<RecursoDocumentoAdicional>());
        ad.setRecurso(r);
        setObj(ad);

        return redirect(ADICIONAR_INFORMACOES);
    }

    public String salvar() throws DAOException, NegocioException{

        if(!validate())
            return null;

        processador.cadastra(obj);

        addMensagemInformacao(MensagemNegocioRecurso.MSG014.getMsg());

        finalizarOperacao();

        return cancelar();
    }

    /**
     * Método executado ao adicionar um anexo
     *
     * @return
     * @throws DAOException
     * @throws IOException
     * @throws SQLException
     * @throws ServicoDocumentosException
     */
    public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException{

        if (!validaAnexo())
            return null;

        if (!validaExistenciaDocumento())
            return null;

        ListaMensagens lista = new ListaMensagens();

        ValidatorUtil.validateRequired(tpRecursoDocumento, "Tipo do Documento", lista);
        ValidatorUtil.validateRequired(exibirPortalPublico, "Documento deve ser exibido no Portal Público?", lista);

        if (!lista.isEmpty()) {
            addMensagens(lista);
            return null;
        }

        Arquivo arquivo = new Arquivo(uploader);
        arquivo.setTipo(RecursoDocumento.TIPO_DOCUMENTO);

        RecursoDocumentoAdicional doc = new RecursoDocumentoAdicional();
        doc.setArquivo(arquivo);
        doc.setTipoRecursoDocumento(tpRecursoDocumento.getId());
        doc.setExibirPortalPublico(exibirPortalPublico);

        obj.getDocumentos().add(doc);

        tpRecursoDocumento = null;
        exibirPortalPublico = null;
        uploader = null;

        return null;
    }

    private boolean validate() throws DAOException, NegocioException{
        ListaMensagens erros = new ListaMensagens();
        boolean existeAlgoPreenchido = false;

        RecursoInformacaoAdicional informacaoAdicional = getObj();

        if(ValidatorUtil.isNotEmpty(informacaoAdicional.getNumeroProcessoSei())) {
            existeAlgoPreenchido = true;
            if(informacaoAdicional.getNumeroProcessoSei().length() != 17)
                erros.addErro("%s : O campo deve possuir 17 caracteres.", "Número Processo SEI");
            try {
                long numToLong = Long.valueOf(informacaoAdicional.getNumeroProcessoSei());
            } catch (NumberFormatException e) {
                erros.addErro(MensagensArquitetura.NUMERO_FORMATO_INVALIDO, "Número Processo SEI", informacaoAdicional.getNumeroProcessoSei());
            }
        }

        if(ValidatorUtil.isNotEmpty(informacaoAdicional.getDocumentos()) || ValidatorUtil.isNotEmpty(informacaoAdicional.getParecerAdicional()))
            existeAlgoPreenchido = true;

        if(!existeAlgoPreenchido)
            erros.addErro("Informe novo número do processo SEI, anexe um arquivo ou insira um parecer adicional.");

        if(!erros.isEmpty())
            addMensagens(erros);

        return existeAlgoPreenchido && erros.isEmpty();
    }

    /**
     * Valida os dados do arquivo anexado
     * @param e
     *
     * @return
     * @throws IOException
     * @throws DAOException
     * @throws SQLException
     * @throws ServicoDocumentosException
     */
    private boolean validaAnexo() throws IOException, DAOException, SQLException, ServicoDocumentosException{
        ListaMensagens lista = new ListaMensagens();

        if(uploader != null){
            if(uploader.getSize() > RecursoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
                lista.addErro(MensagemNegocioRecurso.MSG011.getMsg());

            String extensao = FilenameUtils.getExtension(uploader.getName()).toLowerCase();
            if(!RecursoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
                lista.addErro(MensagemNegocioRecurso.MSG010.getMsg());
        } else {
            lista.addErro(MensagemNegocioRecurso.MSG009.getMsg());
        }

        if (!lista.isEmpty()){
            addMensagens(lista);
            return false;
        }

        return true;
    }

    /**
     * Valida se o documento já foi anexado anteriormente
     * @param e
     *
     * @return
     */
    private boolean validaExistenciaDocumento() {
        ListaMensagens lista = new ListaMensagens();
        for (RecursoDocumentoAdicional rd : obj.getDocumentos()){
            if (uploader.getName().equalsIgnoreCase(rd.getArquivo().getNome())
                    && uploader.getSize() == rd.getArquivo().getTamanho()){
                lista.addErro("O arquivo já foi associado anteriormente.");
                break;
            }
        }

        if (!lista.isEmpty()){
            addMensagens(lista);
            return false;
        }

        return true;
    }

    /**
     * Remove um documento anexado
     *
     * @param documento
     */
    public void removerDocumento(RecursoDocumentoAdicional documento){
        Iterator<RecursoDocumentoAdicional> i = obj.getDocumentos().iterator();
        while(i.hasNext()){
            if (isMesmoConteudoArquivo(i.next().getArquivo(), documento.getArquivo())){
                i.remove();
                break;
            }
        }
    }

    private boolean isMesmoConteudoArquivo(Arquivo a, Arquivo b){
        if (a.getId() > 0 && b.getId() > 0)
            return a.equals(b);

        return a.getNome().equalsIgnoreCase(b.getNome())
                && a.getTamanho() == b.getTamanho()
                && a.getTipo() == b.getTipo();
    }

    public TipoRecursoDocumento getTpRecursoDocumento() {
        return tpRecursoDocumento;
    }

    public void setTpRecursoDocumento(TipoRecursoDocumento tpRecursoDocumento) {
        this.tpRecursoDocumento = tpRecursoDocumento;
    }

    public Boolean getExibirPortalPublico() {
        return exibirPortalPublico;
    }

    public void setExibirPortalPublico(Boolean exibirPortalPublico) {
        this.exibirPortalPublico = exibirPortalPublico;
    }

    public UploadedFile getUploader() {
        return uploader;
    }

    public void setUploader(UploadedFile uploader) {
        this.uploader = uploader;
    }

    public List<SelectItem> getTiposDocumento(){
        return toSelectItens(Arrays.asList(TipoRecursoDocumento.values()));
    }
}
