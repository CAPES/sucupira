package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


/**
 * Processador responsável por realizar o processamento e persistência do quantitativo do Docente
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorQuantitativoDocente extends ProcessadorSucupira{
	
	
	/**
	 * Método que realiza o cadastro de {@link QuantitativoDocente}
	 * 
	 * @param quantitativo
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrarAlterar(QuantitativoDocente q, String loginUsuario) throws DAOException, NegocioException{
		validaValores(q);
		
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "qtOrientandoTutoria", q.getQtOrientandoTutoria());
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "qtOrientandoProjetoFinal", q.getQtOrientandoProjetoFinal());
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "qtOrientandoIniciacaoCientifica", q.getQtOrientandoIniciacaoCientifica());
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "nrDisciplina", q.getNrDisciplina());
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "qtCargaHorariaAnualGrad", q.getQtCargaHorariaAnualGrad());
		
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "dhUltimaAlteracao", new Date());
		getGenericDao().updateField(QuantitativoDocente.class, q.getId(), "dsUsuarioUltimaAlteracao", loginUsuario);
	}

	/**
	 * Método que verifica a consistência dos valores, para não aceitar valores menor que 0 (zero)
	 * 
	 * @param quantitativo
	 * @throws NegocioException
	 */
	private void validaValores(QuantitativoDocente quantitativo) throws NegocioException {
		//Número de Orientações na Monografia em Graduação:
		if(quantitativo.getQtOrientandoProjetoFinal()<0)
			throw new NegocioException("Número de Orientações na Monografia em Graduação: Valor Inválido");
		//Número de Orientações na Tutoria
		if(quantitativo.getQtOrientandoTutoria()<0)
			throw new NegocioException("Número de Orientações na Tutoria: Valor Inválido");
		//Número de Disciplinas na Graduação:
		if(quantitativo.getNrDisciplina()<0)
			throw new NegocioException("Número de Disciplinas na Graduação: Valor Inválido");
		//Número de Orientações na Iniciação Científica:
		if(quantitativo.getQtOrientandoIniciacaoCientifica()<0)
			throw new NegocioException("Número de Orientações no Mestrado Acadêmico: Valor Inválido");
		if(quantitativo.getQtCargaHorariaAnualGrad()<0)
			throw new NegocioException("Número de Carga Horária Anual na Graduação: Valor Inválido");
	}
	
	/**
	 * Cria um quantitativo para o Docente caso não exista
	 * 
	 * @param relacionamentoOrientador
	 * @param calendarioColeta
	 * @return
	 * @throws DAOException 
	 */
	public QuantitativoDocente criarQuantitativoDocente(Docente docente, CalendarioEvento calendarioColeta) throws DAOException {
		QuantitativoDocente quantitativo = new QuantitativoDocente();
		quantitativo.setDocente(docente);
		quantitativo.setAno(calendarioColeta.getAnoBase());
		
		save(quantitativo);
		
		return quantitativo;
	}
}
