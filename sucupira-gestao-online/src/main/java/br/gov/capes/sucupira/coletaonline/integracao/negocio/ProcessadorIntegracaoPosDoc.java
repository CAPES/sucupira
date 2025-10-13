package br.gov.capes.sucupira.coletaonline.integracao.negocio;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;
import br.gov.capes.sucupira.coletaonline.integracao.dto.PosDocIntegracaoResponseDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.PosDocIntegracaoResquest;
import br.gov.capes.sucupira.coletaonline.integracao.exception.DadosInvalidosIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.NaoEncontradaIntegracaoException;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorPosDoc;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Camada de Integração para Pós-Doc.
 * Atua como um ADAPTADOR entre as requisições externas (baseadas em chaves de negócio)
 * e a camada de negócio principal (ProcessadorPosDoc), que opera com entidades persistidas.
 */
@Stateless
public class ProcessadorIntegracaoPosDoc extends AbstractProcessadorIntegracao<String, PosDocIntegracaoResquest, PosDocIntegracaoResponseDto> {

    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private final Logger log = LoggerFactory.getLogger(getClass());

    //<editor-fold defaultstate="collapsed" desc="Injeções de Dependência">
    @Inject
    private PosDocDao posDocDao;

    @Inject
    private PosDocVinculoDao posDocVinculoDao;

    @Inject
    private PessoaFisicaDao pessoaFisicaDao;

    @Inject
    private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;

    @Inject
    private PosDocValidador posDocValidador;

    @Inject
    private ProcessadorPosDoc processadorPosDoc;


    @Override
    protected PosDocIntegracaoResponseDto createInternal(PosDocIntegracaoResquest dto) throws Exception {
        validaDto(dto);

        ProgramaInstituicaoEnsino programaIes = findProgramaIes(dto);
        validaAcessoProgramaIes(programaIes);
        PosDoc posDoc = posDocDao.findByPessoaPrograma(Long.valueOf(dto.getPessoaId()), programaIes.getPrograma().getId());

        if (posDoc == null) {
            log.info("Nenhum Pós-Doc encontrado para pessoaId: {} e programaId: {}. Um novo será criado.", dto.getPessoaId(), dto.getProgramaId());
            posDoc = new PosDoc();
        } else {
            log.info("Pós-Doc ID {} encontrado para a pessoa e programa informados.", posDoc.getId());
        }

        montarPosDoc(posDoc, dto, programaIes);
        salvarPosDoc(posDoc);

        // Após salvar, busca o vínculo específico que foi processado para montar a resposta.
        PosDocVinculo vinculoProcessado = findVinculoProcessado(posDoc.getId(), dto.getDataInicioVinculo());
        return new PosDocIntegracaoResponseDto(posDoc, vinculoProcessado);
    }

    @Override
    protected PosDocIntegracaoResponseDto updateInternal(String id, PosDocIntegracaoResquest dto) throws Exception {
        validaDto(dto);
        ValidatorUtil.validateRequired(id, "Identificador do Pós-Doc", new ListaMensagens());

        PosDoc banco = posDocDao.findByPrimaryKey(PosDoc.class, Long.valueOf(id));
        if (banco == null) {
        	log.error("O Pós-Doc informado (ID: {}) não foi encontrado na Plataforma Sucupira.", id);
        	throw new NaoEncontradaIntegracaoException("O Pós-Doc informado não foi encontrado na Plataforma Sucupira.");
        }
        posDocDao.detach(banco);
        
        ProgramaInstituicaoEnsino programaIes = findProgramaIes(dto);
        validaAcessoProgramaIes(programaIes);
        PosDoc posDoc = posDocDao.findByPessoaPrograma(Long.valueOf(dto.getPessoaId()), programaIes.getPrograma().getId());

        montarPosDoc(posDoc, dto, programaIes);
        salvarPosDoc(posDoc);

        // Após salvar, busca o vínculo específico que foi processado para montar a resposta.
        PosDocVinculo vinculoProcessado = findVinculoProcessado(posDoc.getId(), dto.getDataInicioVinculo());
        return new PosDocIntegracaoResponseDto(posDoc, vinculoProcessado);
    }

    @Override
    protected void deleteInternal(String id) throws Exception {
        ValidatorUtil.validateRequired(id, "Identificador do Pós-Doc", new ListaMensagens());
        
        PosDoc posDoc = posDocDao.findByPrimaryKey(PosDoc.class, Long.valueOf(id));
        if (posDoc == null) {
        	log.error("O Pós-Doc informado (ID: {}) não foi encontrado na Plataforma Sucupira.", id);
        	throw new NaoEncontradaIntegracaoException("O Pós-Doc informado não foi encontrado na Plataforma Sucupira.");
        }
        
        validaAcessoProgramaIes(posDoc.getProgramaInstituicaoEnsino());

        posDocDao.lazyLoadRelacionamentos(posDoc);
        processadorPosDoc.buildVinculosAndAtual(posDoc);
        processadorPosDoc.remover(posDoc);
    }

    /**
     * Orquestra a montagem do objeto PosDoc, traduzindo o DTO para o modelo de domínio
     * e preparando a lista de vínculos para o sub-processador.
     */
    private void montarPosDoc(PosDoc posDoc, PosDocIntegracaoResquest dto, ProgramaInstituicaoEnsino programaIes) throws Exception {
        associarEntidadesPrincipais(posDoc, dto, programaIes);

        PosDocVinculo vinculoDaRequisicao = new PosDocVinculo();
        vinculoDaRequisicao.setDataInicio(parseDate(dto.getDataInicioVinculo()));
        if (ValidatorUtil.isNotEmpty(dto.getDataFimVinculo())) {
            vinculoDaRequisicao.setDataFim(parseDate(dto.getDataFimVinculo()));
        }
        vinculoDaRequisicao.setPosDoc(posDoc);

        List<PosDocVinculo> listaFinalParaSubprocessador = prepararListaDeVinculos(posDoc, vinculoDaRequisicao);
        posDoc.setVinculos(listaFinalParaSubprocessador);
    }

    /**
     * PREPARA a lista de vínculos que representa o "estado final desejado" para ser enviada ao sub-processador.
     * Esta função NÃO realiza a sincronização. Ela apenas traduz a requisição (baseada em data de início)
     * para uma lista de entidades que o sub-processador (ProcessadorPosDoc) entende.
     */
    private List<PosDocVinculo> prepararListaDeVinculos(PosDoc posDoc, PosDocVinculo vinculoDaRequisicao) throws DAOException {
        if (posDoc.getId() <= 0) {
            List<PosDocVinculo> listaInicial = new ArrayList<PosDocVinculo>();
            listaInicial.add(vinculoDaRequisicao);
            return listaInicial;
        }

        List<PosDocVinculo> vinculosAtuais = posDocVinculoDao.findVinculos(posDoc.getId());
        List<PosDocVinculo> listaFinal = new ArrayList<PosDocVinculo>();

        PosDocVinculo ultimoVinculo = null;
        if (vinculosAtuais != null && !vinculosAtuais.isEmpty()) {
        	Collections.sort(vinculosAtuais, new Comparator<PosDocVinculo>() {
        		@Override
        		public int compare(PosDocVinculo o1, PosDocVinculo o2) {
        			// TODO Auto-generated method stub
        			return o1.getDataInicio().compareTo(o2.getDataInicio());
        		}
        	});
        	
        	ultimoVinculo = vinculosAtuais.get(vinculosAtuais.size()-1);
        	listaFinal.addAll(vinculosAtuais);
        }
        
        if ( ValidatorUtil.isNotEmpty(ultimoVinculo) && ( ultimoVinculo.getDataFim() == null || CalendarUtil.isPosteriorDataAtual(ultimoVinculo.getDataFim()) ) ){
        	ultimoVinculo.setDataInicio(vinculoDaRequisicao.getDataInicio());
        	ultimoVinculo.setDataFim(vinculoDaRequisicao.getDataFim());
        	listaFinal.set(listaFinal.size()-1, ultimoVinculo);
        	log.info("Preparando para ATUALIZAR o vínculo com ID {} e data de início {}.", vinculoDaRequisicao.getId(), new SimpleDateFormat(DATE_FORMAT).format(vinculoDaRequisicao.getDataInicio()));
        } else {
        	listaFinal.add(vinculoDaRequisicao);
        	log.info("Preparando para CRIAR um novo vínculo com data de início {}.", new SimpleDateFormat(DATE_FORMAT).format(vinculoDaRequisicao.getDataInicio()));
        }

        return listaFinal;
    }

    private void associarEntidadesPrincipais(PosDoc posDoc, PosDocIntegracaoResquest dto, ProgramaInstituicaoEnsino programaIes) throws Exception {

    	PessoaFisica pessoa = pessoaFisicaDao.findByPrimaryKey(PessoaFisica.class, Long.valueOf(dto.getPessoaId()));
    	
    	if (ValidatorUtil.isNotEmpty(pessoa)) {    		
    		pessoa.setIdentificadoresRegistrados(BeanUtil.getBean(IdentificadorRegistradoDao.class).findAllIdentificadores(pessoa.getId()));
    		pessoa.setEnderecosFisicos(BeanUtil.getBean(EnderecoFisicoDao.class).findEnderecoFisicoByPessoa(pessoa.getId()));
    		pessoa.setTelefones(BeanUtil.getBean(TelefoneDao.class).findTelefonesByPessoa(pessoa.getId()));
    		pessoa.setEnderecosURL(BeanUtil.getBean(EnderecoURLDao.class).findEnderecosByPessoa(pessoa.getId()));
    		pessoa.setEmails(BeanUtil.getBean(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(pessoa.getId()));
    		pessoa.setNomesAbreviados(BeanUtil.getBean(NomeAbntDao.class).findAllByPessoaFisica(pessoa.getId()));
    	}
    	
    	posDoc.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoa);
        posDoc.setProgramaInstituicaoEnsino(programaIes);
        posDoc.setPrograma(programaIes.getPrograma());
        if (ValidatorUtil.isNotEmpty(dto.getInstituicaoEnsinoOrigemId())) {
            InstituicaoEnsino iesOrigem = new InstituicaoEnsino();
            iesOrigem.setId(Long.valueOf(dto.getInstituicaoEnsinoOrigemId()));
            posDoc.setInstituicaoEnsinoOrigem(iesOrigem);
        } else {
            posDoc.setInstituicaoEnsinoOrigem(null);
        }
    }

    private void salvarPosDoc(PosDoc posDoc) throws DadosInvalidosIntegracaoException, DAOException {
        boolean novaPessoaPosDoc = posDoc.getId() <= 0;

        try {
            if (novaPessoaPosDoc) {
                posDocValidador.validaVinculacao(posDoc);
            }
            processadorPosDoc.cadastrar(posDoc);
        } catch (NegocioException e) {
            log.error("Erro retornado pela camada de negócio ao processar Pós-Doc: {}", e.getListaMensagens().getMensagens());
            DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de Pós-Doc");
            for (String msg : e.getListaMensagens().getMensagens()) {
                di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
            }
            throw di;
        }
    }

    private ProgramaInstituicaoEnsino findProgramaIes(PosDocIntegracaoResquest dto) throws NaoEncontradaIntegracaoException {
        ProgramaInstituicaoEnsino programaIes = programaInstituicaoEnsinoDao.findByProgramaIntituicaoEnsino(Long.valueOf(dto.getInstituicaoEnsinoId()), Long.valueOf(dto.getProgramaId()));
        if (programaIes == null) {
            throw new NaoEncontradaIntegracaoException("A combinação de Programa ID " + dto.getProgramaId() + " e Instituição de Ensino ID " + dto.getInstituicaoEnsinoId() + " não foi encontrada.");
        }
        return programaIes;
    }

    private void validaDto(PosDocIntegracaoResquest dto) throws DadosInvalidosIntegracaoException {
        if (dto == null) {
            throw new DadosInvalidosIntegracaoException("Dados do Pós-Doc não informados");
        }
        ListaMensagens errors = new ListaMensagens();

        ValidatorUtil.validateRequired(dto.getPessoaId(), "Pessoa", errors);
        ValidatorUtil.validateNumeroInteiro(dto.getPessoaId(), "Pessoa", errors);

        ValidatorUtil.validateRequired(dto.getProgramaId(), "Programa de pós-graduação do Pós-Doc não informado", errors);
        ValidatorUtil.validateNumeroInteiro(dto.getProgramaId(), "Programa de pós-graduação", errors);

        ValidatorUtil.validateRequired(dto.getInstituicaoEnsinoId(), "Instituição de ensino do Pós-Doc não informado", errors);
        ValidatorUtil.validateNumeroInteiro(dto.getInstituicaoEnsinoId(), "Instituição de ensino", errors);

        if (ValidatorUtil.isNotEmpty(dto.getInstituicaoEnsinoOrigemId())) {
            ValidatorUtil.validateNumeroInteiro(dto.getInstituicaoEnsinoOrigemId(), "Instituição de origem do Pós-Doc não informado", errors);
        }

        ValidatorUtil.validateRequired(dto.getDataInicioVinculo(), "Data de início do vínculo não informado", errors);
        ValidatorUtil.validateFormatoData(dto.getDataInicioVinculo(), "Data de início do vínculo não informado", errors);


        if (!errors.isEmpty()) {
            DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
            for (String msg : errors.toListString()) {
                di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
            }
            throw di;
        }
    }

    private Date parseDate(String dateStr) throws DadosInvalidosIntegracaoException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return new SimpleDateFormat(DATE_FORMAT).parse(dateStr);
        } catch (ParseException e) {
            throw new DadosInvalidosIntegracaoException("Formato de data inválido para '" + dateStr + " ', esperado " + DATE_FORMAT);
        }
    }

    /**
     * Busca no banco de dados o vínculo específico que foi processado, usando a data de início como chave.
     * @param posDocId O ID do Pós-Doc.
     * @param dataInicioStr A data de início do vínculo que foi enviado na requisição.
     * @return O objeto PosDocVinculo persistido.
     */
    private PosDocVinculo findVinculoProcessado(long posDocId, String dataInicioStr) throws DadosInvalidosIntegracaoException {
        Date dataInicio = parseDate(dataInicioStr);
        List<PosDocVinculo> todosVinculos = posDocVinculoDao.findVinculos(posDocId);
        for (PosDocVinculo vinculo : todosVinculos) {
            if (CalendarUtil.equals(vinculo.getDataInicio(), dataInicio, true)) {
                return vinculo;
            }
        }
        // Isso não deve acontecer em um fluxo normal, mas é uma salvaguarda.
        log.warn("Não foi possível encontrar o vínculo processado para o PosDoc ID {} com data de início {}. A resposta pode estar incompleta.", posDocId, dataInicioStr);
        return null;
    }
}
