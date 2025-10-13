package br.gov.capes.arq.seguranca.cliente;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;

import br.gov.capes.arq.seguranca.dominio.Aplicacao;
import br.gov.capes.arq.seguranca.dominio.Autorizacao;
import br.gov.capes.arq.seguranca.dominio.Base;
import br.gov.capes.arq.seguranca.dominio.CasoUso;
import br.gov.capes.arq.seguranca.dominio.Classe;
import br.gov.capes.arq.seguranca.dominio.EstruturaFiltro;
import br.gov.capes.arq.seguranca.dominio.Filtro;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.seguranca.dominio.Transacao;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.services.MessageWebService;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the br.gov.capes.sucupira.seguranca.cliente package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 * @author Mário Melo
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _AutenticaByUsuarioSenha_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "autenticaByUsuarioSenha");
    private final static QName _ConfiguracaoAplicacao_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "configuracaoAplicacao");
    private final static QName _ConfiguracaoGrupoResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "configuracaoGrupoResponse");
    private final static QName _TransacaoDTO_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "transacaoDTO");
    private final static QName _AtribuirGrupoResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "atribuirGrupoResponse");
    private final static QName _AutenticaByUsuarioSenhaResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "autenticaByUsuarioSenhaResponse");
    private final static QName _ConfiguracaoAplicacaoResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "configuracaoAplicacaoResponse");
    private final static QName _UsuarioDTO_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "usuarioDTO");
    private final static QName _DesatribuirGrupoResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "desatribuirGrupoResponse");
    private final static QName _DesatribuirGrupo_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "desatribuirGrupo");
    private final static QName _ConfiguracaoGrupo_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "configuracaoGrupo");
    private final static QName _Exception_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "Exception");
    private final static QName _AtribuirGrupo_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "atribuirGrupo");
    private final static QName _BuscaPermissoes_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "buscaPermissoes");
    private final static QName _BuscaPermissoesResponse_QNAME = new QName("http://segurancasicapes.hom.capes.gov.br/seguranca", "buscaPermissoesResponse");
    
    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: br.gov.capes.sucupira.seguranca.cliente
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link CasoUso }
     * 
     */
    public CasoUso createCasoUso() {
        return new CasoUso();
    }

    /**
     * Create an instance of {@link Grupo }
     * 
     */
    public Grupo createGrupo() {
        return new Grupo();
    }

    /**
     * Create an instance of {@link Aplicacao }
     * 
     */
    public Aplicacao createAplicacao() {
        return new Aplicacao();
    }

    /**
     * Create an instance of {@link Usuario }
     * 
     */
    public Usuario createUsuario() {
        return new Usuario();
    }

    /**
     * Create an instance of {@link ConfiguracaoGrupo }
     * 
     */
    public ConfiguracaoGrupo createConfiguracaoGrupo() {
        return new ConfiguracaoGrupo();
    }

    /**
     * Create an instance of {@link Exception }
     * 
     */
    public MessageWebService createException() {
        return new MessageWebService();
    }

    /**
     * Create an instance of {@link AtribuirGrupo }
     * 
     */
    public AtribuirGrupo createAtribuirGrupo() {
        return new AtribuirGrupo();
    }

    /**
     * Create an instance of {@link DesatribuirGrupoResponse }
     * 
     */
    public DesatribuirGrupoResponse createDesatribuirGrupoResponse() {
        return new DesatribuirGrupoResponse();
    }

    /**
     * Create an instance of {@link DesatribuirGrupo }
     * 
     */
    public DesatribuirGrupo createDesatribuirGrupo() {
        return new DesatribuirGrupo();
    }

    /**
     * Create an instance of {@link ConfiguracaoGrupoResponse }
     * 
     */
    public ConfiguracaoGrupoResponse createConfiguracaoGrupoResponse() {
        return new ConfiguracaoGrupoResponse();
    }

    /**
     * Create an instance of {@link Transacao }
     * 
     */
    public Transacao createTransacao() {
        return new Transacao();
    }

    /**
     * Create an instance of {@link AtribuirGrupoResponse }
     * 
     */
    public AtribuirGrupoResponse createAtribuirGrupoResponse() {
        return new AtribuirGrupoResponse();
    }

    /**
     * Create an instance of {@link AutenticaByUsuarioSenhaResponse }
     * 
     */
    public AutenticaByUsuarioSenhaResponse createAutenticaByUsuarioSenhaResponse() {
        return new AutenticaByUsuarioSenhaResponse();
    }

    /**
     * Create an instance of {@link ConfiguracaoAplicacaoResponse }
     * 
     */
    public ConfiguracaoAplicacaoResponse createConfiguracaoAplicacaoResponse() {
        return new ConfiguracaoAplicacaoResponse();
    }

    /**
     * Create an instance of {@link AutenticaByUsuarioSenha }
     * 
     */
    public AutenticaByUsuarioSenha createAutenticaByUsuarioSenha() {
        return new AutenticaByUsuarioSenha();
    }

    /**
     * Create an instance of {@link ConfiguracaoAplicacao }
     * 
     */
    public ConfiguracaoAplicacao createConfiguracaoAplicacao() {
        return new ConfiguracaoAplicacao();
    }

    /**
     * Create an instance of {@link BaseDTO }
     * 
     */
    public Base createBaseDTO() {
        return new Base();
    }

    /**
     * Create an instance of {@link EstruturaFiltro }
     * 
     */
    public EstruturaFiltro createEstruturaFiltro() {
        return new EstruturaFiltro();
    }

    /**
     * Create an instance of {@link Classe }
     * 
     */
    public Classe createClasse() {
        return new Classe();
    }

    /**
     * Create an instance of {@link Filtro }
     * 
     */
    public Filtro createFiltro() {
        return new Filtro();
    }

    /**
     * Create an instance of {@link Autorizacao }
     * 
     */
    public Autorizacao createAutorizacao() {
        return new Autorizacao();
    }

    /**
     * Create an instance of {@link CasoUso.Transacoes }
     * 
     */
    public CasoUso.Transacoes createCasoUsoTransacoes() {
        return new CasoUso.Transacoes();
    }

    /**
     * Create an instance of {@link Grupo.Autorizacoes }
     * 
     */
    public Grupo.Autorizacoes createGrupoAutorizacoes() {
        return new Grupo.Autorizacoes();
    }

    /**
     * Create an instance of {@link Aplicacao.CasosUso }
     * 
     */
    public Aplicacao.CasosUso createAplicacaoCasosUso() {
        return new Aplicacao.CasosUso();
    }

    /**
     * Create an instance of {@link Aplicacao.EstruturaFiltros }
     * 
     */
    public Aplicacao.EstruturaFiltros createAplicacaoEstruturaFiltros() {
        return new Aplicacao.EstruturaFiltros();
    }

    /**
     * Create an instance of {@link Usuario.CasosUso }
     * 
     */
    public Usuario.CasosUso createUsuarioCasosUso() {
        return new Usuario.CasosUso();
    }

    /**
     * Create an instance of {@link Usuario.Filtros }
     * 
     */
    public Usuario.Filtros createUsuarioFiltros() {
        return new Usuario.Filtros();
    }

    /**
     * Create an instance of {@link Usuario.Grupos }
     * 
     */
    public Usuario.Grupos createUsuarioGrupos() {
        return new Usuario.Grupos();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AutenticaByUsuarioSenha }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "buscaPermissoes")
    public JAXBElement<BuscaPermissoes> createBuscaPermissoes(BuscaPermissoes value) {
        return new JAXBElement<BuscaPermissoes>(_BuscaPermissoes_QNAME, BuscaPermissoes.class, null, value);
    }
    
    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AutenticaByUsuarioSenha }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "buscaPermissoesResponse")
    public JAXBElement<BuscaPermissoesResponse> createBuscaPermissoesResponse(BuscaPermissoesResponse value) {
        return new JAXBElement<BuscaPermissoesResponse>(_BuscaPermissoesResponse_QNAME, BuscaPermissoesResponse.class, null, value);
    }
    
    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AutenticaByUsuarioSenha }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "autenticaByUsuarioSenha")
    public JAXBElement<AutenticaByUsuarioSenha> createAutenticaByUsuarioSenha(AutenticaByUsuarioSenha value) {
        return new JAXBElement<AutenticaByUsuarioSenha>(_AutenticaByUsuarioSenha_QNAME, AutenticaByUsuarioSenha.class, null, value);
    }
    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConfiguracaoAplicacao }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "configuracaoAplicacao")
    public JAXBElement<ConfiguracaoAplicacao> createConfiguracaoAplicacao(ConfiguracaoAplicacao value) {
        return new JAXBElement<ConfiguracaoAplicacao>(_ConfiguracaoAplicacao_QNAME, ConfiguracaoAplicacao.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConfiguracaoGrupoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "configuracaoGrupoResponse")
    public JAXBElement<ConfiguracaoGrupoResponse> createConfiguracaoGrupoResponse(ConfiguracaoGrupoResponse value) {
        return new JAXBElement<ConfiguracaoGrupoResponse>(_ConfiguracaoGrupoResponse_QNAME, ConfiguracaoGrupoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Transacao }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "transacaoDTO")
    public JAXBElement<Transacao> createTransacaoDTO(Transacao value) {
        return new JAXBElement<Transacao>(_TransacaoDTO_QNAME, Transacao.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AtribuirGrupoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "atribuirGrupoResponse")
    public JAXBElement<AtribuirGrupoResponse> createAtribuirGrupoResponse(AtribuirGrupoResponse value) {
        return new JAXBElement<AtribuirGrupoResponse>(_AtribuirGrupoResponse_QNAME, AtribuirGrupoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AutenticaByUsuarioSenhaResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "autenticaByUsuarioSenhaResponse")
    public JAXBElement<AutenticaByUsuarioSenhaResponse> createAutenticaByUsuarioSenhaResponse(AutenticaByUsuarioSenhaResponse value) {
        return new JAXBElement<AutenticaByUsuarioSenhaResponse>(_AutenticaByUsuarioSenhaResponse_QNAME, AutenticaByUsuarioSenhaResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConfiguracaoAplicacaoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "configuracaoAplicacaoResponse")
    public JAXBElement<ConfiguracaoAplicacaoResponse> createConfiguracaoAplicacaoResponse(ConfiguracaoAplicacaoResponse value) {
        return new JAXBElement<ConfiguracaoAplicacaoResponse>(_ConfiguracaoAplicacaoResponse_QNAME, ConfiguracaoAplicacaoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Usuario }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "usuarioDTO")
    public JAXBElement<Usuario> createUsuarioDTO(Usuario value) {
        return new JAXBElement<Usuario>(_UsuarioDTO_QNAME, Usuario.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link DesatribuirGrupoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "desatribuirGrupoResponse")
    public JAXBElement<DesatribuirGrupoResponse> createDesatribuirGrupoResponse(DesatribuirGrupoResponse value) {
        return new JAXBElement<DesatribuirGrupoResponse>(_DesatribuirGrupoResponse_QNAME, DesatribuirGrupoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link DesatribuirGrupo }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "desatribuirGrupo")
    public JAXBElement<DesatribuirGrupo> createDesatribuirGrupo(DesatribuirGrupo value) {
        return new JAXBElement<DesatribuirGrupo>(_DesatribuirGrupo_QNAME, DesatribuirGrupo.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConfiguracaoGrupo }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "configuracaoGrupo")
    public JAXBElement<ConfiguracaoGrupo> createConfiguracaoGrupo(ConfiguracaoGrupo value) {
        return new JAXBElement<ConfiguracaoGrupo>(_ConfiguracaoGrupo_QNAME, ConfiguracaoGrupo.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Exception }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "Exception")
    public JAXBElement<MessageWebService> createException(MessageWebService value) {
        return new JAXBElement<MessageWebService>(_Exception_QNAME, MessageWebService.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link AtribuirGrupo }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca", name = "atribuirGrupo")
    public JAXBElement<AtribuirGrupo> createAtribuirGrupo(AtribuirGrupo value) {
        return new JAXBElement<AtribuirGrupo>(_AtribuirGrupo_QNAME, AtribuirGrupo.class, null, value);
    }

}
