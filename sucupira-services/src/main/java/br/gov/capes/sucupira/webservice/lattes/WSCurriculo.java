package br.gov.capes.sucupira.webservice.lattes;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

/**
 * Método responsável pela geração de Currículo
 * 
 * @author Mário Melo
 *
 */
@WebService(targetNamespace = "http://ws.servico.repositorio.cnpq.br/", name = "WSCurriculo")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface WSCurriculo {

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getIdentificadorCNPq(
        @WebParam(partName = "cpf", name = "cpf")
        java.lang.String cpf,
        @WebParam(partName = "nomeCompleto", name = "nomeCompleto")
        java.lang.String nomeCompleto,
        @WebParam(partName = "dataNascimento", name = "dataNascimento")
        java.lang.String dataNascimento
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getOcorrenciaCV(
        @WebParam(partName = "id", name = "id")
        java.lang.String id
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public byte[] getCurriculoCompactado(
        @WebParam(partName = "id", name = "id")
        java.lang.String id
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getOcorrenciaCVPorUsuario(
        @WebParam(partName = "id", name = "id")
        java.lang.String id,
        @WebParam(partName = "login", name = "login")
        java.lang.String login
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getIdentificadorCNPqPorUsuario(
        @WebParam(partName = "cpf", name = "cpf")
        java.lang.String cpf,
        @WebParam(partName = "nomeCompleto", name = "nomeCompleto")
        java.lang.String nomeCompleto,
        @WebParam(partName = "dataNascimento", name = "dataNascimento")
        java.lang.String dataNascimento,
        @WebParam(partName = "login", name = "login")
        java.lang.String login
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getDataAtualizacaoCV(
        @WebParam(partName = "id", name = "id")
        java.lang.String id
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public byte[] getCurriculoCompactadoPorUsuario(
        @WebParam(partName = "id", name = "id")
        java.lang.String id,
        @WebParam(partName = "login", name = "login")
        java.lang.String login
    );

    @WebResult(name = "return", targetNamespace = "http://ws.servico.repositorio.cnpq.br/", partName = "return")
    @WebMethod
    public java.lang.String getDataAtualizacaoCVPorUsuario(
        @WebParam(partName = "id", name = "id")
        java.lang.String id,
        @WebParam(partName = "login", name = "login")
        java.lang.String login
    );
}
