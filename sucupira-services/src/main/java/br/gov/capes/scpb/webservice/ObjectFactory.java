
package br.gov.capes.scpb.webservice;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the br.gov.capes.scpb.webservice package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _BuscadorException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "BuscadorException");
    private final static QName _CancelarBolsaDiscenteResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "cancelarBolsaDiscenteResponse");
    private final static QName _IsSacFechado_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "isSacFechado");
    private final static QName _LimiteMaximoDeParametrosAtingidoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "LimiteMaximoDeParametrosAtingidoException");
    private final static QName _ParametroInvalidoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "ParametroInvalidoException");
    private final static QName _RecuperarVersaoAtualDoServico_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "recuperarVersaoAtualDoServico");
    private final static QName _Exception_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "Exception");
    private final static QName _ScbaException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "ScbaException");
    private final static QName _GetHistoricoPagamentosByIdentificadorRegistrado_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getHistoricoPagamentosByIdentificadorRegistrado");
    private final static QName _DiscenteNaoCadastradoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "DiscenteNaoCadastradoException");
    private final static QName _BolsaSac_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "bolsaSac");
    private final static QName _CancelarBolsaDiscente_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "cancelarBolsaDiscente");
    private final static QName _IsSacFechadoResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "isSacFechadoResponse");
    private final static QName _SacFechadoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "SacFechadoException");
    private final static QName _GetHistoricoPagamentosByIdentificadorRegistradoResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getHistoricoPagamentosByIdentificadorRegistradoResponse");
    private final static QName _DiscenteNaoPosGraduandoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "DiscenteNaoPosGraduandoException");
    private final static QName _GetBolsasByIdentificadorRegistrado_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getBolsasByIdentificadorRegistrado");
    private final static QName _GetBolsasByIdentificadorRegistradoEmLote_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getBolsasByIdentificadorRegistradoEmLote");
    private final static QName _GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse");
    private final static QName _GetBolsasByIdentificadorRegistradoResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getBolsasByIdentificadorRegistradoResponse");
    private final static QName _ParametroObrigatorioNaoInformadoException_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "ParametroObrigatorioNaoInformadoException");
    private final static QName _GetHistoricoPagamentosByIdentificadorRegistradoEmLote_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getHistoricoPagamentosByIdentificadorRegistradoEmLote");
    private final static QName _GetBolsasByIdentificadorRegistradoEmLoteResponse_QNAME = new QName("http://webservice.scpb.capes.gov.br/", "getBolsasByIdentificadorRegistradoEmLoteResponse");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: br.gov.capes.scpb.webservice
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link ParametroInvalidoException }
     * 
     */
    public ParametroInvalidoException createParametroInvalidoException() {
        return new ParametroInvalidoException();
    }

    /**
     * Create an instance of {@link ScbaException }
     * 
     */
    public ScbaException createScbaException() {
        return new ScbaException();
    }

    /**
     * Create an instance of {@link Exception }
     * 
     */
    public Exception createException() {
        return new Exception();
    }

    /**
     * Create an instance of {@link DiscenteNaoCadastradoException }
     * 
     */
    public DiscenteNaoCadastradoException createDiscenteNaoCadastradoException() {
        return new DiscenteNaoCadastradoException();
    }

    /**
     * Create an instance of {@link GetHistoricoPagamentosByIdentificadorRegistrado }
     * 
     */
    public GetHistoricoPagamentosByIdentificadorRegistrado createGetHistoricoPagamentosByIdentificadorRegistrado() {
        return new GetHistoricoPagamentosByIdentificadorRegistrado();
    }

    /**
     * Create an instance of {@link BolsaSac }
     * 
     */
    public BolsaSac createBolsaSac() {
        return new BolsaSac();
    }

    /**
     * Create an instance of {@link CancelarBolsaDiscente }
     * 
     */
    public CancelarBolsaDiscente createCancelarBolsaDiscente() {
        return new CancelarBolsaDiscente();
    }

    /**
     * Create an instance of {@link IsSacFechadoResponse }
     * 
     */
    public IsSacFechadoResponse createIsSacFechadoResponse() {
        return new IsSacFechadoResponse();
    }

    /**
     * Create an instance of {@link BuscadorException }
     * 
     */
    public BuscadorException createBuscadorException() {
        return new BuscadorException();
    }

    /**
     * Create an instance of {@link CancelarBolsaDiscenteResponse }
     * 
     */
    public CancelarBolsaDiscenteResponse createCancelarBolsaDiscenteResponse() {
        return new CancelarBolsaDiscenteResponse();
    }

    /**
     * Create an instance of {@link IsSacFechado }
     * 
     */
    public IsSacFechado createIsSacFechado() {
        return new IsSacFechado();
    }

    /**
     * Create an instance of {@link SacFechadoException }
     * 
     */
    public SacFechadoException createSacFechadoException() {
        return new SacFechadoException();
    }

    /**
     * Create an instance of {@link GetHistoricoPagamentosByIdentificadorRegistradoResponse }
     * 
     */
    public GetHistoricoPagamentosByIdentificadorRegistradoResponse createGetHistoricoPagamentosByIdentificadorRegistradoResponse() {
        return new GetHistoricoPagamentosByIdentificadorRegistradoResponse();
    }

    /**
     * Create an instance of {@link DiscenteNaoPosGraduandoException }
     * 
     */
    public DiscenteNaoPosGraduandoException createDiscenteNaoPosGraduandoException() {
        return new DiscenteNaoPosGraduandoException();
    }

    /**
     * Create an instance of {@link GetBolsasByIdentificadorRegistrado }
     * 
     */
    public GetBolsasByIdentificadorRegistrado createGetBolsasByIdentificadorRegistrado() {
        return new GetBolsasByIdentificadorRegistrado();
    }

    /**
     * Create an instance of {@link GetBolsasByIdentificadorRegistradoEmLote }
     * 
     */
    public GetBolsasByIdentificadorRegistradoEmLote createGetBolsasByIdentificadorRegistradoEmLote() {
        return new GetBolsasByIdentificadorRegistradoEmLote();
    }

    /**
     * Create an instance of {@link GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse }
     * 
     */
    public GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse createGetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse() {
        return new GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse();
    }

    /**
     * Create an instance of {@link GetBolsasByIdentificadorRegistradoResponse }
     * 
     */
    public GetBolsasByIdentificadorRegistradoResponse createGetBolsasByIdentificadorRegistradoResponse() {
        return new GetBolsasByIdentificadorRegistradoResponse();
    }

    /**
     * Create an instance of {@link GetHistoricoPagamentosByIdentificadorRegistradoEmLote }
     * 
     */
    public GetHistoricoPagamentosByIdentificadorRegistradoEmLote createGetHistoricoPagamentosByIdentificadorRegistradoEmLote() {
        return new GetHistoricoPagamentosByIdentificadorRegistradoEmLote();
    }

    /**
     * Create an instance of {@link ParametroObrigatorioNaoInformadoException }
     * 
     */
    public ParametroObrigatorioNaoInformadoException createParametroObrigatorioNaoInformadoException() {
        return new ParametroObrigatorioNaoInformadoException();
    }

    /**
     * Create an instance of {@link GetBolsasByIdentificadorRegistradoEmLoteResponse }
     * 
     */
    public GetBolsasByIdentificadorRegistradoEmLoteResponse createGetBolsasByIdentificadorRegistradoEmLoteResponse() {
        return new GetBolsasByIdentificadorRegistradoEmLoteResponse();
    }

    /**
     * Create an instance of {@link BolsaSacLegado }
     * 
     */
    public BolsaSacLegado createBolsaSacLegado() {
        return new BolsaSacLegado();
    }

    /**
     * Create an instance of {@link NovaBolsaParalela }
     * 
     */
    public NovaBolsaParalela createNovaBolsaParalela() {
        return new NovaBolsaParalela();
    }

    /**
     * Create an instance of {@link PagamentoEfetuadoDTO }
     * 
     */
    public PagamentoEfetuadoDTO createPagamentoEfetuadoDTO() {
        return new PagamentoEfetuadoDTO();
    }

    /**
     * Create an instance of {@link Detalhamento }
     * 
     */
    public Detalhamento createDetalhamento() {
        return new Detalhamento();
    }

    /**
     * Create an instance of {@link PagamentoCnpq }
     * 
     */
    public PagamentoCnpq createPagamentoCnpq() {
        return new PagamentoCnpq();
    }

    /**
     * Create an instance of {@link BolsaExteriorLegado }
     * 
     */
    public BolsaExteriorLegado createBolsaExteriorLegado() {
        return new BolsaExteriorLegado();
    }

    /**
     * Create an instance of {@link BolsaSacProjeto }
     * 
     */
    public BolsaSacProjeto createBolsaSacProjeto() {
        return new BolsaSacProjeto();
    }

    /**
     * Create an instance of {@link BolsaScba }
     * 
     */
    public BolsaScba createBolsaScba() {
        return new BolsaScba();
    }

    /**
     * Create an instance of {@link BolsaSgbFnde }
     * 
     */
    public BolsaSgbFnde createBolsaSgbFnde() {
        return new BolsaSgbFnde();
    }

    /**
     * Create an instance of {@link PagamentosComInterceccaoNaBolsaAtiva }
     * 
     */
    public PagamentosComInterceccaoNaBolsaAtiva createPagamentosComInterceccaoNaBolsaAtiva() {
        return new PagamentosComInterceccaoNaBolsaAtiva();
    }

    /**
     * Create an instance of {@link ParamBuscador }
     * 
     */
    public ParamBuscador createParamBuscador() {
        return new ParamBuscador();
    }

    /**
     * Create an instance of {@link ParamCancelamentoBolsaDiscente }
     * 
     */
    public ParamCancelamentoBolsaDiscente createParamCancelamentoBolsaDiscente() {
        return new ParamCancelamentoBolsaDiscente();
    }

    /**
     * Create an instance of {@link PagamentoSac }
     * 
     */
    public PagamentoSac createPagamentoSac() {
        return new PagamentoSac();
    }

    /**
     * Create an instance of {@link ListaDeDadosDeBolsa }
     * 
     */
    public ListaDeDadosDeBolsa createListaDeDadosDeBolsa() {
        return new ListaDeDadosDeBolsa();
    }

    /**
     * Create an instance of {@link ModalidadeBolsaDTO }
     * 
     */
    public ModalidadeBolsaDTO createModalidadeBolsaDTO() {
        return new ModalidadeBolsaDTO();
    }

    /**
     * Create an instance of {@link PagamentoSacLegado }
     * 
     */
    public PagamentoSacLegado createPagamentoSacLegado() {
        return new PagamentoSacLegado();
    }

    /**
     * Create an instance of {@link ProgramaCapesDTO }
     * 
     */
    public ProgramaCapesDTO createProgramaCapesDTO() {
        return new ProgramaCapesDTO();
    }

    /**
     * Create an instance of {@link ListaDeDadosDePagamentos }
     * 
     */
    public ListaDeDadosDePagamentos createListaDeDadosDePagamentos() {
        return new ListaDeDadosDePagamentos();
    }

    /**
     * Create an instance of {@link PagamentoSacExterior }
     * 
     */
    public PagamentoSacExterior createPagamentoSacExterior() {
        return new PagamentoSacExterior();
    }

    /**
     * Create an instance of {@link DadosBolsa }
     * 
     */
    public DadosBolsa createDadosBolsa() {
        return new DadosBolsa();
    }

    /**
     * Create an instance of {@link BolsaDeclaratoria }
     * 
     */
    public BolsaDeclaratoria createBolsaDeclaratoria() {
        return new BolsaDeclaratoria();
    }

    /**
     * Create an instance of {@link PagamentoScba }
     * 
     */
    public PagamentoScba createPagamentoScba() {
        return new PagamentoScba();
    }

    /**
     * Create an instance of {@link BolsasAtivasCAPES }
     * 
     */
    public BolsasAtivasCAPES createBolsasAtivasCAPES() {
        return new BolsasAtivasCAPES();
    }

    /**
     * Create an instance of {@link PeriodoBolsaDTO }
     * 
     */
    public PeriodoBolsaDTO createPeriodoBolsaDTO() {
        return new PeriodoBolsaDTO();
    }

    /**
     * Create an instance of {@link ParamTempoMaximoPermitido }
     * 
     */
    public ParamTempoMaximoPermitido createParamTempoMaximoPermitido() {
        return new ParamTempoMaximoPermitido();
    }

    /**
     * Create an instance of {@link PagamentoSgb }
     * 
     */
    public PagamentoSgb createPagamentoSgb() {
        return new PagamentoSgb();
    }

    /**
     * Create an instance of {@link BolsaCnpq }
     * 
     */
    public BolsaCnpq createBolsaCnpq() {
        return new BolsaCnpq();
    }

    /**
     * Create an instance of {@link Resumo }
     * 
     */
    public Resumo createResumo() {
        return new Resumo();
    }

    /**
     * Create an instance of {@link DadosPagamento }
     * 
     */
    public DadosPagamento createDadosPagamento() {
        return new DadosPagamento();
    }

    /**
     * Create an instance of {@link BolsaSgbCapes }
     * 
     */
    public BolsaSgbCapes createBolsaSgbCapes() {
        return new BolsaSgbCapes();
    }

    /**
     * Create an instance of {@link SimpleBaseEntity }
     * 
     */
    public SimpleBaseEntity createSimpleBaseEntity() {
        return new SimpleBaseEntity();
    }

    /**
     * Create an instance of {@link ProgramaCapes }
     * 
     */
    public ProgramaCapes createProgramaCapes() {
        return new ProgramaCapes();
    }

    /**
     * Create an instance of {@link PagamentoEfetuado }
     * 
     */
    public PagamentoEfetuado createPagamentoEfetuado() {
        return new PagamentoEfetuado();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link BuscadorException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "BuscadorException")
    public JAXBElement<BuscadorException> createBuscadorException(BuscadorException value) {
        return new JAXBElement<BuscadorException>(_BuscadorException_QNAME, BuscadorException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CancelarBolsaDiscenteResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "cancelarBolsaDiscenteResponse")
    public JAXBElement<CancelarBolsaDiscenteResponse> createCancelarBolsaDiscenteResponse(CancelarBolsaDiscenteResponse value) {
        return new JAXBElement<CancelarBolsaDiscenteResponse>(_CancelarBolsaDiscenteResponse_QNAME, CancelarBolsaDiscenteResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link IsSacFechado }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "isSacFechado")
    public JAXBElement<IsSacFechado> createIsSacFechado(IsSacFechado value) {
        return new JAXBElement<IsSacFechado>(_IsSacFechado_QNAME, IsSacFechado.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ParametroInvalidoException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "ParametroInvalidoException")
    public JAXBElement<ParametroInvalidoException> createParametroInvalidoException(ParametroInvalidoException value) {
        return new JAXBElement<ParametroInvalidoException>(_ParametroInvalidoException_QNAME, ParametroInvalidoException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Exception }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "Exception")
    public JAXBElement<Exception> createException(Exception value) {
        return new JAXBElement<Exception>(_Exception_QNAME, Exception.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ScbaException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "ScbaException")
    public JAXBElement<ScbaException> createScbaException(ScbaException value) {
        return new JAXBElement<ScbaException>(_ScbaException_QNAME, ScbaException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetHistoricoPagamentosByIdentificadorRegistrado }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getHistoricoPagamentosByIdentificadorRegistrado")
    public JAXBElement<GetHistoricoPagamentosByIdentificadorRegistrado> createGetHistoricoPagamentosByIdentificadorRegistrado(GetHistoricoPagamentosByIdentificadorRegistrado value) {
        return new JAXBElement<GetHistoricoPagamentosByIdentificadorRegistrado>(_GetHistoricoPagamentosByIdentificadorRegistrado_QNAME, GetHistoricoPagamentosByIdentificadorRegistrado.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link DiscenteNaoCadastradoException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "DiscenteNaoCadastradoException")
    public JAXBElement<DiscenteNaoCadastradoException> createDiscenteNaoCadastradoException(DiscenteNaoCadastradoException value) {
        return new JAXBElement<DiscenteNaoCadastradoException>(_DiscenteNaoCadastradoException_QNAME, DiscenteNaoCadastradoException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link BolsaSac }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "bolsaSac")
    public JAXBElement<BolsaSac> createBolsaSac(BolsaSac value) {
        return new JAXBElement<BolsaSac>(_BolsaSac_QNAME, BolsaSac.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CancelarBolsaDiscente }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "cancelarBolsaDiscente")
    public JAXBElement<CancelarBolsaDiscente> createCancelarBolsaDiscente(CancelarBolsaDiscente value) {
        return new JAXBElement<CancelarBolsaDiscente>(_CancelarBolsaDiscente_QNAME, CancelarBolsaDiscente.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link IsSacFechadoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "isSacFechadoResponse")
    public JAXBElement<IsSacFechadoResponse> createIsSacFechadoResponse(IsSacFechadoResponse value) {
        return new JAXBElement<IsSacFechadoResponse>(_IsSacFechadoResponse_QNAME, IsSacFechadoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link SacFechadoException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "SacFechadoException")
    public JAXBElement<SacFechadoException> createSacFechadoException(SacFechadoException value) {
        return new JAXBElement<SacFechadoException>(_SacFechadoException_QNAME, SacFechadoException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetHistoricoPagamentosByIdentificadorRegistradoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getHistoricoPagamentosByIdentificadorRegistradoResponse")
    public JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoResponse> createGetHistoricoPagamentosByIdentificadorRegistradoResponse(GetHistoricoPagamentosByIdentificadorRegistradoResponse value) {
        return new JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoResponse>(_GetHistoricoPagamentosByIdentificadorRegistradoResponse_QNAME, GetHistoricoPagamentosByIdentificadorRegistradoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link DiscenteNaoPosGraduandoException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "DiscenteNaoPosGraduandoException")
    public JAXBElement<DiscenteNaoPosGraduandoException> createDiscenteNaoPosGraduandoException(DiscenteNaoPosGraduandoException value) {
        return new JAXBElement<DiscenteNaoPosGraduandoException>(_DiscenteNaoPosGraduandoException_QNAME, DiscenteNaoPosGraduandoException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetBolsasByIdentificadorRegistrado }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getBolsasByIdentificadorRegistrado")
    public JAXBElement<GetBolsasByIdentificadorRegistrado> createGetBolsasByIdentificadorRegistrado(GetBolsasByIdentificadorRegistrado value) {
        return new JAXBElement<GetBolsasByIdentificadorRegistrado>(_GetBolsasByIdentificadorRegistrado_QNAME, GetBolsasByIdentificadorRegistrado.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetBolsasByIdentificadorRegistradoEmLote }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getBolsasByIdentificadorRegistradoEmLote")
    public JAXBElement<GetBolsasByIdentificadorRegistradoEmLote> createGetBolsasByIdentificadorRegistradoEmLote(GetBolsasByIdentificadorRegistradoEmLote value) {
        return new JAXBElement<GetBolsasByIdentificadorRegistradoEmLote>(_GetBolsasByIdentificadorRegistradoEmLote_QNAME, GetBolsasByIdentificadorRegistradoEmLote.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse")
    public JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse> createGetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse(GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse value) {
        return new JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse>(_GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse_QNAME, GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetBolsasByIdentificadorRegistradoResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getBolsasByIdentificadorRegistradoResponse")
    public JAXBElement<GetBolsasByIdentificadorRegistradoResponse> createGetBolsasByIdentificadorRegistradoResponse(GetBolsasByIdentificadorRegistradoResponse value) {
        return new JAXBElement<GetBolsasByIdentificadorRegistradoResponse>(_GetBolsasByIdentificadorRegistradoResponse_QNAME, GetBolsasByIdentificadorRegistradoResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ParametroObrigatorioNaoInformadoException }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "ParametroObrigatorioNaoInformadoException")
    public JAXBElement<ParametroObrigatorioNaoInformadoException> createParametroObrigatorioNaoInformadoException(ParametroObrigatorioNaoInformadoException value) {
        return new JAXBElement<ParametroObrigatorioNaoInformadoException>(_ParametroObrigatorioNaoInformadoException_QNAME, ParametroObrigatorioNaoInformadoException.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetHistoricoPagamentosByIdentificadorRegistradoEmLote }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getHistoricoPagamentosByIdentificadorRegistradoEmLote")
    public JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoEmLote> createGetHistoricoPagamentosByIdentificadorRegistradoEmLote(GetHistoricoPagamentosByIdentificadorRegistradoEmLote value) {
        return new JAXBElement<GetHistoricoPagamentosByIdentificadorRegistradoEmLote>(_GetHistoricoPagamentosByIdentificadorRegistradoEmLote_QNAME, GetHistoricoPagamentosByIdentificadorRegistradoEmLote.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetBolsasByIdentificadorRegistradoEmLoteResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://webservice.scpb.capes.gov.br/", name = "getBolsasByIdentificadorRegistradoEmLoteResponse")
    public JAXBElement<GetBolsasByIdentificadorRegistradoEmLoteResponse> createGetBolsasByIdentificadorRegistradoEmLoteResponse(GetBolsasByIdentificadorRegistradoEmLoteResponse value) {
        return new JAXBElement<GetBolsasByIdentificadorRegistradoEmLoteResponse>(_GetBolsasByIdentificadorRegistradoEmLoteResponse_QNAME, GetBolsasByIdentificadorRegistradoEmLoteResponse.class, null, value);
    }

}
