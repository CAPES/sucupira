package br.gov.capes.sucupira.curso.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.curso.dominio.EOrigemConceito;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por concentrar regras de negócio e operações sobre conceito de curso de pós-graduação.
 * @author taeko
 *
 */
@Stateless
public class ProcessadorCursoConceito extends ProcessadorSucupira {
	
	@Inject
	private CursoConceitoDao cursoConceitoDao;
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessadorCursoConceito.class);
	
	
	/**
	 * Cadastra um conceito para o curso no ano base informado tendo como origem 'AVALIACAO'
	 * 
	 * @param curso
	 * @param conceito
	 * @param anoBase
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarConceitoAvaliacao(Curso curso, String conceito, int anoBase) throws DAOException, NegocioException{
		
		cadastrarConceito(curso, conceito, EOrigemConceito.AVALIACAO, anoBase);
		
	}

	/**
	 * Cadastra um conceito para o curso no ano base informado
	 * 
	 * @param curso
	 * @param conceito
	 * @param anoBase
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarConceito(Curso curso, String conceito, EOrigemConceito origem, int anoBase) throws DAOException, NegocioException{
		
		Date dataCadastro = new Date();
		
		valida(curso, dataCadastro, conceito, anoBase, origem.getDescricao());
		
		CursoConceito cursoConceito = new CursoConceito();
		cursoConceito.setCurso(curso);
		cursoConceito.setPrograma(curso.getPrograma());
		cursoConceito.setCsConceito(conceito);
		cursoConceito.setAnoBase(anoBase);
		cursoConceito.setOrigemConceito(origem.getDescricao());
		cursoConceito.setDataCadastro(dataCadastro);
		
		save(cursoConceito);
		
	}

	/**
	 * Valida a possibilidade de cadastro de um novo conceito para o curso informado
	 * 
	 * @param curso
	 * @param conceito
	 * @param anoBase
	 * @throws NegocioException
	 */
	private void valida(Curso curso, Date dataCadastro, String conceito, int anoBase, String origemConceito) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(curso)){
			erros.addErro("É necessário informar o curso que receberá o conceito.");
			LOGGER.error("É necessário informar o curso que receberá o conceito.");
		} else {
			if (ValidatorUtil.isEmpty(curso.getPrograma())){
				erros.addErro("É necessário informar o programa cujo curso pertence.");
				LOGGER.error("É necessário informar o programa cujo curso pertence.");
			}else if (cursoConceitoDao.existeCursoConceitoByCursoProgramaAno(curso.getId(), curso.getPrograma().getId(), anoBase, origemConceito)){
				erros.addErro("Já existe um conceito cadastrado para o mesmo curso, programa, origem e ano base.");
				LOGGER.error("Já existe um conceito cadastrado para o mesmo curso, programa, origem e ano base.");
			}
		}
			
		if(conceito==null || conceito.length()!=1 || !CursoConceito.CONCEITOS_PERMITIDOS.contains(conceito.charAt(0))) {
			erros.addErro("O conceito apresentado está fora do intervalo aceitável.");
			LOGGER.error("O conceito apresentado está fora do intervalo aceitável.");
		}
		
		if (anoBase <= 0){
			erros.addErro("Ano base informado deve ser diferente de zero.");
			LOGGER.error("Ano base informado deve ser diferente de zero.");
		}
		
		if(ValidatorUtil.isEmpty(dataCadastro)) {
			erros.addErro("Data de Cadastro não preenchida.");
			LOGGER.error("Data de Cadastro não preenchida.");
		}
//		Esta validação foi removida devido solicitação da DAV por causa dos recursos que eram concluídos no ano posterior.
//		else {
//			if(!CalendarUtil.getAno(dataCadastro).equals(anoBase)) {
//				erros.addErro("A data de Cadastro deve possuir o ano igual ao ano base.");
//				LOGGER.error("A data de Cadastro deve possuir o ano igual ao ano base.");
//			}
//		}
		
		if (!erros.isEmpty()){
			throw new NegocioException(erros);
		}
		
	}
	
}
