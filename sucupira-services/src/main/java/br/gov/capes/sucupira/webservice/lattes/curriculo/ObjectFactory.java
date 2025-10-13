
package br.gov.capes.sucupira.webservice.lattes.curriculo;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the extracaocv.cvlattes.cnpq.br.wsdl package. 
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

    private final static QName _ExtrairItensResponse_QNAME = new QName("http://br.cnpq.cvlattes.extracaocv/wsdl", "extrairItensResponse");
    private final static QName _GetItensDisponiveisResponse_QNAME = new QName("http://br.cnpq.cvlattes.extracaocv/wsdl", "getItensDisponiveisResponse");
    private final static QName _ExtrairItens_QNAME = new QName("http://br.cnpq.cvlattes.extracaocv/wsdl", "extrairItens");
    private final static QName _GetItensDisponiveis_QNAME = new QName("http://br.cnpq.cvlattes.extracaocv/wsdl", "getItensDisponiveis");
    private final static QName _WSCVLattesFault_QNAME = new QName("http://br.cnpq.cvlattes.extracaocv/wsdl", "WSCVLattesFault");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: extracaocv.cvlattes.cnpq.br.wsdl
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link GetItensDisponiveis }
     * 
     */
    public GetItensDisponiveis createGetItensDisponiveis() {
        return new GetItensDisponiveis();
    }

    /**
     * Create an instance of {@link WscvLattesFault }
     * 
     */
    public WscvLattesFault createWscvLattesFault() {
        return new WscvLattesFault();
    }

    /**
     * Create an instance of {@link ExtrairItens }
     * 
     */
    public ExtrairItens createExtrairItens() {
        return new ExtrairItens();
    }

    /**
     * Create an instance of {@link GetItensDisponiveisResponse }
     * 
     */
    public GetItensDisponiveisResponse createGetItensDisponiveisResponse() {
        return new GetItensDisponiveisResponse();
    }

    /**
     * Create an instance of {@link ExtrairItensResponse }
     * 
     */
    public ExtrairItensResponse createExtrairItensResponse() {
        return new ExtrairItensResponse();
    }

    /**
     * Create an instance of {@link ParametroDTOImpl }
     * 
     */
    public ParametroDTOImpl createParametroDTOImpl() {
        return new ParametroDTOImpl();
    }

    /**
     * Create an instance of {@link CvLattesRequest }
     * 
     */
    public CvLattesRequest createCvLattesRequest() {
        return new CvLattesRequest();
    }

    /**
     * Create an instance of {@link CvLattesResponse }
     * 
     */
    public CvLattesResponse createCvLattesResponse() {
        return new CvLattesResponse();
    }

    /**
     * Create an instance of {@link ParametroItemResponse }
     * 
     */
    public ParametroItemResponse createParametroItemResponse() {
        return new ParametroItemResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ExtrairItensResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://br.cnpq.cvlattes.extracaocv/wsdl", name = "extrairItensResponse")
    public JAXBElement<ExtrairItensResponse> createExtrairItensResponse(ExtrairItensResponse value) {
        return new JAXBElement<ExtrairItensResponse>(_ExtrairItensResponse_QNAME, ExtrairItensResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetItensDisponiveisResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://br.cnpq.cvlattes.extracaocv/wsdl", name = "getItensDisponiveisResponse")
    public JAXBElement<GetItensDisponiveisResponse> createGetItensDisponiveisResponse(GetItensDisponiveisResponse value) {
        return new JAXBElement<GetItensDisponiveisResponse>(_GetItensDisponiveisResponse_QNAME, GetItensDisponiveisResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ExtrairItens }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://br.cnpq.cvlattes.extracaocv/wsdl", name = "extrairItens")
    public JAXBElement<ExtrairItens> createExtrairItens(ExtrairItens value) {
        return new JAXBElement<ExtrairItens>(_ExtrairItens_QNAME, ExtrairItens.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetItensDisponiveis }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://br.cnpq.cvlattes.extracaocv/wsdl", name = "getItensDisponiveis")
    public JAXBElement<GetItensDisponiveis> createGetItensDisponiveis(GetItensDisponiveis value) {
        return new JAXBElement<GetItensDisponiveis>(_GetItensDisponiveis_QNAME, GetItensDisponiveis.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link WscvLattesFault }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://br.cnpq.cvlattes.extracaocv/wsdl", name = "WSCVLattesFault")
    public JAXBElement<WscvLattesFault> createWSCVLattesFault(WscvLattesFault value) {
        return new JAXBElement<WscvLattesFault>(_WSCVLattesFault_QNAME, WscvLattesFault.class, null, value);
    }

}
